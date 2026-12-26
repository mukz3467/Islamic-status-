package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.content.BuiltInScenes
import com.example.data.model.BackgroundScene
import com.example.data.model.ContentCategory
import com.example.data.model.IslamicContentItem
import com.example.data.model.MediaTab
import com.example.data.model.TypographyPreset
import com.example.data.model.VideoProject
import com.example.ui.NoorScreen
import com.example.ui.components.ProceduralSceneThumbnail
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldMuted
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.NastaliqUrduFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StudioDivider
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioPanelElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    contentList: List<IslamicContentItem>,
    scenes: List<BackgroundScene>,
    projects: List<VideoProject>,
    savedCount: Int,
    onNavigate: (NoorScreen) -> Unit,
    onCreateBlank: () -> Unit,
    onOpenProject: (VideoProject) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onQuickCreate: (IslamicContentItem) -> Unit,
    onApplyTemplate: (TypographyPreset) -> Unit,
    contentPadding: PaddingValues
) {
    val dateFmt = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    val featuredQuran = remember(contentList) { contentList.filter { it.category == ContentCategory.QURAN }.take(4) }
    val featuredBukhari = remember(contentList) { contentList.filter { it.category == ContentCategory.SAHIH_BUKHARI }.take(4) }
    val featuredMuslim = remember(contentList) { contentList.filter { it.category == ContentCategory.SAHIH_MUSLIM }.take(4) }
    val continueProject = projects.firstOrNull()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // === MINIMAL HEADER ===
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(EmeraldMuted),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                tint = EmeraldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "NoorVideo",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Islamic Video Studio",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = { onNavigate(NoorScreen.Settings) },
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            tint = TextSecondary
                        )
                    }
                }
            }

            // === TWO PROMINENT CREATION ACTIONS (CapCut-style) ===
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Primary Manual Create
                    Surface(
                        onClick = onCreateBlank,
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldAccent,
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .testTag("home_create_video_button")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x28000000)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, tint = Color(0xFF04140E), modifier = Modifier.size(22.dp))
                            }
                            Column {
                                Text(
                                    text = "New Project",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF04140E)
                                )
                                Text(
                                    text = "Multi-track editor",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF0B2A1E)
                                )
                            }
                        }
                    }

                    // Auto Create Studio
                    Surface(
                        onClick = { onNavigate(NoorScreen.AutoCreate) },
                        shape = RoundedCornerShape(16.dp),
                        color = StudioPanel,
                        border = BorderStroke(1.dp, StudioDivider),
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .testTag("home_auto_create_button")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GoldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text(
                                    text = "Auto Create",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Smart 9:16 builder",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // === WORKSPACE SHORTCUTS ROW (3 Urdu-only Islamic sections + Media) ===
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UrduCategoryShortcut(
                            icon = Icons.Outlined.MenuBook,
                            label = ContentCategory.QURAN.displayName,
                            modifier = Modifier.weight(1f).testTag("home_quran_tile")
                        ) {
                            onNavigate(NoorScreen.ContentLibrary(ContentCategory.QURAN))
                        }
                        UrduCategoryShortcut(
                            icon = Icons.Outlined.LibraryBooks,
                            label = ContentCategory.SAHIH_BUKHARI.displayName,
                            modifier = Modifier.weight(1f).testTag("home_bukhari_tile")
                        ) {
                            onNavigate(NoorScreen.ContentLibrary(ContentCategory.SAHIH_BUKHARI))
                        }
                        UrduCategoryShortcut(
                            icon = Icons.Outlined.LibraryBooks,
                            label = ContentCategory.SAHIH_MUSLIM.displayName,
                            modifier = Modifier.weight(1f).testTag("home_muslim_tile")
                        ) {
                            onNavigate(NoorScreen.ContentLibrary(ContentCategory.SAHIH_MUSLIM))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WorkspaceShortcut(Icons.Outlined.Collections, "Videos", Modifier.weight(1f).testTag("home_backgrounds_tile")) {
                            onNavigate(NoorScreen.Backgrounds(false, MediaTab.VIDEOS))
                        }
                        WorkspaceShortcut(Icons.Outlined.Audiotrack, "Audio", Modifier.weight(1f)) {
                            onNavigate(NoorScreen.Backgrounds(false, MediaTab.AUDIO))
                        }
                        WorkspaceShortcut(
                            Icons.Outlined.VideoLibrary,
                            if (savedCount > 0) "Saved ($savedCount)" else "My Videos",
                            Modifier.weight(1f).testTag("home_saved_tile")
                        ) {
                            onNavigate(NoorScreen.SavedVideos)
                        }
                    }
                }
            }

            // === CONTINUE EDITING ===
            if (continueProject != null) {
                item {
                    val scene = BuiltInScenes.findById(continueProject.backgroundId, scenes)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Continue Editing",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            onClick = { onOpenProject(continueProject) },
                            shape = RoundedCornerShape(14.dp),
                            color = StudioPanel,
                            border = BorderStroke(1.dp, StudioDivider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProjectThumb(scene = scene, modifier = Modifier.width(50.dp).aspectRatio(9f / 14f))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = continueProject.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${continueProject.durationSeconds}s • ${continueProject.typographyPreset.displayName} • ${dateFmt.format(Date(continueProject.updatedAt))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldMuted),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Resume editing", tint = EmeraldAccent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // === RECENT PROJECTS ===
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        title = "Recent Projects",
                        actionLabel = "All (${projects.size})",
                        onAction = { onNavigate(NoorScreen.Projects) }
                    )
                    if (projects.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StudioPanel,
                            border = BorderStroke(1.dp, StudioDivider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("No projects yet", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("Create a video or start from a template below.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            projects.take(3).forEach { proj ->
                                val scene = BuiltInScenes.findById(proj.backgroundId, scenes)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = StudioPanel,
                                    border = BorderStroke(1.dp, StudioDivider),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenProject(proj) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ProjectThumb(scene = scene, modifier = Modifier.width(42.dp).aspectRatio(9f / 14f))
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(proj.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                "${proj.durationSeconds}s • ${proj.textLayers.size.coerceAtLeast(1)} layers • ${dateFmt.format(Date(proj.updatedAt))}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                        IconButton(onClick = { onOpenProject(proj) }) {
                                            Icon(Icons.Outlined.Edit, contentDescription = "Edit project", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteProject(proj.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete project", tint = TextTertiary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // === READY-TO-USE TYPOGRAPHY TEMPLATES ===
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(title = "Text Design Templates", actionLabel = null, onAction = {})
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(TypographyPreset.entries.take(6)) { preset ->
                            Surface(
                                onClick = { onApplyTemplate(preset) },
                                shape = RoundedCornerShape(14.dp),
                                color = StudioPanel,
                                border = BorderStroke(1.dp, StudioDivider),
                                modifier = Modifier.width(142.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = "آسانیاں اور رحمت",
                                            style = TextStyle(
                                                fontFamily = NastaliqUrduFontFamily,
                                                fontSize = 15.sp,
                                                lineHeight = 30.sp,
                                                color = if (preset == TypographyPreset.SUBTLE_GOLD || preset == TypographyPreset.ELEGANT_QURAN) SoftGold else TextPrimary,
                                                textDirection = TextDirection.Rtl
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Text(
                                        text = preset.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = preset.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // === 1. QURAN KI AYAT (URDU ONLY) ===
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    UrduSectionHeaderRow(
                        title = ContentCategory.QURAN.displayName,
                        actionLabel = "سب دیکھیں",
                        onAction = { onNavigate(NoorScreen.ContentLibrary(ContentCategory.QURAN)) }
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(featuredQuran, key = { it.id }) { item ->
                            CompactContentCard(item = item, onClick = { onQuickCreate(item) })
                        }
                    }
                }
            }

            // === 2. SAHIH BUKHARI (URDU ONLY) ===
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    UrduSectionHeaderRow(
                        title = ContentCategory.SAHIH_BUKHARI.displayName,
                        actionLabel = "سب دیکھیں",
                        onAction = { onNavigate(NoorScreen.ContentLibrary(ContentCategory.SAHIH_BUKHARI)) }
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(featuredBukhari, key = { it.id }) { item ->
                            CompactContentCard(item = item, onClick = { onQuickCreate(item) })
                        }
                    }
                }
            }

            // === 3. SAHIH MUSLIM (URDU ONLY) ===
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    UrduSectionHeaderRow(
                        title = ContentCategory.SAHIH_MUSLIM.displayName,
                        actionLabel = "سب دیکھیں",
                        onAction = { onNavigate(NoorScreen.ContentLibrary(ContentCategory.SAHIH_MUSLIM)) }
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(featuredMuslim, key = { it.id }) { item ->
                            CompactContentCard(item = item, onClick = { onQuickCreate(item) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceShortcut(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = StudioPanel,
        border = BorderStroke(1.dp, StudioDivider),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = TextPrimary, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(title: String, actionLabel: String?, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
        if (actionLabel != null) {
            Surface(onClick = onAction, color = Color.Transparent, modifier = Modifier.height(48.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelMedium, color = EmeraldAccent)
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = actionLabel,
                        tint = EmeraldAccent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UrduCategoryShortcut(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = StudioPanel,
        border = BorderStroke(1.dp, StudioDivider),
        modifier = modifier.height(74.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(icon, contentDescription = label, tint = EmeraldAccent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = NastaliqUrduFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 24.sp,
                        color = TextPrimary,
                        textDirection = TextDirection.Rtl
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun UrduSectionHeaderRow(title: String, actionLabel: String, onAction: () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = NastaliqUrduFontFamily,
                    fontSize = 17.sp,
                    lineHeight = 32.sp,
                    color = TextPrimary,
                    textDirection = TextDirection.Rtl
                )
            )
            Surface(onClick = onAction, color = Color.Transparent, modifier = Modifier.height(48.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = TextStyle(
                            fontFamily = NastaliqUrduFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 22.sp,
                            color = EmeraldAccent,
                            textDirection = TextDirection.Rtl
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactContentCard(item: IslamicContentItem, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = StudioPanel,
        border = BorderStroke(1.dp, StudioDivider),
        modifier = Modifier.width(268.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = item.sourceReference,
                    style = TextStyle(
                        fontFamily = NastaliqUrduFontFamily,
                        fontSize = 11.5.sp,
                        lineHeight = 22.sp,
                        color = ChampagneGold,
                        textDirection = TextDirection.Rtl
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = item.urduText,
                    style = TextStyle(
                        fontFamily = NastaliqUrduFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 30.sp,
                        color = TextPrimary,
                        textDirection = TextDirection.Rtl
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = item.translationSource,
                    style = TextStyle(
                        fontFamily = NastaliqUrduFontFamily,
                        fontSize = 11.sp,
                        lineHeight = 20.sp,
                        color = TextSecondary,
                        textDirection = TextDirection.Rtl
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun ProjectThumb(scene: BackgroundScene?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(StudioPanelElevated)
    ) {
        when {
            scene?.thumbnailPath != null && File(scene.thumbnailPath).exists() -> {
                AsyncImage(
                    model = File(scene.thumbnailPath),
                    contentDescription = scene.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            scene?.drawableRes != null -> {
                val p = if (LocalInspectionMode.current) painterResource(scene.drawableRes) else null
                AsyncImage(
                    model = scene.drawableRes,
                    contentDescription = scene.title,
                    placeholder = p,
                    error = p,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            scene != null -> ProceduralSceneThumbnail(scene.proceduralType, Modifier.fillMaxSize())
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x55000000))))
        )
    }
}
