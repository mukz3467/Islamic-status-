package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.BackgroundCategory
import com.example.data.model.BackgroundScene
import com.example.data.model.ContentCategory
import com.example.data.model.SceneMood
import com.example.data.model.TypographyPreset
import com.example.ui.AutoCreateConfig
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldMuted
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.NastaliqUrduFontFamily
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioDivider
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioPanelElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AutoCreateScreen(
    config: AutoCreateConfig,
    scenes: List<BackgroundScene>,
    onUpdateConfig: ((AutoCreateConfig) -> AutoCreateConfig) -> Unit,
    onAutoCreate: (Boolean) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)

    val filteredScenes = if (config.backgroundCategory == BackgroundCategory.ALL) {
        scenes
    } else {
        scenes.filter { it.category == config.backgroundCategory }.ifEmpty { scenes }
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
                .widthIn(max = 680.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("auto_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Column {
                    Text(
                        "Auto Create",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        "Generate a complete 9:16 Islamic draft offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Concise studio summary card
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
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GoldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Smart Multi-Track Composer",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Text(
                                    "Pairs verified Urdu translations (Quran Ki Ayat, Sahih Bukhari, Sahih Muslim) with background footage, Noto Nastaliq typography, animations, and ambient audio.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // 1. Content Category (Strictly 3 Urdu-only sources)
                item {
                    SectionLabel("Urdu Content Source")
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ContentCategory.entries.forEach { cat ->
                                val selected = config.category == cat
                                Surface(
                                    onClick = { onUpdateConfig { it.copy(category = cat) } },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) EmeraldMuted else StudioPanelElevated,
                                    border = BorderStroke(1.dp, if (selected) EmeraldAccent else StudioDivider),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                        Text(
                                            text = cat.displayName,
                                            style = TextStyle(
                                                fontFamily = NastaliqUrduFontFamily,
                                                fontSize = 13.sp,
                                                lineHeight = 24.sp,
                                                color = if (selected) TextPrimary else TextSecondary,
                                                textDirection = TextDirection.Rtl
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Mood / Tone
                item {
                    SectionLabel("Mood & Atmosphere")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SceneMood.entries) { mood ->
                            StudioChip(
                                label = mood.displayName,
                                selected = config.mood == mood,
                                onClick = { onUpdateConfig { it.copy(mood = mood) } }
                            )
                        }
                    }
                }

                // 4. Duration
                item {
                    SectionLabel("Duration")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(15, 30, 60).forEach { sec ->
                            val selected = config.durationSeconds == sec
                            Surface(
                                onClick = { onUpdateConfig { it.copy(durationSeconds = sec) } },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) EmeraldMuted else StudioPanel,
                                border = BorderStroke(1.dp, if (selected) EmeraldAccent else StudioDivider),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("auto_duration_${sec}s")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${sec}s",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) TextPrimary else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Background Scene Category + Picker
                item {
                    SectionLabel("Background Video")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        items(
                            listOf(
                                BackgroundCategory.ALL,
                                BackgroundCategory.MAKKAH,
                                BackgroundCategory.MADINAH,
                                BackgroundCategory.WATERFALLS,
                                BackgroundCategory.OCEAN,
                                BackgroundCategory.RAIN,
                                BackgroundCategory.MOUNTAINS,
                                BackgroundCategory.NIGHT_SKY,
                                BackgroundCategory.IMPORTED
                            )
                        ) { bgCat ->
                            StudioChip(
                                label = bgCat.displayName,
                                selected = config.backgroundCategory == bgCat,
                                onClick = {
                                    onUpdateConfig {
                                        it.copy(backgroundCategory = bgCat, backgroundId = null)
                                    }
                                }
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            val selected = config.backgroundId == null
                            Surface(
                                onClick = { onUpdateConfig { it.copy(backgroundId = null) } },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) EmeraldMuted else StudioPanel,
                                border = BorderStroke(
                                    width = if (selected) 1.6.dp else 1.dp,
                                    color = if (selected) EmeraldAccent else StudioDivider
                                ),
                                modifier = Modifier
                                    .width(96.dp)
                                    .aspectRatio(9f / 14f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (selected) EmeraldAccent else ChampagneGold
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Auto Match",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        items(filteredScenes, key = { it.id }) { scene ->
                            val selected = config.backgroundId == scene.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 0.8.dp,
                                    color = if (selected) EmeraldAccent else StudioDivider
                                ),
                                modifier = Modifier
                                    .width(96.dp)
                                    .aspectRatio(9f / 14f)
                                    .clickable { onUpdateConfig { it.copy(backgroundId = scene.id) } }
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    ProjectThumb(scene = scene, modifier = Modifier.fillMaxSize())
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color(0xCC000000))
                                                )
                                            )
                                    )
                                    if (scene.isRealVideo || scene.isImported) {
                                        Surface(
                                            color = Color(0xB3000000),
                                            shape = RoundedCornerShape(5.dp),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Videocam,
                                                    contentDescription = "Real video",
                                                    tint = EmeraldAccent,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                                Spacer(Modifier.width(2.dp))
                                                Text(
                                                    "MP4",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextPrimary
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = scene.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) EmeraldAccent else TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. Typography Preset (10 distinct designs)
                item {
                    SectionLabel("Typography Layout")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TypographyPreset.entries) { preset ->
                            val selected = config.typographyPreset == preset
                            Surface(
                                onClick = { onUpdateConfig { it.copy(typographyPreset = preset) } },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) EmeraldMuted else StudioPanel,
                                border = BorderStroke(1.dp, if (selected) EmeraldAccent else StudioDivider),
                                modifier = Modifier.width(156.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = preset.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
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

                // 7. Ambient Sound
                item {
                    SectionLabel("Ambient Audio")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AmbientSound.entries.filter { it != AmbientSound.CUSTOM }) { snd ->
                            StudioChip(
                                label = snd.displayName,
                                selected = config.ambientSound == snd,
                                onClick = { onUpdateConfig { it.copy(ambientSound = snd) } }
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(6.dp)) }
            }

            // Bottom Action Bar
            Surface(
                color = StudioPanel,
                border = BorderStroke(0.8.dp, StudioDivider)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = contentPadding.calculateBottomPadding() + 14.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onAutoCreate(false) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = Color(0xFF04140E)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auto_create_generate_button")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("AUTO CREATE", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onAutoCreate(true) },
                        border = BorderStroke(1.dp, StudioDivider),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("auto_create_export_now_button")
                    ) {
                        Icon(
                            Icons.Outlined.PlayCircleOutline,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Create & Export MP4", color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = TextPrimary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}
