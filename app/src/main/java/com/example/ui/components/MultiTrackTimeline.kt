package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmbientSound
import com.example.data.model.TextLayerKind
import com.example.data.model.VideoProject
import com.example.editing.TimelineOperations
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioDivider
import com.example.ui.theme.StudioPanelElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.TrackAudioColor
import com.example.ui.theme.TrackCustomTextColor
import com.example.ui.theme.TrackUrduColor
import com.example.ui.theme.TrackVideoColor
import kotlin.math.roundToInt

/**
 * Genuine CapCut-style multi-track horizontal timeline with:
 *  - Accurate clickable/scrubbable time ruler and playhead indicator
 *  - Video clip track (selectable, distinct clips)
 *  - Separate text tracks (Arabic, Urdu, English, Custom) with drag-to-reposition!
 *  - Audio track showing sound name, mute state, and duration
 *  - Timeline zoom in / out controls
 */
@Composable
fun MultiTrackTimeline(
    project: VideoProject,
    playheadMs: Long,
    zoomDpPerSec: Float,
    selectedClipId: String?,
    selectedTextLayerId: String?,
    audioSelected: Boolean,
    onSeek: (Long) -> Unit,
    onZoomChange: (Float) -> Unit,
    onSelectClip: (String) -> Unit,
    onSelectTextLayer: (String) -> Unit,
    onShiftTextLayer: (String, Long) -> Unit,
    onSelectAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalMs = project.totalDurationMs.coerceAtLeast(1_000L)
    val totalSec = (totalMs / 1000f)
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val pxPerMs = with(density) { (zoomDpPerSec.dp.toPx()) / 1000f }
    val trackWidthDp: Dp = (totalSec * zoomDpPerSec).coerceAtLeast(240f).dp
    val headerWidth = 34.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioBlack)
            .border(width = 0.5.dp, color = StudioDivider)
    ) {
        // Timeline mini bar: time readout + zoom controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${TimelineOperations.formatTimeMs(playheadMs)} / ${TimelineOperations.formatTimeMs(totalMs)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onZoomChange((zoomDpPerSec - 8f).coerceAtLeast(16f)) }) {
                    Icon(Icons.Outlined.ZoomOut, contentDescription = "Zoom out timeline", tint = TextSecondary, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = "${zoomDpPerSec.toInt()}dp/s",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
                IconButton(onClick = { onZoomChange((zoomDpPerSec + 8f).coerceAtMost(64f)) }) {
                    Icon(Icons.Outlined.ZoomIn, contentDescription = "Zoom in timeline", tint = TextSecondary, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Scrollable tracks + fixed icon column
        Row(modifier = Modifier.fillMaxWidth()) {
            // Left track icons rail
            Column(
                modifier = Modifier
                    .width(headerWidth)
                    .padding(top = 20.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TrackIconCell(Icons.Outlined.Movie, "Video", height = 38.dp)
                TrackIconCell(Icons.Outlined.TextFields, "Text", height = 28.dp)
                TrackIconCell(Icons.Outlined.Audiotrack, "Audio", height = 26.dp)
            }

            // Horizontal scrollable timeline lanes
            Box(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState)
                    .padding(end = 36.dp, bottom = 8.dp)
            ) {
                Column(
                    modifier = Modifier.width(trackWidthDp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Time Ruler (scrubbable)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .pointerInput(totalMs, pxPerMs) {
                                detectDragGestures(
                                    onDragStart = { pos ->
                                        onSeek((pos.x / pxPerMs).toLong().coerceIn(0L, totalMs))
                                    }
                                ) { change, _ ->
                                    change.consume()
                                    onSeek((change.position.x / pxPerMs).toLong().coerceIn(0L, totalMs))
                                }
                            }
                    ) {
                        val stepSec = if (zoomDpPerSec >= 32f) 1 else if (zoomDpPerSec >= 22f) 2 else 5
                        var s = 0
                        while (s <= totalSec.toInt()) {
                            val xDp = (s * zoomDpPerSec).dp
                            Column(modifier = Modifier.offset(x = xDp)) {
                                Text(
                                    text = "${s}s",
                                    fontSize = 9.sp,
                                    color = TextTertiary
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(5.dp)
                                        .background(StudioDivider)
                                )
                            }
                            s += stepSec
                        }
                    }

                    // VIDEO TRACK
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                    ) {
                        project.videoClips.forEach { clip ->
                            val startDp = ((clip.startMs / 1000f) * zoomDpPerSec).dp
                            val widthDp = ((clip.durationMs / 1000f) * zoomDpPerSec).coerceAtLeast(24f).dp
                            val isSelected = clip.id == selectedClipId
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = TrackVideoColor,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 0.7.dp,
                                    color = if (isSelected) EmeraldAccent else Color(0xFF3E6F5E)
                                ),
                                modifier = Modifier
                                    .offset(x = startDp)
                                    .width(widthDp)
                                    .fillMaxHeight()
                                    .clickable { onSelectClip(clip.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = clip.title,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (clip.muted) {
                                        Icon(
                                            Icons.Outlined.VolumeOff,
                                            contentDescription = "Muted",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // TEXT OVERLAY TRACKS (scrollable stacked compact lanes)
                    val sortedLayers = project.textLayers.sortedBy { it.layerOrder }
                    if (sortedLayers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(StudioPanelElevated),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = "Tap + Text to add overlay layer",
                                fontSize = 10.sp,
                                color = TextTertiary,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            sortedLayers.take(4).forEach { layer ->
                                val startDp = ((layer.startMs / 1000f) * zoomDpPerSec).dp
                                val widthDp = ((layer.durationMs / 1000f) * zoomDpPerSec).coerceAtLeast(30f).dp
                                val isSelected = layer.id == selectedTextLayerId
                                val laneColor = when (layer.kind) {
                                    TextLayerKind.URDU -> TrackUrduColor
                                    TextLayerKind.REFERENCE -> Color(0xFF4A3F26)
                                    TextLayerKind.CUSTOM -> TrackCustomTextColor
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(24.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(5.dp),
                                        color = if (layer.visible) laneColor else StudioPanelElevated,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.6.dp else 0.6.dp,
                                            color = if (isSelected) ChampagneGold else Color.White.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier
                                            .offset(x = startDp)
                                            .width(widthDp)
                                            .fillMaxHeight()
                                            .pointerInput(layer.id, pxPerMs) {
                                                detectDragGestures(
                                                    onDragStart = { onSelectTextLayer(layer.id) }
                                                ) { change, drag ->
                                                    change.consume()
                                                    val deltaMs = (drag.x / pxPerMs).toLong()
                                                    if (deltaMs != 0L) onShiftTextLayer(layer.id, deltaMs)
                                                }
                                            }
                                            .clickable { onSelectTextLayer(layer.id) }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.CenterStart,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        ) {
                                            Text(
                                                text = "${layer.label}: ${layer.text}",
                                                fontSize = 9.sp,
                                                color = if (layer.visible) TextPrimary else TextTertiary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // AUDIO TRACK
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                    ) {
                        val audio = project.audioConfig
                        val hasAudio = audio.sound != AmbientSound.NONE
                        val label = when {
                            !hasAudio -> "Add audio track"
                            audio.sound == AmbientSound.CUSTOM -> audio.customAudioName ?: "Custom Audio"
                            else -> "${audio.sound.displayName} (${(audio.volume * 100).toInt()}%)"
                        }
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = if (hasAudio && !audio.muted) TrackAudioColor else StudioPanelElevated,
                            border = BorderStroke(
                                width = if (audioSelected) 1.6.dp else 0.6.dp,
                                color = if (audioSelected) EmeraldAccent else StudioDivider
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .clickable(onClick = onSelectAudio)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (audio.muted && hasAudio) "$label (Muted)" else label,
                                    fontSize = 10.sp,
                                    color = if (hasAudio) TextPrimary else TextTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // PLAYHEAD LINE (dynamically spans ruler + video + visible text lanes + audio)
                val visibleTextLanes = project.textLayers.size.coerceIn(0, 4)
                val textSectionDp = if (visibleTextLanes == 0) 28f else (visibleTextLanes * 24f) + ((visibleTextLanes - 1) * 3f)
                val playheadHeightDp = (20f + 5f + 38f + 5f + textSectionDp + 5f + 26f).dp
                val playheadX = ((playheadMs / 1000f) * zoomDpPerSec * density.density).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(playheadX, 0) }
                        .width(2.dp)
                        .height(playheadHeightDp)
                        .background(TextPrimary)
                )
            }
        }
        Spacer(Modifier.height(2.dp))
    }
}

@Composable
private fun TrackIconCell(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, height: Dp) {
    Box(
        modifier = Modifier
            .size(width = 28.dp, height = height)
            .clip(RoundedCornerShape(5.dp))
            .background(StudioPanelElevated),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = TextSecondary, modifier = Modifier.size(14.dp))
    }
}
