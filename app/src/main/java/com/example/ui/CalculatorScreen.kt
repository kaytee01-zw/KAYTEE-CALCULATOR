package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.ScientificEvaluator
import com.example.ui.components.CalculatorDisplay
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.HistorySidePane
import com.example.ui.components.ScientificKeypadSection
import com.example.ui.components.StandardKeypadGrid
import com.example.ui.components.ThemeCustomizerSheet
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    viewModel: CalculatorViewModel
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val copyToClipboard: (String) -> Unit = { value ->
        if (value.isNotBlank()) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("KayTee Calculator", value))
            val msg = context.getString(R.string.copied_to_clipboard, value)
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { _ ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            val isLandscapeOrWide = maxWidth >= 600.dp
            val showSupportingHistoryPane = maxWidth >= 900.dp

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header Brand & Controls
                    CalculatorTopBar(
                        isScientificMode = uiState.preferences.isScientificMode || isLandscapeOrWide,
                        showSciToggle = !isLandscapeOrWide,
                        showHistoryIcon = !showSupportingHistoryPane,
                        hasHistory = uiState.history.isNotEmpty(),
                        onToggleScientific = viewModel::onToggleScientificMode,
                        onOpenThemes = { viewModel.setThemeSheetVisible(true) },
                        onOpenHistory = { viewModel.setHistorySheetVisible(true) }
                    )

                    // Display Panel
                    val displayWeight = when {
                        isLandscapeOrWide -> 0.34f
                        uiState.preferences.isScientificMode -> 0.27f
                        else -> 0.34f
                    }
                    CalculatorDisplay(
                        expression = uiState.expression,
                        lastCompletedExpression = uiState.lastCompletedExpression,
                        previewResult = uiState.previewResult,
                        errorType = uiState.errorMessage,
                        justEvaluated = uiState.justEvaluated,
                        angleMode = uiState.preferences.angleMode,
                        hasMemory = uiState.memoryValue != 0.0,
                        isSecondActive = uiState.isSecondFunction,
                        isHyperbolicActive = uiState.isHyperbolic,
                        isScientificMode = uiState.preferences.isScientificMode || isLandscapeOrWide,
                        hapticsEnabled = uiState.preferences.hapticsEnabled,
                        onCycleAngleMode = viewModel::onCycleAngleMode,
                        onCopyResult = {
                            val toCopy = uiState.previewResult.ifEmpty {
                                if (uiState.expression.isNotEmpty()) {
                                    ScientificEvaluator.formatDisplayExpression(uiState.expression)
                                } else ""
                            }
                            copyToClipboard(toCopy)
                        },
                        onSwipeDelete = viewModel::onBackspace,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(displayWeight)
                    )

                    if (isLandscapeOrWide) {
                        // Wide / Landscape: Scientific & Standard side-by-side
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f - displayWeight),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            ScientificKeypadSection(
                                isSecondFunction = uiState.isSecondFunction,
                                isHyperbolic = uiState.isHyperbolic,
                                showMemoryBar = uiState.preferences.showMemoryBar,
                                hasMemory = uiState.memoryValue != 0.0,
                                hapticsEnabled = uiState.preferences.hapticsEnabled,
                                rowHeight = 52.dp,
                                spacing = 8.dp,
                                onToggleSecond = viewModel::onToggleSecondFunction,
                                onToggleHyp = viewModel::onToggleHyperbolic,
                                onFunction = viewModel::onFunctionCall,
                                onOperator = viewModel::onOperator,
                                onPostfix = viewModel::onPostfix,
                                onConstant = viewModel::onConstant,
                                onReciprocal = viewModel::onReciprocal,
                                onModulo = viewModel::onModulo,
                                onOpenParen = viewModel::onOpenParen,
                                onCloseParen = viewModel::onCloseParen,
                                onMemoryClear = viewModel::onMemoryClear,
                                onMemoryRecall = viewModel::onMemoryRecall,
                                onMemoryAdd = viewModel::onMemoryAdd,
                                onMemorySubtract = viewModel::onMemorySubtract,
                                modifier = Modifier.weight(0.92f)
                            )

                            StandardKeypadGrid(
                                hapticsEnabled = uiState.preferences.hapticsEnabled,
                                spacing = 8.dp,
                                onDigit = viewModel::onDigit,
                                onDecimal = viewModel::onDecimalPoint,
                                onOperator = viewModel::onOperator,
                                onPercent = viewModel::onPercent,
                                onToggleSign = viewModel::onToggleSign,
                                onClearAll = viewModel::onClearAll,
                                onBackspace = viewModel::onBackspace,
                                onEquals = viewModel::onEquals,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    } else {
                        // Compact / Portrait: Collapsible Scientific section above Standard grid
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f - displayWeight),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnimatedVisibility(
                                visible = uiState.preferences.isScientificMode,
                                enter = expandVertically(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ) + fadeIn(),
                                exit = shrinkVertically(
                                    animationSpec = spring(stiffness = Spring.StiffnessMedium)
                                ) + fadeOut()
                            ) {
                                ScientificKeypadSection(
                                    isSecondFunction = uiState.isSecondFunction,
                                    isHyperbolic = uiState.isHyperbolic,
                                    showMemoryBar = uiState.preferences.showMemoryBar,
                                    hasMemory = uiState.memoryValue != 0.0,
                                    hapticsEnabled = uiState.preferences.hapticsEnabled,
                                    rowHeight = 48.dp,
                                    spacing = 7.dp,
                                    onToggleSecond = viewModel::onToggleSecondFunction,
                                    onToggleHyp = viewModel::onToggleHyperbolic,
                                    onFunction = viewModel::onFunctionCall,
                                    onOperator = viewModel::onOperator,
                                    onPostfix = viewModel::onPostfix,
                                    onConstant = viewModel::onConstant,
                                    onReciprocal = viewModel::onReciprocal,
                                    onModulo = viewModel::onModulo,
                                    onOpenParen = viewModel::onOpenParen,
                                    onCloseParen = viewModel::onCloseParen,
                                    onMemoryClear = viewModel::onMemoryClear,
                                    onMemoryRecall = viewModel::onMemoryRecall,
                                    onMemoryAdd = viewModel::onMemoryAdd,
                                    onMemorySubtract = viewModel::onMemorySubtract
                                )
                            }

                            StandardKeypadGrid(
                                hapticsEnabled = uiState.preferences.hapticsEnabled,
                                spacing = 10.dp,
                                onDigit = viewModel::onDigit,
                                onDecimal = viewModel::onDecimalPoint,
                                onOperator = viewModel::onOperator,
                                onPercent = viewModel::onPercent,
                                onToggleSign = viewModel::onToggleSign,
                                onClearAll = viewModel::onClearAll,
                                onBackspace = viewModel::onBackspace,
                                onEquals = viewModel::onEquals,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                }

                // Tablet Supporting Pane for History
                if (showSupportingHistoryPane) {
                    HistorySidePane(
                        entries = uiState.history,
                        onSelectResult = viewModel::onSelectHistoryResult,
                        onSelectExpression = viewModel::onSelectHistoryExpression,
                        onCopyResult = { entry -> copyToClipboard(entry.result) },
                        onDeleteEntry = viewModel::onDeleteHistoryEntry,
                        onClearAll = viewModel::onClearHistory,
                        modifier = Modifier
                            .width(320.dp)
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }

    if (uiState.showHistorySheet) {
        HistoryBottomSheet(
            entries = uiState.history,
            onDismiss = { viewModel.setHistorySheetVisible(false) },
            onSelectResult = viewModel::onSelectHistoryResult,
            onSelectExpression = viewModel::onSelectHistoryExpression,
            onCopyResult = { entry -> copyToClipboard(entry.result) },
            onDeleteEntry = viewModel::onDeleteHistoryEntry,
            onClearAll = viewModel::onClearHistory
        )
    }

    if (uiState.showThemeSheet) {
        ThemeCustomizerSheet(
            preferences = uiState.preferences,
            onDismiss = { viewModel.setThemeSheetVisible(false) },
            onSelectPalette = viewModel::onSelectPalette,
            onSelectAppearance = viewModel::onSelectAppearance,
            onSelectKeyShape = viewModel::onSelectKeyShape,
            onToggleDynamicColor = viewModel::onToggleDynamicColor,
            onToggleHaptics = viewModel::onToggleHaptics,
            onToggleMemoryBar = viewModel::onToggleMemoryBar,
            onSelectPrecision = viewModel::onSelectPrecision
        )
    }
}

@Composable
private fun CalculatorTopBar(
    isScientificMode: Boolean,
    showSciToggle: Boolean,
    showHistoryIcon: Boolean,
    hasHistory: Boolean,
    onToggleScientific: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenHistory: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // KayTee brand wordmark + accent dot
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Text(
                text = "KayTee",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                letterSpacing = (-0.5).sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (showSciToggle) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isScientificMode) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleScientific)
                        .testTag("mode_badge_toggle")
                        .semantics {
                            contentDescription = if (isScientificMode) "Switch to standard mode" else "Switch to scientific mode"
                        }
                ) {
                    Text(
                        text = if (isScientificMode) "SCI" else "STD",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isScientificMode) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Action icons (48dp touch targets)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showSciToggle) {
                IconButton(
                    onClick = onToggleScientific,
                    modifier = Modifier.testTag("toggle_scientific_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Functions,
                        contentDescription = stringResource(R.string.cd_toggle_scientific),
                        tint = if (isScientificMode) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            IconButton(
                onClick = onOpenThemes,
                modifier = Modifier.testTag("open_themes_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = stringResource(R.string.cd_themes),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (showHistoryIcon) {
                IconButton(
                    onClick = onOpenHistory,
                    modifier = Modifier.testTag("open_history_button")
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = stringResource(R.string.cd_history),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        if (hasHistory) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                }
            }
        }
    }
}
