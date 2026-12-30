package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AgriDirectoryData
import com.example.data.model.AgriShopDirectoryItem
import com.example.data.model.FarmActivity
import com.example.data.model.FarmerEducationGuide
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.safeLaunchIntent
import com.example.ui.components.todayIsoDate
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer

fun LazyListScope.agriShopsDirectoryItems(
    language: AppLanguage,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    val q = query.trim()
    val filtered = AgriDirectoryData.panIndiaAgriShops.filter { shop ->
        val matchesCat = selectedCategory == "ALL" || shop.categoryKey == selectedCategory
        val matchesQ = q.isEmpty() ||
            shop.nameEn.contains(q, ignoreCase = true) ||
            shop.nameHi.contains(q, ignoreCase = true) ||
            shop.categoryEn.contains(q, ignoreCase = true) ||
            shop.categoryHi.contains(q, ignoreCase = true) ||
            shop.servicesEn.contains(q, ignoreCase = true) ||
            shop.servicesHi.contains(q, ignoreCase = true) ||
            shop.regionCoverage.contains(q, ignoreCase = true)
        matchesCat && matchesQ
    }

    item(key = "shops_search_controls") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(tr(language, "KVK, PMKSK, बीज, मिट्टी जांच, गोदाम खोजें...", "Search KVK, PMKSK, seeds, soil lab, CHC..."))
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search agri shops") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("agri_shops_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AgriDirectoryData.agriShopCategories, key = { it.first }) { (key, hi, en) ->
                    FilterChip(
                        selected = selectedCategory == key,
                        onClick = { onCategoryChange(key) },
                        label = { Text(if (isEn) en else hi) }
                    )
                }
            }
        }
    }

    if (filtered.isEmpty()) {
        item(key = "shops_empty") {
            EmptyStateCard(
                icon = Icons.Default.Storefront,
                title = tr(language, "कोई कृषि केंद्र नहीं मिला", "No matching agri center found"),
                subtitle = tr(language, "कृपया दूसरा खोज शब्द या श्रेणी चुनें", "Try clearing your search or selecting All Centers")
            )
        }
    } else {
        items(filtered, key = { it.id }) { shop ->
            AgriShopDirectoryCard(language = language, shop = shop)
        }
    }
}

@Composable
private fun AgriShopDirectoryCard(
    language: AppLanguage,
    shop: AgriShopDirectoryItem
) {
    val isEn = language == AppLanguage.EN
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("agri_shop_card_${shop.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Storefront, contentDescription = null, tint = FieldGreen, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEn) shop.nameEn else shop.nameHi,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoBadge(if (isEn) shop.categoryEn else shop.categoryHi, MintSurface, ForestGreen)
            }
            Text(if (isEn) shop.servicesEn else shop.servicesHi, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = shop.regionCoverage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!shop.officialUrl.isNullOrBlank() || !shop.helpline.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!shop.helpline.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${shop.helpline}"))
                                safeLaunchIntent(context, intent)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(language, "कॉल करें (${shop.helpline})", "Call ${shop.helpline}"))
                        }
                    }
                    if (!shop.officialUrl.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(shop.officialUrl))
                                safeLaunchIntent(context, intent)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(language, "आधिकारिक पोर्टल", "Official Portal"))
                        }
                    }
                }
            }
        }
    }
}

fun LazyListScope.farmerEducationDirectoryItems(
    language: AppLanguage,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedTag: String,
    onTagChange: (String) -> Unit,
    onSaveTipReminder: (FarmActivity, () -> Unit) -> Unit
) {
    val isEn = language == AppLanguage.EN
    val q = query.trim()
    val filtered = AgriDirectoryData.panIndiaEducationGuides.filter { tip ->
        val matchesTag = selectedTag == "ALL" || tip.tag == selectedTag
        val matchesQ = q.isEmpty() ||
            tip.titleEn.contains(q, ignoreCase = true) ||
            tip.titleHi.contains(q, ignoreCase = true) ||
            tip.summaryEn.contains(q, ignoreCase = true) ||
            tip.summaryHi.contains(q, ignoreCase = true) ||
            tip.tag.contains(q, ignoreCase = true)
        matchesTag && matchesQ
    }

    item(key = "edu_search_controls") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(tr(language, "मिट्टी जांच, स्प्रे, बीजोपचार, ड्रिप खोजें...", "Search soil test, spray safety, seed treatment, drip..."))
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search farmer education") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("education_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AgriDirectoryData.educationTags, key = { it.first }) { (key, hi, en) ->
                    FilterChip(
                        selected = selectedTag == key,
                        onClick = { onTagChange(key) },
                        label = { Text(if (isEn) en else hi) }
                    )
                }
            }
        }
    }

    if (filtered.isEmpty()) {
        item(key = "edu_empty") {
            EmptyStateCard(
                icon = Icons.Default.School,
                title = tr(language, "कोई शिक्षा गाइड नहीं मिली", "No matching education guide"),
                subtitle = tr(language, "सभी विषय देखने के लिए फ़िल्टर साफ करें", "Clear filters to browse all modern farming guides")
            )
        }
    } else {
        items(filtered, key = { it.id }) { guide ->
            FarmerEducationGuideCard(
                language = language,
                guide = guide,
                onSaveTipReminder = onSaveTipReminder
            )
        }
    }
}

@Composable
private fun FarmerEducationGuideCard(
    language: AppLanguage,
    guide: FarmerEducationGuide,
    onSaveTipReminder: (FarmActivity, () -> Unit) -> Unit
) {
    val isEn = language == AppLanguage.EN
    val today = remember { todayIsoDate() }
    var expanded by remember(guide.id) { mutableStateOf(false) }
    var savedReminder by remember(guide.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded }
            .testTag("edu_guide_card_${guide.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.School, contentDescription = null, tint = FieldGreen, modifier = Modifier.size(18.dp))
                    InfoBadge(guide.tag, HarvestGoldContainer, DeepAmber)
                    InfoBadge(if (isEn) guide.impactBadgeEn else guide.impactBadgeHi, MintSurface, ForestGreen)
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse steps" else "Expand steps",
                    tint = ForestGreen
                )
            }
            Text(
                text = if (isEn) guide.titleEn else guide.titleHi,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
            Text(
                text = if (isEn) guide.summaryEn else guide.summaryHi,
                style = MaterialTheme.typography.bodyMedium
            )

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(color = SkyBlueContainer.copy(alpha = 0.55f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = tr(language, "अपनाने के आसान चरण", "Step-by-Step Action Guide"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = SkyBlue
                            )
                            val steps = if (isEn) guide.stepsEn else guide.stepsHi
                            steps.forEachIndexed { idx, step ->
                                Text(
                                    text = "${idx + 1}. $step",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            onSaveTipReminder(
                                FarmActivity(
                                    plotId = "general",
                                    plotName = tr(language, "किसान शिक्षा", "Best Practice"),
                                    activityType = "OTHER",
                                    title = (if (isEn) guide.titleEn else guide.titleHi).take(120),
                                    dateText = today,
                                    quantityOrDetail = if (isEn) guide.impactBadgeEn else guide.impactBadgeHi,
                                    notes = (if (isEn) guide.summaryEn else guide.summaryHi).take(350),
                                    completed = false
                                )
                            ) { savedReminder = true }
                        },
                        enabled = !savedReminder,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (savedReminder) tr(language, "कैलेंडर में सहेजा गया", "Saved to My Farm Calendar")
                            else tr(language, "इस तकनीक का रिमाइंडर जोड़ें", "Add Practice Reminder to My Farm")
                        )
                    }
                }
            }
        }
    }
}
