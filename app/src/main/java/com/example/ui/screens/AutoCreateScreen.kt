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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AmbientSound
import com.example.data.model.AnimationStyle
import com.example.data.model.BackgroundScene
import com.example.data.model.ContentCategory
import com.example.data.model.FontChoice
import com.example.data.model.LanguageMode
import com.example.data.model.TextStylePreset
import com.example.ui.AutoCreateConfig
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

    Box(
        modifier = Modifier.fillMaxSize(),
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
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("auto_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                }
                Column {
                    Text("Auto Create Studio", style = MaterialTheme.typography.headlineMedium, color = SoftGold)
                    Text("One-tap cinematic Islamic videos", style = MaterialTheme.typography.bodySmall, color = SageMuted)
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Summary Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GoldContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Smart Composition Engine",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SoftGold
                                )
                                Text(
                                    "Selects a verified verse or Hadith, pairs a matching mood scene, styles Arabic & translation, adds sound, and builds a 9:16 video.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IvoryText.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                // 1. Content Category
                item {
                    SectionLabel("Content Source")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ContentCategory.entries) { cat ->
                            ChoiceChip(
                                label = cat.displayName,
                                selected = config.category == cat,
                                onClick = { onUpdateConfig { it.copy(category = cat) } }
                            )
                        }
                    }
                }

                // 2. Language
                item {
                    SectionLabel("Language Layout")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LanguageMode.entries) { mode ->
                            ChoiceChip(
                                label = mode.displayName,
                                selected = config.languageMode == mode,
                                onClick = { onUpdateConfig { it.copy(languageMode = mode) } }
                            )
                        }
                    }
                }

                // 3. Duration
                item {
                    SectionLabel("Video Duration")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(15, 30, 60).forEach { sec ->
                            val selected = config.durationSeconds == sec
                            Surface(
                                onClick = { onUpdateConfig { it.copy(durationSeconds = sec) } },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) ChampagneGold else EmeraldSurface,
                                border = BorderStroke(1.dp, if (selected) ChampagneGold else EmeraldBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${sec}s",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) ObsidianNight else IvoryText
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Background Video / Scene
                item {
                    SectionLabel("Background Scene")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            val selected = config.backgroundId == null
                            Surface(
                                onClick = { onUpdateConfig { it.copy(backgroundId = null) } },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) GoldContainer else EmeraldSurface,
                                border = BorderStroke(1.5.dp, if (selected) ChampagneGold else EmeraldBorder),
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
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = ChampagneGold)
                                    Spacer(Modifier.height(6.dp))
                                    Text("Auto Match", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                                }
                            }
                        }
                        items(scenes, key = { it.id }) { scene ->
                            val selected = config.backgroundId == scene.id
                            Box(
                                modifier = Modifier
                                    .width(96.dp)
                                    .aspectRatio(9f / 14f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(EmeraldSurface)
                                    .clickable { onUpdateConfig { it.copy(backgroundId = scene.id) } }
                            ) {
                                if (scene.drawableRes != null) {
                                    AsyncImage(
                                        model = scene.drawableRes,
                                        contentDescription = scene.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    ProceduralSceneThumbnail(scene.proceduralType, Modifier.fillMaxSize())
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(ChampagneGold.copy(alpha = 0.25f))
                                    )
                                }
                                Surface(
                                    color = Color(0xBB050D0A),
                                    shape = RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                ) {
                                    Text(
                                        text = scene.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) ChampagneGold else IvoryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Text Style Preset
                item {
                    SectionLabel("Text Style")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TextStylePreset.entries) { preset ->
                            ChoiceChip(
                                label = preset.displayName,
                                selected = config.textStylePreset == preset,
                                onClick = { onUpdateConfig { it.copy(textStylePreset = preset) } }
                            )
                        }
                    }
                }

                // 6. Arabic Font
                item {
                    SectionLabel("Arabic Typography")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FontChoice.entries.filter { it.isArabicFriendly }) { font ->
                            ChoiceChip(
                                label = font.displayName,
                                selected = config.arabicFont == font,
                                onClick = { onUpdateConfig { it.copy(arabicFont = font) } }
                            )
                        }
                    }
                }

                // 7. Animation Style
                item {
                    SectionLabel("Text Animation")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AnimationStyle.entries) { anim ->
                            ChoiceChip(
                                label = anim.displayName,
                                selected = config.animationStyle == anim,
                                onClick = { onUpdateConfig { it.copy(animationStyle = anim) } }
                            )
                        }
                    }
                }

                // 8. Natural Sound Toggle
                item {
                    SectionLabel("Background Ambient Sound")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(AmbientSound.RAIN, AmbientSound.OCEAN, AmbientSound.WIND, AmbientSound.BIRDS, AmbientSound.NONE)) { snd ->
                            ChoiceChip(
                                label = snd.displayName,
                                selected = config.ambientSound == snd,
                                onClick = { onUpdateConfig { it.copy(ambientSound = snd) } }
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(8.dp)) }
            }

            // Bottom Action Bar
            Surface(
                color = EmeraldSurface,
                border = BorderStroke(1.dp, EmeraldBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 18.dp,
                            end = 18.dp,
                            top = 12.dp,
                            bottom = contentPadding.calculateBottomPadding() + 14.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onAutoCreate(false) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianNight
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auto_create_generate_button")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("AUTO CREATE", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onAutoCreate(true) },
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("auto_create_export_now_button")
                    ) {
                        Icon(Icons.Outlined.PlayCircleOutline, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Auto Create & Render MP4", color = SoftGold)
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
        color = SoftGold,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = EmeraldSurface,
            labelColor = IvoryText,
            selectedContainerColor = GoldContainer,
            selectedLabelColor = SoftGold
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = EmeraldBorder,
            selectedBorderColor = ChampagneGold
        ),
        modifier = modifier.height(48.dp)
    )
}
