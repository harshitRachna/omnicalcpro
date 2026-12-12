package com.example.ioscalculator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val FunctionButtonBg = Color(0xFFA5A5A5)
val FunctionButtonText = Color(0xFF000000)
val FunctionButtonPressed = Color(0xFFD9D9D9)

val OperatorButtonBg = Color(0xFFFF9F0A)
val OperatorButtonText = Color(0xFFFFFFFF)
val OperatorButtonActiveBg = Color(0xFFFFFFFF)
val OperatorButtonActiveText = Color(0xFFFF9F0A)
val OperatorButtonPressed = Color(0xFFCC7F08)

val NumberButtonBg = Color(0xFF333333)
val NumberButtonText = Color(0xFFFFFFFF)
val NumberButtonPressed = Color(0xFF737373)

private val DarkColorScheme = darkColorScheme(
    primary = OperatorButtonBg,
    secondary = FunctionButtonBg,
    background = Color.Black,
    surface = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun IosCalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
