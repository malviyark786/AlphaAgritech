package com.example.data.weather

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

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
    val providerNote: String = "Open-Meteo Meteorological Feed (IMD Advisory Compatible)"
)

object WeatherClient {
    private val moshi: Moshi by lazy {
        Moshi.Builder().build()
    }

    private val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    private val api: OpenMeteoService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoService::class.java)
    }

    private data class CachedWeather(val report: DistrictWeatherReport, val fetchedAtMs: Long)
    private const val CACHE_TTL_MS = 15L * 60L * 1000L
    private const val MAX_CACHE_ENTRIES = 24
    private val cache = java.util.concurrent.ConcurrentHashMap<String, CachedWeather>()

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
        return try {
            val resp = api.getForecast(latitude = lat, longitude = lon)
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
            val alertsHi = mutableListOf<String>()
            val alertsEn = mutableListOf<String>()
            if (curr.temperature2m >= 40.0 || (days.firstOrNull()?.maxTempC ?: 0.0) >= 40.0) {
                alertsHi.add("तेज़ गर्मी चेतावनी: दोपहर में छिड़काव से बचें और फसलों में हल्की सिंचाई बनाए रखें।")
                alertsEn.add("Heat Advisory: Avoid midday spraying and maintain light evening irrigation.")
            }
            if (todayRainProb >= 65) {
                alertsHi.add("वर्षा संभावना ($todayRainProb%): कटी हुई फसल ढकें और कीटनाशक छिड़काव टालें।")
                alertsEn.add("Rain Alert ($todayRainProb% chance): Cover harvested produce and postpone pesticide spraying.")
            }
            if (curr.windSpeed10m >= 25.0) {
                alertsHi.add("तेज़ हवा (${curr.windSpeed10m.toInt()} किमी/घंटा): स्प्रे और ऊंची फसलों की सुरक्षा करें।")
                alertsEn.add("High Wind (${curr.windSpeed10m.toInt()} km/h): Avoid foliar spray drift and check crop staking.")
            }

            val report = DistrictWeatherReport(
                state = state,
                district = district,
                temperatureC = curr.temperature2m,
                humidityPct = curr.relativeHumidity2m,
                windKmh = curr.windSpeed10m,
                rainProbabilityPct = todayRainProb,
                weatherCode = curr.weatherCode,
                dailyForecast = days,
                alertsHi = alertsHi,
                alertsEn = alertsEn
            )
            if (cache.size >= MAX_CACHE_ENTRIES) {
                val oldestKey = cache.entries.minByOrNull { it.value.fetchedAtMs }?.key
                if (oldestKey != null) cache.remove(oldestKey)
            }
            cache[cacheKey] = CachedWeather(report, now)
            Result.success(report)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            // Fall back to stale cached forecast if available when offline
            cache[cacheKey]?.let { return Result.success(it.report) }
            Result.failure(e)
        }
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
