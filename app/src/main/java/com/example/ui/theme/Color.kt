package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// FlowSync palette: Ink surfaces, Cloud text, and a single calm accent.
//
// Deliberately not neon. One soft blue carries every primary action, active
// state and focus ring; status colors are muted so they read as information
// rather than decoration. Clarity over color.

/** The one accent. */
val Accent = Color(0xFF8AA4F0)
val AccentDim = Color(0xFF27314A)

/** Muted status tones, used sparingly (a dot, an error line). */
val Positive = Color(0xFF7FB894)
val Negative = Color(0xFFD98B8B)

/** Surfaces, dark-first. */
val Ink = Color(0xFF0B0D12)
val InkSurface = Color(0xFF12141A)
val InkSurfaceVariant = Color(0xFF1A1D26)
val InkOutline = Color(0xFF2A2E3A)

/** Text on the dark surfaces. */
val CloudWhite = Color(0xFFE6E9F0)
val CloudMuted = Color(0xFF9AA0AE)
val CloudFaint = Color(0xFF5F6675)

/**
 * Player stage tokens.
 *
 * Playback is always dark regardless of the app theme: these sit over live
 * video, so they are fixed translucent inks rather than scheme colors.
 */
val StageInk = Ink
val StageOverlayGlass = Color(0xC4121418)
val StageOverlayPill = Color(0xCC181A1F)
val StageInkText = CloudWhite
val StageMutedText = Color(0xFFB7B6B0)
val StageAccent = Accent
val StageGood = Positive

/** The light counterpart of the palette, for the explicit light theme. */
val DayCanvas = Color(0xFFF4F5F8)
val DaySurface = Color(0xFFFFFFFF)
val DaySurfaceVariant = Color(0xFFE9EBF0)
val DayOutline = Color(0xFFD8DCE4)
val DayText = Color(0xFF14161C)
val DayTextMuted = Color(0xFF5A6172)
val AccentDeep = Color(0xFF4C67B8)