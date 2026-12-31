package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DistrictLocation
import com.example.data.model.NotificationItem
import com.example.data.model.SeedData
import com.example.data.model.UiState
import com.example.data.weather.DistrictWeatherReport
import com.example.data.weather.WeatherClient
import com.example.domain.FarmAdvisoryEngine
import com.example.domain.SpraySuitabilityLevel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.safeLaunchIntent
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer

@Composable
fun AdminWeatherConsoleTab(
    selectedDistrict: DistrictLocation,
    weatherState: UiState<DistrictWeatherReport>,
    hubScanState: UiState<List<DistrictWeatherReport>>,
    onEnsureLoaded: () -> Unit,
    onSelectDistrict: (DistrictLocation) -> Unit,
    onRefreshWeather: () -> Unit,
    onScanAgriHubs: (Boolean) -> Unit,
    onBroadcastWeatherAlert: (NotificationItem) -> Unit
) {
    val context = LocalContext.current
    var districtQuery by remember { mutableStateOf("") }
    var selectedStateFilter by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        onEnsureLoaded()
    }

    val allStates = remember { SeedData.districts.map { it.state }.distinct().sorted() }
    val filteredDistricts = remember(districtQuery, selectedStateFilter, selectedDistrict) {
        val q = districtQuery.trim()
        val matches = SeedData.districts.filter { dist ->
            val stateMatch = selectedStateFilter == null || dist.state.equals(selectedStateFilter, ignoreCase = true)
            val queryMatch = q.isEmpty() ||
                dist.district.contains(q, ignoreCase = true) ||
                dist.districtHi.contains(q, ignoreCase = true) ||
                dist.state.contains(q, ignoreCase = true)
            stateMatch && queryMatch
        }
        if (matches.any { it.district == selectedDistrict.district && it.state == selectedDistrict.state }) {
            listOf(selectedDistrict) + matches.filterNot {
                it.district == selectedDistrict.district && it.state == selectedDistrict.state
            }
        } else {
            matches
        }
    }

    val isOwmConfigured = remember { WeatherClient.isOpenWeatherConfigured() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Provider Connection Banner
        item(key = "admin_weather_provider_status") {
            val activeProviderText = when (weatherState) {
                is UiState.Success -> weatherState.data.providerNote
                else -> if (isOwmConfigured) {
                    "OpenWeatherMap Live API Configured"
                } else {
                    "Open-Meteo Live Feed (IMD Advisory Compatible Fallback)"
                }
            }
            val owmLive = (weatherState as? UiState.Success)?.data?.isOpenWeatherLive ?: isOwmConfigured
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (owmLive) MintSurface else SkyBlueContainer),
                border = BorderStroke(1.dp, (if (owmLive) ForestGreen else SkyBlue).copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (owmLive) Icons.Default.CheckCircle else Icons.Default.Cloud,
                                contentDescription = null,
                                tint = if (owmLive) ForestGreen else SkyBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (owmLive) "OpenWeatherMap Live Connected" else "Live IMD-Compatible Feed Active",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (owmLive) ForestGreen else SkyBlue
                            )
                        }
                        IconButton(
                            onClick = onRefreshWeather,
                            modifier = Modifier.testTag("admin_weather_refresh_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Admin Weather")
                        }
                    }
                    Text(
                        text = activeProviderText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!isOwmConfigured) {
                        Text(
                            text = "Add OPENWEATHER_API_KEY in AI Studio Secrets to switch primary feeds to OpenWeatherMap One Call 3.0 / 2.5 with automatic IMD-compatible fallback.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Pan-India Spray Suitability Radar (Multi-Hub Scan)
        item(key = "admin_hub_radar_card") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pan-India Spray Risk Radar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Scan 8 major agri hubs (UP, MP, MH, PB, RJ, GJ, BR, AP) to broadcast state spray alerts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = { onScanAgriHubs(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_scan_weather_hubs_btn")
                    ) {
                        Icon(Icons.Default.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scan 8 Agri Hubs Live")
                    }

                    when (hubScanState) {
                        is UiState.Loading -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Scanning regional weather hubs...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        is UiState.Error -> {
                            Text(hubScanState.message, style = MaterialTheme.typography.bodySmall, color = AlertRed)
                        }
                        is UiState.Success -> {
                            if (hubScanState.data.isNotEmpty()) {
                                val sortedReports = remember(hubScanState.data) {
                                    hubScanState.data.sortedBy { report ->
                                        when (FarmAdvisoryEngine.evaluateSprayAdvisory(report).level) {
                                            SpraySuitabilityLevel.AVOID -> 0
                                            SpraySuitabilityLevel.CAUTION -> 1
                                            SpraySuitabilityLevel.IDEAL -> 2
                                        }
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    sortedReports.forEach { hubReport ->
                                        val advisory = FarmAdvisoryEngine.evaluateSprayAdvisory(hubReport)
                                        val (bg, fg, label) = when (advisory.level) {
                                            SpraySuitabilityLevel.AVOID -> Triple(AlertRedContainer, AlertRed, "AVOID SPRAY")
                                            SpraySuitabilityLevel.CAUTION -> Triple(HarvestGoldContainer, DeepAmber, "CAUTION")
                                            SpraySuitabilityLevel.IDEAL -> Triple(MintSurface, ForestGreen, "IDEAL")
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = "${hubReport.district}, ${hubReport.state}",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Text(
                                                        text = "${hubReport.temperatureC.toInt()}°C • Rain ${hubReport.rainProbabilityPct}% • Wind ${hubReport.windKmh.toInt()} km/h",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    InfoBadge(text = label, containerColor = bg, contentColor = fg)
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                OutlinedButton(
                                                    onClick = {
                                                        val alert = WeatherClient.buildAutomatedSprayNotification(hubReport, advisory)
                                                        onBroadcastWeatherAlert(alert)
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Alert", style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // District Selector (All 66 Indian Hubs)
        item(key = "admin_weather_district_selector") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Inspect District 7-Day Forecast (66 Hubs)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = districtQuery,
                    onValueChange = { districtQuery = it },
                    placeholder = { Text("Search district or state...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search districts") },
                    trailingIcon = {
                        if (districtQuery.isNotEmpty()) {
                            IconButton(onClick = { districtQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_weather_district_search")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item(key = "aw_state_all") {
                        FilterChip(
                            selected = selectedStateFilter == null,
                            onClick = { selectedStateFilter = null },
                            label = { Text("All States") }
                        )
                    }
                    items(allStates, key = { "aw_st_$it" }) { stateName ->
                        FilterChip(
                            selected = selectedStateFilter == stateName,
                            onClick = {
                                selectedStateFilter = if (selectedStateFilter == stateName) null else stateName
                            },
                            label = { Text(stateName) }
                        )
                    }
                }
                if (filteredDistricts.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filteredDistricts, key = { "aw_dist_${it.state}_${it.district}" }) { dist ->
                            FilterChip(
                                selected = dist.district == selectedDistrict.district && dist.state == selectedDistrict.state,
                                onClick = { onSelectDistrict(dist) },
                                label = { Text("${dist.district}, ${dist.state.take(3).uppercase()}") }
                            )
                        }
                    }
                }
            }
        }

        // Selected District Live Weather & 1-Tap Automated Spray Alert Broadcast
        when (weatherState) {
            is UiState.Loading -> {
                item(key = "admin_weather_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item(key = "admin_weather_error") {
                    EmptyStateCard(
                        icon = Icons.Default.Cloud,
                        title = "Weather Fetch Failed",
                        subtitle = weatherState.message
                    )
                }
            }
            is UiState.Success -> {
                val report = weatherState.data
                val advisory = FarmAdvisoryEngine.evaluateSprayAdvisory(report)
                val autoNotif = WeatherClient.buildAutomatedSprayNotification(report, advisory)
                val (badgeBg, badgeFg) = when (advisory.level) {
                    SpraySuitabilityLevel.IDEAL -> MintSurface to ForestGreen
                    SpraySuitabilityLevel.CAUTION -> HarvestGoldContainer to DeepAmber
                    SpraySuitabilityLevel.AVOID -> AlertRedContainer to AlertRed
                }

                item(key = "admin_weather_hero") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(ForestGreen, SkyBlue)))
                                .padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${report.district}, ${report.state}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = WeatherClient.weatherConditionText(report.weatherCode, isEnglish = true),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                    Text(
                                        text = "${report.temperatureC.toInt()}°C",
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Umbrella, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Rain ${report.rainProbabilityPct}%", color = Color.White, style = MaterialTheme.typography.labelMedium)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Humidity ${report.humidityPct}%", color = Color.White, style = MaterialTheme.typography.labelMedium)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Air, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Wind ${report.windKmh.toInt()} km/h", color = Color.White, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                // Automated Spray Suitability Broadcast Preview Card
                item(key = "admin_auto_spray_broadcast") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, badgeFg.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Automated Spray Advisory",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                InfoBadge(text = advisory.badgeEn, containerColor = badgeBg, contentColor = badgeFg)
                            }
                            Text(
                                text = "Best Window: ${advisory.bestWindowEn}",
                                style = MaterialTheme.typography.labelLarge,
                                color = badgeFg,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(autoNotif.titleEn, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(autoNotif.bodyEn, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        autoNotif.bodyHi,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (report.alertsEn.isNotEmpty()) {
                                Surface(
                                    color = AlertRedContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Warning, contentDescription = null, tint = AlertRed, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Active Severe Weather Warnings", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AlertRed)
                                        }
                                        report.alertsEn.forEach { warn ->
                                            Text("• $warn", style = MaterialTheme.typography.bodySmall, color = AlertRed)
                                        }
                                    }
                                }
                            }
                            Button(
                                onClick = { onBroadcastWeatherAlert(autoNotif) },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_broadcast_spray_alert_btn")
                            ) {
                                Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Broadcast Spray Alert to ${report.state}")
                            }
                        }
                    }
                }

                // 7-Day Forecast Schedule
                item(key = "admin_7day_header") {
                    Text(
                        text = "7-Day Forecast & Spray Schedule (${report.dailyForecast.size} days)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(report.dailyForecast, key = { "admin_day_${it.date}" }) { day ->
                    val status = FarmAdvisoryEngine.evaluateDailySprayStatus(day)
                    val (dBg, dFg, dText) = when (status) {
                        SpraySuitabilityLevel.IDEAL -> Triple(MintSurface, ForestGreen, "Spray OK")
                        SpraySuitabilityLevel.CAUTION -> Triple(HarvestGoldContainer, DeepAmber, "Caution")
                        SpraySuitabilityLevel.AVOID -> Triple(AlertRedContainer, AlertRed, "Avoid")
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
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(day.date, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${WeatherClient.weatherConditionText(day.weatherCode, isEnglish = true)} • Rain ${day.rainProbabilityPct}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            InfoBadge(text = dText, containerColor = dBg, contentColor = dFg)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${day.maxTempC.toInt()}°/${day.minTempC.toInt()}°",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item(key = "admin_imd_link") {
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://mausam.imd.gov.in/"))
                            safeLaunchIntent(context, intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verify Official IMD Mausam Portal")
                    }
                }
            }
        }
    }
}
