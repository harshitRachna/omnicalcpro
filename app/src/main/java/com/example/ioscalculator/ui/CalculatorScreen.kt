package com.example.ioscalculator.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ioscalculator.model.CalculatorState
import com.example.ioscalculator.model.Operation
import com.example.ioscalculator.ui.theme.FunctionButtonBg
import com.example.ioscalculator.ui.theme.FunctionButtonPressed
import com.example.ioscalculator.ui.theme.FunctionButtonText
import com.example.ioscalculator.ui.theme.IosCalculatorTheme
import com.example.ioscalculator.ui.theme.NumberButtonBg
import com.example.ioscalculator.ui.theme.NumberButtonPressed
import com.example.ioscalculator.ui.theme.NumberButtonText
import com.example.ioscalculator.ui.theme.OperatorButtonActiveBg
import com.example.ioscalculator.ui.theme.OperatorButtonActiveText
import com.example.ioscalculator.ui.theme.OperatorButtonBg
import com.example.ioscalculator.ui.theme.OperatorButtonPressed
import com.example.ioscalculator.ui.theme.OperatorButtonText

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CalculatorContent(
        state = state,
        onDigitClick = viewModel::onDigitClick,
        onDecimalClick = viewModel::onDecimalClick,
        onOperationClick = viewModel::onOperationClick,
        onEqualsClick = viewModel::onEqualsClick,
        onClearClick = viewModel::onClearClick,
        onToggleSignClick = viewModel::onToggleSignClick,
        onPercentageClick = viewModel::onPercentageClick,
        onBackspace = viewModel::onBackspace
    )
}

@Composable
fun CalculatorContent(
    state: CalculatorState,
    onDigitClick: (Char) -> Unit,
    onDecimalClick: () -> Unit,
    onOperationClick: (Operation) -> Unit,
    onEqualsClick: () -> Unit,
    onClearClick: () -> Unit,
    onToggleSignClick: () -> Unit,
    onPercentageClick: () -> Unit,
    onBackspace: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val isTablet = maxWidth >= 600.dp
        val horizontalPadding = if (isTablet) 28.dp else 16.dp
        val verticalPadding = if (isTablet) 24.dp else 24.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalArrangement = Arrangement.Bottom
        ) {
            // Display Section
            val fontSize = when {
                state.displayValue.length <= 6 -> if (isTablet) 104.sp else 76.sp
                state.displayValue.length == 7 -> if (isTablet) 88.sp else 64.sp
                state.displayValue.length == 8 -> if (isTablet) 72.sp else 54.sp
                else -> if (isTablet) 58.sp else 44.sp
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            if (kotlin.math.abs(dragAmount) > 20) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onBackspace()
                            }
                        }
                    },
                contentAlignment = Alignment.BottomEnd
            ) {
                Text(
                    text = state.displayValue,
                    color = Color.White,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isTablet) {
                TabletProGrid(
                    state = state,
                    onDigitClick = onDigitClick,
                    onDecimalClick = onDecimalClick,
                    onOperationClick = onOperationClick,
                    onEqualsClick = onEqualsClick,
                    onClearClick = onClearClick,
                    onToggleSignClick = onToggleSignClick,
                    onPercentageClick = onPercentageClick
                )
            } else {
                PhoneGrid(
                    state = state,
                    onDigitClick = onDigitClick,
                    onDecimalClick = onDecimalClick,
                    onOperationClick = onOperationClick,
                    onEqualsClick = onEqualsClick,
                    onClearClick = onClearClick,
                    onToggleSignClick = onToggleSignClick,
                    onPercentageClick = onPercentageClick
                )
            }
        }
    }
}

// Full-Width Tablet 10-Column Keypad Layout
@Composable
private fun TabletProGrid(
    state: CalculatorState,
    onDigitClick: (Char) -> Unit,
    onDecimalClick: () -> Unit,
    onOperationClick: (Operation) -> Unit,
    onEqualsClick: () -> Unit,
    onClearClick: () -> Unit,
    onToggleSignClick: () -> Unit,
    onPercentageClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val buttonSpacing = 12.dp
    val buttonHeight = 72.dp

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(buttonSpacing)
    ) {
        // Row 1
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalculatorButton("(", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton(")", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("mc", ButtonType.MEMORY, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("m+", ButtonType.MEMORY, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("m-", ButtonType.MEMORY, height = buttonHeight, modifier = Modifier.weight(1f)) {}

            CalculatorButton(if (state.showClear) "C" else "AC", ButtonType.FUNCTION, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onClearClick()
            }
            CalculatorButton("⁺/₋", ButtonType.FUNCTION, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onToggleSignClick()
            }
            CalculatorButton("%", ButtonType.FUNCTION, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onPercentageClick()
            }
            CalculatorButton("÷", ButtonType.OPERATOR, isActive = state.pendingOperation == Operation.DIVIDE && state.isEnteringNewNumber, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onOperationClick(Operation.DIVIDE)
            }
        }
        // Row 2
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalculatorButton("Rad", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("x²", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("x³", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("xʸ", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("eˣ", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}

            CalculatorButton("7", ButtonType.NUMBER, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('7')
            }
            CalculatorButton("8", ButtonType.NUMBER, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('8')
            }
            CalculatorButton("9", ButtonType.NUMBER, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('9')
            }
            CalculatorButton("×", ButtonType.OPERATOR, isActive = state.pendingOperation == Operation.MULTIPLY && state.isEnteringNewNumber, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onOperationClick(Operation.MULTIPLY)
            }
        }
        // Row 3
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalculatorButton("1/x", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("√", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("³√", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("ln", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("log", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}

            CalculatorButton("4", ButtonType.NUMBER, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('4')
            }
            CalculatorButton("5", ButtonType.NUMBER, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('5')
            }
            CalculatorButton("6", ButtonType.NUMBER, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('6')
            }
            CalculatorButton("−", ButtonType.OPERATOR, isActive = state.pendingOperation == Operation.SUBTRACT && state.isEnteringNewNumber, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onOperationClick(Operation.SUBTRACT)
            }
        }
        // Row 4
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalculatorButton("sin", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("cos", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("tan", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("e", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("EE", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}

            CalculatorButton("1", ButtonType.NUMBER, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('1')
            }
            CalculatorButton("2", ButtonType.NUMBER, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('2')
            }
            CalculatorButton("3", ButtonType.NUMBER, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('3')
            }
            CalculatorButton("+", ButtonType.OPERATOR, isActive = state.pendingOperation == Operation.ADD && state.isEnteringNewNumber, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onOperationClick(Operation.ADD)
            }
        }
        // Row 5
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalculatorButton("sinh", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("cosh", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("tanh", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("π", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}
            CalculatorButton("Rand", ButtonType.SCIENTIFIC, height = buttonHeight, modifier = Modifier.weight(1f)) {}

            CalculatorButton("0", ButtonType.NUMBER, isWide = true, height = buttonHeight, modifier = Modifier.weight(2f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('0')
            }
            CalculatorButton(".", ButtonType.NUMBER, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDecimalClick()
            }
            CalculatorButton("=", ButtonType.OPERATOR, height = buttonHeight, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onEqualsClick()
            }
        }
    }
}

// Phone Standard 4-Column Layout
@Composable
private fun PhoneGrid(
    state: CalculatorState,
    onDigitClick: (Char) -> Unit,
    onDecimalClick: () -> Unit,
    onOperationClick: (Operation) -> Unit,
    onEqualsClick: () -> Unit,
    onClearClick: () -> Unit,
    onToggleSignClick: () -> Unit,
    onPercentageClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val buttonSpacing = 12.dp

    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalculatorButton(if (state.showClear) "C" else "AC", ButtonType.FUNCTION, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onClearClick()
            }
            CalculatorButton("⁺/₋", ButtonType.FUNCTION, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onToggleSignClick()
            }
            CalculatorButton("%", ButtonType.FUNCTION, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onPercentageClick()
            }
            CalculatorButton("÷", ButtonType.OPERATOR, isActive = state.pendingOperation == Operation.DIVIDE && state.isEnteringNewNumber, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onOperationClick(Operation.DIVIDE)
            }
        }

        Spacer(modifier = Modifier.height(buttonSpacing))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalculatorButton("7", ButtonType.NUMBER, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('7')
            }
            CalculatorButton("8", ButtonType.NUMBER, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('8')
            }
            CalculatorButton("9", ButtonType.NUMBER, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('9')
            }
            CalculatorButton("×", ButtonType.OPERATOR, isActive = state.pendingOperation == Operation.MULTIPLY && state.isEnteringNewNumber, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onOperationClick(Operation.MULTIPLY)
            }
        }

        Spacer(modifier = Modifier.height(buttonSpacing))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalculatorButton("4", ButtonType.NUMBER, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('4')
            }
            CalculatorButton("5", ButtonType.NUMBER, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('5')
            }
            CalculatorButton("6", ButtonType.NUMBER, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('6')
            }
            CalculatorButton("−", ButtonType.OPERATOR, isActive = state.pendingOperation == Operation.SUBTRACT && state.isEnteringNewNumber, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onOperationClick(Operation.SUBTRACT)
            }
        }

        Spacer(modifier = Modifier.height(buttonSpacing))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalculatorButton("1", ButtonType.NUMBER, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('1')
            }
            CalculatorButton("2", ButtonType.NUMBER, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('2')
            }
            CalculatorButton("3", ButtonType.NUMBER, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('3')
            }
            CalculatorButton("+", ButtonType.OPERATOR, isActive = state.pendingOperation == Operation.ADD && state.isEnteringNewNumber, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onOperationClick(Operation.ADD)
            }
        }

        Spacer(modifier = Modifier.height(buttonSpacing))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalculatorButton("0", ButtonType.NUMBER, isWide = true, modifier = Modifier.weight(2f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDigitClick('0')
            }
            CalculatorButton(".", ButtonType.NUMBER, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onDecimalClick()
            }
            CalculatorButton("=", ButtonType.OPERATOR, modifier = Modifier.weight(1f)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onEqualsClick()
            }
        }
    }
}

enum class ButtonType {
    FUNCTION, OPERATOR, NUMBER, SCIENTIFIC, MEMORY
}

@Composable
fun CalculatorButton(
    text: String,
    type: ButtonType,
    modifier: Modifier = Modifier,
    isWide: Boolean = false,
    isActive: Boolean = false,
    height: androidx.compose.ui.unit.Dp = 72.dp,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val targetBgColor = when {
        isActive -> OperatorButtonActiveBg
        isPressed -> when (type) {
            ButtonType.FUNCTION -> FunctionButtonPressed
            ButtonType.OPERATOR -> OperatorButtonPressed
            ButtonType.NUMBER -> NumberButtonPressed
            ButtonType.SCIENTIFIC -> Color(0xFF404040)
            ButtonType.MEMORY -> Color(0xFF505050)
        }
        else -> when (type) {
            ButtonType.FUNCTION -> FunctionButtonBg
            ButtonType.OPERATOR -> OperatorButtonBg
            ButtonType.NUMBER -> NumberButtonBg
            ButtonType.SCIENTIFIC -> Color(0xFF262626)
            ButtonType.MEMORY -> Color(0xFF333333)
        }
    }

    val targetTextColor = when {
        isActive -> OperatorButtonActiveText
        else -> when (type) {
            ButtonType.FUNCTION -> FunctionButtonText
            ButtonType.OPERATOR -> OperatorButtonText
            ButtonType.NUMBER -> NumberButtonText
            ButtonType.SCIENTIFIC -> Color.White
            ButtonType.MEMORY -> Color(0xFFFF9F0A)
        }
    }

    val animatedBgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(durationMillis = 100),
        label = "bgColor"
    )

    val animatedTextColor by animateColorAsState(
        targetValue = targetTextColor,
        animationSpec = tween(durationMillis = 100),
        label = "textColor"
    )

    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(animatedBgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = if (isWide) Alignment.CenterStart else Alignment.Center
    ) {
        Text(
            text = text,
            color = animatedTextColor,
            fontSize = if (type == ButtonType.FUNCTION || type == ButtonType.SCIENTIFIC || type == ButtonType.MEMORY) 18.sp else 28.sp,
            fontWeight = FontWeight.Medium,
            modifier = if (isWide) Modifier.padding(start = 28.dp) else Modifier
        )
    }
}

@Preview(name = "iPhone Preview", showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun PhonePreview() {
    IosCalculatorTheme {
        CalculatorContent(
            state = CalculatorState(displayValue = "1,234"),
            onDigitClick = {}, onDecimalClick = {}, onOperationClick = {},
            onEqualsClick = {}, onClearClick = {}, onToggleSignClick = {},
            onPercentageClick = {}, onBackspace = {}
        )
    }
}

@Preview(name = "iPad Tablet Preview", device = Devices.TABLET, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun TabletPreview() {
    IosCalculatorTheme {
        CalculatorContent(
            state = CalculatorState(displayValue = "9,876,543"),
            onDigitClick = {}, onDecimalClick = {}, onOperationClick = {},
            onEqualsClick = {}, onClearClick = {}, onToggleSignClick = {},
            onPercentageClick = {}, onBackspace = {}
        )
    }
}
