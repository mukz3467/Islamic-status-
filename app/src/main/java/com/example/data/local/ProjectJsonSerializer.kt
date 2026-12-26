package com.example.data.local

import com.example.data.model.AmbientSound
import com.example.data.model.AnimationStyle
import com.example.data.model.AudioTrackConfig
import com.example.data.model.ClipTransition
import com.example.data.model.FontChoice
import com.example.data.model.LayerTextAlign
import com.example.data.model.TextLayer
import com.example.data.model.TextLayerKind
import com.example.data.model.VideoScaleMode
import com.example.data.model.VideoTimelineClip
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight zero-dependency JSON serializer for persisting multi-track timeline clips,
 * text layers, and audio configs reliably inside Room without extra compiler plugins.
 */
object ProjectJsonSerializer {

    fun encodeVideoClips(clips: List<VideoTimelineClip>): String {
        val arr = JSONArray()
        clips.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("bgId", c.backgroundId)
                    put("title", c.title)
                    put("uri", c.videoUri ?: "")
                    put("rawRes", c.rawVideoRes ?: 0)
                    put("startMs", c.startMs)
                    put("durMs", c.durationMs)
                    put("trimStart", c.sourceTrimStartMs)
                    put("trimEnd", c.sourceTrimEndMs)
                    put("speed", c.speed.toDouble())
                    put("muted", c.muted)
                    put("loop", c.loop)
                    put("scale", c.scaleMode.name)
                    put("rot", c.rotationDeg.toDouble())
                    put("ox", c.offsetX.toDouble())
                    put("oy", c.offsetY.toDouble())
                    put("trans", c.transitionIn.name)
                    put("vis", c.visible)
                }
            )
        }
        return arr.toString()
    }

    fun decodeVideoClips(json: String?): List<VideoTimelineClip> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val raw = o.optInt("rawRes", 0)
                VideoTimelineClip(
                    id = o.optString("id", "clip_$i"),
                    backgroundId = o.optString("bgId", "bg_makkah_twilight"),
                    title = o.optString("title", "Clip"),
                    videoUri = o.optString("uri", "").ifBlank { null },
                    rawVideoRes = if (raw > 0) raw else null,
                    startMs = o.optLong("startMs", 0L),
                    durationMs = o.optLong("durMs", 15_000L).coerceAtLeast(1_000L),
                    sourceTrimStartMs = o.optLong("trimStart", 0L),
                    sourceTrimEndMs = o.optLong("trimEnd", 6_000L),
                    speed = o.optDouble("speed", 1.0).toFloat(),
                    muted = o.optBoolean("muted", true),
                    loop = o.optBoolean("loop", true),
                    scaleMode = enumOrDefault(o.optString("scale"), VideoScaleMode.FILL),
                    rotationDeg = o.optDouble("rot", 0.0).toFloat(),
                    offsetX = o.optDouble("ox", 0.0).toFloat(),
                    offsetY = o.optDouble("oy", 0.0).toFloat(),
                    transitionIn = enumOrDefault(o.optString("trans"), ClipTransition.CROSSFADE),
                    visible = o.optBoolean("vis", true)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeTextLayers(layers: List<TextLayer>): String {
        val arr = JSONArray()
        layers.forEach { l ->
            arr.put(
                JSONObject().apply {
                    put("id", l.id)
                    put("kind", l.kind.name)
                    put("label", l.label)
                    put("text", l.text)
                    put("startMs", l.startMs)
                    put("endMs", l.endMs)
                    put("px", l.posX.toDouble())
                    put("py", l.posY.toDouble())
                    put("size", l.fontSizeSp.toDouble())
                    put("font", l.fontChoice.name)
                    put("bold", l.isBold)
                    put("color", l.textColorArgb)
                    put("align", l.alignment.name)
                    put("lh", l.lineSpacingMult.toDouble())
                    put("ls", l.letterSpacingEm.toDouble())
                    put("bgColor", l.bgColorArgb)
                    put("bgOp", l.bgOpacity.toDouble())
                    put("shadow", l.shadowEnabled)
                    put("shadowR", l.shadowRadius.toDouble())
                    put("op", l.opacity.toDouble())
                    put("animIn", l.animationIn.name)
                    put("animOut", l.animationOut.name)
                    put("animDur", l.animDurationMs)
                    put("vis", l.visible)
                    put("order", l.layerOrder)
                }
            )
        }
        return arr.toString()
    }

    fun decodeTextLayers(json: String?): List<TextLayer> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                TextLayer(
                    id = o.optString("id", "txt_$i"),
                    kind = enumOrDefault(o.optString("kind"), TextLayerKind.CUSTOM),
                    label = o.optString("label", "Text"),
                    text = o.optString("text", ""),
                    startMs = o.optLong("startMs", 0L),
                    endMs = o.optLong("endMs", 15_000L),
                    posX = o.optDouble("px", 0.5).toFloat(),
                    posY = o.optDouble("py", 0.48).toFloat(),
                    fontSizeSp = o.optDouble("size", 17.0).toFloat(),
                    fontChoice = enumOrDefault(o.optString("font"), FontChoice.NASTALIQ),
                    isBold = o.optBoolean("bold", false),
                    textColorArgb = o.optLong("color", 0xFFF4F6F8L),
                    alignment = enumOrDefault(o.optString("align"), LayerTextAlign.CENTER),
                    lineSpacingMult = o.optDouble("lh", 1.95).toFloat(),
                    letterSpacingEm = o.optDouble("ls", 0.0).toFloat(),
                    bgColorArgb = o.optLong("bgColor", 0xFF0E1115L),
                    bgOpacity = o.optDouble("bgOp", 0.0).toFloat(),
                    shadowEnabled = o.optBoolean("shadow", true),
                    shadowRadius = o.optDouble("shadowR", 10.0).toFloat(),
                    opacity = o.optDouble("op", 1.0).toFloat(),
                    animationIn = enumOrDefault(o.optString("animIn"), AnimationStyle.FADE_IN),
                    animationOut = enumOrDefault(o.optString("animOut"), AnimationStyle.FADE_IN),
                    animDurationMs = o.optLong("animDur", 900L),
                    visible = o.optBoolean("vis", true),
                    layerOrder = o.optInt("order", i)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeAudioConfig(cfg: AudioTrackConfig): String {
        return JSONObject().apply {
            put("sound", cfg.sound.name)
            put("uri", cfg.customAudioUri ?: "")
            put("name", cfg.customAudioName ?: "")
            put("startMs", cfg.startMs)
            put("trimStart", cfg.trimStartMs)
            put("trimEnd", cfg.trimEndMs)
            put("vol", cfg.volume.toDouble())
            put("fadeIn", cfg.fadeInMs)
            put("fadeOut", cfg.fadeOutMs)
            put("muted", cfg.muted)
            put("loop", cfg.loop)
        }.toString()
    }

    fun decodeAudioConfig(json: String?): AudioTrackConfig {
        if (json.isNullOrBlank()) return AudioTrackConfig()
        return runCatching {
            val o = JSONObject(json)
            AudioTrackConfig(
                sound = enumOrDefault(o.optString("sound"), AmbientSound.NONE),
                customAudioUri = o.optString("uri", "").ifBlank { null },
                customAudioName = o.optString("name", "").ifBlank { null },
                startMs = o.optLong("startMs", 0L),
                trimStartMs = o.optLong("trimStart", 0L),
                trimEndMs = o.optLong("trimEnd", 15_000L),
                volume = o.optDouble("vol", 0.55).toFloat(),
                fadeInMs = o.optLong("fadeIn", 800L),
                fadeOutMs = o.optLong("fadeOut", 1200L),
                muted = o.optBoolean("muted", false),
                loop = o.optBoolean("loop", true)
            )
        }.getOrDefault(AudioTrackConfig())
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T {
        if (name.isNullOrBlank()) return default
        return runCatching { enumValueOf<T>(name) }.getOrDefault(default)
    }
}
