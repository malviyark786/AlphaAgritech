package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.FarmServiceType
import com.example.data.model.LabourListing
import com.example.data.model.MachineryListing
import com.example.data.model.ServiceCategoryConfig
import com.example.data.model.ServiceEnquiry
import com.example.data.model.ServiceListingReport
import com.example.data.model.ServiceProviderProfile
import com.example.data.model.StorageFacility
import com.example.data.model.VerificationStatus
import com.example.domain.FarmServicesFilterEngine
import com.example.i18n.AppLanguage
import com.example.ui.components.InfoBadge
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminFarmServicesTab(
    labourListings: List<LabourListing>,
    storageFacilities: List<StorageFacility>,
    machineryListings: List<MachineryListing>,
    providers: List<ServiceProviderProfile>,
    enquiries: List<ServiceEnquiry>,
    reports: List<ServiceListingReport>,
    categories: List<ServiceCategoryConfig>,
    onModerateListing: (FarmServiceType, String, VerificationStatus, Boolean?, Boolean?, String?, Boolean?) -> Unit,
    onModerateProvider: (String, VerificationStatus, String, String) -> Unit,
    onSaveCategoryConfig: (ServiceCategoryConfig, () -> Unit) -> Unit,
    onResolveReport: (String, String, String) -> Unit,
    onSeedStarterServices: () -> Unit
) {
    var subSection by remember { mutableIntStateOf(0) }
    var editingCategory by remember { mutableStateOf<ServiceCategoryConfig?>(null) }

    val districtStats = remember(labourListings, storageFacilities, machineryListings) {
        FarmServicesFilterEngine.computeDistrictStats(labourListings, storageFacilities, machineryListings)
    }

    val pendingTotal = labourListings.count { it.verificationStatus == VerificationStatus.PENDING.name } +
        storageFacilities.count { it.verificationStatus == VerificationStatus.PENDING.name } +
        machineryListings.count { it.verificationStatus == VerificationStatus.PENDING.name }

    val subTabs = listOf(
        "Stats & Seed",
        "Listings ($pendingTotal pending)",
        "Providers (${providers.size})",
        "Enquiries (${enquiries.size})",
        "Reports (${reports.count { it.status == "OPEN" }})",
        "Categories & Pricing"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_farm_services_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "admin_services_subtabs") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subTabs.indices.toList()) { idx ->
                    FilterChip(
                        selected = subSection == idx,
                        onClick = { subSection = idx },
                        label = { Text(subTabs[idx]) }
                    )
                }
            }
        }

        when (subSection) {
            0 -> {
                item(key = "admin_services_summary") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Farm Services Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                            Text(
                                "Labour: ${labourListings.size} • Storage: ${storageFacilities.size} • Machinery: ${machineryListings.size} • Providers: ${providers.size} • Enquiries: ${enquiries.size}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Button(
                                onClick = onSeedStarterServices,
                                colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("admin_seed_farm_services_btn")
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Seed Starter Verified Farm Services & Categories")
                            }
                        }
                    }
                }
                item(key = "district_stats_header") {
                    Text(
                        text = "District-Wise Service Statistics (${districtStats.size} districts)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }
                if (districtStats.isEmpty()) {
                    item(key = "district_stats_empty") {
                        Text("No listings yet. Tap Seed Starter Farm Services above to populate initial verified listings.", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    items(districtStats, key = { "${it.state}_${it.district}" }) { stat ->
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(stat.district, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(stat.state, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    "L:${stat.labourCount} • S:${stat.storageCount} • M:${stat.machineryCount} (Total ${stat.totalCount})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ForestGreen
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                items(labourListings, key = { "adm_lab_${it.id}" }) { item ->
                    AdminListingModerationCard(
                        type = FarmServiceType.LABOUR_CONNECT,
                        title = item.title,
                        subtitle = "${item.providerName} • ${item.district}, ${item.state}",
                        status = item.verificationStatus,
                        featured = item.featured,
                        sponsored = item.sponsored,
                        showCapacityVerify = false,
                        capacityVerified = false,
                        onUpdate = { st, feat, spon, capVer ->
                            onModerateListing(FarmServiceType.LABOUR_CONNECT, item.id, st, feat, spon, if (spon == true) "Sponsored" else "", capVer)
                        }
                    )
                }
                items(storageFacilities, key = { "adm_sto_${it.id}" }) { item ->
                    AdminListingModerationCard(
                        type = FarmServiceType.STORAGE_FINDER,
                        title = item.title,
                        subtitle = "${item.providerName} • ${item.availableCapacityMt.toInt()} MT • ${item.district}, ${item.state}",
                        status = item.verificationStatus,
                        featured = item.featured,
                        sponsored = item.sponsored,
                        showCapacityVerify = true,
                        capacityVerified = item.capacityVerified,
                        onUpdate = { st, feat, spon, capVer ->
                            onModerateListing(FarmServiceType.STORAGE_FINDER, item.id, st, feat, spon, if (spon == true) "Sponsored" else "", capVer)
                        }
                    )
                }
                items(machineryListings, key = { "adm_mac_${it.id}" }) { item ->
                    AdminListingModerationCard(
                        type = FarmServiceType.MACHINERY_RENTAL,
                        title = item.title,
                        subtitle = "${item.providerName} • ${item.machineryCategory} • ${item.district}, ${item.state}",
                        status = item.verificationStatus,
                        featured = item.featured,
                        sponsored = item.sponsored,
                        showCapacityVerify = false,
                        capacityVerified = false,
                        onUpdate = { st, feat, spon, capVer ->
                            onModerateListing(FarmServiceType.MACHINERY_RENTAL, item.id, st, feat, spon, if (spon == true) "Sponsored" else "", capVer)
                        }
                    )
                }
            }

            2 -> {
                items(providers, key = { "adm_prov_${it.id}" }) { prov ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(prov.businessName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                InfoBadge(
                                    text = "${prov.verificationStatus} • ${prov.subscriptionPlan}",
                                    containerColor = if (prov.verificationStatus == "APPROVED") MintSurface else HarvestGoldContainer,
                                    contentColor = if (prov.verificationStatus == "APPROVED") ForestGreen else DeepAmber
                                )
                            }
                            Text(
                                "${prov.ownerName} • ${prov.district}, ${prov.state} • Phone: ${prov.contactPhone.ifBlank { "N/A" }}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text("Categories: ${prov.serviceCategories.joinToString(", ")}", style = MaterialTheme.typography.labelSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { onModerateProvider(prov.id, VerificationStatus.APPROVED, prov.subscriptionPlan, "Business verified") }) {
                                    Text("Approve")
                                }
                                OutlinedButton(onClick = { onModerateProvider(prov.id, VerificationStatus.APPROVED, "FEATURED", "Featured Partner") }) {
                                    Text("Set Featured")
                                }
                                OutlinedButton(onClick = { onModerateProvider(prov.id, VerificationStatus.APPROVED, "PARTNER", "Business Partner") }) {
                                    Text("Set Partner")
                                }
                                OutlinedButton(onClick = { onModerateProvider(prov.id, VerificationStatus.SUSPENDED, prov.subscriptionPlan, "Suspended by admin") }) {
                                    Text("Suspend", color = AlertRed)
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                items(enquiries, key = { "adm_enq_${it.id}" }) { enq ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(enq.listingTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                EnquiryStatusPill(AppLanguage.EN, enq.status)
                            }
                            Text("Farmer: ${enq.farmerName} → Provider: ${enq.providerName}", style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                            Text(enq.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            4 -> {
                items(reports, key = { "adm_rep_${it.id}" }) { rep ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(rep.listingTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                InfoBadge(
                                    text = rep.status,
                                    containerColor = if (rep.status == "OPEN") AlertRedContainer else MintSurface,
                                    contentColor = if (rep.status == "OPEN") AlertRed else ForestGreen
                                )
                            }
                            Text("Reason: ${rep.reason} • By: ${rep.reporterName}", style = MaterialTheme.typography.labelMedium, color = AlertRed)
                            if (rep.details.isNotBlank()) Text(rep.details, style = MaterialTheme.typography.bodySmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { onResolveReport(rep.id, "REVIEWED", "Reviewed by admin") }) { Text("Mark Reviewed") }
                                OutlinedButton(onClick = {
                                    onModerateListing(FarmServiceType.fromRaw(rep.serviceCategory), rep.listingId, VerificationStatus.SUSPENDED, null, null, null, null)
                                    onResolveReport(rep.id, "ACTION_TAKEN", "Listing suspended")
                                }) { Text("Suspend Listing", color = AlertRed) }
                                OutlinedButton(onClick = { onResolveReport(rep.id, "DISMISSED", "No policy violation") }) { Text("Dismiss") }
                            }
                        }
                    }
                }
            }

            5 -> {
                item(key = "monetization_note") {
                    Surface(color = MintSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Basic farmer browsing & enquiries remain FREE. Configure optional provider featured boosts, sponsored cards, and partnership plans below:",
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestGreen,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                items(categories, key = { "adm_cat_${it.id}" }) { cat ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${cat.nameEn} (${cat.nameHi})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                                OutlinedButton(onClick = { editingCategory = cat }) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit Pricing")
                                }
                            }
                            Text(
                                "Free Listings: ${if (cat.freeListingEnabled) "Enabled" else "Off"} • Featured: ₹${cat.featuredListingFeeInr.toInt()} • Sponsored: ₹${cat.sponsoredCampaignFeeInr.toInt()} • Partner: ₹${cat.partnershipPlanFeeInr.toInt()}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }

    editingCategory?.let { cat ->
        AdminCategoryPricingDialog(
            initial = cat,
            onDismiss = { editingCategory = null },
            onSave = { updated -> onSaveCategoryConfig(updated) { editingCategory = null } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminListingModerationCard(
    type: FarmServiceType,
    title: String,
    subtitle: String,
    status: String,
    featured: Boolean,
    sponsored: Boolean,
    showCapacityVerify: Boolean,
    capacityVerified: Boolean,
    onUpdate: (VerificationStatus, Boolean?, Boolean?, Boolean?) -> Unit
) {
    val st = VerificationStatus.fromRaw(status)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                InfoBadge(text = type.titleEn, containerColor = MintSurface, contentColor = ForestGreen)
                InfoBadge(
                    text = st.labelEn,
                    containerColor = if (st == VerificationStatus.APPROVED) MintSurface else HarvestGoldContainer,
                    contentColor = if (st == VerificationStatus.APPROVED) ForestGreen else DeepAmber
                )
                if (sponsored) InfoBadge(text = "Sponsored", containerColor = HarvestGoldContainer, contentColor = DeepAmber)
                if (featured) InfoBadge(text = "Featured", containerColor = HarvestGoldContainer, contentColor = DeepAmber)
                if (showCapacityVerify && capacityVerified) InfoBadge(text = "Capacity Verified", containerColor = MintSurface, contentColor = ForestGreen)
            }
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { onUpdate(VerificationStatus.APPROVED, featured, sponsored, capacityVerified) },
                    colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("Approve") }
                OutlinedButton(onClick = { onUpdate(VerificationStatus.REJECTED, false, false, false) }) { Text("Reject") }
                OutlinedButton(onClick = { onUpdate(VerificationStatus.SUSPENDED, false, false, false) }) { Text("Suspend", color = AlertRed) }
                OutlinedButton(onClick = { onUpdate(st, !featured, sponsored, capacityVerified) }) {
                    Text(if (featured) "Unfeature" else "Feature")
                }
                OutlinedButton(onClick = { onUpdate(st, featured, !sponsored, capacityVerified) }) {
                    Text(if (sponsored) "Remove Sponsor" else "Mark Sponsored")
                }
                if (showCapacityVerify) {
                    OutlinedButton(onClick = { onUpdate(st, featured, sponsored, !capacityVerified) }) {
                        Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (capacityVerified) "Unverify Cap" else "Verify Cap")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoryPricingDialog(
    initial: ServiceCategoryConfig,
    onDismiss: () -> Unit,
    onSave: (ServiceCategoryConfig) -> Unit
) {
    var nameEn by remember { mutableStateOf(initial.nameEn) }
    var nameHi by remember { mutableStateOf(initial.nameHi) }
    var freeEnabled by remember { mutableStateOf(initial.freeListingEnabled) }
    var featuredFee by remember { mutableStateOf(initial.featuredListingFeeInr.toInt().toString()) }
    var sponsoredFee by remember { mutableStateOf(initial.sponsoredCampaignFeeInr.toInt().toString()) }
    var partnerFee by remember { mutableStateOf(initial.partnershipPlanFeeInr.toInt().toString()) }
    var promoBanner by remember { mutableStateOf(initial.promoBannerText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Category & Monetization Plans", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Category Name (EN)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nameHi, onValueChange = { nameHi = it }, label = { Text("Category Name (HI)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Allow Free Provider Listings")
                    Switch(checked = freeEnabled, onCheckedChange = { freeEnabled = it })
                }
                OutlinedTextField(
                    value = featuredFee,
                    onValueChange = { featuredFee = it.filter { c -> c.isDigit() } },
                    label = { Text("Featured Listing Fee (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sponsoredFee,
                    onValueChange = { sponsoredFee = it.filter { c -> c.isDigit() } },
                    label = { Text("Sponsored Campaign Fee (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = partnerFee,
                    onValueChange = { partnerFee = it.filter { c -> c.isDigit() } },
                    label = { Text("Business Partnership Plan (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = promoBanner,
                    onValueChange = { promoBanner = it },
                    label = { Text("Promotional Banner Text") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            nameEn = nameEn.trim().ifBlank { initial.nameEn },
                            nameHi = nameHi.trim().ifBlank { initial.nameHi },
                            freeListingEnabled = freeEnabled,
                            featuredListingFeeInr = featuredFee.toDoubleOrNull() ?: 0.0,
                            sponsoredCampaignFeeInr = sponsoredFee.toDoubleOrNull() ?: 0.0,
                            partnershipPlanFeeInr = partnerFee.toDoubleOrNull() ?: 0.0,
                            promoBannerText = promoBanner.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = FieldGreen)
            ) { Text("Save Settings") }
        }
    )
}
