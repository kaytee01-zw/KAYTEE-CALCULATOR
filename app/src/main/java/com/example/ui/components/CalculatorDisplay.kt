package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.EvalErrorType
import com.example.engine.ScientificEvaluator
import com.example.ui.theme.AngleMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KayTeeTheme

@Composable
fun CalculatorDisplay(
    expression: String,
    lastCompletedExpression: String,
    previewResult: String,
    errorType: EvalErrorType?,
    justEvaluated: Boolean,
    angleMode: AngleMode,
    hasMemory: Boolean,
    isSecondActive: Boolean,
    isHyperbolicActive: Boolean,
    isScientificMode: Boolean,
    hapticsEnabled: Boolean,
    onCycleAngleMode: () -> Unit,
    onCopyResult: () -> Unit,
    onSwipeDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = KayTeeTheme.colors
    val haptics = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val formattedExpression = remember(expression) {
        if (expression.isEmpty()) "0" else ScientificEvaluator.formatDisplayExpression(expression)
    }

    // Auto-scroll to end as user enters digits/functions
    LaunchedEffect(formattedExpression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    val displayShape = RoundedCornerShape(24.dp)
    val errorText = when (errorType) {
        EvalErrorType.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_zero)
        EvalErrorType.DOMAIN_ERROR -> stringResource(R.string.error_domain)
        EvalErrorType.SYNTAX_ERROR -> stringResource(R.string.error_syntax)
        EvalErrorType.OVERFLOW -> stringResource(R.string.error_overflow)
        null -> null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(displayShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        calcColors.displayBackgroundTop,
                        calcColors.displayBackgroundBottom
                    )
                )
            )
            .border(width = 1.dp, color = calcColors.displayBorder, shape = displayShape)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccumulator = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccumulator += dragAmount
                        if (dragAccumulator < -72f) {
                            dragAccumulator = 0f
                            if (hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSwipeDelete()
                        }
                    }
                )
            }
            .padding(start = 16.dp, end = 10.dp, top = 8.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top status rail inside display
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Interactive Angle Mode pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isScientificMode) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            if (hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onCycleAngleMode()
                        }
                        .testTag("angle_mode_pill")
                        .semantics { contentDescription = "Angle mode ${angleMode.label}, tap to cycle" }
                ) {
                    Text(
                        text = angleMode.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isScientificMode) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                AnimatedVisibility(visible = hasMemory) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "M",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                AnimatedVisibility(visible = isScientificMode && isSecondActive) {
                    StatusBadge(text = "2ND")
                }

                AnimatedVisibility(visible = isScientificMode && isHyperbolicActive) {
                    StatusBadge(text = "HYP")
                }
            }

            IconButton(
                onClick = {
                    if (hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onCopyResult()
                },
                enabled = expression.isNotEmpty() && errorType == null,
                modifier = Modifier.testTag("copy_result_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = stringResource(R.string.cd_copy_result),
                    tint = if (expression.isNotEmpty() && errorType == null) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    },
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // Bottom-aligned equation readout
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 10.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Previous completed expression trace
            AnimatedContent(
                targetState = if (justEvaluated && lastCompletedExpression.isNotEmpty()) {
                    ScientificEvaluator.formatDisplayExpression(lastCompletedExpression) + " ="
                } else {
                    ""
                },
                transitionSpec = {
                    (fadeIn() + slideInVertically { it / 2 }) togetherWith
                        (fadeOut() + slideOutVertically { -it / 2 })
                },
                label = "previous_expression"
            ) { trace ->
                Text(
                    text = trace,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 14.sp,
                        letterSpacing = 0.2.sp
                    ),
                    color = calcColors.previewText.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Main active expression / result readout with responsive font scaling
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                val len = formattedExpression.length
                val fontSize = when {
                    len <= 8 -> 54.sp
                    len <= 11 -> 44.sp
                    len <= 14 -> 36.sp
                    len <= 18 -> 30.sp
                    else -> 26.sp
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = formattedExpression,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = fontSize,
                            lineHeight = fontSize * 1.12f,
                            fontWeight = if (justEvaluated) FontWeight.SemiBold else FontWeight.Normal,
                            letterSpacing = if (fontSize >= 44.sp) (-1.5).sp else (-0.5).sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (expression.isEmpty()) {
                            calcColors.expressionText.copy(alpha = 0.42f)
                        } else if (justEvaluated) {
                            calcColors.expressionText
                        } else {
                            calcColors.expressionText
                        },
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier.testTag("display_expression")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Live preview or inline error
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                when {
                    errorText != null -> {
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("display_error")
                        )
                    }
                    previewResult.isNotEmpty() -> {
                        Text(
                            text = "= $previewResult",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("display_preview")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
        )
    }
}
