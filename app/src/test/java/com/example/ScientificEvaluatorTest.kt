package com.example

import com.example.engine.EvalErrorType
import com.example.engine.EvalResult
import com.example.engine.ScientificEvaluator
import com.example.ui.theme.AngleMode
import com.example.ui.theme.PrecisionMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.E
import kotlin.math.PI

class ScientificEvaluatorTest {

    private fun evalSuccess(
        expr: String,
        angleMode: AngleMode = AngleMode.DEG,
        precision: PrecisionMode = PrecisionMode.AUTO
    ): EvalResult.Success {
        val result = ScientificEvaluator.evaluate(expr, angleMode, precision, isPreview = false)
        assertTrue("Expected success for '$expr' but got $result", result is EvalResult.Success)
        return result as EvalResult.Success
    }

    @Test
    fun basicArithmeticAndPrecedence() {
        assertEquals("14", evalSuccess("2+3×4").formatted)
        assertEquals("20", evalSuccess("(2+3)×4").formatted)
        assertEquals("0.3", evalSuccess("0.1+0.2").formatted)
        assertEquals("1,000,000", evalSuccess("1000×1000").formatted)
        assertEquals("-5", evalSuccess("3−8").formatted)
    }

    @Test
    fun smartPercentages() {
        assertEquals("110", evalSuccess("100+10%").formatted)
        assertEquals("90", evalSuccess("100−10%").formatted)
        assertEquals("0.5", evalSuccess("50%").formatted)
        assertEquals("20", evalSuccess("200×10%").formatted)
    }

    @Test
    fun trigonometricModesAndPrecision() {
        assertEquals("0.5", evalSuccess("sin(30)", AngleMode.DEG).formatted)
        assertEquals("0", evalSuccess("sin(180)", AngleMode.DEG).formatted)
        assertEquals("0", evalSuccess("cos(90)", AngleMode.DEG).formatted)
        assertEquals("1", evalSuccess("tan(45)", AngleMode.DEG).formatted)
        assertEquals("30", evalSuccess("sin⁻¹(0.5)", AngleMode.DEG).formatted)
        assertEquals("1", evalSuccess("sin(π÷2)", AngleMode.RAD).formatted)
        assertEquals("1", evalSuccess("sin(100)", AngleMode.GRAD).formatted)
        val tan90 = ScientificEvaluator.evaluate("tan(90)", AngleMode.DEG)
        assertEquals(EvalResult.Error(EvalErrorType.DOMAIN_ERROR), tan90)
    }

    @Test
    fun scientificFunctionsAndImplicitMultiplication() {
        assertEquals("120", evalSuccess("5!").formatted)
        assertEquals("1", evalSuccess("0!").formatted)
        assertEquals("3", evalSuccess("3ʸ√27").formatted)
        assertEquals("1,000", evalSuccess("10^(3)").formatted)
        assertEquals(E * E, evalSuccess("e^(2)").value, 1e-9)
        assertEquals("2", evalSuccess("log(100)").formatted)
        assertEquals("1", evalSuccess("ln(e)").formatted)
        assertEquals(2 * PI, evalSuccess("2π").value, 1e-9)
        assertEquals("14", evalSuccess("2(3+4)").formatted)
        assertEquals("2", evalSuccess("17mod5").formatted)
        assertEquals("5", evalSuccess("abs(−5)").formatted)
        assertEquals("9", evalSuccess("sqrt(81)").formatted)
    }

    @Test
    fun errorsAreHandledCleanly() {
        assertEquals(
            EvalResult.Error(EvalErrorType.DIVIDE_BY_ZERO),
            ScientificEvaluator.evaluate("8÷0")
        )
        assertEquals(
            EvalResult.Error(EvalErrorType.DOMAIN_ERROR),
            ScientificEvaluator.evaluate("ln(−2)")
        )
        assertEquals(
            EvalResult.Error(EvalErrorType.DOMAIN_ERROR),
            ScientificEvaluator.evaluate("sqrt(−4)")
        )
        assertEquals(
            EvalResult.Error(EvalErrorType.DOMAIN_ERROR),
            ScientificEvaluator.evaluate("(−3)!")
        )
        assertEquals(
            EvalResult.Error(EvalErrorType.OVERFLOW),
            ScientificEvaluator.evaluate("171!")
        )
    }

    @Test
    fun autoBalancingParenthesesAndPrecisionModes() {
        assertEquals("0.5", evalSuccess("sin(30", AngleMode.DEG).formatted)
        assertEquals("3.1416", evalSuccess("π", precision = PrecisionMode.FIXED_4).formatted)
    }
}
