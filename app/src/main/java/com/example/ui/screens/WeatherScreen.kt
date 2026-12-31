package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DistrictLocation
import com.example.data.model.FarmerProfile
import com.example.data.model.SeedData
import com.example.data.model.UiState
import com.example.data.weather.DistrictWeatherReport
import com.example.data.weather.WeatherClient
import com.example.domain.FarmAdvisoryEngine
import com.example.domain.SprayAdvisory
import com.example.domain.SpraySuitabilityLevel
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.KisanTopBar
import com.example.ui.components.safeLaunchIntent
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer

@Composable
fun WeatherScreen(
    language: AppLanguage,
    profile: FarmerProfile? = null,
    selectedDistrict: DistrictLocation,
    weatherState: UiState<DistrictWeatherReport>,
    onSelectDistrict: (DistrictLocation) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val context = LocalContext.current
    var districtQuery by remember { mutableStateOf("") }
    var selectedStateFilter by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    val allStates = remember(profile?.state) {
        val states = SeedData.districts.map { it.state }.distinct().sorted()
        val myState = profile?.state?.trim().orEmpty()
        if (myState.isNotBlank() && states.any { it.equals(myState, ignoreCase = true) }) {
            val matched = states.first { it.equals(myState, ignoreCase = true) }
            listOf(matched) + states.filterNot { it == matched }
        } else {
            states
        }
    }

    val homeDistrict = remember(profile?.district, profile?.state) {
        val d = profile?.district?.trim().orEmpty()
        val s = profile?.state?.trim().orEmpty()
        SeedData.districts.firstOrNull { it.district.equals(d, ignoreCase = true) }
            ?: SeedData.districts.firstOrNull { it.state.equals(s, ignoreCase = true) }
    }

    val filteredDistricts = remember(districtQuery, selectedStateFilter, selectedDistrict) {
        val q = districtQuery.trim()
        val base = SeedData.districts.filter { dist ->
            val matchesState = selectedStateFilter == null || dist.state.equals(selectedStateFilter, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                dist.district.contains(q, ignoreCase = true) ||
                dist.districtHi.contains(q, ignoreCase = true) ||
                dist.state.contains(q, ignoreCase = true)
            matchesState && matchesQuery
        }
        // Keep currently selected district visible at the front when it matches
        if (base.any { it.district == selectedDistrict.district }) {
            listOf(selectedDistrict) + base.filterNot { it.district == selectedDistrict.district && it.state == selectedDistrict.state }
        } else {
            base
        }
    }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "स्थानीय मौसम व स्प्रे सलाह", "Local Weather & Spray Alert"),
                subtitle = "${selectedDistrict.district}, ${selectedDistrict.state}",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onRefresh, modifier = Modifier.testTag("refresh_weather_button")) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Weather")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // District Search & State Filter
            item(key = "district_selector") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = districtQuery,
                        onValueChange = { districtQuery = it },
                        placeholder = {
                            Text(tr(language, "अपना जिला या राज्य खोजें (66 केंद्र)...", "Search district or state (66 hubs)..."))
                        },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search districts") },
                        trailingIcon = {
                            if (districtQuery.isNotEmpty()) {
                                IconButton(onClick = { districtQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear district search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weather_district_search")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (homeDistrict != null) {
                            item(key = "my_home_district") {
                                FilterChip(
                                    selected = selectedDistrict.district == homeDistrict.district && selectedStateFilter == null,
                                    onClick = {
                                        selectedStateFilter = null
                                        districtQuery = ""
                                        onSelectDistrict(homeDistrict)
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    label = { Text(tr(language, "मेरा जिला (${homeDistrict.districtHi})", "My District (${homeDistrict.district})")) }
                                )
                            }
                        }
                        item(key = "state_all") {
                            FilterChip(
                                selected = selectedStateFilter == null,
                                onClick = { selectedStateFilter = null },
                                label = { Text(tr(language, "सभी राज्य", "All States")) }
                            )
                        }
                        items(allStates, key = { "wst_$it" }) { stateName ->
                            FilterChip(
                                selected = selectedStateFilter == stateName,
                                onClick = {
                                    selectedStateFilter = if (selectedStateFilter == stateName) null else stateName
                                },
                                label = { Text(stateName) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr(language, "जिला चुनें (${filteredDistricts.size})", "Select District (${filteredDistricts.size})"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (selectedStateFilter != null || districtQuery.isNotBlank()) {
                            Text(
                                text = selectedStateFilter ?: tr(language, "खोज परिणाम", "Search results"),
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestGreen
                            )
                        }
                    }

                    if (filteredDistricts.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = tr(language, "कोई जिला नहीं मिला — खोज साफ करके दोबारा प्रयास करें।", "No matching district — clear search or state filter."),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filteredDistricts, key = { "${it.state}_${it.district}" }) { dist ->
                                FilterChip(
                                    selected = dist.district == selectedDistrict.district && dist.state == selectedDistrict.state,
                                    onClick = { onSelectDistrict(dist) },
                                    label = {
                                        Text(
                                            if (isEn) "${dist.district}, ${dist.state.take(3).uppercase()}"
                                            else dist.districtHi
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            when (weatherState) {
                is UiState.Loading -> {
                    item(key = "weather_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item(key = "weather_error") {
                        EmptyStateCard(
                            icon = Icons.Default.Cloud,
                            title = tr(language, "लाइव मौसम लोड नहीं हो सका", "Could not load live weather"),
                            subtitle = weatherState.message
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
                            Text(tr(language, "पुनः प्रयास करें", "Retry"))
                        }
                    }
                }
                is UiState.Success -> {
                    val report = weatherState.data
                    val sprayAdvisory = FarmAdvisoryEngine.evaluateSprayAdvisory(report)

                    // Hero Current Weather Card
                    item(key = "weather_hero") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.linearGradient(listOf(ForestGreen, SkyBlue)))
                                    .padding(22.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "${report.district}, ${report.state}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${report.temperatureC.toInt()}°C",
                                            style = MaterialTheme.typography.displaySmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = WeatherClient.weatherConditionText(report.weatherCode, isEn),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        WeatherMetric(Icons.Default.Umbrella, tr(language, "बारिश", "Rain"), "${report.rainProbabilityPct}%")
                                        WeatherMetric(Icons.Default.WaterDrop, tr(language, "नमी", "Humidity"), "${report.humidityPct}%")
                                        WeatherMetric(Icons.Default.Air, tr(language, "हवा", "Wind"), "${report.windKmh.toInt()} km/h")
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Surface(
                                        color = Color.White.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = if (report.isOpenWeatherLive) {
                                                tr(language, "लाइव डेटा: OpenWeatherMap", "Live Feed: ${report.providerNote}")
                                            } else {
                                                tr(language, "लाइव डेटा: IMD अनुकूल पूर्वानुमान", "Live Feed: ${report.providerNote}")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Live Spray Timing & Field Operations Advisory Card
                    item(key = "spray_advisory_card") {
                        SprayAdvisoryCard(language = language, advisory = sprayAdvisory)
                    }

                    // Severe Weather Alerts
                    val alerts = if (isEn) report.alertsEn else report.alertsHi
                    if (alerts.isNotEmpty()) {
                        item(key = "weather_alerts") {
                            Surface(
                                color = AlertRedContainer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = AlertRed)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = tr(language, "कृषि मौसम चेतावनी", "Farming Weather Alerts"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = AlertRed
                                        )
                                    }
                                    alerts.forEach { alert ->
                                        Text(text = "• $alert", style = MaterialTheme.typography.bodySmall, color = AlertRed)
                                    }
                                }
                            }
                        }
                    }

                    // 7-Day Forecast with Daily Spray Suitability Badge
                    item(key = "forecast_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(language, "7-दिन का पूर्वानुमान व स्प्रे योजना", "7-Day Forecast & Spray Plan"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    items(report.dailyForecast, key = { it.date }) { day ->
                        val daySpray = FarmAdvisoryEngine.evaluateDailySprayStatus(day)
                        val (sprayBg, sprayFg, sprayText) = when (daySpray) {
                            SpraySuitabilityLevel.IDEAL -> Triple(MintSurface, ForestGreen, tr(language, "स्प्रे ठीक", "Spray OK"))
                            SpraySuitabilityLevel.CAUTION -> Triple(HarvestGoldContainer, DeepAmber, tr(language, "सावधानी", "Caution"))
                            SpraySuitabilityLevel.AVOID -> Triple(AlertRedContainer, AlertRed, tr(language, "स्प्रे टालें", "Avoid"))
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(day.date, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${WeatherClient.weatherConditionText(day.weatherCode, isEn)} • ${tr(language, "वर्षा", "Rain")} ${day.rainProbabilityPct}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                InfoBadge(text = sprayText, containerColor = sprayBg, contentColor = sprayFg)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${day.maxTempC.toInt()}°/${day.minTempC.toInt()}°",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    item(key = "imd_portal_btn") {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://mausam.imd.gov.in/"))
                                safeLaunchIntent(context, intent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tr(language, "भारतीय मौसम विभाग (IMD) पोर्टल खोलें", "Open Official IMD Weather Portal"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SprayAdvisoryCard(
    language: AppLanguage,
    advisory: SprayAdvisory
) {
    val isEn = language == AppLanguage.EN
    val (bg, accent, icon) = when (advisory.level) {
        SpraySuitabilityLevel.IDEAL -> Triple(MintSurface, ForestGreen, Icons.Default.CheckCircle)
        SpraySuitabilityLevel.CAUTION -> Triple(HarvestGoldContainer, DeepAmber, Icons.Default.Warning)
        SpraySuitabilityLevel.AVOID -> Triple(AlertRedContainer, AlertRed, Icons.Default.Warning)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weather_spray_advisory_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(language, "आज की स्प्रे और खेत सलाह", "Today's Spray & Field Advisory"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                InfoBadge(
                    text = if (isEn) advisory.badgeEn else advisory.badgeHi,
                    containerColor = bg,
                    contentColor = accent
                )
            }

            // Best Time Window Pill
            Surface(color = bg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = tr(language, "सर्वोत्तम समय खिड़की", "Best Spray Timing Window"),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.copy(alpha = 0.85f)
                        )
                        Text(
                            text = if (isEn) advisory.bestWindowEn else advisory.bestWindowHi,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                }
            }

            Text(
                text = if (isEn) advisory.summaryEn else advisory.summaryHi,
                style = MaterialTheme.typography.bodyMedium
            )

            val reasons = if (isEn) advisory.reasonsEn else advisory.reasonsHi
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                reasons.forEach { reason ->
                    Text(
                        text = "• $reason",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (advisory.nextIdealDayDate != null) {
                Surface(color = SkyBlueContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = tr(
                            language,
                            "अगला अनुकूल स्प्रे दिन: ${advisory.nextIdealDayDate}",
                            "Next Ideal Spray Day: ${advisory.nextIdealDayDate}"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = SkyBlue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = tr(language, "सिंचाई सलाह", "Irrigation"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SkyBlue
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isEn) advisory.irrigationTipEn else advisory.irrigationTipHi,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = tr(language, "कटाई व भंडारण", "Harvest"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isEn) advisory.harvestTipEn else advisory.harvestTipHi,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetric(icon: ImageVector, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
    }
}
