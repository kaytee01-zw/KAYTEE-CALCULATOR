package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class CalculatorColors(
    val displayBackgroundTop: Color,
    val displayBackgroundBottom: Color,
    val displayBorder: Color,
    val keyNumberBg: Color,
    val keyNumberText: Color,
    val keyFunctionBg: Color,
    val keyFunctionText: Color,
    val keySciBg: Color,
    val keySciText: Color,
    val keySciActiveBg: Color,
    val keySciActiveText: Color,
    val keyOperatorBg: Color,
    val keyOperatorText: Color,
    val keyClearBg: Color,
    val keyClearText: Color,
    val keyEqualsBg: Color,
    val keyEqualsText: Color,
    val keyBorder: Color,
    val accentGlow: Color,
    val previewText: Color,
    val expressionText: Color,
    val keypadContainer: Color,
    val keyShapeStyle: KeyShapeStyle,
    val isDark: Boolean
)

val LocalCalculatorColors = staticCompositionLocalOf<CalculatorColors> {
    buildCalculatorColors(CalculatorPalette.OBSIDIAN, isDark = true, keyShape = KeyShapeStyle.SQUIRCLE)
}

object KayTeeTheme {
    val colors: CalculatorColors
        @Composable
        get() = LocalCalculatorColors.current
}

fun buildCalculatorColorScheme(
    palette: CalculatorPalette,
    isDark: Boolean
): ColorScheme {
    return when (palette) {
        CalculatorPalette.OBSIDIAN -> if (isDark) darkColorScheme(
            primary = Color(0xFFFF6B35),
            onPrimary = Color(0xFF1A0800),
            primaryContainer = Color(0xFF3E1C0E),
            onPrimaryContainer = Color(0xFFFFD3C2),
            secondary = Color(0xFF9AA7B8),
            onSecondary = Color(0xFF101620),
            secondaryContainer = Color(0xFF232B38),
            onSecondaryContainer = Color(0xFFD8E0EC),
            background = Color(0xFF0E1218),
            onBackground = Color(0xFFF3F1EC),
            surface = Color(0xFF141923),
            onSurface = Color(0xFFF3F1EC),
            surfaceVariant = Color(0xFF1C2330),
            onSurfaceVariant = Color(0xFF9BA4B4),
            outline = Color(0xFF2C3546),
            outlineVariant = Color(0xFF1F2735),
            error = Color(0xFFFF6B6B),
            onError = Color(0xFF2D0606)
        ) else lightColorScheme(
            primary = Color(0xFFE8521A),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFE2D6),
            onPrimaryContainer = Color(0xFF4A1500),
            secondary = Color(0xFF4B5565),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFE3E5E9),
            onSecondaryContainer = Color(0xFF1A202C),
            background = Color(0xFFF4F1EC),
            onBackground = Color(0xFF151922),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF151922),
            surfaceVariant = Color(0xFFE9E5DD),
            onSurfaceVariant = Color(0xFF5A616F),
            outline = Color(0xFFD2CCC2),
            outlineVariant = Color(0xFFE4DFD7),
            error = Color(0xFFD92D20),
            onError = Color(0xFFFFFFFF)
        )

        CalculatorPalette.EMERALD -> if (isDark) darkColorScheme(
            primary = Color(0xFF10B981),
            onPrimary = Color(0xFF022619),
            primaryContainer = Color(0xFF0D3B2C),
            onPrimaryContainer = Color(0xFFB7F7DC),
            secondary = Color(0xFF8FB5A6),
            onSecondary = Color(0xFF0A1D16),
            secondaryContainer = Color(0xFF1A2F28),
            onSecondaryContainer = Color(0xFFD1EAE0),
            background = Color(0xFF0A1210),
            onBackground = Color(0xFFECF6F2),
            surface = Color(0xFF111D19),
            onSurface = Color(0xFFECF6F2),
            surfaceVariant = Color(0xFF192B25),
            onSurfaceVariant = Color(0xFF8FAEA2),
            outline = Color(0xFF284239),
            outlineVariant = Color(0xFF1D312A),
            error = Color(0xFFFF7A7A),
            onError = Color(0xFF2D0606)
        ) else lightColorScheme(
            primary = Color(0xFF059669),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD1FAE5),
            onPrimaryContainer = Color(0xFF064E3B),
            secondary = Color(0xFF3E5E53),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFDCEBE5),
            onSecondaryContainer = Color(0xFF132921),
            background = Color(0xFFEDF4F1),
            onBackground = Color(0xFF0F201A),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF0F201A),
            surfaceVariant = Color(0xFFDFEBE6),
            onSurfaceVariant = Color(0xFF49645B),
            outline = Color(0xFFC0D4CC),
            outlineVariant = Color(0xFFD4E4DE),
            error = Color(0xFFD92D20),
            onError = Color(0xFFFFFFFF)
        )

        CalculatorPalette.COBALT -> if (isDark) darkColorScheme(
            primary = Color(0xFF4C8DFF),
            onPrimary = Color(0xFF041A45),
            primaryContainer = Color(0xFF142F63),
            onPrimaryContainer = Color(0xFFD1E2FF),
            secondary = Color(0xFF96AAC9),
            onSecondary = Color(0xFF0E1A2E),
            secondaryContainer = Color(0xFF1B2942),
            onSecondaryContainer = Color(0xFFD6E2F5),
            background = Color(0xFF0B111E),
            onBackground = Color(0xFFEEF3FA),
            surface = Color(0xFF121A2C),
            onSurface = Color(0xFFEEF3FA),
            surfaceVariant = Color(0xFF1B263E),
            onSurfaceVariant = Color(0xFF91A3C2),
            outline = Color(0xFF2B3B5C),
            outlineVariant = Color(0xFF1E2A42),
            error = Color(0xFFFF7A7A),
            onError = Color(0xFF2D0606)
        ) else lightColorScheme(
            primary = Color(0xFF2563EB),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFDBEAFE),
            onPrimaryContainer = Color(0xFF1E3A8A),
            secondary = Color(0xFF475569),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFDFE7F4),
            onSecondaryContainer = Color(0xFF17253B),
            background = Color(0xFFEEF2F9),
            onBackground = Color(0xFF111B2E),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF111B2E),
            surfaceVariant = Color(0xFFE0E7F3),
            onSurfaceVariant = Color(0xFF4B5C78),
            outline = Color(0xFFC3D0E5),
            outlineVariant = Color(0xFFD6E0EF),
            error = Color(0xFFD92D20),
            onError = Color(0xFFFFFFFF)
        )

        CalculatorPalette.SAKURA -> if (isDark) darkColorScheme(
            primary = Color(0xFFFF4D94),
            onPrimary = Color(0xFF330016),
            primaryContainer = Color(0xFF521330),
            onPrimaryContainer = Color(0xFFFFD6E6),
            secondary = Color(0xFFC4A1B2),
            onSecondary = Color(0xFF2A1420),
            secondaryContainer = Color(0xFF311B26),
            onSecondaryContainer = Color(0xFFF2DCE6),
            background = Color(0xFF140D11),
            onBackground = Color(0xFFFAF0F4),
            surface = Color(0xFF1E1319),
            onSurface = Color(0xFFFAF0F4),
            surfaceVariant = Color(0xFF2B1C24),
            onSurfaceVariant = Color(0xFFB596A5),
            outline = Color(0xFF442C38),
            outlineVariant = Color(0xFF322029),
            error = Color(0xFFFF7A7A),
            onError = Color(0xFF2D0606)
        ) else lightColorScheme(
            primary = Color(0xFFD61F69),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFCE7F0),
            onPrimaryContainer = Color(0xFF6B0F35),
            secondary = Color(0xFF694858),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFF2E2E9),
            onSecondaryContainer = Color(0xFF2B1721),
            background = Color(0xFFFAF2F5),
            onBackground = Color(0xFF24141C),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF24141C),
            surfaceVariant = Color(0xFFF0E1E7),
            onSurfaceVariant = Color(0xFF6E4E5E),
            outline = Color(0xFFDCC3CE),
            outlineVariant = Color(0xFFEAD7DF),
            error = Color(0xFFD92D20),
            onError = Color(0xFFFFFFFF)
        )

        CalculatorPalette.AMBER -> if (isDark) darkColorScheme(
            primary = Color(0xFFF59E0B),
            onPrimary = Color(0xFF261600),
            primaryContainer = Color(0xFF452D08),
            onPrimaryContainer = Color(0xFFFDE6B3),
            secondary = Color(0xFFBFAE8E),
            onSecondary = Color(0xFF211A0E),
            secondaryContainer = Color(0xFF2B2418),
            onSecondaryContainer = Color(0xFFEDE2CC),
            background = Color(0xFF12100C),
            onBackground = Color(0xFFF7F2E8),
            surface = Color(0xFF1A1711),
            onSurface = Color(0xFFF7F2E8),
            surfaceVariant = Color(0xFF272219),
            onSurfaceVariant = Color(0xFFAEA38E),
            outline = Color(0xFF3E3526),
            outlineVariant = Color(0xFF2E271C),
            error = Color(0xFFFF7A7A),
            onError = Color(0xFF2D0606)
        ) else lightColorScheme(
            primary = Color(0xFFD97706),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFEF3C7),
            onPrimaryContainer = Color(0xFF78350F),
            secondary = Color(0xFF635742),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFECE4D4),
            onSecondaryContainer = Color(0xFF261F14),
            background = Color(0xFFF7F3EB),
            onBackground = Color(0xFF1F1A12),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF1F1A12),
            surfaceVariant = Color(0xFFECE5D8),
            onSurfaceVariant = Color(0xFF665A45),
            outline = Color(0xFFD6CBB6),
            outlineVariant = Color(0xFFE5DCCB),
            error = Color(0xFFD92D20),
            onError = Color(0xFFFFFFFF)
        )
    }
}

fun buildCalculatorColors(
    palette: CalculatorPalette,
    isDark: Boolean,
    keyShape: KeyShapeStyle,
    overrideScheme: ColorScheme? = null
): CalculatorColors {
    val cs = overrideScheme ?: buildCalculatorColorScheme(palette, isDark)
    return if (isDark) {
        CalculatorColors(
            displayBackgroundTop = cs.surface,
            displayBackgroundBottom = cs.background,
            displayBorder = cs.outline.copy(alpha = 0.55f),
            keyNumberBg = cs.surface,
            keyNumberText = cs.onBackground,
            keyFunctionBg = cs.surfaceVariant,
            keyFunctionText = cs.onBackground.copy(alpha = 0.90f),
            keySciBg = cs.background.copy(alpha = 0.45f).let {
                cs.surfaceVariant.copy(alpha = 0.65f)
            },
            keySciText = cs.onSurfaceVariant.copy(alpha = 0.98f),
            keySciActiveBg = cs.primaryContainer,
            keySciActiveText = cs.primary,
            keyOperatorBg = cs.secondaryContainer,
            keyOperatorText = cs.primary,
            keyClearBg = cs.error.copy(alpha = 0.16f),
            keyClearText = cs.error,
            keyEqualsBg = cs.primary,
            keyEqualsText = cs.onPrimary,
            keyBorder = cs.outline.copy(alpha = 0.40f),
            accentGlow = cs.primary.copy(alpha = 0.28f),
            previewText = cs.onSurfaceVariant,
            expressionText = cs.onBackground,
            keypadContainer = cs.background,
            keyShapeStyle = keyShape,
            isDark = true
        )
    } else {
        CalculatorColors(
            displayBackgroundTop = cs.surface,
            displayBackgroundBottom = cs.background,
            displayBorder = cs.outline.copy(alpha = 0.65f),
            keyNumberBg = cs.surface,
            keyNumberText = cs.onBackground,
            keyFunctionBg = cs.surfaceVariant,
            keyFunctionText = cs.onBackground.copy(alpha = 0.88f),
            keySciBg = cs.surfaceVariant.copy(alpha = 0.72f),
            keySciText = cs.onSurfaceVariant,
            keySciActiveBg = cs.primaryContainer,
            keySciActiveText = cs.primary,
            keyOperatorBg = cs.primaryContainer.copy(alpha = 0.68f),
            keyOperatorText = cs.primary,
            keyClearBg = cs.error.copy(alpha = 0.11f),
            keyClearText = cs.error,
            keyEqualsBg = cs.primary,
            keyEqualsText = cs.onPrimary,
            keyBorder = cs.outline.copy(alpha = 0.55f),
            accentGlow = cs.primary.copy(alpha = 0.20f),
            previewText = cs.onSurfaceVariant,
            expressionText = cs.onBackground,
            keypadContainer = cs.background,
            keyShapeStyle = keyShape,
            isDark = false
        )
    }
}

@Composable
fun KayTeeCalculatorTheme(
    preferences: ThemePreferences = ThemePreferences(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (preferences.appearanceMode) {
        AppearanceMode.SYSTEM -> systemDark
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
    }

    val context = LocalContext.current
    val dynamicActive = preferences.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        dynamicActive && useDark -> dynamicDarkColorScheme(context)
        dynamicActive && !useDark -> dynamicLightColorScheme(context)
        else -> buildCalculatorColorScheme(preferences.palette, useDark)
    }

    val calculatorColors = buildCalculatorColors(
        palette = preferences.palette,
        isDark = useDark,
        keyShape = preferences.keyShapeStyle,
        overrideScheme = colorScheme
    )

    CompositionLocalProvider(LocalCalculatorColors provides calculatorColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KayTeeTypography,
            content = content
        )
    }
}
