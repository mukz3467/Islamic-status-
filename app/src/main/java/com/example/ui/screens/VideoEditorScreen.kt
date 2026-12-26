package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.BrandingWatermark
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AmbientSound
import com.example.data.model.AnimationStyle
import com.example.data.model.BackgroundScene
import com.example.data.model.ExportResolution
import com.example.data.model.FontChoice
import com.example.data.model.LanguageMode
import com.example.data.model.TextStylePreset
import com.example.data.model.VideoProject
import com.example.ui.components.VideoPreviewStage
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SageMuted
import com.example.ui.theme.SoftGold

private enum class EditorTab(val label: String, val icon: ImageVector) {
    TEXT("Text", Icons.Outlined.TextFields),
    STYLE("Style", Icons.Outlined.ColorLens),
    MOTION("Motion", Icons.Outlined.SlowMotionVideo),
    SCENE("Scene", Icons.Outlined.Collections),
    AUDIO("Audio", Icons.Outlined.MusicNote),
    BRAND("Export", Icons.Outlined.BrandingWatermark)
}

private val textSwatches = listOf(
    0xFFFDF6E3L, 0xFFFFFFFFL, 0xFFE9C46AL, 0xFFA7E3C6L, 0xFFB8DCFAL, 0xFFFFD6A5L
)

private val accentSwatches = listOf(
    0xFFE3BE6AL, 0xFFC59B42L, 0xFF7FD1AEL, 0xFFF3D998L, 0xFF9AC9F5L, 0xFFFFFFFFL
)

@Composable
fun VideoEditorScreen(
    project: VideoProject,
    scene: BackgroundScene,
    onUpdateProject: ((VideoProject) -> VideoProject) -> Unit,
    onOpenScenePicker: () -> Unit,
    onOpenContentLibrary: () -> Unit,
    onImportAudio: (Uri) -> Unit,
    onSaveProject: () -> Unit,
    onExport: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableStateOf(EditorTab.STYLE) }
    var isPlaying by remember { mutableStateOf(true) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) onImportAudio(uri)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .padding(
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding()
                )
        ) {
            // Editor Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                    Text(
                        text = "Editor",
                        style = MaterialTheme.typography.titleLarge,
                        color = SoftGold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(onClick = onSaveProject, modifier = Modifier.testTag("editor_save_button")) {
                        Icon(Icons.Outlined.Save, contentDescription = "Save draft", tint = ChampagneGold)
                    }
                    Button(
                        onClick = onExport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianNight
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("editor_export_button")
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Live 9:16 Vertical Preview Stage (Draggable text)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.54f)
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                VideoPreviewStage(
                    project = project,
                    scene = scene,
                    isPlaying = isPlaying,
                    enableTextDrag = true,
                    onTextPositionChanged = { nx, ny ->
                        onUpdateProject { it.copy(textPositionX = nx, textPositionY = ny) }
                    },
                    modifier = Modifier.fillMaxHeight()
                )

                // Floating Playback Toggle Pill
                Surface(
                    onClick = { isPlaying = !isPlaying },
                    shape = CircleShape,
                    color = Color(0xCC061E16),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 6.dp)
                        .size(48.dp)
                        .testTag("editor_play_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause preview" else "Play preview",
                            tint = SoftGold
                        )
                    }
                }

                // Subtle hint pill
                Surface(
                    color = Color(0xAA05120D),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 10.dp, top = 6.dp)
                ) {
                    Text(
                        text = "${project.durationSeconds}s • Drag text",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Bottom Control Panel
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = EmeraldSurface,
                border = BorderStroke(1.dp, EmeraldBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.46f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Editor Tool Tabs
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(EditorTab.entries) { tab ->
                            val selected = activeTab == tab
                            Surface(
                                onClick = { activeTab = tab },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) GoldContainer else EmeraldSurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) ChampagneGold else EmeraldBorder),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        tint = if (selected) SoftGold else SageMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) SoftGold else IvoryText,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    // Active Tab Controls
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (activeTab) {
                            EditorTab.TEXT -> TextControls(
                                project = project,
                                onUpdate = onUpdateProject,
                                onOpenLibrary = onOpenContentLibrary
                            )
                            EditorTab.STYLE -> StyleControls(project = project, onUpdate = onUpdateProject)
                            EditorTab.MOTION -> MotionControls(project = project, onUpdate = onUpdateProject)
                            EditorTab.SCENE -> SceneControls(
                                project = project,
                                scene = scene,
                                onUpdate = onUpdateProject,
                                onOpenScenePicker = onOpenScenePicker
                            )
                            EditorTab.AUDIO -> AudioControls(
                                project = project,
                                onUpdate = onUpdateProject,
                                onPickAudio = { audioPicker.launch("audio/*") }
                            )
                            EditorTab.BRAND -> BrandExportControls(project = project, onUpdate = onUpdateProject)
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TextControls(
    project: VideoProject,
    onUpdate: ((VideoProject) -> VideoProject) -> Unit,
    onOpenLibrary: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = onOpenLibrary,
            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Text("Pick Quran / Hadith", color = SoftGold)
        }
        OutlinedButton(
            onClick = { onUpdate { it.copy(textPositionX = 0.5f, textPositionY = 0.48f) } },
            border = BorderStroke(1.dp, EmeraldBorder),
            modifier = Modifier.height(48.dp)
        ) {
            Text("Center", color = IvoryText)
        }
    }

    EditorLabel("Language Layout")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(LanguageMode.entries) { mode ->
            ChoiceChip(
                label = mode.displayName,
                selected = project.languageMode == mode,
                onClick = { onUpdate { it.copy(languageMode = mode) } }
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Show Bismillah Header", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
        Switch(
            checked = project.showBismillah,
            onCheckedChange = { checked -> onUpdate { it.copy(showBismillah = checked) } },
            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianNight, checkedTrackColor = ChampagneGold)
        )
    }

    EditorTextField("Project Title", project.title) { v -> onUpdate { it.copy(title = v) } }
    EditorTextField("Arabic Text", project.arabicText, maxLines = 3) { v -> onUpdate { it.copy(arabicText = v) } }
    EditorTextField("Urdu Translation", project.urduText, maxLines = 3) { v -> onUpdate { it.copy(urduText = v) } }
    EditorTextField("English Translation", project.englishText, maxLines = 3) { v -> onUpdate { it.copy(englishText = v) } }
    EditorTextField("Reference", project.referenceText) { v -> onUpdate { it.copy(referenceText = v) } }
}

@Composable
private fun StyleControls(
    project: VideoProject,
    onUpdate: ((VideoProject) -> VideoProject) -> Unit
) {
    EditorLabel("Style Preset")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(TextStylePreset.entries) { preset ->
            ChoiceChip(
                label = preset.displayName,
                selected = project.textStylePreset == preset,
                onClick = { onUpdate { it.copy(textStylePreset = preset) } }
            )
        }
    }

    EditorLabel("Arabic Font")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(FontChoice.entries.filter { it.isArabicFriendly }) { font ->
            ChoiceChip(
                label = font.displayName,
                selected = project.arabicFont == font,
                onClick = { onUpdate { it.copy(arabicFont = font) } }
            )
        }
    }

    EditorLabel("English Font")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(listOf(FontChoice.JAKARTA, FontChoice.PLAYFAIR)) { font ->
            ChoiceChip(
                label = font.displayName,
                selected = project.translationFont == font,
                onClick = { onUpdate { it.copy(translationFont = font) } }
            )
        }
    }

    EditorLabel("Text Color")
    ColorSwatchRow(textSwatches, project.textColorArgb) { col ->
        onUpdate { it.copy(textColorArgb = col) }
    }

    EditorLabel("Accent Gold / Frame Color")
    ColorSwatchRow(accentSwatches, project.accentColorArgb) { col ->
        onUpdate { it.copy(accentColorArgb = col) }
    }

    EditorSlider("Text Size", project.textScale, 0.7f..1.45f, "${(project.textScale * 100).toInt()}%") { v ->
        onUpdate { it.copy(textScale = v) }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Text Drop Shadow", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
        Switch(
            checked = project.shadowEnabled,
            onCheckedChange = { checked -> onUpdate { it.copy(shadowEnabled = checked) } },
            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianNight, checkedTrackColor = ChampagneGold)
        )
    }

    if (project.shadowEnabled) {
        EditorSlider("Shadow Softness", project.shadowRadius, 2f..24f, "${project.shadowRadius.toInt()}px") { v ->
            onUpdate { it.copy(shadowRadius = v) }
        }
    }

    EditorSlider("Background Dim", project.overlayDarkness, 0.1f..0.78f, "${(project.overlayDarkness * 100).toInt()}%") { v ->
        onUpdate { it.copy(overlayDarkness = v) }
    }
}

@Composable
private fun MotionControls(
    project: VideoProject,
    onUpdate: ((VideoProject) -> VideoProject) -> Unit
) {
    EditorLabel("Text Animation")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(AnimationStyle.entries) { anim ->
            ChoiceChip(
                label = anim.displayName,
                selected = project.animationStyle == anim,
                onClick = { onUpdate { it.copy(animationStyle = anim) } }
            )
        }
    }

    EditorLabel("Output Duration")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(15, 30, 60).forEach { sec ->
            val selected = project.durationSeconds == sec
            Surface(
                onClick = { onUpdate { it.copy(durationSeconds = sec) } },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) ChampagneGold else EmeraldSurfaceElevated,
                border = BorderStroke(1.dp, if (selected) ChampagneGold else EmeraldBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "${sec}s",
                        color = if (selected) ObsidianNight else IvoryText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    EditorSlider("Video Speed", project.videoSpeed, 0.5f..2.0f, String.format("%.2f×", project.videoSpeed)) { v ->
        onUpdate { it.copy(videoSpeed = v) }
    }
}

@Composable
private fun SceneControls(
    project: VideoProject,
    scene: BackgroundScene,
    onUpdate: ((VideoProject) -> VideoProject) -> Unit,
    onOpenScenePicker: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmeraldSurfaceElevated,
        border = BorderStroke(1.dp, EmeraldBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(scene.title, style = MaterialTheme.typography.titleSmall, color = SoftGold)
                Text(scene.licenseNote, style = MaterialTheme.typography.bodySmall, color = SageMuted)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onOpenScenePicker,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianNight),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Change", fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (scene.isImported) {
        val maxSec = (scene.durationMs / 1000f).coerceAtLeast(3f)
        val startSec = (project.trimStartMs / 1000f).coerceIn(0f, maxSec - 1f)
        val endSec = (project.trimEndMs / 1000f).coerceIn(startSec + 1f, maxSec)
        EditorSlider("Trim Start", startSec, 0f..(maxSec - 1f), "${startSec.toInt()}s") { v ->
            val ms = (v * 1000).toLong()
            onUpdate { it.copy(trimStartMs = ms, trimEndMs = it.trimEndMs.coerceAtLeast(ms + 1000L)) }
        }
        EditorSlider("Trim End", endSec, (startSec + 1f)..maxSec, "${endSec.toInt()}s") { v ->
            onUpdate { it.copy(trimEndMs = (v * 1000).toLong()) }
        }
    } else {
        Text(
            text = "Tip: Choose an imported video from your phone to enable custom start/end trimming. Built-in scenes automatically animate smoothly for ${project.durationSeconds} seconds.",
            style = MaterialTheme.typography.bodySmall,
            color = SageMuted
        )
    }
}

@Composable
private fun AudioControls(
    project: VideoProject,
    onUpdate: ((VideoProject) -> VideoProject) -> Unit,
    onPickAudio: () -> Unit
) {
    EditorLabel("Background Sound")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(AmbientSound.entries.filter { it != AmbientSound.CUSTOM }) { snd ->
            ChoiceChip(
                label = snd.displayName,
                selected = project.ambientSound == snd,
                onClick = { onUpdate { it.copy(ambientSound = snd) } }
            )
        }
    }

    OutlinedButton(
        onClick = onPickAudio,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("editor_import_audio_button")
    ) {
        Icon(Icons.Outlined.AudioFile, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (project.customAudioName != null) "Custom: ${project.customAudioName}" else "Import Custom Audio (AAC/M4A)",
            color = SoftGold
        )
    }

    EditorSlider("Audio Volume", project.audioVolume, 0f..1f, "${(project.audioVolume * 100).toInt()}%") { v ->
        onUpdate { it.copy(audioVolume = v) }
    }
}

@Composable
private fun BrandExportControls(
    project: VideoProject,
    onUpdate: ((VideoProject) -> VideoProject) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Show Watermark", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
        Switch(
            checked = project.showWatermark,
            onCheckedChange = { checked -> onUpdate { it.copy(showWatermark = checked) } },
            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianNight, checkedTrackColor = ChampagneGold)
        )
    }

    if (project.showWatermark) {
        EditorTextField("Watermark Handle / Brand", project.watermarkText) { v ->
            onUpdate { it.copy(watermarkText = v) }
        }
        EditorSlider("Watermark Position", project.watermarkPositionY, 0.10f..0.92f, "${(project.watermarkPositionY * 100).toInt()}%") { v ->
            onUpdate { it.copy(watermarkPositionY = v) }
        }
    }

    EditorLabel("Export Quality (9:16 Vertical MP4)")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ExportResolution.entries.forEach { res ->
            val selected = project.resolution == res
            Surface(
                onClick = { onUpdate { it.copy(resolution = res) } },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) ChampagneGold else EmeraldSurfaceElevated,
                border = BorderStroke(1.dp, if (selected) ChampagneGold else EmeraldBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = res.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) ObsidianNight else IvoryText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    EditorLabel("Frame Rate")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(24, 30).forEach { fps ->
            ChoiceChip(
                label = "$fps FPS",
                selected = project.fps == fps,
                onClick = { onUpdate { it.copy(fps = fps) } }
            )
        }
    }
}

@Composable
private fun EditorLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = SoftGold,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun EditorSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = IvoryText)
            Text(valueLabel, style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = ChampagneGold,
                activeTrackColor = ChampagneGold,
                inactiveTrackColor = EmeraldSurfaceElevated
            )
        )
    }
}

@Composable
private fun EditorTextField(
    label: String,
    value: String,
    maxLines: Int = 1,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = SageMuted) },
        maxLines = maxLines,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ChampagneGold,
            unfocusedBorderColor = EmeraldBorder,
            focusedContainerColor = EmeraldSurfaceElevated,
            unfocusedContainerColor = EmeraldSurfaceElevated,
            focusedTextColor = IvoryText,
            unfocusedTextColor = IvoryText
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ColorSwatchRow(
    swatches: List<Long>,
    selectedColor: Long,
    onSelect: (Long) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(swatches) { colorHex ->
            val selected = colorHex == selectedColor
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onSelect(colorHex) },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(colorHex))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) ChampagneGold else EmeraldBorder,
                            shape = CircleShape
                        )
                )
            }
        }
    }
}
