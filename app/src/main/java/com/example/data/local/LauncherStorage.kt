package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.reports.ImportedTaskRow
import com.example.ui.home.BackgroundTone
import com.example.ui.home.BorderContrastOption
import com.example.ui.home.HomeWidgetType
import com.example.ui.home.LauncherFontOption
import com.example.ui.home.LauncherFontScale
import com.example.ui.home.TaskCategory
import com.example.ui.home.TaskStatus
import com.example.ui.home.TextToneOption
import com.example.ui.home.ThemePreset
import com.example.ui.home.WorkspaceTask
import com.example.ui.home.defaultEnabledHomeWidgets
import com.example.ui.home.defaultFavoriteAppKeys
import com.example.ui.home.defaultWorkspaceTasks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

private val Context.noorPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_launcher_prefs")

data class LauncherPrefsSnapshot(
    val favoriteAppKeys: List<String> = defaultFavoriteAppKeys(),
    val recentlyUsedKeys: List<String> = listOf("whatsapp", "youtube", "chrome", "files", "photos"),
    val zikrArabic: String = "\u0633\u0628\u062D\u0627\u0646 \u0627\u0644\u0644\u0647",
    val zikrCount: Int = 0,
    val zikrTarget: Int = 33,
    val zikrLifetimeCount: Int = 0,
    val dayStartHour: Int = 6,
    val dayStartMinute: Int = 0,
    val dayLengthHours: Int = 16,
    val use24HourClock: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val weatherCity: String = "Makkah",
    val weatherLat: Double = 21.4225,
    val weatherLon: Double = 39.8262,
    val cachedTemp: String = "--\u00B0",
    val cachedHighLow: String = "H: --\u00B0 L: --\u00B0",
    val cachedWind: String = "--\u00B0",
    val cachedCondition: String = "Loading...",
    val cachedWeatherCode: Int = 2,
    val cachedWeatherUpdated: String = "",
    val themePreset: ThemePreset = ThemePreset.NEON_LIME,
    val accentColorHex: Long = ThemePreset.NEON_LIME.accentHex,
    val backgroundTone: BackgroundTone = BackgroundTone.SLATE_DARK,
    val textTone: TextToneOption = TextToneOption.PURE_WHITE,
    val borderContrast: BorderContrastOption = BorderContrastOption.DEFAULT,
    val fontOption: LauncherFontOption = LauncherFontOption.INTER,
    val fontScale: LauncherFontScale = LauncherFontScale.NORMAL,
    val cornerRadiusDp: Int = 16,
    val enabledHomeWidgets: List<HomeWidgetType> = defaultEnabledHomeWidgets(),
)

interface LauncherStorage {
    fun observeTasks(): Flow<List<WorkspaceTask>>
    fun observePrefs(): Flow<LauncherPrefsSnapshot>
    suspend fun ensureSeeded()
    suspend fun insertTask(title: String, category: TaskCategory, status: TaskStatus, dueLabel: String): WorkspaceTask
    suspend fun insertTasks(rows: List<ImportedTaskRow>): Int
    suspend fun updateTask(task: WorkspaceTask)
    suspend fun deleteTask(taskId: Int)
    suspend fun saveFavoriteAppKeys(keys: List<String>)
    suspend fun saveRecentAppKeys(keys: List<String>)
    suspend fun saveZikrState(arabic: String, count: Int, target: Int, lifetime: Int)
    suspend fun saveDaySchedule(startHour: Int, startMinute: Int, lengthHours: Int, use24Hour: Boolean)
    suspend fun saveHapticEnabled(enabled: Boolean)
    suspend fun saveWeatherLocation(city: String, lat: Double, lon: Double)
    suspend fun saveWeatherSnapshot(
        temp: String,
        highLow: String,
        wind: String,
        condition: String,
        code: Int,
        updatedLabel: String,
    )
    suspend fun saveThemePreset(preset: ThemePreset)
    suspend fun saveAccentColor(hex: Long)
    suspend fun saveBackgroundTone(tone: BackgroundTone)
    suspend fun saveTextTone(tone: TextToneOption)
    suspend fun saveBorderContrast(contrast: BorderContrastOption)
    suspend fun saveFontOption(option: LauncherFontOption)
    suspend fun saveFontScale(scale: LauncherFontScale)
    suspend fun saveCornerRadius(radiusDp: Int)
    suspend fun saveEnabledHomeWidgets(widgets: List<HomeWidgetType>)
    suspend fun resetAllCustomization()
}

class InMemoryLauncherStorage : LauncherStorage {
    private val tasksFlow = MutableStateFlow(defaultWorkspaceTasks())
    private val prefsFlow = MutableStateFlow(LauncherPrefsSnapshot())
    private var nextId = 6

    override fun observeTasks(): Flow<List<WorkspaceTask>> = tasksFlow
    override fun observePrefs(): Flow<LauncherPrefsSnapshot> = prefsFlow
    override suspend fun ensureSeeded() = Unit

    override suspend fun insertTask(
        title: String,
        category: TaskCategory,
        status: TaskStatus,
        dueLabel: String,
    ): WorkspaceTask {
        val created = WorkspaceTask(
            id = nextId++,
            title = title,
            category = category,
            status = status,
            dueLabel = dueLabel,
        )
        tasksFlow.update { listOf(created) + it }
        return created
    }

    override suspend fun insertTasks(rows: List<ImportedTaskRow>): Int {
        val valid = rows.filter { it.title.isNotBlank() }
        if (valid.isEmpty()) return 0
        val created = valid.map { row ->
            WorkspaceTask(
                id = nextId++,
                title = row.title.trim(),
                category = row.category,
                status = row.status,
                dueLabel = row.dueLabel.ifBlank { "Today" },
                isCompleted = row.status == TaskStatus.DONE,
            )
        }
        tasksFlow.update { created.reversed() + it }
        return created.size
    }

    override suspend fun updateTask(task: WorkspaceTask) {
        tasksFlow.update { list -> list.map { if (it.id == task.id) task else it } }
    }

    override suspend fun deleteTask(taskId: Int) {
        tasksFlow.update { list -> list.filterNot { it.id == taskId } }
    }

    override suspend fun saveFavoriteAppKeys(keys: List<String>) {
        prefsFlow.update { it.copy(favoriteAppKeys = keys) }
    }

    override suspend fun saveRecentAppKeys(keys: List<String>) {
        prefsFlow.update { it.copy(recentlyUsedKeys = keys) }
    }

    override suspend fun saveZikrState(arabic: String, count: Int, target: Int, lifetime: Int) {
        prefsFlow.update {
            it.copy(zikrArabic = arabic, zikrCount = count, zikrTarget = target, zikrLifetimeCount = lifetime)
        }
    }

    override suspend fun saveDaySchedule(startHour: Int, startMinute: Int, lengthHours: Int, use24Hour: Boolean) {
        prefsFlow.update {
            it.copy(dayStartHour = startHour, dayStartMinute = startMinute, dayLengthHours = lengthHours, use24HourClock = use24Hour)
        }
    }

    override suspend fun saveHapticEnabled(enabled: Boolean) {
        prefsFlow.update { it.copy(hapticFeedbackEnabled = enabled) }
    }

    override suspend fun saveWeatherLocation(city: String, lat: Double, lon: Double) {
        prefsFlow.update { it.copy(weatherCity = city, weatherLat = lat, weatherLon = lon) }
    }

    override suspend fun saveWeatherSnapshot(
        temp: String,
        highLow: String,
        wind: String,
        condition: String,
        code: Int,
        updatedLabel: String,
    ) {
        prefsFlow.update {
            it.copy(
                cachedTemp = temp,
                cachedHighLow = highLow,
                cachedWind = wind,
                cachedCondition = condition,
                cachedWeatherCode = code,
                cachedWeatherUpdated = updatedLabel,
            )
        }
    }

    override suspend fun saveThemePreset(preset: ThemePreset) {
        prefsFlow.update {
            it.copy(
                themePreset = preset,
                accentColorHex = preset.accentHex,
                backgroundTone = preset.backgroundTone,
            )
        }
    }

    override suspend fun saveAccentColor(hex: Long) {
        prefsFlow.update { it.copy(accentColorHex = hex) }
    }

    override suspend fun saveBackgroundTone(tone: BackgroundTone) {
        prefsFlow.update { it.copy(backgroundTone = tone) }
    }

    override suspend fun saveTextTone(tone: TextToneOption) {
        prefsFlow.update { it.copy(textTone = tone) }
    }

    override suspend fun saveBorderContrast(contrast: BorderContrastOption) {
        prefsFlow.update { it.copy(borderContrast = contrast) }
    }

    override suspend fun saveFontOption(option: LauncherFontOption) {
        prefsFlow.update { it.copy(fontOption = option) }
    }

    override suspend fun saveFontScale(scale: LauncherFontScale) {
        prefsFlow.update { it.copy(fontScale = scale) }
    }

    override suspend fun saveCornerRadius(radiusDp: Int) {
        prefsFlow.update { it.copy(cornerRadiusDp = radiusDp.coerceIn(0, 28)) }
    }

    override suspend fun saveEnabledHomeWidgets(widgets: List<HomeWidgetType>) {
        prefsFlow.update { it.copy(enabledHomeWidgets = widgets) }
    }

    override suspend fun resetAllCustomization() {
        prefsFlow.update {
            it.copy(
                themePreset = ThemePreset.NEON_LIME,
                accentColorHex = ThemePreset.NEON_LIME.accentHex,
                backgroundTone = BackgroundTone.SLATE_DARK,
                textTone = TextToneOption.PURE_WHITE,
                borderContrast = BorderContrastOption.DEFAULT,
                fontOption = LauncherFontOption.INTER,
                fontScale = LauncherFontScale.NORMAL,
                cornerRadiusDp = 16,
                enabledHomeWidgets = defaultEnabledHomeWidgets(),
                dayStartHour = 6,
                dayStartMinute = 0,
                dayLengthHours = 16,
                use24HourClock = false,
                hapticFeedbackEnabled = true,
            )
        }
    }
}

class AndroidLauncherStorage(
    private val context: Context,
    private val taskDao: WorkspaceTaskDao = NoorDatabase.getInstance(context).workspaceTaskDao(),
) : LauncherStorage {

    private object Keys {
        val FAVORITE_KEYS = stringPreferencesKey("favorite_app_keys")
        val RECENT_KEYS = stringPreferencesKey("recent_app_keys")
        val ZIKR_ARABIC = stringPreferencesKey("zikr_arabic")
        val ZIKR_COUNT = intPreferencesKey("zikr_count")
        val ZIKR_TARGET = intPreferencesKey("zikr_target")
        val ZIKR_LIFETIME = intPreferencesKey("zikr_lifetime")
        val DAY_START_HOUR = intPreferencesKey("day_start_hour")
        val DAY_START_MINUTE = intPreferencesKey("day_start_minute")
        val DAY_LENGTH_HOURS = intPreferencesKey("day_length_hours")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WEATHER_LAT = doublePreferencesKey("weather_lat")
        val WEATHER_LON = doublePreferencesKey("weather_lon")
        val CACHED_TEMP = stringPreferencesKey("cached_temp")
        val CACHED_HIGH_LOW = stringPreferencesKey("cached_high_low")
        val CACHED_WIND = stringPreferencesKey("cached_wind")
        val CACHED_CONDITION = stringPreferencesKey("cached_condition")
        val CACHED_WEATHER_CODE = intPreferencesKey("cached_weather_code")
        val CACHED_WEATHER_UPDATED = stringPreferencesKey("cached_weather_updated")
        val SEEDED_TASKS = booleanPreferencesKey("seeded_initial_tasks")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val ACCENT_COLOR_HEX = longPreferencesKey("accent_color_hex")
        val BACKGROUND_TONE = stringPreferencesKey("background_tone")
        val TEXT_TONE = stringPreferencesKey("text_tone")
        val BORDER_CONTRAST = stringPreferencesKey("border_contrast")
        val FONT_OPTION = stringPreferencesKey("font_option")
        val FONT_SCALE = stringPreferencesKey("font_scale")
        val CORNER_RADIUS_DP = intPreferencesKey("corner_radius_dp")
        val ENABLED_HOME_WIDGETS = stringPreferencesKey("enabled_home_widgets")
    }

    private val dataStore = context.applicationContext.noorPrefsDataStore

    override fun observeTasks(): Flow<List<WorkspaceTask>> =
        taskDao.observeAllTasks().map { entities -> entities.map { it.toDomain() } }

    override fun observePrefs(): Flow<LauncherPrefsSnapshot> =
        dataStore.data.map { prefs ->
            val favRaw = prefs[Keys.FAVORITE_KEYS]
            val favList = if (favRaw != null) {
                favRaw.split("|").filter { it.isNotBlank() }
            } else {
                defaultFavoriteAppKeys()
            }
            val recentRaw = prefs[Keys.RECENT_KEYS]
            val recentList = if (recentRaw != null) {
                recentRaw.split("|").filter { it.isNotBlank() }
            } else {
                listOf("whatsapp", "youtube", "chrome", "files", "photos")
            }
            val widgetsRaw = prefs[Keys.ENABLED_HOME_WIDGETS]
            val widgetsList = if (widgetsRaw != null) {
                if (widgetsRaw == "__NONE__") {
                    emptyList()
                } else {
                    widgetsRaw.split("|").mapNotNull { token ->
                        HomeWidgetType.entries.find { it.name == token }
                    }
                }
            } else {
                defaultEnabledHomeWidgets()
            }
            LauncherPrefsSnapshot(
                favoriteAppKeys = favList,
                recentlyUsedKeys = recentList,
                zikrArabic = prefs[Keys.ZIKR_ARABIC] ?: "\u0633\u0628\u062D\u0627\u0646 \u0627\u0644\u0644\u0647",
                zikrCount = prefs[Keys.ZIKR_COUNT] ?: 0,
                zikrTarget = prefs[Keys.ZIKR_TARGET] ?: 33,
                zikrLifetimeCount = prefs[Keys.ZIKR_LIFETIME] ?: 0,
                dayStartHour = prefs[Keys.DAY_START_HOUR] ?: 6,
                dayStartMinute = prefs[Keys.DAY_START_MINUTE] ?: 0,
                dayLengthHours = prefs[Keys.DAY_LENGTH_HOURS] ?: 16,
                use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: false,
                hapticFeedbackEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
                weatherCity = prefs[Keys.WEATHER_CITY] ?: "Makkah",
                weatherLat = prefs[Keys.WEATHER_LAT] ?: 21.4225,
                weatherLon = prefs[Keys.WEATHER_LON] ?: 39.8262,
                cachedTemp = prefs[Keys.CACHED_TEMP] ?: "--\u00B0",
                cachedHighLow = prefs[Keys.CACHED_HIGH_LOW] ?: "H: --\u00B0 L: --\u00B0",
                cachedWind = prefs[Keys.CACHED_WIND] ?: "--\u00B0",
                cachedCondition = prefs[Keys.CACHED_CONDITION] ?: "Loading...",
                cachedWeatherCode = prefs[Keys.CACHED_WEATHER_CODE] ?: 2,
                cachedWeatherUpdated = prefs[Keys.CACHED_WEATHER_UPDATED] ?: "",
                themePreset = enumByName(prefs[Keys.THEME_PRESET], ThemePreset.NEON_LIME),
                accentColorHex = prefs[Keys.ACCENT_COLOR_HEX] ?: ThemePreset.NEON_LIME.accentHex,
                backgroundTone = enumByName(prefs[Keys.BACKGROUND_TONE], BackgroundTone.SLATE_DARK),
                textTone = enumByName(prefs[Keys.TEXT_TONE], TextToneOption.PURE_WHITE),
                borderContrast = enumByName(prefs[Keys.BORDER_CONTRAST], BorderContrastOption.DEFAULT),
                fontOption = enumByName(prefs[Keys.FONT_OPTION], LauncherFontOption.INTER),
                fontScale = enumByName(prefs[Keys.FONT_SCALE], LauncherFontScale.NORMAL),
                cornerRadiusDp = (prefs[Keys.CORNER_RADIUS_DP] ?: 16).coerceIn(0, 28),
                enabledHomeWidgets = widgetsList,
            )
        }

    override suspend fun ensureSeeded() {
        val prefs = dataStore.data.first()
        val alreadySeeded = prefs[Keys.SEEDED_TASKS] ?: false
        if (!alreadySeeded && taskDao.countTasks() == 0) {
            val defaults = defaultWorkspaceTasks().mapIndexed { index, task ->
                task.copy(id = 0).toEntity(createdAt = System.currentTimeMillis() - index * 1000L)
            }
            taskDao.insertAll(defaults)
            dataStore.edit { it[Keys.SEEDED_TASKS] = true }
        }
    }

    override suspend fun insertTask(
        title: String,
        category: TaskCategory,
        status: TaskStatus,
        dueLabel: String,
    ): WorkspaceTask {
        val entity = WorkspaceTaskEntity(
            id = 0,
            title = title,
            category = category.name,
            status = status.name,
            dueLabel = dueLabel,
            isCompleted = status == TaskStatus.DONE,
        )
        val newId = taskDao.insertTask(entity).toInt()
        return entity.copy(id = newId).toDomain()
    }

    override suspend fun insertTasks(rows: List<ImportedTaskRow>): Int {
        val valid = rows.filter { it.title.isNotBlank() }
        if (valid.isEmpty()) return 0
        val now = System.currentTimeMillis()
        val entities = valid.mapIndexed { index, row ->
            WorkspaceTaskEntity(
                id = 0,
                title = row.title.trim(),
                category = row.category.name,
                status = row.status.name,
                dueLabel = row.dueLabel.ifBlank { "Today" },
                isCompleted = row.status == TaskStatus.DONE,
                createdAt = now + index,
            )
        }
        taskDao.insertAll(entities)
        return entities.size
    }

    override suspend fun updateTask(task: WorkspaceTask) {
        taskDao.updateTask(task.toEntity())
    }

    override suspend fun deleteTask(taskId: Int) {
        taskDao.deleteTaskById(taskId)
    }

    override suspend fun saveFavoriteAppKeys(keys: List<String>) {
        dataStore.edit { it[Keys.FAVORITE_KEYS] = keys.joinToString("|") }
    }

    override suspend fun saveRecentAppKeys(keys: List<String>) {
        dataStore.edit { it[Keys.RECENT_KEYS] = keys.joinToString("|") }
    }

    override suspend fun saveZikrState(arabic: String, count: Int, target: Int, lifetime: Int) {
        dataStore.edit {
            it[Keys.ZIKR_ARABIC] = arabic
            it[Keys.ZIKR_COUNT] = count
            it[Keys.ZIKR_TARGET] = target
            it[Keys.ZIKR_LIFETIME] = lifetime
        }
    }

    override suspend fun saveDaySchedule(startHour: Int, startMinute: Int, lengthHours: Int, use24Hour: Boolean) {
        dataStore.edit {
            it[Keys.DAY_START_HOUR] = startHour
            it[Keys.DAY_START_MINUTE] = startMinute
            it[Keys.DAY_LENGTH_HOURS] = lengthHours
            it[Keys.USE_24H_CLOCK] = use24Hour
        }
    }

    override suspend fun saveHapticEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    override suspend fun saveWeatherLocation(city: String, lat: Double, lon: Double) {
        dataStore.edit {
            it[Keys.WEATHER_CITY] = city
            it[Keys.WEATHER_LAT] = lat
            it[Keys.WEATHER_LON] = lon
        }
    }

    override suspend fun saveWeatherSnapshot(
        temp: String,
        highLow: String,
        wind: String,
        condition: String,
        code: Int,
        updatedLabel: String,
    ) {
        dataStore.edit {
            it[Keys.CACHED_TEMP] = temp
            it[Keys.CACHED_HIGH_LOW] = highLow
            it[Keys.CACHED_WIND] = wind
            it[Keys.CACHED_CONDITION] = condition
            it[Keys.CACHED_WEATHER_CODE] = code
            it[Keys.CACHED_WEATHER_UPDATED] = updatedLabel
        }
    }

    override suspend fun saveThemePreset(preset: ThemePreset) {
        dataStore.edit {
            it[Keys.THEME_PRESET] = preset.name
            it[Keys.ACCENT_COLOR_HEX] = preset.accentHex
            it[Keys.BACKGROUND_TONE] = preset.backgroundTone.name
        }
    }

    override suspend fun saveAccentColor(hex: Long) {
        dataStore.edit { it[Keys.ACCENT_COLOR_HEX] = hex }
    }

    override suspend fun saveBackgroundTone(tone: BackgroundTone) {
        dataStore.edit { it[Keys.BACKGROUND_TONE] = tone.name }
    }

    override suspend fun saveTextTone(tone: TextToneOption) {
        dataStore.edit { it[Keys.TEXT_TONE] = tone.name }
    }

    override suspend fun saveBorderContrast(contrast: BorderContrastOption) {
        dataStore.edit { it[Keys.BORDER_CONTRAST] = contrast.name }
    }

    override suspend fun saveFontOption(option: LauncherFontOption) {
        dataStore.edit { it[Keys.FONT_OPTION] = option.name }
    }

    override suspend fun saveFontScale(scale: LauncherFontScale) {
        dataStore.edit { it[Keys.FONT_SCALE] = scale.name }
    }

    override suspend fun saveCornerRadius(radiusDp: Int) {
        dataStore.edit { it[Keys.CORNER_RADIUS_DP] = radiusDp.coerceIn(0, 28) }
    }

    override suspend fun saveEnabledHomeWidgets(widgets: List<HomeWidgetType>) {
        dataStore.edit {
            it[Keys.ENABLED_HOME_WIDGETS] = if (widgets.isEmpty()) {
                "__NONE__"
            } else {
                widgets.joinToString("|") { w -> w.name }
            }
        }
    }

    override suspend fun resetAllCustomization() {
        dataStore.edit {
            it[Keys.THEME_PRESET] = ThemePreset.NEON_LIME.name
            it[Keys.ACCENT_COLOR_HEX] = ThemePreset.NEON_LIME.accentHex
            it[Keys.BACKGROUND_TONE] = BackgroundTone.SLATE_DARK.name
            it[Keys.TEXT_TONE] = TextToneOption.PURE_WHITE.name
            it[Keys.BORDER_CONTRAST] = BorderContrastOption.DEFAULT.name
            it[Keys.FONT_OPTION] = LauncherFontOption.INTER.name
            it[Keys.FONT_SCALE] = LauncherFontScale.NORMAL.name
            it[Keys.CORNER_RADIUS_DP] = 16
            it[Keys.ENABLED_HOME_WIDGETS] = defaultEnabledHomeWidgets().joinToString("|") { w -> w.name }
            it[Keys.DAY_START_HOUR] = 6
            it[Keys.DAY_START_MINUTE] = 0
            it[Keys.DAY_LENGTH_HOURS] = 16
            it[Keys.USE_24H_CLOCK] = false
            it[Keys.HAPTIC_ENABLED] = true
        }
    }

    private inline fun <reified E : Enum<E>> enumByName(raw: String?, fallback: E): E {
        return enumValues<E>().find { it.name == raw } ?: fallback
    }
}
