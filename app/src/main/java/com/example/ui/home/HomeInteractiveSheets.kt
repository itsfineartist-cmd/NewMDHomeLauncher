package com.example.ui.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalLauncherFontFamily
import com.example.ui.theme.LocalLauncherTheme
import com.example.ui.theme.PendingBadgeBg
import com.example.ui.theme.PendingBadgeBorder
import com.example.ui.theme.PendingBadgeText
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun FavoritesManagerSheetContent(
    favoriteApps: List<DrawerAppItem>,
    allAvailableApps: List<DrawerAppItem>,
    favoriteKeys: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onMoveFavorite: (String, Int) -> Unit,
    onResetDefaults: () -> Unit,
    onClose: () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedReorderKey by remember(favoriteApps) {
        mutableStateOf(favoriteApps.firstOrNull()?.key)
    }

    val filteredCatalog = remember(allAvailableApps, searchQuery) {
        allAvailableApps.filter {
            searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.favorites_sheet_title),
                    fontFamily = fontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.textPrimary,
                )
                Text(
                    text = stringResource(R.string.favorites_sheet_subtitle),
                    fontFamily = fontFamily,
                    fontSize = 12.sp,
                    color = theme.textSecondary,
                )
            }
            TextButton(onClick = onResetDefaults) {
                Text(
                    text = stringResource(R.string.favorites_reset_default),
                    fontFamily = fontFamily,
                    fontSize = 12.sp,
                    color = theme.accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Text(
            text = stringResource(R.string.favorites_current_label),
            fontFamily = fontFamily,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = theme.textSecondary,
        )

        // Single-line horizontal preview & reorder strip
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("favorites_sheet_strip"),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
            items(favoriteApps, key = { it.key }) { app ->
                val isSelected = selectedReorderKey == app.key
                val tileShape = RoundedCornerShape(theme.tileCornerRadius)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(64.dp)
                        .clickable { selectedReorderKey = app.key },
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(tileShape)
                            .background(theme.dockTileBg)
                            .border(
                                width = if (isSelected) 1.6.dp else theme.borderWidth,
                                color = if (isSelected) theme.accent else theme.dockTileBorder,
                                shape = tileShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        AppTileIconView(
                            app = app,
                            iconSizeDp = 26.dp,
                            forceWhiteTint = true,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = app.name,
                        fontFamily = fontFamily,
                        fontSize = 11.sp,
                        color = if (isSelected) theme.accent else theme.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Reorder / remove controls for selected favorite
        val activeSelected = favoriteApps.find { it.key == selectedReorderKey }
        if (activeSelected != null) {
            val rowShape = RoundedCornerShape(theme.innerCornerRadius)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(rowShape)
                    .background(theme.cardFill)
                    .border(theme.borderWidth, theme.cardBorder, rowShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = activeSelected.name,
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.textPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(
                    onClick = { onMoveFavorite(activeSelected.key, -1) },
                    enabled = favoriteApps.indexOfFirst { it.key == activeSelected.key } > 0,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.cd_move_left),
                        tint = theme.textPrimary,
                    )
                }
                IconButton(
                    onClick = { onMoveFavorite(activeSelected.key, 1) },
                    enabled = favoriteApps.indexOfFirst { it.key == activeSelected.key } < favoriteApps.lastIndex,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.cd_move_right),
                        tint = theme.textPrimary,
                    )
                }
                IconButton(
                    onClick = { onToggleFavorite(activeSelected.key) },
                    enabled = favoriteApps.size > 1,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_remove_favorite),
                        tint = if (favoriteApps.size > 1) PendingBadgeText else theme.textMuted,
                    )
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = stringResource(R.string.search_apps_hint),
                    fontFamily = fontFamily,
                    fontSize = 13.5.sp,
                    color = theme.textMuted,
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(theme.innerCornerRadius),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = theme.accent,
                unfocusedBorderColor = theme.cardBorder,
                focusedTextColor = theme.textPrimary,
                unfocusedTextColor = theme.textPrimary,
                focusedContainerColor = theme.cardFill,
                unfocusedContainerColor = theme.cardFill,
                cursorColor = theme.accent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("favorites_search_input"),
        )

        Text(
            text = stringResource(R.string.favorites_all_apps_label),
            fontFamily = fontFamily,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = theme.textSecondary,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 260.dp)
                .testTag("favorites_picker_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(filteredCatalog, key = { it.key }) { app ->
                val isFav = app.key in favoriteKeys
                val rowShape = RoundedCornerShape(theme.innerCornerRadius)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(rowShape)
                        .background(if (isFav) PendingBadgeBg.copy(alpha = 0.55f) else theme.drawerAppTileBg)
                        .border(
                            width = theme.borderWidth,
                            color = if (isFav) theme.accent else theme.drawerAppTileBorder,
                            shape = rowShape,
                        )
                        .clickable { onToggleFavorite(app.key) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppTileIconView(app = app, iconSizeDp = 24.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.name,
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = app.category.label,
                            fontFamily = fontFamily,
                            fontSize = 11.sp,
                            color = theme.textSecondary,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (isFav) theme.accent else theme.cardFill)
                            .border(1.dp, if (isFav) theme.accent else theme.cardBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Check else Icons.Rounded.Add,
                            contentDescription = null,
                            tint = if (isFav) theme.onAccent else theme.textPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        Button(
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.onAccent),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.done_label), fontFamily = fontFamily, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun WeatherDetailSheetContent(
    state: LauncherUiState,
    onRefresh: () -> Unit,
    onUseDeviceLocation: () -> Unit,
    onSelectCity: (WeatherCityOption) -> Unit,
    onSearchCities: suspend (String) -> Result<List<WeatherCityOption>>,
    onClose: () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<WeatherCityOption>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onUseDeviceLocation()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${state.weatherCity} \u2022 ${state.temperature}",
                    fontFamily = fontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.textPrimary,
                )
                val compassSuffix = if (state.hasCompassSensor) {
                    " \u2022 Compass ${state.compassHeadingText}"
                } else {
                    ""
                }
                Text(
                    text = "${state.weatherCondition} \u2022 ${state.highLowText} \u2022 Wind ${state.windText}$compassSuffix",
                    fontFamily = fontFamily,
                    fontSize = 12.5.sp,
                    color = theme.textSecondary,
                )
                if (state.weatherLastUpdated.isNotEmpty()) {
                    Text(
                        text = "Updated ${state.weatherLastUpdated}",
                        fontFamily = fontFamily,
                        fontSize = 11.5.sp,
                        color = theme.accent,
                    )
                }
            }
            IconButton(onClick = onRefresh) {
                if (state.isWeatherLoading) {
                    CircularProgressIndicator(
                        color = theme.accent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.weather_refresh),
                        tint = theme.accent,
                    )
                }
            }
        }

        OutlinedButton(
            onClick = {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPermission) {
                    onUseDeviceLocation()
                } else {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("use_device_location_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.use_device_location),
                fontFamily = fontFamily,
                color = theme.accent,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.weather_search_city_hint),
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                        color = theme.textMuted,
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(theme.innerCornerRadius),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = theme.accent,
                    unfocusedBorderColor = theme.cardBorder,
                    focusedTextColor = theme.textPrimary,
                    unfocusedTextColor = theme.textPrimary,
                    focusedContainerColor = theme.cardFill,
                    unfocusedContainerColor = theme.cardFill,
                ),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    if (query.trim().length >= 2) {
                        isSearching = true
                        scope.launch {
                            onSearchCities(query).onSuccess { searchResults = it }
                            isSearching = false
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.onAccent),
                modifier = Modifier.height(52.dp),
            ) {
                if (isSearching) {
                    CircularProgressIndicator(color = theme.onAccent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                } else {
                    Text("Find", fontFamily = fontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }

        val listToShow = if (searchResults.isNotEmpty()) searchResults else presetWeatherCities()
        listToShow.forEach { city ->
            val selected = city.name.equals(state.weatherCity, ignoreCase = true)
            val rowShape = RoundedCornerShape(theme.innerCornerRadius)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(rowShape)
                    .background(if (selected) PendingBadgeBg else theme.cardFill)
                    .border(
                        theme.borderWidth,
                        if (selected) theme.accent else theme.cardBorder,
                        rowShape,
                    )
                    .clickable { onSelectCity(city) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = city.name,
                        fontFamily = fontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.textPrimary,
                    )
                    if (city.region.isNotEmpty()) {
                        Text(
                            text = city.region,
                            fontFamily = fontFamily,
                            fontSize = 11.5.sp,
                            color = theme.textSecondary,
                        )
                    }
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = theme.accent,
                    )
                }
            }
        }

        Button(
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.onAccent),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.done_label), fontFamily = fontFamily, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DayScheduleSheetContent(
    state: LauncherUiState,
    onSaveSchedule: (Int, Int, Int, Boolean) -> Unit,
    onOpenSystemAlarms: () -> Unit,
    onClose: () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    var startHour by remember(state.dayStartHour) { mutableIntStateOf(state.dayStartHour) }
    var lengthHours by remember(state.dayLengthHours) { mutableIntStateOf(state.dayLengthHours) }
    var use24h by remember(state.use24HourClock) { mutableStateOf(state.use24HourClock) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.day_schedule_title),
            fontFamily = fontFamily,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = theme.textPrimary,
        )
        Text(
            text = "Current progress: ${state.dayDurationText} (${state.dayProgressPercent}%) \u2022 ${lengthHours} blocks",
            fontFamily = fontFamily,
            fontSize = 13.5.sp,
            color = theme.accent,
            fontWeight = FontWeight.SemiBold,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Wake Start: ${String.format(Locale.getDefault(), "%02d:00", startHour)}",
                fontFamily = fontFamily,
                fontSize = 14.sp,
                color = theme.textPrimary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { startHour = (startHour - 1).coerceIn(3, 12) }) {
                    Text("-1h", fontFamily = fontFamily, color = theme.textPrimary)
                }
                OutlinedButton(onClick = { startHour = (startHour + 1).coerceIn(3, 12) }) {
                    Text("+1h", fontFamily = fontFamily, color = theme.textPrimary)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Day Window (${lengthHours} blocks)",
                fontFamily = fontFamily,
                fontSize = 14.sp,
                color = theme.textPrimary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(12, 14, 16, 18).forEach { hrs ->
                    val active = lengthHours == hrs
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) theme.accent else theme.cardFill)
                            .border(1.dp, if (active) theme.accent else theme.cardBorder, RoundedCornerShape(50))
                            .clickable { lengthHours = hrs }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = "${hrs}h",
                            fontFamily = fontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) theme.onAccent else theme.textPrimary,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "24-Hour Clock Format",
                fontFamily = fontFamily,
                fontSize = 14.sp,
                color = theme.textPrimary,
            )
            Switch(
                checked = use24h,
                onCheckedChange = { use24h = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = theme.onAccent,
                    checkedTrackColor = theme.accent,
                ),
            )
        }

        Text(
            text = "System Alarm: ${state.nextAlarmText}",
            fontFamily = fontFamily,
            fontSize = 13.5.sp,
            color = theme.textSecondary,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onOpenSystemAlarms,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.open_system_alarms), fontFamily = fontFamily, color = theme.textPrimary, maxLines = 1)
            }
            Button(
                onClick = {
                    onSaveSchedule(startHour, 0, lengthHours, use24h)
                    onClose()
                },
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.onAccent),
                modifier = Modifier.weight(1f),
            ) {
                Text("Save", fontFamily = fontFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ZikrDetailSheetContent(
    state: LauncherUiState,
    onSelectPhrase: (String, Int) -> Unit,
    onResetCount: () -> Unit,
    onClose: () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    var customPhrase by remember { mutableStateOf("") }
    var customTarget by remember(state.zikrTarget) { mutableIntStateOf(state.zikrTarget) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.zikr_sheet_title),
                    fontFamily = fontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.textPrimary,
                )
                Text(
                    text = "${stringResource(R.string.zikr_lifetime_label)}: ${state.zikrLifetimeCount}",
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    color = theme.accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            TextButton(onClick = onResetCount) {
                Text(
                    text = stringResource(R.string.zikr_reset),
                    fontFamily = fontFamily,
                    color = theme.accent,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(33, 99, 100).forEach { target ->
                val active = customTarget == target
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (active) theme.accent else theme.cardFill)
                        .border(1.dp, if (active) theme.accent else theme.cardBorder, RoundedCornerShape(50))
                        .clickable {
                            customTarget = target
                            onSelectPhrase(state.zikrArabic, target)
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Target $target",
                        fontFamily = fontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) theme.onAccent else theme.textPrimary,
                    )
                }
            }
        }

        defaultZikrPhrases().forEach { item ->
            val selected = item.arabic == state.zikrArabic
            val rowShape = RoundedCornerShape(theme.innerCornerRadius)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(rowShape)
                    .background(if (selected) PendingBadgeBg else theme.cardFill)
                    .border(
                        theme.borderWidth,
                        if (selected) theme.accent else theme.cardBorder,
                        rowShape,
                    )
                    .clickable {
                        customTarget = item.target
                        onSelectPhrase(item.arabic, item.target)
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = item.arabic,
                        fontFamily = ArabicFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = theme.textPrimary,
                    )
                    Text(
                        text = item.transliteration,
                        fontFamily = fontFamily,
                        fontSize = 12.sp,
                        color = theme.textSecondary,
                    )
                }
                Text(
                    text = "/ ${item.target}",
                    fontFamily = fontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) theme.accent else theme.textSecondary,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = customPhrase,
                onValueChange = { customPhrase = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.zikr_custom_hint),
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                        color = theme.textMuted,
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(theme.innerCornerRadius),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = theme.accent,
                    unfocusedBorderColor = theme.cardBorder,
                    focusedTextColor = theme.textPrimary,
                    unfocusedTextColor = theme.textPrimary,
                    focusedContainerColor = theme.cardFill,
                    unfocusedContainerColor = theme.cardFill,
                ),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    if (customPhrase.isNotBlank()) {
                        onSelectPhrase(customPhrase, customTarget)
                        customPhrase = ""
                    }
                },
                enabled = customPhrase.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.onAccent),
                modifier = Modifier.height(52.dp),
            ) {
                Text("Set", fontFamily = fontFamily, fontWeight = FontWeight.Bold)
            }
        }

        Button(
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.onAccent),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.done_label), fontFamily = fontFamily, fontWeight = FontWeight.Bold)
        }
    }
}
