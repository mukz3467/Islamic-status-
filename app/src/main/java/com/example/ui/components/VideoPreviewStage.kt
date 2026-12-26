package com.example.ui.components

import android.graphics.SurfaceTexture
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.AmbientSound
import com.example.data.model.BackgroundScene
import com.example.data.model.FontChoice
import com.example.data.model.LayerTextAlign
import com.example.data.model.ProceduralSceneType
import com.example.data.model.TextLayer
import com.example.data.model.TextLayerKind
import com.example.data.model.VideoProject
import com.example.data.model.VideoScaleMode
import com.example.data.model.VideoTimelineClip
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.NastaliqUrduFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.video.AmbientAudioGenerator
import com.example.video.AnimationMath
import com.example.video.SceneCanvasRenderer
import java.io.File
import kotlin.math.roundToInt

/**
 * Live 9:16 vertical CapCut-style preview stage synchronized with [playheadMs].
 * Plays REAL bundled res/raw H.264 MP4 clips OR user-imported videos with MediaPlayer,
 * renders animated procedural backdrops when selected, and displays all active TextLayer
 * tracks with selection outline and direct touch-drag repositioning.
 */
@Composable
fun VideoPreviewStage(
    project: VideoProject,
    activeClip: VideoTimelineClip?,
    scene: BackgroundScene,
    playheadMs: Long,
    isPlaying: Boolean,
    selectedTextLayerId: String?,
    onSelectTextLayer: (String?) -> Unit,
    onMoveTextLayer: (String, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember(context) { SceneCanvasRenderer(context) }

    // Audio track preview synchronized with play/mute/volume
    val audioCfg = project.audioConfig
    DisposableEffect(isPlaying, audioCfg.sound, audioCfg.volume, audioCfg.muted, audioCfg.customAudioUri) {
        var ambientTrack: AudioTrack? = null
        var customPlayer: MediaPlayer? = null
        if (isPlaying && !audioCfg.muted) {
            if (audioCfg.sound == AmbientSound.CUSTOM && !audioCfg.customAudioUri.isNullOrBlank()) {
                val f = File(audioCfg.customAudioUri)
                if (f.exists()) {
                    customPlayer = runCatching {
                        MediaPlayer().apply {
                            setDataSource(f.absolutePath)
                            isLooping = audioCfg.loop
                            setVolume(audioCfg.volume, audioCfg.volume)
                            prepare()
                            if (audioCfg.trimStartMs > 0) seekTo(audioCfg.trimStartMs.toInt())
                            start()
                        }
                    }.getOrNull()
                }
            } else if (audioCfg.sound != AmbientSound.NONE) {
                ambientTrack = AmbientAudioGenerator.createLoopingPreviewTrack(audioCfg.sound, audioCfg.volume)
            }
        }
        onDispose {
            runCatching { ambientTrack?.stop(); ambientTrack?.release() }
            runCatching { customPlayer?.stop(); customPlayer?.release() }
        }
    }

    val timeSec = playheadMs / 1000f
    val totalDurSec = project.durationSeconds.coerceAtLeast(1).toFloat()
    val progress = (timeSec / totalDurSec).coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A0B0D))
            .border(1.dp, Color(0xFF282D35), RoundedCornerShape(14.dp))
            .clickable { onSelectTextLayer(null) }
    ) {
        val stageW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val stageH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val scaleFactor = (stageW / 320f).coerceIn(0.45f, 1.35f)

        // 1. Background real video or generated motion scene
        val rawRes = activeClip?.rawVideoRes ?: scene.rawVideoRes
        val videoPath = activeClip?.videoUri ?: scene.videoUri
        val clipSpeed = activeClip?.speed ?: 1.0f
        val clipRot = activeClip?.rotationDeg ?: 0f
        val clipOffsetX = (activeClip?.offsetX ?: 0f) * stageW
        val clipOffsetY = (activeClip?.offsetY ?: 0f) * stageH
        val isFit = activeClip?.scaleMode == VideoScaleMode.FIT

        when {
            !videoPath.isNullOrBlank() && File(videoPath).exists() -> {
                RealVideoTextureSurface(
                    sourceKey = videoPath,
                    rawResId = null,
                    filePath = videoPath,
                    isPlaying = isPlaying,
                    speed = clipSpeed,
                    muted = activeClip?.muted ?: true,
                    loop = activeClip?.loop ?: true,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = clipRot
                            translationX = clipOffsetX
                            translationY = clipOffsetY
                            if (isFit) {
                                scaleX = 0.88f
                                scaleY = 0.88f
                            }
                        }
                )
            }
            rawRes != null -> {
                RealVideoTextureSurface(
                    sourceKey = "raw_$rawRes",
                    rawResId = rawRes,
                    filePath = null,
                    isPlaying = isPlaying,
                    speed = clipSpeed,
                    muted = true,
                    loop = activeClip?.loop ?: true,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = clipRot
                            translationX = clipOffsetX
                            translationY = clipOffsetY
                            if (isFit) {
                                scaleX = 0.88f
                                scaleY = 0.88f
                            }
                        }
                )
            }
            scene.proceduralType != ProceduralSceneType.NONE -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { canvas ->
                        renderer.drawProceduralScene(
                            canvas = canvas.nativeCanvas,
                            width = size.width.toInt().coerceAtLeast(1),
                            height = size.height.toInt().coerceAtLeast(1),
                            type = scene.proceduralType,
                            timeSec = timeSec,
                            progress = progress
                        )
                    }
                }
            }
        }

        // 2. Readability scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = (project.overlayDarkness * 1.15f).coerceIn(0f, 0.9f)),
                            Color.Black.copy(alpha = project.overlayDarkness.coerceIn(0f, 0.85f)),
                            Color.Black.copy(alpha = (project.overlayDarkness * 1.25f).coerceIn(0f, 0.92f))
                        )
                    )
                )
        )

        // 3. Multi-track Text Layers sorted by layerOrder
        val visibleLayers = project.textLayers
            .sortedBy { it.layerOrder }
            .filter { it.visible && it.text.isNotBlank() && playheadMs in it.startMs..it.endMs }

        visibleLayers.forEach { layer ->
            PreviewTextLayerNode(
                layer = layer,
                playheadMs = playheadMs,
                stageW = stageW,
                stageH = stageH,
                scaleFactor = scaleFactor,
                isSelected = layer.id == selectedTextLayerId,
                onSelect = { onSelectTextLayer(layer.id) },
                onDrag = { nx, ny -> onMoveTextLayer(layer.id, nx, ny) }
            )
        }

        // 4. Watermark
        if (project.showWatermark && project.watermarkText.isNotBlank()) {
            Text(
                text = project.watermarkText,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = (8f * scaleFactor).sp,
                    letterSpacing = 1.0.sp,
                    color = Color.White.copy(alpha = 0.62f),
                    shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(0f, 1f), 3f)
                ),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset { IntOffset(0, (project.watermarkPositionY * stageH).roundToInt()) }
            )
        }
    }
}

@Composable
private fun PreviewTextLayerNode(
    layer: TextLayer,
    playheadMs: Long,
    stageW: Float,
    stageH: Float,
    scaleFactor: Float,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDrag: (Float, Float) -> Unit
) {
    val localSec = ((playheadMs - layer.startMs).coerceAtLeast(0L)) / 1000f
    val durSec = layer.durationMs.coerceAtLeast(500L) / 1000f
    val anim = AnimationMath.compute(layer.animationIn, localSec, durSec, layer.animDurationMs / 1000f)
    val finalAlpha = (anim.alpha * layer.opacity).coerceIn(0f, 1f)
    if (finalAlpha <= 0.01f) return

    val isRtl = layer.kind == TextLayerKind.URDU ||
        layer.kind == TextLayerKind.REFERENCE ||
        layer.fontChoice == FontChoice.NASTALIQ ||
        layer.text.any { it in '\u0600'..'\u06FF' }
    val align = when (layer.alignment) {
        LayerTextAlign.START -> if (isRtl) TextAlign.Start else TextAlign.Start
        LayerTextAlign.END -> if (isRtl) TextAlign.End else TextAlign.End
        LayerTextAlign.CENTER -> TextAlign.Center
    }
    val shadow = if (layer.shadowEnabled) {
        Shadow(Color.Black.copy(alpha = 0.88f), Offset(0f, 2f), layer.shadowRadius)
    } else null

    val isNastaliq = layer.fontChoice == FontChoice.NASTALIQ
    val bgMod = if (layer.bgOpacity > 0.01f) {
        Modifier
            .background(Color(layer.bgColorArgb).copy(alpha = layer.bgOpacity), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = if (isNastaliq) 10.dp else 6.dp)
    } else {
        Modifier.padding(horizontal = 8.dp, vertical = if (isNastaliq) 6.dp else 3.dp)
    }

    val selMod = if (isSelected) {
        Modifier.border(1.2.dp, EmeraldAccent, RoundedCornerShape(10.dp))
    } else Modifier

    val effectiveLineSpacing = if (isNastaliq) layer.lineSpacingMult.coerceAtLeast(1.85f) else layer.lineSpacingMult

    Box(
        modifier = Modifier
            .offset {
                val x = ((layer.posX - 0.5f) * stageW).roundToInt()
                val y = (layer.posY * stageH - 28f * scaleFactor + anim.translateYFraction * stageH).roundToInt()
                IntOffset(x, y.coerceIn(10, (stageH * 0.88f).toInt()))
            }
            .graphicsLayer {
                scaleX = anim.scale
                scaleY = anim.scale
            }
            .alpha(finalAlpha)
            .widthIn(max = (stageW * 0.86f / contextDensity()).dp)
            .pointerInput(layer.id, layer.posX, layer.posY, stageW, stageH) {
                detectDragGestures(
                    onDragStart = { onSelect() }
                ) { change, drag ->
                    change.consume()
                    val nx = (layer.posX + drag.x / stageW).coerceIn(0.14f, 0.86f)
                    val ny = (layer.posY + drag.y / stageH).coerceIn(0.10f, 0.86f)
                    onDrag(nx, ny)
                }
            }
            .clickable { onSelect() }
            .then(selMod)
            .then(bgMod)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
            Text(
                text = AnimationMath.applyTextReveal(layer.text, anim.revealFraction),
                style = TextStyle(
                    fontFamily = fontFamilyFor(layer.fontChoice),
                    fontSize = (layer.fontSizeSp * scaleFactor).sp,
                    lineHeight = (layer.fontSizeSp * effectiveLineSpacing * scaleFactor).sp,
                    letterSpacing = if (isRtl) 0.sp else layer.letterSpacingEm.sp,
                    fontWeight = if (layer.isBold && !isNastaliq) FontWeight.Bold else FontWeight.Normal,
                    color = Color(layer.textColorArgb),
                    textDirection = if (isRtl) TextDirection.Rtl else TextDirection.Ltr,
                    shadow = shadow
                ),
                textAlign = align
            )
        }
    }
}

@Composable
private fun contextDensity(): Float = androidx.compose.ui.platform.LocalDensity.current.density

@Composable
fun RealVideoTextureSurface(
    sourceKey: String,
    rawResId: Int?,
    filePath: String?,
    isPlaying: Boolean,
    speed: Float,
    muted: Boolean,
    loop: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playerHolder = remember(sourceKey) { arrayOfNulls<MediaPlayer>(1) }

    LaunchedEffect(sourceKey, isPlaying, speed, muted, loop) {
        val mp = playerHolder[0] ?: return@LaunchedEffect
        runCatching {
            mp.isLooping = loop
            val vol = if (muted) 0f else 0.7f
            mp.setVolume(vol, vol)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                mp.playbackParams = PlaybackParams().setSpeed(speed.coerceIn(0.5f, 2.0f))
            }
            if (isPlaying && !mp.isPlaying) mp.start()
            else if (!isPlaying && mp.isPlaying) mp.pause()
        }
    }

    DisposableEffect(sourceKey) {
        onDispose {
            runCatching {
                playerHolder[0]?.stop()
                playerHolder[0]?.release()
                playerHolder[0] = null
            }
        }
    }

    AndroidView(
        modifier = modifier,
        update = { },
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, w: Int, h: Int) {
                        runCatching {
                            val mp = MediaPlayer().apply {
                                if (!filePath.isNullOrBlank()) {
                                    setDataSource(filePath)
                                } else if (rawResId != null) {
                                    val afd = context.resources.openRawResourceFd(rawResId)
                                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                    afd.close()
                                }
                                setSurface(Surface(surface))
                                isLooping = loop
                                val vol = if (muted) 0f else 0.7f
                                setVolume(vol, vol)
                                setOnPreparedListener { ready ->
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        runCatching {
                                            ready.playbackParams = PlaybackParams().setSpeed(speed.coerceIn(0.5f, 2.0f))
                                        }
                                    }
                                    if (isPlaying) ready.start()
                                }
                                prepareAsync()
                            }
                            playerHolder[0] = mp
                        }
                    }
                    override fun onSurfaceTextureSizeChanged(s: SurfaceTexture, w: Int, h: Int) = Unit
                    override fun onSurfaceTextureDestroyed(s: SurfaceTexture): Boolean {
                        runCatching {
                            playerHolder[0]?.stop()
                            playerHolder[0]?.release()
                            playerHolder[0] = null
                        }
                        return true
                    }
                    override fun onSurfaceTextureUpdated(s: SurfaceTexture) = Unit
                }
            }
        }
    )
}

@Composable
fun ProceduralSceneThumbnail(
    type: ProceduralSceneType,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember(context) { SceneCanvasRenderer(context) }
    Canvas(modifier = modifier) {
        drawIntoCanvas { canvas ->
            renderer.drawProceduralScene(
                canvas = canvas.nativeCanvas,
                width = size.width.toInt().coerceAtLeast(1),
                height = size.height.toInt().coerceAtLeast(1),
                type = type,
                timeSec = 1.6f,
                progress = 0.35f
            )
        }
    }
}

fun fontFamilyFor(choice: FontChoice): FontFamily = when (choice) {
    FontChoice.NASTALIQ -> NastaliqUrduFontFamily
    FontChoice.PLAYFAIR -> PlayfairDisplayFontFamily
    FontChoice.JAKARTA -> PlusJakartaSansFontFamily
}
