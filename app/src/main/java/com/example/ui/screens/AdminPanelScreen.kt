package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.firebase.AdminRole
import com.example.data.model.Complaint
import com.example.data.model.CropCategory
import com.example.data.model.CropGuide
import com.example.data.model.DistrictLocation
import com.example.data.model.FarmerProfile
import com.example.data.model.GovernmentScheme
import com.example.data.model.MandiPrice
import com.example.data.model.NotificationItem
import com.example.data.model.Suggestion
import com.example.data.model.UiState
import com.example.data.weather.DistrictWeatherReport
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.KisanTopBar
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface

private data class PendingAdminDelete(
    val label: String,
    val onConfirm: () -> Unit
)

@Composable
fun AdminPanelScreen(
    adminRole: AdminRole,
    categories: List<CropCategory>,
    guidesState: UiState<List<CropGuide>>,
    mandiState: UiState<List<MandiPrice>>,
    schemesState: UiState<List<GovernmentScheme>>,
    notificationsState: UiState<List<NotificationItem>>,
    farmersState: UiState<List<FarmerProfile>>,
    complaintsState: UiState<List<Complaint>>,
    suggestionsState: UiState<List<Suggestion>> = UiState.Success(emptyList()),
    adminWeatherDistrict: DistrictLocation,
    adminWeatherState: UiState<DistrictWeatherReport>,
    adminWeatherHubScanState: UiState<List<DistrictWeatherReport>>,
    onEnsureAdminWeatherLoaded: () -> Unit,
    onSelectAdminWeatherDistrict: (DistrictLocation) -> Unit,
    onRefreshAdminWeather: () -> Unit,
    onScanAdminWeatherHubs: (Boolean) -> Unit,
    onSaveGuide: (CropGuide, () -> Unit) -> Unit,
    onTogglePublish: (String, Boolean) -> Unit,
    onDeleteGuide: (String) -> Unit,
    onSaveMandiPrice: (MandiPrice, () -> Unit) -> Unit,
    onDeleteMandiPrice: (String) -> Unit,
    onSaveScheme: (GovernmentScheme, () -> Unit) -> Unit,
    onDeleteScheme: (String) -> Unit,
    onPublishNotification: (NotificationItem, () -> Unit) -> Unit,
    onToggleNotification: (String, Boolean) -> Unit,
    onDeleteNotification: (String) -> Unit,
    onResolveComplaint: (String, String, String) -> Unit,
    onDeleteComplaint: (String) -> Unit,
    onUpdateSuggestion: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteSuggestion: (String) -> Unit = {},
    onSeedCatalog: () -> Unit,
    farmServicesTabContent: @Composable () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var articleSearchQuery by remember { mutableStateOf("") }
    var mandiSearchQuery by remember { mutableStateOf("") }
    var schemeSearchQuery by remember { mutableStateOf("") }
    var farmerSearchQuery by remember { mutableStateOf("") }

    var editingGuide by remember { mutableStateOf<CropGuide?>(null) }
    var showGuideEditor by remember { mutableStateOf(false) }
    var editingMandi by remember { mutableStateOf<MandiPrice?>(null) }
    var showMandiEditor by remember { mutableStateOf(false) }
    var editingScheme by remember { mutableStateOf<GovernmentScheme?>(null) }
    var showSchemeEditor by remember { mutableStateOf(false) }
    var showNotifDialog by remember { mutableStateOf(false) }
    var resolvingComplaint by remember { mutableStateOf<Complaint?>(null) }
    var pendingDelete by remember { mutableStateOf<PendingAdminDelete?>(null) }

    val guides = (guidesState as? UiState.Success)?.data.orEmpty()
    val mandiPrices = (mandiState as? UiState.Success)?.data.orEmpty()
    val schemes = (schemesState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val farmers = (farmersState as? UiState.Success)?.data.orEmpty()
    val complaints = (complaintsState as? UiState.Success)?.data.orEmpty()
    val suggestions = (suggestionsState as? UiState.Success)?.data.orEmpty()

    val filteredGuides = remember(guides, articleSearchQuery) {
        val q = articleSearchQuery.trim()
        if (q.isEmpty()) guides else guides.filter { g ->
            g.cropNameEn.contains(q, ignoreCase = true) ||
                g.cropNameHi.contains(q, ignoreCase = true) ||
                g.categoryId.contains(q, ignoreCase = true)
        }
    }
    val filteredMandi = remember(mandiPrices, mandiSearchQuery) {
        val q = mandiSearchQuery.trim()
        if (q.isEmpty()) mandiPrices else mandiPrices.filter { m ->
            m.cropNameEn.contains(q, ignoreCase = true) ||
                m.cropNameHi.contains(q, ignoreCase = true) ||
                m.mandiName.contains(q, ignoreCase = true) ||
                m.district.contains(q, ignoreCase = true) ||
                m.state.contains(q, ignoreCase = true)
        }
    }
    val filteredSchemes = remember(schemes, schemeSearchQuery) {
        val q = schemeSearchQuery.trim()
        if (q.isEmpty()) schemes else schemes.filter { s ->
            s.nameEn.contains(q, ignoreCase = true) ||
                s.nameHi.contains(q, ignoreCase = true) ||
                s.stateApplicability.contains(q, ignoreCase = true)
        }
    }
    val filteredFarmers = remember(farmers, farmerSearchQuery) {
        val q = farmerSearchQuery.trim()
        if (q.isEmpty()) farmers else farmers.filter { f ->
            f.farmerName.contains(q, ignoreCase = true) ||
                f.district.contains(q, ignoreCase = true) ||
                f.state.contains(q, ignoreCase = true) ||
                f.mobileNumber.contains(q, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = "AlphaAgritech Admin Panel",
                subtitle = "Role: ${adminRole.name} • Live Firestore Sync",
                onBack = onBack
            )
        },
        floatingActionButton = {
            when (selectedTab) {
                1 -> FloatingActionButton(
                    onClick = { editingGuide = null; showGuideEditor = true },
                    containerColor = FieldGreen,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_article_fab")
                ) { Icon(Icons.Default.Add, contentDescription = "Add Crop Guide") }
                2 -> FloatingActionButton(
                    onClick = { editingMandi = null; showMandiEditor = true },
                    containerColor = FieldGreen,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_mandi_fab")
                ) { Icon(Icons.Default.Add, contentDescription = "Add Mandi Rate") }
                3 -> FloatingActionButton(
                    onClick = { editingScheme = null; showSchemeEditor = true },
                    containerColor = FieldGreen,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_scheme_fab")
                ) { Icon(Icons.Default.Add, contentDescription = "Add Government Scheme") }
                4 -> FloatingActionButton(
                    onClick = { showNotifDialog = true },
                    containerColor = FieldGreen,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_notif_fab")
                ) { Icon(Icons.Default.Campaign, contentDescription = "Broadcast Notification") }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Dashboard") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Crop Articles (${guides.size})") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Mandi (${mandiPrices.size})") })
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Schemes (${schemes.size})") })
                Tab(selected = selectedTab == 4, onClick = { selectedTab = 4 }, text = { Text("Alerts (${notifications.size})") })
                Tab(selected = selectedTab == 5, onClick = { selectedTab = 5 }, text = { Text("Farmers (${farmers.size})") })
                Tab(selected = selectedTab == 6, onClick = { selectedTab = 6 }, text = { Text("Support (${complaints.size})") })
                Tab(selected = selectedTab == 7, onClick = { selectedTab = 7 }, text = { Text("Weather & Spray") })
                Tab(selected = selectedTab == 8, onClick = { selectedTab = 8 }, text = { Text("Farm Services") })
                Tab(
                    selected = selectedTab == 9,
                    onClick = { selectedTab = 9 },
                    text = { Text("Suggestion Box (${suggestions.size})") },
                    modifier = Modifier.testTag("admin_tab_suggestion_box")
                )
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "admin_metrics_row_1") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AdminMetricCard("Farmers", farmers.size.toString(), Icons.Default.Group, Modifier.weight(1f))
                                AdminMetricCard("Crop Guides", guides.size.toString(), Icons.Default.Article, Modifier.weight(1f))
                                AdminMetricCard("Open Tickets", complaints.count { it.status != "RESOLVED" }.toString(), Icons.Default.Feedback, Modifier.weight(1f))
                            }
                        }
                        item(key = "admin_metrics_row_2") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AdminMetricCard("Mandi Rates", mandiPrices.size.toString(), Icons.Default.CurrencyRupee, Modifier.weight(1f))
                                AdminMetricCard("Schemes", schemes.size.toString(), Icons.Default.AccountBalance, Modifier.weight(1f))
                                AdminMetricCard("Suggestions", suggestions.size.toString(), Icons.Default.Lightbulb, Modifier.weight(1f))
                            }
                        }
                        item(key = "admin_quick_actions") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Quick Admin Actions",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen
                                    )
                                    Button(
                                        onClick = { showNotifDialog = true },
                                        modifier = Modifier.fillMaxWidth().testTag("admin_broadcast_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Campaign, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Broadcast Notification to Farmers")
                                    }
                                    OutlinedButton(
                                        onClick = { editingGuide = null; showGuideEditor = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Publish New Crop Guide")
                                    }
                                    OutlinedButton(
                                        onClick = { editingMandi = null; showMandiEditor = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.CurrencyRupee, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Add / Update Mandi Price")
                                    }
                                    OutlinedButton(
                                        onClick = { editingScheme = null; showSchemeEditor = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.AccountBalance, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Add Government Scheme")
                                    }
                                    OutlinedButton(
                                        onClick = onSeedCatalog,
                                        modifier = Modifier.fillMaxWidth().testTag("admin_seed_catalog_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Sync / Seed Default Catalog to Firestore")
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AdminSearchField(
                            query = articleSearchQuery,
                            onQueryChange = { articleSearchQuery = it },
                            placeholder = "Search crop articles by name (English / Hindi)...",
                            testTag = "admin_crop_articles_search_input"
                        )
                        when (guidesState) {
                            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                            is UiState.Error -> EmptyStateCard(Icons.Default.Article, "Error Loading Articles", guidesState.message, Modifier.padding(16.dp))
                            is UiState.Success -> if (filteredGuides.isEmpty()) {
                                EmptyStateCard(
                                    icon = Icons.Default.Article,
                                    title = if (articleSearchQuery.isBlank()) "No Cloud Articles Yet" else "No Matching Articles",
                                    subtitle = if (articleSearchQuery.isBlank()) "Tap + to create a crop guide or use Seed Catalog from Dashboard." else "No crop article matched \"$articleSearchQuery\".",
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 84.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredGuides, key = { it.id }) { guide ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("${guide.cropNameEn} (${guide.cropNameHi})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                        Text("Category: ${guide.categoryId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    InfoBadge(
                                                        text = if (guide.published) "LIVE" else "DRAFT",
                                                        containerColor = if (guide.published) MintSurface else HarvestGoldContainer,
                                                        contentColor = if (guide.published) ForestGreen else DeepAmber
                                                    )
                                                }
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                    IconButton(onClick = { onTogglePublish(guide.id, !guide.published) }) {
                                                        Icon(
                                                            imageVector = if (guide.published) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                            contentDescription = if (guide.published) "Unpublish" else "Publish",
                                                            tint = ForestGreen
                                                        )
                                                    }
                                                    IconButton(onClick = { editingGuide = guide; showGuideEditor = true }) {
                                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = FieldGreen)
                                                    }
                                                    IconButton(onClick = {
                                                        pendingDelete = PendingAdminDelete("crop guide '${guide.cropNameEn}'") {
                                                            onDeleteGuide(guide.id)
                                                        }
                                                    }) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRed)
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

                2 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AdminSearchField(
                            query = mandiSearchQuery,
                            onQueryChange = { mandiSearchQuery = it },
                            placeholder = "Search mandi, crop, district, or state...",
                            testTag = "admin_mandi_search_input"
                        )
                        when (mandiState) {
                            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                            is UiState.Error -> EmptyStateCard(Icons.Default.CurrencyRupee, "Error Loading Mandi Rates", mandiState.message, Modifier.padding(16.dp))
                            is UiState.Success -> if (filteredMandi.isEmpty()) {
                                EmptyStateCard(
                                    icon = Icons.Default.CurrencyRupee,
                                    title = if (mandiSearchQuery.isBlank()) "No Cloud Mandi Rates" else "No Matching Rates",
                                    subtitle = if (mandiSearchQuery.isBlank()) "Tap + to add a live mandi price or Seed Catalog from Dashboard." else "No mandi rate matched \"$mandiSearchQuery\".",
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 84.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredMandi, key = { it.id }) { m ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("${m.cropNameEn} (${m.cropNameHi})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                        Text("${m.mandiName}, ${m.district}, ${m.state}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    InfoBadge("₹${m.modalPrice.toInt()}/qtl", MintSurface, ForestGreen)
                                                }
                                                Text(
                                                    "Min ₹${m.minPrice.toInt()} • Max ₹${m.maxPrice.toInt()} • Arrival ${m.arrivalQtyQtl.toInt()} qtl • ${m.marketDate}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = ForestGreen
                                                )
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                    IconButton(onClick = { editingMandi = m; showMandiEditor = true }) {
                                                        Icon(Icons.Default.Edit, contentDescription = "Edit mandi price", tint = FieldGreen)
                                                    }
                                                    IconButton(onClick = {
                                                        pendingDelete = PendingAdminDelete("mandi rate '${m.cropNameEn} @ ${m.mandiName}'") {
                                                            onDeleteMandiPrice(m.id)
                                                        }
                                                    }) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Delete mandi price", tint = AlertRed)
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

                3 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AdminSearchField(
                            query = schemeSearchQuery,
                            onQueryChange = { schemeSearchQuery = it },
                            placeholder = "Search government schemes...",
                            testTag = "admin_schemes_search_input"
                        )
                        when (schemesState) {
                            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                            is UiState.Error -> EmptyStateCard(Icons.Default.AccountBalance, "Error Loading Schemes", schemesState.message, Modifier.padding(16.dp))
                            is UiState.Success -> if (filteredSchemes.isEmpty()) {
                                EmptyStateCard(
                                    icon = Icons.Default.AccountBalance,
                                    title = if (schemeSearchQuery.isBlank()) "No Cloud Schemes Yet" else "No Matching Schemes",
                                    subtitle = if (schemeSearchQuery.isBlank()) "Tap + to add a scheme or Seed Catalog from Dashboard." else "No scheme matched \"$schemeSearchQuery\".",
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 84.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredSchemes, key = { it.id }) { s ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(s.nameEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                        Text("${s.stateApplicability} • Verified ${s.lastVerifiedDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    InfoBadge(
                                                        text = if (s.active) "ACTIVE" else "HIDDEN",
                                                        containerColor = if (s.active) MintSurface else HarvestGoldContainer,
                                                        contentColor = if (s.active) ForestGreen else DeepAmber
                                                    )
                                                }
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                    IconButton(onClick = { editingScheme = s; showSchemeEditor = true }) {
                                                        Icon(Icons.Default.Edit, contentDescription = "Edit scheme", tint = FieldGreen)
                                                    }
                                                    IconButton(onClick = {
                                                        pendingDelete = PendingAdminDelete("scheme '${s.nameEn}'") {
                                                            onDeleteScheme(s.id)
                                                        }
                                                    }) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Delete scheme", tint = AlertRed)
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

                4 -> {
                    when (notificationsState) {
                        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        is UiState.Error -> EmptyStateCard(Icons.Default.Campaign, "Error Loading Notifications", notificationsState.message, Modifier.padding(16.dp))
                        is UiState.Success -> if (notifications.isEmpty()) {
                            EmptyStateCard(
                                icon = Icons.Default.Campaign,
                                title = "No Broadcast Notifications",
                                subtitle = "Tap the broadcast button to publish advisories and alerts to all farmers.",
                                modifier = Modifier.padding(16.dp)
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 84.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(notifications, key = { it.id }) { n ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(n.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                InfoBadge(
                                                    text = if (n.active) n.category else "PAUSED",
                                                    containerColor = if (n.active) MintSurface else HarvestGoldContainer,
                                                    contentColor = if (n.active) ForestGreen else DeepAmber
                                                )
                                            }
                                            Text(n.bodyEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("Target: ${n.targetState}", style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                IconButton(onClick = { onToggleNotification(n.id, !n.active) }) {
                                                    Icon(
                                                        imageVector = if (n.active) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                        contentDescription = "Toggle notification",
                                                        tint = ForestGreen
                                                    )
                                                }
                                                IconButton(onClick = {
                                                    pendingDelete = PendingAdminDelete("notification '${n.titleEn}'") {
                                                        onDeleteNotification(n.id)
                                                    }
                                                }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete notification", tint = AlertRed)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                5 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AdminSearchField(
                            query = farmerSearchQuery,
                            onQueryChange = { farmerSearchQuery = it },
                            placeholder = "Search farmers by name, district, state, or mobile...",
                            testTag = "admin_farmers_search_input"
                        )
                        when (farmersState) {
                            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                            is UiState.Error -> EmptyStateCard(Icons.Default.Group, "Error Loading Farmers", farmersState.message, Modifier.padding(16.dp))
                            is UiState.Success -> if (filteredFarmers.isEmpty()) {
                                EmptyStateCard(
                                    icon = Icons.Default.Group,
                                    title = "No Farmers Found",
                                    subtitle = if (farmerSearchQuery.isBlank()) "Registered farmer profiles will appear here automatically." else "No farmer matched \"$farmerSearchQuery\".",
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 24.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredFarmers, key = { it.id }) { f ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Text(f.farmerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                    InfoBadge(f.preferredLanguage.uppercase(), MintSurface, ForestGreen)
                                                }
                                                Text("${f.village}, ${f.district}, ${f.state} - ${f.pinCode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("Mobile: ${f.mobileNumber}${f.email?.let { " • $it" } ?: ""}", style = MaterialTheme.typography.labelMedium, color = ForestGreen)
                                                if (f.landArea != null) {
                                                    Text("Land: ${f.landArea} ${f.landUnit ?: "ACRE"}", style = MaterialTheme.typography.bodySmall)
                                                }
                                                if (f.cropPreferences.isNotEmpty()) {
                                                    Text("Crops: ${f.cropPreferences.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                6 -> {
                    when (complaintsState) {
                        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        is UiState.Error -> EmptyStateCard(Icons.Default.Feedback, "Error Loading Complaints", complaintsState.message, Modifier.padding(16.dp))
                        is UiState.Success -> if (complaints.isEmpty()) {
                            EmptyStateCard(
                                icon = Icons.Default.Feedback,
                                title = "No Farmer Complaints",
                                subtitle = "Support requests submitted from Farmer Profile appear here.",
                                modifier = Modifier.padding(16.dp)
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(complaints, key = { it.id }) { c ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(c.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                InfoBadge(
                                                    text = c.status,
                                                    containerColor = if (c.status == "RESOLVED") MintSurface else HarvestGoldContainer,
                                                    contentColor = if (c.status == "RESOLVED") ForestGreen else DeepAmber
                                                )
                                            }
                                            Text("From: ${c.farmerName}", style = MaterialTheme.typography.labelMedium, color = ForestGreen)
                                            Text(c.message, style = MaterialTheme.typography.bodySmall)
                                            if (!c.adminNote.isNullOrBlank()) {
                                                Text("Admin Note: ${c.adminNote}", style = MaterialTheme.typography.bodySmall, color = ForestGreen, fontWeight = FontWeight.SemiBold)
                                            }
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedButton(onClick = { resolvingComplaint = c }) {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(if (c.status == "RESOLVED") "Update Note" else "Resolve")
                                                }
                                                if (adminRole == AdminRole.SUPER_ADMIN) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    IconButton(onClick = {
                                                        pendingDelete = PendingAdminDelete("support ticket '${c.subject}'") {
                                                            onDeleteComplaint(c.id)
                                                        }
                                                    }) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Delete complaint", tint = AlertRed)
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

                7 -> {
                    AdminWeatherConsoleTab(
                        selectedDistrict = adminWeatherDistrict,
                        weatherState = adminWeatherState,
                        hubScanState = adminWeatherHubScanState,
                        onEnsureLoaded = onEnsureAdminWeatherLoaded,
                        onSelectDistrict = onSelectAdminWeatherDistrict,
                        onRefreshWeather = onRefreshAdminWeather,
                        onScanAgriHubs = onScanAdminWeatherHubs,
                        onBroadcastWeatherAlert = { alert -> onPublishNotification(alert) {} }
                    )
                }

                8 -> {
                    farmServicesTabContent()
                }

                9 -> {
                    AdminSuggestionBoxTab(
                        suggestionsState = suggestionsState,
                        onUpdateSuggestion = onUpdateSuggestion,
                        onDeleteSuggestion = onDeleteSuggestion
                    )
                }
            }
        }
    }

    if (showGuideEditor) {
        AdminCropGuideEditorDialog(
            initial = editingGuide,
            categories = categories,
            onDismiss = { showGuideEditor = false },
            onSave = { guide -> onSaveGuide(guide) { showGuideEditor = false } }
        )
    }
    if (showMandiEditor) {
        AdminMandiPriceEditorDialog(
            initial = editingMandi,
            onDismiss = { showMandiEditor = false },
            onSave = { price -> onSaveMandiPrice(price) { showMandiEditor = false } }
        )
    }
    if (showSchemeEditor) {
        AdminSchemeEditorDialog(
            initial = editingScheme,
            onDismiss = { showSchemeEditor = false },
            onSave = { scheme -> onSaveScheme(scheme) { showSchemeEditor = false } }
        )
    }
    if (showNotifDialog) {
        AdminNotificationEditorDialog(
            onDismiss = { showNotifDialog = false },
            onPublish = { notif -> onPublishNotification(notif) { showNotifDialog = false } }
        )
    }
    resolvingComplaint?.let { comp ->
        AdminResolveComplaintDialog(
            complaint = comp,
            onDismiss = { resolvingComplaint = null },
            onUpdate = { status, note ->
                onResolveComplaint(comp.id, status, note)
                resolvingComplaint = null
            }
        )
    }
    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Confirm Deletion") },
            text = { Text("Are you sure you want to permanently delete ${target.label}? This change syncs immediately to all farmers.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        target.onConfirm()
                        pendingDelete = null
                    }
                ) { Text("Delete", color = AlertRed) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdminSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    testTag: String
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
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
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag)
    )
}

@Composable
private fun AdminMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MintSurface),
        border = BorderStroke(1.dp, FieldGreen.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = ForestGreen)
            Text(label, style = MaterialTheme.typography.labelSmall, color = ForestGreen)
        }
    }
}
