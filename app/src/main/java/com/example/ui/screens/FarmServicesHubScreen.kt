package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.EnquiryStatus
import com.example.data.model.FarmServiceType
import com.example.data.model.FarmerProfile
import com.example.data.model.LabourListing
import com.example.data.model.LabourListingMode
import com.example.data.model.MachineryListing
import com.example.data.model.SavedServiceItem
import com.example.data.model.ServiceCategoryConfig
import com.example.data.model.ServiceEnquiry
import com.example.data.model.ServiceProviderProfile
import com.example.data.model.StorageFacility
import com.example.data.model.VerificationStatus
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.KisanTopBar
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface

@Composable
fun FarmServicesHubScreen(
    language: AppLanguage,
    isAdmin: Boolean,
    profile: FarmerProfile?,
    categories: List<ServiceCategoryConfig>,
    providerProfile: ServiceProviderProfile?,
    myLabourListings: List<LabourListing>,
    myStorageFacilities: List<StorageFacility>,
    myMachineryListings: List<MachineryListing>,
    farmerEnquiries: List<ServiceEnquiry>,
    providerEnquiries: List<ServiceEnquiry>,
    savedServices: List<SavedServiceItem>,
    onOpenLabour: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenMachinery: () -> Unit,
    onOpenEquipment: () -> Unit = {},
    onOpenBuySell: () -> Unit = {},
    onSaveProviderProfile: (ServiceProviderProfile, Boolean, () -> Unit) -> Unit,
    onSaveLabourListing: (LabourListing, Boolean, () -> Unit) -> Unit,
    onSaveStorageFacility: (StorageFacility, Boolean, () -> Unit) -> Unit,
    onSaveMachineryListing: (MachineryListing, Boolean, () -> Unit) -> Unit,
    onCompressPhoto: (Uri, (String) -> Unit) -> Unit,
    onUpdateAvailability: (FarmServiceType, String, String) -> Unit,
    onDeleteListing: (FarmServiceType, String) -> Unit,
    onCancelEnquiry: (String) -> Unit,
    onRespondEnquiry: (String, EnquiryStatus, String, String, () -> Unit) -> Unit,
    onRemoveSaved: (SavedServiceItem) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var showProviderDialog by remember { mutableStateOf(false) }
    var editingLabour by remember { mutableStateOf<LabourListing?>(null) }
    var editingStorage by remember { mutableStateOf<StorageFacility?>(null) }
    var editingMachinery by remember { mutableStateOf<MachineryListing?>(null) }
    var respondingEnquiry by remember { mutableStateOf<ServiceEnquiry?>(null) }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "कृषि सेवाएं केंद्र", "Farm Services Hub"),
                subtitle = tr(language, "सेवाएं, पूछताछ, पसंदीदा व प्रदाता प्रोफ़ाइल", "Services, enquiries, favourites & provider studio"),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("farm_services_hub_screen")
        ) {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(tr(language, "सभी सेवाएं", "Services")) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("${tr(language, "मेरी पूछताछ", "My Enquiries")} (${farmerEnquiries.size})") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("${tr(language, "पसंदीदा", "Saved")} (${savedServices.size})") }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("${tr(language, "प्रदाता स्टूडियो", "Provider Studio")} (${providerEnquiries.count { it.status == EnquiryStatus.PENDING.name }})") }
                )
            }

            when (selectedTab) {
                0 -> ServicesDirectoryTab(
                    language = language,
                    categories = categories,
                    onOpenLabour = onOpenLabour,
                    onOpenStorage = onOpenStorage,
                    onOpenMachinery = onOpenMachinery,
                    onOpenEquipment = onOpenEquipment,
                    onOpenBuySell = onOpenBuySell,
                    onOpenProviderStudio = { selectedTab = 3 }
                )
                1 -> FarmerEnquiriesTab(
                    language = language,
                    enquiries = farmerEnquiries,
                    onCancelEnquiry = onCancelEnquiry
                )
                2 -> SavedServicesTab(
                    language = language,
                    saved = savedServices,
                    onOpenCategory = { type ->
                        when (type) {
                            FarmServiceType.LABOUR_CONNECT -> onOpenLabour()
                            FarmServiceType.STORAGE_FINDER -> onOpenStorage()
                            FarmServiceType.MACHINERY_RENTAL -> onOpenMachinery()
                        }
                    },
                    onRemove = onRemoveSaved
                )
                3 -> ProviderStudioTab(
                    language = language,
                    providerProfile = providerProfile,
                    myLabour = myLabourListings,
                    myStorage = myStorageFacilities,
                    myMachinery = myMachineryListings,
                    incomingEnquiries = providerEnquiries,
                    onRegisterOrEditProvider = { showProviderDialog = true },
                    onAddLabour = { editingLabour = LabourListing() },
                    onAddStorage = { editingStorage = StorageFacility() },
                    onAddMachinery = { editingMachinery = MachineryListing() },
                    onEditLabour = { editingLabour = it },
                    onEditStorage = { editingStorage = it },
                    onEditMachinery = { editingMachinery = it },
                    onUpdateAvailability = onUpdateAvailability,
                    onDeleteListing = onDeleteListing,
                    onRespondEnquiry = { respondingEnquiry = it }
                )
            }
        }
    }

    if (showProviderDialog) {
        ProviderProfileEditorDialog(
            language = language,
            profile = profile,
            existing = providerProfile,
            onDismiss = { showProviderDialog = false },
            onSave = { updated ->
                onSaveProviderProfile(updated, providerProfile == null) { showProviderDialog = false }
            }
        )
    }

    editingLabour?.let { current ->
        LabourListingEditorDialog(
            language = language,
            initialMode = LabourListingMode.fromRaw(current.listingMode),
            profile = profile,
            existing = current.takeIf { it.id.isNotBlank() },
            onCompressPhoto = onCompressPhoto,
            onDismiss = { editingLabour = null },
            onSave = { saved -> onSaveLabourListing(saved, isAdmin) { editingLabour = null } }
        )
    }

    editingStorage?.let { current ->
        StorageFacilityEditorDialog(
            language = language,
            profile = profile,
            existing = current.takeIf { it.id.isNotBlank() },
            onCompressPhoto = onCompressPhoto,
            onDismiss = { editingStorage = null },
            onSave = { saved -> onSaveStorageFacility(saved, isAdmin) { editingStorage = null } }
        )
    }

    editingMachinery?.let { current ->
        MachineryListingEditorDialog(
            language = language,
            profile = profile,
            existing = current.takeIf { it.id.isNotBlank() },
            onCompressPhoto = onCompressPhoto,
            onDismiss = { editingMachinery = null },
            onSave = { saved -> onSaveMachineryListing(saved, isAdmin) { editingMachinery = null } }
        )
    }

    respondingEnquiry?.let { target ->
        ProviderEnquiryResponseDialog(
            language = language,
            enquiry = target,
            defaultContact = providerProfile?.contactPhone.orEmpty(),
            onDismiss = { respondingEnquiry = null },
            onSubmit = { status, reply, contact ->
                onRespondEnquiry(target.id, status, reply, contact) { respondingEnquiry = null }
            }
        )
    }
}

@Composable
private fun ServicesDirectoryTab(
    language: AppLanguage,
    categories: List<ServiceCategoryConfig>,
    onOpenLabour: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenMachinery: () -> Unit,
    onOpenEquipment: () -> Unit,
    onOpenBuySell: () -> Unit,
    onOpenProviderStudio: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "free_farmer_banner") {
            Surface(color = MintSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = tr(
                        language,
                        "किसानों के लिए सभी कृषि सेवाएं खोजना और पूछताछ भेजना पूरी तरह निःशुल्क है।",
                        "Browsing services and submitting basic enquiries is always 100% free for farmers."
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        val itemsList = listOf(
            Triple(FarmServiceType.LABOUR_CONNECT, R.drawable.img_service_labour_1798745938283, onOpenLabour),
            Triple(FarmServiceType.STORAGE_FINDER, R.drawable.img_service_storage_1798745938833, onOpenStorage),
            Triple(FarmServiceType.MACHINERY_RENTAL, R.drawable.img_service_machinery_1798745938696, onOpenMachinery)
        )
        items(itemsList, key = { it.first.name }) { (type, drawableRes, onClick) ->
            val cfg = categories.firstOrNull { it.serviceType == type.name }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onClick),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = drawableRes,
                        contentDescription = type.titleEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 96.dp, height = 78.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isEn) (cfg?.nameEn ?: type.titleEn) else (cfg?.nameHi ?: type.titleHi),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )
                        Text(
                            text = if (isEn) {
                                cfg?.descriptionEn?.ifBlank { "Explore verified local providers." } ?: "Explore verified local providers."
                            } else {
                                cfg?.descriptionHi?.ifBlank { "नज़दीकी सत्यापित सेवा प्रदाता खोजें।" } ?: "नज़दीकी सत्यापित सेवा प्रदाता खोजें।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!cfg?.promoBannerText.isNullOrBlank()) {
                            InfoBadge(text = cfg!!.promoBannerText, containerColor = MintSurface, contentColor = ForestGreen)
                        }
                    }
                }
            }
        }

        item(key = "service_equipment_rental") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenEquipment)
                    .testTag("hub_service_equipment_rental"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 96.dp, height = 78.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(HarvestGoldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = "Equipment Rental",
                            tint = DeepAmber,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = tr(language, "कृषि यंत्र किराया", "Equipment Rental"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )
                        Text(
                            text = tr(
                                language,
                                "स्थानीय किसानों से ट्रैक्टर, थ्रेशर, रोटावेटर व उपकरण सीधे किराए पर लें।",
                                "Rent tractors, threshers, rotavators & tools directly via 1-to-1 chat."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        InfoBadge(
                            text = tr(language, "नज़दीकी पहले • 1-से-1 चैट", "Nearby first • 1-to-1 chat"),
                            containerColor = HarvestGoldContainer,
                            contentColor = DeepAmber
                        )
                    }
                }
            }
        }

        item(key = "service_buy_sell_crops") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenBuySell)
                    .testTag("hub_service_buy_sell"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 96.dp, height = 78.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MintSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Buy & Sell Crops",
                            tint = ForestGreen,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = tr(language, "फसल खरीद-बिक्री", "Buy & Sell Crops"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )
                        Text(
                            text = tr(
                                language,
                                "नज़दीकी किसानों और खरीदारों के साथ सीधे फसल खरीदें और बेचें।",
                                "Buy and sell crops directly with nearby farmers and buyers."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        InfoBadge(
                            text = tr(language, "सीधी डील • कोई कमीशन नहीं", "Direct deals • Zero commission"),
                            containerColor = MintSurface,
                            contentColor = ForestGreen
                        )
                    }
                }
            }
        }

        item(key = "provider_cta_card") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MintSurface),
                border = BorderStroke(1.dp, FieldGreen.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr(language, "क्या आप सेवा प्रदाता हैं?", "Are you a Farm Service Provider?"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                    Text(
                        text = tr(
                            language,
                            "श्रमिक समूह, कोल्ड स्टोरेज, गोदाम या कृषि मशीनरी पंजीकृत करें और किसानों की पूछताछ सीधे प्राप्त करें।",
                            "Register your labour team, warehouse, cold storage, or machinery to receive farmer enquiries directly."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestGreen.copy(alpha = 0.9f)
                    )
                    Button(
                        onClick = onOpenProviderStudio,
                        colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("hub_open_provider_studio_btn")
                    ) {
                        Icon(Icons.Default.BusinessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(language, "प्रदाता स्टूडियो खोलें", "Open Provider Studio"))
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmerEnquiriesTab(
    language: AppLanguage,
    enquiries: List<ServiceEnquiry>,
    onCancelEnquiry: (String) -> Unit
) {
    if (enquiries.isEmpty()) {
        LazyColumn(contentPadding = PaddingValues(16.dp)) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.MarkEmailUnread,
                    title = tr(language, "अभी तक कोई पूछताछ नहीं भेजी गई", "No enquiries submitted yet"),
                    subtitle = tr(
                        language,
                        "किसी भी श्रमिक, भंडारण या मशीनरी सेवा से पूछताछ भेजने के बाद आप यहाँ उसकी स्थिति देख सकते हैं।",
                        "Once you enquire on any Labour, Storage, or Machinery listing, track live provider responses here."
                    )
                )
            }
        }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(enquiries, key = { it.id }) { enq ->
            val st = EnquiryStatus.fromRaw(enq.status)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = enq.listingTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        EnquiryStatusPill(language, enq.status)
                    }
                    Text(
                        text = "${tr(language, "प्रदाता", "Provider")}: ${enq.providerName} • ID: ${enq.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (enq.preferredDate.isNotBlank() || enq.quantityOrDuration.isNotBlank()) {
                        Text(
                            text = listOf(enq.preferredDate, enq.quantityOrDuration).filter { it.isNotBlank() }.joinToString(" • "),
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestGreen
                        )
                    }
                    Text(enq.message, style = MaterialTheme.typography.bodySmall)

                    if (enq.providerResponse.isNotBlank() || enq.providerContactShared.isNotBlank()) {
                        Surface(color = MintSurface, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (enq.providerResponse.isNotBlank()) {
                                    Text(
                                        text = "${tr(language, "प्रदाता का उत्तर", "Provider Response")}: ${enq.providerResponse}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ForestGreen
                                    )
                                }
                                if (enq.providerContactShared.isNotBlank()) {
                                    Text(
                                        text = "${tr(language, "साझा संपर्क", "Shared Contact")}: ${enq.providerContactShared}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen
                                    )
                                }
                            }
                        }
                    }

                    if (!st.isTerminal) {
                        OutlinedButton(
                            onClick = { onCancelEnquiry(enq.id) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(tr(language, "पूछताछ रद्द करें", "Cancel Enquiry"), color = AlertRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedServicesTab(
    language: AppLanguage,
    saved: List<SavedServiceItem>,
    onOpenCategory: (FarmServiceType) -> Unit,
    onRemove: (SavedServiceItem) -> Unit
) {
    if (saved.isEmpty()) {
        LazyColumn(contentPadding = PaddingValues(16.dp)) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Bookmark,
                    title = tr(language, "कोई पसंदीदा सेवा सहेजी नहीं गई", "No saved services yet"),
                    subtitle = tr(
                        language,
                        "किसी भी सेवा कार्ड पर बुकमार्क आइकन दबाकर पसंदीदा प्रदाताओं को सहेजें।",
                        "Tap the bookmark icon on any listing to save favourite providers for quick access."
                    )
                )
            }
        }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(saved, key = { it.id }) { item ->
            val type = FarmServiceType.fromRaw(item.serviceCategory)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenCategory(type) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        InfoBadge(
                            text = tr(language, type.titleHi, type.titleEn),
                            containerColor = MintSurface,
                            contentColor = ForestGreen
                        )
                        Text(item.listingTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = listOf(item.providerName, item.locationSummary, item.priceSummary)
                                .filter { it.isNotBlank() }
                                .joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onRemove(item) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove saved", tint = AlertRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderStudioTab(
    language: AppLanguage,
    providerProfile: ServiceProviderProfile?,
    myLabour: List<LabourListing>,
    myStorage: List<StorageFacility>,
    myMachinery: List<MachineryListing>,
    incomingEnquiries: List<ServiceEnquiry>,
    onRegisterOrEditProvider: () -> Unit,
    onAddLabour: () -> Unit,
    onAddStorage: () -> Unit,
    onAddMachinery: () -> Unit,
    onEditLabour: (LabourListing) -> Unit,
    onEditStorage: (StorageFacility) -> Unit,
    onEditMachinery: (MachineryListing) -> Unit,
    onUpdateAvailability: (FarmServiceType, String, String) -> Unit,
    onDeleteListing: (FarmServiceType, String) -> Unit,
    onRespondEnquiry: (ServiceEnquiry) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "provider_profile_card") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, FieldGreen.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = providerProfile?.businessName ?: tr(language, "सेवा प्रदाता पंजीकरण", "Register as Service Provider"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )
                        providerProfile?.let {
                            val st = VerificationStatus.fromRaw(it.verificationStatus)
                            InfoBadge(
                                text = "${tr(language, st.labelHi, st.labelEn)} • ${it.subscriptionPlan}",
                                containerColor = if (st == VerificationStatus.APPROVED) MintSurface else HarvestGoldContainer,
                                contentColor = if (st == VerificationStatus.APPROVED) ForestGreen else DeepAmber
                            )
                        }
                    }
                    Text(
                        text = providerProfile?.let {
                            "${it.ownerName} • ${it.district}, ${it.state} • ${it.businessHours}"
                        } ?: tr(
                            language,
                            "अपना व्यवसाय विवरण, सेवा क्षेत्र और श्रेणियां जोड़ें ताकि एडमिन सत्यापन के बाद किसान आपसे जुड़ सकें।",
                            "Create your provider business profile with service categories, area, and hours for verification."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onRegisterOrEditProvider,
                        colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("provider_register_or_edit_btn")
                    ) {
                        Text(
                            if (providerProfile == null) tr(language, "प्रदाता खाता पंजीकृत करें", "Register Provider Profile")
                            else tr(language, "प्रदाता प्रोफ़ाइल संपादित करें", "Edit Provider Profile")
                        )
                    }
                }
            }
        }

        item(key = "provider_add_listing_row") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = tr(language, "नई सेवा जोड़ें", "Publish New Listing"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onAddLabour, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr(language, "श्रमिक", "Labour"), maxLines = 1)
                    }
                    OutlinedButton(onClick = onAddStorage, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Warehouse, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr(language, "गोदाम", "Storage"), maxLines = 1)
                    }
                    OutlinedButton(onClick = onAddMachinery, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Agriculture, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr(language, "मशीन", "Machinery"), maxLines = 1)
                    }
                }
            }
        }

        // Incoming Enquiries
        item(key = "incoming_enquiries_header") {
            Text(
                text = "${tr(language, "प्राप्त किसान पूछताछ", "Incoming Farmer Enquiries")} (${incomingEnquiries.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
        }
        if (incomingEnquiries.isEmpty()) {
            item(key = "no_incoming_enq") {
                Text(
                    text = tr(language, "अभी कोई प्राप्त पूछताछ नहीं है।", "No incoming enquiries yet."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(incomingEnquiries, key = { "prov_enq_${it.id}" }) { enq ->
                val st = EnquiryStatus.fromRaw(enq.status)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(enq.listingTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            EnquiryStatusPill(language, enq.status)
                        }
                        Text(
                            text = "${tr(language, "किसान", "Farmer")}: ${enq.farmerName} • ${enq.farmerLocation}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestGreen
                        )
                        if (enq.farmerPhone.isNotBlank()) {
                            Text("${tr(language, "फ़ोन", "Phone")}: ${enq.farmerPhone}", style = MaterialTheme.typography.labelSmall)
                        }
                        if (enq.preferredDate.isNotBlank() || enq.quantityOrDuration.isNotBlank()) {
                            Text(
                                listOf(enq.preferredDate, enq.quantityOrDuration).filter { it.isNotBlank() }.joinToString(" • "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(enq.message, style = MaterialTheme.typography.bodySmall)
                        if (!st.isTerminal) {
                            Button(
                                onClick = { onRespondEnquiry(enq) },
                                colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(tr(language, "उत्तर दें / स्थिति बदलें", "Respond / Update Status"))
                            }
                        }
                    }
                }
            }
        }

        // My Listings
        item(key = "my_listings_header") {
            Text(
                text = "${tr(language, "मेरी प्रकाशित सूचियां", "My Service Listings")} (${myLabour.size + myStorage.size + myMachinery.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
        }
        items(myLabour, key = { "my_lab_${it.id}" }) { item ->
            ProviderOwnedListingRow(
                language = language,
                type = FarmServiceType.LABOUR_CONNECT,
                title = item.title,
                subtitle = "${item.workCategory} • ${item.district}, ${item.state}",
                verificationStatus = item.verificationStatus,
                availabilityStatus = item.availabilityStatus,
                nextAvailability = if (item.availabilityStatus == "AVAILABLE") "BUSY" else "AVAILABLE",
                onToggleAvailability = { onUpdateAvailability(FarmServiceType.LABOUR_CONNECT, item.id, it) },
                onEdit = { onEditLabour(item) },
                onDelete = { onDeleteListing(FarmServiceType.LABOUR_CONNECT, item.id) }
            )
        }
        items(myStorage, key = { "my_sto_${it.id}" }) { item ->
            ProviderOwnedListingRow(
                language = language,
                type = FarmServiceType.STORAGE_FINDER,
                title = item.title,
                subtitle = "${item.storageCategory} • ${item.district}, ${item.state}",
                verificationStatus = item.verificationStatus,
                availabilityStatus = item.availabilityStatus,
                nextAvailability = if (item.availabilityStatus == "AVAILABLE") "FULL" else "AVAILABLE",
                onToggleAvailability = { onUpdateAvailability(FarmServiceType.STORAGE_FINDER, item.id, it) },
                onEdit = { onEditStorage(item) },
                onDelete = { onDeleteListing(FarmServiceType.STORAGE_FINDER, item.id) }
            )
        }
        items(myMachinery, key = { "my_mac_${it.id}" }) { item ->
            ProviderOwnedListingRow(
                language = language,
                type = FarmServiceType.MACHINERY_RENTAL,
                title = item.title,
                subtitle = "${item.machineryCategory} • ${item.district}, ${item.state}",
                verificationStatus = item.verificationStatus,
                availabilityStatus = item.availabilityStatus,
                nextAvailability = if (item.availabilityStatus == "AVAILABLE") "BOOKED" else "AVAILABLE",
                onToggleAvailability = { onUpdateAvailability(FarmServiceType.MACHINERY_RENTAL, item.id, it) },
                onEdit = { onEditMachinery(item) },
                onDelete = { onDeleteListing(FarmServiceType.MACHINERY_RENTAL, item.id) }
            )
        }
    }
}

@Composable
private fun ProviderOwnedListingRow(
    language: AppLanguage,
    type: FarmServiceType,
    title: String,
    subtitle: String,
    verificationStatus: String,
    availabilityStatus: String,
    nextAvailability: String,
    onToggleAvailability: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val st = VerificationStatus.fromRaw(verificationStatus)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                InfoBadge(text = tr(language, type.titleHi, type.titleEn), containerColor = MintSurface, contentColor = ForestGreen)
                InfoBadge(
                    text = tr(language, st.labelHi, st.labelEn),
                    containerColor = if (st == VerificationStatus.APPROVED) MintSurface else HarvestGoldContainer,
                    contentColor = if (st == VerificationStatus.APPROVED) ForestGreen else DeepAmber
                )
            }
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onToggleAvailability(nextAvailability) },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("$availabilityStatus → $nextAvailability")
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit listing", tint = ForestGreen)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete listing", tint = AlertRed)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProviderProfileEditorDialog(
    language: AppLanguage,
    profile: FarmerProfile?,
    existing: ServiceProviderProfile?,
    onDismiss: () -> Unit,
    onSave: (ServiceProviderProfile) -> Unit
) {
    var businessName by remember { mutableStateOf(existing?.businessName.orEmpty()) }
    var ownerName by remember { mutableStateOf(existing?.ownerName ?: profile?.farmerName.orEmpty()) }
    var selectedCategories by remember {
        mutableStateOf(existing?.serviceCategories?.toSet() ?: setOf(FarmServiceType.MACHINERY_RENTAL.name))
    }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var state by remember { mutableStateOf(existing?.state ?: profile?.state.orEmpty()) }
    var district by remember { mutableStateOf(existing?.district ?: profile?.district.orEmpty()) }
    var tehsil by remember { mutableStateOf(existing?.tehsil.orEmpty()) }
    var village by remember { mutableStateOf(existing?.village ?: profile?.village.orEmpty()) }
    var hours by remember { mutableStateOf(existing?.businessHours ?: "7:00 AM - 7:00 PM") }
    var phone by remember { mutableStateOf(existing?.contactPhone ?: profile?.mobileNumber.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(language, "सेवा प्रदाता प्रोफ़ाइल", "Service Provider Profile"), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it; errorMsg = null },
                    label = { Text(tr(language, "व्यवसाय / समूह का नाम *", "Business / Group Name *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text(tr(language, "मालिक का नाम *", "Owner Name *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(tr(language, "सेवा श्रेणियां चुनें *", "Select Service Categories *"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FarmServiceType.entries.forEach { t ->
                        val active = t.name in selectedCategories
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedCategories = if (active && selectedCategories.size > 1) {
                                    selectedCategories - t.name
                                } else {
                                    selectedCategories + t.name
                                }
                            },
                            label = { Text(tr(language, t.titleHi, t.titleEn)) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State *") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("District *") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = tehsil, onValueChange = { tehsil = it }, label = { Text("Tehsil") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text("Village") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(tr(language, "संपर्क नंबर (निजी - केवल सत्यापन हेतु)", "Contact Phone (Private - Admin verification only)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hours,
                    onValueChange = { hours = it },
                    label = { Text(tr(language, "कार्य समय", "Business Hours")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(tr(language, "सेवा विवरण", "Service Description")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                errorMsg?.let { Text(it, color = AlertRed, style = MaterialTheme.typography.labelSmall) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(language, "रद्द करें", "Cancel")) } },
        confirmButton = {
            Button(
                onClick = {
                    if (businessName.trim().length < 2 || ownerName.trim().length < 2 || state.trim().length < 2 || district.trim().length < 2) {
                        errorMsg = tr(language, "व्यवसाय नाम, मालिक का नाम, राज्य व जिला आवश्यक हैं।", "Business name, owner name, state and district are required.")
                        return@Button
                    }
                    onSave(
                        (existing ?: ServiceProviderProfile()).copy(
                            businessName = businessName.trim(),
                            ownerName = ownerName.trim(),
                            serviceCategories = selectedCategories.toList(),
                            description = description.trim(),
                            state = state.trim(),
                            district = district.trim(),
                            tehsil = tehsil.trim(),
                            village = village.trim(),
                            businessHours = hours.trim(),
                            contactPhone = phone.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = FieldGreen)
            ) { Text(tr(language, "सहेजें", "Save Profile")) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProviderEnquiryResponseDialog(
    language: AppLanguage,
    enquiry: ServiceEnquiry,
    defaultContact: String,
    onDismiss: () -> Unit,
    onSubmit: (EnquiryStatus, String, String) -> Unit
) {
    var status by remember { mutableStateOf(EnquiryStatus.ACCEPTED) }
    var response by remember { mutableStateOf(enquiry.providerResponse) }
    var sharedContact by remember { mutableStateOf(enquiry.providerContactShared.ifBlank { defaultContact }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(language, "पूछताछ पर प्रतिक्रिया दें", "Respond to Farmer Enquiry"), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("${enquiry.farmerName} • ${enquiry.listingTitle}", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        EnquiryStatus.ACCEPTED,
                        EnquiryStatus.CONTACTED,
                        EnquiryStatus.COMPLETED,
                        EnquiryStatus.REJECTED
                    ).forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(tr(language, st.labelHi, st.labelEn)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = response,
                    onValueChange = { response = it },
                    label = { Text(tr(language, "किसान के लिए संदेश", "Message to Farmer")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sharedContact,
                    onValueChange = { sharedContact = it },
                    label = { Text(tr(language, "साझा करने हेतु संपर्क नंबर (वैकल्पिक)", "Contact to share with farmer (optional)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(language, "रद्द करें", "Cancel")) } },
        confirmButton = {
            Button(
                onClick = { onSubmit(status, response.trim(), sharedContact.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = FieldGreen)
            ) { Text(tr(language, "अपडेट करें", "Update Enquiry")) }
        }
    )
}
