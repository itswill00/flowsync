package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.Pressable
import com.example.ui.theme.SmoothCornerShape
import com.example.R
import com.example.data.ArtifactMasking
import com.example.data.ComputeBackend
import com.example.data.GpuCapabilities
import com.example.data.MotionVectorGrid
import com.example.data.PictureTuningConfig
import com.example.data.SvpConfig
import com.example.data.SvpProfile
import com.example.data.TargetFpsMode
import com.example.data.VideoScaleMode
import com.example.viewmodel.FlowSyncUiState
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun PortraitStudioConsole(
    uiState: FlowSyncUiState,
    onUpdateSvpConfig: ((SvpConfig) -> SvpConfig) -> Unit,
    onOpenSvpSheet: () -> Unit,
    onOpenYouTubeVerify: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = uiState.svpConfig
    val telemetry = uiState.telemetry

    LazyColumn(
        modifier = modifier.background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, top = 6.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!uiState.errorMessage.isNullOrBlank() && uiState.currentMedia != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = SmoothCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        if (uiState.isYouTubeError) {
                            Button(
                                onClick = onOpenYouTubeVerify,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onSurface,
                                    contentColor = MaterialTheme.colorScheme.surface
                                ),
                                shape = SmoothCornerShape(12.dp),
                                modifier = Modifier.testTag("error_banner_verify_youtube_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_verify_youtube))
                            }
                        }
                    }
                }
            }
        }

        // Live status: one quiet line and a sparkline, not a dashboard card.
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FpsSparklineChart(
                    history = telemetry.fpsHistory,
                    targetFps = telemetry.targetFps,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                )
                Spacer(Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format(Locale.US, "%.0f", telemetry.sourceFps),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.alignByBaseline()
                        )
                        Text(
                            text = " \u2192 ",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.alignByBaseline()
                        )
                        Text(
                            text = String.format(Locale.US, "%.0f", telemetry.outputFps),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.alignByBaseline()
                        )
                        Text(
                            text = " fps",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.alignByBaseline()
                        )
                    }
                    Text(
                        text = "${telemetry.activeBackendLabel} · ${String.format(Locale.US, "%.1f", telemetry.flowComputeMs)} ms",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // The four things worth one tap.
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickAction(
                    icon = Icons.Filled.Compare,
                    label = "Compare",
                    active = config.splitScreenCompare,
                    onClick = { onUpdateSvpConfig { it.copy(splitScreenCompare = !it.splitScreenCompare) } },
                    tag = "quick_toggle_split",
                    modifier = Modifier.weight(1f)
                )
                QuickAction(
                    icon = Icons.Filled.GridOn,
                    label = "Vectors",
                    active = config.showMotionVectors,
                    onClick = { onUpdateSvpConfig { it.copy(showMotionVectors = !it.showMotionVectors) } },
                    tag = "quick_toggle_vectors",
                    modifier = Modifier.weight(1f)
                )
                QuickAction(
                    icon = Icons.Filled.Visibility,
                    label = "Stats",
                    active = config.showTelemetryHud,
                    onClick = { onUpdateSvpConfig { it.copy(showTelemetryHud = !it.showTelemetryHud) } },
                    tag = "quick_toggle_hud",
                    modifier = Modifier.weight(1f)
                )
                QuickAction(
                    icon = Icons.Filled.Tune,
                    label = "Tune",
                    active = !config.pictureTuning.isNeutral,
                    onClick = onOpenSvpSheet,
                    tag = "quick_open_tune_sheet",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            ConsoleChoiceRow(
                label = stringResource(R.string.label_target_fps),
                options = TargetFpsMode.entries,
                selected = { config.targetFpsMode == it },
                labelOf = { it.label },
                tagOf = { "quick_fps_${it.name.lowercase()}" },
                onSelect = { mode -> onUpdateSvpConfig { it.copy(targetFpsMode = mode) } }
            )
        }

        item {
            ConsoleChoiceRow(
                label = stringResource(R.string.label_compute_backend),
                options = ComputeBackend.entries,
                selected = { config.computeBackend == it },
                labelOf = { it.shortLabel },
                tagOf = { "quick_backend_${it.shortLabel.lowercase()}" },
                onSelect = { backend -> onUpdateSvpConfig { it.copy(computeBackend = backend) } }
            )
        }

        // The rest of the tuning lives in the sheet; this is the single clear door.
        item {
            Pressable(onClick = onOpenSvpSheet, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(SmoothCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "All motion settings",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> ConsoleChoiceRow(
    label: String,
    options: List<T>,
    selected: (T) -> Boolean,
    labelOf: (T) -> String,
    tagOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { option ->
                PlayerChip(
                    label = labelOf(option),
                    selected = selected(option),
                    onClick = { onSelect(option) },
                    tag = tagOf(option)
                )
            }
        }
    }
}

@Composable
private fun PlayerChip(label: String, selected: Boolean, onClick: () -> Unit, tag: String) {
    val bg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        label = "playerChipBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        label = "playerChipFg"
    )
    Pressable(onClick = onClick, modifier = Modifier.testTag(tag)) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(bg)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(text = label, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@Composable
private fun QuickAction(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val tint by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "quickActionTint"
    )
    val bg by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent,
        label = "quickActionBg"
    )
    Pressable(onClick = onClick, modifier = modifier.testTag(tag)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(SmoothCornerShape(14.dp))
                .background(bg)
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
        }
    }
}

@Composable
private fun FpsSparklineChart(
    history: List<Float>,
    targetFps: Float,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val fillTop = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    val targetLineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val wellColor = MaterialTheme.colorScheme.background

    Canvas(
        modifier = modifier
            .clip(SmoothCornerShape(12.dp))
            .background(wellColor)
    ) {
        val w = size.width
        val h = size.height
        val maxVal = maxOf(targetFps * 1.15f, 65f)

        // Subtle mid horizontal rule
        drawLine(gridColor, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1f)

        // Dashed target FPS reference line
        val targetY = h - (targetFps / maxVal).coerceIn(0.08f, 0.92f) * h
        drawLine(
            color = targetLineColor,
            start = Offset(0f, targetY),
            end = Offset(w, targetY),
            strokeWidth = 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
        )

        if (history.size >= 2) {
            val stepX = w / (history.size - 1).coerceAtLeast(1)
            val strokePath = Path()
            val fillPath = Path()
            history.forEachIndexed { idx, fps ->
                val x = idx * stepX
                val y = h - (fps / maxVal).coerceIn(0.08f, 0.92f) * h
                if (idx == 0) {
                    strokePath.moveTo(x, y)
                    fillPath.moveTo(x, h)
                    fillPath.lineTo(x, y)
                } else {
                    strokePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(w, h)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(listOf(fillTop, Color.Transparent))
            )
            drawPath(
                path = strokePath,
                color = lineColor,
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QuickSvpTuneSheet(
    config: SvpConfig,
    capabilities: GpuCapabilities,
    onUpdateSvpConfig: ((SvpConfig) -> SvpConfig) -> Unit,
    onUpdatePictureTuning: ((PictureTuningConfig) -> PictureTuningConfig) -> Unit,
    onResetPictureTuning: () -> Unit,
    onSetFullscreenScaleMode: (VideoScaleMode) -> Unit
) {
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.onSurface,
        selectedLabelColor = MaterialTheme.colorScheme.surface,
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurface
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Live tuning",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Motion & Display Tuning",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = capabilities.glRenderer,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.label_fullscreen_scale_mode).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VideoScaleMode.entries.forEach { mode ->
                    FilterChip(
                        selected = config.fullscreenScaleMode == mode,
                        onClick = { onSetFullscreenScaleMode(mode) },
                        label = { Text(mode.label) },
                        colors = chipColors
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.label_interpolation_profile).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SvpProfile.entries.forEach { profile ->
                    FilterChip(
                        selected = config.svpProfile == profile,
                        onClick = {
                            onUpdateSvpConfig {
                                it.copy(
                                    svpProfile = profile,
                                    artifactMasking = profile.defaultMasking,
                                    vectorGrid = profile.defaultGrid,
                                    motionSmoothness = profile.defaultSmoothness,
                                    filmShutterBlend = profile.defaultFilmShutterBlend
                                )
                            }
                        },
                        label = { Text(profile.label) },
                        colors = chipColors,
                        modifier = Modifier.testTag("quick_svp_profile_${profile.name.lowercase()}")
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        val smoothnessPct = (config.motionSmoothness * 100).roundToInt()
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_motion_smoothness),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$smoothnessPct%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = config.motionSmoothness.coerceIn(0f, 1f),
                onValueChange = { v ->
                    onUpdateSvpConfig { it.copy(motionSmoothness = v.coerceIn(0f, 1f)) }
                },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                modifier = Modifier.testTag("quick_motion_smoothness_slider")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.label_film_shutter_blend),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.subtitle_film_shutter_blend),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = config.filmShutterBlend,
                onCheckedChange = { checked ->
                    onUpdateSvpConfig { it.copy(filmShutterBlend = checked) }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.testTag("quick_film_shutter_switch")
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.label_artifact_masking).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ArtifactMasking.entries.forEach { mask ->
                    FilterChip(
                        selected = config.artifactMasking == mask,
                        onClick = { onUpdateSvpConfig { it.copy(artifactMasking = mask) } },
                        label = { Text(mask.label) },
                        colors = chipColors
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.label_vector_grid).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MotionVectorGrid.entries.forEach { grid ->
                    FilterChip(
                        selected = config.vectorGrid == grid,
                        onClick = { onUpdateSvpConfig { it.copy(vectorGrid = grid) } },
                        label = { Text(grid.label) },
                        colors = chipColors
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Lightweight In-Shader Picture Tuning (zero extra render pass)
        val pt = config.pictureTuning
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Picture",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.picture_tuning_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (!pt.isNeutral) {
                    TextButton(
                        onClick = onResetPictureTuning,
                        modifier = Modifier.testTag("reset_picture_tuning_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.action_reset))
                    }
                }
            }

            PictureTuningSliderRow(
                label = stringResource(R.string.label_picture_contrast),
                valueText = String.format(Locale.US, "%.2f×", pt.contrast),
                value = pt.contrast,
                valueRange = 0.70f..1.40f,
                onValueChange = { v -> onUpdatePictureTuning { it.copy(contrast = v) } },
                tag = "picture_contrast_slider"
            )
            PictureTuningSliderRow(
                label = stringResource(R.string.label_picture_saturation),
                valueText = "${(pt.saturation * 100f).roundToInt()}%",
                value = pt.saturation,
                valueRange = 0.0f..1.60f,
                onValueChange = { v -> onUpdatePictureTuning { it.copy(saturation = v) } },
                tag = "picture_saturation_slider"
            )
            PictureTuningSliderRow(
                label = stringResource(R.string.label_picture_warmth),
                valueText = when {
                    pt.warmth > 0.03f -> "+${(pt.warmth * 100f).roundToInt()} Warm"
                    pt.warmth < -0.03f -> "${(pt.warmth * 100f).roundToInt()} Cool"
                    else -> "Neutral"
                },
                value = pt.warmth,
                valueRange = -1.0f..1.0f,
                onValueChange = { v -> onUpdatePictureTuning { it.copy(warmth = v) } },
                tag = "picture_warmth_slider"
            )
            PictureTuningSliderRow(
                label = stringResource(R.string.label_picture_sharpness),
                valueText = "${(pt.sharpness * 100f).roundToInt()}%",
                value = pt.sharpness,
                valueRange = 0.0f..1.0f,
                onValueChange = { v -> onUpdatePictureTuning { it.copy(sharpness = v) } },
                tag = "picture_sharpness_slider"
            )
        }
    }
}

@Composable
private fun PictureTuningSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    tag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
