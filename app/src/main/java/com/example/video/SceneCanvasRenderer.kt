package com.example.video

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.AnimationStyle
import com.example.data.model.BackgroundScene
import com.example.data.model.FontChoice
import com.example.data.model.LayerTextAlign
import com.example.data.model.ProceduralSceneType
import com.example.data.model.TextLayer
import com.example.data.model.TextLayerKind
import com.example.data.model.VideoProject
import com.example.data.model.VideoScaleMode
import com.example.data.model.VideoTimelineClip
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Multi-track native Canvas frame renderer shared by the MP4 MediaCodec exporter
 * and procedural thumbnail/frame rendering. Supports:
 *  - VideoTimelineClip FIT/FILL, rotation, offset, and transition fades
 *  - Real RTL Arabic & Nastaliq Urdu StaticLayout shaping with safe margins
 *  - Multi-layer TextLayer timing, alignment, line/letter spacing, bg opacity, shadows, and animations
 */
class SceneCanvasRenderer(private val context: Context) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val srcRect = Rect()
    private val dstRect = RectF()
    private val cardRect = RectF()
    private val path = Path()
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { isSubpixelText = true }
    private val watermarkPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { isSubpixelText = true }
    private val fontCache = mutableMapOf<Pair<FontChoice, Boolean>, Typeface>()

    private fun getTypeface(choice: FontChoice, bold: Boolean): Typeface {
        return fontCache.getOrPut(choice to bold) {
            val resId = when (choice) {
                FontChoice.NASTALIQ -> R.font.noto_nastaliq_urdu
                FontChoice.PLAYFAIR -> R.font.playfair_display
                FontChoice.JAKARTA -> R.font.plus_jakarta_sans
            }
            val base = runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull() ?: Typeface.SERIF
            if (bold && choice != FontChoice.NASTALIQ) Typeface.create(base, Typeface.BOLD) else base
        }
    }

    fun decodeSceneBitmap(scene: BackgroundScene, targetW: Int, targetH: Int): Bitmap? {
        val resId = scene.drawableRes ?: return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, bounds)
            val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, targetW, targetH)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(context.resources, resId, opts)
        }.getOrNull()
    }

    private fun calculateInSampleSize(srcW: Int, srcH: Int, reqW: Int, reqH: Int): Int {
        var inSampleSize = 1
        if (srcH > reqH || srcW > reqW) {
            val halfH = srcH / 2
            val halfW = srcW / 2
            while ((halfH / inSampleSize) >= reqH && (halfW / inSampleSize) >= reqW) {
                inSampleSize *= 2
            }
        }
        return max(1, inSampleSize)
    }

    fun renderFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        project: VideoProject,
        activeClip: VideoTimelineClip?,
        scene: BackgroundScene,
        bgBitmap: Bitmap?,
        timeMs: Long
    ) {
        val timeSec = timeMs / 1000f
        val totalDurationSec = project.durationSeconds.coerceAtLeast(1).toFloat()
        val progress = (timeSec / totalDurationSec).coerceIn(0f, 1f)

        canvas.drawColor(Color.rgb(11, 12, 14))

        // 1. Video clip background layer with FIT/FILL, rotation & offset
        if (bgBitmap != null && !bgBitmap.isRecycled) {
            drawClipBitmap(canvas, bgBitmap, width, height, activeClip, scene.isRealVideo, progress)
        } else if (scene.proceduralType != ProceduralSceneType.NONE) {
            drawProceduralScene(canvas, width, height, scene.proceduralType, timeSec, progress)
        } else {
            drawFallbackGradient(canvas, width, height)
        }

        // 2. Subtle clip transition fade-in near clip start
        if (activeClip != null && activeClip.startMs > 0L) {
            val localMs = timeMs - activeClip.startMs
            if (localMs in 0..450L) {
                val fadeAlpha = ((1f - localMs / 450f) * 180).toInt().coerceIn(0, 255)
                shapePaint.color = Color.argb(fadeAlpha, 8, 10, 12)
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), shapePaint)
            }
        }

        // 3. Restrained readability scrim
        drawAtmosphereScrim(canvas, width, height, project.overlayDarkness)

        // 4. Multi-layer TextLayer rendering sorted by layerOrder
        val layers = project.textLayers.sortedBy { it.layerOrder }
        for (layer in layers) {
            if (!layer.visible || layer.text.isBlank()) continue
            if (timeMs < layer.startMs || timeMs > layer.endMs) continue
            drawTextLayer(canvas, width, height, layer, timeMs)
        }

        // 5. Optional subtle watermark
        if (project.showWatermark && project.watermarkText.isNotBlank()) {
            drawWatermark(canvas, width, height, project)
        }
    }

    private fun drawClipBitmap(
        canvas: Canvas,
        bitmap: Bitmap,
        width: Int,
        height: Int,
        clip: VideoTimelineClip?,
        isRealVideo: Boolean,
        progress: Float
    ) {
        val bmpW = bitmap.width.toFloat()
        val bmpH = bitmap.height.toFloat()
        if (bmpW <= 0f || bmpH <= 0f) return

        val viewRatio = width.toFloat() / height.toFloat()
        val bmpRatio = bmpW / bmpH
        val scaleMode = clip?.scaleMode ?: VideoScaleMode.FILL
        val baseZoom = if (isRealVideo) 1.0f else (1.0f + 0.08f * progress)

        val drawW: Float
        val drawH: Float
        if (scaleMode == VideoScaleMode.FIT) {
            if (bmpRatio > viewRatio) {
                drawW = width.toFloat()
                drawH = drawW / bmpRatio
            } else {
                drawH = height.toFloat()
                drawW = drawH * bmpRatio
            }
        } else {
            if (bmpRatio > viewRatio) {
                drawH = height * baseZoom
                drawW = drawH * bmpRatio
            } else {
                drawW = width * baseZoom
                drawH = drawW / bmpRatio
            }
        }

        val ox = (clip?.offsetX ?: 0f) * width
        val oy = (clip?.offsetY ?: 0f) * height
        val left = (width - drawW) * 0.5f + ox
        val top = (height - drawH) * 0.5f + oy

        canvas.save()
        val rot = clip?.rotationDeg ?: 0f
        if (rot != 0f) {
            canvas.rotate(rot, width * 0.5f, height * 0.5f)
        }
        srcRect.set(0, 0, bitmap.width, bitmap.height)
        dstRect.set(left, top, left + drawW, top + drawH)
        canvas.drawBitmap(bitmap, srcRect, dstRect, bgPaint)
        canvas.restore()
    }

    private fun drawTextLayer(
        canvas: Canvas,
        width: Int,
        height: Int,
        layer: TextLayer,
        timeMs: Long
    ) {
        val localSec = ((timeMs - layer.startMs).coerceAtLeast(0L)) / 1000f
        val durSec = (layer.durationMs.coerceAtLeast(500L)) / 1000f
        val anim = AnimationMath.compute(layer.animationIn, localSec, durSec, layer.animDurationMs / 1000f)
        val alpha = (anim.alpha * layer.opacity).coerceIn(0f, 1f)
        if (alpha <= 0.01f) return

        val isRtl = layer.kind == TextLayerKind.URDU ||
            layer.kind == TextLayerKind.REFERENCE ||
            layer.fontChoice == FontChoice.NASTALIQ ||
            containsRtl(layer.text)

        val maxW = (width * 0.82f).toInt().coerceAtLeast(120)
        val displayStr = AnimationMath.applyTextReveal(layer.text, anim.revealFraction)
        val pxSize = (layer.fontSizeSp / 360f) * width

        val shadowR = if (layer.shadowEnabled) layer.shadowRadius * (width / 720f) else 0f
        val baseColor = layer.textColorArgb.toInt()
        textPaint.apply {
            typeface = getTypeface(layer.fontChoice, layer.isBold)
            textSize = pxSize
            color = baseColor
            letterSpacing = if (isRtl) 0f else layer.letterSpacingEm
            setShadowLayer(shadowR, 0f, shadowR * 0.3f, Color.argb(205, 0, 0, 0))
        }

        val layoutAlign = when (layer.alignment) {
            LayerTextAlign.START -> if (isRtl) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_NORMAL
            LayerTextAlign.END -> if (isRtl) Layout.Alignment.ALIGN_NORMAL else Layout.Alignment.ALIGN_OPPOSITE
            LayerTextAlign.CENTER -> Layout.Alignment.ALIGN_CENTER
        }

        val effectiveLineSpacing = if (layer.fontChoice == FontChoice.NASTALIQ) {
            layer.lineSpacingMult.coerceAtLeast(1.85f)
        } else layer.lineSpacingMult

        val dir = if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.FIRSTSTRONG_LTR
        val layout = StaticLayout.Builder
            .obtain(displayStr, 0, displayStr.length, textPaint, maxW)
            .setAlignment(layoutAlign)
            .setLineSpacing(0f, effectiveLineSpacing)
            .setIncludePad(true)
            .setTextDirection(dir)
            .build()

        val cx = width * layer.posX.coerceIn(0.14f, 0.86f)
        val cy = height * layer.posY.coerceIn(0.10f, 0.88f) + anim.translateYFraction * height

        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(anim.scale, anim.scale)

        val layerAlphaInt = (alpha * 255).toInt().coerceIn(0, 255)
        if (layerAlphaInt < 255) {
            canvas.saveLayerAlpha(
                -width.toFloat(), -height.toFloat(), width.toFloat(), height.toFloat(), layerAlphaInt
            )
        }

        // Optional clean background pill/glass card behind text layer (extra vertical room for Nastaliq)
        if (layer.bgOpacity > 0.01f) {
            val padX = width * 0.048f
            val padY = if (layer.fontChoice == FontChoice.NASTALIQ) width * 0.036f else width * 0.024f
            cardRect.set(
                -layout.width * 0.5f - padX,
                -layout.height * 0.5f - padY,
                layout.width * 0.5f + padX,
                layout.height * 0.5f + padY
            )
            val bg = layer.bgColorArgb.toInt()
            shapePaint.color = Color.argb((layer.bgOpacity.coerceIn(0f, 1f) * 255).toInt(), Color.red(bg), Color.green(bg), Color.blue(bg))
            canvas.drawRoundRect(cardRect, width * 0.028f, width * 0.028f, shapePaint)
        }

        canvas.translate(-layout.width * 0.5f, -layout.height * 0.5f)
        layout.draw(canvas)

        if (layerAlphaInt < 255) canvas.restore()
        canvas.restore()
    }

    private fun drawFallbackGradient(canvas: Canvas, width: Int, height: Int) {
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(Color.rgb(18, 22, 26), Color.rgb(10, 12, 14), Color.rgb(14, 24, 20)),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)
        overlayPaint.shader = null
    }

    fun drawProceduralScene(
        canvas: Canvas,
        width: Int,
        height: Int,
        type: ProceduralSceneType,
        timeSec: Float,
        progress: Float
    ) {
        val wf = width.toFloat()
        val hf = height.toFloat()
        when (type) {
            ProceduralSceneType.RAIN_CLOUDS -> drawRainClouds(canvas, wf, hf, timeSec)
            ProceduralSceneType.MOUNTAINS_DAWN -> drawMountainsDawn(canvas, wf, hf, timeSec)
            ProceduralSceneType.BIRDS_DUSK -> drawBirdsDusk(canvas, wf, hf, timeSec)
            ProceduralSceneType.NIGHT_LANTERNS -> drawNightLanterns(canvas, wf, hf, timeSec)
            ProceduralSceneType.EMERALD_STREAM -> drawEmeraldStream(canvas, wf, hf, timeSec)
            ProceduralSceneType.NONE -> drawFallbackGradient(canvas, width, height)
        }
        overlayPaint.shader = RadialGradient(
            wf * 0.5f, hf * (0.45f - 0.03f * progress), max(wf, hf) * 0.85f,
            Color.argb(0, 0, 0, 0),
            Color.argb(110, 6, 8, 10),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, wf, hf, overlayPaint)
        overlayPaint.shader = null
    }

    private fun drawRainClouds(canvas: Canvas, w: Float, h: Float, t: Float) {
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.rgb(12, 18, 22), Color.rgb(18, 30, 34), Color.rgb(8, 13, 15)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, overlayPaint)
        overlayPaint.shader = null

        for (i in 0 until 5) {
            val cy = h * (0.12f + i * 0.08f)
            val cx = ((w * 0.25f * i + t * (12f + i * 3f)) % (w * 1.6f)) - w * 0.3f
            val rx = w * 0.38f
            val ry = h * 0.06f
            overlayPaint.shader = RadialGradient(
                cx, cy, rx,
                Color.argb(45, 160, 185, 195), Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
            canvas.save()
            canvas.scale(1f, ry / rx, cx, cy)
            canvas.drawCircle(cx, cy, rx, overlayPaint)
            canvas.restore()
            overlayPaint.shader = null
        }

        strokePaint.color = Color.argb(80, 195, 215, 222)
        for (i in 0 until 80) {
            val seed = (i * 73.17f) % 100f
            val speed = 600f + (i % 5) * 130f
            val x = ((seed / 100f) * w * 1.15f - t * 24f + w * 4f) % w
            val y = ((i * 59.3f + t * speed) % (h + 120f)) - 60f
            val len = 24f + (i % 4) * 12f
            strokePaint.strokeWidth = if (i % 3 == 0) 2.0f else 1.2f
            canvas.drawLine(x, y, x - len * 0.1f, y + len, strokePaint)
        }
    }

    private fun drawMountainsDawn(canvas: Canvas, w: Float, h: Float, t: Float) {
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.rgb(12, 24, 28), Color.rgb(28, 52, 48), Color.rgb(160, 130, 82), Color.rgb(10, 22, 18)),
            floatArrayOf(0f, 0.38f, 0.62f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, overlayPaint)
        overlayPaint.shader = null

        val sunY = h * (0.56f - 0.014f * sin(t * 0.2f))
        overlayPaint.shader = RadialGradient(
            w * 0.52f, sunY, w * 0.42f,
            intArrayOf(Color.argb(170, 242, 210, 140), Color.argb(50, 212, 174, 96), Color.TRANSPARENT),
            floatArrayOf(0f, 0.4f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawCircle(w * 0.52f, sunY, w * 0.42f, overlayPaint)
        overlayPaint.shader = null

        listOf(
            Triple(0.60f, Color.rgb(22, 40, 36), 18f),
            Triple(0.70f, Color.rgb(14, 28, 24), 26f),
            Triple(0.81f, Color.rgb(8, 16, 14), 34f)
        ).forEachIndexed { idx, (baseYFrac, color, amp) ->
            path.reset()
            val baseY = h * baseYFrac
            path.moveTo(0f, h)
            val steps = 20
            for (s in 0..steps) {
                val px = (s.toFloat() / steps) * w
                val shift = t * (4f + idx * 2f) * 0.015f
                val ridge = sin(s * 0.55f + idx * 2.1f + shift) * (h * 0.045f) + cos(s * 1.15f + idx * 1.4f) * amp
                path.lineTo(px, baseY - ridge)
            }
            path.lineTo(w, h)
            path.close()
            shapePaint.color = color
            canvas.drawPath(path, shapePaint)
        }
    }

    private fun drawBirdsDusk(canvas: Canvas, w: Float, h: Float, t: Float) {
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.rgb(12, 22, 28), Color.rgb(34, 48, 52), Color.rgb(168, 122, 72), Color.rgb(24, 22, 20), Color.rgb(8, 12, 12)),
            floatArrayOf(0f, 0.34f, 0.65f, 0.80f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, overlayPaint)
        overlayPaint.shader = null

        strokePaint.color = Color.rgb(12, 14, 16)
        strokePaint.strokeCap = Paint.Cap.ROUND
        for (b in 0 until 8) {
            val bx = ((b * 97f + t * (48f + (b % 3) * 14f)) % (w + 140f)) - 70f
            val by = h * (0.24f + (b % 5) * 0.055f) + sin(t * 1.2f + b) * 12f
            val wingSpan = 15f + (b % 3) * 6f
            val flap = sin(t * 5.0f + b * 1.7f) * (wingSpan * 0.42f)
            strokePaint.strokeWidth = 3.0f - (b % 3) * 0.5f
            path.reset()
            path.moveTo(bx - wingSpan, by - flap)
            path.quadTo(bx - wingSpan * 0.45f, by - flap * 0.9f - 4f, bx, by)
            path.quadTo(bx + wingSpan * 0.45f, by - flap * 0.9f - 4f, bx + wingSpan, by - flap)
            canvas.drawPath(path, strokePaint)
        }
    }

    private fun drawNightLanterns(canvas: Canvas, w: Float, h: Float, t: Float) {
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.rgb(6, 12, 14), Color.rgb(12, 26, 24), Color.rgb(6, 10, 11)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, overlayPaint)
        overlayPaint.shader = null

        for (i in 0 until 52) {
            val sx = ((i * 197.3f) % 1000f) / 1000f * w
            val sy = ((i * 131.7f) % 1000f) / 1000f * h * 0.72f
            val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(t * (1.5f + (i % 4) * 0.5f) + i))
            shapePaint.color = Color.argb((twinkle * 200).toInt(), 240, 224, 185)
            canvas.drawCircle(sx, sy, 1.4f + (i % 3) * 0.8f, shapePaint)
        }

        val mx = w * 0.76f
        val my = h * 0.16f
        val mr = w * 0.075f
        shapePaint.color = Color.rgb(228, 206, 148)
        canvas.drawCircle(mx, my, mr, shapePaint)
        shapePaint.color = Color.rgb(8, 16, 18)
        canvas.drawCircle(mx - mr * 0.32f, my - mr * 0.18f, mr * 0.88f, shapePaint)
    }

    private fun drawEmeraldStream(canvas: Canvas, w: Float, h: Float, t: Float) {
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.rgb(8, 24, 24), Color.rgb(16, 48, 44), Color.rgb(18, 56, 50), Color.rgb(8, 18, 18)),
            floatArrayOf(0f, 0.35f, 0.72f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, overlayPaint)
        overlayPaint.shader = null

        for (i in 0 until 20) {
            val ry = ((i * h / 20f) + t * (26f + (i % 3) * 12f)) % h
            val rw = w * (0.25f + 0.28f * (0.5f + 0.5f * sin(i * 1.4f + t)))
            val rx = w * (0.5f + 0.22f * sin(i * 2.1f + t * 0.4f))
            val alpha = (20 + 28 * (0.5f + 0.5f * sin(t * 2f + i))).toInt()
            strokePaint.color = Color.argb(alpha, 142, 208, 190)
            strokePaint.strokeWidth = 2.4f
            canvas.drawLine(rx - rw * 0.5f, ry, rx + rw * 0.5f, ry, strokePaint)
        }
    }

    private fun drawAtmosphereScrim(canvas: Canvas, width: Int, height: Int, darkness: Float) {
        val alphaBase = (darkness.coerceIn(0f, 0.85f) * 255).toInt()
        val edgeAlpha = (alphaBase * 1.3f).toInt().coerceIn(0, 235)
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(
                Color.argb(edgeAlpha, 6, 8, 10),
                Color.argb(alphaBase, 8, 10, 12),
                Color.argb(alphaBase, 8, 10, 12),
                Color.argb(edgeAlpha, 5, 7, 9)
            ),
            floatArrayOf(0f, 0.26f, 0.72f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)
        overlayPaint.shader = null
    }

    private fun drawWatermark(canvas: Canvas, width: Int, height: Int, project: VideoProject) {
        watermarkPaint.apply {
            typeface = getTypeface(FontChoice.JAKARTA, false)
            textSize = width * 0.022f
            color = Color.argb(145, 240, 242, 245)
            letterSpacing = 0.08f
            setShadowLayer(3f, 0f, 1f, Color.argb(160, 0, 0, 0))
        }
        val text = project.watermarkText.trim()
        val textW = watermarkPaint.measureText(text)
        val y = height * project.watermarkPositionY.coerceIn(0.08f, 0.94f)
        canvas.drawText(text, (width - textW) * 0.5f, y, watermarkPaint)
    }

    private fun containsRtl(text: String): Boolean {
        return text.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' || it in '\uFB50'..'\uFDFF' }
    }
}

data class AnimationFrameState(
    val alpha: Float = 1f,
    val translateYFraction: Float = 0f,
    val scale: Float = 1f,
    val revealFraction: Float = 1f
)

object AnimationMath {

    fun compute(
        style: AnimationStyle,
        timeSec: Float,
        totalDurationSec: Float,
        animDurationSec: Float = 0.9f
    ): AnimationFrameState {
        val dur = animDurationSec.coerceIn(0.3f, 3.0f)
        val fadeOutWindow = min(dur, max(0.35f, totalDurationSec * 0.25f))
        val fadeOut = if (totalDurationSec > 1.8f && timeSec > totalDurationSec - fadeOutWindow) {
            ((totalDurationSec - timeSec) / fadeOutWindow).coerceIn(0f, 1f)
        } else {
            1f
        }

        return when (style) {
            AnimationStyle.NONE -> AnimationFrameState(alpha = 1f)
            AnimationStyle.FADE_IN -> {
                val enter = smoothStep((timeSec / dur).coerceIn(0f, 1f))
                AnimationFrameState(alpha = enter * fadeOut)
            }
            AnimationStyle.SLIDE_UP -> {
                val enter = smoothStep((timeSec / dur).coerceIn(0f, 1f))
                AnimationFrameState(
                    alpha = enter * fadeOut,
                    translateYFraction = (1f - enter) * 0.045f
                )
            }
            AnimationStyle.ZOOM_REVEAL -> {
                val enter = smoothStep((timeSec / dur).coerceIn(0f, 1f))
                val slowDrift = 1f + (timeSec / max(1f, totalDurationSec)) * 0.03f
                AnimationFrameState(
                    alpha = enter * fadeOut,
                    scale = (0.93f + 0.07f * enter) * slowDrift
                )
            }
            AnimationStyle.TYPEWRITER -> {
                val reveal = (timeSec / min(3.8f, max(1.8f, totalDurationSec * 0.35f))).coerceIn(0f, 1f)
                AnimationFrameState(alpha = fadeOut, revealFraction = max(0.08f, reveal))
            }
            AnimationStyle.PULSE_GLOW -> {
                val enter = smoothStep((timeSec / dur).coerceIn(0f, 1f))
                val breathe = 1f + 0.015f * sin(timeSec * 1.4f * PI.toFloat() * 0.5f)
                AnimationFrameState(alpha = enter * fadeOut, scale = breathe)
            }
        }
    }

    fun applyTextReveal(text: String, fraction: Float): String {
        if (fraction >= 0.999f || text.isEmpty()) return text
        val words = text.split(" ")
        val keep = max(1, (words.size * fraction).toInt())
        return words.take(keep).joinToString(" ")
    }

    private fun smoothStep(x: Float): Float = x * x * (3f - 2f * x)
}
