package com.example.video

import android.media.MediaCodecList
import android.media.MediaFormat
import android.util.Range
import com.example.data.model.EncoderCapabilities

/**
 * Inspects actual Android MediaCodec H.264 encoder capabilities so the app never claims
 * 1080p or 60 FPS support unless the device encoder advertises it.
 */
object EncoderCapabilitiesDetector {

    fun detect(): EncoderCapabilities {
        return runCatching {
            val list = MediaCodecList(MediaCodecList.REGULAR_CODECS)
            var supports720 = false
            var supports1080 = false
            var maxFps720 = 30
            var maxFps1080 = 0

            for (info in list.codecInfos) {
                if (!info.isEncoder) continue
                if (!info.supportedTypes.any { it.equals(MediaFormat.MIMETYPE_VIDEO_AVC, ignoreCase = true) }) continue
                val caps = runCatching { info.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC) }.getOrNull() ?: continue
                val vCaps = caps.videoCapabilities ?: continue

                if (vCaps.isSizeSupported(720, 1280)) {
                    supports720 = true
                    val fps = maxSupportedFps(vCaps.getSupportedFrameRatesFor(720, 1280))
                    if (fps > maxFps720) maxFps720 = fps
                }
                if (vCaps.isSizeSupported(1080, 1920)) {
                    supports1080 = true
                    val fps = maxSupportedFps(vCaps.getSupportedFrameRatesFor(1080, 1920))
                    if (fps > maxFps1080) maxFps1080 = fps
                }
            }

            EncoderCapabilities(
                supports720p = supports720,
                supports1080p = supports1080,
                maxFps720p = if (maxFps720 >= 60) 60 else 30,
                maxFps1080p = if (maxFps1080 >= 60) 60 else if (supports1080) 30 else 0
            )
        }.getOrDefault(EncoderCapabilities(supports720p = true, supports1080p = false, maxFps720p = 30, maxFps1080p = 0))
    }

    private fun maxSupportedFps(range: Range<Double>?): Int {
        val upper = range?.upper ?: return 30
        return when {
            upper >= 59.0 -> 60
            upper >= 29.0 -> 30
            else -> 24
        }
    }
}
