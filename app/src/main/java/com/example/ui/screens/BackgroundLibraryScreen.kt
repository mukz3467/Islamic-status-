package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.BackgroundCategory
import com.example.data.model.BackgroundScene
import com.example.ui.components.NoorEmptyState
import com.example.ui.components.ProceduralSceneThumbnail
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SageMuted
import com.example.ui.theme.SoftGold

@Composable
fun BackgroundLibraryScreen(
    scenes: List<BackgroundScene>,
    selectedCategory: BackgroundCategory,
    isImporting: Boolean,
    selectionModeForEditor: Boolean,
    onCategorySelected: (BackgroundCategory) -> Unit,
    onSelectScene: (BackgroundScene) -> Unit,
    onImportVideo: (Uri) -> Unit,
    onDeleteImported: (BackgroundScene) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)

    // Zero-permission Android Photo Picker for importing user videos
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportVideo(uri)
    }

    val filtered = if (selectedCategory == BackgroundCategory.ALL) {
        scenes
    } else {
        scenes.filter { it.category == selectedCategory }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("backgrounds_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                    Column {
                        Text(
                            text = if (selectionModeForEditor) "Choose Scene" else "Background Videos",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SoftGold
                        )
                        Text(
                            text = "Royalty-free scenes & your imports",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageMuted
                        )
                    }
                }
            }

            // Import from phone button
            Button(
                onClick = {
                    videoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                },
                enabled = !isImporting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianNight
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(48.dp)
                    .testTag("import_video_button")
            ) {
                if (isImporting) {
                    CircularProgressIndicator(
                        color = ObsidianNight,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Importing video…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Import Video From Phone", fontWeight = FontWeight.Bold)
                }
            }

            // Category filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(BackgroundCategory.entries) { cat ->
                    ChoiceChip(
                        label = cat.displayName,
                        selected = selectedCategory == cat,
                        onClick = { onCategorySelected(cat) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                NoorEmptyState(
                    icon = Icons.Outlined.VideoFile,
                    title = "No Imported Videos Yet",
                    subtitle = "Tap Import Video From Phone to use your own vertical or horizontal footage offline.",
                    actionLabel = "Import Video",
                    onAction = {
                        videoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    }
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filtered, key = { it.id }) { scene ->
                        SceneGridCard(
                            scene = scene,
                            onSelect = { onSelectScene(scene) },
                            onDelete = if (scene.isImported) ({ onDeleteImported(scene) }) else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SceneGridCard(
    scene: BackgroundScene,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val previewPainter = if (LocalInspectionMode.current && scene.drawableRes != null) {
        painterResource(scene.drawableRes)
    } else null

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = EmeraldSurface,
        border = BorderStroke(1.dp, EmeraldBorder),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 14f)
            .clickable(onClick = onSelect)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                scene.isImported -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF0E3427), Color(0xFF061611))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(ChampagneGold.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = "Imported video", tint = SoftGold, modifier = Modifier.size(30.dp))
                        }
                    }
                }
                scene.drawableRes != null -> {
                    AsyncImage(
                        model = scene.drawableRes,
                        contentDescription = scene.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    ProceduralSceneThumbnail(
                        type = scene.proceduralType,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0x44000000), Color(0xE604100B))
                        )
                    )
            )

            // Top badge
            Surface(
                color = Color(0xAA05120D),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (scene.isImported) "Imported" else if (scene.drawableRes != null) "HD Scene" else "Animated",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftGold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA050E0A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete video",
                            tint = IvoryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = scene.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = IvoryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = scene.category.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = SageMuted,
                    maxLines = 1
                )
            }
        }
    }
}
