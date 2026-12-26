package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NoorVideoApp
import com.example.data.content.AuthenticIslamicLibrary
import com.example.data.content.BuiltInScenes
import com.example.data.model.AmbientSound
import com.example.data.model.AnimationStyle
import com.example.data.model.BackgroundCategory
import com.example.data.model.BackgroundScene
import com.example.data.model.ContentCategory
import com.example.data.model.ExportResolution
import com.example.data.model.ExportState
import com.example.data.model.FontChoice
import com.example.data.model.IslamicContentItem
import com.example.data.model.LanguageMode
import com.example.data.model.SavedVideo
import com.example.data.model.TextStylePreset
import com.example.data.model.UserSettings
import com.example.data.model.VideoProject
import com.example.video.MediaExporterHelper
import com.example.video.ShareTarget
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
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
    data class Backgrounds(val selectionModeForEditor: Boolean = false) : NoorScreen
    data object Editor : NoorScreen
    data object Projects : NoorScreen
    data object SavedVideos : NoorScreen
    data object Settings : NoorScreen
}

data class AutoCreateConfig(
    val category: ContentCategory = ContentCategory.QURAN,
    val languageMode: LanguageMode = LanguageMode.ARABIC_ENGLISH,
    val backgroundId: String? = null, // null = smart auto-match by mood
    val durationSeconds: Int = 15,
    val textStylePreset: TextStylePreset = TextStylePreset.CLASSIC_GOLD,
    val arabicFont: FontChoice = FontChoice.AMIRI,
    val animationStyle: AnimationStyle = AnimationStyle.FADE_IN,
    val ambientSound: AmbientSound = AmbientSound.RAIN
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NoorVideoApp
    private val repository = app.container.repository
    private val exportEngine = app.container.exportEngine

    // Navigation backstack
    private val _backStack = MutableStateFlow<List<NoorScreen>>(listOf(NoorScreen.Home))
    val currentScreen: StateFlow<NoorScreen> = _backStack
        .combine(_backStack) { stack, _ -> stack.lastOrNull() ?: NoorScreen.Home }
        .stateIn(viewModelScope, SharingStarted.Eagerly, NoorScreen.Home)

    // Library & persisted data
    val allContent: List<IslamicContentItem> = repository.allContent
    val projects: StateFlow<List<VideoProject>> = repository.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val savedVideos: StateFlow<List<SavedVideo>> = repository.savedVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val importedBackgrounds: StateFlow<List<BackgroundScene>> = repository.importedBackgrounds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allBackgrounds: StateFlow<List<BackgroundScene>> = importedBackgrounds
        .combine(MutableStateFlow(repository.builtInScenes)) { imported, builtIn ->
            imported + builtIn
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, repository.builtInScenes)
    val favoriteIds: StateFlow<Set<String>> = repository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())
    val settings: StateFlow<UserSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    // Editor & Auto Create state
    private val _autoConfig = MutableStateFlow(AutoCreateConfig())
    val autoConfig: StateFlow<AutoCreateConfig> = _autoConfig.asStateFlow()

    private val _activeProject = MutableStateFlow(createDefaultProject())
    val activeProject: StateFlow<VideoProject> = _activeProject.asStateFlow()

    private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
    val exportState: StateFlow<ExportState> = _exportState.asStateFlow()

    private val _isImporting = MutableStateFlow(false)
    val isImporting: StateFlow<Boolean> = _isImporting.asStateFlow()

    private val _selectedBgCategory = MutableStateFlow(BackgroundCategory.ALL)
    val selectedBgCategory: StateFlow<BackgroundCategory> = _selectedBgCategory.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var exportJob: Job? = null

    init {
        viewModelScope.launch {
            settings.collect { prefs ->
                // Sync default auto-create config gently on first load
                if (_autoConfig.value.durationSeconds == 15 && prefs.defaultDurationSeconds != 15) {
                    _autoConfig.value = _autoConfig.value.copy(
                        languageMode = prefs.defaultLanguage,
                        durationSeconds = prefs.defaultDurationSeconds,
                        ambientSound = prefs.defaultAmbientSound
                    )
                }
            }
        }
    }

    // ==================== NAVIGATION ====================
    fun navigateTo(screen: NoorScreen) {
        val current = _backStack.value
        if (current.lastOrNull() == screen) return
        _backStack.value = current + screen
    }

    fun switchTopLevelTab(screen: NoorScreen) {
        _backStack.value = if (screen == NoorScreen.Home) {
            listOf(NoorScreen.Home)
        } else {
            listOf(NoorScreen.Home, screen)
        }
    }

    fun navigateBack(): Boolean {
        val current = _backStack.value
        if (current.size <= 1) return false
        _backStack.value = current.dropLast(1)
        return true
    }

    // ==================== AUTO CREATE ====================
    fun updateAutoConfig(transform: (AutoCreateConfig) -> AutoCreateConfig) {
        _autoConfig.value = transform(_autoConfig.value)
    }

    fun runAutoCreate(exportImmediately: Boolean = false) {
        val cfg = _autoConfig.value
        val prefs = settings.value
        val candidates = AuthenticIslamicLibrary.byCategory(cfg.category)
        val item = candidates.randomOrNull() ?: AuthenticIslamicLibrary.allItems.first()
        val chosenBg = if (cfg.backgroundId != null) {
            BuiltInScenes.findById(cfg.backgroundId, importedBackgrounds.value) ?: BuiltInScenes.allScenes.first()
        } else {
            BuiltInScenes.matchForMood(item.mood)
        }
        val sound = if (cfg.ambientSound == AmbientSound.NONE) AmbientSound.NONE else chosenBg.suggestedSound

        val project = VideoProject(
            title = item.title,
            contentId = item.id,
            backgroundId = chosenBg.id,
            backgroundVideoUri = chosenBg.videoUri,
            arabicText = item.arabicText,
            urduText = item.urduTranslation,
            englishText = item.englishTranslation,
            referenceText = item.reference,
            languageMode = cfg.languageMode,
            durationSeconds = cfg.durationSeconds,
            textStylePreset = cfg.textStylePreset,
            arabicFont = cfg.arabicFont,
            translationFont = if (cfg.languageMode == LanguageMode.ARABIC_URDU) FontChoice.NASTALIQ else FontChoice.JAKARTA,
            animationStyle = cfg.animationStyle,
            shadowEnabled = true,
            shadowRadius = 11f,
            overlayDarkness = 0.44f,
            ambientSound = sound,
            audioVolume = 0.55f,
            showWatermark = prefs.defaultWatermarkEnabled,
            watermarkText = prefs.defaultWatermarkText,
            showBismillah = item.category == ContentCategory.QURAN,
            trimStartMs = 0L,
            trimEndMs = (cfg.durationSeconds * 1000L).coerceAtMost(chosenBg.durationMs),
            resolution = prefs.defaultResolution,
            fps = prefs.defaultFps
        )

        viewModelScope.launch {
            val savedId = repository.saveProject(project)
            val persisted = project.copy(id = savedId)
            _activeProject.value = persisted
            if (exportImmediately) {
                navigateTo(NoorScreen.Editor)
                exportActiveProject()
            } else {
                _messages.emit("Generated: ${item.title}")
                navigateTo(NoorScreen.Editor)
            }
        }
    }

    // ==================== CONTENT & BACKGROUNDS ====================
    fun startEditorWithContent(item: IslamicContentItem) {
        val prefs = settings.value
        val bg = BuiltInScenes.matchForMood(item.mood)
        val project = VideoProject(
            title = item.title,
            contentId = item.id,
            backgroundId = bg.id,
            backgroundVideoUri = bg.videoUri,
            arabicText = item.arabicText,
            urduText = item.urduTranslation,
            englishText = item.englishTranslation,
            referenceText = item.reference,
            languageMode = prefs.defaultLanguage,
            durationSeconds = prefs.defaultDurationSeconds,
            textStylePreset = TextStylePreset.CLASSIC_GOLD,
            arabicFont = FontChoice.AMIRI,
            translationFont = FontChoice.JAKARTA,
            animationStyle = AnimationStyle.FADE_IN,
            ambientSound = bg.suggestedSound,
            showWatermark = prefs.defaultWatermarkEnabled,
            watermarkText = prefs.defaultWatermarkText,
            showBismillah = item.category == ContentCategory.QURAN,
            resolution = prefs.defaultResolution,
            fps = prefs.defaultFps
        )
        _activeProject.value = project
        navigateTo(NoorScreen.Editor)
    }

    fun selectBackgroundScene(scene: BackgroundScene, returnToEditor: Boolean) {
        val current = _activeProject.value
        val maxTrim = scene.durationMs.coerceAtLeast(3_000L)
        _activeProject.value = current.copy(
            backgroundId = scene.id,
            backgroundVideoUri = scene.videoUri,
            trimStartMs = 0L,
            trimEndMs = (current.durationSeconds * 1000L).coerceAtMost(maxTrim),
            ambientSound = if (scene.isImported) AmbientSound.NONE else current.ambientSound
        )
        if (returnToEditor) {
            navigateBack()
        } else {
            navigateTo(NoorScreen.Editor)
        }
    }

    fun openProject(project: VideoProject) {
        _activeProject.value = project
        navigateTo(NoorScreen.Editor)
    }

    fun toggleFavorite(contentId: String) {
        val isFav = favoriteIds.value.contains(contentId)
        viewModelScope.launch {
            repository.toggleFavorite(contentId, isFav)
        }
    }

    fun setBgCategory(category: BackgroundCategory) {
        _selectedBgCategory.value = category
    }

    fun importUserVideo(uri: Uri, applyImmediatelyToEditor: Boolean = false) {
        viewModelScope.launch {
            _isImporting.value = true
            val result = repository.importVideoFromUri(uri)
            _isImporting.value = false
            result.onSuccess { scene ->
                _messages.emit("Imported \"${scene.title}\"")
                if (applyImmediatelyToEditor) {
                    selectBackgroundScene(scene, returnToEditor = true)
                }
            }.onFailure { err ->
                _messages.emit("Import failed: ${err.message ?: "Unsupported video"}")
            }
        }
    }

    fun deleteImportedBackground(scene: BackgroundScene) {
        viewModelScope.launch {
            repository.deleteImportedBackground(scene)
            _messages.emit("Removed imported video")
        }
    }

    fun importCustomAudio(uri: Uri) {
        viewModelScope.launch {
            _isImporting.value = true
            val result = repository.importAudioFromUri(uri)
            _isImporting.value = false
            result.onSuccess { (path, name) ->
                _activeProject.value = _activeProject.value.copy(
                    ambientSound = AmbientSound.CUSTOM,
                    customAudioUri = path,
                    customAudioName = name
                )
                _messages.emit("Added audio: $name")
            }.onFailure { err ->
                _messages.emit("Audio import failed: ${err.message ?: "Unsupported file"}")
            }
        }
    }

    // ==================== EDITOR MUTATIONS ====================
    fun updateActiveProject(transform: (VideoProject) -> VideoProject) {
        _activeProject.value = transform(_activeProject.value)
    }

    fun saveActiveProject() {
        viewModelScope.launch {
            val savedId = repository.saveProject(_activeProject.value)
            _activeProject.value = _activeProject.value.copy(id = savedId)
            _messages.emit("Project saved offline")
        }
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            repository.deleteProject(id)
            _messages.emit("Project deleted")
        }
    }

    fun getBackgroundFor(project: VideoProject): BackgroundScene {
        return BuiltInScenes.findById(project.backgroundId, importedBackgrounds.value)
            ?: BuiltInScenes.allScenes.first()
    }

    // ==================== EXPORT, GALLERY & SHARE ====================
    fun exportActiveProject() {
        if (exportJob?.isActive == true) return
        val current = _activeProject.value
        val scene = getBackgroundFor(current)
        val lowRam = settings.value.lowRamMode

        exportJob = viewModelScope.launch {
            try {
                // Auto-save project before rendering
                val projectId = repository.saveProject(current)
                val persistedProject = current.copy(id = projectId)
                _activeProject.value = persistedProject

                _exportState.value = ExportState.Exporting(0.02f, "Starting MP4 renderer…")
                val result = exportEngine.exportProject(
                    project = persistedProject,
                    scene = scene,
                    lowRamMode = lowRam,
                    onProgress = { pct, msg ->
                        _exportState.value = ExportState.Exporting(pct, msg)
                    }
                )
                result.onSuccess { rendered ->
                    val galleryResult = MediaExporterHelper.saveToGallery(app, rendered.filePath, rendered.title)
                    val savedWithUri = rendered.copy(galleryUri = galleryResult.getOrNull()?.toString())
                    val id = repository.saveExportedVideo(savedWithUri)
                    _exportState.value = ExportState.Success(savedWithUri.copy(id = id))
                }.onFailure { err ->
                    _exportState.value = ExportState.Error(
                        err.message ?: "Unable to render video on this device. Try 720p mode."
                    )
                }
            } catch (_: CancellationException) {
                _exportState.value = ExportState.Idle
                _messages.emit("Export cancelled")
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
            val result = MediaExporterHelper.saveToGallery(app, video.filePath, video.title)
            result.onSuccess {
                _messages.emit("Saved to Movies/NoorVideo")
            }.onFailure {
                _messages.emit("Gallery save failed: ${it.message}")
            }
        }
    }

    fun shareVideo(video: SavedVideo, target: ShareTarget = ShareTarget.SYSTEM) {
        val caption = "${video.title}\n${video.referenceText}\n#IslamicReminder #Quran #Hadith #NoorVideo"
        val res = MediaExporterHelper.shareVideo(app, video.filePath, caption, target)
        res.onFailure {
            viewModelScope.launch { _messages.emit("Share failed: ${it.message}") }
        }
    }

    fun deleteSavedVideo(video: SavedVideo) {
        viewModelScope.launch {
            repository.deleteSavedVideo(video)
            _messages.emit("Video deleted")
        }
    }

    // ==================== SETTINGS ====================
    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch {
            repository.updateSettings(transform)
        }
    }

    private fun createDefaultProject(): VideoProject {
        val starter = AuthenticIslamicLibrary.allItems.first()
        val bg = BuiltInScenes.matchForMood(starter.mood)
        return VideoProject(
            title = starter.title,
            contentId = starter.id,
            backgroundId = bg.id,
            backgroundVideoUri = bg.videoUri,
            arabicText = starter.arabicText,
            urduText = starter.urduTranslation,
            englishText = starter.englishTranslation,
            referenceText = starter.reference,
            languageMode = LanguageMode.ARABIC_ENGLISH,
            durationSeconds = 15,
            textStylePreset = TextStylePreset.CLASSIC_GOLD,
            arabicFont = FontChoice.AMIRI,
            translationFont = FontChoice.JAKARTA,
            animationStyle = AnimationStyle.FADE_IN,
            ambientSound = bg.suggestedSound,
            showBismillah = true
        )
    }
}
