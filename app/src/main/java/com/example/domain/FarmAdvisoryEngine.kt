package com.example.domain

import androidx.compose.runtime.Immutable
import com.example.data.model.FarmActivity
import com.example.data.model.FarmPlot
import com.example.data.model.GovernmentScheme
import com.example.data.weather.DailyWeatherDay
import com.example.data.weather.DistrictWeatherReport
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class SpraySuitabilityLevel {
    IDEAL,
    CAUTION,
    AVOID
}

@Immutable
data class SprayAdvisory(
    val level: SpraySuitabilityLevel,
    val badgeHi: String,
    val badgeEn: String,
    val bestWindowHi: String,
    val bestWindowEn: String,
    val summaryHi: String,
    val summaryEn: String,
    val reasonsHi: List<String>,
    val reasonsEn: List<String>,
    val irrigationTipHi: String,
    val irrigationTipEn: String,
    val harvestTipHi: String,
    val harvestTipEn: String,
    val nextIdealDayDate: String? = null
)

@Immutable
data class CropStageSnapshot(
    val daysSinceSowing: Int,
    val stageTitleHi: String,
    val stageTitleEn: String,
    val nextMilestoneHi: String,
    val nextMilestoneEn: String
)

enum class SchemeCategory(
    val labelHi: String,
    val labelEn: String
) {
    ALL("सभी योजनाएं", "All Schemes"),
    INCOME_SUPPORT("आय सहायता", "Income Support"),
    INSURANCE("फसल बीमा", "Crop Insurance"),
    CREDIT("ऋण व KCC", "Credit & KCC"),
    SUBSIDY("यंत्र व सिंचाई", "Machinery & Solar"),
    SOIL_INPUT("मिट्टी व जैविक", "Soil & Organic"),
    MARKET_INFRA("मंडी व भंडारण", "Market & Storage")
}

object FarmAdvisoryEngine {

    private val stormWeatherCodes = setOf(55, 63, 65, 80, 81, 82, 95, 96, 99)
    private val rainWeatherCodes = setOf(51, 53, 55, 61, 63, 65, 80, 81, 82, 95, 96, 99)

    /**
     * Evaluates whether today's live weather conditions are suitable for foliar/pesticide spraying,
     * along with irrigation and harvesting advisories and the next ideal spray day from the 7-day forecast.
     */
    fun evaluateSprayAdvisory(report: DistrictWeatherReport): SprayAdvisory {
        val reasonsHi = mutableListOf<String>()
        val reasonsEn = mutableListOf<String>()

        var avoidCount = 0
        var cautionCount = 0

        if (report.rainProbabilityPct >= 55 || report.weatherCode in stormWeatherCodes) {
            avoidCount++
            reasonsHi.add("तेज़ बारिश का खतरा (${report.rainProbabilityPct}%) — दवा धुलने से असर खत्म हो सकता है।")
            reasonsEn.add("High rain risk (${report.rainProbabilityPct}%) — spray may wash off before absorption.")
        } else if (report.rainProbabilityPct >= 30 || report.weatherCode in rainWeatherCodes) {
            cautionCount++
            reasonsHi.add("हल्की बारिश की संभावना (${report.rainProbabilityPct}%) — स्टिकर (चिपको) मिलाकर सुबह स्प्रे करें।")
            reasonsEn.add("Moderate rain chance (${report.rainProbabilityPct}%) — use a sticker adjuvant and spray early.")
        }

        if (report.windKmh > 20.0) {
            avoidCount++
            reasonsHi.add("तेज़ हवा (${report.windKmh.toInt()} किमी/घंटा) — दवा उड़कर पड़ोसी फसल को नुकसान पहुंचा सकती है।")
            reasonsEn.add("High wind (${report.windKmh.toInt()} km/h) — severe spray drift and uneven coverage.")
        } else if (report.windKmh >= 12.0) {
            cautionCount++
            reasonsHi.add("मध्यम हवा (${report.windKmh.toInt()} किमी/घंटा) — कम दबाव वाले नोज़ल से हवा की दिशा में छिड़काव करें।")
            reasonsEn.add("Moderate wind (${report.windKmh.toInt()} km/h) — use low-drift nozzle and spray downwind.")
        }

        if (report.temperatureC >= 39.0) {
            avoidCount++
            reasonsHi.add("अत्यधिक तापमान (${report.temperatureC.toInt()}°C) — पत्तियों के झुलसने और वाष्पीकरण का खतरा।")
            reasonsEn.add("Extreme heat (${report.temperatureC.toInt()}°C) — risk of leaf scorch and rapid evaporation.")
        } else if (report.temperatureC >= 35.0) {
            cautionCount++
            reasonsHi.add("गर्म मौसम (${report.temperatureC.toInt()}°C) — दोपहर में छिड़काव न करें, सुबह 6–8 बजे स्प्रे करें।")
            reasonsEn.add("Warm weather (${report.temperatureC.toInt()}°C) — avoid midday; spray strictly 6–8 AM.")
        }

        if (report.humidityPct > 88) {
            cautionCount++
            reasonsHi.add("अधिक नमी (${report.humidityPct}%) — ओस सूखने के बाद ही फफूंदनाशी/कीटनाशक डालें।")
            reasonsEn.add("High humidity (${report.humidityPct}%) — wait for morning dew to dry before spraying.")
        } else if (report.humidityPct in 1..30) {
            cautionCount++
            reasonsHi.add("कम नमी (${report.humidityPct}%) — दवा जल्दी सूख सकती है, शाम 4:30 के बाद छिड़काव बेहतर।")
            reasonsEn.add("Low humidity (${report.humidityPct}%) — droplets evaporate fast; late afternoon works better.")
        }

        val level = when {
            avoidCount > 0 -> SpraySuitabilityLevel.AVOID
            cautionCount > 0 -> SpraySuitabilityLevel.CAUTION
            else -> SpraySuitabilityLevel.IDEAL
        }

        if (reasonsEn.isEmpty()) {
            reasonsHi.add("हवा शांत (${report.windKmh.toInt()} किमी/घंटा), वर्षा कम (${report.rainProbabilityPct}%) और तापमान अनुकूल है।")
            reasonsEn.add("Calm wind (${report.windKmh.toInt()} km/h), low rain risk (${report.rainProbabilityPct}%), and safe temperature.")
        }

        val nextIdealDay = if (level != SpraySuitabilityLevel.IDEAL) {
            report.dailyForecast.drop(1).firstOrNull { evaluateDailySprayStatus(it) == SpraySuitabilityLevel.IDEAL }?.date
        } else null

        val (badgeHi, badgeEn) = when (level) {
            SpraySuitabilityLevel.IDEAL -> "छिड़काव हेतु उत्तम" to "Ideal to Spray"
            SpraySuitabilityLevel.CAUTION -> "सावधानी से छिड़काव" to "Spray with Caution"
            SpraySuitabilityLevel.AVOID -> "आज छिड़काव टालें" to "Avoid Spraying Today"
        }

        val (windowHi, windowEn) = when (level) {
            SpraySuitabilityLevel.IDEAL -> "सुबह 6:00–9:00 या शाम 4:00–6:00" to "6:00–9:00 AM or 4:00–6:00 PM"
            SpraySuitabilityLevel.CAUTION -> "केवल सुबह 6:00–8:00 (हवा जांचकर)" to "Early Morning 6:00–8:00 AM Only"
            SpraySuitabilityLevel.AVOID -> "आज स्प्रे न करें • मौसम साफ होने दें" to "Postpone Spray • Wait for Clear Sky"
        }

        val (summaryHi, summaryEn) = when (level) {
            SpraySuitabilityLevel.IDEAL ->
                "आज कीटनाशक, फफूंदनाशी या नैनो यूरिया छिड़काव के लिए मौसम अनुकूल है।" to
                    "Weather conditions are favorable today for foliar, fungicide, or Nano Urea spraying."
            SpraySuitabilityLevel.CAUTION ->
                "आज केवल शांत सुबह के समय सावधानी और कम-बहाव नोज़ल के साथ ही स्प्रे करें।" to
                    "Spray only during calm early morning hours with drift control and sticker."
            SpraySuitabilityLevel.AVOID ->
                "आज छिड़काव करने से दवा बर्बाद हो सकती है। अगली अनुकूल तिथि चुनें।" to
                    "Spraying today risks wash-off, drift, or leaf burn. Postpone to a calmer day."
        }

        val (irrHi, irrEn) = when {
            report.rainProbabilityPct >= 55 ->
                "सिंचाई रोकें — बारिश की प्रबल संभावना है।" to "Hold irrigation — high chance of rainfall."
            report.temperatureC >= 37.0 ->
                "शाम के समय हल्की सिंचाई कर नमी बनाए रखें।" to "Apply light evening irrigation to reduce heat stress."
            else ->
                "खेत की नमी जांचकर नियमित सिंचाई करें।" to "Normal irrigation schedule is safe based on soil moisture."
        }

        val (harvHi, harvEn) = when {
            report.rainProbabilityPct >= 50 ->
                "कटी हुई उपज तिरपाल से ढकें और मड़ाई टालें।" to "Cover harvested produce with tarpaulin and delay threshing."
            report.humidityPct > 85 ->
                "अधिक नमी — भंडारण से पहले अनाज अच्छी तरह सुखाएं।" to "High humidity — sun-dry grain thoroughly before storage."
            else ->
                "कटाई, मड़ाई और अनाज सुखाने के लिए अनुकूल दिन।" to "Good conditions for harvesting, threshing, and sun-drying."
        }

        return SprayAdvisory(
            level = level,
            badgeHi = badgeHi,
            badgeEn = badgeEn,
            bestWindowHi = windowHi,
            bestWindowEn = windowEn,
            summaryHi = summaryHi,
            summaryEn = summaryEn,
            reasonsHi = reasonsHi,
            reasonsEn = reasonsEn,
            irrigationTipHi = irrHi,
            irrigationTipEn = irrEn,
            harvestTipHi = harvHi,
            harvestTipEn = harvEn,
            nextIdealDayDate = nextIdealDay
        )
    }

    fun evaluateDailySprayStatus(day: DailyWeatherDay): SpraySuitabilityLevel {
        return when {
            day.rainProbabilityPct >= 55 || day.weatherCode in stormWeatherCodes || day.maxTempC >= 40.0 ->
                SpraySuitabilityLevel.AVOID
            day.rainProbabilityPct >= 30 || day.weatherCode in rainWeatherCodes || day.maxTempC >= 36.0 ->
                SpraySuitabilityLevel.CAUTION
            else -> SpraySuitabilityLevel.IDEAL
        }
    }

    // --- Crop Stage Milestones & Auto Reminders ---

    private data class StageTemplate(
        val offsetDays: Int,
        val activityType: String,
        val titleHi: String,
        val titleEn: String,
        val detailHi: String,
        val detailEn: String
    )

    private fun templatesForCrop(cropName: String): List<StageTemplate> {
        val c = cropName.trim().lowercase(Locale.ROOT)
        return when {
            c.contains("wheat") || c.contains("गेहूं") || c.contains("गेहूँ") -> listOf(
                StageTemplate(21, "IRRIGATION", "पहली सिंचाई (CRI अवस्था)", "1st Irrigation (CRI Stage)", "20–22 दिन बाद हल्की सिंचाई", "Critical Crown Root Initiation irrigation"),
                StageTemplate(25, "FERTILIZER", "यूरिया पहली टॉप-ड्रेसिंग", "1st Urea Top-Dressing", "1 बोरी यूरिया/एकड़ नमी में", "Apply 1st split Nitrogen in moist soil"),
                StageTemplate(42, "PEST_CONTROL", "खरपतवार व माहू/रतुआ जांच", "Weed & Aphid/Rust Scouting", "सुबह के समय खेत निरीक्षण", "Scout crop canopy in morning hours"),
                StageTemplate(65, "IRRIGATION", "बाली निकलते समय सिंचाई", "Flowering / Booting Irrigation", "दाना बनने हेतु पर्याप्त नमी", "Maintain soil moisture at heading stage"),
                StageTemplate(115, "HARVEST", "कटाई व मड़ाई तैयारी", "Harvest & Threshing Prep", "दाने में 14% से कम नमी", "Check golden maturity & grain moisture")
            )
            c.contains("rice") || c.contains("paddy") || c.contains("धान") -> listOf(
                StageTemplate(15, "FERTILIZER", "रोपाई बाद पहली यूरिया खुराक", "Active Tillering Urea Dose", "खेत से पानी निकालकर डालें", "Drain standing water before applying Urea"),
                StageTemplate(30, "PEST_CONTROL", "तना छेदक व पत्ती लपेटक जांच", "Stem Borer & Leaf Folder Check", "फेरोमोन ट्रैप व नीम स्प्रे", "Inspect for dead hearts; use Neem spray if needed"),
                StageTemplate(45, "FERTILIZER", "गभोट (Panicle) उर्वरक खुराक", "Panicle Initiation Fertilizer", "अंतिम यूरिया व पोटाश", "Final split Nitrogen + Potash boost"),
                StageTemplate(75, "IRRIGATION", "बाली भरने पर नमी नियंत्रण", "Grain Filling Water Care", "2–3 सेमी हल्का पानी", "Keep shallow water; avoid waterlogging"),
                StageTemplate(110, "HARVEST", "कटाई से 10 दिन पहले पानी बंद", "Drain Field Before Harvest", "80% बालियां सुनहरी होने पर कटाई", "Drain 10 days early; harvest at 80% golden")
            )
            c.contains("mustard") || c.contains("सरसों") -> listOf(
                StageTemplate(18, "OTHER", "पौध छंटाई (Thinning)", "Thinning for Spacing", "10–15 सेमी पौध दूरी रखें", "Maintain 10–15 cm plant-to-plant spacing"),
                StageTemplate(30, "IRRIGATION", "फूल पूर्व पहली सिंचाई + यूरिया", "Pre-Flowering Irrigation + Urea", "30–35 दिन पर सिंचाई", "Critical flowering irrigation with Nitrogen"),
                StageTemplate(55, "PEST_CONTROL", "चेपा / माहू कीट निगरानी", "Aphid (Chepa) Scouting", "पीला चिपचिपा ट्रैप लगाएं", "Check yellow sticky traps; avoid spraying on bees"),
                StageTemplate(105, "HARVEST", "फलियां पीली पड़ने पर कटाई", "Harvest at 75% Yellow Pods", "सुबह के समय कटाई करें", "Harvest in morning to avoid pod shattering")
            )
            c.contains("cotton") || c.contains("कपास") -> listOf(
                StageTemplate(25, "FERTILIZER", "पहली खाद व निराई-गुड़ाई", "Interculture & 1st Top-Dress", "खरपतवार नियंत्रण + यूरिया", "Hoeing + 1st split Nitrogen dose"),
                StageTemplate(45, "PEST_CONTROL", "सफेद मक्खी व गुलाबी सुंडी जांच", "Whitefly & Pink Bollworm Check", "फेरोमोन ट्रैप + नीम तेल", "Monitor traps; spray neem oil early morning"),
                StageTemplate(70, "IRRIGATION", "फूल व टिंडे बनने पर सिंचाई", "Flowering & Boll Irrigation", "संतुलित नमी बनाए रखें", "Prevent moisture stress during boll formation"),
                StageTemplate(135, "HARVEST", "पहली कपास चुनाई", "First Cotton Picking", "साफ सूखी रूई अलग रखें", "Pick dry open bolls after morning dew dries")
            )
            c.contains("tomato") || c.contains("टमाटर") || c.contains("potato") || c.contains("आलू") || c.contains("onion") || c.contains("प्याज") -> listOf(
                StageTemplate(15, "FERTILIZER", "प्रारंभिक खाद व मिट्टी चढ़ाना", "Early Nutrition & Earthing Up", "संतुलित NPK व निराई", "Balanced NPK + light weeding"),
                StageTemplate(30, "PEST_CONTROL", "झुलसा (Blight) व रसचूसक जांच", "Blight & Sucking Pest Check", "हवा व बारिश देखकर स्प्रे", "Check weather spray window before fungicide"),
                StageTemplate(45, "IRRIGATION", "फल/कंद विकास नियमित सिंचाई", "Tuber/Fruit Bulking Irrigation", "हल्की नियमित ड्रिप/सिंचाई", "Keep uniform moisture to avoid cracking"),
                StageTemplate(80, "HARVEST", "ग्रेडिंग व तुड़ाई तैयारी", "Harvesting & Grading Prep", "सुबह ठंडे समय तुड़ाई", "Harvest in cool hours and grade for better mandi rate")
            )
            else -> listOf(
                StageTemplate(15, "IRRIGATION", "अंकुरण बाद पहली सिंचाई", "Post-Germination Irrigation", "हल्की सिंचाई व पौध जांच", "Check plant stand and apply light irrigation"),
                StageTemplate(25, "FERTILIZER", "पहली टॉप-ड्रेसिंग व निराई", "1st Fertilizer & Weeding", "सिंचाई बाद संतुलित खाद", "Weeding + split Nitrogen application"),
                StageTemplate(45, "PEST_CONTROL", "कीट एवं रोग निगरानी", "Pest & Disease Scouting", "सुबह पत्तियों के नीचे जांच", "Inspect underside of leaves; check spray weather"),
                StageTemplate(70, "IRRIGATION", "फूल/दाना अवस्था सिंचाई", "Flowering Stage Moisture", "क्रांतिक अवस्था नमी बचाव", "Avoid drought stress during flowering/pod fill"),
                StageTemplate(100, "HARVEST", "फसल परिपक्वता व कटाई जांच", "Maturity & Harvest Check", "कटाई पूर्व मौसम जांचें", "Check 7-day rain forecast before harvesting")
            )
        }
    }

    fun generateCropStageReminders(plot: FarmPlot, isEnglish: Boolean): List<FarmActivity> {
        val baseMillis = parseIsoDateMillis(plot.sowingDate) ?: System.currentTimeMillis()
        val templates = templatesForCrop(plot.cropName)
        return templates.map { tpl ->
            val dueDate = formatIsoDate(baseMillis + TimeUnit.DAYS.toMillis(tpl.offsetDays.toLong()))
            FarmActivity(
                plotId = plot.id.ifBlank { "general" },
                plotName = plot.plotName.ifBlank { "My Farm" },
                activityType = tpl.activityType,
                title = "${plot.cropName}: ${if (isEnglish) tpl.titleEn else tpl.titleHi}",
                dateText = dueDate,
                quantityOrDetail = if (isEnglish) tpl.detailEn else tpl.detailHi,
                notes = if (isEnglish) {
                    "Auto crop-stage reminder (Day ${tpl.offsetDays} from sowing ${plot.sowingDate})"
                } else {
                    "स्वचालित फसल चरण रिमाइंडर (बुवाई ${plot.sowingDate} के ${tpl.offsetDays} दिन बाद)"
                },
                completed = false
            )
        }
    }

    fun describeCropStage(plot: FarmPlot, todayIso: String): CropStageSnapshot? {
        val sowingMillis = parseIsoDateMillis(plot.sowingDate) ?: return null
        val todayMillis = parseIsoDateMillis(todayIso) ?: System.currentTimeMillis()
        val days = TimeUnit.MILLISECONDS.toDays(todayMillis - sowingMillis).toInt()
        if (days < 0) {
            val left = -days
            return CropStageSnapshot(
                daysSinceSowing = days,
                stageTitleHi = "बुवाई में $left दिन शेष",
                stageTitleEn = "Sowing in $left days",
                nextMilestoneHi = "बीजोपचार व खेत तैयारी करें",
                nextMilestoneEn = "Complete seed treatment & field prep"
            )
        }
        val templates = templatesForCrop(plot.cropName)
        val nextTpl = templates.firstOrNull { it.offsetDays >= days }
        val (stageHi, stageEn) = when {
            days <= 15 -> "अंकुरण अवस्था (दिन $days)" to "Germination (Day $days)"
            days <= 45 -> "वानस्पतिक वृद्धि (दिन $days)" to "Vegetative Stage (Day $days)"
            days <= 80 -> "फूल / बाली अवस्था (दिन $days)" to "Flowering / Grain Fill (Day $days)"
            days <= 120 -> "पकने की अवस्था (दिन $days)" to "Maturity Stage (Day $days)"
            else -> "कटाई तैयार (दिन $days)" to "Ready for Harvest (Day $days)"
        }
        return CropStageSnapshot(
            daysSinceSowing = days,
            stageTitleHi = stageHi,
            stageTitleEn = stageEn,
            nextMilestoneHi = nextTpl?.let { "${it.titleHi} (दिन ${it.offsetDays})" } ?: "कटाई व मंडी बिक्री योजना",
            nextMilestoneEn = nextTpl?.let { "${it.titleEn} (Day ${it.offsetDays})" } ?: "Plan harvest & mandi sale"
        )
    }

    fun prioritizeUpcomingActivities(activities: List<FarmActivity>): List<FarmActivity> {
        return activities
            .filter { !it.completed }
            .sortedWith(compareBy<FarmActivity> { parseIsoDateMillis(it.dateText) ?: Long.MAX_VALUE }.thenBy { it.title })
    }

    // --- Government Schemes Classification & Filtering ---

    fun classifyScheme(scheme: GovernmentScheme): SchemeCategory {
        val text = "${scheme.id} ${scheme.nameEn} ${scheme.descriptionEn}".lowercase(Locale.ROOT)
        return when {
            text.contains("bima") || text.contains("insurance") || text.contains("pmfby") || text.contains("rwbcis") ->
                SchemeCategory.INSURANCE
            text.contains("credit") || text.contains("kcc") || text.contains("loan") || text.contains("interest") ->
                SchemeCategory.CREDIT
            text.contains("kisan samman") || text.contains("pm_kisan") || text.contains("pm-kisan") ||
                text.contains("pension") || text.contains("maandhan") || text.contains("kalyan") ||
                text.contains("rythu") || text.contains("kalia") || text.contains("income support") ->
                SchemeCategory.INCOME_SUPPORT
            text.contains("machinery") || text.contains("smam") || text.contains("solar") || text.contains("kusum") ||
                text.contains("drip") || text.contains("micro-irrigation") || text.contains("pdmc") || text.contains("krishi sinchai") ->
                SchemeCategory.SUBSIDY
            text.contains("soil") || text.contains("organic") || text.contains("pkvy") || text.contains("seed") ->
                SchemeCategory.SOIL_INPUT
            text.contains("enam") || text.contains("e-nam") || text.contains("infrastructure") || text.contains("aif") ||
                text.contains("warehouse") || text.contains("aasha") || text.contains("msp") ->
                SchemeCategory.MARKET_INFRA
            else -> SchemeCategory.SUBSIDY
        }
    }

    fun matchesStateFilter(scheme: GovernmentScheme, selectedStateFilter: String?, farmerState: String?): Boolean {
        val app = scheme.stateApplicability.trim()
        return when (selectedStateFilter) {
            null, "ALL_STATES" -> true
            "ALL_INDIA_ONLY" -> app.contains("All India", ignoreCase = true)
            "MY_STATE" -> {
                if (app.contains("All India", ignoreCase = true)) return true
                val st = farmerState?.trim().orEmpty()
                st.isNotBlank() && app.contains(st, ignoreCase = true)
            }
            else -> app.contains(selectedStateFilter, ignoreCase = true) || app.contains("All India", ignoreCase = true)
        }
    }

    fun extractDocumentChecklist(documentsText: String): List<String> {
        return documentsText
            .split(",", "।", ";", "•", "\n")
            .map { it.trim().trimEnd('.') }
            .filter { it.length >= 3 }
            .distinct()
            .take(6)
    }

    fun parseIsoDateMillis(dateText: String): Long? {
        val clean = dateText.trim()
        if (clean.length < 8) return null
        return runCatching {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            fmt.parse(clean.take(10))?.time
        }.getOrNull()
    }

    fun formatIsoDate(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(cal.time)
    }
}
