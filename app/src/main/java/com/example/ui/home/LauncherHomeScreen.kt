package com.example.ui.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.apps.InstalledAppsLoader
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.CategoryCountBg
import com.example.ui.theme.DayDivider
import com.example.ui.theme.DayInactiveBlock
import com.example.ui.theme.LocalLauncherFontFamily
import com.example.ui.theme.LocalLauncherTheme
import com.example.ui.theme.MediaButtonBg
import com.example.ui.theme.MediaButtonBorder
import com.example.ui.theme.MediaDivider
import com.example.ui.theme.NoorLauncherTheme
import com.example.ui.theme.TaskCheckboxBorder
import com.example.ui.theme.WeatherDivider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ActiveHomeSheet {
    FAVORITES,
    WEATHER,
    DAY_SCHEDULE,
    ZIKR,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherHomeRoute(
    viewModel: LauncherViewModel = viewModel(),
    onOpenWorkspace: (WorkspaceFilter) -> Unit = {},
    onOpenLauncherSettings: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val eqSpectrum by viewModel.eqSpectrum.collectAsStateWithLifecycle()
    val theme = LocalLauncherTheme.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var activeSheet by remember { mutableStateOf<ActiveHomeSheet?>(null) }
    var showNotifAccessDialog by remember { mutableStateOf(false) }

    val visualizerPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.restartVisualizer(context)
        }
    }

    LaunchedEffect(context) {
        viewModel.startLiveServices(context)
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemStatus(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val allCatalogApps = remember(uiState.dockCatalogApps, uiState.drawerApps) {
        val seenKeys = mutableSetOf<String>()
        buildList {
            uiState.dockCatalogApps.forEach { app ->
                if (seenKeys.add(app.key)) add(app)
            }
            uiState.drawerApps.forEach { app ->
                if (seenKeys.add(app.key)) add(app)
            }
        }
    }

    val favoriteApps = remember(uiState.favoriteAppKeys, allCatalogApps) {
        val byKey = allCatalogApps.associateBy { it.key }
        uiState.favoriteAppKeys.mapNotNull { byKey[it] }
    }

    fun launchWithFeedback(app: DrawerAppItem) {
        viewModel.recordAppLaunched(app.key)
        val launched = InstalledAppsLoader.launchApp(context, app)
        if (!launched) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.app_not_installed_msg, app.name),
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LauncherHomeScreen(
            state = uiState,
            eqSpectrum = eqSpectrum,
            favoriteApps = favoriteApps,
            onClockClick = { activeSheet = ActiveHomeSheet.DAY_SCHEDULE },
            onAlarmClick = {
                val opened = launchIntentSafely(context, Intent(AlarmClock.ACTION_SHOW_ALARMS))
                if (!opened) {
                    activeSheet = ActiveHomeSheet.DAY_SCHEDULE
                }
            },
            onDateClick = {
                val calLaunched = launchIntentSafely(
                    context,
                    Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR),
                )
                if (!calLaunched) {
                    onOpenWorkspace(WorkspaceFilter.ALL)
                }
            },
            onWeatherClick = { activeSheet = ActiveHomeSheet.WEATHER },
            onBellClick = {
                if (!uiState.isNotificationAccessGranted) {
                    showNotifAccessDialog = true
                } else {
                    onOpenWorkspace(WorkspaceFilter.ALL)
                }
            },
            onMailClick = {
                val gmailApp = allCatalogApps.find { it.id == AppIconId.GMAIL }
                if (gmailApp != null) {
                    launchWithFeedback(gmailApp)
                } else {
                    launchIntentSafely(
                        context,
                        Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_EMAIL),
                    )
                }
            },
            onWhatsAppClick = {
                val waApp = allCatalogApps.find { it.id == AppIconId.WHATSAPP }
                    ?: allCatalogApps.find { it.id == AppIconId.MESSAGES }
                if (waApp != null) {
                    launchWithFeedback(waApp)
                }
            },
            onDayProgressClick = { activeSheet = ActiveHomeSheet.DAY_SCHEDULE },
            onCategoryClick = onOpenWorkspace,
            onToggleQuickTask = viewModel::toggleTaskCompletion,
            onOpenWorkspaceTasks = { onOpenWorkspace(WorkspaceFilter.ALL) },
            onZikrClick = {
                if (uiState.hapticFeedbackEnabled) {
                    val type = if (uiState.zikrCount + 1 >= uiState.zikrTarget) {
                        HapticFeedbackType.LongPress
                    } else {
                        HapticFeedbackType.TextHandleMove
                    }
                    haptic.performHapticFeedback(type)
                }
                viewModel.incrementZikrCount()
            },
            onZikrOptionsClick = { activeSheet = ActiveHomeSheet.ZIKR },
            onMediaPanelClick = {
                if (uiState.isExternalMediaActive) {
                    viewModel.openActiveMediaApp(context)
                } else {
                    activeSheet = ActiveHomeSheet.ZIKR
                }
            },
            onMediaEqClick = {
                if (uiState.isExternalMediaActive && !uiState.hasAudioVisualizerPermission) {
                    visualizerPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                } else if (uiState.isExternalMediaActive) {
                    viewModel.openActiveMediaApp(context)
                } else {
                    viewModel.togglePlayPause()
                }
            },
            onAdjustMediaVolumeStep = { delta -> viewModel.adjustMediaVolumeStep(context, delta) },
            onPrevTrack = viewModel::previousTrack,
            onTogglePlayPause = viewModel::togglePlayPause,
            onNextTrack = viewModel::nextTrack,
            onFavoriteAppClick = { app -> launchWithFeedback(app) },
            onFavoriteAppLongClick = { activeSheet = ActiveHomeSheet.FAVORITES },
            onAddFavoriteClick = { activeSheet = ActiveHomeSheet.FAVORITES },
            onOpenLauncherSettings = onOpenLauncherSettings,
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 96.dp, start = 16.dp, end = 16.dp),
        )
    }

    if (showNotifAccessDialog) {
        AlertDialog(
            onDismissRequest = { showNotifAccessDialog = false },
            containerColor = theme.workspaceContainerBg,
            titleContentColor = theme.textPrimary,
            textContentColor = theme.textSecondary,
            title = { Text(stringResource(R.string.notif_access_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.notif_access_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        showNotifAccessDialog = false
                        launchIntentSafely(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.onAccent),
                ) {
                    Text(stringResource(R.string.open_notif_settings), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNotifAccessDialog = false }) {
                    Text(stringResource(R.string.add_task_cancel), color = theme.textSecondary)
                }
            },
        )
    }

    activeSheet?.let { sheet ->
        ModalBottomSheet(
            onDismissRequest = { activeSheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = theme.workspaceContainerBg,
            contentColor = theme.textPrimary,
        ) {
            when (sheet) {
                ActiveHomeSheet.FAVORITES -> FavoritesManagerSheetContent(
                    favoriteApps = favoriteApps,
                    allAvailableApps = allCatalogApps,
                    favoriteKeys = uiState.favoriteAppKeys.toSet(),
                    onToggleFavorite = viewModel::toggleFavoriteApp,
                    onMoveFavorite = viewModel::moveFavoriteApp,
                    onResetDefaults = viewModel::resetFavoriteApps,
                    onClose = { activeSheet = null },
                )
                ActiveHomeSheet.WEATHER -> WeatherDetailSheetContent(
                    state = uiState,
                    onRefresh = viewModel::refreshWeather,
                    onUseDeviceLocation = { viewModel.syncWeatherFromDeviceLocation(context) },
                    onSelectCity = viewModel::selectWeatherCity,
                    onSearchCities = viewModel::searchWeatherCities,
                    onClose = { activeSheet = null },
                )
                ActiveHomeSheet.DAY_SCHEDULE -> DayScheduleSheetContent(
                    state = uiState,
                    onSaveSchedule = viewModel::updateDaySchedule,
                    onOpenSystemAlarms = {
                        launchIntentSafely(context, Intent(AlarmClock.ACTION_SHOW_ALARMS))
                    },
                    onClose = { activeSheet = null },
                )
                ActiveHomeSheet.ZIKR -> ZikrDetailSheetContent(
                    state = uiState,
                    onSelectPhrase = viewModel::selectZikrPhrase,
                    onResetCount = viewModel::resetZikrCount,
                    onClose = { activeSheet = null },
                )
            }
        }
    }
}

@Composable
fun LauncherHomeScreen(
    state: LauncherUiState,
    eqSpectrum: FloatArray = FloatArray(16),
    favoriteApps: List<DrawerAppItem> = remember(state.favoriteAppKeys, state.dockCatalogApps, state.drawerApps) {
        val byKey = (state.dockCatalogApps + state.drawerApps).associateBy { it.key }
        state.favoriteAppKeys.mapNotNull { byKey[it] }
    },
    onClockClick: () -> Unit = {},
    onAlarmClick: () -> Unit = onClockClick,
    onDateClick: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onBellClick: () -> Unit = {},
    onMailClick: () -> Unit = {},
    onWhatsAppClick: () -> Unit = {},
    onDayProgressClick: () -> Unit = {},
    onCategoryClick: (WorkspaceFilter) -> Unit = {},
    onToggleQuickTask: (Int) -> Unit = {},
    onOpenWorkspaceTasks: () -> Unit = {},
    onZikrClick: () -> Unit = {},
    onZikrOptionsClick: () -> Unit = {},
    onMediaPanelClick: () -> Unit = {},
    onMediaEqClick: () -> Unit = {},
    onAdjustMediaVolumeStep: (Int) -> Unit = {},
    onPrevTrack: () -> Unit = {},
    onTogglePlayPause: () -> Unit = {},
    onNextTrack: () -> Unit = {},
    onFavoriteAppClick: (DrawerAppItem) -> Unit = {},
    onFavoriteAppLongClick: (DrawerAppItem) -> Unit = {},
    onAddFavoriteClick: () -> Unit = {},
    onOpenLauncherSettings: () -> Unit = {},
) {
    val theme = LocalLauncherTheme.current
    val screenBrush = remember(theme.screenBgTop, theme.screenBgMid, theme.screenBgBottom) {
        Brush.verticalGradient(
            colors = listOf(theme.screenBgTop, theme.screenBgMid, theme.screenBgBottom),
        )
    }

    val bodyWidgets = remember(state.enabledHomeWidgets) {
        state.enabledHomeWidgets.filter { it != HomeWidgetType.FAVORITES_DOCK }
    }
    val showDock = HomeWidgetType.FAVORITES_DOCK in state.enabledHomeWidgets

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBrush)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.TopCenter,
    ) {
        val minContentHeight = maxHeight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .heightIn(min = minContentHeight)
                .padding(horizontal = 10.dp)
                .padding(top = 30.dp),
        ) {
            if (bodyWidgets.isEmpty() && !showDock) {
                EmptyWidgetsHomeCard(onOpenSettings = onOpenLauncherSettings)
            } else {
                var i = 0
                while (i < bodyWidgets.size) {
                    val current = bodyWidgets[i]
                    val next = bodyWidgets.getOrNull(i + 1)
                    val isTopPair = (current == HomeWidgetType.CLOCK_ALARM && next == HomeWidgetType.WEATHER_NOTIFS) ||
                        (current == HomeWidgetType.WEATHER_NOTIFS && next == HomeWidgetType.CLOCK_ALARM)

                    if (isTopPair) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (current == HomeWidgetType.CLOCK_ALARM) {
                                ClockAlarmCard(
                                    state = state,
                                    onClockClick = onClockClick,
                                    onAlarmClick = onAlarmClick,
                                    onDateClick = onDateClick,
                                    modifier = Modifier
                                        .weight(1.03f)
                                        .fillMaxHeight(),
                                )
                                WeatherNotificationCard(
                                    state = state,
                                    onWeatherClick = onWeatherClick,
                                    onBellClick = onBellClick,
                                    onMailClick = onMailClick,
                                    onWhatsAppClick = onWhatsAppClick,
                                    modifier = Modifier
                                        .weight(0.97f)
                                        .fillMaxHeight(),
                                )
                            } else {
                                WeatherNotificationCard(
                                    state = state,
                                    onWeatherClick = onWeatherClick,
                                    onBellClick = onBellClick,
                                    onMailClick = onMailClick,
                                    onWhatsAppClick = onWhatsAppClick,
                                    modifier = Modifier
                                        .weight(0.97f)
                                        .fillMaxHeight(),
                                )
                                ClockAlarmCard(
                                    state = state,
                                    onClockClick = onClockClick,
                                    onAlarmClick = onAlarmClick,
                                    onDateClick = onDateClick,
                                    modifier = Modifier
                                        .weight(1.03f)
                                        .fillMaxHeight(),
                                )
                            }
                        }
                        i += 2
                    } else {
                        when (current) {
                            HomeWidgetType.CLOCK_ALARM -> ClockAlarmCard(
                                state = state,
                                onClockClick = onClockClick,
                                onAlarmClick = onAlarmClick,
                                onDateClick = onDateClick,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            HomeWidgetType.WEATHER_NOTIFS -> WeatherNotificationCard(
                                state = state,
                                onWeatherClick = onWeatherClick,
                                onBellClick = onBellClick,
                                onMailClick = onMailClick,
                                onWhatsAppClick = onWhatsAppClick,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            HomeWidgetType.DAY_PROGRESS -> DayProgressCard(
                                state = state,
                                onClick = onDayProgressClick,
                            )
                            HomeWidgetType.CATEGORY_COUNTS -> CategoryShortcutsCard(
                                state = state,
                                onCategoryClick = onCategoryClick,
                            )
                            HomeWidgetType.ZIKR_COUNTER -> ZikrCounterCard(
                                state = state,
                                onClick = onZikrClick,
                                onOptionsClick = onZikrOptionsClick,
                            )
                            HomeWidgetType.MEDIA_DECK -> MediaPlayerCard(
                                state = state,
                                eqSpectrum = eqSpectrum,
                                onMediaPanelClick = onMediaPanelClick,
                                onMediaEqClick = onMediaEqClick,
                                onAdjustVolumeStep = onAdjustMediaVolumeStep,
                                onPrevClick = onPrevTrack,
                                onPlayPauseClick = onTogglePlayPause,
                                onNextClick = onNextTrack,
                            )
                            HomeWidgetType.QUICK_TASKS -> QuickTasksHomeCard(
                                state = state,
                                onToggleTask = onToggleQuickTask,
                                onOpenAll = onOpenWorkspaceTasks,
                            )
                            HomeWidgetType.FAVORITES_DOCK -> Unit
                        }
                        i += 1
                    }

                    if (i < bodyWidgets.size) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (showDock) {
                Spacer(modifier = Modifier.height(10.dp))
                FavoritesAppStrip(
                    favoriteApps = favoriteApps,
                    onAppClick = onFavoriteAppClick,
                    onAppLongClick = onFavoriteAppLongClick,
                    onAddClick = onAddFavoriteClick,
                )
            } else {
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun EmptyWidgetsHomeCard(
    onOpenSettings: () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val shape = RoundedCornerShape(theme.cardCornerRadius)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.cardFill)
            .border(theme.borderWidth, theme.cardBorder, shape)
            .padding(20.dp)
            .testTag("empty_widgets_home_card"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Widgets,
            contentDescription = null,
            tint = theme.accent,
            modifier = Modifier.size(32.dp),
        )
        Text(
            text = stringResource(R.string.no_widgets_title),
            fontFamily = fontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = theme.textPrimary,
        )
        Button(
            onClick = onOpenSettings,
            colors = ButtonDefaults.buttonColors(
                containerColor = theme.accent,
                contentColor = theme.onAccent,
            ),
            modifier = Modifier.testTag("empty_widgets_customize_button"),
        ) {
            Text(
                text = stringResource(R.string.no_widgets_cta),
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun QuickTasksHomeCard(
    state: LauncherUiState,
    onToggleTask: (Int) -> Unit,
    onOpenAll: () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val shape = RoundedCornerShape(theme.cardCornerRadius)
    val activeTasks = remember(state.tasks) {
        state.tasks.filter { !it.isCompleted && it.status != TaskStatus.DONE }.take(3)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.cardFill)
            .border(theme.borderWidth, theme.cardBorder, shape)
            .testTag("quick_tasks_home_card")
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenAll),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.quick_tasks_title),
                fontFamily = fontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = theme.accent,
            )
            Text(
                text = "${state.pendingCount + state.waitingCount} active",
                fontFamily = fontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = theme.textSecondary,
            )
        }

        if (activeTasks.isEmpty()) {
            Text(
                text = "All tasks completed",
                fontFamily = fontFamily,
                fontSize = 12.5.sp,
                color = theme.textSecondary,
            )
        } else {
            activeTasks.forEach { task ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(theme.innerCornerRadius))
                        .clickable { onToggleTask(task.id) }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val boxShape = RoundedCornerShape(5.dp)
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(boxShape)
                            .border(1.5.dp, TaskCheckboxBorder, boxShape),
                    ) {
                        if (task.isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = theme.accent,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = task.title,
                        fontFamily = fontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = task.status.label,
                        fontFamily = fontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = theme.accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClockAlarmCard(
    state: LauncherUiState,
    onClockClick: () -> Unit,
    onAlarmClick: () -> Unit,
    onDateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val shape = RoundedCornerShape(theme.cardCornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(theme.cardFill)
            .border(theme.borderWidth, theme.cardBorder, shape)
            .clickable(onClick = onClockClick)
            .testTag("clock_alarm_card")
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Time + Accent Left Accent Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(6.5.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(theme.blockCornerRadius))
                    .background(theme.accent),
            )
            Spacer(modifier = Modifier.width(9.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = state.timeText,
                    fontFamily = fontFamily,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    color = theme.textPrimary,
                    letterSpacing = (-1.6).sp,
                    lineHeight = 44.sp,
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline(),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = state.amPm,
                    fontFamily = fontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = theme.textPrimary,
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline(),
                )
            }
        }

        Spacer(modifier = Modifier.height(13.dp))

        // Date Pill
        val pillShape = RoundedCornerShape(50)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(35.dp)
                .clip(pillShape)
                .background(theme.datePillFill)
                .clickable(onClick = onDateClick)
                .testTag("date_pill_button")
                .padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = state.dateText,
                fontFamily = fontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = theme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.cd_date_chevron),
                tint = theme.textPrimary,
                modifier = Modifier.size(19.dp),
            )
        }

        Spacer(modifier = Modifier.height(13.dp))

        // Next Alarm Row (opens system alarms)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onAlarmClick)
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            val alarmCd = stringResource(R.string.cd_alarm_icon)
            AlarmClockOutlineIcon(
                tint = theme.textPrimary,
                modifier = Modifier.semantics { contentDescription = alarmCd },
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = state.nextAlarmText,
                fontFamily = fontFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = theme.textPrimary,
                maxLines = 1,
            )
            if (state.isSystemAlarm) {
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.next_label),
                    fontFamily = fontFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = theme.textSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun WeatherNotificationCard(
    state: LauncherUiState,
    onWeatherClick: () -> Unit,
    onBellClick: () -> Unit,
    onMailClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val shape = RoundedCornerShape(theme.cardCornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(theme.weatherCardFill)
            .border(theme.borderWidth, theme.weatherCardBorder, shape)
            .testTag("weather_notification_card")
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top Weather Info (tap for live Weather city & refresh)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(theme.innerCornerRadius))
                .clickable(onClick = onWeatherClick)
                .testTag("weather_top_area")
                .padding(top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val weatherCd = stringResource(R.string.cd_weather_icon)
                    WeatherSunCloudIcon(modifier = Modifier.semantics { contentDescription = weatherCd })
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = state.temperature,
                        fontFamily = fontFamily,
                        fontSize = 31.sp,
                        fontWeight = FontWeight.Black,
                        color = theme.textPrimary,
                        letterSpacing = (-0.8).sp,
                        maxLines = 1,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = state.weatherCity,
                    fontFamily = fontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("weather_city_label"),
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = state.highLowText,
                    fontFamily = fontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.textPrimary,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .height(1.dp)
                        .background(WeatherDivider),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val compassCd = stringResource(
                        if (state.hasCompassSensor) R.string.cd_compass_direction else R.string.cd_wind_direction,
                    )
                    WindArrowIcon(
                        tint = theme.textPrimary,
                        rotationDegrees = if (state.hasCompassSensor) state.compassDegrees else 45f,
                        modifier = Modifier.semantics { contentDescription = compassCd },
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (state.hasCompassSensor) state.compassHeadingText else state.windText,
                        fontFamily = fontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = theme.textPrimary,
                        maxLines = 1,
                        modifier = Modifier.testTag("compass_heading_text"),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(11.dp))

        // Horizontal Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(WeatherDivider),
        )

        Spacer(modifier = Modifier.height(11.dp))

        // Bottom 3 Actionable Notification / Shortcut Counts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val bellCd = stringResource(R.string.cd_notifications)
            val mailCd = stringResource(R.string.cd_messages_count)
            val waCd = stringResource(R.string.cd_whatsapp_count)
            NotificationBadgeItem(
                count = state.bellCount,
                onClick = onBellClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                icon = {
                    BellOutlineIcon(
                        tint = theme.textPrimary,
                        modifier = Modifier.semantics { contentDescription = bellCd },
                    )
                },
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(WeatherDivider),
            )
            NotificationBadgeItem(
                count = state.mailCount,
                onClick = onMailClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                icon = {
                    MailOutlineIcon(
                        tint = theme.textPrimary,
                        modifier = Modifier.semantics { contentDescription = mailCd },
                    )
                },
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(WeatherDivider),
            )
            NotificationBadgeItem(
                count = state.whatsappCount,
                onClick = onWhatsAppClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                icon = {
                    WhatsAppOutlineIcon(
                        tint = theme.textPrimary,
                        modifier = Modifier.semantics { contentDescription = waCd },
                    )
                },
            )
        }
    }
}

@Composable
private fun NotificationBadgeItem(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        icon()
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(theme.accentBadge)
                .padding(horizontal = 5.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = count.toString(),
                fontFamily = fontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = theme.onAccent,
                lineHeight = 14.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DayProgressCard(
    state: LauncherUiState,
    onClick: () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val shape = RoundedCornerShape(theme.cardCornerRadius)
    val dayPrefix = stringResource(R.string.day_label)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(shape)
            .background(theme.dayCardFill)
            .border(theme.borderWidth, theme.dayCardBorder, shape)
            .clickable(onClick = onClick)
            .testTag("day_progress_card")
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = theme.textPrimary)) {
                    append("$dayPrefix ")
                }
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = theme.textPrimary)) {
                    append(state.dayDurationText)
                }
            },
            fontFamily = fontFamily,
            fontSize = 13.sp,
            maxLines = 1,
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .width(1.2.dp)
                .height(24.dp)
                .background(DayDivider),
        )

        Spacer(modifier = Modifier.width(9.dp))

        // Segmented Progress Blocks (1 block per hour of active day window)
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (index in 0 until state.dayTotalSegments) {
                val isActive = index < state.dayFilledSegments
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(15.dp)
                        .clip(RoundedCornerShape(theme.blockCornerRadius))
                        .background(if (isActive) theme.accent else DayInactiveBlock),
                )
            }
        }

        Spacer(modifier = Modifier.width(9.dp))

        Box(
            modifier = Modifier
                .width(1.2.dp)
                .height(24.dp)
                .background(DayDivider),
        )

        Spacer(modifier = Modifier.width(9.dp))

        Text(
            text = "${state.dayProgressPercent}%",
            fontFamily = fontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = theme.textPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun CategoryShortcutsCard(
    state: LauncherUiState,
    onCategoryClick: (WorkspaceFilter) -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val shape = RoundedCornerShape(theme.cardCornerRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .clip(shape)
            .background(theme.categoryCardFill)
            .border(theme.borderWidth, theme.categoryCardBorder, shape)
            .testTag("category_shortcuts_card"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val workCd = stringResource(R.string.cd_work_category)
        val homeCd = stringResource(R.string.cd_home_category)
        val focusCd = stringResource(R.string.cd_focus_category)
        CategoryCountItem(
            count = state.workCount,
            onClick = { onCategoryClick(WorkspaceFilter.WORK) },
            modifier = Modifier.weight(1f),
            icon = {
                BriefcaseMintIcon(
                    tint = theme.categoryIconTint,
                    modifier = Modifier.semantics { contentDescription = workCd },
                )
            },
        )
        Box(
            modifier = Modifier
                .width(1.5.dp)
                .height(42.dp)
                .background(theme.categoryIconTint.copy(alpha = 0.7f)),
        )
        CategoryCountItem(
            count = state.homeCount,
            onClick = { onCategoryClick(WorkspaceFilter.PERSONAL) },
            modifier = Modifier.weight(1f),
            icon = {
                HomeMintIcon(
                    tint = theme.categoryIconTint,
                    modifier = Modifier.semantics { contentDescription = homeCd },
                )
            },
        )
        Box(
            modifier = Modifier
                .width(1.5.dp)
                .height(42.dp)
                .background(theme.categoryIconTint.copy(alpha = 0.7f)),
        )
        CategoryCountItem(
            count = state.focusCount,
            onClick = { onCategoryClick(WorkspaceFilter.ALL) },
            modifier = Modifier.weight(1f),
            icon = {
                TargetMintIcon(
                    tint = theme.categoryIconTint,
                    modifier = Modifier.semantics { contentDescription = focusCd },
                )
            },
        )
    }
}

@Composable
private fun CategoryCountItem(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        icon()
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .width(42.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(theme.innerCornerRadius))
                .background(CategoryCountBg),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = count.toString(),
                fontFamily = fontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = theme.textPrimary,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ZikrCounterCard(
    state: LauncherUiState,
    onClick: () -> Unit,
    onOptionsClick: () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val shape = RoundedCornerShape(theme.cardCornerRadius)
    val countLabel = stringResource(R.string.count_label)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(shape)
            .background(theme.zikrCardFill)
            .border(theme.borderWidth, theme.zikrCardBorder, shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onOptionsClick,
            )
            .testTag("zikr_counter_card")
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(6.5.dp)
                .height(52.dp)
                .clip(RoundedCornerShape(theme.blockCornerRadius))
                .background(theme.accent),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = state.zikrArabic,
                fontFamily = ArabicFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = theme.textPrimary,
                lineHeight = 30.sp,
                maxLines = 1,
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = theme.textSecondary, fontWeight = FontWeight.Medium)) {
                        append("$countLabel ")
                    }
                    withStyle(SpanStyle(color = theme.textPrimary, fontWeight = FontWeight.ExtraBold)) {
                        append(state.zikrCount.toString())
                    }
                },
                fontFamily = fontFamily,
                fontSize = 15.sp,
                maxLines = 1,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = state.zikrCount.toString(),
                fontFamily = fontFamily,
                fontSize = 23.sp,
                fontWeight = FontWeight.Black,
                color = theme.accent,
                maxLines = 1,
            )
            Text(
                text = " / ${state.zikrTarget}",
                fontFamily = fontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = theme.textPrimary,
                maxLines = 1,
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onOptionsClick)
                    .testTag("zikr_options_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.cd_zikr_chevron),
                    tint = theme.textPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun MediaPlayerCard(
    state: LauncherUiState,
    eqSpectrum: FloatArray,
    onMediaPanelClick: () -> Unit,
    onMediaEqClick: () -> Unit,
    onAdjustVolumeStep: (Int) -> Unit,
    onPrevClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val shape = RoundedCornerShape(theme.cardCornerRadius)
    val density = LocalDensity.current
    val stepPx = with(density) { 10.dp.toPx() }
    var dragAccum by remember { mutableFloatStateOf(0f) }
    var showVolumeHud by remember { mutableStateOf(false) }
    var lastVolumeEventTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(lastVolumeEventTime) {
        if (lastVolumeEventTime > 0L) {
            delay(1200L)
            showVolumeHud = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .clip(shape)
            .background(theme.mediaCardFill)
            .border(
                width = if (showVolumeHud) (theme.borderWidth + 0.5.dp) else theme.borderWidth,
                color = if (showVolumeHud) theme.accent else theme.mediaCardBorder,
                shape = shape,
            )
            .pointerInput(stepPx) {
                detectVerticalDragGestures(
                    onDragStart = {
                        dragAccum = 0f
                        showVolumeHud = true
                        lastVolumeEventTime = System.currentTimeMillis()
                    },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                        while (dragAccum <= -stepPx) {
                            dragAccum += stepPx
                            onAdjustVolumeStep(1)
                            lastVolumeEventTime = System.currentTimeMillis()
                        }
                        while (dragAccum >= stepPx) {
                            dragAccum -= stepPx
                            onAdjustVolumeStep(-1)
                            lastVolumeEventTime = System.currentTimeMillis()
                        }
                    },
                )
            }
            .testTag("media_player_card"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onMediaEqClick)
                    .padding(vertical = 4.dp)
                    .testTag("media_line_eq"),
                contentAlignment = Alignment.Center,
            ) {
                WaveformVisualizer(
                    isPlaying = state.isPlaying,
                    spectrumBands = eqSpectrum,
                )
            }

            Spacer(modifier = Modifier.width(9.dp))

            Box(
                modifier = Modifier
                    .width(1.2.dp)
                    .height(42.dp)
                    .background(MediaDivider),
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(theme.innerCornerRadius))
                    .clickable(onClick = onMediaPanelClick)
                    .semantics {
                        contentDescription = "${state.mediaAppName}: ${state.trackTitle}"
                    }
                    .testTag("media_info_area")
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = state.mediaAppName,
                        fontFamily = fontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = theme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text(
                        text = "${state.mediaVolumePercent}%",
                        fontFamily = fontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = theme.accent.copy(alpha = 0.85f),
                        maxLines = 1,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = state.trackTitle,
                    fontFamily = fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(2.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                MediaControlButton(
                    isHighlighted = false,
                    testTag = "media_prev_button",
                    contentDescriptionText = stringResource(R.string.cd_previous_track),
                    onClick = onPrevClick,
                ) {
                    MediaPrevIcon(tint = theme.textPrimary)
                }
                MediaControlButton(
                    isHighlighted = true,
                    testTag = "media_play_pause_button",
                    contentDescriptionText = stringResource(
                        if (state.isPlaying) R.string.cd_pause_track else R.string.cd_play_track,
                    ),
                    onClick = onPlayPauseClick,
                ) {
                    if (state.isPlaying) {
                        MediaPauseIcon(tint = theme.textPrimary)
                    } else {
                        MediaPlayIcon(tint = theme.textPrimary)
                    }
                }
                MediaControlButton(
                    isHighlighted = false,
                    testTag = "media_next_button",
                    contentDescriptionText = stringResource(R.string.cd_next_track),
                    onClick = onNextClick,
                ) {
                    MediaNextIcon(tint = theme.textPrimary)
                }
            }
        }

        AnimatedVisibility(
            visible = showVolumeHud,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .background(DayInactiveBlock),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((state.mediaVolumePercent / 100f).coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(theme.accent),
                )
            }
        }

        AnimatedVisibility(
            visible = showVolumeHud,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(theme.accent)
                    .padding(horizontal = 8.dp, vertical = 1.5.dp),
            ) {
                Text(
                    text = "VOL ${state.mediaVolumePercent}%",
                    fontFamily = fontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = theme.onAccent,
                )
            }
        }
    }
}

@Composable
private fun MediaControlButton(
    isHighlighted: Boolean,
    testTag: String,
    contentDescriptionText: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val visualShape = RoundedCornerShape(theme.innerCornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = contentDescriptionText }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp),
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(visualShape)
                .background(if (isHighlighted) theme.mediaPauseBg else MediaButtonBg)
                .border(
                    width = if (isHighlighted) 1.6.dp else 1.dp,
                    color = if (isHighlighted) theme.accent else MediaButtonBorder,
                    shape = visualShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoritesAppStrip(
    favoriteApps: List<DrawerAppItem>,
    onAppClick: (DrawerAppItem) -> Unit,
    onAppLongClick: (DrawerAppItem) -> Unit,
    onAddClick: () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .padding(bottom = 26.dp)
            .testTag("launcher_dock_bar"),
    ) {
        val spacing = 10.dp
        val tileSize = ((maxWidth - spacing * 4) / 5f).coerceIn(58.dp, 72.dp)
        val tileShape = RoundedCornerShape(theme.tileCornerRadius)

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(tileSize)
                .testTag("favorites_single_line_strip"),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(favoriteApps, key = { it.key }) { app ->
                Box(
                    modifier = Modifier
                        .size(tileSize)
                        .clip(tileShape)
                        .background(theme.dockTileBg)
                        .border(theme.borderWidth, theme.dockTileBorder, tileShape)
                        .semantics { contentDescription = app.name }
                        .combinedClickable(
                            onClick = { onAppClick(app) },
                            onLongClick = { onAppLongClick(app) },
                        )
                        .testTag("dock_${app.key}_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    AppTileIconView(
                        app = app,
                        iconSizeDp = 31.dp,
                        forceWhiteTint = true,
                    )
                }
            }

            item(key = "add_favorite_tile") {
                val addCd = stringResource(R.string.cd_add_favorite)
                Box(
                    modifier = Modifier
                        .size(tileSize)
                        .clip(tileShape)
                        .background(theme.dockTileBg)
                        .border(theme.borderWidth, theme.accent.copy(alpha = 0.55f), tileShape)
                        .semantics { contentDescription = addCd }
                        .clickable(onClick = onAddClick)
                        .testTag("dock_add_favorite_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = theme.accent,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        }
    }
}

private fun launchIntentSafely(context: Context, intent: Intent): Boolean {
    return runCatching {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

@Preview(showBackground = true, widthDp = 392, heightDp = 820)
@Composable
private fun LauncherHomeScreenPreview() {
    NoorLauncherTheme {
        LauncherHomeScreen(state = LauncherUiState())
    }
}
