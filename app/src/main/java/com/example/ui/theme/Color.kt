package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class CalculatorPalette(
    val id: String,
    val displayName: String,
    val tagline: String,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val swatchSurfaceDark: Color,
    val swatchSurfaceLight: Color
) {
    OBSIDIAN(
        id = "obsidian",
        displayName = "Obsidian",
        tagline = "Braun Studio",
        swatchPrimary = Color(0xFFFF6B35),
        swatchSecondary = Color(0xFF283040),
        swatchSurfaceDark = Color(0xFF0F131A),
        swatchSurfaceLight = Color(0xFFF3F1EC)
    ),
    EMERALD(
        id = "emerald",
        displayName = "Emerald",
        tagline = "Lab Slate",
        swatchPrimary = Color(0xFF10B981),
        swatchSecondary = Color(0xFF1E3A34),
        swatchSurfaceDark = Color(0xFF0B1412),
        swatchSurfaceLight = Color(0xFFEDF5F1)
    ),
    COBALT(
        id = "cobalt",
        displayName = "Cobalt",
        tagline = "Blueprint",
        swatchPrimary = Color(0xFF3B82F6),
        swatchSecondary = Color(0xFF1E2B45),
        swatchSurfaceDark = Color(0xFF0C1220),
        swatchSurfaceLight = Color(0xFFEFF3FA)
    ),
    SAKURA(
        id = "sakura",
        displayName = "Sakura",
        tagline = "Warm Editorial",
        swatchPrimary = Color(0xFFE11D74),
        swatchSecondary = Color(0xFF422132),
        swatchSurfaceDark = Color(0xFF170F14),
        swatchSurfaceLight = Color(0xFFFAF1F4)
    ),
    AMBER(
        id = "amber",
        displayName = "Amber",
        tagline = "Oscilloscope",
        swatchPrimary = Color(0xFFF59E0B),
        swatchSecondary = Color(0xFF3A2F1C),
        swatchSurfaceDark = Color(0xFF13110D),
        swatchSurfaceLight = Color(0xFFF8F4EB)
    );

    companion object {
        fun fromId(id: String?): CalculatorPalette =
            entries.find { it.id == id } ?: OBSIDIAN
    }
}

enum class AppearanceMode(val id: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String?): AppearanceMode =
            entries.find { it.id == id } ?: DARK
    }
}

enum class KeyShapeStyle(val id: String, val label: String) {
    ROUNDED("rounded", "Pill"),
    SQUIRCLE("squircle", "Squircle"),
    ARCHITECTURAL("architectural", "Sharp");

    companion object {
        fun fromId(id: String?): KeyShapeStyle =
            entries.find { it.id == id } ?: SQUIRCLE
    }
}

enum class AngleMode(val id: String, val label: String) {
    DEG("deg", "DEG"),
    RAD("rad", "RAD"),
    GRAD("grad", "GRAD");

    fun next(): AngleMode = when (this) {
        DEG -> RAD
        RAD -> GRAD
        GRAD -> DEG
    }

    companion object {
        fun fromId(id: String?): AngleMode =
            entries.find { it.id == id } ?: DEG
    }
}

enum class PrecisionMode(val id: String, val label: String, val maxDecimals: Int?) {
    AUTO("auto", "Auto", null),
    FIXED_4("4", "4", 4),
    FIXED_8("8", "8", 8),
    FIXED_12("12", "12", 12);

    companion object {
        fun fromId(id: String?): PrecisionMode =
            entries.find { it.id == id } ?: AUTO
    }
}

data class ThemePreferences(
    val palette: CalculatorPalette = CalculatorPalette.OBSIDIAN,
    val appearanceMode: AppearanceMode = AppearanceMode.DARK,
    val keyShapeStyle: KeyShapeStyle = KeyShapeStyle.SQUIRCLE,
    val useDynamicColor: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val showMemoryBar: Boolean = false,
    val precisionMode: PrecisionMode = PrecisionMode.AUTO,
    val angleMode: AngleMode = AngleMode.DEG,
    val isScientificMode: Boolean = false
)
