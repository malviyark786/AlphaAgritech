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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warehouse
import coil.compose.AsyncImage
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
    onOpenEducation: () -> Unit,
    onOpenFarmServicesHub: () -> Unit = {},
    onOpenLabourConnect: () -> Unit = {},
    onOpenStorageFinder: () -> Unit = {},
    onOpenMachineryRental: () -> Unit = {}
) {
    val isEn = language == AppLanguage.EN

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
        onOpenMandi, onOpenWeather, onOpenCrops, onOpenCalculators,
        onOpenSchemes, onOpenShops, onOpenEducation
    ) {
        listOf(
            DashboardFeatureCard("card_mandi", "आज का मंडी भाव", "Today's Mandi Prices", "भाव तुलना व खोज", "Compare & search rates", Icons.Default.CurrencyRupee, HarvestGoldContainer, DeepAmber, onOpenMandi),
            DashboardFeatureCard("card_weather", "मौसम व स्प्रे सलाह", "Weather & Spray", "स्प्रे समय + 7-दिन", "Spray timing + 7-day", Icons.Default.Cloud, SkyBlueContainer, SkyBlue, onOpenWeather),
            DashboardFeatureCard("card_crops", "फसल जानकारी", "Crop Information", "प्रमाणित ICAR गाइड", "Certified ICAR guides", Icons.Default.Eco, MintSurface, ForestGreen, onOpenCrops),
            DashboardFeatureCard("card_calculators", "कृषि कैलकुलेटर", "Farming Calculators", "सीधे खेत में सहेजें", "7 smart calculators", Icons.Default.Calculate, HarvestGoldContainer, HarvestGold, onOpenCalculators),
            DashboardFeatureCard("card_schemes", "सरकारी योजनाएं", "Government Schemes", "राज्य व श्रेणी फ़िल्टर", "State & eligibility guide", Icons.Default.AccountBalance, SkyBlueContainer, SkyBlue, onOpenSchemes),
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

        // 3. Nearby Mandi Rates Quick Ticker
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

        // 4. Quick-Access Farmer Services (2-column responsive grid)
        item(key = "services_header") {
            SectionHeader(
                title = tr(language, "किसान सेवाएं", "Farmer Services"),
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
            }
        }

        // 5. Farm Services Section (Labour Connect, Storage Finder, Machinery Rental, Equipment Rental, Buy & Sell)
        item(key = "farm_services_home_section") {
            FarmServicesHomeSection(
                language = language,
                onViewAll = onOpenFarmServicesHub,
                onOpenLabour = onOpenLabourConnect,
                onOpenStorage = onOpenStorageFinder,
                onOpenMachinery = onOpenMachineryRental,
                onOpenEquipment = onOpenEquipment,
                onOpenBuySell = onOpenBuySell
            )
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

@Immutable
private data class FarmServiceHomeCardSpec(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val descHi: String,
    val descEn: String,
    val ctaHi: String,
    val ctaEn: String,
    val icon: ImageVector,
    val drawableRes: Int? = null,
    val accentBg: Color = MintSurface,
    val accentTint: Color = ForestGreen,
    val onClick: () -> Unit
)

@Composable
private fun FarmServicesHomeSection(
    language: AppLanguage,
    onViewAll: () -> Unit,
    onOpenLabour: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenMachinery: () -> Unit,
    onOpenEquipment: () -> Unit,
    onOpenBuySell: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val cards = remember(onOpenLabour, onOpenStorage, onOpenMachinery, onOpenEquipment, onOpenBuySell) {
        listOf(
            FarmServiceHomeCardSpec(
                id = "home_farm_service_labour",
                titleHi = "कृषि श्रमिक सेवा",
                titleEn = "Labour Connect",
                descHi = "खेत के काम के लिए अनुभवी श्रमिक खोजें या आवश्यकता पोस्ट करें।",
                descEn = "Find agricultural workers and connect with farm labour providers.",
                ctaHi = "श्रमिक खोजें →",
                ctaEn = "Find Workers →",
                icon = Icons.Default.Groups,
                drawableRes = R.drawable.img_service_labour_1798745938283,
                onClick = onOpenLabour
            ),
            FarmServiceHomeCardSpec(
                id = "home_farm_service_storage",
                titleHi = "भंडारण व कोल्ड स्टोरेज",
                titleEn = "Storage Finder",
                descHi = "नज़दीकी गोदाम और कोल्ड स्टोरेज सुविधाएं व शुल्क देखें।",
                descEn = "Find nearby warehouses and cold storage facilities.",
                ctaHi = "भंडारण देखें →",
                ctaEn = "Find Storage →",
                icon = Icons.Default.Warehouse,
                drawableRes = R.drawable.img_service_storage_1798745938833,
                onClick = onOpenStorage
            ),
            FarmServiceHomeCardSpec(
                id = "home_farm_service_machinery",
                titleHi = "कृषि मशीनरी किराया",
                titleEn = "Machinery Rental",
                descHi = "ट्रैक्टर, हार्वेस्टर, रोटावेटर व अन्य उपकरण किराए पर लें।",
                descEn = "Find and rent agricultural machinery near your farm.",
                ctaHi = "मशीनरी देखें →",
                ctaEn = "Explore Machinery →",
                icon = Icons.Default.Agriculture,
                drawableRes = R.drawable.img_service_machinery_1798745938696,
                onClick = onOpenMachinery
            ),
            FarmServiceHomeCardSpec(
                id = "home_farm_service_equipment",
                titleHi = "कृषि यंत्र किराया",
                titleEn = "Equipment Rental",
                descHi = "स्थानीय किसानों से ट्रैक्टर, थ्रेशर व उपकरण सीधे किराए पर लें।",
                descEn = "Rent local farm tools and equipment directly via 1-to-1 chat.",
                ctaHi = "यंत्र किराया →",
                ctaEn = "Browse Rentals →",
                icon = Icons.Default.Build,
                drawableRes = null,
                accentBg = HarvestGoldContainer,
                accentTint = DeepAmber,
                onClick = onOpenEquipment
            ),
            FarmServiceHomeCardSpec(
                id = "home_farm_service_buysell",
                titleHi = "फसल खरीद-बिक्री",
                titleEn = "Buy & Sell Crops",
                descHi = "नज़दीकी किसानों और खरीदारों से सीधे 1-से-1 चैट में फसल खरीदें या बेचें।",
                descEn = "Buy or sell crops directly with nearby farmers via 1-to-1 chat.",
                ctaHi = "खरीद-बिक्री देखें →",
                ctaEn = "Trade Crops →",
                icon = Icons.Default.SwapHoriz,
                drawableRes = null,
                accentBg = MintSurface,
                accentTint = ForestGreen,
                onClick = onOpenBuySell
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("home_farm_services_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr(language, "कृषि सेवाएं", "Farm Services"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = ForestGreen
                )
                Text(
                    text = tr(
                        language,
                        "अपनी खेती की गतिविधियों के लिए आवश्यक सेवाएं खोजें।",
                        "Find the services you need for your farming activities."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = onViewAll,
                modifier = Modifier.testTag("home_farm_services_view_all_btn")
            ) {
                Text(
                    text = tr(language, "सभी देखें", "View All"),
                    fontWeight = FontWeight.Bold,
                    color = FieldGreen
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = tr(language, "सभी सेवाएं देखें", "View all farm services"),
                    tint = FieldGreen,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 560.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        cards.take(3).forEach { spec ->
                            FarmServiceHomeCard(
                                spec = spec,
                                isEn = isEn,
                                compactHorizontal = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        cards.drop(3).forEach { spec ->
                            FarmServiceHomeCard(
                                spec = spec,
                                isEn = isEn,
                                compactHorizontal = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FarmServiceHomeCard(
                            spec = cards[0],
                            isEn = isEn,
                            compactHorizontal = false,
                            modifier = Modifier.weight(1f)
                        )
                        FarmServiceHomeCard(
                            spec = cards[1],
                            isEn = isEn,
                            compactHorizontal = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FarmServiceHomeCard(
                            spec = cards[2],
                            isEn = isEn,
                            compactHorizontal = false,
                            modifier = Modifier.weight(1f)
                        )
                        FarmServiceHomeCard(
                            spec = cards[3],
                            isEn = isEn,
                            compactHorizontal = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    FarmServiceHomeCard(
                        spec = cards[4],
                        isEn = isEn,
                        compactHorizontal = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun FarmServiceHomeCard(
    spec: FarmServiceHomeCardSpec,
    isEn: Boolean,
    compactHorizontal: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = spec.onClick)
            .testTag(spec.id),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, FieldGreen.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        if (compactHorizontal) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FarmServiceCardMedia(
                    spec = spec,
                    isEn = isEn,
                    modifier = Modifier
                        .size(width = 112.dp, height = 88.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    badgeSize = 28.dp,
                    iconSize = 16.dp
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isEn) spec.titleEn else spec.titleHi,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isEn) spec.descEn else spec.descHi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        color = MintSurface,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = if (isEn) spec.ctaEn else spec.ctaHi,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                FarmServiceCardMedia(
                    spec = spec,
                    isEn = isEn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                    badgeSize = 32.dp,
                    iconSize = 18.dp
                )
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isEn) spec.titleEn else spec.titleHi,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isEn) spec.descEn else spec.descHi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FarmServiceCardMedia(
    spec: FarmServiceHomeCardSpec,
    isEn: Boolean,
    modifier: Modifier,
    badgeSize: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp
) {
    Box(modifier = modifier) {
        if (spec.drawableRes != null) {
            AsyncImage(
                model = spec.drawableRes,
                contentDescription = if (isEn) spec.titleEn else spec.titleHi,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.94f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(iconSize)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                spec.accentBg,
                                spec.accentTint.copy(alpha = 0.22f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = spec.icon,
                        contentDescription = if (isEn) spec.titleEn else spec.titleHi,
                        tint = spec.accentTint,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

