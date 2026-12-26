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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.model.AmbientSound
import com.example.data.model.BackgroundScene
import com.example.data.model.FontChoice
import com.example.data.model.LanguageMode
import com.example.data.model.ProceduralSceneType
import com.example.data.model.TextStylePreset
import com.example.data.model.VideoProject
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NastaliqUrduFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.video.AmbientAudioGenerator
import com.example.video.AnimationMath
import com.example.video.SceneCanvasRenderer
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.roundToInt

/**
 * Live 9:16 vertical WYSIWYG stage matching our native MediaCodec MP4 export engine.
 * Supports Ken Burns motion on bundled artwork, animated procedural Canvas scenes,
 * real TextureView MediaPlayer playback for imported videos (with trim & speed),
 * live ambient audio preview, and touch-drag text positioning.
 */
@Composable
fun VideoPreviewStage(
    project: VideoProject,
    scene: BackgroundScene,
    isPlaying: Boolean,
    enableTextDrag: Boolean = false,
    onTextPositionChanged: ((Float, Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember(context) { SceneCanvasRenderer(context) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    // Advance playback clock when preview is running
    LaunchedEffect(isPlaying, project.durationSeconds, project.videoSpeed) {
        if (!isPlaying) return@LaunchedEffect
        val stepMs = 33L
        while (true) {
            delay(stepMs)
            val delta = (stepMs / 1000f) * (if (scene.isImported) 1f else project.videoSpeed)
            val next = elapsedSec + delta
            elapsedSec = if (next >= project.durationSeconds) 0f else next
        }
    }

    // Live ambient or custom audio preview when playing
    DisposableEffect(isPlaying, project.ambientSound, project.audioVolume, project.customAudioUri) {
        var ambientTrack: AudioTrack? = null
        var customPlayer: MediaPlayer? = null
        if (isPlaying) {
            if (project.ambientSound == AmbientSound.CUSTOM && !project.customAudioUri.isNullOrBlank()) {
                val f = File(project.customAudioUri)
                if (f.exists()) {
                    customPlayer = runCatching {
                        MediaPlayer().apply {
                            setDataSource(f.absolutePath)
                            isLooping = true
                            setVolume(project.audioVolume, project.audioVolume)
                            prepare()
                            start()
                        }
                    }.getOrNull()
                }
            } else if (project.ambientSound != AmbientSound.NONE) {
                ambientTrack = AmbientAudioGenerator.createLoopingPreviewTrack(
                    project.ambientSound,
                    project.audioVolume
                )
            }
        }
        onDispose {
            runCatching { ambientTrack?.stop(); ambientTrack?.release() }
            runCatching { customPlayer?.stop(); customPlayer?.release() }
        }
    }

    val totalDuration = project.durationSeconds.coerceAtLeast(1).toFloat()
    val progress = (elapsedSec / totalDuration).coerceIn(0f, 1f)
    val anim = AnimationMath.compute(project.animationStyle, elapsedSec, totalDuration)

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF06150F))
            .border(1.dp, Color(0xFF285544), RoundedCornerShape(22.dp))
    ) {
        val stageW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val stageH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // 1. Background layer
        when {
            scene.isImported && !scene.videoUri.isNullOrBlank() -> {
                ImportedVideoTexturePreview(
                    videoPath = scene.videoUri,
                    isPlaying = isPlaying,
                    speed = project.videoSpeed,
                    trimStartMs = project.trimStartMs,
                    trimEndMs = project.trimEndMs,
                    modifier = Modifier.fillMaxSize()
                )
            }
            scene.drawableRes != null -> {
                val previewPainter = if (LocalInspectionMode.current) painterResource(scene.drawableRes) else null
                val zoom = 1.0f + 0.11f * progress
                AsyncImage(
                    model = scene.drawableRes,
                    contentDescription = scene.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                            translationX = (progress - 0.5f) * stageW * 0.03f
                            translationY = -(progress - 0.5f) * stageH * 0.02f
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
                            timeSec = elapsedSec,
                            progress = progress
                        )
                    }
                }
            }
        }

        // 2. Gradient scrim & Classic Gold decorative border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = (project.overlayDarkness * 1.15f).coerceIn(0f, 0.9f)),
                            Color.Black.copy(alpha = project.overlayDarkness.coerceIn(0f, 0.85f)),
                            Color.Black.copy(alpha = (project.overlayDarkness * 1.25f).coerceIn(0f, 0.92f))
                        )
                    )
                )
        )

        if (project.textStylePreset == TextStylePreset.CLASSIC_GOLD) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
                    .border(
                        width = 0.8.dp,
                        color = Color(project.accentColorArgb).copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp)
                    )
            )
        }

        // 3. Typography Overlay (Draggable in Editor mode)
        val mainTextColor = Color(project.textColorArgb)
        val accentColor = Color(project.accentColorArgb)
        val shadow = if (project.shadowEnabled) {
            Shadow(
                color = if (project.textStylePreset == TextStylePreset.CINEMATIC_GLOW) {
                    accentColor.copy(alpha = 0.8f)
                } else {
                    Color.Black.copy(alpha = 0.85f)
                },
                offset = Offset(0f, 2f),
                blurRadius = project.shadowRadius
            )
        } else null

        val showArabic = project.languageMode in setOf(
            LanguageMode.ARABIC_ENGLISH, LanguageMode.ARABIC_URDU,
            LanguageMode.TRILINGUAL, LanguageMode.ARABIC_ONLY
        ) && project.arabicText.isNotBlank()

        val showUrdu = project.languageMode in setOf(
            LanguageMode.ARABIC_URDU, LanguageMode.TRILINGUAL, LanguageMode.URDU_ONLY
        ) && project.urduText.isNotBlank()

        val showEnglish = project.languageMode in setOf(
            LanguageMode.ARABIC_ENGLISH, LanguageMode.TRILINGUAL, LanguageMode.ENGLISH_ONLY
        ) && project.englishText.isNotBlank()

        val cardBgModifier = when (project.textStylePreset) {
            TextStylePreset.GLASS_CARD -> Modifier
                .background(Color(0x8006100D), RoundedCornerShape(16.dp))
                .border(0.8.dp, accentColor.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
            TextStylePreset.EMERALD_BANNER -> Modifier
                .background(Color(0xB308241A), RoundedCornerShape(16.dp))
                .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
            else -> Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
        }

        val scaleFactor = (stageW / 320f).coerceIn(0.45f, 1.35f) * project.textScale
        val dragModifier = if (enableTextDrag && onTextPositionChanged != null) {
            Modifier.pointerInput(project.textPositionX, project.textPositionY, stageW, stageH) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val newX = (project.textPositionX + dragAmount.x / stageW).coerceIn(0.2f, 0.8f)
                    val newY = (project.textPositionY + dragAmount.y / stageH).coerceIn(0.2f, 0.78f)
                    onTextPositionChanged(newX, newY)
                }
            }
        } else {
            Modifier
        }

        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .align(Alignment.TopCenter)
                .offset {
                    val xPx = ((project.textPositionX - 0.5f) * stageW).roundToInt()
                    val yPx = (project.textPositionY * stageH - stageH * 0.22f + anim.translateYFraction * stageH).roundToInt()
                    IntOffset(xPx, yPx.coerceIn(24, (stageH * 0.65f).toInt()))
                }
                .graphicsLayer {
                    scaleX = anim.scale
                    scaleY = anim.scale
                }
                .alpha(anim.alpha.coerceIn(0f, 1f))
                .then(dragModifier)
                .then(cardBgModifier),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (project.showBismillah) {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        style = TextStyle(
                            fontFamily = fontFamilyFor(project.arabicFont),
                            fontSize = (12.5f * scaleFactor).sp,
                            color = accentColor,
                            textDirection = TextDirection.Rtl,
                            shadow = shadow
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height((6 * scaleFactor).dp))
                }

                if (showArabic) {
                    Text(
                        text = AnimationMath.applyTextReveal(project.arabicText, anim.revealFraction),
                        style = TextStyle(
                            fontFamily = fontFamilyFor(project.arabicFont),
                            fontSize = (21f * scaleFactor).sp,
                            lineHeight = (30f * scaleFactor).sp,
                            fontWeight = FontWeight.Normal,
                            color = if (project.textStylePreset == TextStylePreset.CLASSIC_GOLD) accentColor else mainTextColor,
                            textDirection = TextDirection.Rtl,
                            shadow = shadow
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                if (showArabic && (showUrdu || showEnglish)) {
                    Spacer(Modifier.height((8 * scaleFactor).dp))
                    GoldOrnamentalDivider(
                        width = (88 * scaleFactor).coerceIn(48f, 120f).dp,
                        color = accentColor
                    )
                    Spacer(Modifier.height((8 * scaleFactor).dp))
                }

                if (showUrdu) {
                    Text(
                        text = AnimationMath.applyTextReveal(project.urduText, anim.revealFraction),
                        style = TextStyle(
                            fontFamily = NastaliqUrduFontFamily,
                            fontSize = (13.5f * scaleFactor).sp,
                            lineHeight = (23f * scaleFactor).sp,
                            color = mainTextColor,
                            textDirection = TextDirection.Rtl,
                            shadow = shadow
                        ),
                        textAlign = TextAlign.Center
                    )
                    if (showEnglish) Spacer(Modifier.height((7 * scaleFactor).dp))
                }

                if (showEnglish) {
                    Text(
                        text = AnimationMath.applyTextReveal(project.englishText, anim.revealFraction),
                        style = TextStyle(
                            fontFamily = fontFamilyFor(project.translationFont),
                            fontSize = (11.5f * scaleFactor).sp,
                            lineHeight = (16.5f * scaleFactor).sp,
                            color = mainTextColor.copy(alpha = 0.96f),
                            shadow = shadow
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                if (project.referenceText.isNotBlank()) {
                    Spacer(Modifier.height((8 * scaleFactor).dp))
                    Text(
                        text = project.referenceText,
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = (8.5f * scaleFactor).sp,
                            letterSpacing = 0.6.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor,
                            shadow = shadow
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 4. Watermark overlay
        if (project.showWatermark && project.watermarkText.isNotBlank()) {
            Text(
                text = project.watermarkText,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = (8.5f * (stageW / 320f).coerceIn(0.6f, 1.3f)).sp,
                    letterSpacing = 1.2.sp,
                    color = accentColor.copy(alpha = 0.72f),
                    shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(0f, 1f), 4f)
                ),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset {
                        IntOffset(0, (project.watermarkPositionY * stageH).roundToInt())
                    }
            )
        }
    }
}

@Composable
private fun ImportedVideoTexturePreview(
    videoPath: String,
    isPlaying: Boolean,
    speed: Float,
    trimStartMs: Long,
    trimEndMs: Long,
    modifier: Modifier = Modifier
) {
    val playerHolder = remember { arrayOfNulls<MediaPlayer>(1) }

    LaunchedEffect(isPlaying, speed) {
        val player = playerHolder[0] ?: return@LaunchedEffect
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                player.playbackParams = PlaybackParams().setSpeed(speed.coerceIn(0.5f, 2.0f))
            }
            if (isPlaying && !player.isPlaying) player.start()
            else if (!isPlaying && player.isPlaying) player.pause()
        }
    }

    LaunchedEffect(isPlaying, trimStartMs, trimEndMs) {
        if (!isPlaying) return@LaunchedEffect
        while (true) {
            delay(200L)
            val player = playerHolder[0] ?: continue
            runCatching {
                val pos = player.currentPosition.toLong()
                if (trimEndMs > trimStartMs + 500L && (pos >= trimEndMs || pos < trimStartMs)) {
                    player.seekTo(trimStartMs.toInt())
                }
            }
        }
    }

    DisposableEffect(videoPath) {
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
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, w: Int, h: Int) {
                        runCatching {
                            val mp = MediaPlayer().apply {
                                setDataSource(videoPath)
                                setSurface(Surface(surface))
                                isLooping = true
                                setVolume(0f, 0f) // Audio controlled by editor track
                                setOnPreparedListener { ready ->
                                    if (trimStartMs > 0) ready.seekTo(trimStartMs.toInt())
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
    FontChoice.AMIRI -> AmiriFontFamily
    FontChoice.CAIRO -> CairoFontFamily
    FontChoice.NASTALIQ -> NastaliqUrduFontFamily
    FontChoice.PLAYFAIR -> PlayfairDisplayFontFamily
    FontChoice.JAKARTA -> PlusJakartaSansFontFamily
}
