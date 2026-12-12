package com.example.ioscalculator.model

import java.math.BigDecimal
import java.math.MathContext
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class Operation {
    ADD, SUBTRACT, MULTIPLY, DIVIDE
}

data class CalculatorState(
    val displayValue: String = "0",
    val accumulator: BigDecimal? = null,
    val pendingOperation: Operation? = null,
    val isEnteringNewNumber: Boolean = true,
    val showClear: Boolean = false, // false = AC, true = C
    val lastOperation: Operation? = null,
    val lastOperand: BigDecimal? = null,
    val isError: Boolean = false
)

class CalculatorEngine {

    private var state = CalculatorState()

    fun getState(): CalculatorState = state

    fun inputDigit(digit: Char): CalculatorState {
        if (state.isError) {
            state = CalculatorState(displayValue = digit.toString(), isEnteringNewNumber = false, showClear = true)
            return state
        }

        val currentDisplay = if (state.isEnteringNewNumber) "" else state.displayValue.replace(",", "")
        if (currentDisplay.replace(".", "").replace("-", "").length >= 9) {
            return state
        }

        val newDisplay = if (currentDisplay == "0") digit.toString() else currentDisplay + digit
        state = state.copy(
            displayValue = formatNumber(newDisplay),
            isEnteringNewNumber = false,
            showClear = true
        )
        return state
    }

    fun inputDecimal(): CalculatorState {
        if (state.isError) {
            state = CalculatorState(displayValue = "0.", isEnteringNewNumber = false, showClear = true)
            return state
        }

        val rawDisplay = if (state.isEnteringNewNumber) "0" else state.displayValue.replace(",", "")
        if (!rawDisplay.contains(".")) {
            val newDisplay = "$rawDisplay."
            state = state.copy(
                displayValue = formatNumber(newDisplay),
                isEnteringNewNumber = false,
                showClear = true
            )
        }
        return state
    }

    fun inputOperation(op: Operation): CalculatorState {
        if (state.isError) return state

        val currentVal = parseDisplay(state.displayValue)

        if (state.accumulator != null && state.pendingOperation != null && !state.isEnteringNewNumber) {
            val result = calculate(state.accumulator!!, currentVal, state.pendingOperation!!)
            if (result == null) {
                state = state.copy(displayValue = "Error", isError = true, accumulator = null, pendingOperation = null)
                return state
            }
            state = state.copy(
                displayValue = formatNumber(result),
                accumulator = result,
                pendingOperation = op,
                isEnteringNewNumber = true,
                lastOperation = null,
                lastOperand = null
            )
        } else {
            state = state.copy(
                accumulator = currentVal,
                pendingOperation = op,
                isEnteringNewNumber = true,
                lastOperation = null,
                lastOperand = null
            )
        }
        return state
    }

    fun inputEquals(): CalculatorState {
        if (state.isError) return state

        val currentVal = parseDisplay(state.displayValue)

        if (state.pendingOperation != null && state.accumulator != null) {
            val op = state.pendingOperation!!
            val result = calculate(state.accumulator!!, currentVal, op)
            if (result == null) {
                state = state.copy(displayValue = "Error", isError = true, accumulator = null, pendingOperation = null)
                return state
            }
            state = state.copy(
                displayValue = formatNumber(result),
                accumulator = null,
                pendingOperation = null,
                isEnteringNewNumber = true,
                lastOperation = op,
                lastOperand = currentVal
            )
        } else if (state.lastOperation != null && state.lastOperand != null) {
            val result = calculate(currentVal, state.lastOperand!!, state.lastOperation!!)
            if (result == null) {
                state = state.copy(displayValue = "Error", isError = true)
                return state
            }
            state = state.copy(
                displayValue = formatNumber(result),
                isEnteringNewNumber = true
            )
        }
        return state
    }

    fun inputClear(): CalculatorState {
        state = if (state.showClear && !state.isError) {
            state.copy(displayValue = "0", isEnteringNewNumber = true, showClear = false)
        } else {
            CalculatorState()
        }
        return state
    }

    fun toggleSign(): CalculatorState {
        if (state.isError || state.displayValue == "0") return state

        val currentVal = parseDisplay(state.displayValue)
        val toggled = currentVal.negate()
        state = state.copy(displayValue = formatNumber(toggled))
        return state
    }

    fun inputPercentage(): CalculatorState {
        if (state.isError) return state

        val currentVal = parseDisplay(state.displayValue)
        val result = if (state.accumulator != null && state.pendingOperation != null) {
            state.accumulator!!.multiply(currentVal).divide(BigDecimal(100), MathContext.DECIMAL64)
        } else {
            currentVal.divide(BigDecimal(100), MathContext.DECIMAL64)
        }
        state = state.copy(displayValue = formatNumber(result))
        return state
    }

    fun backspace(): CalculatorState {
        if (state.isError || state.isEnteringNewNumber) return state

        val raw = state.displayValue.replace(",", "")
        if (raw.length <= 1 || (raw.length == 2 && raw.startsWith("-"))) {
            state = state.copy(displayValue = "0", isEnteringNewNumber = true, showClear = false)
        } else {
            val trimmed = raw.substring(0, raw.length - 1)
            state = state.copy(displayValue = formatNumber(trimmed))
        }
        return state
    }

    private fun parseDisplay(display: String): BigDecimal {
        val clean = display.replace(",", "")
        return try {
            BigDecimal(clean)
        } catch (e: Exception) {
            BigDecimal.ZERO
        }
    }

    private fun calculate(op1: BigDecimal, op2: BigDecimal, operation: Operation): BigDecimal? {
        return try {
            when (operation) {
                Operation.ADD -> op1.add(op2)
                Operation.SUBTRACT -> op1.subtract(op2)
                Operation.MULTIPLY -> op1.multiply(op2)
                Operation.DIVIDE -> {
                    if (op2.compareTo(BigDecimal.ZERO) == 0) null
                    else op1.divide(op2, MathContext.DECIMAL64)
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun formatNumber(bd: BigDecimal): String {
        val stripZeros = bd.stripTrailingZeros()
        return formatNumber(stripZeros.toPlainString())
    }

    private fun formatNumber(str: String): String {
        if (str == "Error") return "Error"
        if (str.isEmpty()) return "0"

        val hasTrailingDot = str.endsWith(".")
        val parts = str.split(".")
        val integerPartStr = parts[0].replace(",", "")
        val decimalPartStr = if (parts.size > 1) parts[1] else null

        val formattedInt = try {
            val bd = BigDecimal(integerPartStr.ifEmpty { "0" })
            val formatter = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
            formatter.format(bd)
        } catch (e: Exception) {
            integerPartStr
        }

        return when {
            hasTrailingDot -> "$formattedInt."
            decimalPartStr != null -> "$formattedInt.$decimalPartStr"
            else -> formattedInt
        }
    }
}
