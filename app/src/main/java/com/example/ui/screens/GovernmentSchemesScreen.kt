package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FarmActivity
import com.example.data.model.FarmerProfile
import com.example.data.model.GovernmentScheme
import com.example.data.model.UiState
import com.example.domain.FarmAdvisoryEngine
import com.example.domain.SchemeCategory
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.KisanTopBar
import com.example.ui.components.safeLaunchIntent
import com.example.ui.components.todayIsoDate
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer

@Composable
fun GovernmentSchemesScreen(
    language: AppLanguage,
    profile: FarmerProfile? = null,
    schemesState: UiState<List<GovernmentScheme>>,
    savedSchemeIds: Set<String> = emptySet(),
    onToggleSaveScheme: (String) -> Unit = {},
    onAddReminderToFarm: (FarmActivity, () -> Unit) -> Unit = { _, done -> done() },
    onBack: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val farmerState = profile?.state?.trim().orEmpty()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(SchemeCategory.ALL) }
    var savedOnly by remember { mutableStateOf(false) }
    var selectedStateFilter by remember(farmerState) {
        mutableStateOf(if (farmerState.isNotBlank()) "MY_STATE" else "ALL_STATES")
    }
    var selectedScheme by remember { mutableStateOf<GovernmentScheme?>(null) }

    if (selectedScheme != null) {
        val current = selectedScheme!!
        BackHandler { selectedScheme = null }
        SchemeDetailScreen(
            language = language,
            scheme = current,
            isSaved = savedSchemeIds.contains(current.id),
            onToggleSave = { onToggleSaveScheme(current.id) },
            onAddReminderToFarm = onAddReminderToFarm,
            onBack = { selectedScheme = null }
        )
        return
    }

    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "सरकारी कृषि योजनाएं", "Government Schemes"),
                subtitle = tr(language, "राज्य व श्रेणी फ़िल्टर • दस्तावेज़ जांच", "State & category filters • Doc checklist"),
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
            // Mandatory Disclaimer
            Surface(
                color = HarvestGoldContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = DeepAmber, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(
                            language,
                            "अस्वीकरण: AlphaAgritech केवल जानकारी प्रदान करता है। पात्रता व स्वीकृति संबंधित सरकारी विभाग द्वारा तय की जाती है।",
                            "Disclaimer: AlphaAgritech provides informational guidance only. Eligibility and approval are decided solely by government departments."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = DeepAmber
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(tr(language, "योजना खोजें (PM-KISAN, बीमा, ड्रिप, KCC...)", "Search schemes (PM-KISAN, PMFBY, Drip, KCC...)")) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search schemes") },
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
                    .testTag("scheme_search_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Category & Saved Filter Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "cat_saved") {
                    FilterChip(
                        selected = savedOnly,
                        onClick = { savedOnly = !savedOnly },
                        leadingIcon = {
                            Icon(
                                imageVector = if (savedOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                if (savedSchemeIds.isNotEmpty()) tr(language, "सहेजी (${savedSchemeIds.size})", "Saved (${savedSchemeIds.size})")
                                else tr(language, "सहेजी गई", "Saved")
                            )
                        },
                        modifier = Modifier.testTag("scheme_saved_filter")
                    )
                }
                items(SchemeCategory.entries, key = { it.name }) { cat ->
                    FilterChip(
                        selected = !savedOnly && selectedCategory == cat,
                        onClick = {
                            savedOnly = false
                            selectedCategory = cat
                        },
                        label = { Text(if (isEn) cat.labelEn else cat.labelHi) },
                        modifier = Modifier.testTag("scheme_cat_${cat.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // State Applicability Filter Row
            val stateSpecificOptions = remember(schemesState) {
                val all = (schemesState as? UiState.Success)?.data.orEmpty()
                all.map { it.stateApplicability.trim() }
                    .filter { it.isNotBlank() && !it.contains("All India", ignoreCase = true) }
                    .distinct()
                    .sorted()
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (farmerState.isNotBlank()) {
                    item(key = "st_my") {
                        FilterChip(
                            selected = selectedStateFilter == "MY_STATE",
                            onClick = { selectedStateFilter = "MY_STATE" },
                            label = { Text(tr(language, "मेरा राज्य ($farmerState)", "My State ($farmerState)")) }
                        )
                    }
                }
                item(key = "st_all") {
                    FilterChip(
                        selected = selectedStateFilter == "ALL_STATES",
                        onClick = { selectedStateFilter = "ALL_STATES" },
                        label = { Text(tr(language, "सभी राज्य", "All States")) }
                    )
                }
                item(key = "st_central") {
                    FilterChip(
                        selected = selectedStateFilter == "ALL_INDIA_ONLY",
                        onClick = { selectedStateFilter = "ALL_INDIA_ONLY" },
                        label = { Text(tr(language, "केवल केंद्र (All India)", "Central / All India")) }
                    )
                }
                items(stateSpecificOptions, key = { "st_opt_$it" }) { st ->
                    FilterChip(
                        selected = selectedStateFilter == st,
                        onClick = { selectedStateFilter = st },
                        label = { Text(st) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            when (schemesState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    EmptyStateCard(
                        icon = Icons.Default.AccountBalance,
                        title = tr(language, "योजनाएं लोड नहीं हो सकीं", "Failed to load schemes"),
                        subtitle = schemesState.message,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                is UiState.Success -> {
                    val filtered = remember(schemesState.data, searchQuery, selectedCategory, savedOnly, selectedStateFilter, farmerState, savedSchemeIds) {
                        val q = searchQuery.trim().lowercase()
                        schemesState.data.filter { s ->
                            val matchesQuery = q.isEmpty() ||
                                s.nameEn.lowercase().contains(q) ||
                                s.nameHi.lowercase().contains(q) ||
                                s.descriptionEn.lowercase().contains(q) ||
                                s.descriptionHi.lowercase().contains(q) ||
                                s.benefitsEn.lowercase().contains(q) ||
                                s.stateApplicability.lowercase().contains(q)
                            val matchesSaved = !savedOnly || savedSchemeIds.contains(s.id)
                            val matchesCat = savedOnly || selectedCategory == SchemeCategory.ALL ||
                                FarmAdvisoryEngine.classifyScheme(s) == selectedCategory
                            val matchesState = FarmAdvisoryEngine.matchesStateFilter(s, selectedStateFilter, farmerState)
                            matchesQuery && matchesSaved && matchesCat && matchesState
                        }
                    }

                    if (filtered.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Default.AccountBalance,
                            title = tr(language, "कोई योजना नहीं मिली", "No matching schemes found"),
                            subtitle = tr(language, "कृपया श्रेणी या राज्य फ़िल्टर बदलकर देखें", "Try clearing filters or switching to All States"),
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { scheme ->
                                val category = FarmAdvisoryEngine.classifyScheme(scheme)
                                val isSaved = savedSchemeIds.contains(scheme.id)
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { selectedScheme = scheme }
                                        .testTag("scheme_card_${scheme.id}"),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                text = if (isEn) scheme.nameEn else scheme.nameHi,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = ForestGreen,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = { onToggleSaveScheme(scheme.id) },
                                                modifier = Modifier.testTag("bookmark_scheme_${scheme.id}")
                                            ) {
                                                Icon(
                                                    imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                    contentDescription = "Save scheme",
                                                    tint = if (isSaved) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (isEn) scheme.descriptionEn else scheme.descriptionHi,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            item {
                                                InfoBadge(
                                                    text = if (isEn) category.labelEn else category.labelHi,
                                                    containerColor = SkyBlueContainer,
                                                    contentColor = SkyBlue
                                                )
                                            }
                                            item {
                                                InfoBadge(
                                                    text = scheme.stateApplicability,
                                                    containerColor = MintSurface,
                                                    contentColor = ForestGreen
                                                )
                                            }
                                            item {
                                                InfoBadge(
                                                    text = "${tr(language, "सत्यापित", "Verified")}: ${scheme.lastVerifiedDate}",
                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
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
}

@Composable
private fun SchemeDetailScreen(
    language: AppLanguage,
    scheme: GovernmentScheme,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onAddReminderToFarm: (FarmActivity, () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val context = LocalContext.current
    val today = remember { todayIsoDate() }
    val checklistItems = remember(scheme.id, isEn) {
        FarmAdvisoryEngine.extractDocumentChecklist(if (isEn) scheme.documentsEn else scheme.documentsHi)
    }
    var checkedDocs by remember(scheme.id, isEn) { mutableStateOf(setOf<String>()) }
    var reminderAdded by remember(scheme.id) { mutableStateOf(false) }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = if (isEn) scheme.nameEn else scheme.nameHi,
                subtitle = scheme.stateApplicability,
                onBack = onBack,
                actions = {
                    IconButton(onClick = onToggleSave) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark Scheme",
                            tint = if (isSaved) ForestGreen else MaterialTheme.colorScheme.onSurface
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
            item { SchemeInfoBlock(tr(language, "विवरण", "Description"), if (isEn) scheme.descriptionEn else scheme.descriptionHi) }
            item { SchemeInfoBlock(tr(language, "पात्रता", "Eligibility"), if (isEn) scheme.eligibilityEn else scheme.eligibilityHi) }
            item { SchemeInfoBlock(tr(language, "प्रमुख लाभ", "Benefits"), if (isEn) scheme.benefitsEn else scheme.benefitsHi) }

            // Interactive Document Readiness Checklist
            if (checklistItems.isNotEmpty()) {
                item(key = "doc_checklist") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scheme_document_checklist"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(language, "दस्तावेज़ तैयारी जांच सूची", "Document Readiness Checklist"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )
                                InfoBadge(
                                    text = "${checkedDocs.size}/${checklistItems.size} ${tr(language, "तैयार", "Ready")}",
                                    containerColor = MintSurface,
                                    contentColor = ForestGreen
                                )
                            }
                            checklistItems.forEach { doc ->
                                val isChecked = checkedDocs.contains(doc)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            checkedDocs = if (isChecked) checkedDocs - doc else checkedDocs + doc
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isChecked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                        contentDescription = doc,
                                        tint = if (isChecked) FieldGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = doc, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            item { SchemeInfoBlock(tr(language, "आवेदन प्रक्रिया", "Application Process"), if (isEn) scheme.applicationProcessEn else scheme.applicationProcessHi) }

            item {
                Text(
                    text = "${tr(language, "अंतिम सत्यापन तिथि", "Last Verified Date")}: ${scheme.lastVerifiedDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item(key = "add_scheme_reminder_btn") {
                OutlinedButton(
                    onClick = {
                        onAddReminderToFarm(
                            FarmActivity(
                                plotId = "general",
                                plotName = tr(language, "सरकारी योजना", "Govt Scheme"),
                                activityType = "OTHER",
                                title = "${tr(language, "आवेदन जांच", "Apply / Verify")}: ${if (isEn) scheme.nameEn else scheme.nameHi}".take(120),
                                dateText = today,
                                quantityOrDetail = "${checkedDocs.size}/${checklistItems.size} docs ready",
                                notes = if (isEn) scheme.applicationProcessEn.take(350) else scheme.applicationProcessHi.take(350),
                                completed = false
                            )
                        ) { reminderAdded = true }
                    },
                    enabled = !reminderAdded,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (reminderAdded) tr(language, "मेरा खेत कैलेंडर में जोड़ा गया", "Added to My Farm Calendar")
                        else tr(language, "आवेदन रिमाइंडर 'मेरा खेत' में जोड़ें", "Save Application Reminder to My Farm")
                    )
                }
            }

            if (scheme.officialUrl.startsWith("http")) {
                item {
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(scheme.officialUrl))
                            safeLaunchIntent(context, intent)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("open_official_scheme_link"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr(language, "आधिकारिक सरकारी वेबसाइट खोलें", "Open Official Government Portal"))
                    }
                }
            }
        }
    }
}

@Composable
private fun SchemeInfoBlock(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
            Spacer(modifier = Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
