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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.model.CropGuide
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.KisanTopBar
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface

private data class CropGuideSectionItem(
    val number: Int,
    val stageGroup: Int, // 1 = Before Sowing, 2 = Field Care, 3 = Harvest & Economics
    val icon: ImageVector,
    val heading: String,
    val body: String
)

@Composable
internal fun CropGuideDetailScreen(
    language: AppLanguage,
    guide: CropGuide,
    categoryName: String,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onBack: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    var selectedStageTab by remember(guide.id) { mutableIntStateOf(0) } // 0 = All, 1 = Pre-Sowing, 2 = Care, 3 = Harvest

    val sections = remember(guide, language) {
        listOf(
            CropGuideSectionItem(
                1, 1, Icons.Default.Eco,
                tr(language, "फसल परिचय व प्रमाणित किस्में", "Overview & Certified Varieties"),
                if (isEn) guide.introductionEn else guide.introductionHi
            ),
            CropGuideSectionItem(
                2, 1, Icons.Default.WbSunny,
                tr(language, "उपयुक्त जलवायु व तापमान", "Climate & Temperature"),
                if (isEn) guide.climateEn else guide.climateHi
            ),
            CropGuideSectionItem(
                3, 1, Icons.Default.Grass,
                tr(language, "मिट्टी व आदर्श pH", "Soil & Ideal pH"),
                if (isEn) guide.soilEn else guide.soilHi
            ),
            CropGuideSectionItem(
                4, 1, Icons.Default.CalendarMonth,
                tr(language, "बुवाई / रोपाई का सही समय", "Certified Sowing Window"),
                if (isEn) guide.sowingSeasonEn else guide.sowingSeasonHi
            ),
            CropGuideSectionItem(
                5, 1, Icons.Default.Spa,
                tr(language, "बीज दर व बीजोपचार", "Seed Rate & Seed Treatment"),
                if (isEn) guide.seedRequirementEn else guide.seedRequirementHi
            ),
            CropGuideSectionItem(
                6, 2, Icons.Default.LocalFlorist,
                tr(language, "खेत तैयारी, दूरी व खरपतवार", "Land Prep, Spacing & Weed Control"),
                if (isEn) guide.cultivationEn else guide.cultivationHi
            ),
            CropGuideSectionItem(
                7, 2, Icons.Default.Science,
                tr(language, "खाद व उर्वरक प्रबंधन (ICAR)", "Fertilizer Schedule (ICAR)"),
                if (isEn) guide.fertilizerEn else guide.fertilizerHi
            ),
            CropGuideSectionItem(
                8, 2, Icons.Default.WaterDrop,
                tr(language, "सिंचाई व मुख्य अवस्थाएं", "Irrigation & Critical Stages"),
                if (isEn) guide.irrigationEn else guide.irrigationHi
            ),
            CropGuideSectionItem(
                9, 2, Icons.Default.BugReport,
                tr(language, "कीट व रोग नियंत्रण (IPM)", "Pest & Disease Control (IPM)"),
                if (isEn) guide.pestDiseaseEn else guide.pestDiseaseHi
            ),
            CropGuideSectionItem(
                10, 3, Icons.Default.Thermostat,
                tr(language, "कटाई के लक्षण व सही समय", "Harvest Maturity & Method"),
                if (isEn) guide.harvestingEn else guide.harvestingHi
            ),
            CropGuideSectionItem(
                11, 3, Icons.Default.Inventory2,
                tr(language, "सुखाना व सुरक्षित भंडारण", "Drying & Safe Storage"),
                if (isEn) guide.storageEn else guide.storageHi
            ),
            CropGuideSectionItem(
                12, 3, Icons.Default.CurrencyRupee,
                tr(language, "अनुमानित लागत, उपज व स्रोत", "Cost, Expected Yield & Source"),
                if (isEn) guide.estimatedExpenseEn else guide.estimatedExpenseHi
            )
        )
    }

    val visibleSections = remember(sections, selectedStageTab) {
        if (selectedStageTab == 0) sections else sections.filter { it.stageGroup == selectedStageTab }
    }

    val certifiedSource = remember(guide, isEn) {
        extractLineValue(
            text = if (isEn) guide.introductionEn else guide.introductionHi,
            keywords = listOf("Certified Source", "प्रमाणित स्रोत", "Ref", "संदर्भ")
        ) ?: if (isEn) "ICAR & State Agricultural Universities" else "ICAR व राज्य कृषि विश्वविद्यालय"
    }

    val quickSeason = remember(guide, isEn) {
        firstCleanLine(if (isEn) guide.sowingSeasonEn else guide.sowingSeasonHi)
    }
    val quickSeed = remember(guide, isEn) {
        firstCleanLine(if (isEn) guide.seedRequirementEn else guide.seedRequirementHi)
    }
    val quickSoilPh = remember(guide, isEn) {
        extractLineValue(
            text = if (isEn) guide.soilEn else guide.soilHi,
            keywords = listOf("Ideal Soil pH", "आदर्श pH", "pH")
        ) ?: firstCleanLine(if (isEn) guide.soilEn else guide.soilHi)
    }
    val quickYield = remember(guide, isEn) {
        extractLineValue(
            text = if (isEn) guide.estimatedExpenseEn else guide.estimatedExpenseHi,
            keywords = listOf("ICAR Expected Yield", "Expected Yield", "अनुमानित उपज")
        ) ?: firstCleanLine(if (isEn) guide.estimatedExpenseEn else guide.estimatedExpenseHi)
    }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = if (isEn) guide.cropNameEn else guide.cropNameHi,
                subtitle = "$categoryName • ${tr(language, "प्रमाणित गाइड", "Certified Guide")}",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("detail_bookmark_guide")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = tr(language, "ऑफ़लाइन सहेजें", "Save Offline")
                        )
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Certified Hero Header Card
            item(key = "certified_hero") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("crop_certified_hero")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(ForestGreen, FieldGreen)))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = tr(language, "ICAR / कृषि विवि प्रमाणित", "ICAR / SAU Certified"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = HarvestGoldContainer
                            ) {
                                Text(
                                    text = categoryName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = if (isEn) "${guide.cropNameEn} (${guide.cropNameHi})" else "${guide.cropNameHi} (${guide.cropNameEn})",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            text = "${tr(language, "प्रमाणित स्रोत:", "Certified Source:")} $certifiedSource",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            // 2. Quick 2x2 At-a-Glance Fact Grid (Simple Summary)
            item(key = "quick_facts") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr(language, "एक नज़र में मुख्य जानकारी", "Key Certified Facts at a Glance"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickFactTile(
                            icon = Icons.Default.CalendarMonth,
                            label = tr(language, "बुवाई समय", "Sowing Window"),
                            value = quickSeason,
                            modifier = Modifier.weight(1f)
                        )
                        QuickFactTile(
                            icon = Icons.Default.Spa,
                            label = tr(language, "बीज दर", "Seed Rate"),
                            value = quickSeed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickFactTile(
                            icon = Icons.Default.Grass,
                            label = tr(language, "मिट्टी pH", "Soil pH"),
                            value = quickSoilPh,
                            modifier = Modifier.weight(1f)
                        )
                        QuickFactTile(
                            icon = Icons.Default.CurrencyRupee,
                            label = tr(language, "अनुमानित उपज", "Expected Yield"),
                            value = quickYield,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Stage Filter Tabs (Makes 12 detailed sections simple to navigate)
            item(key = "stage_tabs") {
                val tabs = listOf(
                    0 to tr(language, "सभी 12 चरण", "All 12 Steps"),
                    1 to tr(language, "1. बुवाई से पहले", "1. Pre-Sowing"),
                    2 to tr(language, "2. फसल देखभाल", "2. Field Care"),
                    3 to tr(language, "3. कटाई व लागत", "3. Harvest & Cost")
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("crop_stage_filter_row")
                ) {
                    items(tabs, key = { it.first }) { (tabId, label) ->
                        FilterChip(
                            selected = selectedStageTab == tabId,
                            onClick = { selectedStageTab = tabId },
                            label = { Text(label) }
                        )
                    }
                }
            }

            // 4. Detailed Bullet Section Cards
            items(visibleSections, key = { it.number }) { section ->
                CropSectionCard(
                    number = section.number,
                    icon = section.icon,
                    heading = section.heading,
                    body = section.body.ifBlank { "—" }
                )
            }

            // 5. Certified Advisory & Offline Footer
            item(key = "certified_footer") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MintSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.OfflinePin,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tr(
                                language,
                                "यह जानकारी ICAR संस्थानों व राज्य कृषि विश्वविद्यालयों की प्रमाणित पैकेज ऑफ प्रैक्टिसेज पर आधारित है और ऑफ़लाइन उपलब्ध है। स्थानीय मिट्टी के अनुसार सटीक खाद व दवा मात्रा हेतु मृदा स्वास्थ्य कार्ड व नजदीकी कृषि विज्ञान केंद्र (KVK) से परामर्श लें।",
                                "Based on certified ICAR institute & State Agricultural University Packages of Practices, cached offline. For exact local dosage adjustments, follow your Soil Health Card and nearest Krishi Vigyan Kendra (KVK)."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = ForestGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickFactTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = null, tint = FieldGreen, modifier = Modifier.size(16.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value.ifBlank { "—" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CropSectionCard(
    number: Int,
    icon: ImageVector,
    heading: String,
    body: String
) {
    val lines = remember(body) {
        body.split('\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MintSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = number.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(icon, contentDescription = null, tint = FieldGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                lines.forEach { rawLine ->
                    val isSubBullet = rawLine.startsWith("-")
                    val cleaned = rawLine.removePrefix("•").removePrefix("-").trim()
                    val colonIndex = cleaned.indexOf(':')
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = if (isSubBullet) 12.dp else 0.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp, end = 8.dp)
                                .size(if (isSubBullet) 5.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (isSubBullet) FieldGreen.copy(alpha = 0.6f) else FieldGreen)
                        )
                        val styledText = buildAnnotatedString {
                            if (colonIndex in 2..42) {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = ForestGreen)) {
                                    append(cleaned.substring(0, colonIndex + 1))
                                }
                                append(cleaned.substring(colonIndex + 1))
                            } else {
                                append(cleaned)
                            }
                        }
                        Text(
                            text = styledText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

internal fun firstCleanLine(text: String): String {
    val line = text.lineSequence()
        .map { it.trim().removePrefix("•").removePrefix("-").trim() }
        .firstOrNull { it.isNotEmpty() }
        ?: return "—"
    return line
}

internal fun extractLineValue(text: String, keywords: List<String>): String? {
    val match = text.lineSequence()
        .map { it.trim().removePrefix("•").removePrefix("-").trim() }
        .firstOrNull { line -> keywords.any { kw -> line.contains(kw, ignoreCase = true) } }
        ?: return null
    val colonIdx = match.indexOf(':')
    return if (colonIdx in 1..45 && colonIdx + 1 < match.length) {
        match.substring(colonIdx + 1).trim()
    } else {
        match
    }
}
