package com.example.editing

import com.example.data.model.BackgroundScene
import com.example.data.model.ClipTransition
import com.example.data.model.FontChoice
import com.example.data.model.TextLayer
import com.example.data.model.TextLayerKind
import com.example.data.model.VideoProject
import com.example.data.model.VideoTimelineClip
import java.util.UUID
import kotlin.math.max
import kotlin.math.min

/**
 * Pure, testable multi-track timeline engine supporting split, trim, shift, duplicate,
 * delete, layer reordering, and duration synchronization for both video clips and text layers.
 */
object TimelineOperations {

    const val MIN_CLIP_DURATION_MS = 1_000L
    const val MIN_TEXT_DURATION_MS = 600L

    fun makeClipFromScene(scene: BackgroundScene, startMs: Long, durationMs: Long): VideoTimelineClip {
        val safeDur = durationMs.coerceAtLeast(MIN_CLIP_DURATION_MS)
        val trimEnd = scene.durationMs.coerceAtLeast(MIN_CLIP_DURATION_MS)
        return VideoTimelineClip(
            id = "clip_${UUID.randomUUID().toString().take(6)}",
            backgroundId = scene.id,
            title = scene.title,
            videoUri = scene.videoUri,
            rawVideoRes = scene.rawVideoRes,
            startMs = startMs.coerceAtLeast(0L),
            durationMs = safeDur,
            sourceTrimStartMs = 0L,
            sourceTrimEndMs = trimEnd,
            speed = 1.0f,
            muted = true,
            loop = true,
            transitionIn = ClipTransition.CROSSFADE,
            visible = true
        )
    }

    fun recalculateVideoTrackStarts(clips: List<VideoTimelineClip>): List<VideoTimelineClip> {
        var cursor = 0L
        return clips.map { clip ->
            val updated = clip.copy(startMs = cursor, durationMs = clip.durationMs.coerceAtLeast(MIN_CLIP_DURATION_MS))
            cursor = updated.endMs
            updated
        }
    }

    fun splitVideoClipAt(project: VideoProject, clipId: String, playheadMs: Long): VideoProject {
        val idx = project.videoClips.indexOfFirst { it.id == clipId }
        if (idx == -1) return project
        val clip = project.videoClips[idx]
        if (playheadMs <= clip.startMs + MIN_CLIP_DURATION_MS || playheadMs >= clip.endMs - MIN_CLIP_DURATION_MS) {
            return project
        }
        val firstDur = playheadMs - clip.startMs
        val secondDur = clip.durationMs - firstDur
        val first = clip.copy(durationMs = firstDur)
        val second = clip.copy(
            id = "clip_${UUID.randomUUID().toString().take(6)}",
            startMs = playheadMs,
            durationMs = secondDur,
            sourceTrimStartMs = (clip.sourceTrimStartMs + firstDur) % max(1L, clip.sourceTrimEndMs),
            transitionIn = ClipTransition.CROSSFADE
        )
        val updated = project.videoClips.toMutableList().apply {
            removeAt(idx)
            add(idx, first)
            add(idx + 1, second)
        }
        return project.copy(videoClips = recalculateVideoTrackStarts(updated))
    }

    fun duplicateVideoClip(project: VideoProject, clipId: String): VideoProject {
        val idx = project.videoClips.indexOfFirst { it.id == clipId }
        if (idx == -1) return project
        val original = project.videoClips[idx]
        val copy = original.copy(
            id = "clip_${UUID.randomUUID().toString().take(6)}",
            startMs = original.endMs
        )
        val updated = project.videoClips.toMutableList().apply { add(idx + 1, copy) }
        val normalized = recalculateVideoTrackStarts(updated)
        val totalSec = ((normalized.sumOf { it.durationMs }) / 1000L).toInt().coerceIn(5, 120)
        return project.copy(videoClips = normalized, durationSeconds = totalSec)
    }

    fun deleteVideoClip(project: VideoProject, clipId: String): VideoProject {
        if (project.videoClips.size <= 1) return project // Keep at least one background clip
        val remaining = project.videoClips.filterNot { it.id == clipId }
        val normalized = recalculateVideoTrackStarts(remaining)
        val totalSec = ((normalized.sumOf { it.durationMs }) / 1000L).toInt().coerceIn(5, 120)
        return project.copy(videoClips = normalized, durationSeconds = totalSec)
    }

    fun trimVideoClip(project: VideoProject, clipId: String, newDurationMs: Long): VideoProject {
        val updated = project.videoClips.map { clip ->
            if (clip.id == clipId) clip.copy(durationMs = newDurationMs.coerceIn(MIN_CLIP_DURATION_MS, 120_000L))
            else clip
        }
        val normalized = recalculateVideoTrackStarts(updated)
        val totalSec = ((normalized.sumOf { it.durationMs }) / 1000L).toInt().coerceIn(5, 120)
        return project.copy(videoClips = normalized, durationSeconds = totalSec)
    }

    fun activeVideoClipAt(project: VideoProject, timeMs: Long): VideoTimelineClip? {
        if (project.videoClips.isEmpty()) return null
        return project.videoClips.firstOrNull { it.visible && timeMs in it.startMs until it.endMs }
            ?: project.videoClips.lastOrNull { it.visible }
    }

    // ==================== TEXT LAYER OPERATIONS ====================

    fun addCustomTextLayer(project: VideoProject, text: String = "Tap to edit text", startMs: Long = 0L): VideoProject {
        val total = project.totalDurationMs
        val safeStart = startMs.coerceIn(0L, max(0L, total - MIN_TEXT_DURATION_MS))
        val safeEnd = min(total, safeStart + 5_000L).coerceAtLeast(safeStart + MIN_TEXT_DURATION_MS)
        val nextOrder = (project.textLayers.maxOfOrNull { it.layerOrder } ?: -1) + 1
        val newLayer = TextLayer(
            id = "txt_${UUID.randomUUID().toString().take(6)}",
            kind = TextLayerKind.CUSTOM,
            label = "اضافی متن ${project.textLayers.count { it.kind == TextLayerKind.CUSTOM } + 1}",
            text = text,
            startMs = safeStart,
            endMs = safeEnd,
            posX = 0.5f,
            posY = 0.52f,
            fontSizeSp = 15f,
            fontChoice = FontChoice.NASTALIQ,
            lineSpacingMult = 1.95f,
            layerOrder = nextOrder
        )
        return project.copy(textLayers = project.textLayers + newLayer)
    }

    fun updateTextLayer(project: VideoProject, layerId: String, transform: (TextLayer) -> TextLayer): VideoProject {
        val updated = project.textLayers.map { if (it.id == layerId) transform(it) else it }
        return syncLegacyFields(project.copy(textLayers = updated))
    }

    fun splitTextLayerAt(project: VideoProject, layerId: String, playheadMs: Long): VideoProject {
        val idx = project.textLayers.indexOfFirst { it.id == layerId }
        if (idx == -1) return project
        val layer = project.textLayers[idx]
        if (playheadMs <= layer.startMs + MIN_TEXT_DURATION_MS || playheadMs >= layer.endMs - MIN_TEXT_DURATION_MS) {
            return project
        }
        val first = layer.copy(endMs = playheadMs)
        val second = layer.copy(
            id = "txt_${UUID.randomUUID().toString().take(6)}",
            label = "${layer.label} (2)",
            startMs = playheadMs,
            endMs = layer.endMs,
            layerOrder = layer.layerOrder + 1
        )
        val updated = project.textLayers.toMutableList().apply {
            removeAt(idx)
            add(idx, first)
            add(idx + 1, second)
        }
        return project.copy(textLayers = reindexLayers(updated))
    }

    fun duplicateTextLayer(project: VideoProject, layerId: String): VideoProject {
        val orig = project.textLayers.find { it.id == layerId } ?: return project
        val copy = orig.copy(
            id = "txt_${UUID.randomUUID().toString().take(6)}",
            label = "${orig.label} Copy",
            posY = (orig.posY + 0.06f).coerceAtMost(0.84f),
            layerOrder = (project.textLayers.maxOfOrNull { it.layerOrder } ?: 0) + 1
        )
        return project.copy(textLayers = reindexLayers(project.textLayers + copy))
    }

    fun deleteTextLayer(project: VideoProject, layerId: String): VideoProject {
        return project.copy(textLayers = reindexLayers(project.textLayers.filterNot { it.id == layerId }))
    }

    fun shiftTextLayer(project: VideoProject, layerId: String, deltaMs: Long): VideoProject {
        val maxTotal = project.totalDurationMs
        return updateTextLayer(project, layerId) { layer ->
            val dur = layer.durationMs
            val newStart = (layer.startMs + deltaMs).coerceIn(0L, max(0L, maxTotal - dur))
            layer.copy(startMs = newStart, endMs = newStart + dur)
        }
    }

    fun trimTextLayer(project: VideoProject, layerId: String, newStartMs: Long, newEndMs: Long): VideoProject {
        val maxTotal = project.totalDurationMs
        return updateTextLayer(project, layerId) { layer ->
            val safeStart = newStartMs.coerceIn(0L, max(0L, maxTotal - MIN_TEXT_DURATION_MS))
            val safeEnd = newEndMs.coerceIn(safeStart + MIN_TEXT_DURATION_MS, maxTotal)
            layer.copy(startMs = safeStart, endMs = safeEnd)
        }
    }

    fun moveLayerOrder(project: VideoProject, layerId: String, bringForward: Boolean): VideoProject {
        val sorted = project.textLayers.sortedBy { it.layerOrder }.toMutableList()
        val idx = sorted.indexOfFirst { it.id == layerId }
        if (idx == -1) return project
        val swapIdx = if (bringForward) idx + 1 else idx - 1
        if (swapIdx !in sorted.indices) return project
        val tmp = sorted[idx]
        sorted[idx] = sorted[swapIdx]
        sorted[swapIdx] = tmp
        return project.copy(textLayers = reindexLayers(sorted))
    }

    private fun reindexLayers(list: List<TextLayer>): List<TextLayer> =
        list.mapIndexed { index, layer -> layer.copy(layerOrder = index) }

    private fun syncLegacyFields(project: VideoProject): VideoProject {
        val ur = project.textLayers.firstOrNull { it.kind == TextLayerKind.URDU }?.text ?: project.urduText
        val rf = project.textLayers.firstOrNull { it.kind == TextLayerKind.REFERENCE }?.text ?: project.referenceText
        return project.copy(urduText = ur, referenceText = rf)
    }

    fun ensureProjectHasTracks(project: VideoProject, fallbackScene: BackgroundScene): VideoProject {
        val clips = if (project.videoClips.isEmpty()) {
            listOf(makeClipFromScene(fallbackScene, 0L, project.totalDurationMs))
        } else {
            project.videoClips
        }
        return project.copy(videoClips = clips)
    }

    fun formatTimeMs(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val min = totalSec / 60L
        val sec = totalSec % 60L
        val tenths = (ms % 1000L) / 100L
        return if (min > 0) String.format("%d:%02d.%d", min, sec, tenths)
        else String.format("0:%02d.%d", sec, tenths)
    }
}

/**
 * Bounded immutable Undo/Redo history stack for non-destructive timeline editing.
 */
class ProjectUndoStack(private val maxHistory: Int = 25) {
    private val undoDeque = ArrayDeque<VideoProject>()
    private val redoDeque = ArrayDeque<VideoProject>()

    val canUndo: Boolean get() = undoDeque.isNotEmpty()
    val canRedo: Boolean get() = redoDeque.isNotEmpty()

    fun pushSnapshot(previous: VideoProject) {
        if (undoDeque.lastOrNull() == previous) return
        undoDeque.addLast(previous)
        if (undoDeque.size > maxHistory) undoDeque.removeFirst()
        redoDeque.clear()
    }

    fun undo(current: VideoProject): VideoProject? {
        if (undoDeque.isEmpty()) return null
        val prev = undoDeque.removeLast()
        redoDeque.addLast(current)
        return prev
    }

    fun redo(current: VideoProject): VideoProject? {
        if (redoDeque.isEmpty()) return null
        val next = redoDeque.removeLast()
        undoDeque.addLast(current)
        return next
    }

    fun clear() {
        undoDeque.clear()
        redoDeque.clear()
    }
}
