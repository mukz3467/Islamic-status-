package com.example.ui.screens

import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BackgroundCategory
import com.example.data.model.BackgroundScene
import com.example.data.model.ImportedAudioItem
import com.example.data.model.MediaTab
import com.example.editing.TimelineOperations
import com.example.ui.components.NoorEmptyState
import com.example.ui.components.ProceduralSceneThumbnail
import com.example.ui.components.RealVideoTextureSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldMuted
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioDivider
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioPanelElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import java.io.File

@Composable
fun BackgroundLibraryScreen(
    scenes: List<BackgroundScene>,
    importedAudio: List<ImportedAudioItem>,
    favoriteMediaIds: Set<String>,
    initialTab: MediaTab,
    isImporting: Boolean,
    selectionModeForEditor: Boolean,
    appendClipMode: Boolean,
    onSelectScene: (BackgroundScene) -> Unit,
    onToggleFavoriteMedia: (String) -> Unit,
    onImportVideo: (Uri) -> Unit,
    onDeleteImported: (BackgroundScene) -> Unit,
    onImportAudio: (Uri) -> Unit,
    onSelectImportedAudio: (ImportedAudioItem) -> Unit,
    onDeleteImportedAudio: (ImportedAudioItem) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var selectedCategory by remember { mutableStateOf(BackgroundCategory.ALL) }
    var previewScene by remember { mutableStateOf<BackgroundScene?>(null) }
    var playingAudioId by remember { mutableStateOf<String?>(null) }

    // Manage single active audio preview MediaPlayer
    DisposableEffect(playingAudioId) {
        val item = importedAudio.find { it.id == playingAudioId }
        val player = if (item != null && File(item.filePath).exists()) {
            runCatching {
                MediaPlayer().apply {
                    setDataSource(item.filePath)
                    setOnCompletionListener { playingAudioId = null }
                    prepare()
                    start()
                }
            }.getOrNull()
        } else null
        onDispose {
            runCatching {
                player?.stop()
                player?.release()
            }
        }
    }

    // Zero-permission Android Photo Picker for importing user videos
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportVideo(uri)
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) onImportAudio(uri)
    }

    val filteredScenes = remember(scenes, selectedTab, selectedCategory, favoriteMediaIds) {
        val base = when (selectedTab) {
            MediaTab.ALL, MediaTab.VIDEOS -> scenes
            MediaTab.FAVORITES -> scenes.filter { favoriteMediaIds.contains(it.id) }
            MediaTab.IMPORTED -> scenes.filter { it.isImported }
            MediaTab.AUDIO -> emptyList()
        }
        if (selectedTab == MediaTab.AUDIO || selectedCategory == BackgroundCategory.ALL) {
            base
        } else {
            base.filter { it.category == selectedCategory }
        }
    }

    val headerTitle = when {
        appendClipMode -> "Append Video Clip"
        selectionModeForEditor -> "Replace Scene"
        else -> "Media Library"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("backgrounds_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Column {
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Offline bundled MP4 clips, motion scenes & audio",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Dual Import Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        videoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    enabled = !isImporting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldAccent,
                        contentColor = Color(0xFF04140E)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("import_video_button")
                ) {
                    if (isImporting) {
                        CircularProgressIndicator(
                            color = Color(0xFF04140E),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Importing…", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import Video", fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = { audioPickerLauncher.launch("audio/*") },
                    enabled = !isImporting,
                    border = BorderStroke(1.dp, StudioDivider),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("import_audio_button")
                ) {
                    Icon(Icons.Outlined.AudioFile, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import Audio", color = TextPrimary)
                }
            }

            // MediaTab selector
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MediaTab.entries) { tab ->
                    StudioChip(
                        label = tab.displayName,
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab }
                    )
                }
            }

            // Category chips for video tabs
            if (selectedTab != MediaTab.AUDIO) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(BackgroundCategory.entries) { cat ->
                        StudioChip(
                            label = cat.displayName,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
            }

            if (selectedTab == MediaTab.AUDIO) {
                AudioLibrarySection(
                    items = importedAudio,
                    playingAudioId = playingAudioId,
                    onTogglePlay = { id ->
                        playingAudioId = if (playingAudioId == id) null else id
                    },
                    onSelect = onSelectImportedAudio,
                    onDelete = { item ->
                        if (playingAudioId == item.id) playingAudioId = null
                        onDeleteImportedAudio(item)
                    },
                    onImportAudio = { audioPickerLauncher.launch("audio/*") },
                    bottomPadding = contentPadding.calculateBottomPadding() + 24.dp,
                    modifier = Modifier.weight(1f)
                )
            } else if (filteredScenes.isEmpty()) {
                NoorEmptyState(
                    icon = Icons.Outlined.VideoFile,
                    title = when (selectedTab) {
                        MediaTab.FAVORITES -> "No Favorite Scenes"
                        MediaTab.IMPORTED -> "No Imported Videos"
                        else -> "No Matching Clips"
                    },
                    subtitle = when (selectedTab) {
                        MediaTab.FAVORITES -> "Tap the heart icon on any video card to bookmark it."
                        MediaTab.IMPORTED -> "Import vertical or horizontal videos from your phone for offline editing."
                        else -> "Try selecting All categories to see all available scenes."
                    },
                    actionLabel = if (selectedTab == MediaTab.IMPORTED) "Import Video" else "Show All",
                    onAction = {
                        if (selectedTab == MediaTab.IMPORTED) {
                            videoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        } else {
                            selectedCategory = BackgroundCategory.ALL
                        }
                    }
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 152.dp),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredScenes, key = { it.id }) { scene ->
                        MediaSceneCard(
                            scene = scene,
                            isFavorite = favoriteMediaIds.contains(scene.id),
                            onPreview = { previewScene = scene },
                            onSelect = { onSelectScene(scene) },
                            onToggleFavorite = { onToggleFavoriteMedia(scene.id) },
                            onDelete = if (scene.isImported) ({ onDeleteImported(scene) }) else null
                        )
                    }
                }
            }
        }
    }

    // Playable Video / Scene Preview Dialog
    previewScene?.let { scene ->
        ScenePreviewDialog(
            scene = scene,
            ctaLabel = if (appendClipMode) "Append Clip" else "Use This Scene",
            onUse = {
                previewScene = null
                onSelectScene(scene)
            },
            onDismiss = { previewScene = null }
        )
    }
}

@Composable
private fun MediaSceneCard(
    scene: BackgroundScene,
    isFavorite: Boolean,
    onPreview: () -> Unit,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StudioPanel,
        border = BorderStroke(1.dp, StudioDivider),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 14f)
            .clickable(onClick = onSelect)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ProjectThumb(scene = scene, modifier = Modifier.fillMaxSize())

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x55000000), Color.Transparent, Color(0xE606080A))
                        )
                    )
            )

            // Badge
            Surface(
                color = Color(0xB8090B0E),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    if (scene.isRealVideo || scene.isImported) {
                        Icon(
                            Icons.Outlined.Videocam,
                            contentDescription = "Real MP4 video",
                            tint = EmeraldAccent,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                    }
                    Text(
                        text = when {
                            scene.isImported -> "Imported"
                            scene.isRealVideo -> "MP4"
                            else -> "Motion"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
            }

            // Top-right actions (favorite / delete)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete imported video",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove favorite" else "Bookmark scene",
                        tint = if (isFavorite) ChampagneGold else TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Center Play Preview Button
            IconButton(
                onClick = onPreview,
                modifier = Modifier.align(Alignment.Center)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0x99000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.PlayArrow,
                        contentDescription = "Preview ${scene.title}",
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Metadata Footer
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = scene.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${TimelineOperations.formatTimeMs(scene.durationMs)} • ${scene.resolutionLabel} • ${scene.orientationLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ScenePreviewDialog(
    scene: BackgroundScene,
    ctaLabel: String,
    onUse: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.widthIn(max = 420.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(scene.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "${scene.category.displayName} • ${scene.resolutionLabel} • ${TimelineOperations.formatTimeMs(scene.durationMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close preview", tint = TextPrimary)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(StudioPanel)
                ) {
                    when {
                        !scene.videoUri.isNullOrBlank() && File(scene.videoUri).exists() -> {
                            RealVideoTextureSurface(
                                sourceKey = "preview_${scene.videoUri}",
                                rawResId = null,
                                filePath = scene.videoUri,
                                isPlaying = true,
                                speed = 1f,
                                muted = false,
                                loop = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        scene.rawVideoRes != null -> {
                            RealVideoTextureSurface(
                                sourceKey = "preview_raw_${scene.rawVideoRes}",
                                rawResId = scene.rawVideoRes,
                                filePath = null,
                                isPlaying = true,
                                speed = 1f,
                                muted = true,
                                loop = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        else -> {
                            ProceduralSceneThumbnail(scene.proceduralType, Modifier.fillMaxSize())
                        }
                    }
                }

                Text(
                    text = scene.licenseNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )

                Button(
                    onClick = onUse,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldAccent,
                        contentColor = Color(0xFF04140E)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(ctaLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AudioLibrarySection(
    items: List<ImportedAudioItem>,
    playingAudioId: String?,
    onTogglePlay: (String) -> Unit,
    onSelect: (ImportedAudioItem) -> Unit,
    onDelete: (ImportedAudioItem) -> Unit,
    onImportAudio: () -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) {
        NoorEmptyState(
            icon = Icons.Outlined.Audiotrack,
            title = "No Imported Audio Yet",
            subtitle = "Import nasheeds, recitation clips, or ambient tracks from your phone to mix on the editor timeline.",
            actionLabel = "Import Audio",
            onAction = onImportAudio,
            modifier = modifier
        )
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items, key = { it.id }) { audio ->
                val isPlaying = playingAudioId == audio.id
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StudioPanel,
                    border = BorderStroke(1.dp, if (isPlaying) EmeraldAccent else StudioDivider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onTogglePlay(audio.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) EmeraldMuted else StudioPanelElevated)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Pause audio" else "Play audio",
                                tint = if (isPlaying) EmeraldAccent else TextPrimary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = audio.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = TimelineOperations.formatTimeMs(audio.durationMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        OutlinedButton(
                            onClick = { onSelect(audio) },
                            border = BorderStroke(1.dp, EmeraldAccent),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Use", color = EmeraldAccent)
                        }
                        IconButton(onClick = { onDelete(audio) }) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete audio",
                                tint = TextTertiary
                            )
                        }
                    }
                }
            }
        }
    }
}
