package com.example.ui

import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppThemeMode
import com.example.data.GpuCapabilities
import com.example.data.InterpolationTelemetry
import com.example.data.MediaTrackOption
import com.example.data.OnlineMediaMatch
import com.example.data.OnlineSubtitleResult
import com.example.data.PictureTuningConfig
import com.example.data.QualityOption
import com.example.data.QueueMediaItem
import com.example.data.ResolvedMedia
import com.example.data.SubtitleStyleConfig
import com.example.data.SvpConfig
import com.example.data.VideoScaleMode
import com.example.ui.components.AppGlassNav
import com.example.ui.components.GlassNavItem
import com.example.ui.components.appBackdrop
import com.example.ui.components.rememberAppBackdrop
import com.example.viewmodel.AppTab
import com.example.viewmodel.FlowSyncUiState

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val NAV_ITEMS = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(AppTab.PLAYER, R.string.nav_player, Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle, "nav_player"),
    NavDestination(AppTab.ENGINE, R.string.nav_engine, Icons.Filled.Tune, Icons.Outlined.Tune, "nav_engine")
)

@Composable
fun FlowSyncApp(
    uiState: FlowSyncUiState,
    displayRefreshRates: List<Float>,
    maxDisplayHz: Float,
    onSelectTab: (AppTab) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onUrlChange: (String) -> Unit,
    onPlayUrl: (String, String?) -> Unit,
    onPickLocalVideo: () -> Unit,
    onPickLocalPlaylist: () -> Unit,
    onDeleteRecent: (String) -> Unit,
    onPlayShowcaseQueue: (Int) -> Unit,
    onEnqueueItem: (QueueMediaItem) -> Unit,
    onPlayNextInQueue: () -> Unit,
    onPlayPreviousInQueue: () -> Unit,
    onPlayQueueIndex: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onClearQueue: () -> Unit,
    onEnterPip: () -> Unit,
    onDismissResumeNotice: () -> Unit,
    onAttachSurface: (Surface) -> Unit,
    onDetachSurface: (Surface?) -> Unit,
    onCapabilitiesDetected: (GpuCapabilities) -> Unit,
    onTelemetryUpdate: (InterpolationTelemetry) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onSelectQuality: (QualityOption) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onToggleFullscreen: (Boolean) -> Unit,
    onSetFullscreenScaleMode: (VideoScaleMode) -> Unit,
    onZoomPanChanged: (Float, Float, Float) -> Unit,
    onResetZoomPan: () -> Unit,
    onSelectAudioTrack: (MediaTrackOption) -> Unit,
    onSelectSubtitleTrack: (MediaTrackOption) -> Unit,
    onDisableSubtitles: () -> Unit,
    onPickSubtitleFile: () -> Unit,
    onSearchOnlineSubtitles: (String) -> Unit,
    onFetchOnlineSubtitlesForMatch: (OnlineMediaMatch, Int, Int) -> Unit,
    onClearOnlineSubtitleMatch: () -> Unit,
    onLoadOnlineSubtitle: (OnlineSubtitleResult, () -> Unit) -> Unit,
    onLoadOnlineSubtitleFromUrl: (String, String, () -> Unit) -> Unit,
    onUpdateSubtitleStyle: ((SubtitleStyleConfig) -> SubtitleStyleConfig) -> Unit,
    onResetSubtitleStyle: () -> Unit,
    onUpdatePictureTuning: ((PictureTuningConfig) -> PictureTuningConfig) -> Unit,
    onResetPictureTuning: () -> Unit,
    onRunHardwareBenchmark: () -> Unit,
    onApplyBenchmarkRecommendation: () -> Unit,
    onUpdateSvpConfig: ((SvpConfig) -> SvpConfig) -> Unit,
    onOpenYouTubeVerify: () -> Unit,
    onDismissYouTubeVerify: () -> Unit,
    onRetryAfterYouTubeVerify: () -> Unit,
    onVerifyCapturedMedia: suspend (ResolvedMedia) -> ResolvedMedia?,
    onPlayCapturedYouTubeMedia: (ResolvedMedia) -> Unit
) {
    // Handle back press on secondary tabs to return cleanly to Home
    BackHandler(enabled = !uiState.isFullscreen && !uiState.isInPictureInPicture && uiState.activeTab != AppTab.HOME) {
        onSelectTab(AppTab.HOME)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val showChrome = !uiState.isFullscreen && !uiState.isInPictureInPicture
        // The nav stays available on every tab, including the player, so the shell
        // never traps the user; it is hidden only in fullscreen and PiP.
        val showNav = showChrome
        // Never wrap the live video surface in a graphics layer, so the player nav
        // uses the solid fallback instead of sampling a backdrop.
        val sampleBackdrop = showNav && uiState.activeTab != AppTab.PLAYER

        val navHomeLabel = stringResource(R.string.nav_home)
        val navPlayerLabel = stringResource(R.string.nav_player)
        val navEngineLabel = stringResource(R.string.nav_engine)
        val navItems = remember(navHomeLabel, navPlayerLabel, navEngineLabel) {
            NAV_ITEMS.map { item ->
                GlassNavItem(
                    label = when (item.tab) {
                        AppTab.HOME -> navHomeLabel
                        AppTab.PLAYER -> navPlayerLabel
                        AppTab.ENGINE -> navEngineLabel
                    },
                    icon = item.unselectedIcon,
                    selectedIcon = item.selectedIcon,
                    tag = item.tag
                )
            }
        }
        val onNavSelect: (Int) -> Unit = remember(onSelectTab) {
            { index -> onSelectTab(NAV_ITEMS[index].tab) }
        }
        val activeIndex = NAV_ITEMS.indexOfFirst { it.tab == uiState.activeTab }.coerceAtLeast(0)
        val navBackdrop = rememberAppBackdrop()

        // Single unified Scaffold keeps ActiveTabContent (and SvpPlayerSurface / GLSurfaceView)
        // in the exact same composition slot across portrait, landscape, fullscreen, and PiP transitions,
        // preventing MediaCodecVideoRenderer surface tear-down crashes (ERROR_CODE_DECODING_FAILED).
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = if (uiState.isFullscreen || uiState.isInPictureInPicture || uiState.activeTab == AppTab.PLAYER) {
                WindowInsets(0, 0, 0, 0)
            } else {
                WindowInsets.safeDrawing
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        // The page background is painted after the backdrop recorder so
                        // the glass samples it; otherwise the layer is transparent and
                        // the pill only tints the sharp text behind it.
                        .then(if (sampleBackdrop) Modifier.appBackdrop(navBackdrop) else Modifier)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    // One stable content slot: the keyed subtree survives fullscreen
                    // and orientation changes without recreating GLSurfaceView. The new
                    // screen gives itself a short fade-in, so only one screen is
                    // composed at a time (no cross-composition cost at the switch).
                    val contentAlpha = remember(uiState.activeTab) { Animatable(0f) }
                    LaunchedEffect(uiState.activeTab) {
                        contentAlpha.animateTo(1f, animationSpec = tween(160))
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer { alpha = contentAlpha.value }
                    ) {
                        key("flowsync_primary_content_slot") {
                            Box(modifier = Modifier.fillMaxSize()) {
                                ActiveTabContent(
                                    tab = uiState.activeTab,
                                uiState = uiState,
                                displayRefreshRates = displayRefreshRates,
                                maxDisplayHz = maxDisplayHz,
                                onSelectTab = onSelectTab,
                                onSetThemeMode = onSetThemeMode,
                                onUrlChange = onUrlChange,
                                onPlayUrl = onPlayUrl,
                                onPickLocalVideo = onPickLocalVideo,
                                onPickLocalPlaylist = onPickLocalPlaylist,
                                onDeleteRecent = onDeleteRecent,
                                onPlayShowcaseQueue = onPlayShowcaseQueue,
                                onEnqueueItem = onEnqueueItem,
                                onPlayNextInQueue = onPlayNextInQueue,
                                onPlayPreviousInQueue = onPlayPreviousInQueue,
                                onPlayQueueIndex = onPlayQueueIndex,
                                onRemoveFromQueue = onRemoveFromQueue,
                                onClearQueue = onClearQueue,
                                onEnterPip = onEnterPip,
                                onDismissResumeNotice = onDismissResumeNotice,
                                onAttachSurface = onAttachSurface,
                                onDetachSurface = onDetachSurface,
                                onCapabilitiesDetected = onCapabilitiesDetected,
                                onTelemetryUpdate = onTelemetryUpdate,
                                onTogglePlayPause = onTogglePlayPause,
                                onSeekTo = onSeekTo,
                                onSeekBy = onSeekBy,
                                onSelectQuality = onSelectQuality,
                                onSetPlaybackSpeed = onSetPlaybackSpeed,
                                onToggleFullscreen = onToggleFullscreen,
                                onSetFullscreenScaleMode = onSetFullscreenScaleMode,
                                onZoomPanChanged = onZoomPanChanged,
                                onResetZoomPan = onResetZoomPan,
                                onSelectAudioTrack = onSelectAudioTrack,
                                onSelectSubtitleTrack = onSelectSubtitleTrack,
                                onDisableSubtitles = onDisableSubtitles,
                                onPickSubtitleFile = onPickSubtitleFile,
                                onSearchOnlineSubtitles = onSearchOnlineSubtitles,
                                onFetchOnlineSubtitlesForMatch = onFetchOnlineSubtitlesForMatch,
                                onClearOnlineSubtitleMatch = onClearOnlineSubtitleMatch,
                                onLoadOnlineSubtitle = onLoadOnlineSubtitle,
                                onLoadOnlineSubtitleFromUrl = onLoadOnlineSubtitleFromUrl,
                                onUpdateSubtitleStyle = onUpdateSubtitleStyle,
                                onResetSubtitleStyle = onResetSubtitleStyle,
                                onUpdatePictureTuning = onUpdatePictureTuning,
                                onResetPictureTuning = onResetPictureTuning,
                                onRunHardwareBenchmark = onRunHardwareBenchmark,
                                onApplyBenchmarkRecommendation = onApplyBenchmarkRecommendation,
                                onUpdateSvpConfig = onUpdateSvpConfig,
                                onOpenYouTubeVerify = {
                                    if (uiState.isFullscreen) onToggleFullscreen(false)
                                    onOpenYouTubeVerify()
                                }
                            )
                        }
                    }
                }
            }
        }
        }

        // The nav lives outside the Scaffold, as a direct sibling of the page
        // content, so it is drawn above everything on every tab (including the
        // player's video surface) and can never be clipped by the content area.
        // It slides away in fullscreen instead of popping out.
        AnimatedVisibility(
            visible = showNav,
            enter = slideInVertically(animationSpec = tween(260)) { it } + fadeIn(tween(200)),
            exit = slideOutVertically(animationSpec = tween(200)) { it } + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            AppGlassNav(
                items = navItems,
                activeIndex = activeIndex,
                onSelect = onNavSelect,
                backdrop = if (sampleBackdrop) navBackdrop else null,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (uiState.showYouTubeVerifyDialog) {
            YouTubeSignInDialog(
                videoId = uiState.pendingYouTubeVideoId,
                originalUrl = uiState.pendingYouTubeUrl,
                onDismiss = onDismissYouTubeVerify,
                onCookiesSavedRetry = onRetryAfterYouTubeVerify,
                onVerifyCandidate = onVerifyCapturedMedia,
                onStreamCaptured = onPlayCapturedYouTubeMedia
            )
        }
    }
}

@Composable
private fun ActiveTabContent(
    tab: AppTab,
    uiState: FlowSyncUiState,
    displayRefreshRates: List<Float>,
    maxDisplayHz: Float,
    onSelectTab: (AppTab) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onUrlChange: (String) -> Unit,
    onPlayUrl: (String, String?) -> Unit,
    onPickLocalVideo: () -> Unit,
    onPickLocalPlaylist: () -> Unit,
    onDeleteRecent: (String) -> Unit,
    onPlayShowcaseQueue: (Int) -> Unit,
    onEnqueueItem: (QueueMediaItem) -> Unit,
    onPlayNextInQueue: () -> Unit,
    onPlayPreviousInQueue: () -> Unit,
    onPlayQueueIndex: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onClearQueue: () -> Unit,
    onEnterPip: () -> Unit,
    onDismissResumeNotice: () -> Unit,
    onAttachSurface: (Surface) -> Unit,
    onDetachSurface: (Surface?) -> Unit,
    onCapabilitiesDetected: (GpuCapabilities) -> Unit,
    onTelemetryUpdate: (InterpolationTelemetry) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onSelectQuality: (QualityOption) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onToggleFullscreen: (Boolean) -> Unit,
    onSetFullscreenScaleMode: (VideoScaleMode) -> Unit,
    onZoomPanChanged: (Float, Float, Float) -> Unit,
    onResetZoomPan: () -> Unit,
    onSelectAudioTrack: (MediaTrackOption) -> Unit,
    onSelectSubtitleTrack: (MediaTrackOption) -> Unit,
    onDisableSubtitles: () -> Unit,
    onPickSubtitleFile: () -> Unit,
    onSearchOnlineSubtitles: (String) -> Unit,
    onFetchOnlineSubtitlesForMatch: (OnlineMediaMatch, Int, Int) -> Unit,
    onClearOnlineSubtitleMatch: () -> Unit,
    onLoadOnlineSubtitle: (OnlineSubtitleResult, () -> Unit) -> Unit,
    onLoadOnlineSubtitleFromUrl: (String, String, () -> Unit) -> Unit,
    onUpdateSubtitleStyle: ((SubtitleStyleConfig) -> SubtitleStyleConfig) -> Unit,
    onResetSubtitleStyle: () -> Unit,
    onUpdatePictureTuning: ((PictureTuningConfig) -> PictureTuningConfig) -> Unit,
    onResetPictureTuning: () -> Unit,
    onRunHardwareBenchmark: () -> Unit,
    onApplyBenchmarkRecommendation: () -> Unit,
    onUpdateSvpConfig: ((SvpConfig) -> SvpConfig) -> Unit,
    onOpenYouTubeVerify: () -> Unit
) {
    when (tab) {
        AppTab.HOME -> HomeScreen(
            uiState = uiState,
            onUrlChange = onUrlChange,
            onPlayUrl = onPlayUrl,
            onPickLocalVideo = onPickLocalVideo,
            onPickLocalPlaylist = onPickLocalPlaylist,
            onDeleteRecent = onDeleteRecent,
            onPlayShowcaseQueue = onPlayShowcaseQueue,
            onEnqueueItem = onEnqueueItem,
            onOpenEngineLab = { onSelectTab(AppTab.ENGINE) },
            onCycleThemeMode = { onSetThemeMode(uiState.themeMode.next()) }
        )
        AppTab.PLAYER -> PlayerScreen(
            uiState = uiState,
            displayRefreshRates = displayRefreshRates,
            maxDisplayHz = maxDisplayHz,
            onBack = {
                if (uiState.isFullscreen) onToggleFullscreen(false) else onSelectTab(AppTab.HOME)
            },
            onAttachSurface = onAttachSurface,
            onDetachSurface = onDetachSurface,
            onCapabilitiesDetected = onCapabilitiesDetected,
            onTelemetryUpdate = onTelemetryUpdate,
            onTogglePlayPause = onTogglePlayPause,
            onSeekTo = onSeekTo,
            onSeekBy = onSeekBy,
            onPlayNextInQueue = onPlayNextInQueue,
            onPlayPreviousInQueue = onPlayPreviousInQueue,
            onPlayQueueIndex = onPlayQueueIndex,
            onRemoveFromQueue = onRemoveFromQueue,
            onClearQueue = onClearQueue,
            onPickLocalPlaylist = onPickLocalPlaylist,
            onPlayShowcaseQueue = { onPlayShowcaseQueue(0) },
            onEnterPip = onEnterPip,
            onDismissResumeNotice = onDismissResumeNotice,
            onSelectQuality = onSelectQuality,
            onSetPlaybackSpeed = onSetPlaybackSpeed,
            onToggleFullscreen = onToggleFullscreen,
            onSetFullscreenScaleMode = onSetFullscreenScaleMode,
            onZoomPanChanged = onZoomPanChanged,
            onResetZoomPan = onResetZoomPan,
            onSelectAudioTrack = onSelectAudioTrack,
            onSelectSubtitleTrack = onSelectSubtitleTrack,
            onDisableSubtitles = onDisableSubtitles,
            onPickSubtitleFile = onPickSubtitleFile,
            onSearchOnlineSubtitles = onSearchOnlineSubtitles,
            onFetchOnlineSubtitlesForMatch = onFetchOnlineSubtitlesForMatch,
            onClearOnlineSubtitleMatch = onClearOnlineSubtitleMatch,
            onLoadOnlineSubtitle = onLoadOnlineSubtitle,
            onLoadOnlineSubtitleFromUrl = onLoadOnlineSubtitleFromUrl,
            onUpdateSubtitleStyle = onUpdateSubtitleStyle,
            onResetSubtitleStyle = onResetSubtitleStyle,
            onUpdatePictureTuning = onUpdatePictureTuning,
            onResetPictureTuning = onResetPictureTuning,
            onUpdateSvpConfig = onUpdateSvpConfig,
            onRetryOrOpenHome = {
                if (uiState.isFullscreen) onToggleFullscreen(false)
                onSelectTab(AppTab.HOME)
            },
            onOpenYouTubeVerify = onOpenYouTubeVerify
        )
        AppTab.ENGINE -> EngineLabScreen(
            config = uiState.svpConfig,
            capabilities = uiState.gpuCapabilities,
            themeMode = uiState.themeMode,
            isBenchmarkRunning = uiState.isBenchmarkRunning,
            benchmarkProgressLabel = uiState.benchmarkProgressLabel,
            benchmarkProgress = uiState.benchmarkProgress,
            benchmarkSummary = uiState.benchmarkSummary,
            onSetThemeMode = onSetThemeMode,
            onUpdateConfig = onUpdateSvpConfig,
            onRunBenchmark = onRunHardwareBenchmark,
            onApplyBenchmarkRecommendation = onApplyBenchmarkRecommendation
        )
    }
}
