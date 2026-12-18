package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.home.BorderContrastOption
import com.example.ui.home.LauncherUiState
import kotlin.math.roundToInt

@Immutable
data class LauncherThemeTokens(
    val accent: Color = NeonLime,
    val accentBadge: Color = NeonLimeBadge,
    val onAccent: Color = TextOnNeon,
    val screenBgTop: Color = ScreenBgTop,
    val screenBgMid: Color = ScreenBgMid,
    val screenBgBottom: Color = ScreenBgBottom,
    val cardFill: Color = ClockCardFill,
    val cardBorder: Color = ClockCardBorder,
    val datePillFill: Color = DatePillFill,
    val weatherCardFill: Color = WeatherCardFill,
    val weatherCardBorder: Color = WeatherCardBorder,
    val dayCardFill: Color = DayCardFill,
    val dayCardBorder: Color = DayCardBorder,
    val categoryCardFill: Color = CategoryCardFill,
    val categoryCardBorder: Color = CategoryCardBorder,
    val categoryIconTint: Color = CategoryIconTint,
    val zikrCardFill: Color = ZikrCardFill,
    val zikrCardBorder: Color = ZikrCardBorder,
    val mediaCardFill: Color = MediaCardFill,
    val mediaCardBorder: Color = MediaCardBorder,
    val mediaPauseBg: Color = MediaPauseBg,
    val dockTileBg: Color = DockTileBg,
    val dockTileBorder: Color = DockTileBorder,
    val drawerSheetTop: Color = DrawerSheetTopBg,
    val drawerSheetBottom: Color = DrawerSheetBottomBg,
    val drawerSheetBorder: Color = DrawerSheetBorder,
    val drawerAppTileBg: Color = DrawerAppTileBg,
    val drawerAppTileBorder: Color = DrawerAppTileBorder,
    val drawerIconLime: Color = DrawerIconLime,
    val workspaceContainerBg: Color = TasksContainerBg,
    val workspaceContainerBorder: Color = TasksContainerBorder,
    val textPrimary: Color = TextPrimary,
    val textSecondary: Color = TextSecondary,
    val textMuted: Color = TextMuted,
    val borderWidth: Dp = 1.dp,
    val cardCornerRadius: Dp = 16.dp,
    val tileCornerRadius: Dp = 16.dp,
    val innerCornerRadius: Dp = 10.dp,
    val blockCornerRadius: Dp = 3.dp,
    val fontFamily: FontFamily = InterFontFamily,
    val fontScale: Float = 1f,
)

val LocalLauncherTheme = compositionLocalOf { LauncherThemeTokens() }
val LocalLauncherFontFamily = compositionLocalOf { InterFontFamily }

fun resolveLauncherThemeTokens(state: LauncherUiState): LauncherThemeTokens {
    val accent = Color(state.accentColorHex)
    val onAccent = if (accent.luminance() > 0.44f) Color(0xFF0B0E09) else Color(0xFFFFFFFF)
    val tone = state.backgroundTone
    val bgTop = Color(tone.bgTopHex)
    val bgMid = Color(tone.bgMidHex)
    val bgBottom = Color(tone.bgBottomHex)
    val baseCardFill = Color(tone.cardFillHex)
    val baseCardBorder = Color(tone.cardBorderHex)
    val textPrim = Color(state.textTone.primaryHex)
    val textSec = Color(state.textTone.secondaryHex)
    val textMut = textSec.copy(alpha = 0.72f)

    val effectiveBorder = when (state.borderContrast) {
        BorderContrastOption.SUBTLE -> baseCardBorder.copy(alpha = 0.42f)
        BorderContrastOption.DEFAULT -> baseCardBorder
        BorderContrastOption.CRISP -> lerp(baseCardBorder, accent, 0.34f)
    }

    val radius = state.cornerRadiusDp.coerceIn(0, 28)
    val tileRadius = radius.coerceAtMost(24)
    val innerRadius = (radius * 0.62f).roundToInt().coerceIn(0, 18)
    val blockRadius = (radius * 0.22f).coerceIn(0f, 6f)

    return LauncherThemeTokens(
        accent = accent,
        accentBadge = lerp(accent, Color.Black, 0.05f),
        onAccent = onAccent,
        screenBgTop = bgTop,
        screenBgMid = bgMid,
        screenBgBottom = bgBottom,
        cardFill = baseCardFill,
        cardBorder = effectiveBorder,
        datePillFill = lerp(baseCardFill, accent, 0.22f),
        weatherCardFill = lerp(baseCardFill, accent, 0.11f),
        weatherCardBorder = lerp(effectiveBorder, accent, 0.32f),
        dayCardFill = lerp(bgTop, baseCardFill, 0.45f),
        dayCardBorder = effectiveBorder,
        categoryCardFill = lerp(baseCardFill, accent, 0.15f),
        categoryCardBorder = lerp(effectiveBorder, accent, 0.28f),
        categoryIconTint = lerp(textPrim, accent, 0.42f),
        zikrCardFill = lerp(bgTop, baseCardFill, 0.7f),
        zikrCardBorder = effectiveBorder,
        mediaCardFill = lerp(bgTop, baseCardFill, 0.55f),
        mediaCardBorder = effectiveBorder,
        mediaPauseBg = lerp(baseCardFill, accent, 0.15f),
        dockTileBg = lerp(baseCardFill, textPrim, 0.04f),
        dockTileBorder = lerp(effectiveBorder, baseCardFill, 0.55f),
        drawerSheetTop = Color(tone.drawerTopHex),
        drawerSheetBottom = Color(tone.drawerBottomHex),
        drawerSheetBorder = effectiveBorder.copy(alpha = 0.7f),
        drawerAppTileBg = lerp(Color(tone.drawerBottomHex), textPrim, 0.04f),
        drawerAppTileBorder = effectiveBorder.copy(alpha = 0.45f),
        drawerIconLime = lerp(textPrim, accent, 0.50f),
        workspaceContainerBg = lerp(bgTop, baseCardFill, 0.55f),
        workspaceContainerBorder = effectiveBorder.copy(alpha = 0.55f),
        textPrimary = textPrim,
        textSecondary = textSec,
        textMuted = textMut,
        borderWidth = state.borderContrast.widthDp.dp,
        cardCornerRadius = radius.dp,
        tileCornerRadius = tileRadius.dp,
        innerCornerRadius = innerRadius.dp,
        blockCornerRadius = blockRadius.dp,
        fontFamily = fontFamilyForOption(state.fontOption),
        fontScale = state.fontScale.multiplier,
    )
}

@Composable
fun NoorLauncherTheme(
    state: LauncherUiState = LauncherUiState(),
    content: @Composable () -> Unit,
) {
    val tokens = resolveLauncherThemeTokens(state)
    val dynamicColorScheme = darkColorScheme(
        primary = tokens.accent,
        onPrimary = tokens.onAccent,
        secondary = tokens.categoryIconTint,
        onSecondary = tokens.onAccent,
        background = tokens.screenBgMid,
        onBackground = tokens.textPrimary,
        surface = tokens.cardFill,
        onSurface = tokens.textPrimary,
        surfaceVariant = tokens.dockTileBg,
        onSurfaceVariant = tokens.textSecondary,
        outline = tokens.cardBorder,
    )
    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale * tokens.fontScale,
    )
    val typography = buildLauncherTypography(tokens.fontFamily)

    CompositionLocalProvider(
        LocalLauncherTheme provides tokens,
        LocalLauncherFontFamily provides tokens.fontFamily,
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = dynamicColorScheme,
            typography = typography,
            content = content,
        )
    }
}
