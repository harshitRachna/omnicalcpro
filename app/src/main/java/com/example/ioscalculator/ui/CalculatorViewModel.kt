package com.example.ioscalculator.ui

import androidx.lifecycle.ViewModel
import com.example.ioscalculator.model.CalculatorEngine
import com.example.ioscalculator.model.CalculatorState
import com.example.ioscalculator.model.Operation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CalculatorViewModel : ViewModel() {

    private val engine = CalculatorEngine()
    private val _uiState = MutableStateFlow(engine.getState())
    val uiState: StateFlow<CalculatorState> = _uiState.asStateFlow()

    fun onDigitClick(digit: Char) {
        _uiState.value = engine.inputDigit(digit)
    }

    fun onDecimalClick() {
        _uiState.value = engine.inputDecimal()
    }

    fun onOperationClick(operation: Operation) {
        _uiState.value = engine.inputOperation(operation)
    }

    fun onEqualsClick() {
        _uiState.value = engine.inputEquals()
    }

    fun onClearClick() {
        _uiState.value = engine.inputClear()
    }

    fun onToggleSignClick() {
        _uiState.value = engine.toggleSign()
    }

    fun onPercentageClick() {
        _uiState.value = engine.inputPercentage()
    }

    fun onBackspace() {
        _uiState.value = engine.backspace()
    }
}
