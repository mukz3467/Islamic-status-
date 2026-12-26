package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ExportState
import com.example.data.model.SavedVideo
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepEmeraldBlack
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SageMuted
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SuccessEmerald
import com.example.video.MediaExporterHelper
import com.example.video.ShareTarget
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen atmospheric obsidian-emerald gradient backdrop with subtle geometric Islamic star watermark.
 */
@Composable
fun NoorAtmosphereBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DeepEmeraldBlack,
                        ObsidianNight,
                        Color(0xFF04140E)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle radial champagne glow at top-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ChampagneGold.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.08f),
                    radius = size.width * 0.85f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.08f),
                radius = size.width * 0.85f
            )
            // Faint decorative 8-point Islamic geometric star motif top corner
            val center = Offset(size.width * 0.92f, size.height * 0.06f)
            val outerR = size.width * 0.24f
            val innerR = outerR * 0.56f
            val starPath = Path()
            for (i in 0 until 16) {
                val angle = (i * PI / 8.0)
                val r = if (i % 2 == 0) outerR else innerR
                val x = center.x + (r * cos(angle)).toFloat()
                val y = center.y + (r * sin(angle)).toFloat()
                if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
            }
            starPath.close()
            drawPath(
                path = starPath,
                color = ChampagneGold.copy(alpha = 0.06f),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }
        content()
    }
}

@Composable
fun GoldOrnamentalDivider(
    modifier: Modifier = Modifier,
    width: Dp = 120.dp,
    color: Color = ChampagneGold
) {
    Canvas(
        modifier = modifier
            .width(width)
            .height(12.dp)
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val gap = 9.dp.toPx()
        drawLine(
            color = color.copy(alpha = 0.65f),
            start = Offset(0f, midY),
            end = Offset(midX - gap, midY),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = color.copy(alpha = 0.65f),
            start = Offset(midX + gap, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx()
        )
        val r = 4.dp.toPx()
        val diamond = Path().apply {
            moveTo(midX, midY - r)
            lineTo(midX + r, midY)
            lineTo(midX, midY + r)
            lineTo(midX - r, midY)
            close()
        }
        drawPath(diamond, color = color)
    }
}

@Composable
fun NoorEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(GoldContainer.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = ChampagneGold,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = IvoryText,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = SageMuted,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianNight
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(actionLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun ExportProgressDialog(
    state: ExportState,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
    onSaveGallery: (SavedVideo) -> Unit,
    onShare: (SavedVideo, ShareTarget) -> Unit,
    onViewSaved: () -> Unit
) {
    if (state is ExportState.Idle) return

    Dialog(
        onDismissRequest = {
            if (state !is ExportState.Exporting) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = state !is ExportState.Exporting,
            dismissOnClickOutside = state !is ExportState.Exporting
        )
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmeraldSurface,
            border = BorderStroke(1.dp, EmeraldBorder),
            tonalElevation = 8.dp
        ) {
            when (state) {
                is ExportState.Exporting -> {
                    val animProgress by animateFloatAsState(
                        targetValue = state.progress.coerceIn(0f, 1f),
                        animationSpec = spring(),
                        label = "export_progress"
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Rendering MP4 Video",
                            style = MaterialTheme.typography.titleLarge,
                            color = IvoryText
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = state.statusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SageMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(20.dp))
                        LinearProgressIndicator(
                            progress = { animProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = ChampagneGold,
                            trackColor = EmeraldSurfaceElevated
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${(animProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftGold
                        )
                        Spacer(Modifier.height(18.dp))
                        OutlinedButton(
                            onClick = onCancel,
                            border = BorderStroke(1.dp, EmeraldBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("cancel_export_button")
                        ) {
                            Text("Cancel Export", color = SageMuted)
                        }
                    }
                }

                is ExportState.Success -> {
                    val video = state.savedVideo
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", tint = SageMuted)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(SuccessEmerald.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Success",
                                tint = SuccessEmerald,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Video Ready",
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryText
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${video.width}×${video.height} • ${video.durationSeconds}s • ${MediaExporterHelper.formatFileSize(video.fileSizeBytes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftGold
                        )
                        Spacer(Modifier.height(18.dp))

                        Button(
                            onClick = { onShare(video, ShareTarget.SYSTEM) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianNight
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("export_share_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Share Video", fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ShareChip("TikTok", Modifier.weight(1f)) { onShare(video, ShareTarget.TIKTOK) }
                            ShareChip("Reels", Modifier.weight(1f)) { onShare(video, ShareTarget.INSTAGRAM) }
                            ShareChip("Shorts", Modifier.weight(1f)) { onShare(video, ShareTarget.YOUTUBE) }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSaveGallery(video) },
                                border = BorderStroke(1.dp, EmeraldBorder),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Gallery", color = IvoryText)
                            }
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onViewSaved()
                                },
                                border = BorderStroke(1.dp, EmeraldBorder),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Saved Videos", color = IvoryText)
                            }
                        }
                    }
                }

                is ExportState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = "Export error",
                            tint = ErrorCoral,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Export Failed",
                            style = MaterialTheme.typography.titleLarge,
                            color = IvoryText
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SageMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianNight
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Close", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                ExportState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun ShareChip(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = EmeraldSurfaceElevated,
        border = BorderStroke(1.dp, EmeraldBorder),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = SoftGold)
        }
    }
}
