package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.apps.InstalledAppsLoader
import com.example.ui.theme.DrawerActionBg
import com.example.ui.theme.DrawerActionBorder
import com.example.ui.theme.DrawerDivider
import com.example.ui.theme.DrawerFilterBg
import com.example.ui.theme.DrawerFilterBorder
import com.example.ui.theme.DrawerHandlePill
import com.example.ui.theme.LocalLauncherFontFamily
import com.example.ui.theme.LocalLauncherTheme
import com.example.ui.theme.NoorLauncherTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerScreen(
    state: LauncherUiState,
    onSelectFilter: (DrawerFilter) -> Unit = {},
    onToggleSearch: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onSelectIndexLetter: (String) -> Unit = {},
    onResetFilters: () -> Unit = {},
    onAppLaunch: (String) -> Unit = {},
    onToggleFavoriteApp: (String) -> Unit = {},
    onMoveFavoriteApp: (String, Int) -> Unit = { _, _ -> },
    onResetFavorites: () -> Unit = {},
    onOpenLauncherSettings: () -> Unit = {},
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showMenu by remember { mutableStateOf(false) }
    var showFavoritesSheet by remember { mutableStateOf(false) }

    val bgBrush = remember(theme.screenBgTop, theme.screenBgBottom) {
        Brush.verticalGradient(colors = listOf(theme.screenBgTop, theme.screenBgBottom))
    }
    val sheetBrush = remember(theme.drawerSheetTop, theme.drawerSheetBottom) {
        Brush.verticalGradient(colors = listOf(theme.drawerSheetTop, theme.drawerSheetBottom))
    }

    val filteredApps = remember(
        state.drawerApps,
        state.drawerFilter,
        state.drawerSearchQuery,
        state.selectedIndexLetter,
    ) {
        state.drawerApps.filter { app ->
            val matchesFilter = state.drawerFilter == DrawerFilter.ALL || app.category == state.drawerFilter
            val matchesQuery = state.drawerSearchQuery.isBlank() ||
                app.name.contains(state.drawerSearchQuery, ignoreCase = true)
            val matchesLetter = state.selectedIndexLetter == null ||
                (state.selectedIndexLetter == "#" && app.name.firstOrNull()?.isDigit() == true) ||
                app.name.startsWith(state.selectedIndexLetter, ignoreCase = true)
            matchesFilter && matchesQuery && matchesLetter
        }
    }

    val allCatalogApps = remember(state.dockCatalogApps, state.drawerApps) {
        val seenKeys = mutableSetOf<String>()
        buildList {
            state.dockCatalogApps.forEach { if (seenKeys.add(it.key)) add(it) }
            state.drawerApps.forEach { if (seenKeys.add(it.key)) add(it) }
        }
    }

    val favoriteKeysSet = remember(state.favoriteAppKeys) { state.favoriteAppKeys.toSet() }
    val favoriteApps = remember(state.favoriteAppKeys, allCatalogApps) {
        val byKey = allCatalogApps.associateBy { it.key }
        state.favoriteAppKeys.mapNotNull { byKey[it] }
    }

    val recentApps = remember(state.recentlyUsedKeys, allCatalogApps) {
        val byKey = allCatalogApps.associateBy { it.key }
        state.recentlyUsedKeys.mapNotNull { byKey[it] }
    }

    fun handleAppClick(app: DrawerAppItem) {
        if (app.id == AppIconId.MD_SETTINGS) {
            onOpenLauncherSettings()
            return
        }
        onAppLaunch(app.key)
        val launched = InstalledAppsLoader.launchApp(context, app)
        if (!launched) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.app_not_installed_msg, app.name),
                )
            }
        }
    }

    fun handleAppLongClick(app: DrawerAppItem) {
        if (app.id == AppIconId.MD_SETTINGS) {
            onOpenLauncherSettings()
            return
        }
        if (state.hapticFeedbackEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        val wasFavorite = app.key in favoriteKeysSet
        if (wasFavorite && state.favoriteAppKeys.size <= 1) return
        onToggleFavoriteApp(app.key)
        scope.launch {
            val msgRes = if (wasFavorite) R.string.removed_from_favorites_msg else R.string.added_to_favorites_msg
            snackbarHostState.showSnackbar(context.getString(msgRes, app.name))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.TopCenter,
    ) {
        val sheetCorner = theme.cardCornerRadius.coerceAtLeast(8.dp)
        val sheetShape = RoundedCornerShape(topStart = sheetCorner, topEnd = sheetCorner)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(top = 6.dp)
                .clip(sheetShape)
                .background(sheetBrush)
                .border(theme.borderWidth, theme.drawerSheetBorder, sheetShape)
                .padding(horizontal = 14.dp),
        ) {
            // Top Handle Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(DrawerHandlePill),
                )
            }

            // Header: 2x2 Grid Logo + "All Apps" + Search, MD Settings & Overflow Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_header"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val logoCd = stringResource(R.string.cd_drawer_logo)
                DrawerGridLogoIcon(modifier = Modifier.semantics { contentDescription = logoCd })
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.drawer_title),
                    fontFamily = fontFamily,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.textPrimary,
                    letterSpacing = (-0.4).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                DrawerCircleActionButton(
                    testTag = "drawer_settings_button",
                    contentDescriptionText = stringResource(R.string.cd_drawer_settings),
                    isHighlighted = false,
                    onClick = onOpenLauncherSettings,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = theme.accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                DrawerCircleActionButton(
                    testTag = "drawer_search_button",
                    contentDescriptionText = stringResource(R.string.cd_drawer_search),
                    isHighlighted = state.isDrawerSearchActive,
                    onClick = onToggleSearch,
                ) {
                    Icon(
                        imageVector = if (state.isDrawerSearchActive) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = null,
                        tint = theme.textPrimary,
                        modifier = Modifier.size(21.dp),
                    )
                }
                Box {
                    DrawerCircleActionButton(
                        testTag = "drawer_menu_button",
                        contentDescriptionText = stringResource(R.string.cd_drawer_menu),
                        isHighlighted = false,
                        onClick = { showMenu = true },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = null,
                            tint = theme.textPrimary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        containerColor = theme.workspaceContainerBg,
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.menu_launcher_settings),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.accent,
                                )
                            },
                            onClick = {
                                showMenu = false
                                onOpenLauncherSettings()
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.menu_manage_favorites),
                                    fontFamily = fontFamily,
                                    color = theme.textPrimary,
                                )
                            },
                            onClick = {
                                showMenu = false
                                showFavoritesSheet = true
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.menu_clear_filters),
                                    fontFamily = fontFamily,
                                    color = theme.textPrimary,
                                )
                            },
                            onClick = {
                                showMenu = false
                                onResetFilters()
                            },
                        )
                    }
                }
            }

            AnimatedVisibility(visible = state.isDrawerSearchActive) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.drawerSearchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search_apps_hint),
                                fontFamily = fontFamily,
                                fontSize = 14.sp,
                                color = theme.textMuted,
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(theme.innerCornerRadius),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = theme.accent,
                            unfocusedBorderColor = DrawerActionBorder,
                            focusedTextColor = theme.textPrimary,
                            unfocusedTextColor = theme.textPrimary,
                            focusedContainerColor = DrawerActionBg,
                            unfocusedContainerColor = DrawerActionBg,
                            cursorColor = theme.accent,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("drawer_search_input"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Pills: All | Work | Personal | Tools
            DrawerFilterRow(
                selectedFilter = state.drawerFilter,
                onSelectFilter = onSelectFilter,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Middle: 5-Column App Grid + Right A-Z Alphabet Index Rail
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                if (filteredApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.no_apps_match),
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            color = theme.textMuted,
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        filteredApps.chunked(5).forEach { rowApps ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowApps.forEach { app ->
                                    DrawerAppTile(
                                        app = app,
                                        isFavorite = app.key in favoriteKeysSet,
                                        onClick = { handleAppClick(app) },
                                        onLongClick = { handleAppLongClick(app) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat(5 - rowApps.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Right A-Z Index Rail
                AlphabetIndexRail(
                    selectedLetter = state.selectedIndexLetter,
                    onSelectLetter = onSelectIndexLetter,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(DrawerDivider),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Recently Used Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_recent_header"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ClockWaitingIcon(
                    tint = theme.drawerIconLime,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.recently_used_heading),
                    fontFamily = fontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.textPrimary,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Recently Used 5-App Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 14.dp, bottom = 18.dp)
                    .testTag("drawer_recent_row"),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                recentApps.forEach { app ->
                    DrawerAppTile(
                        app = app,
                        isFavorite = app.key in favoriteKeysSet,
                        onClick = { handleAppClick(app) },
                        onLongClick = { handleAppLongClick(app) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp, start = 16.dp, end = 16.dp),
        )
    }

    if (showFavoritesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFavoritesSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = theme.workspaceContainerBg,
            contentColor = theme.textPrimary,
        ) {
            FavoritesManagerSheetContent(
                favoriteApps = favoriteApps,
                allAvailableApps = allCatalogApps,
                favoriteKeys = favoriteKeysSet,
                onToggleFavorite = onToggleFavoriteApp,
                onMoveFavorite = onMoveFavoriteApp,
                onResetDefaults = onResetFavorites,
                onClose = { showFavoritesSheet = false },
            )
        }
    }
}

@Composable
private fun DrawerCircleActionButton(
    testTag: String,
    contentDescriptionText: String,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    val theme = LocalLauncherTheme.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = contentDescriptionText }
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(DrawerActionBg)
                .border(
                    width = 1.dp,
                    color = if (isHighlighted) theme.accent else DrawerActionBorder,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
    }
}

@Composable
private fun DrawerFilterRow(
    selectedFilter: DrawerFilter,
    onSelectFilter: (DrawerFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("drawer_filter_row"),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DrawerFilterChip(
            label = stringResource(R.string.filter_all),
            selected = selectedFilter == DrawerFilter.ALL,
            testTag = "drawer_filter_all",
            onClick = { onSelectFilter(DrawerFilter.ALL) },
            modifier = Modifier.weight(0.75f),
        )
        DrawerFilterChip(
            label = stringResource(R.string.filter_work),
            selected = selectedFilter == DrawerFilter.WORK,
            testTag = "drawer_filter_work",
            onClick = { onSelectFilter(DrawerFilter.WORK) },
            modifier = Modifier.weight(0.95f),
            leadingIcon = { tint -> SmallBriefcaseIcon(sizeDp = 15.dp, tint = tint) },
        )
        DrawerFilterChip(
            label = stringResource(R.string.filter_personal),
            selected = selectedFilter == DrawerFilter.PERSONAL,
            testTag = "drawer_filter_personal",
            onClick = { onSelectFilter(DrawerFilter.PERSONAL) },
            modifier = Modifier.weight(1.18f),
            leadingIcon = { tint -> SmallHomeIcon(sizeDp = 15.dp, tint = tint) },
        )
        DrawerFilterChip(
            label = stringResource(R.string.filter_tools),
            selected = selectedFilter == DrawerFilter.TOOLS,
            testTag = "drawer_filter_tools",
            onClick = { onSelectFilter(DrawerFilter.TOOLS) },
            modifier = Modifier.weight(0.95f),
            leadingIcon = { tint -> SmallWrenchIcon(sizeDp = 15.dp, tint = tint) },
        )
    }
}

@Composable
private fun DrawerFilterChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val shape = RoundedCornerShape(50)
    val contentColor = if (selected) theme.onAccent else theme.textPrimary
    Row(
        modifier = modifier
            .height(48.dp)
            .padding(vertical = 5.dp)
            .clip(shape)
            .background(if (selected) theme.accent else DrawerFilterBg)
            .border(
                width = 1.dp,
                color = if (selected) theme.accent else DrawerFilterBorder,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leadingIcon != null) {
            leadingIcon(contentColor)
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = label,
            fontFamily = fontFamily,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppTile(
    app: DrawerAppItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val tileShape = RoundedCornerShape(theme.tileCornerRadius)
    Column(
        modifier = modifier
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .testTag("drawer_app_${app.key}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(tileShape)
                .background(theme.drawerAppTileBg)
                .border(
                    width = theme.borderWidth,
                    color = if (app.id == AppIconId.MD_SETTINGS) theme.accent.copy(alpha = 0.65f) else theme.drawerAppTileBorder,
                    shape = tileShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            AppTileIconView(
                app = app,
                iconSizeDp = 27.dp,
            )
            if (isFavorite) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = theme.accent.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(10.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.name,
            fontFamily = fontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = theme.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AlphabetIndexRail(
    selectedLetter: String?,
    onSelectLetter: (String) -> Unit,
) {
    val theme = LocalLauncherTheme.current
    val fontFamily = LocalLauncherFontFamily.current
    val letters = remember {
        listOf("#") + ('A'..'Z').map { it.toString() }
    }
    Column(
        modifier = Modifier
            .width(14.dp)
            .testTag("drawer_alphabet_rail"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        letters.forEach { letter ->
            val isSelected = selectedLetter == letter
            Text(
                text = letter,
                fontFamily = fontFamily,
                fontSize = 9.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) theme.accent else theme.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectLetter(letter) },
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 392, heightDp = 820)
@Composable
private fun AppDrawerScreenPreview() {
    NoorLauncherTheme {
        AppDrawerScreen(state = LauncherUiState())
    }
}
