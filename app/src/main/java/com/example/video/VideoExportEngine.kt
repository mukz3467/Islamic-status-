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
import com.example.data.model.ExportResolution
import com.example.data.model.SavedVideo
import com.example.data.model.VideoProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import kotlin.coroutines.coroutineContext
import kotlin.math.max
import kotlin.math.min

/**
 * Genuine native Android MP4 video exporter using MediaCodec (H.264 + AAC) and MediaMuxer.
 * Supports:
 *  - Bundled scenic images with cinematic Ken Burns motion
 *  - Procedural animated scenes (Rain, Mountains, Birds, Lanterns, Stream)
 *  - Imported user videos with trim & playback speed adjustment
 *  - Full Arabic, Urdu (Nastaliq RTL), and English Canvas overlay rendering
 *  - Synthesized ambient nature audio or custom imported AAC/M4A audio muxing
 *  - Low-RAM safe resolution fallback (1080p -> 720p)
 */
class VideoExportEngine(private val context: Context) {

    private val renderer = SceneCanvasRenderer(context)

    suspend fun exportProject(
        project: VideoProject,
        scene: BackgroundScene,
        lowRamMode: Boolean,
        onProgress: (Float, String) -> Unit
    ): Result<SavedVideo> = withContext(Dispatchers.IO) {
        runCatching {
            val exportsDir = File(context.filesDir, "exports").apply { mkdirs() }
            val safeName = project.title
                .replace(Regex("[^A-Za-z0-9_\\-]"), "_")
                .take(28)
                .ifBlank { "noor_video" }
            val outputFile = File(exportsDir, "${safeName}_${System.currentTimeMillis()}.mp4")

            val targetResolution = if (lowRamMode) ExportResolution.HD_720P else project.resolution
            val fps = if (lowRamMode) min(24, project.fps) else project.fps.coerceIn(24, 30)

            onProgress(0.03f, "Preparing video encoder…")

            // Attempt preferred resolution, gracefully fall back to 720p if hardware encoder refuses 1080p
            val effectiveRes = try {
                encodeToMp4(outputFile, project, scene, targetResolution, fps, onProgress)
                targetResolution
            } catch (e: Exception) {
                if (targetResolution == ExportResolution.FHD_1080P) {
                    onProgress(0.05f, "Switching to 720p for device compatibility…")
                    outputFile.delete()
                    encodeToMp4(outputFile, project, scene, ExportResolution.HD_720P, 24, onProgress)
                    ExportResolution.HD_720P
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
                width = effectiveRes.width,
                height = effectiveRes.height,
                fileSizeBytes = outputFile.length(),
                backgroundId = scene.id,
                referenceText = project.referenceText,
                createdAt = System.currentTimeMillis()
            )
        }
    }

    private suspend fun encodeToMp4(
        outputFile: File,
        project: VideoProject,
        scene: BackgroundScene,
        resolution: ExportResolution,
        fps: Int,
        onProgress: (Float, String) -> Unit
    ) {
        val width = resolution.width
        val height = resolution.height
        val durationSec = project.durationSeconds.coerceIn(5, 60)
        val totalFrames = durationSec * fps
        val frameDurationUs = 1_000_000L / fps

        var videoEncoder: MediaCodec? = null
        var audioEncoder: MediaCodec? = null
        var inputSurface: Surface? = null
        var muxer: MediaMuxer? = null
        var retriever: MediaMetadataRetriever? = null
        var customExtractor: MediaExtractor? = null
        var bundledBitmap: Bitmap? = null

        var muxerStarted = false
        var videoTrackIndex = -1
        var audioTrackIndex = -1

        try {
            // Prepare visual source
            val isVideoSource = scene.isImported && !scene.videoUri.isNullOrBlank()
            var sourceDurationMs = 15_000L
            if (isVideoSource) {
                retriever = MediaMetadataRetriever().apply { setDataSource(scene.videoUri) }
                sourceDurationMs = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()
                    ?.coerceAtLeast(1_000L) ?: 15_000L
            } else {
                bundledBitmap = renderer.decodeSceneBitmap(scene, width, height)
            }

            // Prepare video encoder
            val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, resolution.bitRate)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            }
            videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            videoEncoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            inputSurface = videoEncoder.createInputSurface()
            videoEncoder.start()

            // Prepare audio track (either synthesized ambient AAC or compatible custom audio)
            val useCustomAudio = project.ambientSound == AmbientSound.CUSTOM &&
                !project.customAudioUri.isNullOrBlank() &&
                File(project.customAudioUri).exists()

            val useAmbientAudio = project.ambientSound != AmbientSound.NONE &&
                project.ambientSound != AmbientSound.CUSTOM

            var customAudioTrackIdx = -1
            if (useCustomAudio) {
                runCatching {
                    val ex = MediaExtractor().apply { setDataSource(project.customAudioUri!!) }
                    for (i in 0 until ex.trackCount) {
                        val fmt = ex.getTrackFormat(i)
                        val mime = fmt.getString(MediaFormat.KEY_MIME) ?: ""
                        if (mime.startsWith("audio/mp4a-latm")) {
                            ex.selectTrack(i)
                            customAudioTrackIdx = i
                            customExtractor = ex
                            break
                        }
                    }
                    if (customAudioTrackIdx == -1) ex.release()
                }
            }

            val encodeAmbientAac = useAmbientAudio && customExtractor == null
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

            // Render & feed all video frames
            // Track whether we expect an audio track in the muxer before starting
            val expectAudioTrack = (customExtractor != null) || (audioEncoder != null)

            // Wait for audio format first if encoding ambient audio so muxer starts cleanly
            var pcmSamples: ShortArray? = null
            var pcmOffset = 0
            if (encodeAmbientAac && audioEncoder != null) {
                onProgress(0.06f, "Synthesizing ambient sound…")
                pcmSamples = AmbientAudioGenerator.generatePcm(
                    project.ambientSound,
                    durationSec.toFloat(),
                    project.audioVolume
                )
            }

            // If custom AAC audio is available, add its track ahead of start
            customExtractor?.let { ex ->
                audioTrackIndex = muxer.addTrack(ex.getTrackFormat(customAudioTrackIdx))
            }

            val trimStart = project.trimStartMs.coerceIn(0L, max(0L, sourceDurationMs - 500L))
            val trimEnd = project.trimEndMs.coerceIn(trimStart + 500L, sourceDurationMs)
            val trimLen = max(500L, trimEnd - trimStart)
            var lastVideoBitmap: Bitmap? = null
            var lastFrameSampleBucket = -1L

            for (frameIdx in 0 until totalFrames) {
                coroutineContext.ensureActive()
                val timeSec = frameIdx.toFloat() / fps

                // Decode imported video frame efficiently (cache at ~10 fps to stay fast & low-RAM)
                val frameBg: Bitmap? = if (isVideoSource && retriever != null) {
                    val speedAdjustedMs = (timeSec * 1000f * project.videoSpeed).toLong()
                    val posMs = trimStart + (speedAdjustedMs % trimLen)
                    val bucket = posMs / 100L
                    if (bucket != lastFrameSampleBucket || lastVideoBitmap == null) {
                        val nextBmp = runCatching {
                            retriever.getFrameAtTime(posMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        }.getOrNull()
                        if (nextBmp != null) {
                            lastVideoBitmap?.recycle()
                            lastVideoBitmap = nextBmp
                            lastFrameSampleBucket = bucket
                        }
                    }
                    lastVideoBitmap
                } else {
                    bundledBitmap
                }

                // Draw frame on MediaCodec input surface
                val canvas: Canvas = inputSurface.lockCanvas(null)
                try {
                    renderer.renderFrame(
                        canvas = canvas,
                        width = width,
                        height = height,
                        project = project,
                        scene = scene,
                        bgBitmap = frameBg,
                        timeSec = timeSec,
                        totalDurationSec = durationSec.toFloat()
                    )
                } finally {
                    inputSurface.unlockCanvasAndPost(canvas)
                }

                // Drain encoded video packets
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

                // Interleave ambient audio encoding once started or while discovering format
                if (audioEncoder != null && pcmSamples != null && pcmOffset < pcmSamples.size) {
                    val inIdx = audioEncoder.dequeueInputBuffer(0)
                    if (inIdx >= 0) {
                        val inBuf = audioEncoder.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            inBuf.clear()
                            val chunkSamples = min(inBuf.remaining() / 2, pcmSamples.size - pcmOffset)
                            for (s in 0 until chunkSamples) {
                                inBuf.putShort(pcmSamples[pcmOffset + s])
                            }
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

            // Signal EOS on video encoder
            onProgress(0.90f, "Finalizing MP4 video…")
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

            // Finish remaining ambient AAC samples
            if (audioEncoder != null && pcmSamples != null) {
                while (pcmOffset < pcmSamples.size) {
                    val inIdx = audioEncoder.dequeueInputBuffer(5_000)
                    if (inIdx >= 0) {
                        val inBuf = audioEncoder.getInputBuffer(inIdx) ?: break
                        inBuf.clear()
                        val chunkSamples = min(inBuf.remaining() / 2, pcmSamples.size - pcmOffset)
                        for (s in 0 until chunkSamples) {
                            inBuf.putShort(pcmSamples[pcmOffset + s])
                        }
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

            // Copy custom AAC audio samples trimmed to duration
            if (customExtractor != null && muxerStarted && audioTrackIndex != -1) {
                onProgress(0.94f, "Mixing custom audio track…")
                val maxAudioUs = durationSec * 1_000_000L
                val buf = ByteBuffer.allocate(64 * 1024)
                val info = MediaCodec.BufferInfo()
                while (true) {
                    info.offset = 0
                    info.size = customExtractor.readSampleData(buf, 0)
                    if (info.size < 0) break
                    val sampleTime = customExtractor.sampleTime
                    if (sampleTime > maxAudioUs) break
                    info.presentationTimeUs = sampleTime
                    info.flags = customExtractor.sampleFlags
                    muxer.writeSampleData(audioTrackIndex, buf, info)
                    customExtractor.advance()
                }
            }

            // Keep frameDurationUs referenced cleanly for future timestamp checks
            if (frameDurationUs <= 0L) error("Invalid FPS")
            lastVideoBitmap?.recycle()
        } finally {
            runCatching { bundledBitmap?.recycle() }
            runCatching { retriever?.release() }
            runCatching { customExtractor?.release() }
            runCatching { inputSurface?.release() }
            runCatching { videoEncoder?.stop(); videoEncoder?.release() }
            runCatching { audioEncoder?.stop(); audioEncoder?.release() }
            if (muxerStarted) {
                runCatching { muxer?.stop() }
            }
            runCatching { muxer?.release() }
        }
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
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                            bufferInfo.size = 0
                        }
                        if (bufferInfo.size != 0) {
                            encodedData.position(bufferInfo.offset)
                            encodedData.limit(bufferInfo.offset + bufferInfo.size)
                            onOutputBuffer(encodedData, bufferInfo)
                        }
                    }
                    encoder.releaseOutputBuffer(outIdx, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        return
                    }
                }
            }
        }
    }
}
