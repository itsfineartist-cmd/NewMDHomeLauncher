package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.home.AppDrawerScreen
import com.example.ui.home.FavoritesManagerSheetContent
import com.example.ui.home.LauncherHomeRoute
import com.example.ui.home.LauncherSettingsOverlay
import com.example.ui.home.LauncherViewModel
import com.example.ui.home.WeatherDetailSheetContent
import com.example.ui.home.WorkspaceScreen
import com.example.ui.theme.NoorLauncherTheme
import com.example.ui.theme.resolveLauncherThemeTokens
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            NoorLauncherRoot()
        }
    }
}

private enum class SettingsSubSheet {
    FAVORITES,
    WEATHER,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoorLauncherRoot(
    viewModel: LauncherViewModel = viewModel(
        factory = LauncherViewModel.factory(LocalContext.current),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    NoorLauncherTheme(state = uiState) {
        val theme = resolveLauncherThemeTokens(uiState)
        // Page 0: Workspace (swipe right from Home)
        // Page 1: Home (initial screen)
        // Page 2: All Apps Drawer (slide left from Home)
        val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })
        val scope = rememberCoroutineScope()
        var showLauncherSettings by remember { mutableStateOf(false) }
        var activeSubSheet by remember { mutableStateOf<SettingsSubSheet?>(null) }

        BackHandler(enabled = !showLauncherSettings && pagerState.currentPage != 1) {
            scope.launch {
                pagerState.animateScrollToPage(1)
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                when (page) {
                    0 -> WorkspaceScreen(
                        state = uiState,
                        onSelectFilter = viewModel::selectWorkspaceFilter,
                        onSelectStatusFilter = viewModel::selectStatusFilter,
                        onSelectSortOption = viewModel::selectSortOption,
                        onCycleDueFilter = viewModel::cycleDueFilter,
                        onToggleSearch = viewModel::toggleSearch,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onToggleTaskCompletion = viewModel::toggleTaskCompletion,
                        onToggleTaskStatus = viewModel::toggleTaskStatus,
                        onDeleteTask = viewModel::deleteTask,
                        onAddTask = viewModel::addTask,
                        onImportTasks = viewModel::importTasks,
                        onToggle24HourClock = { use24h ->
                            viewModel.updateDaySchedule(
                                startHour = uiState.dayStartHour,
                                startMinute = uiState.dayStartMinute,
                                lengthHours = uiState.dayLengthHours,
                                use24Hour = use24h,
                            )
                        },
                        onToggleHaptic = viewModel::setHapticEnabled,
                        onOpenLauncherSettings = { showLauncherSettings = true },
                    )
                    1 -> LauncherHomeRoute(
                        viewModel = viewModel,
                        onOpenWorkspace = { filter ->
                            viewModel.selectWorkspaceFilter(filter)
                            scope.launch {
                                pagerState.animateScrollToPage(0)
                            }
                        },
                        onOpenLauncherSettings = { showLauncherSettings = true },
                    )
                    2 -> AppDrawerScreen(
                        state = uiState,
                        onSelectFilter = viewModel::selectDrawerFilter,
                        onToggleSearch = viewModel::toggleDrawerSearch,
                        onSearchQueryChange = viewModel::updateDrawerSearchQuery,
                        onSelectIndexLetter = viewModel::selectIndexLetter,
                        onResetFilters = viewModel::resetDrawerFilters,
                        onAppLaunch = viewModel::recordAppLaunched,
                        onToggleFavoriteApp = viewModel::toggleFavoriteApp,
                        onMoveFavoriteApp = viewModel::moveFavoriteApp,
                        onResetFavorites = viewModel::resetFavoriteApps,
                        onOpenLauncherSettings = { showLauncherSettings = true },
                    )
                }
            }

            AnimatedVisibility(
                visible = showLauncherSettings,
                enter = fadeIn() + slideInVertically { it / 8 },
                exit = fadeOut() + slideOutVertically { it / 8 },
            ) {
                LauncherSettingsOverlay(
                    state = uiState,
                    onClose = { showLauncherSettings = false },
                    onSelectThemePreset = viewModel::selectThemePreset,
                    onSelectAccentColor = viewModel::selectAccentColor,
                    onSelectBackgroundTone = viewModel::selectBackgroundTone,
                    onSelectTextTone = viewModel::selectTextTone,
                    onSelectBorderContrast = viewModel::selectBorderContrast,
                    onSelectFontOption = viewModel::selectFontOption,
                    onSelectFontScale = viewModel::selectFontScale,
                    onSetCornerRadius = viewModel::setCornerRadius,
                    onToggleHomeWidget = viewModel::toggleHomeWidget,
                    onMoveHomeWidget = viewModel::moveHomeWidget,
                    onResetHomeWidgets = viewModel::resetHomeWidgets,
                    onManageFavorites = { activeSubSheet = SettingsSubSheet.FAVORITES },
                    onUpdateDaySchedule = viewModel::updateDaySchedule,
                    onToggleHaptic = viewModel::setHapticEnabled,
                    onOpenWeatherSettings = { activeSubSheet = SettingsSubSheet.WEATHER },
                    onResetAllSettings = viewModel::resetAllSettings,
                )
            }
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

        if (activeSubSheet != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { activeSubSheet = null },
                sheetState = sheetState,
                containerColor = theme.workspaceContainerBg,
                contentColor = theme.textPrimary,
            ) {
                when (activeSubSheet) {
                    SettingsSubSheet.FAVORITES -> FavoritesManagerSheetContent(
                        favoriteApps = favoriteApps,
                        allAvailableApps = allCatalogApps,
                        favoriteKeys = uiState.favoriteAppKeys.toSet(),
                        onToggleFavorite = viewModel::toggleFavoriteApp,
                        onMoveFavorite = viewModel::moveFavoriteApp,
                        onResetDefaults = viewModel::resetFavoriteApps,
                        onClose = { activeSubSheet = null },
                    )
                    SettingsSubSheet.WEATHER -> WeatherDetailSheetContent(
                        state = uiState,
                        onRefresh = viewModel::refreshWeather,
                        onUseDeviceLocation = { viewModel.syncWeatherFromDeviceLocation(context) },
                        onSelectCity = viewModel::selectWeatherCity,
                        onSearchCities = viewModel::searchWeatherCities,
                        onClose = { activeSubSheet = null },
                    )
                    null -> Unit
                }
            }
        }
    }
}
