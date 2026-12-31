package com.example.data.weather

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.DistrictLocation
import com.example.data.model.NotificationItem
import com.example.domain.SprayAdvisory
import com.example.domain.SpraySuitabilityLevel
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

// --- Open-Meteo (IMD-Compatible Free Live Fallback) DTOs ---

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    @Json(name = "current") val current: CurrentWeatherDto? = null,
    @Json(name = "daily") val daily: DailyForecastDto? = null
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    @Json(name = "temperature_2m") val temperature2m: Double = 0.0,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int = 0,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double = 0.0,
    @Json(name = "precipitation") val precipitation: Double = 0.0,
    @Json(name = "weather_code") val weatherCode: Int = 0
)

@JsonClass(generateAdapter = true)
data class DailyForecastDto(
    @Json(name = "time") val time: List<String> = emptyList(),
    @Json(name = "temperature_2m_max") val tempMax: List<Double> = emptyList(),
    @Json(name = "temperature_2m_min") val tempMin: List<Double> = emptyList(),
    @Json(name = "precipitation_probability_max") val precipProbMax: List<Int> = emptyList(),
    @Json(name = "weather_code") val weatherCode: List<Int> = emptyList()
)

interface OpenMeteoService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,precipitation,weather_code,wind_speed_10m",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max",
        @Query("timezone") timezone: String = "Asia/Kolkata",
        @Query("forecast_days") forecastDays: Int = 7
    ): OpenMeteoResponse
}

// --- OpenWeatherMap One Call 3.0 & Free Tier 2.5 DTOs ---

@JsonClass(generateAdapter = true)
data class OwmWeatherConditionDto(
    @Json(name = "id") val id: Int = 800,
    @Json(name = "main") val main: String = "",
    @Json(name = "description") val description: String = ""
)

@JsonClass(generateAdapter = true)
data class OwmOneCallCurrentDto(
    @Json(name = "temp") val temp: Double = 0.0,
    @Json(name = "humidity") val humidity: Int = 0,
    @Json(name = "wind_speed") val windSpeedMs: Double = 0.0,
    @Json(name = "weather") val weather: List<OwmWeatherConditionDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OwmTempRangeDto(
    @Json(name = "min") val min: Double = 0.0,
    @Json(name = "max") val max: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class OwmOneCallDailyDto(
    @Json(name = "dt") val dtSeconds: Long = 0L,
    @Json(name = "temp") val temp: OwmTempRangeDto? = null,
    @Json(name = "pop") val pop: Double = 0.0,
    @Json(name = "weather") val weather: List<OwmWeatherConditionDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OwmAlertDto(
    @Json(name = "sender_name") val senderName: String = "",
    @Json(name = "event") val event: String = "",
    @Json(name = "description") val description: String = ""
)

@JsonClass(generateAdapter = true)
data class OwmOneCallResponse(
    @Json(name = "current") val current: OwmOneCallCurrentDto? = null,
    @Json(name = "daily") val daily: List<OwmOneCallDailyDto> = emptyList(),
    @Json(name = "alerts") val alerts: List<OwmAlertDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OwmMainDto(
    @Json(name = "temp") val temp: Double = 0.0,
    @Json(name = "temp_min") val tempMin: Double = 0.0,
    @Json(name = "temp_max") val tempMax: Double = 0.0,
    @Json(name = "humidity") val humidity: Int = 0
)

@JsonClass(generateAdapter = true)
data class OwmWindDto(
    @Json(name = "speed") val speedMs: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class OwmCurrent25Response(
    @Json(name = "main") val main: OwmMainDto? = null,
    @Json(name = "wind") val wind: OwmWindDto? = null,
    @Json(name = "weather") val weather: List<OwmWeatherConditionDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OwmForecastItemDto(
    @Json(name = "dt") val dtSeconds: Long = 0L,
    @Json(name = "main") val main: OwmMainDto? = null,
    @Json(name = "pop") val pop: Double = 0.0,
    @Json(name = "weather") val weather: List<OwmWeatherConditionDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OwmForecast25Response(
    @Json(name = "list") val list: List<OwmForecastItemDto> = emptyList()
)

interface OpenWeatherMapService {
    @GET("data/3.0/onecall")
    suspend fun getOneCallForecast(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("exclude") exclude: String = "minutely,hourly"
    ): OwmOneCallResponse

    @GET("data/2.5/weather")
    suspend fun getCurrentWeather25(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): OwmCurrent25Response

    @GET("data/2.5/forecast")
    suspend fun getFiveDayForecast25(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): OwmForecast25Response
}

// --- Domain Weather Report Models ---

data class DailyWeatherDay(
    val date: String,
    val maxTempC: Double,
    val minTempC: Double,
    val rainProbabilityPct: Int,
    val weatherCode: Int
)

data class DistrictWeatherReport(
    val state: String,
    val district: String,
    val temperatureC: Double,
    val humidityPct: Int,
    val windKmh: Double,
    val rainProbabilityPct: Int,
    val weatherCode: Int,
    val dailyForecast: List<DailyWeatherDay>,
    val alertsHi: List<String>,
    val alertsEn: List<String>,
    val providerNote: String = "Open-Meteo Live Feed (IMD Advisory Compatible)",
    val isOpenWeatherLive: Boolean = false,
    val fetchedAtMs: Long = System.currentTimeMillis()
)

object WeatherClient {
    private const val TAG = "WeatherClient"
    private val IST_TIME_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    private val moshi: Moshi by lazy {
        Moshi.Builder().build()
    }

    private val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    private val openMeteoApi: OpenMeteoService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoService::class.java)
    }

    private val openWeatherApi: OpenWeatherMapService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenWeatherMapService::class.java)
    }

    private data class CachedWeather(val report: DistrictWeatherReport, val fetchedAtMs: Long)
    private const val CACHE_TTL_MS = 15L * 60L * 1000L
    private const val MAX_CACHE_ENTRIES = 64
    private val cache = java.util.concurrent.ConcurrentHashMap<String, CachedWeather>()

    fun isValidOpenWeatherKey(apiKey: String?): Boolean {
        val trimmed = apiKey?.trim().orEmpty()
        if (trimmed.length < 16) return false
        val upper = trimmed.uppercase(Locale.US)
        if (upper.contains("YOUR_") || upper.contains("REPLACE") || upper.contains("PLACEHOLDER") || upper.contains("API_KEY")) {
            return false
        }
        return true
    }

    fun isOpenWeatherConfigured(): Boolean = isValidOpenWeatherKey(BuildConfig.OPENWEATHER_API_KEY)

    /**
     * Maps OpenWeatherMap weather condition IDs (2xx-8xx) into standard WMO weather codes
     * so downstream spray suitability rules and UI labels stay consistent across providers.
     */
    fun mapOwmConditionToWmo(owmId: Int): Int = when (owmId) {
        in 200..232 -> 95 // Thunderstorm
        in 300..321 -> 51 // Drizzle
        500, 501 -> 61    // Light / Moderate Rain
        in 502..531 -> 80 // Heavy Rain / Showers
        in 600..622 -> 71 // Snow / Cold precipitation
        in 701..781 -> 45 // Mist / Haze / Fog / Dust
        800 -> 0          // Clear Sky
        801, 802 -> 2     // Partly Cloudy
        803, 804 -> 3     // Overcast
        else -> 1
    }

    /**
     * Aggregates OpenWeatherMap 2.5 3-hour forecast blocks into daily IST summary entries.
     */
    fun aggregateOwmForecastToDaily(items: List<OwmForecastItemDto>): List<DailyWeatherDay> {
        if (items.isEmpty()) return emptyList()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = IST_TIME_ZONE }
        val grouped = LinkedHashMap<String, MutableList<OwmForecastItemDto>>()
        items.forEach { item ->
            if (item.dtSeconds > 0L) {
                val dayKey = sdf.format(Date(item.dtSeconds * 1000L))
                grouped.getOrPut(dayKey) { mutableListOf() }.add(item)
            }
        }
        return grouped.entries.map { (dateStr, dayItems) ->
            val maxTemp = dayItems.mapNotNull { it.main?.tempMax ?: it.main?.temp }.maxOrNull() ?: 0.0
            val minTemp = dayItems.mapNotNull { it.main?.tempMin ?: it.main?.temp }.minOrNull() ?: maxTemp
            val maxPop = dayItems.maxOfOrNull { (it.pop * 100.0).roundToInt().coerceIn(0, 100) } ?: 0
            // Pick highest-severity weather code for agricultural safety
            val dominantWmo = dayItems
                .map { mapOwmConditionToWmo(it.weather.firstOrNull()?.id ?: 800) }
                .maxByOrNull { weatherSeverityRank(it) } ?: 0
            DailyWeatherDay(
                date = dateStr,
                maxTempC = maxTemp,
                minTempC = minTemp,
                rainProbabilityPct = maxPop,
                weatherCode = dominantWmo
            )
        }
    }

    private fun weatherSeverityRank(wmoCode: Int): Int = when (wmoCode) {
        95, 96, 99 -> 6
        80, 81, 82 -> 5
        61, 63, 65 -> 4
        51, 53, 55 -> 3
        71, 73, 75 -> 3
        45, 48 -> 2
        1, 2, 3 -> 1
        else -> 0
    }

    private fun formatEpochToIstDate(dtSeconds: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = IST_TIME_ZONE }
        return sdf.format(Date(dtSeconds * 1000L))
    }

    private fun buildWeatherAlerts(
        tempC: Double,
        todayMaxTempC: Double,
        todayRainProb: Int,
        windKmh: Double,
        officialOwmAlerts: List<OwmAlertDto> = emptyList()
    ): Pair<List<String>, List<String>> {
        val alertsHi = mutableListOf<String>()
        val alertsEn = mutableListOf<String>()

        officialOwmAlerts.take(2).forEach { alert ->
            val event = alert.event.trim()
            if (event.isNotEmpty()) {
                val sender = alert.senderName.trim().ifEmpty { "IMD / Met Dept" }
                alertsEn.add("Official Alert ($sender): $event")
                alertsHi.add("आधिकारिक मौसम चेतावनी ($sender): $event")
            }
        }

        if (tempC >= 40.0 || todayMaxTempC >= 40.0) {
            alertsHi.add("तेज़ गर्मी चेतावनी: दोपहर में छिड़काव से बचें और फसलों में हल्की सिंचाई बनाए रखें।")
            alertsEn.add("Heat Advisory: Avoid midday spraying and maintain light evening irrigation.")
        }
        if (todayRainProb >= 65) {
            alertsHi.add("वर्षा संभावना ($todayRainProb%): कटी हुई फसल ढकें और कीटनाशक छिड़काव टालें।")
            alertsEn.add("Rain Alert ($todayRainProb% chance): Cover harvested produce and postpone pesticide spraying.")
        }
        if (windKmh >= 25.0) {
            alertsHi.add("तेज़ हवा (${windKmh.toInt()} किमी/घंटा): स्प्रे और ऊंची फसलों की सुरक्षा करें।")
            alertsEn.add("High Wind (${windKmh.toInt()} km/h): Avoid foliar spray drift and check crop staking.")
        }
        return alertsHi to alertsEn
    }

    /**
     * Generates a ready-to-broadcast bilingual NotificationItem for the Admin Panel
     * directly from live district weather + automated spray suitability rules.
     */
    fun buildAutomatedSprayNotification(
        report: DistrictWeatherReport,
        advisory: SprayAdvisory
    ): NotificationItem {
        val statusPrefixEn = when (advisory.level) {
            SpraySuitabilityLevel.AVOID -> "AVOID SPRAYING"
            SpraySuitabilityLevel.CAUTION -> "SPRAY WITH CAUTION"
            SpraySuitabilityLevel.IDEAL -> "IDEAL SPRAY WINDOW"
        }
        val statusPrefixHi = when (advisory.level) {
            SpraySuitabilityLevel.AVOID -> "स्प्रे चेतावनी (आज टालें)"
            SpraySuitabilityLevel.CAUTION -> "स्प्रे सावधानी सलाह"
            SpraySuitabilityLevel.IDEAL -> "स्प्रे हेतु अनुकूल मौसम"
        }
        val nextDayEn = advisory.nextIdealDayDate?.let { " Next ideal day: $it." }.orEmpty()
        val nextDayHi = advisory.nextIdealDayDate?.let { " अगला अनुकूल दिन: $it।" }.orEmpty()

        val titleEn = "$statusPrefixEn: ${report.district}, ${report.state}"
        val titleHi = "$statusPrefixHi: ${report.district}, ${report.state}"
        val bodyEn = "${report.temperatureC.toInt()}°C | Rain ${report.rainProbabilityPct}% | Wind ${report.windKmh.toInt()} km/h. " +
            "${advisory.summaryEn} Best window: ${advisory.bestWindowEn}.$nextDayEn"
        val bodyHi = "${report.temperatureC.toInt()}°C | वर्षा ${report.rainProbabilityPct}% | हवा ${report.windKmh.toInt()} किमी/घंटा। " +
            "${advisory.summaryHi} सर्वोत्तम समय: ${advisory.bestWindowHi}।$nextDayHi"

        return NotificationItem(
            titleEn = titleEn,
            titleHi = titleHi,
            bodyEn = bodyEn,
            bodyHi = bodyHi,
            category = "WEATHER",
            targetState = report.state,
            active = true
        )
    }

    suspend fun fetchDistrictWeather(
        state: String,
        district: String,
        lat: Double,
        lon: Double,
        forceRefresh: Boolean = false
    ): Result<DistrictWeatherReport> {
        val cacheKey = "$state|$district"
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            cache[cacheKey]?.let { entry ->
                if (now - entry.fetchedAtMs < CACHE_TTL_MS) {
                    return Result.success(entry.report)
                }
            }
        }

        val apiKey = BuildConfig.OPENWEATHER_API_KEY.trim()
        val hasOwmKey = isValidOpenWeatherKey(apiKey)

        return try {
            val report: DistrictWeatherReport = if (hasOwmKey) {
                fetchFromOpenWeatherWithFallback(state, district, lat, lon, apiKey, now)
            } else {
                fetchFromOpenMeteo(state, district, lat, lon, now)
            }

            if (cache.size >= MAX_CACHE_ENTRIES) {
                val oldestKey = cache.entries.minByOrNull { it.value.fetchedAtMs }?.key
                if (oldestKey != null) cache.remove(oldestKey)
            }
            cache[cacheKey] = CachedWeather(report, now)
            Result.success(report)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            cache[cacheKey]?.let { return Result.success(it.report) }
            Result.failure(e)
        }
    }

    private suspend fun fetchFromOpenWeatherWithFallback(
        state: String,
        district: String,
        lat: Double,
        lon: Double,
        apiKey: String,
        nowMs: Long
    ): DistrictWeatherReport {
        // 1) Primary: OpenWeatherMap One Call 3.0 (native 8-day daily forecast + official IMD/Met alerts)
        val oneCallResult = runCatching {
            val resp = openWeatherApi.getOneCallForecast(latitude = lat, longitude = lon, apiKey = apiKey)
            val curr = resp.current ?: error("Missing OWM One Call current weather block")
            val days = resp.daily.take(7).map { day ->
                DailyWeatherDay(
                    date = formatEpochToIstDate(day.dtSeconds),
                    maxTempC = day.temp?.max ?: curr.temp,
                    minTempC = day.temp?.min ?: curr.temp,
                    rainProbabilityPct = (day.pop * 100.0).roundToInt().coerceIn(0, 100),
                    weatherCode = mapOwmConditionToWmo(day.weather.firstOrNull()?.id ?: 800)
                )
            }
            val windKmh = curr.windSpeedMs * 3.6
            val todayRainProb = days.firstOrNull()?.rainProbabilityPct ?: 0
            val todayMax = days.firstOrNull()?.maxTempC ?: curr.temp
            val (alertsHi, alertsEn) = buildWeatherAlerts(
                tempC = curr.temp,
                todayMaxTempC = todayMax,
                todayRainProb = todayRainProb,
                windKmh = windKmh,
                officialOwmAlerts = resp.alerts
            )
            DistrictWeatherReport(
                state = state,
                district = district,
                temperatureC = curr.temp,
                humidityPct = curr.humidity,
                windKmh = windKmh,
                rainProbabilityPct = todayRainProb,
                weatherCode = mapOwmConditionToWmo(curr.weather.firstOrNull()?.id ?: 800),
                dailyForecast = days,
                alertsHi = alertsHi,
                alertsEn = alertsEn,
                providerNote = "OpenWeatherMap Live (One Call 3.0 • 7-Day)",
                isOpenWeatherLive = true,
                fetchedAtMs = nowMs
            )
        }
        if (oneCallResult.isSuccess) return oneCallResult.getOrThrow()
        if (oneCallResult.exceptionOrNull() is CancellationException) throw oneCallResult.exceptionOrNull()!!
        Log.i(TAG, "OWM One Call 3.0 unavailable (${oneCallResult.exceptionOrNull()?.message}); trying OWM 2.5 API")

        // 2) Secondary: OpenWeatherMap Free Tier 2.5 Current + 5-Day/3-Hour Forecast (+ extend to 7 days via Open-Meteo if needed)
        val freeOwmResult = runCatching {
            coroutineScope {
                val currDeferred = async { openWeatherApi.getCurrentWeather25(lat, lon, apiKey) }
                val fcDeferred = async { openWeatherApi.getFiveDayForecast25(lat, lon, apiKey) }
                val currResp = currDeferred.await()
                val fcResp = fcDeferred.await()

                val main = currResp.main ?: error("Missing OWM 2.5 main weather block")
                val owmDays = aggregateOwmForecastToDaily(fcResp.list)
                val fullSevenDays = if (owmDays.size >= 7) {
                    owmDays.take(7)
                } else {
                    // Extend days 6-7 from Open-Meteo so farmers always get a full 7-day spray plan
                    val extraDays = runCatching { fetchFromOpenMeteo(state, district, lat, lon, nowMs).dailyForecast }
                        .getOrDefault(emptyList())
                        .filter { extra -> owmDays.none { it.date == extra.date } }
                    (owmDays + extraDays).sortedBy { it.date }.take(7)
                }

                val windKmh = (currResp.wind?.speedMs ?: 0.0) * 3.6
                val todayRainProb = fullSevenDays.firstOrNull()?.rainProbabilityPct ?: 0
                val todayMax = fullSevenDays.firstOrNull()?.maxTempC ?: main.tempMax
                val (alertsHi, alertsEn) = buildWeatherAlerts(
                    tempC = main.temp,
                    todayMaxTempC = todayMax,
                    todayRainProb = todayRainProb,
                    windKmh = windKmh
                )
                DistrictWeatherReport(
                    state = state,
                    district = district,
                    temperatureC = main.temp,
                    humidityPct = main.humidity,
                    windKmh = windKmh,
                    rainProbabilityPct = todayRainProb,
                    weatherCode = mapOwmConditionToWmo(currResp.weather.firstOrNull()?.id ?: 800),
                    dailyForecast = fullSevenDays,
                    alertsHi = alertsHi,
                    alertsEn = alertsEn,
                    providerNote = "OpenWeatherMap Live (2.5 + 7-Day Forecast)",
                    isOpenWeatherLive = true,
                    fetchedAtMs = nowMs
                )
            }
        }
        if (freeOwmResult.isSuccess) return freeOwmResult.getOrThrow()
        if (freeOwmResult.exceptionOrNull() is CancellationException) throw freeOwmResult.exceptionOrNull()!!
        Log.w(TAG, "OWM 2.5 failed (${freeOwmResult.exceptionOrNull()?.message}); falling back to Open-Meteo")

        // 3) Resilient fallback: Open-Meteo free meteorological feed
        return fetchFromOpenMeteo(state, district, lat, lon, nowMs)
    }

    private suspend fun fetchFromOpenMeteo(
        state: String,
        district: String,
        lat: Double,
        lon: Double,
        nowMs: Long
    ): DistrictWeatherReport {
        val resp = openMeteoApi.getForecast(latitude = lat, longitude = lon)
        val curr = resp.current ?: error("Missing current weather block")
        val daily = resp.daily
        val days = mutableListOf<DailyWeatherDay>()
        val count = daily?.time?.size ?: 0
        for (i in 0 until count) {
            days.add(
                DailyWeatherDay(
                    date = daily?.time?.getOrNull(i).orEmpty(),
                    maxTempC = daily?.tempMax?.getOrNull(i) ?: curr.temperature2m,
                    minTempC = daily?.tempMin?.getOrNull(i) ?: curr.temperature2m,
                    rainProbabilityPct = daily?.precipProbMax?.getOrNull(i) ?: 0,
                    weatherCode = daily?.weatherCode?.getOrNull(i) ?: curr.weatherCode
                )
            )
        }
        val todayRainProb = days.firstOrNull()?.rainProbabilityPct ?: 0
        val todayMax = days.firstOrNull()?.maxTempC ?: curr.temperature2m
        val (alertsHi, alertsEn) = buildWeatherAlerts(
            tempC = curr.temperature2m,
            todayMaxTempC = todayMax,
            todayRainProb = todayRainProb,
            windKmh = curr.windSpeed10m
        )

        return DistrictWeatherReport(
            state = state,
            district = district,
            temperatureC = curr.temperature2m,
            humidityPct = curr.relativeHumidity2m,
            windKmh = curr.windSpeed10m,
            rainProbabilityPct = todayRainProb,
            weatherCode = curr.weatherCode,
            dailyForecast = days,
            alertsHi = alertsHi,
            alertsEn = alertsEn,
            providerNote = "Open-Meteo Live Feed (IMD Advisory Compatible)",
            isOpenWeatherLive = false,
            fetchedAtMs = nowMs
        )
    }

    /**
     * Fetches live weather snapshots across multiple Indian agricultural hub districts
     * concurrently (capped at 4 simultaneous requests) for the Admin Weather Console.
     */
    suspend fun fetchMultiDistrictSnapshots(
        districts: List<DistrictLocation>,
        forceRefresh: Boolean = false
    ): List<DistrictWeatherReport> = coroutineScope {
        val semaphore = Semaphore(4)
        districts.map { dist ->
            async {
                semaphore.withPermit {
                    fetchDistrictWeather(
                        state = dist.state,
                        district = dist.district,
                        lat = dist.lat,
                        lon = dist.lon,
                        forceRefresh = forceRefresh
                    ).getOrNull()
                }
            }
        }.awaitAll().filterNotNull()
    }

    fun weatherConditionText(code: Int, isEnglish: Boolean): String = when (code) {
        0 -> if (isEnglish) "Clear Sky" else "साफ आसमान"
        1, 2, 3 -> if (isEnglish) "Partly Cloudy" else "आंशिक बादल"
        45, 48 -> if (isEnglish) "Fog / Mist" else "कोहरा / धुंध"
        51, 53, 55, 61, 63, 65 -> if (isEnglish) "Rain Showers" else "बारिश"
        71, 73, 75 -> if (isEnglish) "Snow / Cold Wave" else "शीत लहर / हिमपात"
        80, 81, 82 -> if (isEnglish) "Heavy Showers" else "तेज़ बौछार"
        95, 96, 99 -> if (isEnglish) "Thunderstorm" else "आंधी-तूफान"
        else -> if (isEnglish) "Fair Weather" else "सामान्य मौसम"
    }
}
