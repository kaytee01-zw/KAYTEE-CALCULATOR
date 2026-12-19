package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculatorPreferencesRepository
import com.example.data.HistoryEntry
import com.example.engine.EvalErrorType
import com.example.engine.EvalResult
import com.example.engine.ScientificEvaluator
import com.example.ui.theme.AngleMode
import com.example.ui.theme.AppearanceMode
import com.example.ui.theme.CalculatorPalette
import com.example.ui.theme.KeyShapeStyle
import com.example.ui.theme.PrecisionMode
import com.example.ui.theme.ThemePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class CalculatorUiState(
    val expression: String = "",
    val lastCompletedExpression: String = "",
    val previewResult: String = "",
    val errorMessage: EvalErrorType? = null,
    val justEvaluated: Boolean = false,
    val isSecondFunction: Boolean = false,
    val isHyperbolic: Boolean = false,
    val memoryValue: Double = 0.0,
    val history: List<HistoryEntry> = emptyList(),
    val preferences: ThemePreferences = ThemePreferences(),
    val showHistorySheet: Boolean = false,
    val showThemeSheet: Boolean = false
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CalculatorPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.themePreferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    val next = state.copy(preferences = prefs)
                    recomputePreview(next)
                }
            }
        }
        viewModelScope.launch {
            repository.memoryValueFlow.collect { mem ->
                _uiState.update { it.copy(memoryValue = mem) }
            }
        }
        viewModelScope.launch {
            repository.historyFlow.collect { items ->
                _uiState.update { it.copy(history = items) }
            }
        }
    }

    // ---- Input Actions ----

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.errorMessage != null) "" else state.expression
            // Prevent multiple leading zeros in a single number segment
            val updated = if (digit == "0" && isStandaloneLeadingZero(base)) {
                base
            } else if (isStandaloneLeadingZero(base) && digit != ".") {
                base.dropLast(1) + digit
            } else {
                base + digit
            }
            recomputePreview(
                state.copy(
                    expression = updated,
                    lastCompletedExpression = if (state.justEvaluated) "" else state.lastCompletedExpression,
                    errorMessage = null,
                    justEvaluated = false
                )
            )
        }
    }

    fun onDecimalPoint() {
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.errorMessage != null) "" else state.expression
            val lastNumberSegment = base.takeLastWhile { it.isDigit() || it == '.' }
            if (lastNumberSegment.contains('.')) return@update state
            val updated = if (lastNumberSegment.isEmpty()) "${base}0." else "$base."
            recomputePreview(
                state.copy(
                    expression = updated,
                    errorMessage = null,
                    justEvaluated = false
                )
            )
        }
    }

    fun onOperator(op: String) {
        _uiState.update { state ->
            val base = if (state.errorMessage != null) "" else state.expression
            if (base.isEmpty()) {
                // Allow unary minus on empty expression
                if (op == "−") {
                    return@update recomputePreview(
                        state.copy(expression = "−", errorMessage = null, justEvaluated = false)
                    )
                }
                return@update state
            }
            val operators = setOf("+", "−", "×", "÷", "^", "ʸ√")
            val lastChar = base.last().toString()
            val updated = when {
                base.endsWith("mod") -> base.dropLast(3) + op
                lastChar in operators -> {
                    // Replace trailing binary operator (keep unary minus after × ÷ ^)
                    if (op == "−" && lastChar in setOf("×", "÷", "^", "ʸ√")) {
                        base + op
                    } else if (base.length >= 2 && lastChar == "−" && base[base.length - 2].toString() in operators) {
                        base.dropLast(2) + op
                    } else {
                        base.dropLast(1) + op
                    }
                }
                else -> base + op
            }
            recomputePreview(
                state.copy(
                    expression = updated,
                    lastCompletedExpression = if (state.justEvaluated) "" else state.lastCompletedExpression,
                    errorMessage = null,
                    justEvaluated = false
                )
            )
        }
    }

    fun onPercent() {
        _uiState.update { state ->
            if (state.expression.isEmpty() || state.errorMessage != null) return@update state
            val last = state.expression.last()
            if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!') {
                recomputePreview(
                    state.copy(
                        expression = state.expression + "%",
                        justEvaluated = false,
                        errorMessage = null
                    )
                )
            } else {
                state
            }
        }
    }

    fun onModulo() {
        _uiState.update { state ->
            if (state.expression.isEmpty() || state.errorMessage != null) return@update state
            val updated = when {
                state.expression.endsWith("mod") -> state.expression
                else -> state.expression + "mod"
            }
            recomputePreview(
                state.copy(expression = updated, justEvaluated = false, errorMessage = null)
            )
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            val expr = if (state.errorMessage != null) "" else state.expression
            if (expr.isEmpty()) {
                return@update recomputePreview(
                    state.copy(expression = "−", justEvaluated = false, errorMessage = null)
                )
            }
            // If expression is a plain negative number, make positive; if positive, negate
            val updated = if (expr.startsWith("−") && !expr.drop(1).any { it in charArrayOf('+', '−', '×', '÷') }) {
                expr.drop(1)
            } else if (!expr.any { it in charArrayOf('+', '−', '×', '÷', '(', ')') }) {
                "−$expr"
            } else if (expr.endsWith("(−")) {
                expr.dropLast(2)
            } else {
                // Wrap trailing number segment with (−...)
                val numTail = expr.takeLastWhile { it.isDigit() || it == '.' }
                if (numTail.isNotEmpty()) {
                    val prefix = expr.dropLast(numTail.length)
                    if (prefix.endsWith("(−")) {
                        prefix.dropLast(2) + numTail
                    } else {
                        "$prefix(−$numTail"
                    }
                } else {
                    "$expr(−"
                }
            }
            recomputePreview(
                state.copy(expression = updated, justEvaluated = false, errorMessage = null)
            )
        }
    }

    fun onSmartParenthesis() {
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.errorMessage != null) "" else state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val last = base.lastOrNull()
            val shouldClose = openCount > closeCount &&
                last != null &&
                (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!' || last == '%' || last == '²')
            val updated = base + if (shouldClose) ")" else "("
            recomputePreview(
                state.copy(
                    expression = updated,
                    justEvaluated = false,
                    errorMessage = null
                )
            )
        }
    }

    fun onOpenParen() = appendToken("(")
    fun onCloseParen() = appendToken(")")

    fun onConstant(symbol: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.errorMessage != null) "" else state.expression
            recomputePreview(
                state.copy(
                    expression = base + symbol,
                    justEvaluated = false,
                    errorMessage = null
                )
            )
        }
    }

    fun onFunctionCall(fnToken: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.errorMessage != null) "" else state.expression
            recomputePreview(
                state.copy(
                    expression = "$base$fnToken(",
                    justEvaluated = false,
                    errorMessage = null
                )
            )
        }
    }

    fun onPostfix(symbol: String) {
        _uiState.update { state ->
            val base = if (state.errorMessage != null) "" else state.expression
            if (base.isEmpty()) return@update state
            val last = base.last()
            if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '²') {
                recomputePreview(
                    state.copy(
                        expression = base + symbol,
                        justEvaluated = false,
                        errorMessage = null
                    )
                )
            } else {
                state
            }
        }
    }

    fun onReciprocal() {
        _uiState.update { state ->
            val base = if (state.errorMessage != null) "" else state.expression
            val updated = if (base.isEmpty()) "1÷(" else "1÷($base)"
            recomputePreview(
                state.copy(expression = updated, justEvaluated = false, errorMessage = null)
            )
        }
    }

    fun onClearAll() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                lastCompletedExpression = "",
                previewResult = "",
                errorMessage = null,
                justEvaluated = false
            )
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            if (state.errorMessage != null) {
                return@update state.copy(
                    expression = "",
                    previewResult = "",
                    errorMessage = null,
                    justEvaluated = false
                )
            }
            if (state.expression.isEmpty()) return@update state

            // Delete whole function tokens cleanly (e.g., "sin⁻¹(", "sinh(", "sin(", "mod")
            val multiTokens = listOf(
                "sinh⁻¹(", "cosh⁻¹(", "tanh⁻¹(",
                "sin⁻¹(", "cos⁻¹(", "tan⁻¹(",
                "asinh(", "acosh(", "atanh(",
                "sinh(", "cosh(", "tanh(",
                "sqrt(", "cbrt(", "abs(", "log(",
                "sin(", "cos(", "tan(", "ln(", "exp(",
                "mod", "ʸ√", "10^(", "e^("
            )
            val matched = multiTokens.firstOrNull { state.expression.endsWith(it) }
            val updated = if (matched != null) {
                state.expression.dropLast(matched.length)
            } else {
                state.expression.dropLast(1)
            }

            recomputePreview(
                state.copy(
                    expression = updated,
                    justEvaluated = false,
                    errorMessage = null
                )
            )
        }
    }

    fun onEquals() {
        val current = _uiState.value
        if (current.expression.isBlank()) return

        when (
            val eval = ScientificEvaluator.evaluate(
                rawExpression = current.expression,
                angleMode = current.preferences.angleMode,
                precisionMode = current.preferences.precisionMode,
                isPreview = false
            )
        ) {
            is EvalResult.Success -> {
                val entry = HistoryEntry(
                    id = UUID.randomUUID().toString(),
                    expression = current.expression,
                    result = eval.formatted,
                    rawResult = eval.value,
                    angleMode = current.preferences.angleMode,
                    timestampMillis = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + current.history.take(99)
                val rawPlain = eval.formatted.replace(",", "")
                _uiState.update { state ->
                    state.copy(
                        expression = rawPlain,
                        lastCompletedExpression = current.expression,
                        previewResult = "",
                        errorMessage = null,
                        justEvaluated = true,
                        history = updatedHistory
                    )
                }
                viewModelScope.launch {
                    repository.saveHistory(updatedHistory)
                }
            }
            is EvalResult.Error -> {
                _uiState.update { state ->
                    state.copy(
                        errorMessage = eval.type,
                        previewResult = "",
                        justEvaluated = false
                    )
                }
            }
            EvalResult.Incomplete -> {
                _uiState.update { state ->
                    state.copy(errorMessage = EvalErrorType.SYNTAX_ERROR)
                }
            }
        }
    }

    // ---- Scientific Toggle & Memory Actions ----

    fun onToggleScientificMode() {
        updatePrefs { it.copy(isScientificMode = !it.isScientificMode) }
    }

    fun onSetScientificMode(enabled: Boolean) {
        updatePrefs { it.copy(isScientificMode = enabled) }
    }

    fun onToggleSecondFunction() {
        _uiState.update { it.copy(isSecondFunction = !it.isSecondFunction) }
    }

    fun onToggleHyperbolic() {
        _uiState.update { it.copy(isHyperbolic = !it.isHyperbolic) }
    }

    fun onCycleAngleMode() {
        updatePrefs { it.copy(angleMode = it.angleMode.next()) }
    }

    fun onMemoryClear() {
        _uiState.update { it.copy(memoryValue = 0.0) }
        viewModelScope.launch { repository.saveMemoryValue(0.0) }
    }

    fun onMemoryRecall() {
        val state = _uiState.value
        val formatted = ScientificEvaluator.formatNumber(
            state.memoryValue,
            state.preferences.precisionMode
        ).replace(",", "")
        _uiState.update { s ->
            val base = if (s.justEvaluated || s.errorMessage != null) "" else s.expression
            recomputePreview(
                s.copy(
                    expression = base + formatted,
                    justEvaluated = false,
                    errorMessage = null
                )
            )
        }
    }

    fun onMemoryAdd() = mutateMemory(add = true)
    fun onMemorySubtract() = mutateMemory(add = false)

    private fun mutateMemory(add: Boolean) {
        val state = _uiState.value
        val value = currentNumericValue(state) ?: return
        val updated = if (add) state.memoryValue + value else state.memoryValue - value
        _uiState.update { it.copy(memoryValue = updated) }
        viewModelScope.launch { repository.saveMemoryValue(updated) }
    }

    private fun currentNumericValue(state: CalculatorUiState): Double? {
        if (state.expression.isBlank()) return null
        return when (
            val eval = ScientificEvaluator.evaluate(
                rawExpression = state.expression,
                angleMode = state.preferences.angleMode,
                precisionMode = state.preferences.precisionMode,
                isPreview = false
            )
        ) {
            is EvalResult.Success -> eval.value
            else -> null
        }
    }

    // ---- History & Sheets ----

    fun setHistorySheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showHistorySheet = visible) }
    }

    fun setThemeSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showThemeSheet = visible) }
    }

    fun onSelectHistoryResult(entry: HistoryEntry) {
        val clean = entry.result.replace(",", "")
        _uiState.update { state ->
            recomputePreview(
                state.copy(
                    expression = clean,
                    lastCompletedExpression = entry.expression,
                    errorMessage = null,
                    justEvaluated = true,
                    showHistorySheet = false
                )
            )
        }
    }

    fun onSelectHistoryExpression(entry: HistoryEntry) {
        _uiState.update { state ->
            recomputePreview(
                state.copy(
                    expression = entry.expression,
                    lastCompletedExpression = "",
                    errorMessage = null,
                    justEvaluated = false,
                    showHistorySheet = false
                )
            )
        }
    }

    fun onDeleteHistoryEntry(id: String) {
        val updated = _uiState.value.history.filterNot { it.id == id }
        _uiState.update { it.copy(history = updated) }
        viewModelScope.launch { repository.saveHistory(updated) }
    }

    fun onClearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
        viewModelScope.launch { repository.saveHistory(emptyList()) }
    }

    // ---- Theme Customization ----

    fun onSelectPalette(palette: CalculatorPalette) {
        updatePrefs { it.copy(palette = palette, useDynamicColor = false) }
    }

    fun onSelectAppearance(mode: AppearanceMode) {
        updatePrefs { it.copy(appearanceMode = mode) }
    }

    fun onSelectKeyShape(shape: KeyShapeStyle) {
        updatePrefs { it.copy(keyShapeStyle = shape) }
    }

    fun onToggleDynamicColor(enabled: Boolean) {
        updatePrefs { it.copy(useDynamicColor = enabled) }
    }

    fun onToggleHaptics(enabled: Boolean) {
        updatePrefs { it.copy(hapticsEnabled = enabled) }
    }

    fun onToggleMemoryBar(enabled: Boolean) {
        updatePrefs { it.copy(showMemoryBar = enabled) }
    }

    fun onSelectPrecision(mode: PrecisionMode) {
        updatePrefs { it.copy(precisionMode = mode) }
    }

    // ---- Helpers ----

    private fun appendToken(token: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.errorMessage != null) "" else state.expression
            recomputePreview(
                state.copy(
                    expression = base + token,
                    justEvaluated = false,
                    errorMessage = null
                )
            )
        }
    }

    private fun isStandaloneLeadingZero(expr: String): Boolean {
        if (expr == "0") return true
        if (expr.length >= 2 && expr.endsWith("0")) {
            val before = expr[expr.length - 2]
            return !before.isDigit() && before != '.'
        }
        return false
    }

    private fun updatePrefs(transform: (ThemePreferences) -> ThemePreferences) {
        _uiState.update { state ->
            val updated = transform(state.preferences)
            recomputePreview(state.copy(preferences = updated))
        }
        viewModelScope.launch {
            repository.updatePreferences(transform)
        }
    }

    private fun recomputePreview(state: CalculatorUiState): CalculatorUiState {
        if (state.justEvaluated || state.expression.isBlank() || state.errorMessage != null) {
            return state.copy(previewResult = "")
        }
        // Don't clutter preview if expression is just a plain number
        val plainNumeric = state.expression.all { it.isDigit() || it == '.' || it == '−' }
        if (plainNumeric) {
            return state.copy(previewResult = "")
        }
        return when (
            val result = ScientificEvaluator.evaluate(
                rawExpression = state.expression,
                angleMode = state.preferences.angleMode,
                precisionMode = state.preferences.precisionMode,
                isPreview = true
            )
        ) {
            is EvalResult.Success -> state.copy(previewResult = result.formatted)
            else -> state.copy(previewResult = "")
        }
    }
}
