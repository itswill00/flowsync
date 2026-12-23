// The whole screen leans on FlowRow for its chip groups, so opt in once at the
// file level instead of repeating the marker on every card composable.
@file:OptIn(ExperimentalLayoutApi::class)

package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import androidx.core.content.pm.PackageInfoCompat
import com.example.data.AppThemeMode
import com.example.data.ArtifactMasking
import com.example.data.BenchmarkGridResult
import com.example.data.BenchmarkSummary
import com.example.data.ComputeBackend
import com.example.data.GpuCapabilities
import com.example.data.MotionVectorGrid
import com.example.data.SvpConfig
import com.example.data.SvpProfile
import com.example.data.TargetFpsMode
import com.example.ui.components.Chip
import com.example.ui.components.GhostButton
import com.example.ui.components.Pressable
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.Accent
import com.example.ui.theme.SmoothCornerShape
import java.util.Locale
import kotlin.math.roundToInt

/**
 * The Engine studio: one quiet scroll of flat cards. Each card owns a single
 * topic, so the controls read as a short list of decisions instead of a
 * dashboard of tiles. Spacing, surfaces and type all come from the shared design
 * system so the screen stays consistent with the rest of the app.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EngineLabScreen(
    config: SvpConfig,
    capabilities: GpuCapabilities,
    themeMode: AppThemeMode,
    isBenchmarkRunning: Boolean,
    benchmarkProgressLabel: String,
    benchmarkProgress: Float,
    benchmarkSummary: BenchmarkSummary?,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onUpdateConfig: ((SvpConfig) -> SvpConfig) -> Unit,
    onRunBenchmark: () -> Unit,
    onApplyBenchmarkRecommendation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 96.dp),
            // One 14 dp rhythm between every card keeps the scroll even.
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Masthead() }

            item { HardwareCard(capabilities = capabilities) }

            item {
                PerformanceTestCard(
                    isRunning = isBenchmarkRunning,
                    progressLabel = benchmarkProgressLabel,
                    progress = benchmarkProgress,
                    summary = benchmarkSummary,
                    onRunBenchmark = onRunBenchmark,
                    onApplyRecommendation = onApplyBenchmarkRecommendation
                )
            }

            item {
                ComputeCard(
                    config = config,
                    capabilities = capabilities,
                    onUpdateConfig = onUpdateConfig
                )
            }

            item { MotionCard(config = config, onUpdateConfig = onUpdateConfig) }

            item { PrecisionCard(config = config, onUpdateConfig = onUpdateConfig) }

            item { OverlaysCard(config = config, onUpdateConfig = onUpdateConfig) }

            item { PlaybackCard(config = config, onUpdateConfig = onUpdateConfig) }

            item { ThemeCard(themeMode = themeMode, onSetThemeMode = onSetThemeMode) }

            // One quiet way back to the defaults, without clearing the subtitle style.
            item {
                GhostButton(
                    text = stringResource(R.string.engine_reset),
                    onClick = {
                        val defaults = SvpConfig()
                        onUpdateConfig { defaults.copy(subtitleStyle = it.subtitleStyle) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reset_engine_defaults_button")
                )
            }

            item { VersionFooter() }
        }
    }
}

/** Shows which build is installed, so a test APK is easy to confirm. */
@Composable
private fun VersionFooter() {
    val context = LocalContext.current
    val label = remember(context) {
        runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            "FlowSync ${info.versionName} (${PackageInfoCompat.getLongVersionCode(info)})"
        }.getOrNull().orEmpty()
    }
    if (label.isNotBlank()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
        )
    }
}

/** A plain opening line so the screen starts on content, not chrome. */
@Composable
private fun Masthead() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.engine_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.engine_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Detected machine identity shown as a compact row of stat cells. */
@Composable
private fun HardwareCard(capabilities: GpuCapabilities) {
    val pipeline = when {
        capabilities.supportsFp16Flow -> "GLES3 FP16"
        capabilities.supportsGles3 -> "GLES 3.0"
        else -> "GLES 2.0"
    }

    LabCard(title = stringResource(R.string.engine_hardware), subtitle = capabilities.glRenderer) {
        Row(modifier = Modifier.fillMaxWidth()) {
            StatCell(label = stringResource(R.string.engine_cores), value = "${capabilities.cpuCores}×", modifier = Modifier.weight(1f))
            StatCell(label = stringResource(R.string.engine_panel), value = "${capabilities.maxDisplayHz.toInt()} Hz", modifier = Modifier.weight(1f))
            StatCell(label = stringResource(R.string.engine_pipeline), value = pipeline, modifier = Modifier.weight(1f))
        }
        Text(
            text = capabilities.optimizationNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

/** On-device GPU benchmark and its suggested preset. */
@Composable
private fun PerformanceTestCard(
    isRunning: Boolean,
    progressLabel: String,
    progress: Float,
    summary: BenchmarkSummary?,
    onRunBenchmark: () -> Unit,
    onApplyRecommendation: () -> Unit
) {
    LabCard(
        title = stringResource(R.string.benchmark_title),
        subtitle = stringResource(R.string.benchmark_subtitle)
    ) {
        if (isRunning) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = progressLabel.ifBlank { stringResource(R.string.benchmark_running) },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${(progress * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = Accent
                    )
                }
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }

        if (summary != null && !isRunning) {
            BenchmarkSummaryBlock(summary = summary)
        }

        // The run action is the card's primary intent, so it always takes the
        // full width. The suggested preset sits under it: the label is long and
        // full width is what keeps it on a single line without clipping.
        PrimaryButton(
            text = when {
                isRunning -> stringResource(R.string.benchmark_running)
                summary != null -> stringResource(R.string.benchmark_rerun)
                else -> stringResource(R.string.benchmark_run)
            },
            onClick = onRunBenchmark,
            busy = isRunning,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("run_gpu_benchmark_button")
        )

        if (summary != null && !isRunning) {
            GhostButton(
                text = stringResource(R.string.benchmark_apply),
                onClick = onApplyRecommendation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("apply_benchmark_preset_button")
            )
        }
    }
}

@Composable
private fun BenchmarkSummaryBlock(summary: BenchmarkSummary) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = SmoothCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${summary.backendUsed.shortLabel} · ${summary.deviceLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${summary.displayHz.roundToInt()} Hz target",
                    style = MaterialTheme.typography.labelSmall,
                    color = Accent
                )
            }

            summary.gridResults.forEach { result ->
                BenchmarkGridRow(
                    result = result,
                    recommendedGrid = summary.recommendedGrid,
                    displayHz = summary.displayHz
                )
            }

            Text(
                text = summary.verdictNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun BenchmarkGridRow(
    result: BenchmarkGridResult,
    recommendedGrid: MotionVectorGrid,
    displayHz: Float
) {
    val isRecommended = result.grid == recommendedGrid
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SmoothCornerShape(10.dp))
            .background(
                if (isRecommended) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isRecommended) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = result.grid.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isRecommended) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = String.format(Locale.US, "%.1f ms/f", result.avgFrameTimeMs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                color = when {
                    result.sustainsDisplayHz -> Accent.copy(alpha = 0.16f)
                    result.sustains60Fps -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surfaceContainerHighest
                },
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = when {
                        result.sustainsDisplayHz -> "${displayHz.roundToInt()} Hz OK"
                        result.sustains60Fps -> "60 FPS OK"
                        else -> "${result.estimatedMaxFps.roundToInt()} FPS"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        result.sustainsDisplayHz -> Accent
                        result.sustains60Fps -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

/** Which interpolation pipeline runs and how many CPU workers it may use. */
@Composable
private fun ComputeCard(
    config: SvpConfig,
    capabilities: GpuCapabilities,
    onUpdateConfig: ((SvpConfig) -> SvpConfig) -> Unit
) {
    LabCard(
        title = stringResource(R.string.label_compute_backend),
        subtitle = stringResource(R.string.engine_subtitle_compute)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ComputeBackend.entries.forEach { backend ->
                SelectPill(
                    label = backend.label,
                    selected = config.computeBackend == backend,
                    onClick = { onUpdateConfig { it.copy(computeBackend = backend) } },
                    tag = "backend_${backend.name.lowercase()}"
                )
            }
        }
        Text(
            text = config.computeBackend.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        SliderRow(
            label = stringResource(R.string.engine_cpu_threads),
            valueText = "${config.cpuThreads} / ${capabilities.cpuCores} cores",
            value = config.cpuThreads.toFloat(),
            onValueChange = { value ->
                onUpdateConfig { it.copy(cpuThreads = value.roundToInt().coerceAtLeast(1)) }
            },
            valueRange = 1f..capabilities.cpuCores.coerceAtLeast(2).toFloat(),
            steps = (capabilities.cpuCores - 2).coerceAtLeast(0),
            tag = "cpu_threads_slider"
        )
    }
}

/** Motion profile, target cadence, smoothness and the film-shutter look. */
@Composable
private fun MotionCard(
    config: SvpConfig,
    onUpdateConfig: ((SvpConfig) -> SvpConfig) -> Unit
) {
    LabCard(
        title = stringResource(R.string.label_interpolation_profile),
        subtitle = stringResource(R.string.engine_subtitle_motion)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SvpProfile.entries.forEach { profile ->
                SelectPill(
                    label = profile.label,
                    selected = config.svpProfile == profile,
                    onClick = {
                        // Picking a profile also applies its tuned defaults, so the
                        // sliders below immediately reflect the chosen preset.
                        onUpdateConfig {
                            it.copy(
                                svpProfile = profile,
                                artifactMasking = profile.defaultMasking,
                                vectorGrid = profile.defaultGrid,
                                motionSmoothness = profile.defaultSmoothness,
                                filmShutterBlend = profile.defaultFilmShutterBlend
                            )
                        }
                    },
                    tag = "svp_profile_${profile.name.lowercase()}"
                )
            }
        }
        Text(
            text = config.svpProfile.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        SubLabel(text = stringResource(R.string.label_target_fps))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TargetFpsMode.entries.forEach { mode ->
                SelectPill(
                    label = mode.label,
                    selected = config.targetFpsMode == mode,
                    onClick = { onUpdateConfig { it.copy(targetFpsMode = mode) } },
                    tag = "target_fps_${mode.name.lowercase()}"
                )
            }
        }

        val smoothnessPct = (config.motionSmoothness * 100).roundToInt()
        val smoothnessHint = when {
            smoothnessPct <= 15 -> "Natural"
            smoothnessPct <= 85 -> "Cinema"
            else -> "Max"
        }
        SliderRow(
            label = stringResource(R.string.label_motion_smoothness),
            valueText = "$smoothnessPct% · $smoothnessHint",
            value = config.motionSmoothness.coerceIn(0f, 1f),
            onValueChange = { value ->
                onUpdateConfig { it.copy(motionSmoothness = value.coerceIn(0f, 1f)) }
            },
            valueRange = 0f..1f,
            tag = "motion_smoothness_slider",
            hint = "Lower to keep a natural film look."
        )

        ToggleRow(
            title = stringResource(R.string.label_film_shutter_blend),
            subtitle = stringResource(R.string.subtitle_film_shutter_blend),
            checked = config.filmShutterBlend,
            onCheckedChange = { checked -> onUpdateConfig { it.copy(filmShutterBlend = checked) } },
            tag = "toggle_film_shutter_blend"
        )
    }
}

/** Optical flow precision: search grid, masking and scene-cut sensitivity. */
@Composable
private fun PrecisionCard(
    config: SvpConfig,
    onUpdateConfig: ((SvpConfig) -> SvpConfig) -> Unit
) {
    LabCard(
        title = stringResource(R.string.engine_precision),
        subtitle = stringResource(R.string.engine_subtitle_precision)
    ) {
        SubLabel(text = stringResource(R.string.label_vector_grid))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MotionVectorGrid.entries.forEach { grid ->
                SelectPill(
                    label = grid.label,
                    selected = config.vectorGrid == grid,
                    onClick = { onUpdateConfig { it.copy(vectorGrid = grid) } },
                    tag = "grid_${grid.name.lowercase()}"
                )
            }
        }

        SubLabel(text = stringResource(R.string.label_artifact_masking))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ArtifactMasking.entries.forEach { masking ->
                SelectPill(
                    label = masking.label,
                    selected = config.artifactMasking == masking,
                    onClick = { onUpdateConfig { it.copy(artifactMasking = masking) } },
                    tag = "mask_${masking.name.lowercase()}"
                )
            }
        }

        SliderRow(
            label = stringResource(R.string.label_scene_sensitivity),
            valueText = "${(config.sceneChangeThreshold * 100).roundToInt()}%",
            value = config.sceneChangeThreshold,
            onValueChange = { value -> onUpdateConfig { it.copy(sceneChangeThreshold = value) } },
            valueRange = 0.12f..0.60f,
            tag = "scene_threshold_slider"
        )
    }
}

/** Diagnostic layers drawn over the live video. */
@Composable
private fun OverlaysCard(
    config: SvpConfig,
    onUpdateConfig: ((SvpConfig) -> SvpConfig) -> Unit
) {
    LabCard(
        title = stringResource(R.string.engine_overlays),
        subtitle = stringResource(R.string.engine_subtitle_overlays)
    ) {
        ToggleRow(
            title = stringResource(R.string.label_split_compare),
            subtitle = stringResource(R.string.engine_toggle_split_subtitle),
            checked = config.splitScreenCompare,
            onCheckedChange = { checked -> onUpdateConfig { it.copy(splitScreenCompare = checked) } },
            tag = "toggle_split_compare"
        )
        ToggleRow(
            title = stringResource(R.string.label_vector_overlay),
            subtitle = stringResource(R.string.engine_toggle_vectors_subtitle),
            checked = config.showMotionVectors,
            onCheckedChange = { checked -> onUpdateConfig { it.copy(showMotionVectors = checked) } },
            tag = "toggle_vector_overlay"
        )
        ToggleRow(
            title = stringResource(R.string.label_telemetry_hud),
            subtitle = stringResource(R.string.engine_toggle_stats_subtitle),
            checked = config.showTelemetryHud,
            onCheckedChange = { checked -> onUpdateConfig { it.copy(showTelemetryHud = checked) } },
            tag = "toggle_telemetry_hud"
        )
    }
}

/** Audio and queue behavior outside the player. */
@Composable
private fun PlaybackCard(
    config: SvpConfig,
    onUpdateConfig: ((SvpConfig) -> SvpConfig) -> Unit
) {
    LabCard(
        title = stringResource(R.string.engine_playback),
        subtitle = stringResource(R.string.engine_subtitle_playback)
    ) {
        ToggleRow(
            title = stringResource(R.string.label_background_audio),
            subtitle = stringResource(R.string.subtitle_background_audio),
            checked = config.backgroundAudioEnabled,
            onCheckedChange = { checked -> onUpdateConfig { it.copy(backgroundAudioEnabled = checked) } },
            tag = "toggle_background_audio"
        )
        ToggleRow(
            title = stringResource(R.string.label_auto_play_queue),
            subtitle = stringResource(R.string.subtitle_auto_play_queue),
            checked = config.autoPlayQueue,
            onCheckedChange = { checked -> onUpdateConfig { it.copy(autoPlayQueue = checked) } },
            tag = "toggle_auto_play_queue"
        )
    }
}

/** Appearance: follow the system, or pin light or dark. */
@Composable
private fun ThemeCard(
    themeMode: AppThemeMode,
    onSetThemeMode: (AppThemeMode) -> Unit
) {
    LabCard(
        title = stringResource(R.string.label_appearance),
        subtitle = stringResource(R.string.engine_subtitle_theme)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppThemeMode.entries.forEach { mode ->
                SelectPill(
                    label = mode.label,
                    selected = themeMode == mode,
                    onClick = { onSetThemeMode(mode) },
                    tag = "theme_mode_${mode.name.lowercase()}"
                )
            }
        }
    }
}

/**
 * One flat card: a short sentence-case title with an optional muted line above a
 * single [Surface] on the surface container color. No borders and one 20 dp
 * squircle corner keep every group in the same visual language.
 */
@Composable
private fun LabCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            SectionHeader(title = title)
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Surface(
            shape = SmoothCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

/** A quiet in-card label that introduces the choice directly under it. */
@Composable
private fun SubLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
    )
}

/**
 * A title and value on one line with the slider beneath, so a slider row stays
 * as short as a switch row.
 */
@Composable
private fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    tag: String,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    hint: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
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
                color = Accent
            )
        }
        if (hint != null) {
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = cleanSliderColors(),
            modifier = Modifier.testTag(tag)
        )
    }
}

/** A switch row: label and one-line explanation on the left, toggle on the right. */
@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}

/**
 * A selectable chip wrapped in [Pressable] so the whole pill is the tap target
 * (the base [Chip] is presentational). Keeps the tactile press scale and the
 * caller's testTag on the clickable node.
 */
@Composable
private fun SelectPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Pressable(
        onClick = onClick,
        modifier = Modifier.testTag(tag)
    ) {
        Chip(text = label, selected = selected)
    }
}

@Composable
private fun cleanSliderColors() = SliderDefaults.colors(
    thumbColor = Accent,
    activeTrackColor = Accent,
    inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
)
