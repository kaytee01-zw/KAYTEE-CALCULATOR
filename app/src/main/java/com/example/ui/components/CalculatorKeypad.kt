package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KayTeeTheme
import com.example.ui.theme.KeyShapeStyle
import com.example.ui.theme.SpaceGroteskFontFamily

enum class KeyRole {
    NUMBER,
    FUNCTION,
    OPERATOR,
    CLEAR,
    EQUALS,
    SCIENTIFIC,
    SCIENTIFIC_ACTIVE
}

@Composable
fun keyCapShape(style: KeyShapeStyle, isCompact: Boolean = false): Shape {
    return when (style) {
        KeyShapeStyle.ROUNDED -> RoundedCornerShape(percent = 50)
        KeyShapeStyle.SQUIRCLE -> RoundedCornerShape(if (isCompact) 14.dp else 20.dp)
        KeyShapeStyle.ARCHITECTURAL -> RoundedCornerShape(if (isCompact) 7.dp else 9.dp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalcKey(
    label: String,
    role: KeyRole,
    hapticsEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    icon: ImageVector? = null,
    contentDesc: String? = null,
    testTag: String? = null,
    isCompact: Boolean = false,
    fontSize: TextUnit? = null
) {
    val colors = KayTeeTheme.colors
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "key_press_scale"
    )

    val bgColor = when (role) {
        KeyRole.NUMBER -> colors.keyNumberBg
        KeyRole.FUNCTION -> colors.keyFunctionBg
        KeyRole.OPERATOR -> colors.keyOperatorBg
        KeyRole.CLEAR -> colors.keyClearBg
        KeyRole.EQUALS -> colors.keyEqualsBg
        KeyRole.SCIENTIFIC -> colors.keySciBg
        KeyRole.SCIENTIFIC_ACTIVE -> colors.keySciActiveBg
    }

    val fgColor = when (role) {
        KeyRole.NUMBER -> colors.keyNumberText
        KeyRole.FUNCTION -> colors.keyFunctionText
        KeyRole.OPERATOR -> colors.keyOperatorText
        KeyRole.CLEAR -> colors.keyClearText
        KeyRole.EQUALS -> colors.keyEqualsText
        KeyRole.SCIENTIFIC -> colors.keySciText
        KeyRole.SCIENTIFIC_ACTIVE -> colors.keySciActiveText
    }

    val borderColor = when (role) {
        KeyRole.EQUALS -> Color.Transparent
        KeyRole.SCIENTIFIC_ACTIVE -> colors.keySciActiveText.copy(alpha = 0.45f)
        else -> if (colors.keyShapeStyle == KeyShapeStyle.ARCHITECTURAL) {
            colors.keyBorder.copy(alpha = 0.78f)
        } else {
            colors.keyBorder
        }
    }

    val shape = keyCapShape(colors.keyShapeStyle, isCompact = isCompact)
    val resolvedFontSize = fontSize ?: when {
        isCompact && label.length >= 5 -> 12.sp
        isCompact -> 14.sp
        role == KeyRole.OPERATOR || role == KeyRole.EQUALS -> 28.sp
        role == KeyRole.NUMBER -> 26.sp
        else -> 20.sp
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .clip(shape)
            .background(bgColor)
            .border(width = if (colors.keyShapeStyle == KeyShapeStyle.ARCHITECTURAL) 1.dp else 0.75.dp, color = borderColor, shape = shape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = fgColor.copy(alpha = 0.22f)),
                onClick = {
                    if (hapticsEnabled) {
                        val feedback = if (role == KeyRole.EQUALS) {
                            HapticFeedbackType.LongPress
                        } else {
                            HapticFeedbackType.TextHandleMove
                        }
                        haptics.performHapticFeedback(feedback)
                    }
                    onClick()
                },
                onLongClick = if (onLongClick != null) {
                    {
                        if (hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onLongClick()
                    }
                } else null
            )
            .semantics {
                contentDescription = contentDesc ?: label
            }
            .let { if (testTag != null) it.testTag(testTag) else it },
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(if (isCompact) 18.dp else 24.dp)
            )
        } else {
            Text(
                text = label,
                fontFamily = if (role == KeyRole.NUMBER || role == KeyRole.SCIENTIFIC || role == KeyRole.SCIENTIFIC_ACTIVE) {
                    JetBrainsMonoFontFamily
                } else {
                    SpaceGroteskFontFamily
                },
                fontSize = resolvedFontSize,
                fontWeight = when (role) {
                    KeyRole.EQUALS, KeyRole.OPERATOR -> FontWeight.SemiBold
                    KeyRole.SCIENTIFIC_ACTIVE, KeyRole.CLEAR -> FontWeight.SemiBold
                    KeyRole.NUMBER -> FontWeight.Medium
                    else -> FontWeight.Medium
                },
                color = fgColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )
        }
    }
}

@Composable
fun ScientificKeypadSection(
    isSecondFunction: Boolean,
    isHyperbolic: Boolean,
    showMemoryBar: Boolean,
    hasMemory: Boolean,
    hapticsEnabled: Boolean,
    rowHeight: Dp = 48.dp,
    spacing: Dp = 8.dp,
    onToggleSecond: () -> Unit,
    onToggleHyp: () -> Unit,
    onFunction: (String) -> Unit,
    onOperator: (String) -> Unit,
    onPostfix: (String) -> Unit,
    onConstant: (String) -> Unit,
    onReciprocal: () -> Unit,
    onModulo: () -> Unit,
    onOpenParen: () -> Unit,
    onCloseParen: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sinLabel = when {
        isHyperbolic && isSecondFunction -> "sinh⁻¹"
        isHyperbolic -> "sinh"
        isSecondFunction -> "sin⁻¹"
        else -> "sin"
    }
    val cosLabel = when {
        isHyperbolic && isSecondFunction -> "cosh⁻¹"
        isHyperbolic -> "cosh"
        isSecondFunction -> "cos⁻¹"
        else -> "cos"
    }
    val tanLabel = when {
        isHyperbolic && isSecondFunction -> "tanh⁻¹"
        isHyperbolic -> "tanh"
        isSecondFunction -> "tan⁻¹"
        else -> "tan"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        if (showMemoryBar) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalcKey(
                    label = "MC",
                    role = if (hasMemory) KeyRole.SCIENTIFIC_ACTIVE else KeyRole.SCIENTIFIC,
                    hapticsEnabled = hapticsEnabled,
                    onClick = onMemoryClear,
                    isCompact = true,
                    fontSize = 12.sp,
                    testTag = "key_mc",
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
                CalcKey(
                    label = "MR",
                    role = if (hasMemory) KeyRole.SCIENTIFIC_ACTIVE else KeyRole.SCIENTIFIC,
                    hapticsEnabled = hapticsEnabled,
                    onClick = onMemoryRecall,
                    isCompact = true,
                    fontSize = 12.sp,
                    testTag = "key_mr",
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
                CalcKey(
                    label = "M+",
                    role = KeyRole.SCIENTIFIC,
                    hapticsEnabled = hapticsEnabled,
                    onClick = onMemoryAdd,
                    isCompact = true,
                    fontSize = 12.sp,
                    testTag = "key_m_plus",
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
                CalcKey(
                    label = "M−",
                    role = KeyRole.SCIENTIFIC,
                    hapticsEnabled = hapticsEnabled,
                    onClick = onMemorySubtract,
                    isCompact = true,
                    fontSize = 12.sp,
                    testTag = "key_m_minus",
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
            }
        }

        // Row 1: 2nd, HYP, sin, cos, tan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalcKey(
                label = "2nd",
                role = if (isSecondFunction) KeyRole.SCIENTIFIC_ACTIVE else KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = onToggleSecond,
                isCompact = true,
                testTag = "key_2nd",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = "hyp",
                role = if (isHyperbolic) KeyRole.SCIENTIFIC_ACTIVE else KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = onToggleHyp,
                isCompact = true,
                testTag = "key_hyp",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = sinLabel,
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = { onFunction(sinLabel) },
                isCompact = true,
                testTag = "key_sin",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = cosLabel,
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = { onFunction(cosLabel) },
                isCompact = true,
                testTag = "key_cos",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = tanLabel,
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = { onFunction(tanLabel) },
                isCompact = true,
                testTag = "key_tan",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
        }

        // Row 2: ln/e^x, log/10^x, sqrt/x^2, x^y/y-root, x!/1/x
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalcKey(
                label = if (isSecondFunction) "eˣ" else "ln",
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = {
                    if (isSecondFunction) onFunction("e^") else onFunction("ln")
                },
                isCompact = true,
                testTag = "key_ln",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = if (isSecondFunction) "10ˣ" else "log",
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = {
                    if (isSecondFunction) onFunction("10^") else onFunction("log")
                },
                isCompact = true,
                testTag = "key_log",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = if (isSecondFunction) "x²" else "√x",
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = {
                    if (isSecondFunction) onPostfix("²") else onFunction("sqrt")
                },
                isCompact = true,
                testTag = "key_sqrt",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = if (isSecondFunction) "ʸ√x" else "xʸ",
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = {
                    if (isSecondFunction) onOperator("ʸ√") else onOperator("^")
                },
                isCompact = true,
                testTag = "key_power",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = if (isSecondFunction) "1/x" else "x!",
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = {
                    if (isSecondFunction) onReciprocal() else onPostfix("!")
                },
                isCompact = true,
                testTag = "key_factorial",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
        }

        // Row 3: pi, e, (, ), |x|/mod
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalcKey(
                label = "π",
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = { onConstant("π") },
                isCompact = true,
                fontSize = 16.sp,
                testTag = "key_pi",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = "e",
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = { onConstant("e") },
                isCompact = true,
                fontSize = 16.sp,
                testTag = "key_e",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = "(",
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = onOpenParen,
                isCompact = true,
                fontSize = 16.sp,
                testTag = "key_lparen",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = ")",
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = onCloseParen,
                isCompact = true,
                fontSize = 16.sp,
                testTag = "key_rparen",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
            CalcKey(
                label = if (isSecondFunction) "mod" else "|x|",
                role = KeyRole.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                onClick = {
                    if (isSecondFunction) onModulo() else onFunction("abs")
                },
                isCompact = true,
                testTag = "key_abs_mod",
                modifier = Modifier
                    .weight(1f)
                    .height(rowHeight)
            )
        }
    }
}

@Composable
fun StandardKeypadGrid(
    hapticsEnabled: Boolean,
    spacing: Dp = 10.dp,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onClearAll: () -> Unit,
    onBackspace: () -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        val rowModifier = Modifier
            .fillMaxWidth()
            .weight(1f)

        // Row 1: AC, ⌫, %, ÷
        Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
            CalcKey(
                label = "AC",
                role = KeyRole.CLEAR,
                hapticsEnabled = hapticsEnabled,
                onClick = onClearAll,
                contentDesc = stringResource(R.string.cd_clear_all),
                testTag = "key_clear",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalcKey(
                label = "⌫",
                icon = Icons.AutoMirrored.Rounded.Backspace,
                role = KeyRole.FUNCTION,
                hapticsEnabled = hapticsEnabled,
                onClick = onBackspace,
                onLongClick = onClearAll,
                contentDesc = stringResource(R.string.cd_backspace),
                testTag = "key_backspace",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalcKey(
                label = "%",
                role = KeyRole.FUNCTION,
                hapticsEnabled = hapticsEnabled,
                onClick = onPercent,
                testTag = "key_percent",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalcKey(
                label = "÷",
                role = KeyRole.OPERATOR,
                hapticsEnabled = hapticsEnabled,
                onClick = { onOperator("÷") },
                testTag = "key_divide",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 2: 7, 8, 9, ×
        Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
            listOf("7", "8", "9").forEach { d ->
                CalcKey(
                    label = d,
                    role = KeyRole.NUMBER,
                    hapticsEnabled = hapticsEnabled,
                    onClick = { onDigit(d) },
                    testTag = "key_$d",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
            CalcKey(
                label = "×",
                role = KeyRole.OPERATOR,
                hapticsEnabled = hapticsEnabled,
                onClick = { onOperator("×") },
                testTag = "key_multiply",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 3: 4, 5, 6, −
        Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
            listOf("4", "5", "6").forEach { d ->
                CalcKey(
                    label = d,
                    role = KeyRole.NUMBER,
                    hapticsEnabled = hapticsEnabled,
                    onClick = { onDigit(d) },
                    testTag = "key_$d",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
            CalcKey(
                label = "−",
                role = KeyRole.OPERATOR,
                hapticsEnabled = hapticsEnabled,
                onClick = { onOperator("−") },
                testTag = "key_minus",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 4: 1, 2, 3, +
        Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
            listOf("1", "2", "3").forEach { d ->
                CalcKey(
                    label = d,
                    role = KeyRole.NUMBER,
                    hapticsEnabled = hapticsEnabled,
                    onClick = { onDigit(d) },
                    testTag = "key_$d",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
            CalcKey(
                label = "+",
                role = KeyRole.OPERATOR,
                hapticsEnabled = hapticsEnabled,
                onClick = { onOperator("+") },
                testTag = "key_plus",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 5: +/−, 0, ., =
        Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
            CalcKey(
                label = "±",
                role = KeyRole.NUMBER,
                hapticsEnabled = hapticsEnabled,
                onClick = onToggleSign,
                contentDesc = "Toggle positive or negative sign",
                testTag = "key_sign",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalcKey(
                label = "0",
                role = KeyRole.NUMBER,
                hapticsEnabled = hapticsEnabled,
                onClick = { onDigit("0") },
                testTag = "key_0",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalcKey(
                label = ".",
                role = KeyRole.NUMBER,
                hapticsEnabled = hapticsEnabled,
                onClick = onDecimal,
                contentDesc = "Decimal point",
                testTag = "key_decimal",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalcKey(
                label = "=",
                role = KeyRole.EQUALS,
                hapticsEnabled = hapticsEnabled,
                onClick = onEquals,
                contentDesc = stringResource(R.string.cd_equals),
                testTag = "key_equals",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}
