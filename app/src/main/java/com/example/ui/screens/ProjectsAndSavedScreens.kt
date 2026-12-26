package com.example.ui.screens

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.example.data.content.BuiltInScenes
import com.example.data.model.AmbientSound
import com.example.data.model.AppThemeMode
import com.example.data.model.BackgroundScene
import com.example.data.model.EncoderCapabilities
import com.example.data.model.ExportResolution
import com.example.data.model.SavedVideo
import com.example.data.model.TypographyPreset
import com.example.data.model.UserSettings
import com.example.data.model.VideoProject
import com.example.ui.components.NoorEmptyState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldMuted
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.NastaliqUrduFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioDivider
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioPanelElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.video.MediaExporterHelper
import com.example.video.ShareTarget
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProjectsScreen(
    projects: List<VideoProject>,
    scenes: List<BackgroundScene>,
    onOpenProject: (VideoProject) -> Unit,
    onRenameProject: (Long, String) -> Unit,
    onDuplicateProject: (VideoProject) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onCreateNew: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)
    val dateFmt = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }
    var renamingProject by remember { mutableStateOf<VideoProject?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deletingProject by remember { mutableStateOf<VideoProject?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            ScreenHeader(
                title = "My Projects",
                subtitle = "${projects.size} offline drafts",
                onBack = onBack
            )

            if (projects.isEmpty()) {
                NoorEmptyState(
                    icon = Icons.Outlined.FolderOpen,
                    title = "No Projects Yet",
                    subtitle = "Create a manual multi-track video or launch Auto Create to build your first draft.",
                    actionLabel = "Auto Create",
                    onAction = onCreateNew
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(projects, key = { it.id }) { project ->
                        val scene = BuiltInScenes.findById(project.backgroundId, scenes)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StudioPanel,
                            border = BorderStroke(1.dp, StudioDivider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenProject(project) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ProjectThumb(
                                        scene = scene,
                                        modifier = Modifier
                                            .width(54.dp)
                                            .aspectRatio(9f / 14f)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = project.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = project.referenceText,
                                            style = TextStyle(
                                                fontFamily = NastaliqUrduFontFamily,
                                                fontSize = 12.sp,
                                                lineHeight = 24.sp,
                                                color = SoftGold,
                                                textDirection = TextDirection.Rtl
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "${project.durationSeconds}s • ${project.textLayers.size.coerceAtLeast(1)} layers • ${dateFmt.format(Date(project.updatedAt))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            renamingProject = project
                                            renameText = project.title
                                        }
                                    ) {
                                        Icon(Icons.Outlined.DriveFileRenameOutline, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Rename", color = TextSecondary)
                                    }
                                    TextButton(onClick = { onDuplicateProject(project) }) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Duplicate", color = TextSecondary)
                                    }
                                    TextButton(onClick = { deletingProject = project }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = ErrorCoral, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Delete", color = ErrorCoral)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    renamingProject?.let { proj ->
        AlertDialog(
            onDismissRequest = { renamingProject = null },
            containerColor = StudioPanel,
            title = { Text("Rename Project", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("Project Title", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldAccent,
                        unfocusedBorderColor = StudioDivider,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenameProject(proj.id, renameText)
                        renamingProject = null
                    }
                ) {
                    Text("Save", color = EmeraldAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingProject = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    deletingProject?.let { proj ->
        AlertDialog(
            onDismissRequest = { deletingProject = null },
            containerColor = StudioPanel,
            title = { Text("Delete Project?", color = TextPrimary) },
            text = { Text("Remove \"${proj.title}\" from your offline drafts? Exported MP4 videos will stay saved.", color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProject(proj.id)
                        deletingProject = null
                    }
                ) {
                    Text("Delete", color = ErrorCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingProject = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun SavedVideosScreen(
    videos: List<SavedVideo>,
    scenes: List<BackgroundScene>,
    onSaveGallery: (SavedVideo) -> Unit,
    onShare: (SavedVideo, ShareTarget) -> Unit,
    onDelete: (SavedVideo) -> Unit,
    onCreateNew: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)
    var playingVideo by remember { mutableStateOf<SavedVideo?>(null) }
    val dateFmt = remember { SimpleDateFormat("MMM d • HH:mm", Locale.getDefault()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            ScreenHeader(
                title = "My Videos",
                subtitle = "${videos.size} exported 9:16 MP4 files",
                onBack = onBack
            )

            if (videos.isEmpty()) {
                NoorEmptyState(
                    icon = Icons.Outlined.VideoLibrary,
                    title = "No Exported Videos Yet",
                    subtitle = "Export any project to MP4 to play it back here, save to your gallery, and share on TikTok, Reels, or Shorts.",
                    actionLabel = "Create Video",
                    onAction = onCreateNew
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(videos, key = { it.id }) { video ->
                        val scene = BuiltInScenes.findById(video.backgroundId, scenes)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StudioPanel,
                            border = BorderStroke(1.dp, StudioDivider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { playingVideo = video },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(58.dp)
                                            .aspectRatio(9f / 14f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(StudioPanelElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ProjectThumb(scene = scene, modifier = Modifier.fillMaxSize())
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xAA050F0B)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.PlayArrow,
                                                contentDescription = "Play MP4",
                                                tint = TextPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            video.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = video.referenceText,
                                            style = TextStyle(
                                                fontFamily = NastaliqUrduFontFamily,
                                                fontSize = 12.sp,
                                                lineHeight = 24.sp,
                                                color = ChampagneGold,
                                                textDirection = TextDirection.Rtl
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "${video.width}×${video.height} • ${video.fps} FPS • ${video.durationSeconds}s • ${MediaExporterHelper.formatFileSize(video.fileSizeBytes)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = dateFmt.format(Date(video.createdAt)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextTertiary
                                        )
                                    }
                                    IconButton(onClick = { onDelete(video) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete video", tint = TextTertiary)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onShare(video, ShareTarget.SYSTEM) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldAccent,
                                            contentColor = Color(0xFF04140E)
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Share", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onSaveGallery(video) },
                                        border = BorderStroke(1.dp, StudioDivider),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Download, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Gallery", color = TextPrimary)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "TikTok" to ShareTarget.TIKTOK,
                                        "Reels" to ShareTarget.INSTAGRAM,
                                        "Facebook" to ShareTarget.FACEBOOK,
                                        "Shorts" to ShareTarget.YOUTUBE
                                    ).forEach { (label, target) ->
                                        Surface(
                                            onClick = { onShare(video, target) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = StudioPanelElevated,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    playingVideo?.let { video ->
        VideoPlayerDialog(video = video, onDismiss = { playingVideo = null })
    }
}

@Composable
private fun VideoPlayerDialog(video: SavedVideo, onDismiss: () -> Unit) {
    val fileExists = remember(video.filePath) { File(video.filePath).exists() }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.95f))
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            if (fileExists) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            val mc = MediaController(ctx)
                            mc.setAnchorView(this)
                            setMediaController(mc)
                            setVideoURI(Uri.fromFile(File(video.filePath)))
                            setOnPreparedListener {
                                it.isLooping = true
                                start()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(16.dp))
                )
            } else {
                Text("Video file not found on device.", color = TextPrimary)
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 24.dp)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close player", tint = TextPrimary)
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: UserSettings,
    capabilities: EncoderCapabilities,
    storageBytes: Long,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onClearCache: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            ScreenHeader(
                title = "Settings",
                subtitle = "Studio preferences, codecs & storage",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = contentPadding.calculateBottomPadding() + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Appearance Theme
                item {
                    SettingsCard(title = "Appearance") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppThemeMode.entries.forEach { mode ->
                                StudioChip(
                                    label = mode.displayName,
                                    selected = settings.themeMode == mode,
                                    onClick = { onUpdateSettings { it.copy(themeMode = mode) } }
                                )
                            }
                        }
                    }
                }

                // Export & Real Hardware Encoder Capabilities
                item {
                    SettingsCard(title = "Export & Hardware Codecs") {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StudioPanelElevated,
                            border = BorderStroke(0.8.dp, StudioDivider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Detected H.264 Capabilities", style = MaterialTheme.typography.labelMedium, color = SoftGold)
                                Text(
                                    text = "720p HD: ${if (capabilities.supports720p) "Supported (max ${capabilities.maxFps720p} FPS)" else "Software fallback"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "1080p Full HD: ${if (capabilities.supports1080p) "Supported (max ${capabilities.maxFps1080p} FPS)" else "Not reported — auto-scales to 720p"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (capabilities.supports1080p) EmeraldAccent else TextSecondary
                                )
                                Text(
                                    text = "60 FPS: ${if (capabilities.supports60Fps) "Supported on this device" else "Not reported — capped at 30 FPS"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (capabilities.supports60Fps) EmeraldAccent else TextSecondary
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Low-RAM Optimization", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("Caps exports at 720p / 24 FPS for smooth encoding on older phones.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Switch(
                                checked = settings.lowRamMode,
                                onCheckedChange = { checked -> onUpdateSettings { it.copy(lowRamMode = checked) } },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF04140E),
                                    checkedTrackColor = EmeraldAccent
                                )
                            )
                        }

                        Text("Default Resolution", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExportResolution.entries.forEach { res ->
                                StudioChip(
                                    label = res.shortLabel,
                                    selected = settings.defaultResolution == res,
                                    onClick = { onUpdateSettings { it.copy(defaultResolution = res) } }
                                )
                            }
                        }

                        Text("Default Frame Rate", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val fpsList = if (capabilities.supports60Fps) listOf(24, 30, 60) else listOf(24, 30)
                            fpsList.forEach { fps ->
                                StudioChip(
                                    label = "$fps FPS",
                                    selected = settings.defaultFps == fps,
                                    onClick = { onUpdateSettings { it.copy(defaultFps = fps) } }
                                )
                            }
                        }

                        Text("Default Duration", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 60).forEach { sec ->
                                StudioChip(
                                    label = "${sec}s",
                                    selected = settings.defaultDurationSeconds == sec,
                                    onClick = { onUpdateSettings { it.copy(defaultDurationSeconds = sec) } }
                                )
                            }
                        }
                    }
                }

                // Content & Template Defaults
                item {
                    SettingsCard(title = "Urdu Typography Defaults") {
                        Text("Default Typography Preset", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TypographyPreset.entries) { preset ->
                                StudioChip(
                                    label = preset.displayName,
                                    selected = settings.defaultTypographyPreset == preset,
                                    onClick = { onUpdateSettings { it.copy(defaultTypographyPreset = preset) } }
                                )
                            }
                        }

                        Text("Default Ambient Sound", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AmbientSound.entries.filter { it != AmbientSound.CUSTOM }) { snd ->
                                StudioChip(
                                    label = snd.displayName,
                                    selected = settings.defaultAmbientSound == snd,
                                    onClick = { onUpdateSettings { it.copy(defaultAmbientSound = snd) } }
                                )
                            }
                        }
                    }
                }

                // Watermark
                item {
                    SettingsCard(title = "Brand Watermark") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Enable Watermark By Default", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Switch(
                                checked = settings.defaultWatermarkEnabled,
                                onCheckedChange = { checked -> onUpdateSettings { it.copy(defaultWatermarkEnabled = checked) } },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF04140E),
                                    checkedTrackColor = EmeraldAccent
                                )
                            )
                        }
                        OutlinedTextField(
                            value = settings.defaultWatermarkText,
                            onValueChange = { v -> onUpdateSettings { it.copy(defaultWatermarkText = v) } },
                            label = { Text("Watermark Text", color = TextSecondary) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldAccent,
                                unfocusedBorderColor = StudioDivider,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Storage & Cache Management
                item {
                    SettingsCard(title = "Storage & Cache") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Local Media Storage", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    text = "${MediaExporterHelper.formatFileSize(storageBytes)} used (imported clips, audio, exports, thumbnails)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = onClearCache,
                            border = BorderStroke(1.dp, StudioDivider),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("clear_cache_button")
                        ) {
                            Icon(Icons.Outlined.CleaningServices, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Clear Thumbnail Cache", color = TextPrimary)
                        }
                    }
                }

                // Offline / Licensing Info
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StudioPanel,
                        border = BorderStroke(1.dp, StudioDivider)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("NoorVideo • Offline Urdu Islamic Studio", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    "Includes verified Urdu translations across Quran Ki Ayat, Sahih Bukhari, and Sahih Muslim only, paired with bundled H.264 MP4 backdrops, Noto Nastaliq Urdu typography, ambient audio, and local MP4 rendering.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StudioPanel,
        border = BorderStroke(1.dp, StudioDivider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            content()
        }
    }
}

@Composable
private fun ScreenHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("screen_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
        }
        Column {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
