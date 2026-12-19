package com.example.engine

import com.example.ui.theme.AngleMode
import com.example.ui.theme.PrecisionMode
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

sealed interface EvalResult {
    data class Success(val value: Double, val formatted: String) : EvalResult
    data class Error(val type: EvalErrorType) : EvalResult
    data object Incomplete : EvalResult
}

enum class EvalErrorType {
    DIVIDE_BY_ZERO,
    DOMAIN_ERROR,
    SYNTAX_ERROR,
    OVERFLOW
}

private class CalcException(val type: EvalErrorType) : RuntimeException()

object ScientificEvaluator {

    private val trigKeywords = listOf("sin(", "cos(", "tan(", "sin⁻¹(", "cos⁻¹(", "tan⁻¹(")

    fun usesTrig(expression: String): Boolean {
        val lower = expression.lowercase(Locale.US)
        return trigKeywords.any { lower.contains(it) } ||
            Regex("""\b(a?)(sin|cos|tan)\(""").containsMatchIn(lower)
    }

    fun evaluate(
        rawExpression: String,
        angleMode: AngleMode = AngleMode.DEG,
        precisionMode: PrecisionMode = PrecisionMode.AUTO,
        isPreview: Boolean = false
    ): EvalResult {
        val trimmed = rawExpression.trim()
        if (trimmed.isEmpty()) return EvalResult.Incomplete

        // Normalize visual symbols to canonical parser tokens
        var normalized = trimmed
            .replace(",", "")
            .replace("−", "-")
            .replace("–", "-")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("·", "*")
            .replace("²", "^2")
            .replace("sin⁻¹", "asin")
            .replace("cos⁻¹", "acos")
            .replace("tan⁻¹", "atan")
            .replace("sinh⁻¹", "asinh")
            .replace("cosh⁻¹", "acosh")
            .replace("tanh⁻¹", "atanh")
            .replace("ʸ√", "#") // binary infix nth-root: left # right = right^(1/left)
            .replace("mod", "%m") // distinguish modulo from percentage
            .replace("MOD", "%m")
            .replace(" ", "")

        if (isPreview && isTrailingIncomplete(normalized)) {
            return EvalResult.Incomplete
        }

        // Auto-balance unclosed parentheses
        val openCount = normalized.count { it == '(' }
        val closeCount = normalized.count { it == ')' }
        if (openCount > closeCount) {
            normalized += ")".repeat(openCount - closeCount)
        } else if (closeCount > openCount) {
            return if (isPreview) EvalResult.Incomplete else EvalResult.Error(EvalErrorType.SYNTAX_ERROR)
        }

        return try {
            val tokens = tokenize(normalized)
            if (tokens.isEmpty()) return EvalResult.Incomplete
            val parser = Parser(tokens, angleMode)
            val result = parser.parseExpression()
            if (parser.hasMore()) {
                return if (isPreview) EvalResult.Incomplete else EvalResult.Error(EvalErrorType.SYNTAX_ERROR)
            }
            if (result.isNaN()) {
                return EvalResult.Error(EvalErrorType.DOMAIN_ERROR)
            }
            if (result.isInfinite()) {
                return EvalResult.Error(EvalErrorType.OVERFLOW)
            }
            val cleaned = snapPrecisionArtifacts(result)
            EvalResult.Success(
                value = cleaned,
                formatted = formatNumber(cleaned, precisionMode)
            )
        } catch (e: CalcException) {
            if (isPreview && e.type == EvalErrorType.SYNTAX_ERROR) {
                EvalResult.Incomplete
            } else {
                EvalResult.Error(e.type)
            }
        } catch (_: Exception) {
            if (isPreview) EvalResult.Incomplete else EvalResult.Error(EvalErrorType.SYNTAX_ERROR)
        }
    }

    private fun isTrailingIncomplete(expr: String): Boolean {
        if (expr.isEmpty()) return true
        val last = expr.last()
        return last in charArrayOf('+', '-', '*', '/', '^', '(', '#', '√', '∛') ||
            expr.endsWith("%m")
    }

    fun formatNumber(value: Double, precisionMode: PrecisionMode = PrecisionMode.AUTO): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val cleaned = snapPrecisionArtifacts(value)
        val absVal = abs(cleaned)
        if (absVal == 0.0) return "0"

        // Use scientific notation for extreme magnitudes
        val useScientific = absVal >= 1e12 || (absVal > 0 && absVal < 1e-7)
        if (useScientific) {
            val maxFrac = precisionMode.maxDecimals ?: 6
            val pattern = buildString {
                append("0")
                if (maxFrac > 0) {
                    append(".")
                    append("#".repeat(maxFrac.coerceAtMost(8)))
                }
                append("E0")
            }
            val df = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
            return df.format(cleaned).replace("E", "E")
        }

        val bd = BigDecimal.valueOf(cleaned)
        val rounded = when (precisionMode) {
            PrecisionMode.AUTO -> bd.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
            else -> {
                val scale = precisionMode.maxDecimals ?: 10
                bd.setScale(scale, RoundingMode.HALF_UP).stripTrailingZeros()
            }
        }

        val plain = rounded.toPlainString()
        val parts = plain.split('.')
        val intPartRaw = parts[0]
        val isNeg = intPartRaw.startsWith("-")
        val digits = if (isNeg) intPartRaw.substring(1) else intPartRaw
        val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
        val signedInt = if (isNeg) "-$grouped" else grouped
        return if (parts.size > 1 && parts[1].isNotEmpty()) {
            "$signedInt.${parts[1]}"
        } else {
            signedInt
        }
    }

    fun formatDisplayExpression(expression: String): String {
        if (expression.isEmpty()) return ""
        // Add grouping commas to standalone integer segments (not after decimal point)
        val sb = StringBuilder()
        var i = 0
        while (i < expression.length) {
            val c = expression[i]
            if (c.isDigit() || c == '.') {
                val start = i
                var hasDot = false
                while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
                    if (expression[i] == '.') hasDot = true
                    i++
                }
                val numStr = expression.substring(start, i)
                val dotIdx = numStr.indexOf('.')
                if (dotIdx == -1 && !hasDot) {
                    sb.append(numStr.reversed().chunked(3).joinToString(",").reversed())
                } else if (dotIdx > 0) {
                    val intPart = numStr.substring(0, dotIdx)
                    val fracPart = numStr.substring(dotIdx)
                    sb.append(intPart.reversed().chunked(3).joinToString(",").reversed())
                    sb.append(fracPart)
                } else {
                    sb.append(numStr)
                }
            } else {
                sb.append(c)
                i++
            }
        }
        return sb.toString()
    }

    private fun snapPrecisionArtifacts(value: Double): Double {
        if (!value.isFinite()) return value
        if (abs(value) < 1e-12) return 0.0
        val nearestInt = round(value)
        if (abs(value) < 1e12 && abs(value - nearestInt) < 1e-11) {
            return if (nearestInt == 0.0) 0.0 else nearestInt
        }
        return value
    }

    // ---- Tokenizer ----

    private sealed interface Token {
        data class Number(val value: Double) : Token
        data class Ident(val name: String) : Token // constants or functions
        data class Op(val symbol: String) : Token // +, -, *, /, ^, #, %m
        data object LParen : Token
        data object RParen : Token
        data object Percent : Token // postfix %
        data object Factorial : Token // postfix !
        data object SqrtPrefix : Token // prefix √
        data object CbrtPrefix : Token // prefix ∛
    }

    private fun tokenize(input: String): List<Token> {
        val raw = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') dotCount++
                        i++
                    }
                    // Handle scientific notation like 1.5E-3 or 2E+5
                    if (i < input.length && (input[i] == 'E' || input[i] == 'e')) {
                        val next = input.getOrNull(i + 1)
                        val nextNext = input.getOrNull(i + 2)
                        val isSciExp = (next != null && next.isDigit()) ||
                            ((next == '+' || next == '-') && nextNext != null && nextNext.isDigit())
                        if (isSciExp) {
                            i++
                            if (input[i] == '+' || input[i] == '-') i++
                            while (i < input.length && input[i].isDigit()) i++
                        }
                    }
                    if (dotCount > 1) throw CalcException(EvalErrorType.SYNTAX_ERROR)
                    val numStr = input.substring(start, i)
                    val value = numStr.toDoubleOrNull() ?: throw CalcException(EvalErrorType.SYNTAX_ERROR)
                    raw.add(Token.Number(value))
                }
                ch == 'π' -> {
                    raw.add(Token.Ident("pi"))
                    i++
                }
                ch == '(' -> {
                    raw.add(Token.LParen)
                    i++
                }
                ch == ')' -> {
                    raw.add(Token.RParen)
                    i++
                }
                ch == '+' -> {
                    raw.add(Token.Op("+"))
                    i++
                }
                ch == '-' -> {
                    raw.add(Token.Op("-"))
                    i++
                }
                ch == '*' -> {
                    raw.add(Token.Op("*"))
                    i++
                }
                ch == '/' -> {
                    raw.add(Token.Op("/"))
                    i++
                }
                ch == '^' -> {
                    raw.add(Token.Op("^"))
                    i++
                }
                ch == '#' -> {
                    raw.add(Token.Op("#"))
                    i++
                }
                ch == '%' -> {
                    if (input.getOrNull(i + 1) == 'm') {
                        raw.add(Token.Op("%m"))
                        i += 2
                    } else {
                        raw.add(Token.Percent)
                        i++
                    }
                }
                ch == '!' -> {
                    raw.add(Token.Factorial)
                    i++
                }
                ch == '√' -> {
                    raw.add(Token.SqrtPrefix)
                    i++
                }
                ch == '∛' -> {
                    raw.add(Token.CbrtPrefix)
                    i++
                }
                ch.isLetter() -> {
                    val start = i
                    while (i < input.length && input[i].isLetter()) i++
                    val name = input.substring(start, i).lowercase(Locale.US)
                    // Handle glued constant 'e' before a function like "esin(" -> "e", "sin("
                    if (name.length > 1 && name.startsWith("e") && name != "exp") {
                        raw.add(Token.Ident("e"))
                        raw.add(Token.Ident(name.substring(1)))
                    } else {
                        raw.add(Token.Ident(name))
                    }
                }
                else -> throw CalcException(EvalErrorType.SYNTAX_ERROR)
            }
        }

        // Insert implicit multiplication tokens where mathematically implied
        val out = mutableListOf<Token>()
        for (idx in raw.indices) {
            val token = raw[idx]
            if (out.isNotEmpty()) {
                val prev = out.last()
                val prevIsValue = prev is Token.Number ||
                    prev is Token.RParen ||
                    prev is Token.Percent ||
                    prev is Token.Factorial ||
                    (prev is Token.Ident && (prev.name == "pi" || prev.name == "e"))
                val curStartsValue = token is Token.Number ||
                    token is Token.LParen ||
                    token is Token.SqrtPrefix ||
                    token is Token.CbrtPrefix ||
                    token is Token.Ident
                if (prevIsValue && curStartsValue) {
                    out.add(Token.Op("*"))
                }
            }
            out.add(token)
        }
        return out
    }

    // ---- Recursive Descent Parser ----

    private class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode
    ) {
        private var pos = 0

        fun hasMore(): Boolean = pos < tokens.size
        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        /**
         * Additive expressions with smart calculator percentage:
         *  `a + b%` => `a + (a * b / 100)`
         *  `a - b%` => `a - (a * b / 100)`
         */
        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.symbol == "+" || t.symbol == "-")) {
                    consume()
                    val (right, isPercentLiteral) = parseTermWithPercentFlag()
                    val effectiveRight = if (isPercentLiteral) {
                        left * right / 100.0
                    } else {
                        right
                    }
                    left = if (t.symbol == "+") left + effectiveRight else left - effectiveRight
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            val (value, isPercent) = parseTermWithPercentFlag()
            return if (isPercent) value / 100.0 else value
        }

        private fun parseTermWithPercentFlag(): Pair<Double, Boolean> {
            val startPos = pos
            val firstUnary = parseUnaryWithPercentFlag()
            val next = peek()
            // If immediately followed by * / %m, resolve whole term normally (no smart +/- percent)
            if (next is Token.Op && (next.symbol == "*" || next.symbol == "/" || next.symbol == "%m")) {
                pos = startPos
                var left = parseUnary()
                while (true) {
                    val t = peek()
                    if (t is Token.Op && (t.symbol == "*" || t.symbol == "/" || t.symbol == "%m")) {
                        consume()
                        val right = parseUnary()
                        left = when (t.symbol) {
                            "*" -> left * right
                            "/" -> {
                                if (abs(right) == 0.0) throw CalcException(EvalErrorType.DIVIDE_BY_ZERO)
                                left / right
                            }
                            "%m" -> {
                                if (abs(right) == 0.0) throw CalcException(EvalErrorType.DIVIDE_BY_ZERO)
                                left % right
                            }
                            else -> left
                        }
                    } else {
                        break
                    }
                }
                return left to false
            }
            return firstUnary
        }

        private fun parseUnary(): Double {
            val (v, isPct) = parseUnaryWithPercentFlag()
            return if (isPct) v / 100.0 else v
        }

        private fun parseUnaryWithPercentFlag(): Pair<Double, Boolean> {
            val t = peek()
            if (t is Token.Op && t.symbol == "+") {
                consume()
                return parseUnaryWithPercentFlag()
            }
            if (t is Token.Op && t.symbol == "-") {
                consume()
                val (v, isPct) = parseUnaryWithPercentFlag()
                return (-v) to isPct
            }
            return parsePowerWithPercentFlag()
        }

        private fun parsePowerWithPercentFlag(): Pair<Double, Boolean> {
            val (base, baseIsPct) = parsePostfixWithPercentFlag()
            val t = peek()
            if (t is Token.Op && (t.symbol == "^" || t.symbol == "#")) {
                consume()
                val actualBase = if (baseIsPct) base / 100.0 else base
                val exponent = parseUnary()
                val result = if (t.symbol == "^") {
                    if (actualBase < 0.0 && exponent != floorLike(exponent)) {
                        throw CalcException(EvalErrorType.DOMAIN_ERROR)
                    }
                    actualBase.pow(exponent)
                } else {
                    // nth root: actualBase # exponent => exponent ^ (1 / actualBase)
                    if (abs(actualBase) == 0.0) throw CalcException(EvalErrorType.DIVIDE_BY_ZERO)
                    if (exponent < 0.0) {
                        val isOddInt = abs(actualBase - round(actualBase)) < 1e-12 &&
                            (abs(round(actualBase)).toLong() % 2L == 1L)
                        if (isOddInt) {
                            -((-exponent).pow(1.0 / actualBase))
                        } else {
                            throw CalcException(EvalErrorType.DOMAIN_ERROR)
                        }
                    } else {
                        exponent.pow(1.0 / actualBase)
                    }
                }
                return result to false
            }
            return base to baseIsPct
        }

        private fun parsePostfixWithPercentFlag(): Pair<Double, Boolean> {
            var value = parsePrimary()
            var isPct = false
            while (true) {
                when (peek()) {
                    is Token.Percent -> {
                        consume()
                        if (isPct) {
                            value /= 100.0
                        } else {
                            isPct = true
                        }
                    }
                    is Token.Factorial -> {
                        consume()
                        if (isPct) {
                            value /= 100.0
                            isPct = false
                        }
                        value = factorial(value)
                    }
                    else -> break
                }
            }
            return value to isPct
        }

        private fun parsePrimary(): Double {
            val t = peek() ?: throw CalcException(EvalErrorType.SYNTAX_ERROR)
            return when (t) {
                is Token.Number -> {
                    consume()
                    t.value
                }
                is Token.LParen -> {
                    consume()
                    val value = parseExpression()
                    val closing = peek()
                    if (closing !is Token.RParen) throw CalcException(EvalErrorType.SYNTAX_ERROR)
                    consume()
                    value
                }
                is Token.SqrtPrefix -> {
                    consume()
                    val arg = parseUnary()
                    if (arg < 0.0) throw CalcException(EvalErrorType.DOMAIN_ERROR)
                    sqrt(arg)
                }
                is Token.CbrtPrefix -> {
                    consume()
                    val arg = parseUnary()
                    cbrt(arg)
                }
                is Token.Ident -> {
                    consume()
                    when (t.name) {
                        "pi" -> PI
                        "e" -> kotlin.math.E
                        else -> {
                            val arg = if (peek() is Token.LParen) {
                                consume()
                                val inside = parseExpression()
                                val closing = peek()
                                if (closing !is Token.RParen) throw CalcException(EvalErrorType.SYNTAX_ERROR)
                                consume()
                                inside
                            } else {
                                parseUnary()
                            }
                            applyFunction(t.name, arg)
                        }
                    }
                }
                else -> throw CalcException(EvalErrorType.SYNTAX_ERROR)
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            return when (name) {
                "sin" -> {
                    val rad = toRadians(arg)
                    val r = sin(rad)
                    if (abs(r) < 1e-12) 0.0 else r
                }
                "cos" -> {
                    val rad = toRadians(arg)
                    val r = cos(rad)
                    if (abs(r) < 1e-12) 0.0 else r
                }
                "tan" -> {
                    val rad = toRadians(arg)
                    if (abs(cos(rad)) < 1e-12) throw CalcException(EvalErrorType.DOMAIN_ERROR)
                    val r = tan(rad)
                    if (abs(r) < 1e-12) 0.0 else r
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw CalcException(EvalErrorType.DOMAIN_ERROR)
                    fromRadians(asin(arg))
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw CalcException(EvalErrorType.DOMAIN_ERROR)
                    fromRadians(acos(arg))
                }
                "atan" -> fromRadians(atan(arg))
                "sinh" -> sinh(arg)
                "cosh" -> cosh(arg)
                "tanh" -> tanh(arg)
                "asinh" -> asinh(arg)
                "acosh" -> {
                    if (arg < 1.0) throw CalcException(EvalErrorType.DOMAIN_ERROR)
                    acosh(arg)
                }
                "atanh" -> {
                    if (arg <= -1.0 || arg >= 1.0) throw CalcException(EvalErrorType.DOMAIN_ERROR)
                    atanh(arg)
                }
                "ln" -> {
                    if (arg <= 0.0) throw CalcException(EvalErrorType.DOMAIN_ERROR)
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw CalcException(EvalErrorType.DOMAIN_ERROR)
                    log10(arg)
                }
                "sqrt" -> {
                    if (arg < 0.0) throw CalcException(EvalErrorType.DOMAIN_ERROR)
                    sqrt(arg)
                }
                "cbrt" -> cbrt(arg)
                "abs" -> abs(arg)
                "exp" -> exp(arg)
                "tenpow" -> 10.0.pow(arg)
                else -> throw CalcException(EvalErrorType.SYNTAX_ERROR)
            }
        }

        private fun toRadians(angle: Double): Double = when (angleMode) {
            AngleMode.DEG -> angle * PI / 180.0
            AngleMode.RAD -> angle
            AngleMode.GRAD -> angle * PI / 200.0
        }

        private fun fromRadians(rad: Double): Double = when (angleMode) {
            AngleMode.DEG -> rad * 180.0 / PI
            AngleMode.RAD -> rad
            AngleMode.GRAD -> rad * 200.0 / PI
        }

        private fun factorial(n: Double): Double {
            if (n < 0.0 || abs(n - round(n)) > 1e-12) {
                throw CalcException(EvalErrorType.DOMAIN_ERROR)
            }
            val k = round(n).toInt()
            if (k > 170) throw CalcException(EvalErrorType.OVERFLOW)
            var acc = 1.0
            for (i in 2..k) {
                acc *= i
            }
            return acc
        }

        private fun floorLike(v: Double): Double = round(v)
    }
}
