package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FarmActivity
import com.example.data.model.FarmPlot
import com.example.data.model.FarmerProfile
import com.example.data.model.MandiPrice
import com.example.data.model.NotificationItem
import com.example.data.model.UiState
import com.example.data.weather.DistrictWeatherReport
import com.example.data.weather.WeatherClient
import com.example.domain.ActiveMarketLocation
import com.example.domain.FarmAdvisoryEngine
import com.example.domain.FarmingCalculatorEngine
import com.example.domain.MarketLocationMatcher
import com.example.domain.MarketLocationSource
import com.example.domain.SpraySuitabilityLevel
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.InfoBadge
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.todayIsoDate
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer

@Immutable
data class DashboardFeatureCard(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val accentBg: Color,
    val accentTint: Color,
    val onClick: () -> Unit
)

@Composable
fun HomeDashboardScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    profile: FarmerProfile?,
    weatherState: UiState<DistrictWeatherReport>,
    notifications: List<NotificationItem>,
    farmPlots: List<FarmPlot> = emptyList(),
    farmActivities: List<FarmActivity> = emptyList(),
    mandiPrices: List<MandiPrice> = emptyList(),
    activeLocation: ActiveMarketLocation = ActiveMarketLocation(MarketLocationSource.ALL_INDIA),
    onToggleActivity: (String, Boolean) -> Unit = { _, _ -> },
    onOpenMandi: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenCrops: () -> Unit,
    onOpenMyFarm: () -> Unit,
    onOpenCalculators: () -> Unit,
    onOpenSchemes: () -> Unit,
    onOpenBuySell: () -> Unit,
    onOpenEquipment: () -> Unit,
    onOpenShops: () -> Unit,
    onOpenEducation: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val today = remember { todayIsoDate() }

    val upcomingActivities = remember(farmActivities) {
        FarmAdvisoryEngine.prioritizeUpcomingActivities(farmActivities).take(2)
    }

    val topMandiHighlights = remember(mandiPrices, activeLocation, farmPlots, profile?.cropPreferences) {
        if (mandiPrices.isEmpty()) emptyList()
        else {
            val ranked = MarketLocationMatcher.rankMandiPrices(mandiPrices, activeLocation)
            val interestKeywords = (farmPlots.map { it.cropName } + profile?.cropPreferences.orEmpty())
                .map { it.trim().lowercase() }
                .filter { it.length >= 2 }
            val boosted = if (interestKeywords.isNotEmpty()) {
                ranked.sortedBy { r ->
                    val cropMatch = interestKeywords.any { kw ->
                        r.cropNameEn.lowercase().contains(kw) || r.cropNameHi.lowercase().contains(kw)
                    }
                    if (cropMatch) 0 else 1
                }
            } else ranked
            boosted.take(5)
        }
    }

    val rows = remember(
        onOpenMandi, onOpenWeather, onOpenCrops, onOpenMyFarm, onOpenCalculators,
        onOpenSchemes, onOpenBuySell, onOpenEquipment, onOpenShops, onOpenEducation
    ) {
        listOf(
            DashboardFeatureCard("card_mandi", "आज का मंडी भाव", "Today's Mandi Prices", "भाव तुलना व खोज", "Compare & search rates", Icons.Default.CurrencyRupee, HarvestGoldContainer, DeepAmber, onOpenMandi),
            DashboardFeatureCard("card_weather", "मौसम व स्प्रे सलाह", "Weather & Spray", "स्प्रे समय + 7-दिन", "Spray timing + 7-day", Icons.Default.Cloud, SkyBlueContainer, SkyBlue, onOpenWeather),
            DashboardFeatureCard("card_crops", "फसल जानकारी", "Crop Information", "प्रमाणित ICAR गाइड", "Certified ICAR guides", Icons.Default.Eco, MintSurface, ForestGreen, onOpenCrops),
            DashboardFeatureCard("card_myfarm", "मेरा खेत", "My Farm", "खर्च, उपज व रिमाइंडर", "Plots, profit & reminders", Icons.Default.Agriculture, MintSurface, FieldGreen, onOpenMyFarm),
            DashboardFeatureCard("card_calculators", "कृषि कैलकुलेटर", "Farming Calculators", "सीधे खेत में सहेजें", "7 smart calculators", Icons.Default.Calculate, HarvestGoldContainer, HarvestGold, onOpenCalculators),
            DashboardFeatureCard("card_schemes", "सरकारी योजनाएं", "Government Schemes", "राज्य व श्रेणी फ़िल्टर", "State & eligibility guide", Icons.Default.AccountBalance, SkyBlueContainer, SkyBlue, onOpenSchemes),
            DashboardFeatureCard("card_buysell", "फसल खरीद-बिक्री", "Buy & Sell Crops", "नज़दीकी पहले • 1-से-1", "Nearby first • 1-to-1", Icons.Default.SwapHoriz, MintSurface, ForestGreen, onOpenBuySell),
            DashboardFeatureCard("card_equipment", "कृषि यंत्र किराया", "Equipment Rental", "ट्रैक्टर, थ्रेशर, रोटावेटर", "Machinery directory", Icons.Default.Build, HarvestGoldContainer, DeepAmber, onOpenEquipment),
            DashboardFeatureCard("card_shops", "कृषि दुकानें व केंद्र", "Agricultural Shops", "KVK, PMKSK, बीज केंद्र", "KVK, PMKSK & input hubs", Icons.Default.Storefront, SkyBlueContainer, SkyBlue, onOpenShops),
            DashboardFeatureCard("card_education", "किसान शिक्षा", "Farmer Education", "आधुनिक खेती के टिप्स", "Step-by-step practices", Icons.Default.School, MintSurface, FieldGreen, onOpenEducation)
        ).chunked(2)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Header Banner
        item(key = "hero_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_kisan_hero_banner_1796310050466),
                    contentDescription = "AlphaAgritech Dashboard Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ForestGreen.copy(alpha = 0.72f),
                                    ForestGreen.copy(alpha = 0.55f),
                                    ForestGreen.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "AlphaAgritech",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = tr(language, "किसानों को अवसरों से जोड़ना।", "Connecting Farmers to Opportunities."),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        LanguageToggleChip(currentLanguage = language, onToggle = onLanguageChange)
                    }

                    Column {
                        val greetName = profile?.farmerName?.ifBlank { null }
                            ?: tr(language, "किसान भाई", "Farmer")
                        Text(
                            text = tr(language, "नमस्ते, $greetName जी", "Namaste, $greetName"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        if (profile != null && profile.district.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = HarvestGoldContainer,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${profile.village}, ${profile.district}, ${profile.state}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Live Weather + Today's Spray Alert Strip
        item(key = "weather_strip") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onOpenWeather)
                    .testTag("home_weather_banner"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SkyBlueContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cloud,
                                    contentDescription = "Weather",
                                    tint = SkyBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            when (weatherState) {
                                is UiState.Success -> {
                                    val w = weatherState.data
                                    Column {
                                        Text(
                                            text = "${w.district} • ${w.temperatureC.toInt()}°C",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${WeatherClient.weatherConditionText(w.weatherCode, isEn)} • ${tr(language, "बारिश", "Rain")} ${w.rainProbabilityPct}% • ${tr(language, "हवा", "Wind")} ${w.windKmh.toInt()} km/h",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                is UiState.Loading -> {
                                    Text(
                                        text = tr(language, "लाइव मौसम लोड हो रहा है...", "Loading live weather..."),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                is UiState.Error -> {
                                    Column {
                                        Text(
                                            text = tr(language, "मौसम व स्प्रे सलाह देखें", "Check Weather & Spray Alert"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = tr(language, "जिला चुनने के लिए टैप करें", "Tap to choose district & retry"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = MintSurface) {
                            Text(
                                text = tr(language, "7-दिन", "7-Day"),
                                style = MaterialTheme.typography.labelMedium,
                                color = ForestGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Live Spray Timing Status Row right inside Home Weather Card
                    if (weatherState is UiState.Success) {
                        val advisory = FarmAdvisoryEngine.evaluateSprayAdvisory(weatherState.data)
                        val (bg, fg) = when (advisory.level) {
                            SpraySuitabilityLevel.IDEAL -> MintSurface to ForestGreen
                            SpraySuitabilityLevel.CAUTION -> HarvestGoldContainer to DeepAmber
                            SpraySuitabilityLevel.AVOID -> AlertRedContainer to AlertRed
                        }
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_spray_status_strip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${if (isEn) advisory.badgeEn else advisory.badgeHi}: ${if (isEn) advisory.bestWindowEn else advisory.bestWindowHi}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = fg,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Personalized My Farm & Crop Stage Reminders Snapshot
        item(key = "home_farm_snapshot") {
            HomeFarmSnapshotCard(
                language = language,
                todayIso = today,
                plots = farmPlots,
                upcomingActivities = upcomingActivities,
                onToggleActivity = onToggleActivity,
                onOpenMyFarm = onOpenMyFarm
            )
        }

        // 4. Nearby Mandi Rates Quick Ticker
        if (topMandiHighlights.isNotEmpty()) {
            item(key = "home_mandi_ticker") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(language, "आज के नज़दीकी मंडी भाव", "Nearby Mandi Snapshot"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            val locHint = activeLocation.displayLabel
                            if (locHint.isNotBlank()) {
                                Text(
                                    text = tr(language, "$locHint के अनुसार प्राथमिकता", "Prioritized for $locHint"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForestGreen
                                )
                            }
                        }
                        TextButton(onClick = onOpenMandi, modifier = Modifier.testTag("home_mandi_see_all")) {
                            Text(tr(language, "सभी भाव देखें", "See All"))
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(topMandiHighlights, key = { it.id }) { rate ->
                            Card(
                                modifier = Modifier
                                    .width(172.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenMandi),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (isEn) rate.cropNameEn else rate.cropNameHi,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "₹${rate.modalPrice.toInt()}/${tr(language, "क्विं", "Qtl")}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepAmber
                                    )
                                    Text(
                                        text = "${rate.district}, ${rate.state}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. All 10 Farmer Service Cards (2-column responsive grid)
        item(key = "services_header") {
            SectionHeader(
                title = tr(language, "किसान सेवाएं (सभी 10 मॉड्यूल)", "Farmer Services"),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        items(rows.size, key = { rowIndex -> rows[rowIndex].first().id }) { rowIndex ->
            val pair = rows[rowIndex]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { card ->
                    DashboardTile(
                        card = card,
                        isEn = isEn,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // 6. Recent Updates & Admin Notifications
        val recentNotifications = notifications.take(3)
        if (recentNotifications.isNotEmpty()) {
            item(key = "notifications_header") {
                SectionHeader(
                    title = tr(language, "ताज़ा सूचनाएं व कृषि सलाह", "Recent Updates & Notifications"),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(recentNotifications.size, key = { idx -> recentNotifications[idx].id }) { idx ->
                val item = recentNotifications[idx]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(HarvestGoldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = "Notification",
                                tint = DeepAmber,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) item.titleEn else item.titleHi,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (isEn) item.bodyEn else item.bodyHi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeFarmSnapshotCard(
    language: AppLanguage,
    todayIso: String,
    plots: List<FarmPlot>,
    upcomingActivities: List<FarmActivity>,
    onToggleActivity: (String, Boolean) -> Unit,
    onOpenMyFarm: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("home_farm_snapshot_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MintSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Agriculture, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = tr(language, "मेरे खेत व फसल रिमाइंडर", "My Farm & Stage Reminders"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (plots.isEmpty()) {
                                tr(language, "खेत जोड़ें और स्वचालित फसल चरण सलाह पाएं", "Add a plot to get automatic crop stage alerts")
                            } else {
                                val totalProfit = plots.sumOf { it.netProfit }
                                tr(
                                    language,
                                    "${plots.size} सक्रिय खेत • अनुमानित लाभ ${FarmingCalculatorEngine.formatInr(totalProfit)}",
                                    "${plots.size} active plots • Est. profit ${FarmingCalculatorEngine.formatInr(totalProfit)}"
                                )
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TextButton(onClick = onOpenMyFarm, modifier = Modifier.testTag("home_farm_open_btn")) {
                    Text(tr(language, "खोलें", "Open"))
                }
            }

            // Show current stage pill for the latest plot if available
            val latestPlot = plots.firstOrNull()
            if (latestPlot != null) {
                val stage = FarmAdvisoryEngine.describeCropStage(latestPlot, todayIso)
                if (stage != null) {
                    Surface(
                        color = MintSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${latestPlot.plotName} (${latestPlot.cropName}) • ${if (isEn) stage.stageTitleEn else stage.stageTitleHi}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${tr(language, "अगला कार्य", "Next")}: ${if (isEn) stage.nextMilestoneEn else stage.nextMilestoneHi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (upcomingActivities.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    upcomingActivities.forEach { act ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { onToggleActivity(act.id, !act.completed) },
                                    modifier = Modifier.testTag("home_toggle_act_${act.id}")
                                ) {
                                    Icon(
                                        imageVector = if (act.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = "Mark task done",
                                        tint = if (act.completed) FieldGreen else ForestGreen
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = act.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${act.plotName} • ${act.dateText}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                InfoBadge(
                                    text = act.activityType,
                                    containerColor = HarvestGoldContainer,
                                    contentColor = DeepAmber
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                        }
                    }
                }
            } else if (plots.isEmpty()) {
                Surface(
                    color = MintSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenMyFarm)
                ) {
                    Text(
                        text = tr(
                            language,
                            "+ अपना पहला खेत जोड़ें और बुवाई से कटाई तक ऑटो रिमाइंडर शुरू करें",
                            "+ Add your first crop plot to unlock auto stage reminders & profit tracking"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardTile(
    card: DashboardFeatureCard,
    isEn: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(126.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = card.onClick)
            .testTag(card.id),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(card.accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = card.icon,
                    contentDescription = if (isEn) card.titleEn else card.titleHi,
                    tint = card.accentTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = if (isEn) card.titleEn else card.titleHi,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isEn) card.subtitleEn else card.subtitleHi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
