package com.example

import com.example.data.weather.DailyWeatherDay
import com.example.data.weather.DistrictWeatherReport
import com.example.data.weather.OwmForecastItemDto
import com.example.data.weather.OwmMainDto
import com.example.data.weather.OwmWeatherConditionDto
import com.example.data.weather.WeatherClient
import com.example.domain.FarmAdvisoryEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherClientMappingTest {

    @Test
    fun isValidOpenWeatherKey_rejectsPlaceholdersAndAcceptsRealKey() {
        assertFalse(WeatherClient.isValidOpenWeatherKey(null))
        assertFalse(WeatherClient.isValidOpenWeatherKey(""))
        assertFalse(WeatherClient.isValidOpenWeatherKey("YOUR_OPENWEATHERMAP_API_KEY"))
        assertFalse(WeatherClient.isValidOpenWeatherKey("REPLACE_WITH_KEY"))
        assertFalse(WeatherClient.isValidOpenWeatherKey("short123"))
        assertTrue(WeatherClient.isValidOpenWeatherKey("a1b2c3d4e5f60718293a4b5c6d7e8f90"))
    }

    @Test
    fun mapOwmConditionToWmo_normalizesAllRanges() {
        assertEquals(95, WeatherClient.mapOwmConditionToWmo(211)) // Thunderstorm
        assertEquals(51, WeatherClient.mapOwmConditionToWmo(301)) // Drizzle
        assertEquals(61, WeatherClient.mapOwmConditionToWmo(500)) // Light rain
        assertEquals(80, WeatherClient.mapOwmConditionToWmo(502)) // Heavy rain
        assertEquals(71, WeatherClient.mapOwmConditionToWmo(601)) // Snow
        assertEquals(45, WeatherClient.mapOwmConditionToWmo(741)) // Fog
        assertEquals(0, WeatherClient.mapOwmConditionToWmo(800))  // Clear sky
        assertEquals(2, WeatherClient.mapOwmConditionToWmo(802))  // Scattered clouds
        assertEquals(3, WeatherClient.mapOwmConditionToWmo(804))  // Overcast
    }

    @Test
    fun aggregateOwmForecastToDaily_groupsIstDaysAndSelectsPeakRisk() {
        // 2026-07-15 06:00 UTC = 11:30 IST; 2026-07-15 12:00 UTC = 17:30 IST
        val day1Morning = OwmForecastItemDto(
            dtSeconds = 1784095200L,
            main = OwmMainDto(temp = 30.0, tempMin = 28.0, tempMax = 31.0, humidity = 70),
            pop = 0.25,
            weather = listOf(OwmWeatherConditionDto(id = 801))
        )
        val day1Evening = OwmForecastItemDto(
            dtSeconds = 1784116800L,
            main = OwmMainDto(temp = 34.0, tempMin = 29.0, tempMax = 35.5, humidity = 80),
            pop = 0.78,
            weather = listOf(OwmWeatherConditionDto(id = 502)) // Heavy rain -> WMO 80
        )
        // Next day: 2026-07-16 06:00 UTC = 11:30 IST
        val day2Morning = OwmForecastItemDto(
            dtSeconds = 1784181600L,
            main = OwmMainDto(temp = 32.0, tempMin = 25.0, tempMax = 33.0, humidity = 60),
            pop = 0.10,
            weather = listOf(OwmWeatherConditionDto(id = 800)) // Clear -> WMO 0
        )

        val days = WeatherClient.aggregateOwmForecastToDaily(listOf(day1Morning, day1Evening, day2Morning))
        assertEquals(2, days.size)

        val firstDay = days[0]
        assertEquals("2026-07-15", firstDay.date)
        assertEquals(35.5, firstDay.maxTempC, 0.01)
        assertEquals(28.0, firstDay.minTempC, 0.01)
        assertEquals(78, firstDay.rainProbabilityPct)
        assertEquals(80, firstDay.weatherCode)

        val secondDay = days[1]
        assertEquals("2026-07-16", secondDay.date)
        assertEquals(10, secondDay.rainProbabilityPct)
        assertEquals(0, secondDay.weatherCode)
    }

    @Test
    fun buildAutomatedSprayNotification_generatesBilingualAvoidAlertTargetedToState() {
        val report = DistrictWeatherReport(
            state = "Maharashtra",
            district = "Nashik",
            temperatureC = 29.0,
            humidityPct = 84,
            windKmh = 26.0,
            rainProbabilityPct = 75,
            weatherCode = 80,
            dailyForecast = listOf(
                DailyWeatherDay("2026-07-15", 30.0, 22.0, 75, 80),
                DailyWeatherDay("2026-07-16", 31.0, 22.0, 15, 0)
            ),
            alertsHi = emptyList(),
            alertsEn = emptyList(),
            providerNote = "OpenWeatherMap Live (One Call 3.0 • 7-Day)",
            isOpenWeatherLive = true
        )
        val advisory = FarmAdvisoryEngine.evaluateSprayAdvisory(report)
        val notif = WeatherClient.buildAutomatedSprayNotification(report, advisory)

        assertEquals("WEATHER", notif.category)
        assertEquals("Maharashtra", notif.targetState)
        assertTrue(notif.active)
        assertTrue(notif.titleEn.contains("AVOID SPRAYING"))
        assertTrue(notif.titleEn.contains("Nashik"))
        assertTrue(notif.titleHi.contains("स्प्रे चेतावनी"))
        assertTrue(notif.bodyEn.contains("2026-07-16"))
        assertTrue(notif.bodyHi.contains("2026-07-16"))
    }
}
