package com.example.ui.home

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalLauncherFontFamily
import com.example.ui.theme.LocalLauncherTheme
import com.example.ui.theme.fontFamilyForOption
import java.util.Locale
import kotlin.math.roundToInt

private enum class SettingsSectionTab(val label: String) {
    ALL("All"),
    COLORS("Colors"),
    FONTS("Fonts"),
    WIDGETS("Widgets"),
    SYSTEM("System"),
}

@Composable
fun LauncherSettingsOverlay(
    state: LauncherUiState,
    onClose: () -> Unit,
    onSelectThemePreset: (ThemePreset) -> Unit,
    onSelectAccentColor: (Long) -> Unit,
    onSelectBackgroundTone: (BackgroundTone) -> Unit,
    onSelectTextTone: (TextToneOption) -> Unit,
    onSelectBorderContrast: (BorderContrastOption) -> Unit,
    onSelectFontOption: (LauncherFontOption) -> Unit,
    onSelectFontScale: (LauncherFontScale) -> Unit,
    onSetCornerRadius: (Int) -> Unit,
    onToggleHomeWidget: (HomeWidgetType) -> Unit,
    onMoveHomeWidget: (HomeWidgetType, Int) -> Unit,
    onResetHomeWidgets: () -> Unit,
    onManageFavorites: () -> Unit,
    onUpdateDaySchedule: (Int, Int, Int, Boolean) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onOpenWeatherSettings: () -> Unit,
    onResetAllSettings: () -> Unit,
) {
    BackHandler(onBack = onClose)

    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(SettingsSectionTab.ALL) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val bgBrush = remember(theme.screenBgTop, theme.screenBgBottom) {
        Brush.verticalGradient(colors = listOf(theme.screenBgTop, theme.screenBgBottom))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("launcher_settings_screen"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_settings_back),
                        tint = theme.textPrimary,
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.launcher_settings_title),
                        fontFamily = fontFamily,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = theme.textPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(R.string.launcher_settings_subtitle),
                        fontFamily = fontFamily,
                        fontSize = 11.5.sp,
                        color = theme.textSecondary,
                        maxLines = 1,
                    )
                }
                IconButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.testTag("settings_reset_all_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_reset_all_settings),
                        tint = theme.accent,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Section Filter Pills
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_section_tabs"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(SettingsSectionTab.entries) { tab ->
                    val selected = tab == activeTab
                    val pillShape = RoundedCornerShape(50)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(40.dp)
                            .clip(pillShape)
                            .background(if (selected) theme.accent else theme.cardFill)
                            .border(
                                width = 1.dp,
                                color = if (selected) theme.accent else theme.cardBorder,
                                shape = pillShape,
                            )
                            .clickable { activeTab = tab }
                            .testTag("settings_tab_${tab.name.lowercase()}")
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tab.label,
                            fontFamily = fontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) theme.onAccent else theme.textPrimary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Live Interactive Preview Tile
                SettingsLiveThemePreviewCard(state = state)

                if (activeTab == SettingsSectionTab.ALL || activeTab == SettingsSectionTab.COLORS) {
                    // --- Theme Color Studio ---
                    SettingsSectionCard(title = "Theme Presets & All Colors") {
                        Text(
                            text = "Color Presets",
                            fontFamily = fontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textSecondary,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(ThemePreset.entries) { preset ->
                                val active = state.themePreset == preset &&
                                    state.accentColorHex == preset.accentHex &&
                                    state.backgroundTone == preset.backgroundTone
                                val chipShape = RoundedCornerShape(theme.innerCornerRadius)
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(42.dp)
                                        .clip(chipShape)
                                        .background(Color(preset.backgroundTone.cardFillHex))
                                        .border(
                                            width = if (active) 1.8.dp else 1.dp,
                                            color = if (active) Color(preset.accentHex) else theme.cardBorder.copy(alpha = 0.6f),
                                            shape = chipShape,
                                        )
                                        .clickable { onSelectThemePreset(preset) }
                                        .testTag("theme_preset_${preset.name.lowercase()}")
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.accentHex)),
                                    )
                                    Text(
                                        text = preset.label,
                                        fontFamily = fontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = theme.textPrimary,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Accent Color",
                            fontFamily = fontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textSecondary,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("accent_color_swatches"),
                        ) {
                            items(accentColorSwatches()) { (name, hex) ->
                                val selected = state.accentColorHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { onSelectAccentColor(hex) }
                                        .semantics { contentDescription = name }
                                        .testTag("accent_swatch_${name.lowercase().replace(" ", "_")}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) theme.textPrimary else Color.Black.copy(alpha = 0.4f),
                                                shape = CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = theme.onAccent,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Background & Surface Tone",
                            fontFamily = fontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textSecondary,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(BackgroundTone.entries) { tone ->
                                val active = state.backgroundTone == tone
                                val chipShape = RoundedCornerShape(theme.innerCornerRadius)
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(40.dp)
                                        .clip(chipShape)
                                        .background(Color(tone.bgTopHex))
                                        .border(
                                            width = if (active) 1.8.dp else 1.dp,
                                            color = if (active) theme.accent else Color(tone.cardBorderHex),
                                            shape = chipShape,
                                        )
                                        .clickable { onSelectBackgroundTone(tone) }
                                        .testTag("bg_tone_${tone.name.lowercase()}")
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(Color(tone.cardFillHex))
                                            .border(1.dp, Color(tone.cardBorderHex), CircleShape),
                                    )
                                    Text(
                                        text = tone.label,
                                        fontFamily = fontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = theme.textPrimary,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Text Color & Border Style",
                            fontFamily = fontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textSecondary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            TextToneOption.entries.forEach { textOpt ->
                                val active = state.textTone == textOpt
                                val chipShape = RoundedCornerShape(theme.innerCornerRadius)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(40.dp)
                                        .clip(chipShape)
                                        .background(if (active) theme.accent.copy(alpha = 0.16f) else theme.dockTileBg)
                                        .border(
                                            width = if (active) 1.5.dp else 1.dp,
                                            color = if (active) theme.accent else theme.cardBorder.copy(alpha = 0.5f),
                                            shape = chipShape,
                                        )
                                        .clickable { onSelectTextTone(textOpt) }
                                        .testTag("text_tone_${textOpt.name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = textOpt.label.split(" ").last(),
                                        fontFamily = fontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(textOpt.primaryHex),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            BorderContrastOption.entries.forEach { contrast ->
                                val active = state.borderContrast == contrast
                                val chipShape = RoundedCornerShape(50)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(38.dp)
                                        .clip(chipShape)
                                        .background(if (active) theme.accent else theme.dockTileBg)
                                        .border(
                                            width = 1.dp,
                                            color = if (active) theme.accent else theme.cardBorder.copy(alpha = 0.5f),
                                            shape = chipShape,
                                        )
                                        .clickable { onSelectBorderContrast(contrast) }
                                        .testTag("border_contrast_${contrast.name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${contrast.label} Border",
                                        fontFamily = fontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (active) theme.onAccent else theme.textPrimary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    // --- Corner Radius Studio ---
                    SettingsSectionCard(title = "Corner Radius (${state.cornerRadiusDp} dp)") {
                        Slider(
                            value = state.cornerRadiusDp.toFloat(),
                            onValueChange = { onSetCornerRadius(it.roundToInt()) },
                            valueRange = 0f..28f,
                            colors = SliderDefaults.colors(
                                thumbColor = theme.accent,
                                activeTrackColor = theme.accent,
                                inactiveTrackColor = theme.cardBorder.copy(alpha = 0.4f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("corner_radius_slider"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(
                                0 to "Sharp",
                                8 to "Minimal",
                                16 to "Default",
                                22 to "Soft",
                                28 to "Pill",
                            ).forEach { (radiusVal, label) ->
                                val active = state.cornerRadiusDp == radiusVal
                                val chipShape = RoundedCornerShape(radiusVal.coerceAtMost(18).dp)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(38.dp)
                                        .clip(chipShape)
                                        .background(if (active) theme.accent else theme.dockTileBg)
                                        .border(
                                            width = 1.dp,
                                            color = if (active) theme.accent else theme.cardBorder.copy(alpha = 0.5f),
                                            shape = chipShape,
                                        )
                                        .clickable { onSetCornerRadius(radiusVal) }
                                        .testTag("corner_preset_$radiusVal"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${radiusVal}dp",
                                        fontFamily = fontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) theme.onAccent else theme.textPrimary,
                                    )
                                }
                            }
                        }
                    }
                }

                if (activeTab == SettingsSectionTab.ALL || activeTab == SettingsSectionTab.FONTS) {
                    // --- Typography & Font Settings ---
                    SettingsSectionCard(title = "Font Style & Size") {
                        Text(
                            text = "Font Family",
                            fontFamily = fontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textSecondary,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LauncherFontOption.entries.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    pair.forEach { option ->
                                        val selected = state.fontOption == option
                                        val optionFamily = fontFamilyForOption(option)
                                        val shape = RoundedCornerShape(theme.innerCornerRadius)
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .height(48.dp)
                                                .clip(shape)
                                                .background(
                                                    if (selected) theme.accent.copy(alpha = 0.16f) else theme.dockTileBg,
                                                )
                                                .border(
                                                    width = if (selected) 1.6.dp else 1.dp,
                                                    color = if (selected) theme.accent else theme.cardBorder.copy(alpha = 0.5f),
                                                    shape = shape,
                                                )
                                                .clickable { onSelectFontOption(option) }
                                                .testTag("font_option_${option.name.lowercase()}")
                                                .padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = option.label,
                                                fontFamily = optionFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) theme.accent else theme.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = theme.accent,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Font Size Scale",
                            fontFamily = fontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textSecondary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            LauncherFontScale.entries.forEach { scale ->
                                val active = state.fontScale == scale
                                val chipShape = RoundedCornerShape(theme.innerCornerRadius)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(40.dp)
                                        .clip(chipShape)
                                        .background(if (active) theme.accent else theme.dockTileBg)
                                        .border(
                                            width = 1.dp,
                                            color = if (active) theme.accent else theme.cardBorder.copy(alpha = 0.5f),
                                            shape = chipShape,
                                        )
                                        .clickable { onSelectFontScale(scale) }
                                        .testTag("font_scale_${scale.name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = scale.label,
                                        fontFamily = fontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) theme.onAccent else theme.textPrimary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                if (activeTab == SettingsSectionTab.ALL || activeTab == SettingsSectionTab.WIDGETS) {
                    // --- Home Widget Tile Manager (Add / Remove / Reorder) ---
                    val activeWidgets = state.enabledHomeWidgets
                    val availableWidgets = HomeWidgetType.entries.filter { it !in activeWidgets }

                    SettingsSectionCard(
                        title = "Home Widget Tiles (${activeWidgets.size} Active)",
                        trailingAction = {
                            TextButton(
                                onClick = onResetHomeWidgets,
                                modifier = Modifier.testTag("reset_widgets_button"),
                            ) {
                                Text(
                                    text = "Reset",
                                    fontFamily = fontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.accent,
                                )
                            }
                        },
                    ) {
                        if (activeWidgets.isEmpty()) {
                            Text(
                                text = "All Home tiles are currently removed. Tap + Add below to place tiles on Home.",
                                fontFamily = fontFamily,
                                fontSize = 12.5.sp,
                                color = theme.textSecondary,
                            )
                        } else {
                            activeWidgets.forEachIndexed { idx, widget ->
                                val rowShape = RoundedCornerShape(theme.innerCornerRadius)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(rowShape)
                                        .background(theme.dockTileBg)
                                        .border(1.dp, theme.cardBorder.copy(alpha = 0.45f), rowShape)
                                        .padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp)
                                        .testTag("active_widget_row_${widget.name.lowercase()}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Widgets,
                                        contentDescription = null,
                                        tint = theme.accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = widget.label,
                                            fontFamily = fontFamily,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = theme.textPrimary,
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = widget.description,
                                            fontFamily = fontFamily,
                                            fontSize = 11.sp,
                                            color = theme.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMoveHomeWidget(widget, -1) },
                                        enabled = idx > 0,
                                        modifier = Modifier.testTag("move_widget_up_${widget.name.lowercase()}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowUp,
                                            contentDescription = "Move tile up",
                                            tint = if (idx > 0) theme.textPrimary else theme.textMuted,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMoveHomeWidget(widget, 1) },
                                        enabled = idx < activeWidgets.lastIndex,
                                        modifier = Modifier.testTag("move_widget_down_${widget.name.lowercase()}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = "Move tile down",
                                            tint = if (idx < activeWidgets.lastIndex) theme.textPrimary else theme.textMuted,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleHomeWidget(widget) },
                                        modifier = Modifier.testTag("remove_widget_${widget.name.lowercase()}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove ${widget.label} tile",
                                            tint = theme.accent,
                                        )
                                    }
                                }
                            }
                        }

                        if (availableWidgets.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Available Tiles (Tap to Add)",
                                fontFamily = fontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = theme.textSecondary,
                            )
                            availableWidgets.forEach { widget ->
                                val rowShape = RoundedCornerShape(theme.innerCornerRadius)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clip(rowShape)
                                        .background(theme.screenBgTop)
                                        .border(1.dp, theme.cardBorder.copy(alpha = 0.4f), rowShape)
                                        .clickable { onToggleHomeWidget(widget) }
                                        .testTag("add_widget_${widget.name.lowercase()}")
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = widget.label,
                                            fontFamily = fontFamily,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = theme.textPrimary,
                                        )
                                        Text(
                                            text = widget.description,
                                            fontFamily = fontFamily,
                                            fontSize = 11.sp,
                                            color = theme.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(theme.accent)
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = theme.onAccent,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "Add",
                                                fontFamily = fontFamily,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = theme.onAccent,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = onManageFavorites,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_manage_favorites_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.menu_manage_favorites),
                                fontFamily = fontFamily,
                                color = theme.accent,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                if (activeTab == SettingsSectionTab.ALL || activeTab == SettingsSectionTab.SYSTEM) {
                    // --- Clock, Day Schedule, Behavior & System ---
                    SettingsSectionCard(title = "Clock, Day Progress & System") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "24-Hour Clock Format",
                                fontFamily = fontFamily,
                                fontSize = 13.5.sp,
                                color = theme.textPrimary,
                            )
                            Switch(
                                checked = state.use24HourClock,
                                onCheckedChange = { use24h ->
                                    onUpdateDaySchedule(
                                        state.dayStartHour,
                                        state.dayStartMinute,
                                        state.dayLengthHours,
                                        use24h,
                                    )
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = theme.onAccent,
                                    checkedTrackColor = theme.accent,
                                ),
                                modifier = Modifier.testTag("settings_24h_switch"),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Tasbih Haptic Feedback",
                                fontFamily = fontFamily,
                                fontSize = 13.5.sp,
                                color = theme.textPrimary,
                            )
                            Switch(
                                checked = state.hapticFeedbackEnabled,
                                onCheckedChange = onToggleHaptic,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = theme.onAccent,
                                    checkedTrackColor = theme.accent,
                                ),
                                modifier = Modifier.testTag("settings_haptic_switch"),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Wake Start: ${String.format(Locale.getDefault(), "%02d:00", state.dayStartHour)}",
                                fontFamily = fontFamily,
                                fontSize = 13.5.sp,
                                color = theme.textPrimary,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        onUpdateDaySchedule(
                                            (state.dayStartHour - 1).coerceIn(3, 12),
                                            0,
                                            state.dayLengthHours,
                                            state.use24HourClock,
                                        )
                                    },
                                ) {
                                    Text("-1h", fontFamily = fontFamily, color = theme.textPrimary)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onUpdateDaySchedule(
                                            (state.dayStartHour + 1).coerceIn(3, 12),
                                            0,
                                            state.dayLengthHours,
                                            state.use24HourClock,
                                        )
                                    },
                                ) {
                                    Text("+1h", fontFamily = fontFamily, color = theme.textPrimary)
                                }
                            }
                        }

                        Text(
                            text = "Day Progress Window (${state.dayLengthHours} blocks)",
                            fontFamily = fontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textSecondary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(12, 14, 16, 18, 20).forEach { hrs ->
                                val active = state.dayLengthHours == hrs
                                val chipShape = RoundedCornerShape(50)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(38.dp)
                                        .clip(chipShape)
                                        .background(if (active) theme.accent else theme.dockTileBg)
                                        .border(
                                            1.dp,
                                            if (active) theme.accent else theme.cardBorder.copy(alpha = 0.5f),
                                            chipShape,
                                        )
                                        .clickable {
                                            onUpdateDaySchedule(
                                                state.dayStartHour,
                                                0,
                                                hrs,
                                                state.use24HourClock,
                                            )
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${hrs}h",
                                        fontFamily = fontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) theme.onAccent else theme.textPrimary,
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenWeatherSettings,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Weather City & Location (${state.weatherCity})",
                                fontFamily = fontFamily,
                                color = theme.textPrimary,
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = if (state.isNotificationAccessGranted) {
                                    "Notification Access: Granted"
                                } else {
                                    "Enable Notification Access"
                                },
                                fontFamily = fontFamily,
                                color = if (state.isNotificationAccessGranted) theme.accent else theme.textPrimary,
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_HOME_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(R.string.set_default_launcher),
                                fontFamily = fontFamily,
                                color = theme.accent,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = theme.workspaceContainerBg,
            titleContentColor = theme.textPrimary,
            textContentColor = theme.textSecondary,
            title = {
                Text(
                    text = "Reset All Settings?",
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = "Restore default Neon Lime colors, Inter font, 16dp corners, and Home widget tiles?",
                    fontFamily = fontFamily,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllSettings()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accent,
                        contentColor = theme.onAccent,
                    ),
                ) {
                    Text("Reset", fontFamily = fontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", fontFamily = fontFamily, color = theme.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun SettingsLiveThemePreviewCard(state: LauncherUiState) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val shape = RoundedCornerShape(theme.cardCornerRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.cardFill)
            .border(theme.borderWidth, theme.cardBorder, shape)
            .padding(14.dp)
            .testTag("settings_live_preview_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .width(5.5.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(theme.blockCornerRadius))
                .background(theme.accent),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "MD Home Preview \u2022 ${state.fontOption.label}",
                fontFamily = fontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = theme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${state.themePreset.label} \u2022 ${state.cornerRadiusDp}dp \u2022 ${state.enabledHomeWidgets.size} tiles",
                fontFamily = fontFamily,
                fontSize = 11.5.sp,
                color = theme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(theme.innerCornerRadius))
                .background(theme.accent)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Text(
                text = state.timeText,
                fontFamily = fontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = theme.onAccent,
            )
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val shape = RoundedCornerShape(theme.cardCornerRadius)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.cardFill)
            .border(theme.borderWidth, theme.cardBorder.copy(alpha = 0.7f), shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                fontFamily = fontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = theme.textPrimary,
            )
            trailingAction?.invoke()
        }
        content()
    }
}
