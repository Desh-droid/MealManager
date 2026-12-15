package com.example.myfirstapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA6DBB8),
    onPrimary = Color(0xFF123725),
    primaryContainer = Color(0xFF264F39),
    onPrimaryContainer = Color(0xFFCCF2D8),
    secondary = Color(0xFFB6CDBB),
    secondaryContainer = Color(0xFF344A3A),
    onSecondaryContainer = Color(0xFFD3EADB),
    tertiary = Color(0xFFF2BF83),
    onTertiary = Color(0xFF472A0F),
    background = Color(0xFF141C17),
    onBackground = Color(0xFFE5EDE5),
    surface = Color(0xFF1A241D),
    onSurface = Color(0xFFE5EDE5),
    surfaceVariant = Color(0xFF2B3930),
    onSurfaceVariant = Color(0xFFBECDBF),
    outline = Color(0xFF87998A),
    outlineVariant = Color(0xFF425246)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF245C42),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEFE0),
    onPrimaryContainer = Color(0xFF153A27),
    secondary = Color(0xFF4C6552),
    secondaryContainer = Color(0xFFE6EFE6),
    onSecondaryContainer = Color(0xFF263D2D),
    tertiary = Color(0xFF815123),
    onTertiary = Color.White,
    background = Color(0xFFF5F7EF),
    onBackground = Color(0xFF19271E),
    surface = Color(0xFFFFFEFA),
    onSurface = Color(0xFF19271E),
    surfaceVariant = Color(0xFFEAF0E7),
    onSurfaceVariant = Color(0xFF435449),
    outline = Color(0xFF6D7E70),
    outlineVariant = Color(0xFFD5DED3)
)

private val MealShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun MyFirstAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = MealShapes,
        content = content
    )
}
