package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CropCategory
import com.example.data.model.CropGuide
import com.example.data.model.SavedArticle
import com.example.data.model.UiState
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.KisanTopBar
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface

private enum class CropSeasonFilter(val hi: String, val en: String) {
    ALL("सभी मौसम", "All Seasons"),
    KHARIF("खरीफ", "Kharif"),
    RABI("रबी", "Rabi"),
    MULTI("वार्षिक / बहु-मौसम", "Year-Round")
}

@Composable
fun CropInfoScreen(
    language: AppLanguage,
    categories: List<CropCategory>,
    guidesState: UiState<List<CropGuide>>,
    savedArticles: List<SavedArticle>,
    onToggleSave: (CropGuide, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var selectedSeason by remember { mutableStateOf(CropSeasonFilter.ALL) }
    var showSavedOnly by remember { mutableStateOf(false) }
    var selectedGuide by remember { mutableStateOf<CropGuide?>(null) }

    val savedIds = remember(savedArticles) { savedArticles.map { it.guideId }.toSet() }
    val categoryMap = remember(categories) { categories.associateBy { it.id } }

    if (selectedGuide != null) {
        BackHandler { selectedGuide = null }
        CropGuideDetailScreen(
            language = language,
            guide = selectedGuide!!,
            categoryName = categoryMap[selectedGuide!!.categoryId]
                ?.let { if (isEn) it.nameEn else it.nameHi } ?: selectedGuide!!.categoryId,
            isSaved = selectedGuide!!.id in savedIds,
            onToggleSave = { onToggleSave(selectedGuide!!, selectedGuide!!.id in savedIds) },
            onBack = { selectedGuide = null }
        )
        return
    }

    BackHandler(onBack = onBack)

    val totalCount = (guidesState as? UiState.Success)?.data?.size ?: 0

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "फसल जानकारी", "Crop Information"),
                subtitle = tr(
                    language,
                    "ICAR प्रमाणित गाइड ($totalCount फसलें) • ऑफ़लाइन उपलब्ध",
                    "ICAR Certified Guides ($totalCount crops) • Offline ready"
                ),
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
            // Certified Information Trust Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MintSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("crop_certified_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = tr(
                            language,
                            "केवल ICAR व राज्य कृषि विश्वविद्यालयों के प्रमाणित बीज दर, खाद, सिंचाई व किस्म विवरण।",
                            "Certified ICAR & Agricultural University crop details: varieties, seed rate, NPK, IPM & yield."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = ForestGreen
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        tr(
                            language,
                            "फसल या किस्म खोजें (गेहूं, कपास, HD-2967...)",
                            "Search crop or variety (Wheat, Cotton, Arka...)"
                        )
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search crops") },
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
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("crop_search_input")
            )

            // Category Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null && !showSavedOnly,
                        onClick = {
                            selectedCategoryId = null
                            showSavedOnly = false
                        },
                        label = { Text(tr(language, "सभी फसलें", "All Crops")) }
                    )
                }
                item {
                    FilterChip(
                        selected = showSavedOnly,
                        onClick = { showSavedOnly = !showSavedOnly },
                        leadingIcon = {
                            Icon(Icons.Default.OfflinePin, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(tr(language, "सहेजे गए (${savedIds.size})", "Saved (${savedIds.size})")) }
                    )
                }
                items(categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = {
                            selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id
                            showSavedOnly = false
                        },
                        label = { Text(if (isEn) cat.nameEn else cat.nameHi) }
                    )
                }
            }

            // Season Quick Filter Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CropSeasonFilter.entries, key = { it.name }) { season ->
                    FilterChip(
                        selected = selectedSeason == season,
                        onClick = { selectedSeason = season },
                        label = { Text(if (isEn) season.en else season.hi) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            when (guidesState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    EmptyStateCard(
                        icon = Icons.Default.Eco,
                        title = tr(language, "डेटा लोड करने में त्रुटि", "Error loading crop guides"),
                        subtitle = guidesState.message,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                is UiState.Success -> {
                    val filtered = remember(
                        guidesState.data,
                        selectedCategoryId,
                        selectedSeason,
                        showSavedOnly,
                        searchQuery,
                        savedIds
                    ) {
                        val q = searchQuery.trim().lowercase()
                        guidesState.data.filter { guide ->
                            val matchesCat = selectedCategoryId == null || guide.categoryId == selectedCategoryId
                            val matchesSaved = !showSavedOnly || guide.id in savedIds
                            val matchesSeason = matchesSeasonFilter(guide, selectedSeason)
                            val matchesQuery = q.isEmpty() ||
                                guide.cropNameEn.lowercase().contains(q) ||
                                guide.cropNameHi.lowercase().contains(q) ||
                                guide.introductionEn.lowercase().contains(q) ||
                                guide.introductionHi.lowercase().contains(q) ||
                                guide.sowingSeasonEn.lowercase().contains(q)
                            matchesCat && matchesSaved && matchesSeason && matchesQuery
                        }
                    }

                    if (filtered.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Default.Eco,
                            title = tr(language, "कोई फसल गाइड नहीं मिला", "No crop guides found"),
                            subtitle = tr(language, "कृपया खोज शब्द, मौसम या श्रेणी बदलें", "Try changing your search, season, or category filter"),
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { guide ->
                                val isSaved = guide.id in savedIds
                                val catName = categoryMap[guide.categoryId]
                                    ?.let { if (isEn) it.nameEn else it.nameHi } ?: guide.categoryId
                                CropDirectoryCard(
                                    language = language,
                                    guide = guide,
                                    categoryName = catName,
                                    isSaved = isSaved,
                                    onOpen = { selectedGuide = guide },
                                    onToggleSave = { onToggleSave(guide, isSaved) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CropDirectoryCard(
    language: AppLanguage,
    guide: CropGuide,
    categoryName: String,
    isSaved: Boolean,
    onOpen: () -> Unit,
    onToggleSave: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val varietySummary = remember(guide, isEn) {
        extractLineValue(
            text = if (isEn) guide.introductionEn else guide.introductionHi,
            keywords = listOf("Certified Varieties", "Certified Types", "प्रमाणित किस्में")
        ) ?: firstCleanLine(if (isEn) guide.introductionEn else guide.introductionHi)
    }
    val durationOrSeason = remember(guide, isEn) {
        firstCleanLine(if (isEn) guide.sowingSeasonEn else guide.sowingSeasonHi).take(36)
    }
    val expectedYield = remember(guide, isEn) {
        extractLineValue(
            text = if (isEn) guide.estimatedExpenseEn else guide.estimatedExpenseHi,
            keywords = listOf("ICAR Expected Yield", "Expected Yield", "अनुमानित उपज")
        )?.take(32)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpen)
            .testTag("crop_guide_card_${guide.id}"),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MintSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Eco, contentDescription = null, tint = ForestGreen)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = if (isEn) "${guide.cropNameEn} (${guide.cropNameHi})" else "${guide.cropNameHi} (${guide.cropNameEn})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            InfoBadge(
                                text = categoryName,
                                containerColor = MintSurface,
                                contentColor = ForestGreen
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = FieldGreen,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = tr(language, "ICAR प्रमाणित", "ICAR Certified"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = FieldGreen
                                )
                            }
                        }
                    }
                }
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("bookmark_guide_${guide.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = tr(language, "ऑफ़लाइन सहेजें", "Save offline"),
                        tint = if (isSaved) HarvestGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${tr(language, "प्रमाणित किस्में:", "Varieties:")} $varietySummary",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoBadge(
                    text = durationOrSeason,
                    containerColor = HarvestGoldContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                if (!expectedYield.isNullOrBlank()) {
                    InfoBadge(
                        text = expectedYield,
                        containerColor = MintSurface,
                        contentColor = ForestGreen
                    )
                }
            }
        }
    }
}

private fun matchesSeasonFilter(guide: CropGuide, filter: CropSeasonFilter): Boolean {
    if (filter == CropSeasonFilter.ALL) return true
    val combined = "${guide.introductionEn} ${guide.sowingSeasonEn}".lowercase()
    return when (filter) {
        CropSeasonFilter.ALL -> true
        CropSeasonFilter.KHARIF -> combined.contains("kharif") || combined.contains("monsoon") || combined.contains("june")
        CropSeasonFilter.RABI -> combined.contains("rabi") || combined.contains("oct") || combined.contains("nov")
        CropSeasonFilter.MULTI -> combined.contains("year-round") || combined.contains("perennial") ||
            combined.contains("3-season") || combined.contains("annual") ||
            (combined.contains("kharif") && combined.contains("rabi"))
    }
}
