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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VideoLibrary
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.content.BuiltInScenes
import com.example.data.model.AmbientSound
import com.example.data.model.ExportResolution
import com.example.data.model.LanguageMode
import com.example.data.model.SavedVideo
import com.example.data.model.UserSettings
import com.example.data.model.VideoProject
import com.example.ui.components.NoorEmptyState
import com.example.ui.components.ProceduralSceneThumbnail
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SageMuted
import com.example.ui.theme.SoftGold
import com.example.video.MediaExporterHelper
import com.example.video.ShareTarget
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProjectsScreen(
    projects: List<VideoProject>,
    onOpenProject: (VideoProject) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onCreateNew: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)
    val dateFmt = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            ScreenHeader(title = "My Projects", subtitle = "Offline drafts ready to edit", onBack = onBack)

            if (projects.isEmpty()) {
                NoorEmptyState(
                    icon = Icons.Outlined.FolderOpen,
                    title = "No Projects Yet",
                    subtitle = "Use Auto Create or pick a verified verse to start designing your first reminder video.",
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(projects, key = { it.id }) { project ->
                        val scene = BuiltInScenes.findById(project.backgroundId)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = EmeraldSurface,
                            border = BorderStroke(1.dp, EmeraldBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenProject(project) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .aspectRatio(9f / 14f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(EmeraldSurfaceElevated)
                                ) {
                                    if (scene?.drawableRes != null) {
                                        AsyncImage(
                                            model = scene.drawableRes,
                                            contentDescription = scene.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else if (scene != null) {
                                        ProceduralSceneThumbnail(scene.proceduralType, Modifier.fillMaxSize())
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = project.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IvoryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = project.referenceText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${project.durationSeconds}s • ${project.languageMode.displayName} • ${dateFmt.format(Date(project.updatedAt))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SageMuted
                                    )
                                }
                                IconButton(onClick = { onDeleteProject(project.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete project", tint = SageMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedVideosScreen(
    videos: List<SavedVideo>,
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

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            ScreenHeader(title = "Saved Videos", subtitle = "Exported 9:16 MP4 videos", onBack = onBack)

            if (videos.isEmpty()) {
                NoorEmptyState(
                    icon = Icons.Outlined.VideoLibrary,
                    title = "No Exported Videos Yet",
                    subtitle = "Export any project to MP4 to preview it here, save to your gallery, and share on TikTok, Reels, or Shorts.",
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
                        val scene = BuiltInScenes.findById(video.backgroundId)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = EmeraldSurface,
                            border = BorderStroke(1.dp, EmeraldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { playingVideo = video },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(60.dp)
                                            .aspectRatio(9f / 14f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(EmeraldSurfaceElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (scene?.drawableRes != null) {
                                            AsyncImage(
                                                model = scene.drawableRes,
                                                contentDescription = video.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else if (scene != null) {
                                            ProceduralSceneThumbnail(scene.proceduralType, Modifier.fillMaxSize())
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xAA050F0B)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play MP4", tint = SoftGold, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(video.title, style = MaterialTheme.typography.titleMedium, color = IvoryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(video.referenceText, style = MaterialTheme.typography.bodySmall, color = SoftGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "${video.width}×${video.height} • ${video.durationSeconds}s • ${MediaExporterHelper.formatFileSize(video.fileSizeBytes)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SageMuted
                                        )
                                        Text(
                                            text = dateFmt.format(Date(video.createdAt)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SageMuted
                                        )
                                    }
                                    IconButton(onClick = { onDelete(video) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete video", tint = SageMuted)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onShare(video, ShareTarget.SYSTEM) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianNight),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Share", fontWeight = FontWeight.SemiBold)
                                    }
                                    OutlinedButton(
                                        onClick = { onSaveGallery(video) },
                                        border = BorderStroke(1.dp, EmeraldBorder),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Download, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Gallery", color = IvoryText)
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
                .background(Color.Black.copy(alpha = 0.94f))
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
                            setOnPreparedListener { it.isLooping = true; start() }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(20.dp))
                )
            } else {
                Text("Video file not found on device.", color = IvoryText)
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 24.dp)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close player", tint = IvoryText)
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            ScreenHeader(title = "Settings", subtitle = "Preferences & offline rendering", onBack = onBack)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = contentPadding.calculateBottomPadding() + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Performance / Export
                item {
                    SettingsCard(title = "Video Export & Performance") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Low-RAM Optimization Mode", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                                Text("Caps exports at 720p / 24 FPS for smooth rendering on older phones", style = MaterialTheme.typography.bodySmall, color = SageMuted)
                            }
                            Switch(
                                checked = settings.lowRamMode,
                                onCheckedChange = { checked -> onUpdateSettings { it.copy(lowRamMode = checked) } },
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianNight, checkedTrackColor = ChampagneGold)
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        Text("Default Resolution", style = MaterialTheme.typography.labelLarge, color = SoftGold)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExportResolution.entries.forEach { res ->
                                ChoiceChip(
                                    label = res.label,
                                    selected = settings.defaultResolution == res,
                                    onClick = { onUpdateSettings { it.copy(defaultResolution = res) } }
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text("Default Duration", style = MaterialTheme.typography.labelLarge, color = SoftGold)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 60).forEach { sec ->
                                ChoiceChip(
                                    label = "${sec}s",
                                    selected = settings.defaultDurationSeconds == sec,
                                    onClick = { onUpdateSettings { it.copy(defaultDurationSeconds = sec) } }
                                )
                            }
                        }
                    }
                }

                // Content Defaults
                item {
                    SettingsCard(title = "Content & Audio Defaults") {
                        Text("Default Language Layout", style = MaterialTheme.typography.labelLarge, color = SoftGold)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(LanguageMode.entries) { mode ->
                                ChoiceChip(
                                    label = mode.displayName,
                                    selected = settings.defaultLanguage == mode,
                                    onClick = { onUpdateSettings { it.copy(defaultLanguage = mode) } }
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text("Default Ambient Sound", style = MaterialTheme.typography.labelLarge, color = SoftGold)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(AmbientSound.RAIN, AmbientSound.OCEAN, AmbientSound.WIND, AmbientSound.BIRDS, AmbientSound.NONE)) { snd ->
                                ChoiceChip(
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
                            Text("Enable Watermark By Default", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                            Switch(
                                checked = settings.defaultWatermarkEnabled,
                                onCheckedChange = { checked -> onUpdateSettings { it.copy(defaultWatermarkEnabled = checked) } },
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianNight, checkedTrackColor = ChampagneGold)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = settings.defaultWatermarkText,
                            onValueChange = { v -> onUpdateSettings { it.copy(defaultWatermarkText = v) } },
                            label = { Text("Watermark Text", color = SageMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ChampagneGold,
                                unfocusedBorderColor = EmeraldBorder,
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Authenticity & Offline Note
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = GoldContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("NoorVideo • 100% Offline Studio", style = MaterialTheme.typography.titleSmall, color = SoftGold)
                                Text(
                                    "All Quranic verses, Sahih Hadith, Duas, ambient nature audio, and MP4 rendering run natively on your device with no login, subscriptions, or paid APIs. Built-in visual scenes are original royalty-free assets.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IvoryText.copy(alpha = 0.85f)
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
        shape = RoundedCornerShape(20.dp),
        color = EmeraldSurface,
        border = BorderStroke(1.dp, EmeraldBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = SoftGold)
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
private fun ScreenHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("screen_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
        }
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = SoftGold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SageMuted)
        }
    }
}
