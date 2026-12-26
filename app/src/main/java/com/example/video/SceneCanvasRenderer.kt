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
import com.example.data.model.LanguageMode
import com.example.data.model.ProceduralSceneType
import com.example.data.model.TextStylePreset
import com.example.data.model.VideoProject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * High-quality, low-allocation Canvas frame renderer shared by the MP4 MediaCodec exporter
 * and procedural scene thumbnail/frame generators. Supports RTL Arabic, Nastaliq Urdu,
 * Ken Burns pan/zoom, procedural animated atmospheres, shadows, and time-based animations.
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

    private val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { isSubpixelText = true }
    private val urduPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { isSubpixelText = true }
    private val englishPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { isSubpixelText = true }
    private val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { isSubpixelText = true }
    private val watermarkPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { isSubpixelText = true }

    private val fontCache = mutableMapOf<FontChoice, Typeface>()

    private fun getTypeface(choice: FontChoice): Typeface {
        return fontCache.getOrPut(choice) {
            val resId = when (choice) {
                FontChoice.AMIRI -> R.font.amiri
                FontChoice.CAIRO -> R.font.cairo
                FontChoice.NASTALIQ -> R.font.noto_nastaliq_urdu
                FontChoice.PLAYFAIR -> R.font.playfair_display
                FontChoice.JAKARTA -> R.font.plus_jakarta_sans
            }
            runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull() ?: Typeface.SERIF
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
                inPreferredConfig = Bitmap.Config.RGB_565 // Saves 50% RAM for low-RAM devices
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

    /**
     * Renders a complete 9:16 vertical frame onto [canvas].
     * @param timeSec Elapsed video time in seconds
     * @param totalDurationSec Total video length in seconds
     * @param bgBitmap Pre-decoded bundled image OR current imported video frame bitmap
     */
    fun renderFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        project: VideoProject,
        scene: BackgroundScene,
        bgBitmap: Bitmap?,
        timeSec: Float,
        totalDurationSec: Float
    ) {
        val progress = if (totalDurationSec > 0f) (timeSec / totalDurationSec).coerceIn(0f, 1f) else 0f

        // 1. Background layer
        canvas.drawColor(Color.rgb(5, 12, 9))
        if (bgBitmap != null && !bgBitmap.isRecycled) {
            drawKenBurnsBitmap(canvas, bgBitmap, width, height, progress, scene.isImported)
        } else if (scene.proceduralType != ProceduralSceneType.NONE) {
            drawProceduralScene(canvas, width, height, scene.proceduralType, timeSec, progress)
        } else {
            drawFallbackGradient(canvas, width, height)
        }

        // 2. Atmospheric vignette + darkness scrim for legible typography
        drawAtmosphereScrim(canvas, width, height, project.overlayDarkness, project.textStylePreset)

        // 3. Subtle floating golden dust motes for cinematic polish
        drawSubtleMotes(canvas, width, height, timeSec, project.accentColorArgb.toInt())

        // 4. Text Animation parameters
        val anim = AnimationMath.compute(project.animationStyle, timeSec, totalDurationSec)

        // 5. Typography overlay block (Bismillah, Arabic, Urdu, English, Reference)
        drawTextBlock(canvas, width, height, project, anim)

        // 6. Optional watermark
        if (project.showWatermark && project.watermarkText.isNotBlank()) {
            drawWatermark(canvas, width, height, project)
        }
    }

    private fun drawKenBurnsBitmap(
        canvas: Canvas,
        bitmap: Bitmap,
        width: Int,
        height: Int,
        progress: Float,
        isImportedVideo: Boolean
    ) {
        val bmpW = bitmap.width.toFloat()
        val bmpH = bitmap.height.toFloat()
        if (bmpW <= 0f || bmpH <= 0f) return

        val viewRatio = width.toFloat() / height.toFloat()
        val bmpRatio = bmpW / bmpH

        val baseZoom = if (isImportedVideo) 1.0f else (1.0f + 0.11f * progress)
        val driftX = if (isImportedVideo) 0f else (0.025f * (progress - 0.5f))
        val driftY = if (isImportedVideo) 0f else (-0.02f * (progress - 0.5f))

        var drawW: Float
        var drawH: Float
        if (bmpRatio > viewRatio) {
            drawH = height * baseZoom
            drawW = drawH * bmpRatio
        } else {
            drawW = width * baseZoom
            drawH = drawW / bmpRatio
        }

        val left = (width - drawW) * 0.5f + driftX * width
        val top = (height - drawH) * 0.5f + driftY * height
        srcRect.set(0, 0, bitmap.width, bitmap.height)
        dstRect.set(left, top, left + drawW, top + drawH)
        canvas.drawBitmap(bitmap, srcRect, dstRect, bgPaint)
    }

    private fun drawFallbackGradient(canvas: Canvas, width: Int, height: Int) {
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(Color.rgb(6, 30, 22), Color.rgb(4, 14, 11), Color.rgb(8, 26, 20)),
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
        // Subtle zoom vignette
        overlayPaint.shader = RadialGradient(
            wf * 0.5f, hf * (0.45f - 0.03f * progress), max(wf, hf) * 0.8f,
            Color.argb(0, 0, 0, 0),
            Color.argb(115, 2, 8, 6),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, wf, hf, overlayPaint)
        overlayPaint.shader = null
    }

    private fun drawRainClouds(canvas: Canvas, w: Float, h: Float, t: Float) {
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.rgb(8, 19, 22), Color.rgb(12, 33, 35), Color.rgb(4, 13, 12)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, overlayPaint)
        overlayPaint.shader = null

        // Drifting misty cloud bands
        for (i in 0 until 6) {
            val cy = h * (0.10f + i * 0.075f)
            val cx = ((w * 0.25f * i + t * (12f + i * 3f)) % (w * 1.6f)) - w * 0.3f
            val rx = w * (0.35f + (i % 3) * 0.1f)
            val ry = h * 0.06f
            overlayPaint.shader = RadialGradient(
                cx, cy, rx,
                Color.argb(50, 140, 175, 170), Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
            canvas.save()
            canvas.scale(1f, ry / rx, cx, cy)
            canvas.drawCircle(cx, cy, rx, overlayPaint)
            canvas.restore()
            overlayPaint.shader = null
        }

        // Falling silver rain streaks
        strokePaint.color = Color.argb(85, 195, 222, 218)
        for (i in 0 until 85) {
            val seed = (i * 73.17f) % 100f
            val speed = 620f + (i % 5) * 140f
            val x = ((seed / 100f) * w * 1.15f - t * 28f + w * 4f) % w
            val y = ((i * 59.3f + t * speed) % (h + 120f)) - 60f
            val len = 26f + (i % 4) * 14f
            strokePaint.strokeWidth = if (i % 3 == 0) 2.1f else 1.2f
            canvas.drawLine(x, y, x - len * 0.12f, y + len, strokePaint)
        }
    }

    private fun drawMountainsDawn(canvas: Canvas, w: Float, h: Float, t: Float) {
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(
                Color.rgb(9, 28, 25),
                Color.rgb(24, 58, 46),
                Color.rgb(168, 134, 72),
                Color.rgb(12, 34, 24)
            ),
            floatArrayOf(0f, 0.38f, 0.62f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, overlayPaint)
        overlayPaint.shader = null

        // Glowing dawn sun orb
        val sunY = h * (0.56f - 0.015f * sin(t * 0.2f))
        overlayPaint.shader = RadialGradient(
            w * 0.52f, sunY, w * 0.42f,
            intArrayOf(Color.argb(180, 248, 214, 136), Color.argb(55, 224, 175, 86), Color.TRANSPARENT),
            floatArrayOf(0f, 0.4f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawCircle(w * 0.52f, sunY, w * 0.42f, overlayPaint)
        overlayPaint.shader = null

        // Layered mountain silhouettes
        val layers = listOf(
            Triple(0.60f, Color.rgb(20, 48, 38), 18f),
            Triple(0.70f, Color.rgb(12, 34, 26), 28f),
            Triple(0.81f, Color.rgb(6, 20, 15), 36f)
        )
        layers.forEachIndexed { idx, (baseYFrac, color, amp) ->
            path.reset()
            val baseY = h * baseYFrac
            path.moveTo(0f, h)
            val steps = 20
            for (s in 0..steps) {
                val px = (s.toFloat() / steps) * w
                val shift = t * (4f + idx * 2f) * 0.015f
                val ridge = sin(s * 0.55f + idx * 2.1f + shift) * (h * 0.045f) +
                    cos(s * 1.15f + idx * 1.4f) * amp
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
            intArrayOf(
                Color.rgb(10, 26, 30),
                Color.rgb(28, 52, 48),
                Color.rgb(185, 128, 66),
                Color.rgb(34, 28, 22),
                Color.rgb(6, 16, 13)
            ),
            floatArrayOf(0f, 0.34f, 0.65f, 0.80f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, overlayPaint)
        overlayPaint.shader = null

        // Subtle warm clouds
        for (i in 0 until 4) {
            val cx = ((w * 0.3f * i + t * 14f) % (w * 1.5f)) - w * 0.25f
            val cy = h * (0.28f + i * 0.09f)
            overlayPaint.shader = RadialGradient(
                cx, cy, w * 0.32f,
                Color.argb(48, 240, 195, 132), Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, w * 0.32f, overlayPaint)
            overlayPaint.shader = null
        }

        // Gliding silhouetted birds
        strokePaint.color = Color.rgb(10, 14, 13)
        strokePaint.strokeCap = Paint.Cap.ROUND
        for (b in 0 until 9) {
            val bx = ((b * 97f + t * (48f + (b % 3) * 14f)) % (w + 140f)) - 70f
            val by = h * (0.22f + (b % 5) * 0.055f) + sin(t * 1.2f + b) * 12f
            val wingSpan = 16f + (b % 3) * 7f
            val flap = sin(t * 5.2f + b * 1.7f) * (wingSpan * 0.45f)
            strokePaint.strokeWidth = 3.2f - (b % 3) * 0.5f
            path.reset()
            path.moveTo(bx - wingSpan, by - flap)
            path.quadTo(bx - wingSpan * 0.45f, by - flap * 0.9f - 4f, bx, by)
            path.quadTo(bx + wingSpan * 0.45f, by - flap * 0.9f - 4f, bx + wingSpan, by - flap)
            canvas.drawPath(path, strokePaint)
        }

        // Distant horizon hills
        shapePaint.color = Color.rgb(7, 17, 13)
        path.reset()
        path.moveTo(0f, h)
        path.lineTo(0f, h * 0.78f)
        path.quadTo(w * 0.3f, h * 0.73f, w * 0.62f, h * 0.79f)
        path.quadTo(w * 0.85f, h * 0.75f, w, h * 0.80f)
        path.lineTo(w, h)
        path.close()
        canvas.drawPath(path, path.let { shapePaint })
    }

    private fun drawNightLanterns(canvas: Canvas, w: Float, h: Float, t: Float) {
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.rgb(4, 15, 13), Color.rgb(8, 34, 26), Color.rgb(4, 12, 10)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, overlayPaint)
        overlayPaint.shader = null

        // Twinkling stars
        for (i in 0 until 55) {
            val sx = ((i * 197.3f) % 1000f) / 1000f * w
            val sy = ((i * 131.7f) % 1000f) / 1000f * h * 0.65f
            val twinkle = 0.4f + 0.6f * (0.5f + 0.5f * sin(t * (1.8f + (i % 4) * 0.6f) + i))
            shapePaint.color = Color.argb((twinkle * 210).toInt(), 245, 228, 176)
            canvas.drawCircle(sx, sy, 1.5f + (i % 3) * 0.9f, shapePaint)
        }

        // Crescent moon at top right
        val mx = w * 0.74f
        val my = h * 0.16f
        val mr = w * 0.085f
        overlayPaint.shader = RadialGradient(
            mx, my, mr * 2.4f,
            Color.argb(90, 232, 198, 118), Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(mx, my, mr * 2.4f, overlayPaint)
        overlayPaint.shader = null

        shapePaint.color = Color.rgb(240, 212, 134)
        canvas.drawCircle(mx, my, mr, shapePaint)
        shapePaint.color = Color.rgb(5, 19, 16)
        canvas.drawCircle(mx - mr * 0.34f, my - mr * 0.18f, mr * 0.88f, shapePaint)

        // Hanging golden Islamic lanterns along top edge
        val lanternXs = listOf(0.14f, 0.28f, 0.86f)
        val lanternLens = listOf(0.22f, 0.15f, 0.25f)
        lanternXs.forEachIndexed { idx, xFrac ->
            val sway = sin(t * 0.9f + idx * 1.9f) * 8f
            val anchorX = w * xFrac
            val topY = 0f
            val bobY = h * lanternLens[idx]
            strokePaint.color = Color.argb(140, 227, 190, 106)
            strokePaint.strokeWidth = 2f
            canvas.drawLine(anchorX, topY, anchorX + sway, bobY, strokePaint)

            // Lantern halo
            val lx = anchorX + sway
            overlayPaint.shader = RadialGradient(
                lx, bobY + 20f, w * 0.14f,
                Color.argb(115, 240, 190, 88), Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(lx, bobY + 20f, w * 0.14f, overlayPaint)
            overlayPaint.shader = null

            shapePaint.color = Color.rgb(246, 208, 118)
            cardRect.set(lx - 13f, bobY + 4f, lx + 13f, bobY + 38f)
            canvas.drawRoundRect(cardRect, 8f, 8f, shapePaint)
            shapePaint.color = Color.rgb(185, 136, 48)
            canvas.drawRoundRect(cardRect.left - 4f, bobY - 2f, cardRect.right + 4f, bobY + 7f, 4f, 4f, shapePaint)
        }

        // Subtle mosque arch framing silhouette at bottom
        strokePaint.color = Color.argb(45, 227, 190, 106)
        strokePaint.strokeWidth = 2.5f
        path.reset()
        path.moveTo(w * 0.08f, h)
        path.lineTo(w * 0.08f, h * 0.72f)
        path.quadTo(w * 0.08f, h * 0.56f, w * 0.5f, h * 0.50f)
        path.quadTo(w * 0.92f, h * 0.56f, w * 0.92f, h * 0.72f)
        path.lineTo(w * 0.92f, h)
        canvas.drawPath(path, strokePaint)
    }

    private fun drawEmeraldStream(canvas: Canvas, w: Float, h: Float, t: Float) {
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(
                Color.rgb(7, 32, 28),
                Color.rgb(14, 62, 54),
                Color.rgb(18, 74, 62),
                Color.rgb(6, 26, 21)
            ),
            floatArrayOf(0f, 0.35f, 0.72f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, overlayPaint)
        overlayPaint.shader = null

        // Flowing water shimmer bands
        for (i in 0 until 24) {
            val ry = ((i * h / 24f) + t * (28f + (i % 3) * 14f)) % h
            val rw = w * (0.28f + 0.32f * (0.5f + 0.5f * sin(i * 1.4f + t)))
            val rx = w * (0.5f + 0.25f * sin(i * 2.1f + t * 0.4f))
            val alpha = (26 + 34 * (0.5f + 0.5f * sin(t * 2f + i))).toInt()
            strokePaint.color = if (i % 4 == 0) {
                Color.argb(alpha, 232, 198, 118)
            } else {
                Color.argb(alpha, 124, 214, 188)
            }
            strokePaint.strokeWidth = 2.6f
            canvas.drawLine(rx - rw * 0.5f, ry, rx + rw * 0.5f, ry, strokePaint)
        }
    }

    private fun drawAtmosphereScrim(
        canvas: Canvas,
        width: Int,
        height: Int,
        darkness: Float,
        preset: TextStylePreset
    ) {
        val alphaBase = (darkness.coerceIn(0f, 0.85f) * 255).toInt()
        val centerAlpha = (alphaBase * 1.15f).toInt().coerceIn(0, 225)
        val edgeAlpha = (alphaBase * 1.35f).toInt().coerceIn(0, 240)
        overlayPaint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(
                Color.argb(edgeAlpha, 3, 12, 9),
                Color.argb(centerAlpha, 4, 15, 11),
                Color.argb(centerAlpha, 4, 15, 11),
                Color.argb(edgeAlpha, 2, 9, 7)
            ),
            floatArrayOf(0f, 0.28f, 0.72f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)
        overlayPaint.shader = null

        if (preset == TextStylePreset.CLASSIC_GOLD) {
            // Subtle luxury gold corner border lines
            strokePaint.color = Color.argb(72, 227, 190, 106)
            strokePaint.strokeWidth = width * 0.0025f
            val inset = width * 0.055f
            canvas.drawRoundRect(inset, inset, width - inset, height - inset, width * 0.03f, width * 0.03f, strokePaint)
        }
    }

    private fun drawSubtleMotes(canvas: Canvas, width: Int, height: Int, t: Float, accentColor: Int) {
        val r = Color.red(accentColor)
        val g = Color.green(accentColor)
        val b = Color.blue(accentColor)
        for (i in 0 until 18) {
            val baseX = ((i * 151.9f) % 1000f) / 1000f * width
            val driftX = sin(t * 0.45f + i * 1.3f) * (width * 0.03f)
            val y = (height - ((i * 123.7f + t * (16f + (i % 4) * 6f)) % (height + 40f)))
            val alpha = (24 + 45 * (0.5f + 0.5f * sin(t * 1.8f + i))).toInt()
            shapePaint.color = Color.argb(alpha, r, g, b)
            canvas.drawCircle(baseX + driftX, y, width * (0.0028f + (i % 3) * 0.0014f), shapePaint)
        }
    }

    private fun drawTextBlock(
        canvas: Canvas,
        width: Int,
        height: Int,
        project: VideoProject,
        anim: AnimationFrameState
    ) {
        val contentWidth = (width * 0.80f).toInt()
        val scale = project.textScale.coerceIn(0.65f, 1.55f)
        val accent = project.accentColorArgb.toInt()
        val mainColor = project.textColorArgb.toInt()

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

        // Configure paints with shadow if enabled
        val shadowR = if (project.shadowEnabled) project.shadowRadius * (width / 720f) else 0f
        val shadowCol = if (project.textStylePreset == TextStylePreset.CINEMATIC_GLOW) {
            Color.argb(180, Color.red(accent), Color.green(accent), Color.blue(accent))
        } else {
            Color.argb(210, 0, 0, 0)
        }

        arabicPaint.apply {
            typeface = getTypeface(project.arabicFont)
            textSize = width * 0.068f * scale
            color = if (project.textStylePreset == TextStylePreset.CLASSIC_GOLD) accent else mainColor
            setShadowLayer(shadowR, 0f, shadowR * 0.35f, shadowCol)
        }

        urduPaint.apply {
            typeface = getTypeface(FontChoice.NASTALIQ)
            textSize = width * 0.044f * scale
            color = mainColor
            setShadowLayer(shadowR * 0.8f, 0f, shadowR * 0.28f, shadowCol)
        }

        englishPaint.apply {
            typeface = getTypeface(project.translationFont)
            textSize = width * 0.036f * scale
            color = mainColor
            setShadowLayer(shadowR * 0.7f, 0f, shadowR * 0.25f, shadowCol)
        }

        refPaint.apply {
            typeface = getTypeface(FontChoice.JAKARTA)
            textSize = width * 0.025f * scale
            color = accent
            letterSpacing = 0.06f
            setShadowLayer(shadowR * 0.5f, 0f, shadowR * 0.2f, shadowCol)
        }

        val bismillahText = if (project.showBismillah) "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ" else ""
        val bismillahPaint = TextPaint(arabicPaint).apply {
            textSize = width * 0.038f * scale
            color = accent
        }

        val revealArabic = AnimationMath.applyTextReveal(project.arabicText, anim.revealFraction)
        val revealUrdu = AnimationMath.applyTextReveal(project.urduText, anim.revealFraction)
        val revealEnglish = AnimationMath.applyTextReveal(project.englishText, anim.revealFraction)

        val bismillahLayout = if (bismillahText.isNotEmpty()) buildLayout(bismillahText, bismillahPaint, contentWidth, isRtl = true) else null
        val arabicLayout = if (showArabic) buildLayout(revealArabic, arabicPaint, contentWidth, isRtl = true, lineSpacingMult = 1.38f) else null
        val urduLayout = if (showUrdu) buildLayout(revealUrdu, urduPaint, contentWidth, isRtl = true, lineSpacingMult = 1.55f) else null
        val englishLayout = if (showEnglish) buildLayout(revealEnglish, englishPaint, contentWidth, isRtl = false, lineSpacingMult = 1.28f) else null
        val refLayout = if (project.referenceText.isNotBlank()) buildLayout(project.referenceText, refPaint, contentWidth, isRtl = false) else null

        val gap = width * 0.032f * scale
        val dividerHeight = width * 0.03f
        var totalHeight = 0f
        bismillahLayout?.let { totalHeight += it.height + gap * 0.7f }
        arabicLayout?.let { totalHeight += it.height + gap * 0.6f }
        if (arabicLayout != null && (urduLayout != null || englishLayout != null)) totalHeight += dividerHeight
        urduLayout?.let { totalHeight += it.height + gap * 0.65f }
        englishLayout?.let { totalHeight += it.height + gap * 0.65f }
        refLayout?.let { totalHeight += it.height }

        val centerX = width * project.textPositionX.coerceIn(0.15f, 0.85f)
        val centerY = height * project.textPositionY.coerceIn(0.18f, 0.80f) + anim.translateYFraction * height

        canvas.save()
        canvas.translate(centerX, centerY)
        canvas.scale(anim.scale, anim.scale)
        val alphaLayer = (anim.alpha.coerceIn(0f, 1f) * 255).toInt()
        if (alphaLayer < 255) {
            canvas.saveLayerAlpha(
                -width.toFloat(), -height.toFloat(), width.toFloat(), height.toFloat(), alphaLayer
            )
        }

        // Optional backdrop card for Soft Veil / Emerald Accent presets
        val padX = width * 0.055f
        val padY = width * 0.045f
        if (project.textStylePreset == TextStylePreset.GLASS_CARD || project.textStylePreset == TextStylePreset.EMERALD_BANNER) {
            cardRect.set(
                -contentWidth * 0.5f - padX,
                -totalHeight * 0.5f - padY,
                contentWidth * 0.5f + padX,
                totalHeight * 0.5f + padY
            )
            shapePaint.color = if (project.textStylePreset == TextStylePreset.EMERALD_BANNER) {
                Color.argb(170, 8, 36, 26)
            } else {
                Color.argb(128, 6, 16, 13)
            }
            canvas.drawRoundRect(cardRect, width * 0.04f, width * 0.04f, shapePaint)
            strokePaint.color = Color.argb(110, Color.red(accent), Color.green(accent), Color.blue(accent))
            strokePaint.strokeWidth = width * 0.0028f
            canvas.drawRoundRect(cardRect, width * 0.04f, width * 0.04f, strokePaint)
        }

        var curY = -totalHeight * 0.5f

        bismillahLayout?.let {
            drawLayoutCentered(canvas, it, curY)
            curY += it.height + gap * 0.7f
        }

        arabicLayout?.let {
            drawLayoutCentered(canvas, it, curY)
            curY += it.height + gap * 0.6f
        }

        if (arabicLayout != null && (urduLayout != null || englishLayout != null)) {
            drawGoldDivider(canvas, width * 0.24f, curY + dividerHeight * 0.3f, accent)
            curY += dividerHeight
        }

        urduLayout?.let {
            drawLayoutCentered(canvas, it, curY)
            curY += it.height + gap * 0.65f
        }

        englishLayout?.let {
            drawLayoutCentered(canvas, it, curY)
            curY += it.height + gap * 0.65f
        }

        refLayout?.let {
            drawLayoutCentered(canvas, it, curY)
        }

        if (alphaLayer < 255) {
            canvas.restore()
        }
        canvas.restore()
    }

    private fun drawGoldDivider(canvas: Canvas, totalW: Float, y: Float, color: Int) {
        strokePaint.color = Color.argb(190, Color.red(color), Color.green(color), Color.blue(color))
        strokePaint.strokeWidth = max(1.6f, totalW * 0.012f)
        val half = totalW * 0.5f
        val gap = totalW * 0.09f
        canvas.drawLine(-half, y, -gap, y, strokePaint)
        canvas.drawLine(gap, y, half, y, strokePaint)
        // Small center diamond ornament
        val r = totalW * 0.032f
        path.reset()
        path.moveTo(0f, y - r)
        path.lineTo(r, y)
        path.lineTo(0f, y + r)
        path.lineTo(-r, y)
        path.close()
        shapePaint.color = color
        canvas.drawPath(path, shapePaint)
    }

    private fun drawWatermark(canvas: Canvas, width: Int, height: Int, project: VideoProject) {
        watermarkPaint.apply {
            typeface = getTypeface(FontChoice.JAKARTA)
            textSize = width * 0.023f
            color = Color.argb(165, 243, 217, 152)
            letterSpacing = 0.09f
            setShadowLayer(4f, 0f, 1f, Color.argb(180, 0, 0, 0))
        }
        val text = project.watermarkText.trim()
        val textW = watermarkPaint.measureText(text)
        val y = height * project.watermarkPositionY.coerceIn(0.08f, 0.94f)
        canvas.drawText(text, (width - textW) * 0.5f, y, watermarkPaint)
    }

    private fun buildLayout(
        text: String,
        paint: TextPaint,
        maxWidth: Int,
        isRtl: Boolean,
        lineSpacingMult: Float = 1.25f
    ): StaticLayout {
        val dir = if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.FIRSTSTRONG_LTR
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, max(100, maxWidth))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(0f, lineSpacingMult)
            .setIncludePad(true)
            .setTextDirection(dir)
            .build()
    }

    private fun drawLayoutCentered(canvas: Canvas, layout: StaticLayout, topY: Float) {
        canvas.save()
        canvas.translate(-layout.width * 0.5f, topY)
        layout.draw(canvas)
        canvas.restore()
    }
}

data class AnimationFrameState(
    val alpha: Float = 1f,
    val translateYFraction: Float = 0f,
    val scale: Float = 1f,
    val revealFraction: Float = 1f
)

object AnimationMath {

    fun compute(style: AnimationStyle, timeSec: Float, totalDurationSec: Float): AnimationFrameState {
        val fadeOutWindow = 1.1f
        val fadeOut = if (totalDurationSec > 2.5f && timeSec > totalDurationSec - fadeOutWindow) {
            ((totalDurationSec - timeSec) / fadeOutWindow).coerceIn(0f, 1f)
        } else {
            1f
        }

        return when (style) {
            AnimationStyle.NONE -> AnimationFrameState(alpha = 1f)
            AnimationStyle.FADE_IN -> {
                val enter = smoothStep((timeSec / 1.4f).coerceIn(0f, 1f))
                AnimationFrameState(alpha = enter * fadeOut)
            }
            AnimationStyle.SLIDE_UP -> {
                val enter = smoothStep((timeSec / 1.5f).coerceIn(0f, 1f))
                AnimationFrameState(
                    alpha = enter * fadeOut,
                    translateYFraction = (1f - enter) * 0.06f
                )
            }
            AnimationStyle.ZOOM_REVEAL -> {
                val enter = smoothStep((timeSec / 1.6f).coerceIn(0f, 1f))
                val slowDrift = 1f + (timeSec / max(1f, totalDurationSec)) * 0.04f
                AnimationFrameState(
                    alpha = enter * fadeOut,
                    scale = (0.90f + 0.10f * enter) * slowDrift
                )
            }
            AnimationStyle.TYPEWRITER -> {
                val reveal = (timeSec / min(4.2f, max(2.2f, totalDurationSec * 0.35f))).coerceIn(0f, 1f)
                AnimationFrameState(alpha = fadeOut, revealFraction = max(0.08f, reveal))
            }
            AnimationStyle.PULSE_GLOW -> {
                val enter = smoothStep((timeSec / 1.2f).coerceIn(0f, 1f))
                val breathe = 1f + 0.018f * sin(timeSec * 1.4f * PI.toFloat() * 0.5f)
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
