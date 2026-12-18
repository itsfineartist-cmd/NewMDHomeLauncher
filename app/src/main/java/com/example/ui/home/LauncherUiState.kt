package com.example.ui.home

import androidx.compose.runtime.Immutable

enum class TaskCategory(val label: String) {
    WORK("Work"),
    PERSONAL("Personal"),
    GOALS("Goals"),
}

enum class TaskStatus(val label: String) {
    PENDING("Pending"),
    WAITING("Waiting"),
    DONE("Done"),
}

enum class WorkspaceFilter(val label: String) {
    ALL("All"),
    WORK("Work"),
    PERSONAL("Personal"),
}

enum class DueFilter(val label: String) {
    TODAY("Today"),
    TOMORROW("Tomorrow"),
    THIS_WEEK("This Week"),
    ALL_DATES("All Dates"),
}

enum class TaskSortOption(val label: String) {
    NEWEST("Newest"),
    STATUS("Status"),
    TITLE_AZ("A\u2013Z"),
    DUE("Due"),
}

enum class WorkspaceQuickSection(val title: String) {
    CALENDAR("Calendar"),
    GOALS("Goals"),
    REPORTS("Reports"),
    SETTINGS("Settings"),
}

enum class DrawerFilter(val label: String) {
    ALL("All"),
    WORK("Work"),
    PERSONAL("Personal"),
    TOOLS("Tools"),
}

enum class ThemePreset(
    val label: String,
    val accentHex: Long,
    val backgroundTone: BackgroundTone,
) {
    NEON_LIME("Neon Lime", 0xFF8BF601L, BackgroundTone.SLATE_DARK),
    CYBER_CYAN("Cyber Cyan", 0xFF00E5FFL, BackgroundTone.MIDNIGHT_BLUE),
    AMBER_GOLD("Amber Gold", 0xFFFFB300L, BackgroundTone.WARM_OBSIDIAN),
    EMERALD("Emerald", 0xFF10B981L, BackgroundTone.FOREST_DARK),
    CRIMSON("Crimson", 0xFFFF4D6DL, BackgroundTone.ROSE_DARK),
    VIOLET("Violet", 0xFFA855F7L, BackgroundTone.DUSK_VIOLET),
    AMOLED("AMOLED", 0xFF8BF601L, BackgroundTone.AMOLED_BLACK),
}

enum class BackgroundTone(
    val label: String,
    val bgTopHex: Long,
    val bgMidHex: Long,
    val bgBottomHex: Long,
    val cardFillHex: Long,
    val cardBorderHex: Long,
    val drawerTopHex: Long,
    val drawerBottomHex: Long,
) {
    SLATE_DARK("Slate", 0xFF0E1117L, 0xFF090C13L, 0xFF07090EL, 0xFF15161BL, 0xFF5D5F62L, 0xFF1B2224L, 0xFF0D1114L),
    AMOLED_BLACK("AMOLED", 0xFF000000L, 0xFF000000L, 0xFF000000L, 0xFF0B0C0EL, 0xFF3E4044L, 0xFF0A0C0EL, 0xFF000000L),
    MIDNIGHT_BLUE("Midnight", 0xFF08101AL, 0xFF060B12L, 0xFF04080EL, 0xFF101925L, 0xFF42546AL, 0xFF121E2BL, 0xFF080E16L),
    FOREST_DARK("Forest", 0xFF081410L, 0xFF060E0BL, 0xFF040907L, 0xFF101E19L, 0xFF3F5B50L, 0xFF11211BL, 0xFF070F0CL),
    WARM_OBSIDIAN("Obsidian", 0xFF14110DL, 0xFF0E0B08L, 0xFF090705L, 0xFF1C1712L, 0xFF5C5044L, 0xFF1F1A14L, 0xFF0D0A07L),
    ROSE_DARK("Rose Dark", 0xFF140B0FL, 0xFF0E070AL, 0xFF090406L, 0xFF1C1116L, 0xFF5E414CL, 0xFF201319L, 0xFF0D0609L),
    DUSK_VIOLET("Dusk", 0xFF100C18L, 0xFF0B0812L, 0xFF07050CL, 0xFF181324L, 0xFF52446BL, 0xFF1C1629L, 0xFF0A0810L),
}

enum class TextToneOption(
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long,
) {
    PURE_WHITE("Pure White", 0xFFFFFFFFL, 0xFFC2C2BFL),
    WARM_IVORY("Warm Ivory", 0xFFF7F2E7L, 0xFFC9C0B2L),
    COOL_ICE("Cool Ice", 0xFFE8F4FFL, 0xFFAABED1L),
    SOFT_MINT("Soft Mint", 0xFFE9FCECL, 0xFFB0CDB8L),
}

enum class BorderContrastOption(val label: String, val alphaMultiplier: Float, val widthDp: Float) {
    SUBTLE("Subtle", 0.45f, 0.8f),
    DEFAULT("Balanced", 1.0f, 1.0f),
    CRISP("Crisp", 1.35f, 1.3f),
}

enum class LauncherFontOption(val label: String) {
    INTER("Inter"),
    SPACE_GROTESK("Space Grotesk"),
    PLUS_JAKARTA("Jakarta Sans"),
    OUTFIT("Outfit"),
    JETBRAINS_MONO("JetBrains Mono"),
    LORA("Lora Serif"),
}

enum class LauncherFontScale(val label: String, val multiplier: Float) {
    COMPACT("Compact", 0.90f),
    NORMAL("Default", 1.00f),
    LARGE("Large", 1.08f),
    EXTRA_LARGE("XL", 1.15f),
}

enum class HomeWidgetType(
    val label: String,
    val description: String,
) {
    CLOCK_ALARM("Clock & Alarm", "Live time, date pill & next alarm"),
    WEATHER_NOTIFS("Weather & Alerts", "Temp, city, compass & unread badges"),
    DAY_PROGRESS("Day Progress", "Hourly progress blocks for your day window"),
    CATEGORY_COUNTS("Task Summary", "Pending + Waiting counts for Work, Personal & Goals"),
    ZIKR_COUNTER("Tasbih / Zikr", "Interactive Dhikr counter & target progress"),
    MEDIA_DECK("Media Deck & EQ", "App player controls, slide volume & Line EQ"),
    QUICK_TASKS("Quick Tasks", "Top active Workspace tasks right on Home"),
    FAVORITES_DOCK("Favorites Strip", "Single-line scrollable app dock at bottom"),
}

fun defaultEnabledHomeWidgets(): List<HomeWidgetType> = listOf(
    HomeWidgetType.CLOCK_ALARM,
    HomeWidgetType.WEATHER_NOTIFS,
    HomeWidgetType.DAY_PROGRESS,
    HomeWidgetType.CATEGORY_COUNTS,
    HomeWidgetType.ZIKR_COUNTER,
    HomeWidgetType.MEDIA_DECK,
    HomeWidgetType.FAVORITES_DOCK,
)

fun accentColorSwatches(): List<Pair<String, Long>> = listOf(
    "Neon Lime" to 0xFF8BF601L,
    "Cyber Cyan" to 0xFF00E5FFL,
    "Emerald" to 0xFF10B981L,
    "Amber Gold" to 0xFFFFB300L,
    "Electric Orange" to 0xFFFF6D00L,
    "Crimson" to 0xFFFF4D6DL,
    "Violet" to 0xFFA855F7L,
    "Sky Blue" to 0xFF38BDF8L,
    "Mint" to 0xFF4ADE80L,
    "Pure Ice" to 0xFFE2E8F0L,
)

enum class AppIconId {
    BROWSER,
    CALCULATOR,
    CALENDAR,
    CAMERA,
    CHROME,
    CLOCK,
    CONTACTS,
    DRIVE,
    FILES,
    GMAIL,
    KEEP,
    MAPS,
    MD_SETTINGS,
    MESSAGES,
    PHONE,
    PHOTOS,
    PLAY_STORE,
    SEARCH,
    SETTINGS,
    SPOTIFY,
    TELEGRAM,
    WHATSAPP,
    YOUTUBE,
}

@Immutable
data class DrawerAppItem(
    val id: AppIconId?,
    val name: String,
    val category: DrawerFilter,
    val isLimeAccent: Boolean,
    val packageHints: List<String> = emptyList(),
    val key: String = id?.name?.lowercase() ?: packageHints.firstOrNull().orEmpty(),
    val resolvedPackage: String? = null,
)

@Immutable
data class WorkspaceTask(
    val id: Int,
    val title: String,
    val category: TaskCategory,
    val status: TaskStatus,
    val dueLabel: String,
    val isCompleted: Boolean = status == TaskStatus.DONE,
)

@Immutable
data class ZikrTrack(
    val playlistTitle: String,
    val trackTitle: String,
    val baseFreqHz: Float = 174f,
)

@Immutable
data class ZikrPhraseOption(
    val arabic: String,
    val transliteration: String,
    val target: Int,
)

@Immutable
data class WeatherCityOption(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
)

@Immutable
data class LauncherUiState(
    val timeText: String = "--:--",
    val amPm: String = "",
    val dateText: String = "---",
    val nextAlarmText: String = "No alarm",
    val isSystemAlarm: Boolean = false,
    val use24HourClock: Boolean = false,
    val temperature: String = "--\u00B0",
    val highLowText: String = "H: --\u00B0 L: --\u00B0",
    val windText: String = "--\u00B0",
    val compassHeadingText: String = "--\u00B0",
    val compassDegrees: Float = 0f,
    val hasCompassSensor: Boolean = false,
    val weatherCity: String = "Makkah",
    val weatherLat: Double = 21.4225,
    val weatherLon: Double = 39.8262,
    val weatherCondition: String = "Loading...",
    val weatherCode: Int = 2,
    val isWeatherLoading: Boolean = false,
    val weatherLastUpdated: String = "",
    val bellCount: Int = 0,
    val mailCount: Int = 0,
    val whatsappCount: Int = 0,
    val isNotificationAccessGranted: Boolean = false,
    val dayStartHour: Int = 6,
    val dayStartMinute: Int = 0,
    val dayLengthHours: Int = 16,
    val dayDurationText: String = "0h 0m/16h",
    val dayProgressPercent: Int = 0,
    val dayFilledSegments: Int = 0,
    val dayTotalSegments: Int = 16,
    val workCount: Int = 3,
    val homeCount: Int = 2,
    val focusCount: Int = 0,
    val zikrArabic: String = "\u0633\u0628\u062D\u0627\u0646 \u0627\u0644\u0644\u0647",
    val zikrCount: Int = 0,
    val zikrTarget: Int = 33,
    val zikrLifetimeCount: Int = 0,
    val mediaAppName: String = "MD Home",
    val mediaPackageName: String? = null,
    val isExternalMediaActive: Boolean = false,
    val mediaVolumePercent: Int = 50,
    val hasAudioVisualizerPermission: Boolean = false,
    val playlistTitle: String = "Zikr Playlist",
    val trackTitle: String = "Surah Al-Mulk.mp3",
    val isPlaying: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    // Appearance, Font, Corner Radius & Home Widget Tile Customization
    val themePreset: ThemePreset = ThemePreset.NEON_LIME,
    val accentColorHex: Long = ThemePreset.NEON_LIME.accentHex,
    val backgroundTone: BackgroundTone = BackgroundTone.SLATE_DARK,
    val textTone: TextToneOption = TextToneOption.PURE_WHITE,
    val borderContrast: BorderContrastOption = BorderContrastOption.DEFAULT,
    val fontOption: LauncherFontOption = LauncherFontOption.INTER,
    val fontScale: LauncherFontScale = LauncherFontScale.NORMAL,
    val cornerRadiusDp: Int = 16,
    val enabledHomeWidgets: List<HomeWidgetType> = defaultEnabledHomeWidgets(),
    // Workspace state connected to Home task counts (real counts, zero mock offsets)
    val pendingCount: Int = 3,
    val waitingCount: Int = 2,
    val completedCount: Int = 0,
    val selectedFilter: WorkspaceFilter = WorkspaceFilter.ALL,
    val selectedStatusFilter: TaskStatus? = null,
    val selectedDueFilter: DueFilter = DueFilter.TODAY,
    val selectedSortOption: TaskSortOption = TaskSortOption.NEWEST,
    val isSearchActive: Boolean = false,
    val searchQuery: String = "",
    val tasks: List<WorkspaceTask> = defaultWorkspaceTasks(),
    // Favorites Strip (single-line scrollable dock)
    val favoriteAppKeys: List<String> = defaultFavoriteAppKeys(),
    // App Drawer state
    val drawerFilter: DrawerFilter = DrawerFilter.ALL,
    val isDrawerSearchActive: Boolean = false,
    val drawerSearchQuery: String = "",
    val selectedIndexLetter: String? = null,
    val drawerApps: List<DrawerAppItem> = defaultDrawerApps(),
    val dockCatalogApps: List<DrawerAppItem> = defaultDockCatalogApps(),
    val recentlyUsedKeys: List<String> = listOf(
        "whatsapp",
        "youtube",
        "chrome",
        "files",
        "photos",
    ),
)

fun defaultFavoriteAppKeys(): List<String> = listOf(
    "phone",
    "messages",
    "browser",
    "camera",
    "search",
)

fun defaultDockCatalogApps(): List<DrawerAppItem> = listOf(
    DrawerAppItem(
        id = AppIconId.PHONE,
        name = "Phone",
        category = DrawerFilter.PERSONAL,
        isLimeAccent = false,
        packageHints = listOf("com.google.android.dialer", "com.android.dialer"),
        key = "phone",
    ),
    DrawerAppItem(
        id = AppIconId.MESSAGES,
        name = "Messages",
        category = DrawerFilter.PERSONAL,
        isLimeAccent = false,
        packageHints = listOf("com.google.android.apps.messaging", "com.android.messaging"),
        key = "messages",
    ),
    DrawerAppItem(
        id = AppIconId.BROWSER,
        name = "Browser",
        category = DrawerFilter.TOOLS,
        isLimeAccent = false,
        packageHints = listOf("com.android.chrome", "org.mozilla.firefox", "com.android.browser"),
        key = "browser",
    ),
    DrawerAppItem(
        id = AppIconId.CAMERA,
        name = "Camera",
        category = DrawerFilter.TOOLS,
        isLimeAccent = false,
        packageHints = listOf("com.android.camera", "com.android.camera2", "com.google.android.GoogleCamera"),
        key = "camera",
    ),
    DrawerAppItem(
        id = AppIconId.SEARCH,
        name = "Search",
        category = DrawerFilter.TOOLS,
        isLimeAccent = false,
        packageHints = listOf("com.google.android.googlequicksearchbox"),
        key = "search",
    ),
)

fun defaultDrawerApps(): List<DrawerAppItem> = listOf(
    DrawerAppItem(AppIconId.CALCULATOR, "Calculator", DrawerFilter.TOOLS, false, listOf("com.google.android.calculator", "com.android.calculator2"), key = "calculator"),
    DrawerAppItem(AppIconId.CALENDAR, "Calendar", DrawerFilter.WORK, true, listOf("com.google.android.calendar", "com.android.calendar"), key = "calendar"),
    DrawerAppItem(AppIconId.CAMERA, "Camera", DrawerFilter.TOOLS, false, listOf("com.android.camera", "com.android.camera2", "com.google.android.GoogleCamera"), key = "camera"),
    DrawerAppItem(AppIconId.CHROME, "Chrome", DrawerFilter.TOOLS, true, listOf("com.android.chrome"), key = "chrome"),
    DrawerAppItem(AppIconId.CLOCK, "Clock", DrawerFilter.TOOLS, false, listOf("com.google.android.deskclock", "com.android.deskclock"), key = "clock"),
    DrawerAppItem(AppIconId.CONTACTS, "Contacts", DrawerFilter.PERSONAL, false, listOf("com.google.android.contacts", "com.android.contacts"), key = "contacts"),
    DrawerAppItem(AppIconId.DRIVE, "Drive", DrawerFilter.WORK, true, listOf("com.google.android.apps.docs"), key = "drive"),
    DrawerAppItem(AppIconId.FILES, "Files", DrawerFilter.TOOLS, false, listOf("com.google.android.apps.nbu.files", "com.android.documentsui"), key = "files"),
    DrawerAppItem(AppIconId.GMAIL, "Gmail", DrawerFilter.WORK, true, listOf("com.google.android.gm"), key = "gmail"),
    DrawerAppItem(AppIconId.KEEP, "Keep", DrawerFilter.WORK, true, listOf("com.google.android.keep"), key = "keep"),
    DrawerAppItem(AppIconId.MAPS, "Maps", DrawerFilter.TOOLS, false, listOf("com.google.android.apps.maps"), key = "maps"),
    DrawerAppItem(AppIconId.MD_SETTINGS, "MD Settings", DrawerFilter.TOOLS, true, key = "md_settings"),
    DrawerAppItem(AppIconId.MESSAGES, "Messages", DrawerFilter.PERSONAL, false, listOf("com.google.android.apps.messaging", "com.android.messaging"), key = "messages"),
    DrawerAppItem(AppIconId.PHONE, "Phone", DrawerFilter.PERSONAL, false, listOf("com.google.android.dialer", "com.android.dialer"), key = "phone"),
    DrawerAppItem(AppIconId.PHOTOS, "Photos", DrawerFilter.PERSONAL, true, listOf("com.google.android.apps.photos"), key = "photos"),
    DrawerAppItem(AppIconId.PLAY_STORE, "Play Store", DrawerFilter.TOOLS, true, listOf("com.android.vending"), key = "play_store"),
    DrawerAppItem(AppIconId.SETTINGS, "Settings", DrawerFilter.TOOLS, false, listOf("com.android.settings"), key = "settings"),
    DrawerAppItem(AppIconId.SPOTIFY, "Spotify", DrawerFilter.PERSONAL, true, listOf("com.spotify.music"), key = "spotify"),
    DrawerAppItem(AppIconId.TELEGRAM, "Telegram", DrawerFilter.PERSONAL, false, listOf("org.telegram.messenger"), key = "telegram"),
    DrawerAppItem(AppIconId.WHATSAPP, "WhatsApp", DrawerFilter.PERSONAL, true, listOf("com.whatsapp"), key = "whatsapp"),
    DrawerAppItem(AppIconId.YOUTUBE, "YouTube", DrawerFilter.PERSONAL, true, listOf("com.google.android.youtube"), key = "youtube"),
)

fun defaultWorkspaceTasks(): List<WorkspaceTask> = listOf(
    WorkspaceTask(
        id = 1,
        title = "Work Report \u2013 Stock & Leads",
        category = TaskCategory.WORK,
        status = TaskStatus.PENDING,
        dueLabel = "Today",
    ),
    WorkspaceTask(
        id = 2,
        title = "VAS Validation Update",
        category = TaskCategory.WORK,
        status = TaskStatus.WAITING,
        dueLabel = "Today",
    ),
    WorkspaceTask(
        id = 3,
        title = "Team Meeting \u2013 ETVBRL",
        category = TaskCategory.WORK,
        status = TaskStatus.PENDING,
        dueLabel = "Tomorrow",
    ),
    WorkspaceTask(
        id = 4,
        title = "Milk & Grocery",
        category = TaskCategory.PERSONAL,
        status = TaskStatus.PENDING,
        dueLabel = "Today",
    ),
    WorkspaceTask(
        id = 5,
        title = "Gas Cylinder Booking",
        category = TaskCategory.PERSONAL,
        status = TaskStatus.WAITING,
        dueLabel = "This Week",
    ),
)

fun defaultZikrPhrases(): List<ZikrPhraseOption> = listOf(
    ZikrPhraseOption("سبحان الله", "SubhanAllah", 33),
    ZikrPhraseOption("الحمد لله", "Alhamdulillah", 33),
    ZikrPhraseOption("الله أكبر", "Allahu Akbar", 34),
    ZikrPhraseOption("لا إله إلا الله", "La ilaha illAllah", 100),
    ZikrPhraseOption("أستغفر الله", "Astaghfirullah", 100),
)

fun presetWeatherCities(): List<WeatherCityOption> = listOf(
    WeatherCityOption("Makkah", "Saudi Arabia", 21.4225, 39.8262),
    WeatherCityOption("Madinah", "Saudi Arabia", 24.5247, 39.5692),
    WeatherCityOption("Dubai", "UAE", 25.2048, 55.2708),
    WeatherCityOption("Istanbul", "Turkey", 41.0082, 28.9784),
    WeatherCityOption("Cairo", "Egypt", 30.0444, 31.2357),
    WeatherCityOption("Kuala Lumpur", "Malaysia", 3.1390, 101.6869),
    WeatherCityOption("Jakarta", "Indonesia", -6.2088, 106.8456),
    WeatherCityOption("London", "United Kingdom", 51.5072, -0.1276),
    WeatherCityOption("New York", "United States", 40.7128, -74.0060),
)
