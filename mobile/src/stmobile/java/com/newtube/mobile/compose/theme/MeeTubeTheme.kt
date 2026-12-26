package com.newtube.mobile.compose.theme

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import com.newtube.mobile.ui.common.Accent
import com.newtube.mobile.ui.common.AppFont
import com.newtube.mobile.ui.common.ThemeMode

/**
 * Extra semantic colors bridged into every Compose screen alongside MaterialTheme.colorScheme.
 */
@Immutable
data class MeeTubeExtendedColors(
    val liveBadge: Color = Color(0xFFFF3B30),
    val shortsAccent: Color = Color(0xFFFF2D55),
    val sponsorSegment: Color = Color(0xFF00C853),
    val progressTrack: Color = Color(0x33FFFFFF),
    val scrimStrong: Color = Color(0xCC000000),
    val scrimSoft: Color = Color(0x66000000),
    val isPureBlack: Boolean = false,
)

val LocalMeeTubeColors = staticCompositionLocalOf { MeeTubeExtendedColors() }

/**
 * Pure Material 3 Expressive theme wrapping all Compose screens in MeeTube.
 *
 * - Uses MaterialExpressiveTheme with MotionScheme.expressive() for snappy, springy motion.
 * - Uses Android 12+ dynamic wallpaper colors when available, with tonal fallback schemes
 *   derived from MeeTube's saved Accent preference.
 * - Respects MeeTube's ThemeMode (System / Light / Dark) and AppFont (all 12 bundled fonts).
 * - Avoids real-time blur dependencies so low-end devices stay locked at 60fps+.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MeeTubeTheme(
    useDynamicColor: Boolean = true,
    pureBlackDark: Boolean = false,
    seedColorOverride: Color? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val darkTheme = rememberDarkMode(context)
    val accentKey = remember { Accent.key(context) }

    val colorScheme = remember(context, darkTheme, useDynamicColor, pureBlackDark, seedColorOverride, accentKey) {
        val base = when {
            seedColorOverride != null -> expressiveSchemeFromSeed(seedColorOverride, darkTheme)
            useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            else -> {
                val idx = Accent.index(context)
                val seedInt = if (idx in Accent.START.indices) Accent.START[idx] else 0xFFFF453A.toInt()
                expressiveSchemeFromSeed(Color(seedInt), darkTheme)
            }
        }
        if (darkTheme && pureBlackDark) {
            base.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF0C0C0F),
                surfaceContainer = Color(0xFF141418),
                surfaceContainerHigh = Color(0xFF1C1C22),
                surfaceContainerHighest = Color(0xFF24242C),
            )
        } else {
            base
        }
    }

    val typography = remember(context) { buildMeeTubeTypography(context) }
    val extended = remember(darkTheme, pureBlackDark) {
        MeeTubeExtendedColors(
            progressTrack = if (darkTheme) Color(0x3DFFFFFF) else Color(0x26000000),
            scrimStrong = Color(0xD9000000),
            scrimSoft = Color(0x66000000),
            isPureBlack = darkTheme && pureBlackDark,
        )
    }

    CompositionLocalProvider(LocalMeeTubeColors provides extended) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = MeeTubeTokens.ExpressiveShapes,
            typography = typography,
            content = content,
        )
    }
}

@Composable
private fun rememberDarkMode(context: Context): Boolean {
    val systemDark = isSystemInDarkTheme()
    return when (ThemeMode.get()) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        else -> {
            val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            if (night == Configuration.UI_MODE_NIGHT_YES) true
            else if (night == Configuration.UI_MODE_NIGHT_NO) false
            else systemDark
        }
    }
}

private fun buildMeeTubeTypography(context: Context): Typography {
    val family = try {
        FontFamily(AppFont.regular(context))
    } catch (_: Throwable) {
        FontFamily.SansSerif
    }
    val mediumFamily = try {
        FontFamily(AppFont.medium(context))
    } catch (_: Throwable) {
        family
    }
    val boldFamily = try {
        FontFamily(AppFont.bold(context))
    } catch (_: Throwable) {
        family
    }

    return Typography(
        displayLarge = TextStyle(fontFamily = boldFamily, fontWeight = FontWeight.Bold, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = (-0.25).sp),
        displayMedium = TextStyle(fontFamily = boldFamily, fontWeight = FontWeight.Bold, fontSize = 45.sp, lineHeight = 52.sp),
        displaySmall = TextStyle(fontFamily = boldFamily, fontWeight = FontWeight.SemiBold, fontSize = 36.sp, lineHeight = 44.sp),
        headlineLarge = TextStyle(fontFamily = boldFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.2).sp),
        headlineMedium = TextStyle(fontFamily = boldFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.2).sp),
        headlineSmall = TextStyle(fontFamily = mediumFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
        titleLarge = TextStyle(fontFamily = boldFamily, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
        titleMedium = TextStyle(fontFamily = mediumFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = 0.1.sp),
        titleSmall = TextStyle(fontFamily = mediumFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
        bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp),
        bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
        labelLarge = TextStyle(fontFamily = mediumFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
        labelMedium = TextStyle(fontFamily = mediumFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.2.sp),
        labelSmall = TextStyle(fontFamily = mediumFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.3.sp),
    )
}

/**
 * Generates a cohesive tonal Material 3 ColorScheme from any seed color (used on Android < 12,
 * when dynamic color is disabled, or in Now Playing for album-art theming).
 */
fun expressiveSchemeFromSeed(seed: Color, dark: Boolean): ColorScheme {
    val seedArgb = AndroidColor.argb(
        255,
        (seed.red * 255).toInt().coerceIn(0, 255),
        (seed.green * 255).toInt().coerceIn(0, 255),
        (seed.blue * 255).toInt().coerceIn(0, 255),
    )
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seedArgb, hsl)
    val h = hsl[0]
    val s = hsl[1].coerceIn(0.35f, 0.85f)

    fun tone(hue: Float, sat: Float, light: Float): Color =
        Color(ColorUtils.HSLToColor(floatArrayOf((hue + 360f) % 360f, sat.coerceIn(0f, 1f), light.coerceIn(0f, 1f))))

    return if (dark) {
        darkColorScheme(
            primary = tone(h, s, 0.78f),
            onPrimary = tone(h, s, 0.14f),
            primaryContainer = tone(h, s * 0.75f, 0.26f),
            onPrimaryContainer = tone(h, s * 0.8f, 0.91f),
            secondary = tone(h + 24f, s * 0.45f, 0.76f),
            onSecondary = tone(h + 24f, s * 0.45f, 0.16f),
            secondaryContainer = tone(h + 24f, s * 0.32f, 0.24f),
            onSecondaryContainer = tone(h + 24f, s * 0.45f, 0.90f),
            tertiary = tone(h - 32f, s * 0.55f, 0.78f),
            onTertiary = tone(h - 32f, s * 0.55f, 0.14f),
            tertiaryContainer = tone(h - 32f, s * 0.45f, 0.26f),
            onTertiaryContainer = tone(h - 32f, s * 0.5f, 0.92f),
            background = tone(h, 0.08f, 0.065f),
            onBackground = tone(h, 0.06f, 0.92f),
            surface = tone(h, 0.08f, 0.065f),
            onSurface = tone(h, 0.06f, 0.92f),
            surfaceVariant = tone(h, 0.10f, 0.22f),
            onSurfaceVariant = tone(h, 0.08f, 0.76f),
            surfaceContainerLowest = tone(h, 0.08f, 0.045f),
            surfaceContainerLow = tone(h, 0.08f, 0.095f),
            surfaceContainer = tone(h, 0.09f, 0.12f),
            surfaceContainerHigh = tone(h, 0.09f, 0.155f),
            surfaceContainerHighest = tone(h, 0.10f, 0.195f),
            outline = tone(h, 0.08f, 0.46f),
            outlineVariant = tone(h, 0.08f, 0.22f),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
        )
    } else {
        lightColorScheme(
            primary = tone(h, s, 0.40f),
            onPrimary = Color.White,
            primaryContainer = tone(h, s * 0.7f, 0.90f),
            onPrimaryContainer = tone(h, s * 0.85f, 0.14f),
            secondary = tone(h + 24f, s * 0.42f, 0.38f),
            onSecondary = Color.White,
            secondaryContainer = tone(h + 24f, s * 0.4f, 0.90f),
            onSecondaryContainer = tone(h + 24f, s * 0.5f, 0.14f),
            tertiary = tone(h - 32f, s * 0.5f, 0.40f),
            onTertiary = Color.White,
            tertiaryContainer = tone(h - 32f, s * 0.5f, 0.91f),
            onTertiaryContainer = tone(h - 32f, s * 0.6f, 0.14f),
            background = tone(h, 0.12f, 0.975f),
            onBackground = tone(h, 0.08f, 0.10f),
            surface = tone(h, 0.12f, 0.975f),
            onSurface = tone(h, 0.08f, 0.10f),
            surfaceVariant = tone(h, 0.12f, 0.90f),
            onSurfaceVariant = tone(h, 0.08f, 0.32f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = tone(h, 0.12f, 0.955f),
            surfaceContainer = tone(h, 0.12f, 0.935f),
            surfaceContainerHigh = tone(h, 0.12f, 0.91f),
            surfaceContainerHighest = tone(h, 0.12f, 0.885f),
            outline = tone(h, 0.08f, 0.52f),
            outlineVariant = tone(h, 0.08f, 0.80f),
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
        )
    }
}
