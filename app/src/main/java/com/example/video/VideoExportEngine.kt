package com.example.video

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.view.Surface
import com.example.data.model.AmbientSound
import com.example.data.model.BackgroundScene
import com.example.data.model.EncoderCapabilities
import com.example.data.model.ExportResolution
import com.example.data.model.SavedVideo
import com.example.data.model.VideoProject
import com.example.data.model.VideoTimelineClip
import com.example.editing.TimelineOperations
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import kotlin.coroutines.coroutineContext
import kotlin.math.max
import kotlin.math.min

/**
 * Multi-track native Android MP4 video exporter (H.264 + AAC) using MediaCodec & MediaMuxer.
 * Decodes real bundled res/raw MP4 videos AND imported device videos across multiple timeline
 * clips with speed, trim, loop, FIT/FILL, rotation, multi-layer text rendering, fade-in/out audio,
 * and safe encoder capability fallbacks.
 */
class VideoExportEngine(private val context: Context) {

    private val renderer = SceneCanvasRenderer(context)

    suspend fun exportProject(
        project: VideoProject,
        scenes: List<BackgroundScene>,
        lowRamMode: Boolean,
        capabilities: EncoderCapabilities,
        onProgress: (Float, String) -> Unit
    ): Result<SavedVideo> = withContext(Dispatchers.IO) {
        runCatching {
            val exportsDir = File(context.filesDir, "exports").apply { mkdirs() }
            val safeName = project.title
                .replace(Regex("[^A-Za-z0-9_\\-]"), "_")
                .take(28)
                .ifBlank { "noor_video" }
            val outputFile = File(exportsDir, "${safeName}_${System.currentTimeMillis()}.mp4")

            val wantRes = if (lowRamMode || (project.resolution == ExportResolution.FHD_1080P && !capabilities.supports1080p)) {
                ExportResolution.HD_720P
            } else project.resolution

            val maxAllowedFps = if (wantRes == ExportResolution.FHD_1080P) capabilities.maxFps1080p else capabilities.maxFps720p
            val targetFps = if (lowRamMode) min(24, project.fps) else project.fps.coerceIn(24, maxAllowedFps.coerceAtLeast(30))

            onProgress(0.03f, "Preparing H.264 encoder (${wantRes.shortLabel} @ ${targetFps}fps)…")

            val (effRes, effFps) = try {
                encodeToMp4(outputFile, project, scenes, wantRes, targetFps, onProgress)
                wantRes to targetFps
            } catch (e: Exception) {
                if (wantRes == ExportResolution.FHD_1080P || targetFps > 30) {
                    onProgress(0.05f, "Retrying with 720p / 30 FPS compatibility mode…")
                    outputFile.delete()
                    encodeToMp4(outputFile, project, scenes, ExportResolution.HD_720P, 30, onProgress)
                    ExportResolution.HD_720P to 30
                } else {
                    outputFile.delete()
                    throw e
                }
            }

            if (!outputFile.exists() || outputFile.length() == 0L) {
                error("Export finished with an empty file. Please try 720p mode.")
            }

            onProgress(1f, "Export complete")
            SavedVideo(
                projectId = project.id,
                title = project.title,
                filePath = outputFile.absolutePath,
                durationSeconds = project.durationSeconds,
                width = effRes.width,
                height = effRes.height,
                fps = effFps,
                fileSizeBytes = outputFile.length(),
                backgroundId = project.backgroundId,
                referenceText = project.referenceText,
                createdAt = System.currentTimeMillis()
            )
        }
    }

    private suspend fun encodeToMp4(
        outputFile: File,
        project: VideoProject,
        scenes: List<BackgroundScene>,
        resolution: ExportResolution,
        fps: Int,
        onProgress: (Float, String) -> Unit
    ) {
        val width = resolution.width
        val height = resolution.height
        val durationSec = project.durationSeconds.coerceIn(5, 120)
        val totalFrames = durationSec * fps

        var videoEncoder: MediaCodec? = null
        var audioEncoder: MediaCodec? = null
        var inputSurface: Surface? = null
        var muxer: MediaMuxer? = null
        var customExtractor: MediaExtractor? = null

        val retrievers = mutableMapOf<String, MediaMetadataRetriever>()
        val sourceDurations = mutableMapOf<String, Long>()
        val cachedBitmaps = mutableMapOf<String, Bitmap>()
        var lastVideoBitmap: Bitmap? = null
        var lastSampleKey = ""

        var muxerStarted = false
        var videoTrackIndex = -1
        var audioTrackIndex = -1

        try {
            val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, if (fps >= 60) (resolution.bitRate * 1.4).toInt() else resolution.bitRate)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            }
            videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            videoEncoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            inputSurface = videoEncoder.createInputSurface()
            videoEncoder.start()

            // Prepare audio track
            val audioCfg = project.audioConfig
            val hasCustomAudio = !audioCfg.muted &&
                audioCfg.sound == AmbientSound.CUSTOM &&
                !audioCfg.customAudioUri.isNullOrBlank() &&
                File(audioCfg.customAudioUri).exists()

            val hasAmbientAudio = !audioCfg.muted &&
                audioCfg.sound != AmbientSound.NONE &&
                audioCfg.sound != AmbientSound.CUSTOM

            var customAudioTrackIdx = -1
            if (hasCustomAudio) {
                runCatching {
                    val ex = MediaExtractor().apply { setDataSource(audioCfg.customAudioUri!!) }
                    for (i in 0 until ex.trackCount) {
                        val fmt = ex.getTrackFormat(i)
                        if ((fmt.getString(MediaFormat.KEY_MIME) ?: "").startsWith("audio/mp4a-latm")) {
                            ex.selectTrack(i)
                            customAudioTrackIdx = i
                            customExtractor = ex
                            break
                        }
                    }
                    if (customAudioTrackIdx == -1) ex.release()
                }
            }

            val encodeAmbientAac = hasAmbientAudio && customExtractor == null
            if (encodeAmbientAac) {
                runCatching {
                    val audioFormat = MediaFormat.createAudioFormat(
                        MediaFormat.MIMETYPE_AUDIO_AAC,
                        AmbientAudioGenerator.SAMPLE_RATE,
                        AmbientAudioGenerator.CHANNELS
                    ).apply {
                        setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                        setInteger(MediaFormat.KEY_BIT_RATE, 96_000)
                        setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16_384)
                    }
                    audioEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).apply {
                        configure(audioFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                        start()
                    }
                }
            }

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val bufferInfo = MediaCodec.BufferInfo()
            val expectAudioTrack = (customExtractor != null) || (audioEncoder != null)

            var pcmSamples: ShortArray? = null
            var pcmOffset = 0
            if (encodeAmbientAac && audioEncoder != null) {
                onProgress(0.06f, "Mixing ambient audio with fades…")
                pcmSamples = AmbientAudioGenerator.generatePcm(
                    sound = audioCfg.sound,
                    durationSec = durationSec.toFloat(),
                    volume = audioCfg.volume,
                    fadeInMs = audioCfg.fadeInMs,
                    fadeOutMs = audioCfg.fadeOutMs,
                    muted = audioCfg.muted
                )
            }

            customExtractor?.let { ex ->
                audioTrackIndex = muxer.addTrack(ex.getTrackFormat(customAudioTrackIdx))
            }

            val sceneMap = scenes.associateBy { it.id }

            for (frameIdx in 0 until totalFrames) {
                coroutineContext.ensureActive()
                val timeMs = (frameIdx * 1000L) / fps
                val activeClip: VideoTimelineClip? = TimelineOperations.activeVideoClipAt(project, timeMs)
                val bgId = activeClip?.backgroundId ?: project.backgroundId
                val scene = sceneMap[bgId] ?: scenes.first()

                val frameBitmap: Bitmap? = when {
                    scene.isImported && !scene.videoUri.isNullOrBlank() && File(scene.videoUri).exists() -> {
                        decodeVideoClipFrame(
                            key = scene.id,
                            retriever = retrievers.getOrPut(scene.id) {
                                MediaMetadataRetriever().apply { setDataSource(scene.videoUri) }
                            },
                            sourceDurations = sourceDurations,
                            clip = activeClip,
                            timeMs = timeMs,
                            lastKey = lastSampleKey,
                            onNewKey = { lastSampleKey = it },
                            lastBitmap = lastVideoBitmap,
                            onNewBitmap = { lastVideoBitmap = it }
                        )
                    }
                    scene.rawVideoRes != null -> {
                        decodeRawVideoClipFrame(
                            key = scene.id,
                            rawRes = scene.rawVideoRes,
                            retrievers = retrievers,
                            sourceDurations = sourceDurations,
                            clip = activeClip,
                            timeMs = timeMs,
                            lastKey = lastSampleKey,
                            onNewKey = { lastSampleKey = it },
                            lastBitmap = lastVideoBitmap,
                            onNewBitmap = { lastVideoBitmap = it }
                        )
                    }
                    scene.drawableRes != null -> {
                        cachedBitmaps.getOrPut(scene.id) {
                            renderer.decodeSceneBitmap(scene, width, height)
                                ?: Bitmap.createBitmap(1, 1, Bitmap.Config.RGB_565)
                        }
                    }
                    else -> null
                }

                val canvas: Canvas = inputSurface.lockCanvas(null)
                try {
                    renderer.renderFrame(
                        canvas = canvas,
                        width = width,
                        height = height,
                        project = project,
                        activeClip = activeClip,
                        scene = scene,
                        bgBitmap = frameBitmap,
                        timeMs = timeMs
                    )
                } finally {
                    inputSurface.unlockCanvasAndPost(canvas)
                }

                drainEncoder(
                    encoder = videoEncoder,
                    bufferInfo = bufferInfo,
                    endOfStream = false,
                    onFormatChanged = { fmt ->
                        if (videoTrackIndex == -1) {
                            videoTrackIndex = muxer.addTrack(fmt)
                            if (!expectAudioTrack || audioTrackIndex != -1) {
                                muxer.start()
                                muxerStarted = true
                            }
                        }
                    },
                    onOutputBuffer = { buf, info ->
                        if (muxerStarted && videoTrackIndex != -1) {
                            muxer.writeSampleData(videoTrackIndex, buf, info)
                        }
                    }
                )

                if (audioEncoder != null && pcmSamples != null && pcmOffset < pcmSamples.size) {
                    val inIdx = audioEncoder.dequeueInputBuffer(0)
                    if (inIdx >= 0) {
                        val inBuf = audioEncoder.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            inBuf.clear()
                            val chunkSamples = min(inBuf.remaining() / 2, pcmSamples.size - pcmOffset)
                            for (s in 0 until chunkSamples) inBuf.putShort(pcmSamples[pcmOffset + s])
                            val ptsUs = (pcmOffset.toLong() * 1_000_000L) / AmbientAudioGenerator.SAMPLE_RATE
                            audioEncoder.queueInputBuffer(inIdx, 0, chunkSamples * 2, ptsUs, 0)
                            pcmOffset += chunkSamples
                        }
                    }
                    drainEncoder(
                        encoder = audioEncoder,
                        bufferInfo = bufferInfo,
                        endOfStream = false,
                        onFormatChanged = { fmt ->
                            if (audioTrackIndex == -1) {
                                audioTrackIndex = muxer.addTrack(fmt)
                                if (videoTrackIndex != -1 && !muxerStarted) {
                                    muxer.start()
                                    muxerStarted = true
                                }
                            }
                        },
                        onOutputBuffer = { buf, info ->
                            if (muxerStarted && audioTrackIndex != -1) {
                                muxer.writeSampleData(audioTrackIndex, buf, info)
                            }
                        }
                    )
                }

                if (frameIdx % 4 == 0 || frameIdx == totalFrames - 1) {
                    val pct = 0.08f + (frameIdx.toFloat() / totalFrames) * 0.80f
                    onProgress(pct, "Rendering frame ${frameIdx + 1} / $totalFrames")
                }
            }

            onProgress(0.90f, "Finalizing MP4 container…")
            videoEncoder.signalEndOfInputStream()
            drainEncoder(
                encoder = videoEncoder,
                bufferInfo = bufferInfo,
                endOfStream = true,
                onFormatChanged = { fmt ->
                    if (videoTrackIndex == -1) {
                        videoTrackIndex = muxer.addTrack(fmt)
                        if (!muxerStarted && (!expectAudioTrack || audioTrackIndex != -1)) {
                            muxer.start()
                            muxerStarted = true
                        }
                    }
                },
                onOutputBuffer = { buf, info ->
                    if (muxerStarted && videoTrackIndex != -1) {
                        muxer.writeSampleData(videoTrackIndex, buf, info)
                    }
                }
            )

            if (audioEncoder != null && pcmSamples != null) {
                while (pcmOffset < pcmSamples.size) {
                    val inIdx = audioEncoder.dequeueInputBuffer(5_000)
                    if (inIdx >= 0) {
                        val inBuf = audioEncoder.getInputBuffer(inIdx) ?: break
                        inBuf.clear()
                        val chunkSamples = min(inBuf.remaining() / 2, pcmSamples.size - pcmOffset)
                        for (s in 0 until chunkSamples) inBuf.putShort(pcmSamples[pcmOffset + s])
                        val ptsUs = (pcmOffset.toLong() * 1_000_000L) / AmbientAudioGenerator.SAMPLE_RATE
                        audioEncoder.queueInputBuffer(inIdx, 0, chunkSamples * 2, ptsUs, 0)
                        pcmOffset += chunkSamples
                    }
                    drainEncoder(
                        encoder = audioEncoder,
                        bufferInfo = bufferInfo,
                        endOfStream = false,
                        onFormatChanged = { fmt ->
                            if (audioTrackIndex == -1) {
                                audioTrackIndex = muxer.addTrack(fmt)
                                if (videoTrackIndex != -1 && !muxerStarted) {
                                    muxer.start()
                                    muxerStarted = true
                                }
                            }
                        },
                        onOutputBuffer = { buf, info ->
                            if (muxerStarted && audioTrackIndex != -1) {
                                muxer.writeSampleData(audioTrackIndex, buf, info)
                            }
                        }
                    )
                }
                val eosIdx = audioEncoder.dequeueInputBuffer(5_000)
                if (eosIdx >= 0) {
                    val ptsUs = (pcmOffset.toLong() * 1_000_000L) / AmbientAudioGenerator.SAMPLE_RATE
                    audioEncoder.queueInputBuffer(eosIdx, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                }
                drainEncoder(
                    encoder = audioEncoder,
                    bufferInfo = bufferInfo,
                    endOfStream = true,
                    onFormatChanged = { fmt ->
                        if (audioTrackIndex == -1) {
                            audioTrackIndex = muxer.addTrack(fmt)
                            if (videoTrackIndex != -1 && !muxerStarted) {
                                muxer.start()
                                muxerStarted = true
                            }
                        }
                    },
                    onOutputBuffer = { buf, info ->
                        if (muxerStarted && audioTrackIndex != -1) {
                            muxer.writeSampleData(audioTrackIndex, buf, info)
                        }
                    }
                )
            }

            if (customExtractor != null && muxerStarted && audioTrackIndex != -1) {
                onProgress(0.94f, "Muxing custom audio track…")
                val trimStartUs = audioCfg.trimStartMs * 1000L
                val maxEndUs = min(durationSec * 1_000_000L, audioCfg.trimEndMs * 1000L)
                if (trimStartUs > 0L) {
                    customExtractor.seekTo(trimStartUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                }
                val buf = ByteBuffer.allocate(64 * 1024)
                val info = MediaCodec.BufferInfo()
                while (true) {
                    info.offset = 0
                    info.size = customExtractor.readSampleData(buf, 0)
                    if (info.size < 0) break
                    val st = customExtractor.sampleTime
                    if (st > maxEndUs) break
                    info.presentationTimeUs = (st - trimStartUs).coerceAtLeast(0L)
                    info.flags = customExtractor.sampleFlags
                    muxer.writeSampleData(audioTrackIndex, buf, info)
                    customExtractor.advance()
                }
            }
        } finally {
            runCatching { lastVideoBitmap?.recycle() }
            cachedBitmaps.values.forEach { runCatching { it.recycle() } }
            retrievers.values.forEach { runCatching { it.release() } }
            runCatching { customExtractor?.release() }
            runCatching { inputSurface?.release() }
            runCatching { videoEncoder?.stop(); videoEncoder?.release() }
            runCatching { audioEncoder?.stop(); audioEncoder?.release() }
            if (muxerStarted) runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
        }
    }

    private fun decodeRawVideoClipFrame(
        key: String,
        rawRes: Int,
        retrievers: MutableMap<String, MediaMetadataRetriever>,
        sourceDurations: MutableMap<String, Long>,
        clip: VideoTimelineClip?,
        timeMs: Long,
        lastKey: String,
        onNewKey: (String) -> Unit,
        lastBitmap: Bitmap?,
        onNewBitmap: (Bitmap) -> Unit
    ): Bitmap? {
        val retriever = retrievers.getOrPut(key) {
            MediaMetadataRetriever().apply {
                val afd = context.resources.openRawResourceFd(rawRes)
                try {
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                } finally {
                    afd.close()
                }
            }
        }
        return decodeVideoClipFrame(key, retriever, sourceDurations, clip, timeMs, lastKey, onNewKey, lastBitmap, onNewBitmap)
    }

    private fun decodeVideoClipFrame(
        key: String,
        retriever: MediaMetadataRetriever,
        sourceDurations: MutableMap<String, Long>,
        clip: VideoTimelineClip?,
        timeMs: Long,
        lastKey: String,
        onNewKey: (String) -> Unit,
        lastBitmap: Bitmap?,
        onNewBitmap: (Bitmap) -> Unit
    ): Bitmap? {
        val srcDur = sourceDurations.getOrPut(key) {
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()?.coerceAtLeast(1_000L) ?: 6_000L
        }
        val trimStart = (clip?.sourceTrimStartMs ?: 0L).coerceIn(0L, max(0L, srcDur - 400L))
        val trimEnd = (clip?.sourceTrimEndMs ?: srcDur).coerceIn(trimStart + 400L, srcDur)
        val trimLen = max(400L, trimEnd - trimStart)
        val speed = clip?.speed ?: 1.0f
        val localMs = (timeMs - (clip?.startMs ?: 0L)).coerceAtLeast(0L)
        val speedAdjusted = (localMs * speed).toLong()
        val posMs = if (clip?.loop != false) trimStart + (speedAdjusted % trimLen)
        else (trimStart + speedAdjusted).coerceAtMost(trimEnd)

        val sampleKey = "${key}_${posMs / 90L}"
        if (sampleKey != lastKey || lastBitmap == null) {
            val next = runCatching {
                retriever.getFrameAtTime(posMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            }.getOrNull()
            if (next != null) {
                lastBitmap?.recycle()
                onNewBitmap(next)
                onNewKey(sampleKey)
                return next
            }
        }
        return lastBitmap
    }

    private fun drainEncoder(
        encoder: MediaCodec,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        onFormatChanged: (MediaFormat) -> Unit,
        onOutputBuffer: (ByteBuffer, MediaCodec.BufferInfo) -> Unit
    ) {
        val timeoutUs = if (endOfStream) 10_000L else 0L
        var attempts = 0
        while (true) {
            val outIdx = encoder.dequeueOutputBuffer(bufferInfo, timeoutUs)
            when {
                outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream || attempts++ > 40) return
                }
                outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    onFormatChanged(encoder.outputFormat)
                }
                outIdx >= 0 -> {
                    val encodedData = encoder.getOutputBuffer(outIdx)
                    if (encodedData != null) {
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) bufferInfo.size = 0
                        if (bufferInfo.size != 0) {
                            encodedData.position(bufferInfo.offset)
                            encodedData.limit(bufferInfo.offset + bufferInfo.size)
                            onOutputBuffer(encodedData, bufferInfo)
                        }
                    }
                    encoder.releaseOutputBuffer(outIdx, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return
                }
            }
        }
    }
}
