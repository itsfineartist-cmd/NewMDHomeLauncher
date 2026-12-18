package com.example.data.weather

import com.example.ui.home.WeatherCityOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class LiveWeatherData(
    val temperature: String,
    val highLowText: String,
    val windText: String,
    val condition: String,
    val weatherCode: Int,
)

interface WeatherRepository {
    suspend fun fetchWeather(latitude: Double, longitude: Double): Result<LiveWeatherData>
    suspend fun searchCities(query: String): Result<List<WeatherCityOption>>
}

class OpenMeteoWeatherRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build(),
) : WeatherRepository {

    override suspend fun fetchWeather(latitude: Double, longitude: Double): Result<LiveWeatherData> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=$latitude&longitude=$longitude" +
                    "&current=temperature_2m,wind_speed_10m,wind_direction_10m,weather_code" +
                    "&daily=temperature_2m_max,temperature_2m_min" +
                    "&timezone=auto&forecast_days=1"
                val request = Request.Builder().url(url).get().build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("Weather HTTP ${response.code}")
                    }
                    val body = response.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val current = json.getJSONObject("current")
                    val temp = current.getDouble("temperature_2m").roundToInt()
                    val windDir = current.optDouble("wind_direction_10m", 250.0).roundToInt()
                    val code = current.optInt("weather_code", 2)

                    val daily = json.getJSONObject("daily")
                    val high = daily.getJSONArray("temperature_2m_max").getDouble(0).roundToInt()
                    val low = daily.getJSONArray("temperature_2m_min").getDouble(0).roundToInt()

                    LiveWeatherData(
                        temperature = "${temp}\u00B0",
                        highLowText = "H: ${high}\u00B0 L: ${low}\u00B0",
                        windText = "${degreesToCompass(windDir)} ${windDir}\u00B0",
                        condition = wmoCodeToCondition(code),
                        weatherCode = code,
                    )
                }
            }
        }

    override suspend fun searchCities(query: String): Result<List<WeatherCityOption>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(query.trim(), "UTF-8")
                val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=8&language=en&format=json"
                val request = Request.Builder().url(url).get().build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("Geocoding HTTP ${response.code}")
                    }
                    val body = response.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val results = json.optJSONArray("results") ?: return@use emptyList()
                    buildList {
                        for (i in 0 until results.length()) {
                            val item = results.getJSONObject(i)
                            val name = item.optString("name").trim()
                            val country = item.optString("country").trim()
                            val admin = item.optString("admin1").trim()
                            val region = listOf(admin, country).filter { it.isNotEmpty() }.joinToString(", ")
                            if (name.isNotEmpty()) {
                                add(
                                    WeatherCityOption(
                                        name = name,
                                        region = region,
                                        latitude = item.getDouble("latitude"),
                                        longitude = item.getDouble("longitude"),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

    private fun degreesToCompass(degrees: Int): String {
        val dirs = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val normalized = ((degrees % 360) + 360) % 360
        return dirs[((normalized + 22) / 45) % 8]
    }

    private fun wmoCodeToCondition(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55, 56, 57 -> "Drizzle"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Rain"
        71, 73, 75, 77, 85, 86 -> "Snow"
        95, 96, 99 -> "Thunderstorm"
        else -> "Partly Cloudy"
    }
}
