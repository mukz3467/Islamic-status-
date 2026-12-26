package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NoorVideoApp
import com.example.data.content.AuthenticIslamicLibrary
import com.example.data.content.BuiltInScenes
import com.example.data.content.TypographyPresets
import com.example.data.model.AmbientSound
import com.example.data.model.AudioTrackConfig
import com.example.data.model.BackgroundCategory
import com.example.data.model.BackgroundScene
import com.example.data.model.ContentCategory
import com.example.data.model.EncoderCapabilities
import com.example.data.model.ExportState
import com.example.data.model.ImportedAudioItem
import com.example.data.model.IslamicContentItem
import com.example.data.model.MediaTab
import com.example.data.model.SavedVideo
import com.example.data.model.SceneMood
import com.example.data.model.TextLayer
import com.example.data.model.TypographyPreset
import com.example.data.model.UserSettings
import com.example.data.model.VideoProject
import com.example.editing.ProjectUndoStack
import com.example.editing.TimelineOperations
import com.example.video.MediaExporterHelper
import com.example.video.ShareTarget
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface NoorScreen {
    data object Home : NoorScreen
    data object AutoCreate : NoorScreen
    data class ContentLibrary(val initialCategory: ContentCategory = ContentCategory.QURAN) : NoorScreen
    data class Backgrounds(
        val selectionModeForEditor: Boolean = false,
        val initialTab: MediaTab = MediaTab.ALL,
        val appendClipMode: Boolean = false
    ) : NoorScreen
    data object Editor : NoorScreen
    data object Projects : NoorScreen
    data object SavedVideos : NoorScreen
    data object Settings : NoorScreen
}

data class AutoCreateConfig(
    val category: ContentCategory = ContentCategory.QURAN,
    val mood: SceneMood = SceneMood.SPIRITUAL,
    val backgroundCategory: BackgroundCategory = BackgroundCategory.ALL,
    val backgroundId: String? = null,
    val durationSeconds: Int = 15,
    val typographyPreset: TypographyPreset = TypographyPreset.ELEGANT_QURAN,
    val ambientSound: AmbientSound = AmbientSound.NONE
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NoorVideoApp
    private val repository = app.container.repository
    private val exportEngine = app.container.exportEngine
    val encoderCapabilities: EncoderCapabilities = app.container.encoderCapabilities

    private val undoStack = ProjectUndoStack(maxHistory = 30)
    private var autoSaveJob: Job? = null
    private var exportJob: Job? = null

    private val _backStack = MutableStateFlow<List<NoorScreen>>(listOf(NoorScreen.Home))
    val currentScreen: StateFlow<NoorScreen> = _backStack
        .combine(_backStack) { stack, _ -> stack.lastOrNull() ?: NoorScreen.Home }
        .stateIn(viewModelScope, SharingStarted.Eagerly, NoorScreen.Home)

    val allContent: StateFlow<List<IslamicContentItem>> = repository.islamicContent
        .stateIn(viewModelScope, SharingStarted.Eagerly, AuthenticIslamicLibrary.allItems)
    val projects: StateFlow<List<VideoProject>> = repository.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val savedVideos: StateFlow<List<SavedVideo>> = repository.savedVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val importedBackgrounds: StateFlow<List<BackgroundScene>> = repository.importedBackgrounds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val importedAudio: StateFlow<List<ImportedAudioItem>> = repository.importedAudio
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allBackgrounds: StateFlow<List<BackgroundScene>> = importedBackgrounds
        .combine(MutableStateFlow(repository.builtInScenes)) { imported, builtIn -> imported + builtIn }
        .stateIn(viewModelScope, SharingStarted.Eagerly, repository.builtInScenes)
    val favoriteIds: StateFlow<Set<String>> = repository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())
    val favoriteMediaIds: StateFlow<Set<String>> = repository.favoriteMediaIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())
    val settings: StateFlow<UserSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    private val _autoConfig = MutableStateFlow(AutoCreateConfig())
    val autoConfig: StateFlow<AutoCreateConfig> = _autoConfig.asStateFlow()

    private val _activeProject = MutableStateFlow(buildStarterProject())
    val activeProject: StateFlow<VideoProject> = _activeProject.asStateFlow()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()
    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
    val exportState: StateFlow<ExportState> = _exportState.asStateFlow()

    private val _isImporting = MutableStateFlow(false)
    val isImporting: StateFlow<Boolean> = _isImporting.asStateFlow()

    private val _storageBytes = MutableStateFlow(0L)
    val storageBytes: StateFlow<Long> = _storageBytes.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch { repository.ensureIslamicContentSeeded() }
        refreshStorageUsage()
    }

    // ==================== NAVIGATION ====================
    fun navigateTo(screen: NoorScreen) {
        if (_backStack.value.lastOrNull() == screen) return
        _backStack.value = _backStack.value + screen
        if (screen == NoorScreen.Settings) refreshStorageUsage()
    }

    fun switchTopLevelTab(screen: NoorScreen) {
        _backStack.value = if (screen == NoorScreen.Home) listOf(NoorScreen.Home)
        else listOf(NoorScreen.Home, screen)
    }

    fun navigateBack(): Boolean {
        val cur = _backStack.value
        if (cur.size <= 1) return false
        _backStack.value = cur.dropLast(1)
        return true
    }

    // ==================== UNDO / REDO & PROJECT EDITING ====================
    private fun commitProjectChange(newProject: VideoProject, recordUndo: Boolean = true) {
        val prev = _activeProject.value
        if (newProject == prev) return
        if (recordUndo) {
            undoStack.pushSnapshot(prev)
            syncUndoFlags()
        }
        _activeProject.value = newProject.copy(updatedAt = System.currentTimeMillis())
        scheduleAutoSave()
    }

    private fun syncUndoFlags() {
        _canUndo.value = undoStack.canUndo
        _canRedo.value = undoStack.canRedo
    }

    fun undo() {
        val prev = undoStack.undo(_activeProject.value) ?: return
        _activeProject.value = prev
        syncUndoFlags()
        scheduleAutoSave()
    }

    fun redo() {
        val next = undoStack.redo(_activeProject.value) ?: return
        _activeProject.value = next
        syncUndoFlags()
        scheduleAutoSave()
    }

    fun updateActiveProject(recordUndo: Boolean = true, transform: (VideoProject) -> VideoProject) {
        commitProjectChange(transform(_activeProject.value), recordUndo = recordUndo)
    }

    fun applyTypographyPreset(preset: TypographyPreset) {
        val p = _activeProject.value
        val layers = TypographyPresets.buildLayers(
            preset = preset,
            urduText = p.urduText,
            referenceText = p.referenceText,
            durationMs = p.totalDurationMs
        )
        commitProjectChange(p.copy(typographyPreset = preset, textLayers = layers))
    }

    fun updateTextLayer(layerId: String, recordUndo: Boolean = true, transform: (TextLayer) -> TextLayer) {
        commitProjectChange(TimelineOperations.updateTextLayer(_activeProject.value, layerId, transform), recordUndo)
    }

    fun addCustomTextLayer(startMs: Long) {
        commitProjectChange(TimelineOperations.addCustomTextLayer(_activeProject.value, "نیا اردو متن", startMs))
    }

    fun splitTextLayerAt(layerId: String, playheadMs: Long) {
        val next = TimelineOperations.splitTextLayerAt(_activeProject.value, layerId, playheadMs)
        if (next == _activeProject.value) emitMessage("Move playhead inside the text clip to split")
        else commitProjectChange(next)
    }

    fun duplicateTextLayer(layerId: String) {
        commitProjectChange(TimelineOperations.duplicateTextLayer(_activeProject.value, layerId))
    }

    fun deleteTextLayer(layerId: String) {
        commitProjectChange(TimelineOperations.deleteTextLayer(_activeProject.value, layerId))
    }

    fun shiftTextLayer(layerId: String, deltaMs: Long) {
        commitProjectChange(TimelineOperations.shiftTextLayer(_activeProject.value, layerId, deltaMs), recordUndo = false)
    }

    fun trimTextLayer(layerId: String, startMs: Long, endMs: Long) {
        commitProjectChange(TimelineOperations.trimTextLayer(_activeProject.value, layerId, startMs, endMs))
    }

    fun moveLayerOrder(layerId: String, bringForward: Boolean) {
        commitProjectChange(TimelineOperations.moveLayerOrder(_activeProject.value, layerId, bringForward))
    }

    fun splitVideoClipAt(clipId: String, playheadMs: Long) {
        val next = TimelineOperations.splitVideoClipAt(_activeProject.value, clipId, playheadMs)
        if (next == _activeProject.value) emitMessage("Move playhead away from clip edge to split")
        else commitProjectChange(next)
    }

    fun duplicateVideoClip(clipId: String) {
        commitProjectChange(TimelineOperations.duplicateVideoClip(_activeProject.value, clipId))
    }

    fun deleteVideoClip(clipId: String) {
        val next = TimelineOperations.deleteVideoClip(_activeProject.value, clipId)
        if (next == _activeProject.value) emitMessage("Keep at least one video clip on the timeline")
        else commitProjectChange(next)
    }

    fun trimVideoClip(clipId: String, durationMs: Long) {
        commitProjectChange(TimelineOperations.trimVideoClip(_activeProject.value, clipId, durationMs))
    }

    fun updateAudioConfig(recordUndo: Boolean = true, transform: (AudioTrackConfig) -> AudioTrackConfig) {
        val p = _activeProject.value
        commitProjectChange(p.copy(audioConfig = transform(p.audioConfig)), recordUndo)
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(1_200L)
            val savedId = repository.saveProject(_activeProject.value)
            if (_activeProject.value.id == 0L) {
                _activeProject.value = _activeProject.value.copy(id = savedId)
            }
        }
    }

    fun saveActiveProject() {
        autoSaveJob?.cancel()
        viewModelScope.launch {
            val id = repository.saveProject(_activeProject.value)
            _activeProject.value = _activeProject.value.copy(id = id)
            emitMessage("Project saved")
        }
    }

    fun renameProject(id: Long, newTitle: String) {
        viewModelScope.launch {
            repository.renameProject(id, newTitle)
            if (_activeProject.value.id == id) {
                _activeProject.value = _activeProject.value.copy(title = newTitle.trim().ifEmpty { "Untitled" })
            }
            emitMessage("Renamed project")
        }
    }

    fun duplicateProject(project: VideoProject) {
        viewModelScope.launch {
            repository.duplicateProject(project)
            emitMessage("Project duplicated")
        }
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            repository.deleteProject(id)
            emitMessage("Project deleted")
        }
    }

    // ==================== CREATE & AUTO CREATE ====================
    fun createBlankProject(preset: TypographyPreset? = null) {
        val prefs = settings.value
        val starter = allContent.value.firstOrNull() ?: AuthenticIslamicLibrary.allItems.first()
        val chosenPreset = preset ?: prefs.defaultTypographyPreset
        val scene = BuiltInScenes.allScenes.first()
        val durationMs = prefs.defaultDurationSeconds * 1000L
        val project = VideoProject(
            title = "نیا اردو پروجیکٹ",
            contentId = starter.id,
            backgroundId = scene.id,
            urduText = starter.urduText,
            referenceText = starter.sourceReference,
            durationSeconds = prefs.defaultDurationSeconds,
            typographyPreset = chosenPreset,
            videoClips = listOf(TimelineOperations.makeClipFromScene(scene, 0L, durationMs)),
            textLayers = TypographyPresets.buildLayers(
                preset = chosenPreset,
                urduText = starter.urduText,
                referenceText = starter.sourceReference,
                durationMs = durationMs
            ),
            audioConfig = AudioTrackConfig(sound = prefs.defaultAmbientSound, trimEndMs = durationMs),
            showWatermark = prefs.defaultWatermarkEnabled,
            watermarkText = prefs.defaultWatermarkText,
            resolution = prefs.defaultResolution,
            fps = prefs.defaultFps
        )
        loadIntoEditor(project)
    }

    fun updateAutoConfig(transform: (AutoCreateConfig) -> AutoCreateConfig) {
        _autoConfig.value = transform(_autoConfig.value)
    }

    fun runAutoCreate(exportDirectly: Boolean = false) {
        val cfg = _autoConfig.value
        val prefs = settings.value
        val candidates = allContent.value.filter { it.category == cfg.category }
            .ifEmpty { AuthenticIslamicLibrary.byCategory(cfg.category) }
        val moodMatched = candidates.filter { it.mood == cfg.mood }.ifEmpty { candidates }
        val item = moodMatched.firstOrNull() ?: AuthenticIslamicLibrary.allItems.first()

        val chosenBg = if (cfg.backgroundId != null) {
            BuiltInScenes.findById(cfg.backgroundId, importedBackgrounds.value) ?: BuiltInScenes.allScenes.first()
        } else {
            BuiltInScenes.matchForMood(cfg.mood, cfg.backgroundCategory)
        }

        val durationMs = cfg.durationSeconds * 1000L
        val project = VideoProject(
            title = item.titleUrdu,
            contentId = item.id,
            backgroundId = chosenBg.id,
            backgroundVideoUri = chosenBg.videoUri,
            urduText = item.urduText,
            referenceText = item.sourceReference,
            durationSeconds = cfg.durationSeconds,
            typographyPreset = cfg.typographyPreset,
            videoClips = listOf(TimelineOperations.makeClipFromScene(chosenBg, 0L, durationMs)),
            textLayers = TypographyPresets.buildLayers(
                preset = cfg.typographyPreset,
                urduText = item.urduText,
                referenceText = item.sourceReference,
                durationMs = durationMs
            ),
            audioConfig = AudioTrackConfig(
                sound = cfg.ambientSound,
                trimEndMs = durationMs,
                volume = 0.45f
            ),
            showWatermark = prefs.defaultWatermarkEnabled,
            watermarkText = prefs.defaultWatermarkText,
            resolution = prefs.defaultResolution,
            fps = prefs.defaultFps
        )

        viewModelScope.launch {
            val savedId = repository.saveProject(project)
            loadIntoEditor(project.copy(id = savedId))
            if (exportDirectly) exportActiveProject()
            else emitMessage("اردو ڈرافٹ تیار ہے — ایکسپورٹ سے پہلے ترمیم کریں")
        }
    }

    fun startEditorWithContent(item: IslamicContentItem) {
        val prefs = settings.value
        val scene = BuiltInScenes.matchForMood(item.mood)
        val durationMs = prefs.defaultDurationSeconds * 1000L
        val project = VideoProject(
            title = item.titleUrdu,
            contentId = item.id,
            backgroundId = scene.id,
            urduText = item.urduText,
            referenceText = item.sourceReference,
            durationSeconds = prefs.defaultDurationSeconds,
            typographyPreset = prefs.defaultTypographyPreset,
            videoClips = listOf(TimelineOperations.makeClipFromScene(scene, 0L, durationMs)),
            textLayers = TypographyPresets.buildLayers(
                preset = prefs.defaultTypographyPreset,
                urduText = item.urduText,
                referenceText = item.sourceReference,
                durationMs = durationMs
            ),
            audioConfig = AudioTrackConfig(sound = prefs.defaultAmbientSound, trimEndMs = durationMs),
            showWatermark = prefs.defaultWatermarkEnabled,
            watermarkText = prefs.defaultWatermarkText,
            resolution = prefs.defaultResolution,
            fps = prefs.defaultFps
        )
        loadIntoEditor(project)
    }

    fun openProject(project: VideoProject) {
        val bg = BuiltInScenes.findById(project.backgroundId, importedBackgrounds.value) ?: BuiltInScenes.allScenes.first()
        var hydrated = TimelineOperations.ensureProjectHasTracks(project, bg)
        if (hydrated.textLayers.isEmpty()) {
            hydrated = hydrated.copy(
                textLayers = TypographyPresets.buildLayers(
                    preset = hydrated.typographyPreset,
                    urduText = hydrated.urduText,
                    referenceText = hydrated.referenceText,
                    durationMs = hydrated.totalDurationMs
                )
            )
        }
        loadIntoEditor(hydrated)
    }

    private fun loadIntoEditor(project: VideoProject) {
        undoStack.clear()
        syncUndoFlags()
        _activeProject.value = project
        navigateTo(NoorScreen.Editor)
    }

    fun selectBackgroundScene(scene: BackgroundScene, returnToEditor: Boolean, appendAsClip: Boolean = false) {
        val cur = _activeProject.value
        val nextProject = if (appendAsClip) {
            val endMs = cur.videoClips.sumOf { it.durationMs }.coerceAtLeast(0L)
            val newClip = TimelineOperations.makeClipFromScene(scene, endMs, 6_000L)
            val clips = TimelineOperations.recalculateVideoTrackStarts(cur.videoClips + newClip)
            val newSec = (clips.sumOf { it.durationMs } / 1000L).toInt().coerceIn(5, 120)
            cur.copy(videoClips = clips, durationSeconds = newSec)
        } else {
            val firstClipDur = cur.videoClips.firstOrNull()?.durationMs ?: cur.totalDurationMs
            val replacement = TimelineOperations.makeClipFromScene(scene, 0L, firstClipDur)
            val clips = if (cur.videoClips.isEmpty()) listOf(replacement)
            else listOf(replacement) + cur.videoClips.drop(1)
            cur.copy(
                backgroundId = scene.id,
                backgroundVideoUri = scene.videoUri,
                videoClips = TimelineOperations.recalculateVideoTrackStarts(clips)
            )
        }
        commitProjectChange(nextProject)
        if (returnToEditor) navigateBack() else navigateTo(NoorScreen.Editor)
    }

    // ==================== MEDIA & FAVORITES ====================
    fun toggleFavorite(contentId: String) {
        val isFav = favoriteIds.value.contains(contentId)
        viewModelScope.launch { repository.toggleFavorite(contentId, isFav) }
    }

    fun toggleFavoriteMedia(mediaId: String) {
        val isFav = favoriteMediaIds.value.contains(mediaId)
        viewModelScope.launch { repository.toggleFavoriteMedia(mediaId, isFav) }
    }

    fun importUserVideo(uri: Uri, applyImmediatelyToEditor: Boolean = false, appendMode: Boolean = false) {
        viewModelScope.launch {
            _isImporting.value = true
            val result = repository.importVideoFromUri(uri)
            _isImporting.value = false
            result.onSuccess { scene ->
                refreshStorageUsage()
                emitMessage("Imported \"${scene.title}\"")
                if (applyImmediatelyToEditor) {
                    selectBackgroundScene(scene, returnToEditor = true, appendAsClip = appendMode)
                }
            }.onFailure { err ->
                emitMessage("Import failed: ${err.message ?: "Unsupported video"}")
            }
        }
    }

    fun deleteImportedBackground(scene: BackgroundScene) {
        viewModelScope.launch {
            repository.deleteImportedBackground(scene)
            refreshStorageUsage()
            emitMessage("Deleted imported video")
        }
    }

    fun importCustomAudio(uri: Uri, applyToEditor: Boolean = true) {
        viewModelScope.launch {
            _isImporting.value = true
            val result = repository.importAudioFromUri(uri)
            _isImporting.value = false
            result.onSuccess { item ->
                refreshStorageUsage()
                if (applyToEditor) {
                    updateAudioConfig {
                        it.copy(
                            sound = AmbientSound.CUSTOM,
                            customAudioUri = item.filePath,
                            customAudioName = item.title,
                            trimStartMs = 0L,
                            trimEndMs = item.durationMs.coerceAtMost(_activeProject.value.totalDurationMs),
                            muted = false
                        )
                    }
                }
                emitMessage("Added audio: ${item.title}")
            }.onFailure { err ->
                emitMessage("Audio import failed: ${err.message ?: "Unsupported format"}")
            }
        }
    }

    fun selectImportedAudio(item: ImportedAudioItem) {
        updateAudioConfig {
            it.copy(
                sound = AmbientSound.CUSTOM,
                customAudioUri = item.filePath,
                customAudioName = item.title,
                trimStartMs = 0L,
                trimEndMs = item.durationMs.coerceAtMost(_activeProject.value.totalDurationMs),
                muted = false
            )
        }
        emitMessage("Selected \"${item.title}\"")
    }

    fun deleteImportedAudio(item: ImportedAudioItem) {
        viewModelScope.launch {
            repository.deleteImportedAudio(item)
            refreshStorageUsage()
            emitMessage("Removed audio file")
        }
    }

    // ==================== EXPORT, GALLERY & SHARE ====================
    fun exportActiveProject() {
        if (exportJob?.isActive == true) return
        val current = _activeProject.value
        val lowRam = settings.value.lowRamMode

        exportJob = viewModelScope.launch {
            try {
                val id = repository.saveProject(current)
                val persisted = current.copy(id = id)
                _activeProject.value = persisted

                _exportState.value = ExportState.Exporting(0.02f, "Starting MP4 renderer…")
                val result = exportEngine.exportProject(
                    project = persisted,
                    scenes = allBackgrounds.value,
                    lowRamMode = lowRam,
                    capabilities = encoderCapabilities,
                    onProgress = { pct, msg -> _exportState.value = ExportState.Exporting(pct, msg) }
                )
                result.onSuccess { rendered ->
                    val gallery = MediaExporterHelper.saveToGallery(app, rendered.filePath, rendered.title)
                    val savedWithUri = rendered.copy(galleryUri = gallery.getOrNull()?.toString())
                    val vidId = repository.saveExportedVideo(savedWithUri)
                    refreshStorageUsage()
                    _exportState.value = ExportState.Success(savedWithUri.copy(id = vidId))
                }.onFailure { err ->
                    _exportState.value = ExportState.Error(err.message ?: "Export failed on this device.")
                }
            } catch (_: CancellationException) {
                _exportState.value = ExportState.Idle
                emitMessage("Export cancelled")
            }
        }
    }

    fun cancelExport() {
        exportJob?.cancel()
        exportJob = null
        _exportState.value = ExportState.Idle
    }

    fun dismissExportState() {
        _exportState.value = ExportState.Idle
    }

    fun saveVideoToGallery(video: SavedVideo) {
        viewModelScope.launch {
            MediaExporterHelper.saveToGallery(app, video.filePath, video.title)
                .onSuccess { emitMessage("Saved to Movies/NoorVideo") }
                .onFailure { emitMessage("Gallery save failed: ${it.message}") }
        }
    }

    fun shareVideo(video: SavedVideo, target: ShareTarget = ShareTarget.SYSTEM) {
        val caption = "${video.title}\n${video.referenceText}\n#IslamicReminder #NoorVideo"
        MediaExporterHelper.shareVideo(app, video.filePath, caption, target)
            .onFailure { emitMessage("Share failed: ${it.message}") }
    }

    fun deleteSavedVideo(video: SavedVideo) {
        viewModelScope.launch {
            repository.deleteSavedVideo(video)
            refreshStorageUsage()
            emitMessage("Video deleted")
        }
    }

    // ==================== SETTINGS & STORAGE ====================
    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch { repository.updateSettings(transform) }
    }

    fun refreshStorageUsage() {
        viewModelScope.launch { _storageBytes.value = repository.storageUsageBytes() }
    }

    fun clearThumbCache() {
        viewModelScope.launch {
            repository.clearThumbCache()
            refreshStorageUsage()
            emitMessage("Thumbnail cache cleared")
        }
    }

    fun getSceneFor(backgroundId: String): BackgroundScene =
        BuiltInScenes.findById(backgroundId, importedBackgrounds.value) ?: BuiltInScenes.allScenes.first()

    private fun emitMessage(msg: String) {
        viewModelScope.launch { _messages.emit(msg) }
    }

    private fun buildStarterProject(): VideoProject {
        val starter = AuthenticIslamicLibrary.allItems.first()
        val scene = BuiltInScenes.allScenes.first()
        val durMs = 15_000L
        return VideoProject(
            title = starter.titleUrdu,
            contentId = starter.id,
            backgroundId = scene.id,
            urduText = starter.urduText,
            referenceText = starter.sourceReference,
            durationSeconds = 15,
            typographyPreset = TypographyPreset.ELEGANT_QURAN,
            videoClips = listOf(TimelineOperations.makeClipFromScene(scene, 0L, durMs)),
            textLayers = TypographyPresets.buildLayers(
                preset = TypographyPreset.ELEGANT_QURAN,
                urduText = starter.urduText,
                referenceText = starter.sourceReference,
                durationMs = durMs
            ),
            audioConfig = AudioTrackConfig(sound = AmbientSound.NONE, trimEndMs = durMs)
        )
    }
}
