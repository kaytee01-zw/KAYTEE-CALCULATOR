package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AppearanceMode
import com.example.ui.theme.CalculatorPalette
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KayTeeTheme
import com.example.ui.theme.KeyShapeStyle
import com.example.ui.theme.PrecisionMode
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.ThemePreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeCustomizerSheet(
    preferences: ThemePreferences,
    onDismiss: () -> Unit,
    onSelectPalette: (CalculatorPalette) -> Unit,
    onSelectAppearance: (AppearanceMode) -> Unit,
    onSelectKeyShape: (KeyShapeStyle) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleMemoryBar: (Boolean) -> Unit,
    onSelectPrecision: (PrecisionMode) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = stringResource(R.string.themes_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Live miniature preview of KayTee Calculator
            LiveThemePreviewCard(preferences = preferences)

            // Palette Swatches
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel(text = stringResource(R.string.themes_palette))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CalculatorPalette.entries.forEach { palette ->
                        PaletteSwatchCard(
                            palette = palette,
                            selected = !preferences.useDynamicColor && preferences.palette == palette,
                            isDark = KayTeeTheme.colors.isDark,
                            onClick = { onSelectPalette(palette) }
                        )
                    }
                }
            }

            // Appearance Mode selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel(text = stringResource(R.string.themes_appearance))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppearanceMode.entries.forEach { mode ->
                        val selected = preferences.appearanceMode == mode
                        val icon = when (mode) {
                            AppearanceMode.SYSTEM -> Icons.Rounded.PhoneAndroid
                            AppearanceMode.LIGHT -> Icons.Rounded.LightMode
                            AppearanceMode.DARK -> Icons.Rounded.DarkMode
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .border(
                                    width = if (selected) 1.5.dp else 0.75.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectAppearance(mode) }
                                .testTag("appearance_${mode.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Key Shape Selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel(text = stringResource(R.string.themes_key_shape))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KeyShapeStyle.entries.forEach { style ->
                        val selected = preferences.keyShapeStyle == style
                        val sampleShape = when (style) {
                            KeyShapeStyle.ROUNDED -> CircleShape
                            KeyShapeStyle.SQUIRCLE -> RoundedCornerShape(9.dp)
                            KeyShapeStyle.ARCHITECTURAL -> RoundedCornerShape(3.dp)
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .border(
                                    width = if (selected) 1.5.dp else 0.75.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectKeyShape(style) }
                                .testTag("key_shape_${style.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 30.dp, height = 22.dp)
                                        .clip(sampleShape)
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                        )
                                )
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Decimal Precision
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel(text = stringResource(R.string.themes_precision))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrecisionMode.entries.forEach { mode ->
                        val selected = preferences.precisionMode == mode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectPrecision(mode) }
                                .testTag("precision_${mode.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Preference Toggles
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionLabel(text = stringResource(R.string.themes_options))

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PreferenceToggleRow(
                        title = stringResource(R.string.themes_dynamic_color),
                        subtitle = stringResource(R.string.themes_dynamic_color_desc),
                        checked = preferences.useDynamicColor,
                        onCheckedChange = onToggleDynamicColor,
                        testTag = "toggle_dynamic_color"
                    )
                }

                PreferenceToggleRow(
                    title = stringResource(R.string.themes_memory_bar),
                    subtitle = stringResource(R.string.themes_memory_bar_desc),
                    checked = preferences.showMemoryBar,
                    onCheckedChange = onToggleMemoryBar,
                    testTag = "toggle_memory_bar"
                )

                PreferenceToggleRow(
                    title = stringResource(R.string.themes_haptics),
                    subtitle = stringResource(R.string.themes_haptics_desc),
                    checked = preferences.hapticsEnabled,
                    onCheckedChange = onToggleHaptics,
                    testTag = "toggle_haptics"
                )
            }
        }
    }
}

@Composable
private fun LiveThemePreviewCard(preferences: ThemePreferences) {
    val c = KayTeeTheme.colors
    val miniKeyShape = keyCapShape(preferences.keyShapeStyle, isCompact = true)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(c.displayBackgroundTop, MaterialTheme.colorScheme.background)
                )
            )
            .border(1.dp, c.displayBorder, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (preferences.useDynamicColor) "Material You" else preferences.palette.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "sin(45°) × 8 = 5.6568",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontFeatureSettings = "tnum"
                ),
                color = c.expressionText
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PreviewMiniKey("7", c.keyNumberBg, c.keyNumberText, c.keyBorder, miniKeyShape, Modifier.weight(1f))
            PreviewMiniKey("π", c.keySciBg, c.keySciText, c.keyBorder, miniKeyShape, Modifier.weight(1f))
            PreviewMiniKey("+", c.keyOperatorBg, c.keyOperatorText, c.keyBorder, miniKeyShape, Modifier.weight(1f))
            PreviewMiniKey("=", c.keyEqualsBg, c.keyEqualsText, Color.Transparent, miniKeyShape, Modifier.weight(1f))
        }
    }
}

@Composable
private fun PreviewMiniKey(
    text: String,
    bg: Color,
    fg: Color,
    border: Color,
    shape: androidx.compose.ui.graphics.Shape,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(shape)
            .background(bg)
            .border(0.75.dp, border, shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = fg
        )
    }
}

@Composable
private fun PaletteSwatchCard(
    palette: CalculatorPalette,
    selected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isDark) palette.swatchSurfaceDark else palette.swatchSurfaceLight
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        modifier = Modifier
            .width(96.dp)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) palette.swatchPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("palette_${palette.id}")
            .semantics { contentDescription = "${palette.displayName} theme palette" }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(palette.swatchPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(palette.swatchSecondary)
                            .border(1.5.dp, bg, CircleShape)
                    )
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(palette.swatchPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
            Column {
                Text(
                    text = palette.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 13.sp,
                    color = if (isDark) Color(0xFFF3F4F6) else Color(0xFF141923),
                    maxLines = 1
                )
                Text(
                    text = palette.tagline,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = (if (isDark) Color(0xFFF3F4F6) else Color(0xFF141923)).copy(alpha = 0.6f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 1.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
