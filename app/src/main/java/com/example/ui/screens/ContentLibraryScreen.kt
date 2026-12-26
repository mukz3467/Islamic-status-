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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ContentCategory
import com.example.data.model.IslamicContentItem
import com.example.ui.components.StudioHairlineDivider
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldMuted
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.NastaliqUrduFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioDivider
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioPanelElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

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
    var selectedSurah by remember { mutableStateOf<String?>(null) }

    val availableSurahs = remember(allContent, selectedCategory) {
        if (selectedCategory == ContentCategory.QURAN) {
            allContent
                .filter { it.category == ContentCategory.QURAN && it.surahOrCollectionUrdu.isNotBlank() }
                .sortedBy { it.surahNumber }
                .map { it.surahOrCollectionUrdu }
                .distinct()
        } else emptyList()
    }

    val filteredItems by remember(selectedCategory, searchQuery, favoritesOnly, selectedSurah, favoriteIds, allContent) {
        derivedStateOf {
            val q = searchQuery.trim()
            allContent.filter { item ->
                val catMatch = if (favoritesOnly) true else item.category == selectedCategory
                val favMatch = !favoritesOnly || favoriteIds.contains(item.id)
                val surahMatch = selectedSurah == null || favoritesOnly ||
                    selectedCategory != ContentCategory.QURAN || item.surahOrCollectionUrdu == selectedSurah
                val qMatch = q.isEmpty() ||
                    item.titleUrdu.contains(q, ignoreCase = true) ||
                    item.urduText.contains(q, ignoreCase = true) ||
                    item.surahOrCollectionUrdu.contains(q, ignoreCase = true) ||
                    item.bookNameUrdu.contains(q, ignoreCase = true) ||
                    item.itemNumber.contains(q, ignoreCase = true) ||
                    item.sourceReference.contains(q, ignoreCase = true) ||
                    item.translationSource.contains(q, ignoreCase = true)
                catMatch && favMatch && surahMatch && qMatch
            }
        }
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
                .widthIn(max = 700.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("library_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "واپس", tint = TextPrimary)
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (favoritesOnly) "پسندیدہ ذخیرہ" else selectedCategory.displayName,
                                style = TextStyle(
                                    fontFamily = NastaliqUrduFontFamily,
                                    fontSize = 19.sp,
                                    lineHeight = 36.sp,
                                    color = TextPrimary,
                                    textDirection = TextDirection.Rtl
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "${filteredItems.size} تصدیق شدہ اردو روایات و آیات",
                                style = TextStyle(
                                    fontFamily = NastaliqUrduFontFamily,
                                    fontSize = 11.5.sp,
                                    lineHeight = 22.sp,
                                    color = TextSecondary,
                                    textDirection = TextDirection.Rtl
                                ),
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                IconButton(
                    onClick = { favoritesOnly = !favoritesOnly },
                    modifier = Modifier.testTag("library_favorites_filter")
                ) {
                    Icon(
                        imageVector = if (favoritesOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "پسندیدہ فلٹر",
                        tint = if (favoritesOnly) ChampagneGold else TextSecondary
                    )
                }
            }

            // Urdu RTL Search bar
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "سورت، کتاب، حدیث نمبر یا ترجمہ تلاش کریں…",
                            style = TextStyle(
                                fontFamily = NastaliqUrduFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 24.sp,
                                color = TextTertiary,
                                textDirection = TextDirection.Rtl
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = NastaliqUrduFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 26.sp,
                        color = TextPrimary,
                        textDirection = TextDirection.Rtl
                    ),
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "تلاش صاف کریں", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldAccent,
                        unfocusedBorderColor = StudioDivider,
                        focusedContainerColor = StudioPanel,
                        unfocusedContainerColor = StudioPanel,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("library_search_input")
                )
            }

            // Strictly the 3 approved Urdu-only categories
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ContentCategory.entries.forEach { cat ->
                        val selected = !favoritesOnly && selectedCategory == cat
                        Surface(
                            onClick = {
                                favoritesOnly = false
                                selectedCategory = cat
                                selectedSurah = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) EmeraldMuted else StudioPanelElevated,
                            border = BorderStroke(1.dp, if (selected) EmeraldAccent else StudioDivider),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("category_tab_${cat.name.lowercase()}")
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

            // Surah grouping filter row when browsing Quran
            if (!favoritesOnly && selectedCategory == ContentCategory.QURAN && availableSurahs.isNotEmpty()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            UrduFilterChip(
                                label = "تمام سورتیں",
                                selected = selectedSurah == null,
                                onClick = { selectedSurah = null }
                            )
                        }
                        items(availableSurahs) { surah ->
                            UrduFilterChip(
                                label = surah,
                                selected = selectedSurah == surah,
                                onClick = { selectedSurah = surah }
                            )
                        }
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = TextTertiary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (favoritesOnly) "کوئی پسندیدہ اندراج محفوظ نہیں" else "کوئی نتیجہ نہیں ملا",
                            style = TextStyle(
                                fontFamily = NastaliqUrduFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 34.sp,
                                color = TextPrimary,
                                textDirection = TextDirection.Rtl,
                                textAlign = TextAlign.Center
                            )
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (favoritesOnly) {
                                "کسی بھی آیت یا حدیث پر دل کے نشان کو دبا کر یہاں محفوظ کریں۔"
                            } else {
                                "دوسری سورت، کتاب، حدیث نمبر یا اردو لفظ سے تلاش کریں۔"
                            },
                            style = TextStyle(
                                fontFamily = NastaliqUrduFontFamily,
                                fontSize = 14.sp,
                                lineHeight = 28.sp,
                                color = TextSecondary,
                                textDirection = TextDirection.Rtl,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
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
private fun UrduFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = NastaliqUrduFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 22.sp,
                    textDirection = TextDirection.Rtl
                )
            )
        },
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
        modifier = Modifier.height(48.dp)
    )
}

@Composable
private fun ContentItemCard(
    item: IslamicContentItem,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCreateVideo: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = StudioPanel,
        border = BorderStroke(1.dp, StudioDivider),
        modifier = Modifier.fillMaxWidth()
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header row: Category, Book/Surah & Verification badge + Favorite
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = item.category.shortLabel,
                                style = TextStyle(
                                    fontFamily = NastaliqUrduFontFamily,
                                    fontSize = 11.5.sp,
                                    lineHeight = 22.sp,
                                    color = SoftGold,
                                    textDirection = TextDirection.Rtl
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (item.bookNameUrdu.isNotBlank()) {
                            Surface(
                                color = StudioPanelElevated,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = item.bookNameUrdu,
                                    style = TextStyle(
                                        fontFamily = NastaliqUrduFontFamily,
                                        fontSize = 11.sp,
                                        lineHeight = 22.sp,
                                        color = TextSecondary,
                                        textDirection = TextDirection.Rtl
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "پسندیدہ سے ہٹائیں" else "پسندیدہ میں محفوظ کریں",
                            tint = if (isFavorite) ChampagneGold else TextSecondary
                        )
                    }
                }

                // Title in Urdu Nastaliq
                Text(
                    text = item.titleUrdu,
                    style = TextStyle(
                        fontFamily = NastaliqUrduFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 30.sp,
                        color = ChampagneGold,
                        textDirection = TextDirection.Rtl
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Main Urdu Translation Box (generous vertical padding so Nastaliq ligatures never clip)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioPanelElevated, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = item.urduText,
                        style = TextStyle(
                            fontFamily = NastaliqUrduFontFamily,
                            fontSize = 17.5.sp,
                            lineHeight = 36.sp,
                            color = TextPrimary,
                            textDirection = TextDirection.Rtl
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                StudioHairlineDivider(width = 64.dp, color = StudioDivider)

                // Reference, translation source, edition & verification status
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Verified,
                            contentDescription = "تصدیق شدہ حوالہ",
                            tint = EmeraldAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = item.sourceReference,
                            style = TextStyle(
                                fontFamily = NastaliqUrduFontFamily,
                                fontSize = 13.5.sp,
                                lineHeight = 26.sp,
                                color = SoftGold,
                                textDirection = TextDirection.Rtl
                            )
                        )
                    }

                    val detailLine = if (item.category == ContentCategory.QURAN) {
                        "${item.surahOrCollectionUrdu} • آیت نمبر ${item.itemNumber} • ترجمہ: ${item.translationSource}"
                    } else {
                        "${item.bookNameUrdu} • حدیث نمبر ${item.itemNumber} • ${item.translationSource}"
                    }
                    Text(
                        text = detailLine,
                        style = TextStyle(
                            fontFamily = NastaliqUrduFontFamily,
                            fontSize = 11.5.sp,
                            lineHeight = 24.sp,
                            color = TextSecondary,
                            textDirection = TextDirection.Rtl
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "ماخذ: ${item.sourceEdition} • حیثیت: ${item.verificationStatus}",
                        style = TextStyle(
                            fontFamily = NastaliqUrduFontFamily,
                            fontSize = 11.sp,
                            lineHeight = 22.sp,
                            color = TextTertiary,
                            textDirection = TextDirection.Rtl
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Primary Urdu CTA
                Button(
                    onClick = onCreateVideo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldAccent,
                        contentColor = Color(0xFF04140E)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("use_content_${item.id}")
                ) {
                    Icon(Icons.Outlined.MovieCreation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ویڈیو میں شامل کریں",
                        style = TextStyle(
                            fontFamily = NastaliqUrduFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 26.sp,
                            color = Color(0xFF04140E),
                            textDirection = TextDirection.Rtl
                        )
                    )
                }
            }
        }
    }
}
