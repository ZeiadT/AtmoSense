package iti.mad.atomsense.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import iti.mad.atomsense.R

/**
 * AtomSense Typography System
 *
 * Primary: Manrope — Geometric, clean, exceptional legibility at all sizes.
 * Monospace: JetBrains Mono — Fixed-width for odometer/temperature digit rolls.
 *
 * Uses Downloadable Google Fonts to reduce APK size. Fonts are fetched
 * on first use and cached by the Google Play Services font provider.
 *
 * Fallback: If GMS fonts are unavailable (rare edge case on degoogled ROMs),
 * the system default sans-serif / monospace will be used gracefully because
 * FontFamily() will resolve to its platform default.
 */

// ── Google Fonts Provider ──────────────────────────────────────────────
val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

// ── Font Family Definitions ────────────────────────────────────────────

val ManropeFamily = FontFamily(
    Font(
        googleFont = GoogleFont("Manrope"),
        fontProvider = provider,
        weight = FontWeight.Light
    ),
    Font(
        googleFont = GoogleFont("Manrope"),
        fontProvider = provider,
        weight = FontWeight.Normal
    ),
    Font(
        googleFont = GoogleFont("Manrope"),
        fontProvider = provider,
        weight = FontWeight.Medium
    ),
    Font(
        googleFont = GoogleFont("Manrope"),
        fontProvider = provider,
        weight = FontWeight.SemiBold
    ),
    Font(
        googleFont = GoogleFont("Manrope"),
        fontProvider = provider,
        weight = FontWeight.Bold
    ),
    Font(
        googleFont = GoogleFont("Manrope"),
        fontProvider = provider,
        weight = FontWeight.ExtraBold
    )
)

val OdometerMonoFamily = FontFamily(
    Font(
        googleFont = GoogleFont("JetBrains Mono"),
        fontProvider = provider,
        weight = FontWeight.Normal
    ),
    Font(
        googleFont = GoogleFont("JetBrains Mono"),
        fontProvider = provider,
        weight = FontWeight.Medium
    ),
    Font(
        googleFont = GoogleFont("JetBrains Mono"),
        fontProvider = provider,
        weight = FontWeight.SemiBold
    ),
    Font(
        googleFont = GoogleFont("JetBrains Mono"),
        fontProvider = provider,
        weight = FontWeight.Bold
    )
)

// ── Shared Alignment Configuration ────────────────────────────────────
// Trim and align text to remove vertical whitespace for pixel-perfect layouts
private val TrimmedLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both
)

// ── Material 3 Typography Scale ───────────────────────────────────────
// Every slot in the M3 type scale is explicitly defined.
// displayMedium is reserved for the Odometer digit roller.

val AtomSenseTypography = Typography(

    // ─── Display ───────────────────────────────────────────────────
    // Used for: Hero temperature reading on the main weather screen
    displayLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp,
        lineHeightStyle = TrimmedLineHeight
    ),
    // Used for: Odometer rolling temperature digits (MONOSPACED)
    // Monospace guarantees no horizontal jitter during digit transitions
    // e.g., "1" occupies the same width as "8"
    displayMedium = TextStyle(
        fontFamily = OdometerMonoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp,
        lineHeightStyle = TrimmedLineHeight
    ),
    // Used for: Secondary large readings (humidity %, wind speed)
    displaySmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp,
        lineHeightStyle = TrimmedLineHeight
    ),

    // ─── Headline ──────────────────────────────────────────────────
    // Used for: Screen titles ("5-Day Forecast", "Saved Locations")
    headlineLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    // Used for: Section headers within a screen
    headlineMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    // Used for: Card titles, dialog headers
    headlineSmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),

    // ─── Title ─────────────────────────────────────────────────────
    // Used for: Top app bar title
    titleLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    // Used for: List item primary text, forecast card day label
    titleMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    // Used for: Tabs, small card headers
    titleSmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),

    // ─── Body ──────────────────────────────────────────────────────
    // Used for: Primary readable content, descriptions
    bodyLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    // Used for: Secondary text, supporting details
    bodyMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    // Used for: Captions, timestamps, subtle metadata
    bodySmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),

    // ─── Label ─────────────────────────────────────────────────────
    // Used for: Prominent button text, chip labels
    labelLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    // Used for: Secondary button text, toggle labels
    labelMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    // Used for: Widget small text, badge counts, fine print
    labelSmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)