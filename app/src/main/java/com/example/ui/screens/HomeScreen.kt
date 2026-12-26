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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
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
import com.example.R
import com.example.data.model.BackgroundScene
import com.example.data.model.ContentCategory
import com.example.data.model.IslamicContentItem
import com.example.ui.NoorScreen
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.ProceduralSceneThumbnail
import com.example.ui.theme.AmiriFontFamily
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
fun HomeScreen(
    contentList: List<IslamicContentItem>,
    scenes: List<BackgroundScene>,
    projectCount: Int,
    savedCount: Int,
    onNavigate: (NoorScreen) -> Unit,
    onQuickCreate: (IslamicContentItem) -> Unit,
    onSelectScene: (BackgroundScene) -> Unit,
    contentPadding: PaddingValues
) {
    val inspirationItems = contentList.filter {
        it.category == ContentCategory.QURAN || it.category == ContentCategory.DUAS
    }.take(6)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = contentPadding.calculateTopPadding() + 10.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Brand Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "NoorVideo",
                            style = MaterialTheme.typography.displayMedium,
                            color = SoftGold
                        )
                        Text(
                            text = "ISLAMIC VIDEO CREATOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = SageMuted,
                            letterSpacing = 2.sp
                        )
                    }
                    IconButton(
                        onClick = { onNavigate(NoorScreen.Settings) },
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(EmeraldSurface)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = ChampagneGold
                            )
                        }
                    }
                }
            }

            // Hero Creation Banner
            item {
                HeroBannerCard(
                    onAutoCreate = { onNavigate(NoorScreen.AutoCreate) },
                    onCreateManual = { onNavigate(NoorScreen.Editor) }
                )
            }

            // Primary Studio Grid (all required Home destinations)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Studio & Libraries",
                            style = MaterialTheme.typography.titleLarge,
                            color = IvoryText
                        )
                        GoldOrnamentalDivider(width = 64.dp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioTile(
                            icon = Icons.Outlined.MenuBook,
                            title = "Quran Library",
                            subtitle = "Verified Ayat",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_quran_tile"),
                            onClick = { onNavigate(NoorScreen.ContentLibrary(ContentCategory.QURAN)) }
                        )
                        StudioTile(
                            icon = Icons.Outlined.LibraryBooks,
                            title = "Hadith Library",
                            subtitle = "Sahih Sources",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_hadith_tile"),
                            onClick = { onNavigate(NoorScreen.ContentLibrary(ContentCategory.HADITH)) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioTile(
                            icon = Icons.Outlined.Collections,
                            title = "Backgrounds",
                            subtitle = "${scenes.size} Scenes",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_backgrounds_tile"),
                            onClick = { onNavigate(NoorScreen.Backgrounds(false)) }
                        )
                        StudioTile(
                            icon = Icons.Outlined.FolderOpen,
                            title = "My Projects",
                            subtitle = if (projectCount == 0) "Start fresh" else "$projectCount drafts",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_projects_tile"),
                            onClick = { onNavigate(NoorScreen.Projects) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioTile(
                            icon = Icons.Outlined.VideoLibrary,
                            title = "Saved Videos",
                            subtitle = if (savedCount == 0) "Ready to export" else "$savedCount MP4s",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_saved_tile"),
                            onClick = { onNavigate(NoorScreen.SavedVideos) }
                        )
                        StudioTile(
                            icon = Icons.Outlined.Settings,
                            title = "Settings",
                            subtitle = "Export & Watermark",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_settings_tile"),
                            onClick = { onNavigate(NoorScreen.Settings) }
                        )
                    }
                }
            }

            // Quick Category Pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ContentCategory.entries) { cat ->
                        Surface(
                            onClick = { onNavigate(NoorScreen.ContentLibrary(cat)) },
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldSurface,
                            border = BorderStroke(1.dp, EmeraldBorder),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = cat.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SoftGold
                                )
                            }
                        }
                    }
                }
            }

            // Daily Inspiration Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Featured Ayat & Duas",
                            style = MaterialTheme.typography.titleLarge,
                            color = IvoryText
                        )
                        Surface(
                            onClick = { onNavigate(NoorScreen.ContentLibrary(ContentCategory.QURAN)) },
                            color = Color.Transparent,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Text("See all", color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "See all verses",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(inspirationItems, key = { it.id }) { item ->
                            InspirationCard(item = item, onClick = { onQuickCreate(item) })
                        }
                    }
                }
            }

            // Featured Cinematic Scenes Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Cinematic Backgrounds",
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryText
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(scenes.take(6), key = { it.id }) { scene ->
                            SceneMiniCard(scene = scene, onClick = { onSelectScene(scene) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    onAutoCreate: () -> Unit,
    onCreateManual: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_scene_madinah_1798256728689)
    } else null

    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
        color = EmeraldSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            AsyncImage(
                model = R.drawable.img_scene_madinah_1798256728689,
                contentDescription = "Islamic sanctuary courtyard",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x5504120D),
                                Color(0xAA04140E),
                                Color(0xEE04100B)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = GoldContainer.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.6.dp, ChampagneGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        style = TextStyle(
                            fontFamily = AmiriFontFamily,
                            fontSize = 15.sp,
                            color = SoftGold,
                            textDirection = TextDirection.Rtl
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Column {
                    Text(
                        text = "Craft Sacred\n9:16 Reminders",
                        style = MaterialTheme.typography.headlineLarge,
                        color = IvoryText,
                        lineHeight = 29.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Verified Quran & Hadith • Offline MP4 export",
                        style = MaterialTheme.typography.bodySmall,
                        color = SageMuted
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onAutoCreate,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianNight
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_auto_create_button")
                        ) {
                            Icon(
                                Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Auto Create", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onCreateManual,
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_create_video_button")
                        ) {
                            Icon(
                                Icons.Outlined.MovieCreation,
                                contentDescription = null,
                                tint = SoftGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Create Video", color = SoftGold, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = EmeraldSurface,
        border = BorderStroke(1.dp, EmeraldBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = ChampagneGold,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SageMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun InspirationCard(
    item: IslamicContentItem,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = EmeraldSurface,
        border = BorderStroke(1.dp, EmeraldBorder),
        modifier = Modifier
            .width(248.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = item.category.shortLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold,
                letterSpacing = 1.2.sp
            )
            Text(
                text = item.arabicText,
                style = TextStyle(
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    color = SoftGold,
                    textDirection = TextDirection.Rtl
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = item.englishTranslation,
                style = MaterialTheme.typography.bodySmall,
                color = IvoryText.copy(alpha = 0.88f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.reference,
                style = MaterialTheme.typography.labelSmall,
                color = SageMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SceneMiniCard(
    scene: BackgroundScene,
    onClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current && scene.drawableRes != null) {
        painterResource(scene.drawableRes)
    } else null

    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, EmeraldBorder),
        color = EmeraldSurface,
        modifier = Modifier
            .width(126.dp)
            .aspectRatio(9f / 14f)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (scene.drawableRes != null) {
                AsyncImage(
                    model = scene.drawableRes,
                    contentDescription = scene.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                ProceduralSceneThumbnail(
                    type = scene.proceduralType,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC04100B))
                        )
                    )
            )
            Text(
                text = scene.title,
                style = MaterialTheme.typography.labelSmall,
                color = IvoryText,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            )
        }
    }
}
