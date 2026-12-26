package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ContentCategory
import com.example.data.model.IslamicContentItem
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.NoorEmptyState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.NastaliqUrduFontFamily
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SageMuted
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SuccessEmerald

@Composable
fun ContentLibraryScreen(
    initialCategory: ContentCategory,
    allContent: List<IslamicContentItem>,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onCreateVideo: (IslamicContentItem) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }

    val filteredItems by remember(selectedCategory, searchQuery, favoritesOnly, favoriteIds, allContent) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            allContent.filter { item ->
                val catMatch = if (favoritesOnly) true else item.category == selectedCategory
                val favMatch = !favoritesOnly || favoriteIds.contains(item.id)
                val qMatch = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.englishTranslation.lowercase().contains(q) ||
                    item.urduTranslation.contains(q) ||
                    item.arabicText.contains(q) ||
                    item.reference.lowercase().contains(q) ||
                    item.surahName.lowercase().contains(q)
                catMatch && favMatch && qMatch
            }
        }
    }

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
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("library_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                    Column {
                        Text(
                            text = if (favoritesOnly) "Saved Favorites" else selectedCategory.displayName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SoftGold
                        )
                        Text(
                            text = "Verified offline Islamic library",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageMuted
                        )
                    }
                }
                IconButton(
                    onClick = { favoritesOnly = !favoritesOnly },
                    modifier = Modifier.testTag("library_favorites_filter")
                ) {
                    Icon(
                        imageVector = if (favoritesOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Filter favorites",
                        tint = ChampagneGold
                    )
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        "Search Arabic, Urdu, English, or reference…",
                        color = SageMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ChampagneGold) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = SageMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ChampagneGold,
                    unfocusedBorderColor = EmeraldBorder,
                    focusedContainerColor = EmeraldSurface,
                    unfocusedContainerColor = EmeraldSurface,
                    focusedTextColor = IvoryText,
                    unfocusedTextColor = IvoryText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("library_search_input")
            )

            // Category chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ContentCategory.entries) { cat ->
                    ChoiceChip(
                        label = cat.displayName,
                        selected = !favoritesOnly && selectedCategory == cat,
                        onClick = {
                            favoritesOnly = false
                            selectedCategory = cat
                        }
                    )
                }
            }

            if (filteredItems.isEmpty()) {
                NoorEmptyState(
                    icon = Icons.Outlined.Search,
                    title = if (favoritesOnly) "No Favorites Yet" else "No Results Found",
                    subtitle = if (favoritesOnly) "Tap the heart icon on any verse or Hadith to save it here."
                    else "Try a different keyword, Surah name, or category."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = contentPadding.calculateBottomPadding() + 20.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        ContentItemCard(
                            item = item,
                            isFavorite = favoriteIds.contains(item.id),
                            onToggleFavorite = { onToggleFavorite(item.id) },
                            onCreateVideo = { onCreateVideo(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContentItemCard(
    item: IslamicContentItem,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCreateVideo: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmeraldSurface,
        border = BorderStroke(1.dp, EmeraldBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row: Category / authenticity + favorite
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = item.category.shortLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (item.authenticityGrade.isNotBlank()) {
                        Surface(
                            color = SuccessEmerald.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Verified,
                                    contentDescription = null,
                                    tint = SuccessEmerald,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = item.authenticityGrade,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessEmerald
                                )
                            }
                        }
                    }
                }

                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = ChampagneGold
                    )
                }
            }

            // Title
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = IvoryText
            )

            // Arabic Text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldSurfaceElevated.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = item.arabicText,
                    style = TextStyle(
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        lineHeight = 36.sp,
                        color = SoftGold,
                        textDirection = TextDirection.Rtl
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Urdu translation (Nastaliq)
            Text(
                text = item.urduTranslation,
                style = TextStyle(
                    fontFamily = NastaliqUrduFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 28.sp,
                    color = IvoryText.copy(alpha = 0.94f),
                    textDirection = TextDirection.Rtl
                ),
                modifier = Modifier.fillMaxWidth()
            )

            GoldOrnamentalDivider(width = 80.dp)

            // English translation
            Text(
                text = item.englishTranslation,
                style = MaterialTheme.typography.bodyMedium,
                color = IvoryText.copy(alpha = 0.88f)
            )

            // Reference + CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.reference,
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (item.surahNumber > 0) {
                        Text(
                            text = "Surah #${item.surahNumber} • Ayah ${item.ayahNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SageMuted
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onCreateVideo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianNight
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("use_content_${item.id}")
                ) {
                    Icon(Icons.Outlined.MovieCreation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Use", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
