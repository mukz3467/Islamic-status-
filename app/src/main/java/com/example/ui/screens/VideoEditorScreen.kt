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
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BrandingWatermark
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.example.data.model.AmbientSound
import com.example.data.model.AnimationStyle
import com.example.data.model.AudioTrackConfig
import com.example.data.model.BackgroundScene
import com.example.data.model.EncoderCapabilities
import com.example.data.model.ExportResolution
import com.example.data.model.FontChoice
import com.example.data.model.ImportedAudioItem
import com.example.data.model.LayerTextAlign
import com.example.data.model.TextLayer
import com.example.data.model.TypographyPreset
import com.example.data.model.VideoProject
import com.example.data.model.VideoScaleMode
import com.example.editing.TimelineOperations
import com.example.ui.components.MultiTrackTimeline
import com.example.ui.components.VideoPreviewStage
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldMuted
import com.example.ui.theme.NastaliqUrduFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioDivider
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioPanelElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private enum class StudioTool(val label: String, val icon: ImageVector) {
    CLIP("Clip", Icons.Outlined.Movie),
    TEXT("Text", Icons.Outlined.TextFields),
    PRESETS("Presets", Icons.Outlined.AutoAwesome),
    AUDIO("Audio", Icons.Outlined.Audiotrack),
    ADJUST("Canvas", Icons.Outlined.Tune),
    EXPORT("Export", Icons.Outlined.BrandingWatermark)
}

private val studioTextColors = listOf(
    0xFFF4F6F8L, 0xFFFFFFFFL, 0xFFE5C982L, 0xFF7ADBB7L, 0xFFA6CEF7L, 0xFFFFD09EL
)

@Composable
fun VideoEditorScreen(
    project: VideoProject,
    scenes: List<BackgroundScene>,
    importedAudio: List<ImportedAudioItem>,
    capabilities: EncoderCapabilities,
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onUpdateProject: (Boolean, (VideoProject) -> VideoProject) -> Unit,
    onApplyPreset: (TypographyPreset) -> Unit,
    onUpdateTextLayer: (String, Boolean, (TextLayer) -> TextLayer) -> Unit,
    onAddCustomText: (Long) -> Unit,
    onSplitText: (String, Long) -> Unit,
    onDuplicateText: (String) -> Unit,
    onDeleteText: (String) -> Unit,
    onShiftText: (String, Long) -> Unit,
    onMoveLayerOrder: (String, Boolean) -> Unit,
    onSplitVideoClip: (String, Long) -> Unit,
    onDuplicateVideoClip: (String) -> Unit,
    onDeleteVideoClip: (String) -> Unit,
    onTrimVideoClip: (String, Long) -> Unit,
    onUpdateAudio: (Boolean, (AudioTrackConfig) -> AudioTrackConfig) -> Unit,
    onSelectImportedAudio: (ImportedAudioItem) -> Unit,
    onOpenScenePicker: (Boolean) -> Unit, // true = append clip, false = replace
    onOpenContentLibrary: () -> Unit,
    onImportAudio: (Uri) -> Unit,
    onSaveProject: () -> Unit,
    onExport: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)

    var playheadMs by remember { mutableLongStateOf(0L) }
    var isPlaying by remember { mutableStateOf(false) }
    var zoomDpPerSec by remember { mutableFloatStateOf(26f) }
    var selectedTool by remember { mutableStateOf(StudioTool.CLIP) }
    var selectedClipId by remember(project.videoClips.firstOrNull()?.id) {
        mutableStateOf(project.videoClips.firstOrNull()?.id)
    }
    var selectedTextId by remember { mutableStateOf<String?>(null) }

    val totalMs = project.totalDurationMs.coerceAtLeast(1_000L)

    // Synchronized playhead playback clock
    LaunchedEffect(isPlaying, totalMs) {
        if (!isPlaying) return@LaunchedEffect
        val step = 50L
        while (true) {
            delay(step)
            val next = playheadMs + step
            playheadMs = if (next >= totalMs) 0L else next
        }
    }

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onImportAudio(uri)
    }

    val activeClip = TimelineOperations.activeVideoClipAt(project, playheadMs)
    val sceneMap = remember(scenes) { scenes.associateBy { it.id } }
    val activeScene = sceneMap[activeClip?.backgroundId ?: project.backgroundId] ?: scenes.first()
    val selectedClip = project.videoClips.find { it.id == selectedClipId } ?: activeClip
    val selectedTextLayer = project.textLayers.find { it.id == selectedTextId }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding()
                )
        ) {
            // === TOP TOOLBAR (Back, Name, Undo, Redo, Save, Export) ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onUndo, enabled = canUndo, modifier = Modifier.testTag("editor_undo_button")) {
                        Icon(
                            Icons.AutoMirrored.Outlined.Undo,
                            contentDescription = "Undo",
                            tint = if (canUndo) TextPrimary else TextSecondary.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onRedo, enabled = canRedo, modifier = Modifier.testTag("editor_redo_button")) {
                        Icon(
                            Icons.AutoMirrored.Outlined.Redo,
                            contentDescription = "Redo",
                            tint = if (canRedo) TextPrimary else TextSecondary.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onSaveProject, modifier = Modifier.testTag("editor_save_button")) {
                        Icon(Icons.Outlined.Save, contentDescription = "Save", tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                    Button(
                        onClick = onExport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = Color(0xFF04140E)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .padding(end = 6.dp)
                            .testTag("editor_export_button")
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Export", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // === CENTER 9:16 PREVIEW STAGE ===
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.46f)
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                VideoPreviewStage(
                    project = project,
                    activeClip = activeClip,
                    scene = activeScene,
                    playheadMs = playheadMs,
                    isPlaying = isPlaying,
                    selectedTextLayerId = selectedTextId,
                    onSelectTextLayer = { id ->
                        selectedTextId = id
                        if (id != null) selectedTool = StudioTool.TEXT
                    },
                    onMoveTextLayer = { id, nx, ny ->
                        onUpdateTextLayer(id, false) { it.copy(posX = nx, posY = ny) }
                    },
                    modifier = Modifier.fillMaxHeight()
                )
            }

            // === TRANSPORT ROW (Play/Pause, Time, Quick Split/Add) ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(StudioPanel)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = TimelineOperations.formatTimeMs(playheadMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
                Surface(
                    onClick = { isPlaying = !isPlaying },
                    shape = CircleShape,
                    color = StudioPanelElevated,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("editor_play_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = TimelineOperations.formatTimeMs(totalMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }

            // === MULTI-TRACK TIMELINE ===
            MultiTrackTimeline(
                project = project,
                playheadMs = playheadMs,
                zoomDpPerSec = zoomDpPerSec,
                selectedClipId = selectedClip?.id,
                selectedTextLayerId = selectedTextId,
                audioSelected = selectedTool == StudioTool.AUDIO,
                onSeek = { ms -> playheadMs = ms },
                onZoomChange = { zoomDpPerSec = it },
                onSelectClip = { id ->
                    selectedClipId = id
                    selectedTextId = null
                    selectedTool = StudioTool.CLIP
                },
                onSelectTextLayer = { id ->
                    selectedTextId = id
                    selectedTool = StudioTool.TEXT
                },
                onShiftTextLayer = onShiftText,
                onSelectAudio = { selectedTool = StudioTool.AUDIO }
            )

            // === CONTEXTUAL EDITING PANEL ===
            Surface(
                color = StudioPanel,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.28f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTool) {
                        StudioTool.CLIP -> ClipInspector(
                            clip = selectedClip,
                            onReplace = { onOpenScenePicker(false) },
                            onAddClip = { onOpenScenePicker(true) },
                            onSplit = { selectedClip?.let { onSplitVideoClip(it.id, playheadMs) } },
                            onDuplicate = { selectedClip?.let { onDuplicateVideoClip(it.id) } },
                            onDelete = { selectedClip?.let { onDeleteVideoClip(it.id) } },
                            onTrimDuration = { ms -> selectedClip?.let { onTrimVideoClip(it.id, ms) } },
                            onUpdateClipProps = { transform ->
                                selectedClip?.let { c ->
                                    onUpdateProject(true) { p ->
                                        p.copy(videoClips = p.videoClips.map { if (it.id == c.id) transform(it) else it })
                                    }
                                }
                            }
                        )

                        StudioTool.TEXT -> TextInspector(
                            selectedLayer = selectedTextLayer,
                            onAddText = { onAddCustomText(playheadMs) },
                            onOpenLibrary = onOpenContentLibrary,
                            onUpdateLayer = { id, fn -> onUpdateTextLayer(id, true, fn) },
                            onSplit = { id -> onSplitText(id, playheadMs) },
                            onDuplicate = onDuplicateText,
                            onDelete = onDeleteText,
                            onMoveOrder = onMoveLayerOrder
                        )

                        StudioTool.PRESETS -> PresetsInspector(
                            selectedPreset = project.typographyPreset,
                            onSelectPreset = onApplyPreset
                        )

                        StudioTool.AUDIO -> AudioInspector(
                            audio = project.audioConfig,
                            importedAudio = importedAudio,
                            onUpdateAudio = onUpdateAudio,
                            onSelectImported = onSelectImportedAudio,
                            onPickAudio = { audioPicker.launch("audio/*") }
                        )

                        StudioTool.ADJUST -> CanvasInspector(
                            project = project,
                            onUpdateProject = onUpdateProject
                        )

                        StudioTool.EXPORT -> ExportInspector(
                            project = project,
                            capabilities = capabilities,
                            onUpdateProject = onUpdateProject
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // === BOTTOM HORIZONTAL TOOL BAR (CapCut-style) ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .background(StudioBlack)
                    .border(0.5.dp, StudioDivider),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudioTool.entries.forEach { tool ->
                    val selected = selectedTool == tool
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { selectedTool = tool }
                    ) {
                        Icon(
                            imageVector = tool.icon,
                            contentDescription = tool.label,
                            tint = if (selected) EmeraldAccent else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tool.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) TextPrimary else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClipInspector(
    clip: com.example.data.model.VideoTimelineClip?,
    onReplace: () -> Unit,
    onAddClip: () -> Unit,
    onSplit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onTrimDuration: (Long) -> Unit,
    onUpdateClipProps: ((com.example.data.model.VideoTimelineClip) -> com.example.data.model.VideoTimelineClip) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { ToolActionButton(Icons.Outlined.Movie, "Replace", onReplace) }
        item { ToolActionButton(Icons.Outlined.Add, "Add Clip", onAddClip) }
        item { ToolActionButton(Icons.Outlined.ContentCut, "Split", onSplit) }
        item { ToolActionButton(Icons.Outlined.ContentCopy, "Duplicate", onDuplicate) }
        item { ToolActionButton(Icons.Outlined.DeleteOutline, "Delete", onDelete) }
    }

    if (clip != null) {
        StudioSlider("Clip Duration", clip.durationMs / 1000f, 1f..60f, "${clip.durationMs / 1000}s") { sec ->
            onTrimDuration((sec * 1000f).toLong())
        }
        StudioSlider("Playback Speed", clip.speed, 0.5f..2.0f, String.format("%.2f×", clip.speed)) { spd ->
            onUpdateClipProps { it.copy(speed = spd) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VideoScaleMode.entries.forEach { mode ->
                StudioChip(mode.displayName, clip.scaleMode == mode) {
                    onUpdateClipProps { it.copy(scaleMode = mode) }
                }
            }
            StudioChip(if (clip.muted) "Muted" else "Audio On", clip.muted) {
                onUpdateClipProps { it.copy(muted = !it.muted) }
            }
            StudioChip("${clip.rotationDeg.toInt()}°", clip.rotationDeg != 0f) {
                onUpdateClipProps { it.copy(rotationDeg = (it.rotationDeg + 90f) % 360f) }
            }
        }
    }
}

@Composable
private fun TextInspector(
    selectedLayer: TextLayer?,
    onAddText: () -> Unit,
    onOpenLibrary: () -> Unit,
    onUpdateLayer: (String, (TextLayer) -> TextLayer) -> Unit,
    onSplit: (String) -> Unit,
    onDuplicate: (String) -> Unit,
    onDelete: (String) -> Unit,
    onMoveOrder: (String, Boolean) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { ToolActionButton(Icons.Outlined.Add, "+ اردو متن", onAddText) }
        item { ToolActionButton(Icons.Outlined.AutoAwesome, "قرآن و حدیث", onOpenLibrary) }
        if (selectedLayer != null) {
            item { ToolActionButton(Icons.Outlined.ContentCut, "Split", { onSplit(selectedLayer.id) }) }
            item { ToolActionButton(Icons.Outlined.ContentCopy, "Copy", { onDuplicate(selectedLayer.id) }) }
            item {
                ToolActionButton(
                    if (selectedLayer.visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    if (selectedLayer.visible) "Hide" else "Show",
                    { onUpdateLayer(selectedLayer.id) { it.copy(visible = !it.visible) } }
                )
            }
            item { ToolActionButton(Icons.Outlined.DeleteOutline, "Delete", { onDelete(selectedLayer.id) }) }
        }
    }

    if (selectedLayer == null) {
        Text("Urdu Typography Layers", style = MaterialTheme.typography.labelMedium, color = SoftGold)
        Text(
            "Tap any Urdu text overlay on the preview or timeline to edit wording, Nastaliq size, color, alignment, background card, timing, and animation.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    } else {
        val useNastaliq = selectedLayer.fontChoice == FontChoice.NASTALIQ
        CompositionLocalProvider(
            LocalLayoutDirection provides if (useNastaliq) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            OutlinedTextField(
                value = selectedLayer.text,
                onValueChange = { v -> onUpdateLayer(selectedLayer.id) { it.copy(text = v) } },
                label = { Text("Edit ${selectedLayer.label}", color = TextSecondary) },
                textStyle = if (useNastaliq) {
                    TextStyle(
                        fontFamily = NastaliqUrduFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 30.sp,
                        color = TextPrimary,
                        textDirection = TextDirection.Rtl
                    )
                } else {
                    MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                },
                maxLines = 4,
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
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(FontChoice.entries) { f ->
                StudioChip(f.displayName, selectedLayer.fontChoice == f) {
                    onUpdateLayer(selectedLayer.id) { it.copy(fontChoice = f) }
                }
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(LayerTextAlign.entries) { a ->
                StudioChip(a.displayName, selectedLayer.alignment == a) {
                    onUpdateLayer(selectedLayer.id) { it.copy(alignment = a) }
                }
            }
            items(AnimationStyle.entries) { anim ->
                StudioChip(anim.displayName, selectedLayer.animationIn == anim) {
                    onUpdateLayer(selectedLayer.id) { it.copy(animationIn = anim) }
                }
            }
        }
        // Color swatches
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(studioTextColors) { col ->
                val sel = selectedLayer.textColorArgb == col
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(col))
                        .border(if (sel) 2.5.dp else 1.dp, if (sel) EmeraldAccent else StudioDivider, CircleShape)
                        .clickable { onUpdateLayer(selectedLayer.id) { it.copy(textColorArgb = col) } }
                )
            }
        }
        StudioSlider("Font Size", selectedLayer.fontSizeSp, 9f..32f, "${selectedLayer.fontSizeSp.toInt()}sp") { s ->
            onUpdateLayer(selectedLayer.id) { it.copy(fontSizeSp = s) }
        }
        StudioSlider("Line Spacing", selectedLayer.lineSpacingMult, 1.4f..2.5f, String.format("%.2f×", selectedLayer.lineSpacingMult)) { lh ->
            onUpdateLayer(selectedLayer.id) { it.copy(lineSpacingMult = lh) }
        }
        StudioSlider("Background Pill Opacity", selectedLayer.bgOpacity, 0f..0.85f, "${(selectedLayer.bgOpacity * 100).toInt()}%") { op ->
            onUpdateLayer(selectedLayer.id) { it.copy(bgOpacity = op) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioChip("Bold", selectedLayer.isBold) { onUpdateLayer(selectedLayer.id) { it.copy(isBold = !it.isBold) } }
            StudioChip("Shadow", selectedLayer.shadowEnabled) { onUpdateLayer(selectedLayer.id) { it.copy(shadowEnabled = !it.shadowEnabled) } }
            StudioChip("Layer ↑", false) { onMoveOrder(selectedLayer.id, true) }
            StudioChip("Layer ↓", false) { onMoveOrder(selectedLayer.id, false) }
        }
    }
}

@Composable
private fun PresetsInspector(
    selectedPreset: TypographyPreset,
    onSelectPreset: (TypographyPreset) -> Unit
) {
    Text("10 Distinct Typography Layouts", style = MaterialTheme.typography.labelMedium, color = SoftGold)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(TypographyPreset.entries) { preset ->
            val selected = preset == selectedPreset
            Surface(
                onClick = { onSelectPreset(preset) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) EmeraldMuted else StudioPanelElevated,
                border = BorderStroke(1.dp, if (selected) EmeraldAccent else StudioDivider),
                modifier = Modifier.width(150.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        preset.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) TextPrimary else TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        preset.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioInspector(
    audio: AudioTrackConfig,
    importedAudio: List<ImportedAudioItem>,
    onUpdateAudio: (Boolean, (AudioTrackConfig) -> AudioTrackConfig) -> Unit,
    onSelectImported: (ImportedAudioItem) -> Unit,
    onPickAudio: () -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(AmbientSound.entries.filter { it != AmbientSound.CUSTOM }) { snd ->
            StudioChip(snd.displayName, audio.sound == snd) {
                onUpdateAudio(true) { it.copy(sound = snd, muted = false) }
            }
        }
    }
    OutlinedButton(
        onClick = onPickAudio,
        border = BorderStroke(1.dp, StudioDivider),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(44.dp)
    ) {
        Icon(Icons.Outlined.AudioFile, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(audio.customAudioName ?: "Import Audio / Recitation", color = TextPrimary)
    }
    if (importedAudio.isNotEmpty()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(importedAudio, key = { it.id }) { item ->
                StudioChip(item.title, audio.customAudioUri == item.filePath) { onSelectImported(item) }
            }
        }
    }
    StudioSlider("Volume", audio.volume, 0f..1f, "${(audio.volume * 100).toInt()}%") { v ->
        onUpdateAudio(false) { it.copy(volume = v) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StudioChip(if (audio.muted) "Muted" else "Mute", audio.muted) { onUpdateAudio(true) { it.copy(muted = !it.muted) } }
        StudioChip("Fade In ${(audio.fadeInMs / 1000f)}s", audio.fadeInMs > 0) {
            onUpdateAudio(true) { it.copy(fadeInMs = if (it.fadeInMs > 0) 0L else 1200L) }
        }
        StudioChip("Fade Out ${(audio.fadeOutMs / 1000f)}s", audio.fadeOutMs > 0) {
            onUpdateAudio(true) { it.copy(fadeOutMs = if (it.fadeOutMs > 0) 0L else 1500L) }
        }
        StudioChip("Loop", audio.loop) { onUpdateAudio(true) { it.copy(loop = !it.loop) } }
    }
}

@Composable
private fun CanvasInspector(
    project: VideoProject,
    onUpdateProject: (Boolean, (VideoProject) -> VideoProject) -> Unit
) {
    StudioSlider("Overlay Darkness", project.overlayDarkness, 0.05f..0.78f, "${(project.overlayDarkness * 100).toInt()}%") { d ->
        onUpdateProject(false) { it.copy(overlayDarkness = d) }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Watermark", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        Switch(
            checked = project.showWatermark,
            onCheckedChange = { c -> onUpdateProject(true) { it.copy(showWatermark = c) } },
            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF04140E), checkedTrackColor = EmeraldAccent)
        )
    }
    if (project.showWatermark) {
        OutlinedTextField(
            value = project.watermarkText,
            onValueChange = { v -> onUpdateProject(false) { it.copy(watermarkText = v) } },
            label = { Text("Brand Handle", color = TextSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ExportInspector(
    project: VideoProject,
    capabilities: EncoderCapabilities,
    onUpdateProject: (Boolean, (VideoProject) -> VideoProject) -> Unit
) {
    Text("Resolution (9:16 Vertical MP4)", style = MaterialTheme.typography.labelMedium, color = SoftGold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ExportResolution.entries.forEach { res ->
            val supported = if (res == ExportResolution.FHD_1080P) capabilities.supports1080p else true
            StudioChip(
                label = if (supported) res.shortLabel else "${res.shortLabel} (Auto 720p)",
                selected = project.resolution == res
            ) { onUpdateProject(true) { it.copy(resolution = res) } }
        }
    }
    Text(
        "Frame Rate (${if (capabilities.supports60Fps) "60 FPS supported" else "Device max 30 FPS"})",
        style = MaterialTheme.typography.labelMedium,
        color = SoftGold
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val options = if (capabilities.supports60Fps) listOf(24, 30, 60) else listOf(24, 30)
        options.forEach { fps ->
            StudioChip("$fps FPS", project.fps == fps) { onUpdateProject(true) { it.copy(fps = fps) } }
        }
    }
}

@Composable
private fun ToolActionButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = StudioPanelElevated,
        border = BorderStroke(0.8.dp, StudioDivider),
        modifier = Modifier.height(44.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = TextPrimary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
        }
    }
}

@Composable
fun StudioChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = StudioPanelElevated,
            labelColor = TextSecondary,
            selectedContainerColor = EmeraldMuted,
            selectedLabelColor = TextPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = StudioDivider,
            selectedBorderColor = EmeraldAccent
        ),
        modifier = Modifier.height(40.dp)
    )
}

@Composable
private fun StudioSlider(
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
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(valueLabel, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = EmeraldAccent,
                activeTrackColor = EmeraldAccent,
                inactiveTrackColor = StudioPanelElevated
            )
        )
    }
}
