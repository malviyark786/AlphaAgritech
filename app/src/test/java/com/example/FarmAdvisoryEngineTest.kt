package com.example

import com.example.data.model.AgriDirectoryData
import com.example.data.model.FarmActivity
import com.example.data.model.FarmPlot
import com.example.data.weather.DailyWeatherDay
import com.example.data.weather.DistrictWeatherReport
import com.example.domain.FarmAdvisoryEngine
import com.example.domain.SchemeCategory
import com.example.domain.SpraySuitabilityLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FarmAdvisoryEngineTest {

    @Test
    fun evaluateSprayAdvisory_returnsIdealInCalmClearWeather() {
        val report = DistrictWeatherReport(
            state = "Uttar Pradesh",
            district = "Lucknow",
            temperatureC = 26.0,
            humidityPct = 55,
            windKmh = 6.0,
            rainProbabilityPct = 10,
            weatherCode = 0,
            dailyForecast = listOf(
                DailyWeatherDay("2026-12-30", 28.0, 14.0, 10, 0),
                DailyWeatherDay("2026-12-31", 27.0, 13.0, 5, 0)
            ),
            alertsHi = emptyList(),
            alertsEn = emptyList()
        )
        val advisory = FarmAdvisoryEngine.evaluateSprayAdvisory(report)
        assertEquals(SpraySuitabilityLevel.IDEAL, advisory.level)
        assertTrue(advisory.reasonsEn.isNotEmpty())
    }

    @Test
    fun evaluateSprayAdvisory_returnsAvoidInHeavyRainAndFindsNextIdealDay() {
        val report = DistrictWeatherReport(
            state = "Maharashtra",
            district = "Nashik",
            temperatureC = 29.0,
            humidityPct = 82,
            windKmh = 24.0,
            rainProbabilityPct = 75,
            weatherCode = 65,
            dailyForecast = listOf(
                DailyWeatherDay("2026-12-30", 29.0, 19.0, 75, 65),
                DailyWeatherDay("2026-12-31", 30.0, 18.0, 45, 51),
                DailyWeatherDay("2027-01-01", 28.0, 17.0, 10, 1)
            ),
            alertsHi = emptyList(),
            alertsEn = emptyList()
        )
        val advisory = FarmAdvisoryEngine.evaluateSprayAdvisory(report)
        assertEquals(SpraySuitabilityLevel.AVOID, advisory.level)
        assertEquals("2027-01-01", advisory.nextIdealDayDate)
    }

    @Test
    fun generateCropStageReminders_createsWheatScheduleWithValidDates() {
        val plot = FarmPlot(
            id = "plot_1",
            plotName = "North Field",
            cropName = "Wheat",
            sowingDate = "2026-11-15"
        )
        val reminders = FarmAdvisoryEngine.generateCropStageReminders(plot, isEnglish = true)
        assertEquals(5, reminders.size)
        assertEquals("2026-12-06", reminders.first().dateText) // +21 days CRI irrigation
        assertTrue(reminders.all { it.plotId == "plot_1" && !it.completed })
    }

    @Test
    fun describeCropStage_computesDaysAndNextMilestone() {
        val plot = FarmPlot(
            id = "plot_2",
            plotName = "East Field",
            cropName = "Mustard",
            sowingDate = "2026-12-01"
        )
        val stage = FarmAdvisoryEngine.describeCropStage(plot, todayIso = "2026-12-26")
        assertNotNull(stage)
        assertEquals(25, stage!!.daysSinceSowing)
        assertTrue(stage.nextMilestoneEn.contains("30"))
    }

    @Test
    fun prioritizeUpcomingActivities_sortsEarliestPendingFirstAndExcludesCompleted() {
        val items = listOf(
            FarmActivity(id = "a1", title = "Done", dateText = "2026-12-01", completed = true),
            FarmActivity(id = "a2", title = "Later", dateText = "2027-01-10", completed = false),
            FarmActivity(id = "a3", title = "Sooner", dateText = "2026-12-31", completed = false)
        )
        val ordered = FarmAdvisoryEngine.prioritizeUpcomingActivities(items)
        assertEquals(listOf("a3", "a2"), ordered.map { it.id })
    }

    @Test
    fun schemeClassificationAndStateFilter_workAcrossExpandedPanIndiaSchemes() {
        val schemes = AgriDirectoryData.expandedGovernmentSchemes
        assertTrue(schemes.size >= 13)
        val pmKisan = schemes.first { it.id == "pm_kisan" }
        val pmfby = schemes.first { it.id == "pmfby" }
        val kcc = schemes.first { it.id == "kcc" }
        val maha = schemes.first { it.id == "mahadbt_agri" }

        assertEquals(SchemeCategory.INCOME_SUPPORT, FarmAdvisoryEngine.classifyScheme(pmKisan))
        assertEquals(SchemeCategory.INSURANCE, FarmAdvisoryEngine.classifyScheme(pmfby))
        assertEquals(SchemeCategory.CREDIT, FarmAdvisoryEngine.classifyScheme(kcc))

        assertTrue(FarmAdvisoryEngine.matchesStateFilter(maha, "MY_STATE", "Maharashtra"))
        assertTrue(!FarmAdvisoryEngine.matchesStateFilter(maha, "MY_STATE", "Punjab"))
        assertTrue(FarmAdvisoryEngine.matchesStateFilter(pmKisan, "MY_STATE", "Punjab"))
        assertTrue(FarmAdvisoryEngine.extractDocumentChecklist(pmKisan.documentsEn).size >= 3)
    }

    @Test
    fun expandedDirectories_havePanIndiaShopsAndEducationGuides() {
        assertTrue(AgriDirectoryData.panIndiaAgriShops.size >= 10)
        assertTrue(AgriDirectoryData.panIndiaEducationGuides.size >= 7)
        assertTrue(AgriDirectoryData.panIndiaEducationGuides.all { it.stepsEn.isNotEmpty() && it.stepsHi.isNotEmpty() })
    }
}
