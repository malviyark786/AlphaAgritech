package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MandiPrice
import com.example.data.model.UiState
import com.example.domain.ActiveMarketLocation
import com.example.domain.MarketLocationMatcher
import com.example.domain.MarketLocationSource
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.KisanTopBar
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface

@Composable
fun MandiPriceScreen(
    language: AppLanguage,
    pricesState: UiState<List<MandiPrice>>,
    activeLocation: ActiveMarketLocation = ActiveMarketLocation(MarketLocationSource.ALL_INDIA),
    onBack: (() -> Unit)? = null
) {
    val isEn = language == AppLanguage.EN
    var searchQuery by remember { mutableStateOf("") }
    var selectedState by remember { mutableStateOf<String?>(null) }
    var selectedCrop by remember { mutableStateOf<String?>(null) }
    var compareMode by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "अखिल भारतीय मंडी भाव", "All-India Mandi Prices"),
                subtitle = if (activeLocation.hasSpecificLocation) {
                    tr(language, "नज़दीकी पहले: ${activeLocation.displayLabel} • ₹/क्विंटल", "Nearby first: ${activeLocation.displayLabel} • ₹/Qtl")
                } else {
                    tr(language, "अखिल भारतीय बाज़ार • ₹ प्रति क्विंटल", "All India Markets • ₹ per Quintal")
                },
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Honest Data Source Notice (Never pretend demo data is live)
            Surface(
                color = HarvestGoldContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = DeepAmber, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(
                            language,
                            "नोट: लाइव Agmarknet/eNAM सरकारी API जुड़ने तक नीचे संदर्भ/डेमो मंडी भाव दिखाए जा रहे हैं। लाइव भाव हेतु अधिकृत API कुंजी एडमिन पैनल से जोड़ें।",
                            "Note: Showing clearly labeled demonstration/reference mandi rates until an authorized Agmarknet/eNAM live feed is connected via Admin Settings."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = DeepAmber
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(tr(language, "राज्य, जिला, मंडी या फसल खोजें...", "Search state, district, mandi, or crop...")) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search mandi") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("mandi_search_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            when (pricesState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    EmptyStateCard(
                        icon = Icons.Default.CurrencyRupee,
                        title = tr(language, "मंडी डेटा उपलब्ध नहीं", "Mandi data unavailable"),
                        subtitle = pricesState.message,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                is UiState.Success -> {
                    val allPrices = pricesState.data
                    val states = remember(allPrices) { allPrices.map { it.state }.distinct().sorted() }
                    val crops = remember(allPrices) { allPrices.map { it.cropNameEn }.distinct().sorted() }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = compareMode,
                                onClick = { compareMode = !compareMode },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(tr(language, "भाव तुलना मोड", "Compare Markets")) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedState == null,
                                onClick = { selectedState = null },
                                label = { Text(tr(language, "सभी राज्य", "All States")) }
                            )
                        }
                        items(states, key = { it }) { st ->
                            FilterChip(
                                selected = selectedState == st,
                                onClick = { selectedState = if (selectedState == st) null else st },
                                label = { Text(st) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCrop == null,
                                onClick = { selectedCrop = null },
                                label = { Text(tr(language, "सभी फसलें", "All Crops")) }
                            )
                        }
                        items(crops, key = { it }) { cr ->
                            FilterChip(
                                selected = selectedCrop == cr,
                                onClick = { selectedCrop = if (selectedCrop == cr) null else cr },
                                label = { Text(cr) }
                            )
                        }
                    }

                    val filtered = remember(allPrices, selectedState, selectedCrop, searchQuery, compareMode, activeLocation) {
                        val q = searchQuery.trim().lowercase()
                        val list = allPrices.filter { p ->
                            val stMatch = selectedState == null || p.state == selectedState
                            val crMatch = selectedCrop == null || p.cropNameEn == selectedCrop
                            val qMatch = q.isEmpty() ||
                                p.state.lowercase().contains(q) ||
                                p.district.lowercase().contains(q) ||
                                p.mandiName.lowercase().contains(q) ||
                                p.cropNameEn.lowercase().contains(q) ||
                                p.cropNameHi.lowercase().contains(q)
                            stMatch && crMatch && qMatch
                        }
                        if (compareMode) {
                            list.sortedByDescending { it.modalPrice }
                        } else {
                            MarketLocationMatcher.rankMandiPrices(list, activeLocation)
                        }
                    }

                    if (filtered.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Default.CurrencyRupee,
                            title = tr(language, "कोई मंडी रिकॉर्ड नहीं मिला", "No mandi rates found"),
                            subtitle = tr(language, "कृपया फ़िल्टर बदलकर पुनः प्रयास करें", "Try adjusting state, crop, or search filter"),
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (compareMode && filtered.size >= 2) {
                                val top = filtered.first()
                                item {
                                    Surface(
                                        color = MintSurface,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = tr(
                                                language,
                                                "सर्वोच्च मॉडल भाव: ${top.cropNameHi} — ₹${top.modalPrice.toInt()}/क्विंटल (${top.mandiName}, ${top.district})",
                                                "Highest Modal Price: ${top.cropNameEn} — ₹${top.modalPrice.toInt()}/qtl at ${top.mandiName}, ${top.district}"
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ForestGreen,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }

                            items(filtered, key = { it.id }) { item ->
                                MandiPriceCard(price = item, language = language, isEn = isEn)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MandiPriceCard(price: MandiPrice, language: AppLanguage, isEn: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEn) price.cropNameEn else "${price.cropNameHi} (${price.cropNameEn})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = FieldGreen, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${price.mandiName}, ${price.district}, ${price.state}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (price.demoData) {
                    InfoBadge(
                        text = tr(language, "डेमो डेटा", "DEMO DATA"),
                        containerColor = HarvestGoldContainer,
                        contentColor = DeepAmber
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PricePill(tr(language, "न्यूनतम", "Min"), "₹${price.minPrice.toInt()}", false)
                PricePill(tr(language, "मॉडल भाव", "Modal"), "₹${price.modalPrice.toInt()}", true)
                PricePill(tr(language, "अधिकतम", "Max"), "₹${price.maxPrice.toInt()}", false)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(language, "आवक: ${price.arrivalQtyQtl.toInt()} क्विंटल", "Arrival: ${price.arrivalQtyQtl.toInt()} qtl"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${tr(language, "दिनांक", "Date")}: ${price.marketDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${tr(language, "स्रोत", "Source")}: ${price.dataSource}",
                style = MaterialTheme.typography.labelSmall,
                color = ForestGreen
            )
        }
    }
}

@Composable
private fun PricePill(label: String, value: String, highlight: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (highlight) MintSurface else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlight) ForestGreen else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
