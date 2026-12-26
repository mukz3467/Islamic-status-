package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ContentCategory
import com.example.data.model.MediaTab
import com.example.ui.MainViewModel
import com.example.ui.NoorScreen
import com.example.ui.components.ExportProgressDialog
import com.example.ui.components.NoorAtmosphereBackground
import com.example.ui.screens.AutoCreateScreen
import com.example.ui.screens.BackgroundLibraryScreen
import com.example.ui.screens.ContentLibraryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SavedVideosScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VideoEditorScreen
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldMuted
import com.example.ui.theme.NoorVideoTheme
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioPanelElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            NoorVideoTheme(themeMode = settings.themeMode) {
                NoorVideoRoot(vm = vm)
            }
        }
    }
}

private data class BottomTabItem(
    val label: String,
    val screen: NoorScreen,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun NoorVideoRoot(vm: MainViewModel = viewModel()) {
    val currentScreen by vm.currentScreen.collectAsStateWithLifecycle()
    val allContent by vm.allContent.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    val savedVideos by vm.savedVideos.collectAsStateWithLifecycle()
    val allBackgrounds by vm.allBackgrounds.collectAsStateWithLifecycle()
    val importedAudio by vm.importedAudio.collectAsStateWithLifecycle()
    val favoriteIds by vm.favoriteIds.collectAsStateWithLifecycle()
    val favoriteMediaIds by vm.favoriteMediaIds.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val autoConfig by vm.autoConfig.collectAsStateWithLifecycle()
    val activeProject by vm.activeProject.collectAsStateWithLifecycle()
    val canUndo by vm.canUndo.collectAsStateWithLifecycle()
    val canRedo by vm.canRedo.collectAsStateWithLifecycle()
    val exportState by vm.exportState.collectAsStateWithLifecycle()
    val isImporting by vm.isImporting.collectAsStateWithLifecycle()
    val storageBytes by vm.storageBytes.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val topLevelTabs = remember {
        listOf(
            BottomTabItem("Home", NoorScreen.Home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            BottomTabItem(
                "Library",
                NoorScreen.ContentLibrary(ContentCategory.QURAN),
                Icons.Filled.MenuBook,
                Icons.Outlined.MenuBook,
                "nav_library"
            ),
            BottomTabItem(
                "Media",
                NoorScreen.Backgrounds(false, MediaTab.ALL, false),
                Icons.Filled.Collections,
                Icons.Outlined.Collections,
                "nav_scenes"
            ),
            BottomTabItem(
                "Videos",
                NoorScreen.SavedVideos,
                Icons.Filled.VideoLibrary,
                Icons.Outlined.VideoLibrary,
                "nav_saved"
            )
        )
    }

    val showBottomBar = currentScreen is NoorScreen.Home ||
        currentScreen is NoorScreen.ContentLibrary ||
        (currentScreen is NoorScreen.Backgrounds && !(currentScreen as NoorScreen.Backgrounds).selectionModeForEditor) ||
        currentScreen is NoorScreen.SavedVideos

    NoorAtmosphereBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = StudioPanelElevated,
                        contentColor = TextPrimary,
                        actionColor = EmeraldAccent
                    )
                }
            },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = StudioPanel,
                        contentColor = TextPrimary
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = when (tab.screen) {
                                is NoorScreen.Home -> currentScreen is NoorScreen.Home
                                is NoorScreen.ContentLibrary -> currentScreen is NoorScreen.ContentLibrary
                                is NoorScreen.Backgrounds -> currentScreen is NoorScreen.Backgrounds
                                is NoorScreen.SavedVideos -> currentScreen is NoorScreen.SavedVideos
                                else -> false
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.switchTopLevelTab(tab.screen) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = EmeraldAccent,
                                    selectedTextColor = TextPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = EmeraldMuted
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "noor_screen_transition"
            ) { screen ->
                when (screen) {
                    is NoorScreen.Home -> HomeScreen(
                        contentList = allContent,
                        scenes = allBackgrounds,
                        projects = projects,
                        savedCount = savedVideos.size,
                        onNavigate = { vm.navigateTo(it) },
                        onCreateBlank = { vm.createBlankProject() },
                        onOpenProject = { vm.openProject(it) },
                        onDeleteProject = { vm.deleteProject(it) },
                        onQuickCreate = { vm.startEditorWithContent(it) },
                        onApplyTemplate = { preset -> vm.createBlankProject(preset) },
                        contentPadding = innerPadding
                    )

                    is NoorScreen.AutoCreate -> AutoCreateScreen(
                        config = autoConfig,
                        scenes = allBackgrounds,
                        onUpdateConfig = { vm.updateAutoConfig(it) },
                        onAutoCreate = { exportNow -> vm.runAutoCreate(exportNow) },
                        onBack = { vm.navigateBack() },
                        contentPadding = innerPadding
                    )

                    is NoorScreen.ContentLibrary -> ContentLibraryScreen(
                        initialCategory = screen.initialCategory,
                        allContent = allContent,
                        favoriteIds = favoriteIds,
                        onToggleFavorite = { vm.toggleFavorite(it) },
                        onCreateVideo = { vm.startEditorWithContent(it) },
                        onBack = { vm.navigateBack() },
                        contentPadding = innerPadding
                    )

                    is NoorScreen.Backgrounds -> BackgroundLibraryScreen(
                        scenes = allBackgrounds,
                        importedAudio = importedAudio,
                        favoriteMediaIds = favoriteMediaIds,
                        initialTab = screen.initialTab,
                        isImporting = isImporting,
                        selectionModeForEditor = screen.selectionModeForEditor,
                        appendClipMode = screen.appendClipMode,
                        onSelectScene = { scene ->
                            vm.selectBackgroundScene(
                                scene = scene,
                                returnToEditor = screen.selectionModeForEditor,
                                appendAsClip = screen.appendClipMode
                            )
                        },
                        onToggleFavoriteMedia = { vm.toggleFavoriteMedia(it) },
                        onImportVideo = { uri ->
                            vm.importUserVideo(
                                uri = uri,
                                applyImmediatelyToEditor = screen.selectionModeForEditor,
                                appendMode = screen.appendClipMode
                            )
                        },
                        onDeleteImported = { vm.deleteImportedBackground(it) },
                        onImportAudio = { uri ->
                            vm.importCustomAudio(uri, applyToEditor = screen.selectionModeForEditor)
                        },
                        onSelectImportedAudio = { item ->
                            vm.selectImportedAudio(item)
                            if (screen.selectionModeForEditor) vm.navigateBack()
                            else vm.navigateTo(NoorScreen.Editor)
                        },
                        onDeleteImportedAudio = { vm.deleteImportedAudio(it) },
                        onBack = { vm.navigateBack() },
                        contentPadding = innerPadding
                    )

                    is NoorScreen.Editor -> VideoEditorScreen(
                        project = activeProject,
                        scenes = allBackgrounds,
                        importedAudio = importedAudio,
                        capabilities = vm.encoderCapabilities,
                        canUndo = canUndo,
                        canRedo = canRedo,
                        onUndo = { vm.undo() },
                        onRedo = { vm.redo() },
                        onUpdateProject = { recordUndo, fn -> vm.updateActiveProject(recordUndo, fn) },
                        onApplyPreset = { vm.applyTypographyPreset(it) },
                        onUpdateTextLayer = { id, rec, fn -> vm.updateTextLayer(id, rec, fn) },
                        onAddCustomText = { ms -> vm.addCustomTextLayer(ms) },
                        onSplitText = { id, ms -> vm.splitTextLayerAt(id, ms) },
                        onDuplicateText = { id -> vm.duplicateTextLayer(id) },
                        onDeleteText = { id -> vm.deleteTextLayer(id) },
                        onShiftText = { id, delta -> vm.shiftTextLayer(id, delta) },
                        onMoveLayerOrder = { id, forward -> vm.moveLayerOrder(id, forward) },
                        onSplitVideoClip = { id, ms -> vm.splitVideoClipAt(id, ms) },
                        onDuplicateVideoClip = { id -> vm.duplicateVideoClip(id) },
                        onDeleteVideoClip = { id -> vm.deleteVideoClip(id) },
                        onTrimVideoClip = { id, dur -> vm.trimVideoClip(id, dur) },
                        onUpdateAudio = { rec, fn -> vm.updateAudioConfig(rec, fn) },
                        onSelectImportedAudio = { vm.selectImportedAudio(it) },
                        onOpenScenePicker = { appendMode ->
                            vm.navigateTo(
                                NoorScreen.Backgrounds(
                                    selectionModeForEditor = true,
                                    initialTab = MediaTab.VIDEOS,
                                    appendClipMode = appendMode
                                )
                            )
                        },
                        onOpenContentLibrary = { vm.navigateTo(NoorScreen.ContentLibrary(ContentCategory.QURAN)) },
                        onImportAudio = { vm.importCustomAudio(it, applyToEditor = true) },
                        onSaveProject = { vm.saveActiveProject() },
                        onExport = { vm.exportActiveProject() },
                        onBack = { vm.navigateBack() },
                        contentPadding = innerPadding
                    )

                    is NoorScreen.Projects -> ProjectsScreen(
                        projects = projects,
                        scenes = allBackgrounds,
                        onOpenProject = { vm.openProject(it) },
                        onRenameProject = { id, title -> vm.renameProject(id, title) },
                        onDuplicateProject = { vm.duplicateProject(it) },
                        onDeleteProject = { vm.deleteProject(it) },
                        onCreateNew = { vm.navigateTo(NoorScreen.AutoCreate) },
                        onBack = { vm.navigateBack() },
                        contentPadding = innerPadding
                    )

                    is NoorScreen.SavedVideos -> SavedVideosScreen(
                        videos = savedVideos,
                        scenes = allBackgrounds,
                        onSaveGallery = { vm.saveVideoToGallery(it) },
                        onShare = { video, target -> vm.shareVideo(video, target) },
                        onDelete = { vm.deleteSavedVideo(it) },
                        onCreateNew = { vm.navigateTo(NoorScreen.AutoCreate) },
                        onBack = { vm.navigateBack() },
                        contentPadding = innerPadding
                    )

                    is NoorScreen.Settings -> SettingsScreen(
                        settings = settings,
                        capabilities = vm.encoderCapabilities,
                        storageBytes = storageBytes,
                        onUpdateSettings = { vm.updateSettings(it) },
                        onClearCache = { vm.clearThumbCache() },
                        onBack = { vm.navigateBack() },
                        contentPadding = innerPadding
                    )
                }
            }
        }
    }

    ExportProgressDialog(
        state = exportState,
        onCancel = { vm.cancelExport() },
        onRetry = { vm.exportActiveProject() },
        onDismiss = { vm.dismissExportState() },
        onSaveGallery = { vm.saveVideoToGallery(it) },
        onShare = { video, target -> vm.shareVideo(video, target) },
        onViewSaved = { vm.switchTopLevelTab(NoorScreen.SavedVideos) }
    )
}
