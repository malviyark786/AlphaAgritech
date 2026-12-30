package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.location.DeviceLocationResolver
import com.example.data.model.CropListing
import com.example.data.model.EquipmentListing
import com.example.data.model.FarmActivity
import com.example.data.model.FarmerProfile
import com.example.data.model.MarketplaceChat
import com.example.data.model.SeedData
import com.example.data.model.UiState
import com.example.domain.ActiveMarketLocation
import com.example.domain.MarketLocationMatcher
import com.example.domain.MarketLocationSource
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.KisanTopBar
import com.example.ui.components.sanitizeDecimalInput
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface

private data class PendingListingDelete(
    val id: String,
    val title: String,
    val isCrop: Boolean
)

@Composable
fun MarketplaceScreen(
    language: AppLanguage,
    initialTab: Int = 0,
    currentUserId: String,
    profile: FarmerProfile?,
    activeLocation: ActiveMarketLocation = ActiveMarketLocation(MarketLocationSource.ALL_INDIA),
    isResolvingLocation: Boolean = false,
    hasPromptedLocationInSession: Boolean = true,
    onMarkLocationPrompted: () -> Unit = {},
    onRefreshDeviceLocation: () -> Unit = {},
    cropListingsState: UiState<List<CropListing>>,
    equipmentListingsState: UiState<List<EquipmentListing>>,
    chatsState: UiState<List<MarketplaceChat>>,
    onAddCropListing: (CropListing, () -> Unit) -> Unit,
    onDeleteCropListing: (String) -> Unit,
    onAddEquipmentListing: (EquipmentListing, () -> Unit) -> Unit,
    onDeleteEquipmentListing: (String) -> Unit,
    onStartListingChat: (
        listingId: String,
        listingType: String,
        listingTitle: String,
        listingSummary: String,
        sellerId: String,
        sellerName: String
    ) -> Unit,
    onOpenChat: (MarketplaceChat) -> Unit,
    onAddActivityToFarm: (FarmActivity, () -> Unit) -> Unit = { _, done -> done() },
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val isEn = language == AppLanguage.EN
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStateFilter by remember { mutableStateOf<String?>(null) }
    var nearbyOnlyFilter by remember { mutableStateOf(false) }
    var shopSearchQuery by remember { mutableStateOf("") }
    var selectedShopCategory by remember { mutableStateOf("ALL") }
    var eduSearchQuery by remember { mutableStateOf("") }
    var selectedEduTag by remember { mutableStateOf("ALL") }
    var showCropDialog by remember { mutableStateOf(false) }
    var showEquipDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<PendingListingDelete?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onRefreshDeviceLocation()
        }
    }

    LaunchedEffect(Unit) {
        if (DeviceLocationResolver.hasCoarseLocationPermission(context)) {
            onRefreshDeviceLocation()
        } else if (!hasPromptedLocationInSession) {
            onMarkLocationPrompted()
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    val requestOrRefreshLocation: () -> Unit = {
        if (DeviceLocationResolver.hasCoarseLocationPermission(context)) {
            onRefreshDeviceLocation()
        } else {
            onMarkLocationPrompted()
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    val crops = (cropListingsState as? UiState.Success)?.data.orEmpty()
    val equipment = (equipmentListingsState as? UiState.Success)?.data.orEmpty()
    val chats = (chatsState as? UiState.Success)?.data.orEmpty()

    // Rank all Indian listings with nearby-first priority (Device Location -> Profile Location -> All India)
    val rankedCrops = remember(crops, activeLocation) {
        MarketLocationMatcher.rankCropListings(crops, activeLocation)
    }
    val rankedEquipment = remember(equipment, activeLocation) {
        MarketLocationMatcher.rankEquipmentListings(equipment, activeLocation)
    }

    val availableStates = remember(crops, equipment, selectedTab) {
        val raw = if (selectedTab == 0) crops.map { it.state } else equipment.map { it.state }
        raw.map { MarketLocationMatcher.normalizeIndianState(it) }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    val filteredCrops = remember(rankedCrops, searchQuery, selectedStateFilter, nearbyOnlyFilter) {
        val q = searchQuery.trim()
        rankedCrops.filter { ranked ->
            val c = ranked.item
            val matchesQuery = q.isEmpty() ||
                c.cropName.contains(q, ignoreCase = true) ||
                c.district.contains(q, ignoreCase = true) ||
                c.state.contains(q, ignoreCase = true) ||
                c.village.contains(q, ignoreCase = true) ||
                c.farmerName.contains(q, ignoreCase = true)
            val matchesState = selectedStateFilter == null ||
                MarketLocationMatcher.normalizeIndianState(c.state).equals(selectedStateFilter, ignoreCase = true)
            val matchesNearby = !nearbyOnlyFilter || ranked.isSuggestedNearby
            matchesQuery && matchesState && matchesNearby
        }
    }

    val filteredEquipment = remember(rankedEquipment, searchQuery, selectedStateFilter, nearbyOnlyFilter) {
        val q = searchQuery.trim()
        rankedEquipment.filter { ranked ->
            val e = ranked.item
            val matchesQuery = q.isEmpty() ||
                e.title.contains(q, ignoreCase = true) ||
                e.equipmentType.contains(q, ignoreCase = true) ||
                e.district.contains(q, ignoreCase = true) ||
                e.state.contains(q, ignoreCase = true) ||
                e.ownerName.contains(q, ignoreCase = true)
            val matchesState = selectedStateFilter == null ||
                MarketLocationMatcher.normalizeIndianState(e.state).equals(selectedStateFilter, ignoreCase = true)
            val matchesNearby = !nearbyOnlyFilter || ranked.isSuggestedNearby
            matchesQuery && matchesState && matchesNearby
        }
    }

    val nearbyCropSuggestions = remember(rankedCrops, currentUserId) {
        rankedCrops.filter { it.isSuggestedNearby && it.item.ownerId != currentUserId }
    }
    val nearbyEquipSuggestions = remember(rankedEquipment, currentUserId) {
        rankedEquipment.filter { it.isSuggestedNearby && it.item.ownerId != currentUserId }
    }

    val chatsByListingId = remember(chats) { chats.groupBy { it.listingId } }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "अखिल भारतीय किसान बाज़ार", "All-India Agri Marketplace"),
                subtitle = tr(language, "नज़दीकी पहले • सुरक्षित 1-से-1 चैट", "Nearby first • Private 1-to-1 deal chat"),
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = { if (selectedTab == 0) showCropDialog = true else showEquipDialog = true },
                    containerColor = FieldGreen,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("marketplace_add_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Post Free Listing")
                }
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
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(tr(language, "फसल खरीद-बिक्री", "Buy & Sell Crops")) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(tr(language, "कृषि यंत्र किराया", "Equipment Rental")) })
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    modifier = Modifier.testTag("marketplace_messages_tab"),
                    text = {
                        Text(
                            if (chats.isNotEmpty()) tr(language, "1-से-1 चैट (${chats.size})", "1-to-1 Chat (${chats.size})")
                            else tr(language, "1-से-1 चैट", "1-to-1 Chat")
                        )
                    }
                )
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text(tr(language, "कृषि दुकानें", "Agri Shops")) })
                Tab(selected = selectedTab == 4, onClick = { selectedTab = 4 }, text = { Text(tr(language, "किसान शिक्षा", "Education")) })
            }

            if (selectedTab == 0 || selectedTab == 1) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            if (selectedTab == 0) tr(language, "फसल, राज्य, जिला या गांव खोजें...", "Search crop, state, district, or village...")
                            else tr(language, "ट्रैक्टर, यंत्र, राज्य या जिला खोजें...", "Search tractor, machinery, state, or district...")
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search marketplace") },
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
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("marketplace_search_input")
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "filter_all_india") {
                        FilterChip(
                            selected = selectedStateFilter == null && !nearbyOnlyFilter,
                            onClick = {
                                selectedStateFilter = null
                                nearbyOnlyFilter = false
                            },
                            label = { Text(tr(language, "अखिल भारत", "All India")) }
                        )
                    }
                    if (activeLocation.hasSpecificLocation) {
                        item(key = "filter_nearby_only") {
                            FilterChip(
                                selected = nearbyOnlyFilter,
                                onClick = {
                                    nearbyOnlyFilter = !nearbyOnlyFilter
                                    if (nearbyOnlyFilter) selectedStateFilter = null
                                },
                                label = { Text(tr(language, "केवल नज़दीकी", "Nearby Only")) }
                            )
                        }
                    }
                    items(availableStates, key = { "st_$it" }) { st ->
                        FilterChip(
                            selected = selectedStateFilter == st,
                            onClick = {
                                selectedStateFilter = if (selectedStateFilter == st) null else st
                                nearbyOnlyFilter = false
                            },
                            label = { Text(st) }
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item(key = "crop_location_bar") {
                            MarketplaceLocationBar(
                                language = language,
                                activeLocation = activeLocation,
                                isResolvingLocation = isResolvingLocation,
                                onRequestLiveLocation = requestOrRefreshLocation
                            )
                        }
                        if (searchQuery.isBlank() && selectedStateFilter == null && !nearbyOnlyFilter && nearbyCropSuggestions.isNotEmpty()) {
                            item(key = "nearby_crop_suggestions") {
                                NearbyCropSuggestionsStrip(
                                    language = language,
                                    currentUserId = currentUserId,
                                    activeLocation = activeLocation,
                                    suggestions = nearbyCropSuggestions,
                                    onMessageSeller = { item ->
                                        val summary = "${item.quantityQtl} Qtl • ₹${item.expectedPricePerQtl.toInt()}/Qtl • ${item.district}, ${item.state}"
                                        onStartListingChat(item.id, "CROP", item.cropName, summary, item.ownerId, item.farmerName)
                                    }
                                )
                            }
                        }
                        when (cropListingsState) {
                            is UiState.Loading -> item(key = "crop_loading") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator() }
                            }
                            is UiState.Error -> item(key = "crop_error") {
                                EmptyStateCard(
                                    icon = Icons.Default.SwapHoriz,
                                    title = tr(language, "लिस्टिंग लोड नहीं हो सकी", "Unable to load crop listings"),
                                    subtitle = cropListingsState.message
                                )
                            }
                            is UiState.Success -> {
                                if (filteredCrops.isEmpty()) {
                                    item(key = "crop_empty") {
                                        EmptyStateCard(
                                            icon = Icons.Default.SwapHoriz,
                                            title = tr(language, "अभी कोई फसल लिस्टिंग नहीं", "No matching crop listings"),
                                            subtitle = tr(language, "फ़िल्टर बदलें या अपनी उपज निःशुल्क जोड़ने हेतु + दबाएं", "Try clearing filters or tap + to post your crop for free")
                                        )
                                    }
                                } else {
                                    items(filteredCrops, key = { it.item.id }) { ranked ->
                                        val item = ranked.item
                                        val isOwner = item.ownerId == currentUserId
                                        val listingChats = chatsByListingId[item.id].orEmpty()
                                        val summary = "${item.quantityQtl} Qtl • ₹${item.expectedPricePerQtl.toInt()}/Qtl • ${item.district}, ${item.state}"
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        item.cropName,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = ForestGreen,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    InfoBadge("₹${item.expectedPricePerQtl.toInt()}/Qtl", MintSurface, ForestGreen)
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        "${tr(language, "मात्रा", "Quantity")}: ${item.quantityQtl} Qtl • ${item.farmerName}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    ProximityTierBadge(language, ranked.tier, ranked.distanceKm, item.state)
                                                }
                                                Text("${item.village}, ${item.district}, ${item.state}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                                if (isOwner) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                if (listingChats.size == 1) {
                                                                    onOpenChat(listingChats.first())
                                                                } else {
                                                                    selectedTab = 2
                                                                }
                                                            },
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .testTag("crop_owner_chats_${item.id}"),
                                                            shape = RoundedCornerShape(12.dp)
                                                        ) {
                                                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                tr(language, "चैट (${listingChats.size})", "Chats (${listingChats.size})"),
                                                                maxLines = 1
                                                            )
                                                        }
                                                        OutlinedButton(
                                                            onClick = {
                                                                pendingDelete = PendingListingDelete(
                                                                    id = item.id,
                                                                    title = item.cropName,
                                                                    isCrop = true
                                                                )
                                                            },
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .testTag("delete_crop_listing_${item.id}"),
                                                            border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.7f)),
                                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                                                            shape = RoundedCornerShape(12.dp)
                                                        ) {
                                                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text(
                                                                tr(language, "सौदा पूरा • हटाएं", "Deal Done • Delete"),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    Button(
                                                        onClick = {
                                                            onStartListingChat(
                                                                item.id,
                                                                "CROP",
                                                                item.cropName,
                                                                summary,
                                                                item.ownerId,
                                                                item.farmerName
                                                            )
                                                        },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("message_crop_seller_${item.id}"),
                                                        colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(tr(language, "1-से-1 संदेश भेजें व सौदा पक्का करें", "1-to-1 Message Seller"))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        item(key = "equip_location_bar") {
                            MarketplaceLocationBar(
                                language = language,
                                activeLocation = activeLocation,
                                isResolvingLocation = isResolvingLocation,
                                onRequestLiveLocation = requestOrRefreshLocation
                            )
                        }
                        if (searchQuery.isBlank() && selectedStateFilter == null && !nearbyOnlyFilter && nearbyEquipSuggestions.isNotEmpty()) {
                            item(key = "nearby_equip_suggestions") {
                                NearbyEquipmentSuggestionsStrip(
                                    language = language,
                                    currentUserId = currentUserId,
                                    activeLocation = activeLocation,
                                    suggestions = nearbyEquipSuggestions,
                                    onMessageOwner = { eq ->
                                        val summary = "₹${eq.hourlyRateInr.toInt()}/hr • ₹${eq.dailyRateInr.toInt()}/day • ${eq.district}, ${eq.state}"
                                        onStartListingChat(eq.id, "EQUIPMENT", eq.title, summary, eq.ownerId, eq.ownerName)
                                    }
                                )
                            }
                        }
                        when (equipmentListingsState) {
                            is UiState.Loading -> item(key = "equip_loading") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator() }
                            }
                            is UiState.Error -> item(key = "equip_error") {
                                EmptyStateCard(
                                    icon = Icons.Default.Build,
                                    title = tr(language, "कृषि यंत्र लोड नहीं हो सके", "Unable to load equipment listings"),
                                    subtitle = equipmentListingsState.message
                                )
                            }
                            is UiState.Success -> {
                                if (filteredEquipment.isEmpty()) {
                                    item(key = "equip_empty") {
                                        EmptyStateCard(
                                            icon = Icons.Default.Build,
                                            title = tr(language, "कोई कृषि यंत्र नहीं मिला", "No matching equipment listed"),
                                            subtitle = tr(language, "फ़िल्टर बदलें या अपना यंत्र जोड़ने हेतु + दबाएं", "Try clearing filters or tap + to list farm machinery")
                                        )
                                    }
                                } else {
                                    items(filteredEquipment, key = { it.item.id }) { ranked ->
                                        val eq = ranked.item
                                        val isOwner = eq.ownerId == currentUserId
                                        val listingChats = chatsByListingId[eq.id].orEmpty()
                                        val summary = "₹${eq.hourlyRateInr.toInt()}/hr • ₹${eq.dailyRateInr.toInt()}/day • ${eq.district}, ${eq.state}"
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        eq.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    InfoBadge(eq.equipmentType, MintSurface, ForestGreen)
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        "₹${eq.hourlyRateInr.toInt()}/hr • ₹${eq.dailyRateInr.toInt()}/day",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = ForestGreen
                                                    )
                                                    ProximityTierBadge(language, ranked.tier, ranked.distanceKm, eq.state)
                                                }
                                                Text("${eq.ownerName} • ${eq.district}, ${eq.state}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                                if (isOwner) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                if (listingChats.size == 1) {
                                                                    onOpenChat(listingChats.first())
                                                                } else {
                                                                    selectedTab = 2
                                                                }
                                                            },
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .testTag("equip_owner_chats_${eq.id}"),
                                                            shape = RoundedCornerShape(12.dp)
                                                        ) {
                                                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                tr(language, "चैट (${listingChats.size})", "Chats (${listingChats.size})"),
                                                                maxLines = 1
                                                            )
                                                        }
                                                        OutlinedButton(
                                                            onClick = {
                                                                pendingDelete = PendingListingDelete(
                                                                    id = eq.id,
                                                                    title = eq.title,
                                                                    isCrop = false
                                                                )
                                                            },
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .testTag("delete_equip_listing_${eq.id}"),
                                                            border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.7f)),
                                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                                                            shape = RoundedCornerShape(12.dp)
                                                        ) {
                                                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text(
                                                                tr(language, "सौदा पूरा • हटाएं", "Deal Done • Delete"),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    Button(
                                                        onClick = {
                                                            onStartListingChat(
                                                                eq.id,
                                                                "EQUIPMENT",
                                                                eq.title,
                                                                summary,
                                                                eq.ownerId,
                                                                eq.ownerName
                                                            )
                                                        },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("message_equip_owner_${eq.id}"),
                                                        colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(tr(language, "मालिक से 1-से-1 चैट करें", "1-to-1 Message Owner"))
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
                        item(key = "chat_one_to_one_banner") {
                            Surface(color = MintSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = tr(
                                            language,
                                            "सभी चैट निजी 1-से-1 (केवल खरीदार और विक्रेता के बीच) हैं।",
                                            "All conversations are private 1-to-1 chats directly between buyer and seller."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForestGreen
                                    )
                                }
                            }
                        }
                        when (chatsState) {
                            is UiState.Loading -> item(key = "chats_loading") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator() }
                            }
                            is UiState.Error -> item(key = "chats_error") {
                                EmptyStateCard(
                                    icon = Icons.AutoMirrored.Filled.Chat,
                                    title = tr(language, "चैट लोड नहीं हो सकी", "Unable to load messages"),
                                    subtitle = chatsState.message
                                )
                            }
                            is UiState.Success -> {
                                if (chats.isEmpty()) {
                                    item(key = "chats_empty") {
                                        EmptyStateCard(
                                            icon = Icons.AutoMirrored.Filled.Chat,
                                            title = tr(language, "अभी कोई 1-से-1 चैट नहीं है", "No 1-to-1 chats yet"),
                                            subtitle = tr(
                                                language,
                                                "किसी भी फसल या कृषि यंत्र पर '1-से-1 संदेश भेजें' दबाएं और सीधे बातचीत शुरू करें।",
                                                "Tap '1-to-1 Message' on any crop or equipment listing to start a private conversation."
                                            )
                                        )
                                    }
                                } else {
                                    items(chats, key = { it.id }) { chat ->
                                        val isSeller = chat.sellerId == currentUserId
                                        val otherName = (if (isSeller) chat.buyerName else chat.sellerName)
                                            .ifBlank { tr(language, "किसान", "Farmer") }
                                        val initialChar = otherName.firstOrNull()?.uppercaseChar()?.toString() ?: "F"
                                        val isFinalized = chat.dealStatus == "DEAL_FINALIZED"
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { onOpenChat(chat) }
                                                .testTag("chat_thread_card_${chat.id}"),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isFinalized) FieldGreen else MintSurface),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = initialChar,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isFinalized) Color.White else ForestGreen
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = otherName,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        InfoBadge(
                                                            text = if (isFinalized) tr(language, "सौदा पक्का", "Finalized")
                                                            else tr(language, "1-से-1", "1-to-1"),
                                                            containerColor = if (isFinalized) MintSurface else HarvestGoldContainer,
                                                            contentColor = if (isFinalized) ForestGreen else DeepAmber
                                                        )
                                                    }
                                                    Text(
                                                        text = chat.listingTitle,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = ForestGreen,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = chat.lastMessage.ifBlank {
                                                            tr(language, "निजी चैट खोलने हेतु टैप करें...", "Tap to open private 1-to-1 chat...")
                                                        },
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
                            }
                        }
                    }

                    3 -> {
                        agriShopsDirectoryItems(
                            language = language,
                            query = shopSearchQuery,
                            onQueryChange = { shopSearchQuery = it },
                            selectedCategory = selectedShopCategory,
                            onCategoryChange = { selectedShopCategory = it }
                        )
                    }

                    4 -> {
                        farmerEducationDirectoryItems(
                            language = language,
                            query = eduSearchQuery,
                            onQueryChange = { eduSearchQuery = it },
                            selectedTag = selectedEduTag,
                            onTagChange = { selectedEduTag = it },
                            onSaveTipReminder = onAddActivityToFarm
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(tr(language, "सौदा पूरा • एंट्री हटाएं?", "Deal Completed • Delete Entry?")) },
            text = {
                Text(
                    tr(
                        language,
                        "क्या '${target.title}' का सौदा पूरा हो गया है? इसे हटाने पर यह बाज़ार सूची से हट जाएगा।",
                        "Have you completed your deal for '${target.title}'? Deleting will remove this listing from the Marketplace."
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (target.isCrop) onDeleteCropListing(target.id) else onDeleteEquipmentListing(target.id)
                        pendingDelete = null
                    }
                ) { Text(tr(language, "हाँ, हटाएं", "Yes, Delete"), color = AlertRed) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(tr(language, "रद्द करें", "Cancel"))
                }
            }
        )
    }

    if (showCropDialog) {
        val defaultState = activeLocation.state.ifBlank { profile?.state.orEmpty() }.ifBlank { SeedData.indianStates.first() }
        val defaultDistrict = activeLocation.district.ifBlank { profile?.district.orEmpty() }
        val defaultVillage = activeLocation.locality.ifBlank { profile?.village.orEmpty() }
        var cropName by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("20") }
        var price by remember { mutableStateOf("2450") }
        var listingState by remember { mutableStateOf(defaultState) }
        var listingDistrict by remember { mutableStateOf(defaultDistrict) }
        var listingVillage by remember { mutableStateOf(defaultVillage) }
        var formError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showCropDialog = false },
            title = { Text(tr(language, "निःशुल्क फसल लिस्टिंग जोड़ें", "Post Free Crop Listing")) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cropName, onValueChange = { cropName = it; formError = null }, label = { Text(tr(language, "फसल का नाम *", "Crop Name *")) }, singleLine = true)
                    OutlinedTextField(value = qty, onValueChange = { qty = sanitizeDecimalInput(it) }, label = { Text(tr(language, "मात्रा (क्विंटल)", "Quantity (Qtl)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(value = price, onValueChange = { price = sanitizeDecimalInput(it) }, label = { Text(tr(language, "अपेक्षित भाव (₹/क्विंटल)", "Expected Price (₹/Qtl)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    IndianStateDropdownField(
                        language = language,
                        selectedState = listingState,
                        onSelectState = { listingState = it; formError = null }
                    )
                    OutlinedTextField(value = listingDistrict, onValueChange = { listingDistrict = it; formError = null }, label = { Text(tr(language, "जिला *", "District *")) }, singleLine = true)
                    OutlinedTextField(value = listingVillage, onValueChange = { listingVillage = it; formError = null }, label = { Text(tr(language, "गांव / कस्बा *", "Village / Town *")) }, singleLine = true)
                    Surface(color = MintSurface, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr(language, "खरीदार आपसे सीधे निजी 1-से-1 चैट में बात करेंगे। आपका फोन नंबर सुरक्षित रहेगा।", "Buyers will reach you via private 1-to-1 chat. Your phone number stays private."),
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestGreen
                            )
                        }
                    }
                    if (!formError.isNullOrBlank()) {
                        Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when {
                        cropName.trim().length < 2 -> formError = tr(language, "कृपया फसल का नाम दर्ज करें", "Please enter crop name (min 2 chars)")
                        listingState.trim().length < 2 -> formError = tr(language, "कृपया राज्य चुनें", "Please select state")
                        listingDistrict.trim().length < 2 -> formError = tr(language, "कृपया जिला दर्ज करें", "Please enter district (min 2 chars)")
                        else -> onAddCropListing(
                            CropListing(
                                farmerName = profile?.farmerName?.ifBlank { "Farmer" } ?: "Farmer",
                                cropName = cropName.trim(),
                                quantityQtl = (qty.toDoubleOrNull() ?: 1.0).coerceAtLeast(1.0),
                                expectedPricePerQtl = (price.toDoubleOrNull() ?: 100.0).coerceAtLeast(1.0),
                                state = listingState.trim(),
                                district = listingDistrict.trim(),
                                village = listingVillage.trim().ifBlank { listingDistrict.trim() }
                            )
                        ) { showCropDialog = false }
                    }
                }) { Text(tr(language, "प्रकाशित करें", "Publish")) }
            },
            dismissButton = { TextButton(onClick = { showCropDialog = false }) { Text(tr(language, "रद्द करें", "Cancel")) } }
        )
    }

    if (showEquipDialog) {
        val defaultState = activeLocation.state.ifBlank { profile?.state.orEmpty() }.ifBlank { SeedData.indianStates.first() }
        val defaultDistrict = activeLocation.district.ifBlank { profile?.district.orEmpty() }
        var title by remember { mutableStateOf("") }
        var eqType by remember { mutableStateOf("TRACTOR") }
        var hourly by remember { mutableStateOf("600") }
        var daily by remember { mutableStateOf("3500") }
        var listingState by remember { mutableStateOf(defaultState) }
        var listingDistrict by remember { mutableStateOf(defaultDistrict) }
        var formError by remember { mutableStateOf<String?>(null) }
        val equipTypes = remember { listOf("TRACTOR", "HARVESTER", "ROTAVATOR", "CULTIVATOR", "SPRAYER", "THRESHER", "OTHER") }
        AlertDialog(
            onDismissRequest = { showEquipDialog = false },
            title = { Text(tr(language, "कृषि यंत्र जोड़ें", "List Farm Equipment")) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(equipTypes, key = { it }) { t ->
                            FilterChip(selected = eqType == t, onClick = { eqType = t }, label = { Text(t) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it; formError = null }, label = { Text(tr(language, "यंत्र विवरण *", "Machinery Title *")) }, singleLine = true)
                    OutlinedTextField(value = hourly, onValueChange = { hourly = it.filter { c -> c.isDigit() } }, label = { Text(tr(language, "प्रति घंटा किराया (₹)", "Hourly Rate (₹)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(value = daily, onValueChange = { daily = it.filter { c -> c.isDigit() } }, label = { Text(tr(language, "दैनिक किराया (₹)", "Daily Rate (₹)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    IndianStateDropdownField(
                        language = language,
                        selectedState = listingState,
                        onSelectState = { listingState = it; formError = null }
                    )
                    OutlinedTextField(value = listingDistrict, onValueChange = { listingDistrict = it; formError = null }, label = { Text(tr(language, "जिला *", "District *")) }, singleLine = true)
                    Surface(color = MintSurface, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr(language, "किरायेदार आपसे निजी 1-से-1 चैट में संपर्क करेंगे। फोन नंबर साझा नहीं किया जाएगा।", "Renters will message you in private 1-to-1 chat. Phone numbers stay private."),
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestGreen
                            )
                        }
                    }
                    if (!formError.isNullOrBlank()) {
                        Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when {
                        title.trim().length < 2 -> formError = tr(language, "कृपया यंत्र का विवरण दर्ज करें", "Please enter machinery title (min 2 chars)")
                        listingState.trim().length < 2 -> formError = tr(language, "कृपया राज्य चुनें", "Please select state")
                        listingDistrict.trim().length < 2 -> formError = tr(language, "कृपया जिला दर्ज करें", "Please enter district (min 2 chars)")
                        else -> onAddEquipmentListing(
                            EquipmentListing(
                                ownerName = profile?.farmerName?.ifBlank { "Farmer" } ?: "Farmer",
                                equipmentType = eqType,
                                title = title.trim(),
                                hourlyRateInr = hourly.toDoubleOrNull() ?: 0.0,
                                dailyRateInr = daily.toDoubleOrNull() ?: 0.0,
                                state = listingState.trim(),
                                district = listingDistrict.trim()
                            )
                        ) { showEquipDialog = false }
                    }
                }) { Text(tr(language, "जोड़ें", "Post")) }
            },
            dismissButton = { TextButton(onClick = { showEquipDialog = false }) { Text(tr(language, "रद्द करें", "Cancel")) } }
        )
    }
}
