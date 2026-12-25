package com.example.memo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.memo.Priority

/** 模仿 Apple 系统配色的调色板。 */
data class AppleColors(
    val background: Color,
    val card: Color,
    val text: Color,
    val secondaryText: Color,
    val tertiaryText: Color,
    val separator: Color,
    val accent: Color,
    val blue: Color,
    val red: Color,
    val orange: Color,
    val green: Color,
    val gray: Color,
    val searchFill: Color,
    val chipFill: Color,
    val scrim: Color,
    val switchTrack: Color,
)

private fun baseLight(accent: Color) = AppleColors(
    background = Color(0xFFF2F2F7),
    card = Color(0xFFFFFFFF),
    text = Color(0xFF000000),
    secondaryText = Color(0xFF8E8E93),
    tertiaryText = Color(0xFFC7C7CC),
    separator = Color(0xFFE5E5EA),
    accent = accent,
    blue = accent,
    red = Color(0xFFFF3B30),
    orange = Color(0xFFFF9500),
    green = Color(0xFF34C759),
    gray = Color(0xFF8E8E93),
    searchFill = Color(0xFFE9E9EB),
    chipFill = Color(0xFFF2F2F7),
    scrim = Color(0x66000000),
    switchTrack = accent,
)

private fun baseDark(accent: Color) = AppleColors(
    background = Color(0xFF000000),
    card = Color(0xFF1C1C1E),
    text = Color(0xFFFFFFFF),
    secondaryText = Color(0xFF8E8E93),
    tertiaryText = Color(0xFF48484A),
    separator = Color(0xFF38383A),
    accent = accent,
    blue = accent,
    red = Color(0xFFFF453A),
    orange = Color(0xFFFF9F0A),
    green = Color(0xFF30D158),
    gray = Color(0xFF8E8E93),
    searchFill = Color(0xFF1C1C1E),
    chipFill = Color(0xFF2C2C2E),
    scrim = Color(0x99000000),
    switchTrack = accent,
)

val PALETTES: List<Pair<String, String>> = listOf(
    "blue" to "经典蓝",
    "green" to "薄荷绿",
    "purple" to "薰衣草紫",
    "orange" to "日落橙",
    "pink" to "樱花粉",
)

private fun paletteColor(palette: String, dark: Boolean): Color = when (palette) {
    "green" -> if (dark) Color(0xFF30D158) else Color(0xFF34C759)
    "purple" -> if (dark) Color(0xFFBF5AF2) else Color(0xFFAF52DE)
    "orange" -> if (dark) Color(0xFFFF9F0A) else Color(0xFFFF9500)
    "pink" -> if (dark) Color(0xFFFF375F) else Color(0xFFFF2D55)
    else -> if (dark) Color(0xFF0A84FF) else Color(0xFF007AFF)
}

/** 小组件等非 Compose 场景使用：按主题配色取浅色强调色（数值为 ARGB）。 */
fun paletteAccentColor(palette: String): Int = paletteColor(palette, dark = false).toArgb()

val LocalAppleColors = staticCompositionLocalOf { baseLight(Color(0xFF007AFF)) }

@Composable
fun MemoTheme(
    darkMode: String = "system",
    palette: String = "purple",
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit,
) {
    val dark = when (darkMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val accent = paletteColor(palette, dark)
    val colors = if (dark) baseDark(accent) else baseLight(accent)
    val scheme = if (dark) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            background = colors.background,
            onBackground = colors.text,
            surface = colors.card,
            onSurface = colors.text,
            surfaceVariant = colors.card,
            onSurfaceVariant = colors.secondaryText,
            outline = colors.separator,
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            background = colors.background,
            onBackground = colors.text,
            surface = colors.card,
            onSurface = colors.text,
            surfaceVariant = colors.card,
            onSurfaceVariant = colors.secondaryText,
            outline = colors.separator,
        )
    }
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalAppleColors provides colors,
        LocalDensity provides Density(density.density, density.fontScale * fontScale),
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

fun priorityColor(priority: Priority, colors: AppleColors): Color = when (priority) {
    Priority.URGENT_IMPORTANT -> colors.red
    Priority.URGENT_NOT_IMPORTANT -> colors.orange
    Priority.NOT_URGENT_IMPORTANT -> colors.blue
    Priority.NOT_URGENT_NOT_IMPORTANT -> colors.gray
}

fun categoryColor(key: String, colors: AppleColors): Color = when (key) {
    "WORK" -> colors.blue
    "STUDY" -> colors.purpleOrDefault()
    "LIFE" -> colors.green
    "OTHER" -> colors.orange
    else -> colors.gray
}

private fun AppleColors.purpleOrDefault(): Color =
    if (accent == green || accent == orange || accent == red) Color(0xFFAF52DE) else accent
