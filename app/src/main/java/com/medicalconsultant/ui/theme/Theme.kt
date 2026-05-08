package com.medicalconsultant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Medical Palette
val MedicalTeal = Color(0xFF006064)
val MedicalTealLight = Color(0xFF428e92)
val MedicalTealDark = Color(0xFF00363a)
val WarmOffWhite = Color(0xFFFAFAFA)
val StatusGreen = Color(0xFF4CAF50)
val StatusRed = Color(0xFFE53935)

private val LightColorScheme = lightColorScheme(
    primary = MedicalTeal,
    onPrimary = Color.White,
    primaryContainer = MedicalTealLight,
    onPrimaryContainer = Color.Black,
    background = WarmOffWhite,
    surface = Color.White,
    error = StatusRed
)

private val DarkColorScheme = darkColorScheme(
    primary = MedicalTealLight,
    onPrimary = Color.Black,
    primaryContainer = MedicalTealDark,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    error = StatusRed
)

@Composable
fun MedicalConsultantAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
