package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.firebase.AdminRole
import com.example.data.model.FarmerProfile
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.InfoBadge
import com.example.ui.components.KisanTopBar
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    profile: FarmerProfile?,
    userEmail: String?,
    adminRole: AdminRole,
    onEditProfile: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSubmitComplaint: (String, String, () -> Unit) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var showComplaintDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "किसान प्रोफ़ाइल एवं सेटिंग्स", "Farmer Profile"),
                subtitle = userEmail ?: ""
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Profile Card
            item(key = "profile_summary_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MintSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(30.dp))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.farmerName?.ifBlank { "Farmer" } ?: "Farmer",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = profile?.mobileNumber ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ForestGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (profile != null) {
                                    Text(
                                        text = "${profile.village}, ${profile.district}, ${profile.state} - ${profile.pinCode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (profile?.landArea != null) {
                            InfoBadge(
                                text = "${tr(language, "कुल भूमि", "Land")}: ${profile.landArea} ${profile.landUnit ?: "ACRE"}",
                                containerColor = MintSurface,
                                contentColor = ForestGreen
                            )
                        }

                        if (!profile?.cropPreferences.isNullOrEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                profile!!.cropPreferences.forEach { crop ->
                                    InfoBadge(
                                        text = crop,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onEditProfile,
                            modifier = Modifier.fillMaxWidth().testTag("edit_profile_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tr(language, "प्रोफ़ाइल संपादित करें", "Edit Farmer Profile"))
                        }
                    }
                }
            }

            // Verified Admin Panel Entry (Only visible to Super Admin / Content Manager)
            if (adminRole != AdminRole.NONE) {
                item(key = "admin_panel_entry") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = HarvestGoldContainer),
                        border = BorderStroke(1.dp, DeepAmber.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = DeepAmber)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "AlphaAgritech Admin Panel (${adminRole.name})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepAmber
                                )
                            }
                            Text(
                                text = tr(
                                    language,
                                    "फसल लेख जोड़ें/संपादित/प्रकाशित करें, सरकारी योजनाएं व सूचनाएं प्रबंधित करें — सभी बदलाव तुरंत किसान ऐप में दिखेंगे।",
                                    "Manage crop guides, publish/unpublish articles, broadcast notifications, and view farmers synced live via shared Firestore."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepAmber
                            )
                            Button(
                                onClick = onOpenAdminPanel,
                                modifier = Modifier.fillMaxWidth().testTag("open_admin_panel_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(tr(language, "एडमिन पैनल खोलें", "Open Admin Panel"))
                            }
                        }
                    }
                }
            }

            // Multi-Language Selection (Hindi & English active + 10 regional languages prepared)
            item(key = "language_selector_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = tr(language, "भाषा चुनें (12 भारतीय भाषाओं हेतु तैयार)", "Language (12 Indian Languages Ready)"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = language == lang,
                                    onClick = {
                                        if (lang.phase1Supported) {
                                            onLanguageChange(lang)
                                        }
                                    },
                                    enabled = lang.phase1Supported,
                                    label = {
                                        Text(
                                            if (lang.phase1Supported) lang.nativeName
                                            else "${lang.nativeName} (Phase 2)"
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Farmer Support / Complaint Submission
            item(key = "support_request_button") {
                OutlinedButton(
                    onClick = { showComplaintDialog = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("open_support_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Feedback, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr(language, "शिकायत / सहायता दर्ज करें", "Submit Support Request / Complaint"))
                }
            }

            // Sign Out & Account Deletion
            item(key = "account_actions_row") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.weight(1f).height(50.dp).testTag("sign_out_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(language, "लॉगआउट", "Sign Out"))
                    }
                    Button(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.weight(1f).height(50.dp).testTag("delete_account_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(language, "खाता हटाएं", "Delete Account"), color = Color.White)
                    }
                }
            }
        }
    }

    if (showComplaintDialog) {
        var subject by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        var formError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showComplaintDialog = false },
            title = { Text(tr(language, "शिकायत / सुझाव भेजें", "Submit Complaint / Feedback")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = subject, onValueChange = { subject = it; formError = null }, label = { Text(tr(language, "विषय *", "Subject *")) }, singleLine = true)
                    OutlinedTextField(value = message, onValueChange = { message = it; formError = null }, label = { Text(tr(language, "विवरण *", "Message *")) }, minLines = 3)
                    if (!formError.isNullOrBlank()) {
                        Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when {
                        subject.trim().length < 2 -> formError = tr(language, "कृपया विषय दर्ज करें", "Please enter a subject (min 2 chars)")
                        message.trim().length < 4 -> formError = tr(language, "कृपया कम से कम 4 अक्षरों में विवरण लिखें", "Please enter details (min 4 chars)")
                        else -> onSubmitComplaint(subject.trim(), message.trim()) { showComplaintDialog = false }
                    }
                }) { Text(tr(language, "भेजें", "Submit")) }
            },
            dismissButton = { TextButton(onClick = { showComplaintDialog = false }) { Text(tr(language, "रद्द करें", "Cancel")) } }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(tr(language, "खाता और डेटा हटाएं?", "Delete Account & Data?")) },
            text = {
                Text(
                    tr(
                        language,
                        "इससे आपकी किसान प्रोफ़ाइल, खेत के रिकॉर्ड, खर्च और सहेजी गई गणनाएं स्थायी रूप से हट जाएंगी।",
                        "This will permanently delete your farmer profile, farm plots, expenses, activities, and saved calculations."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDeleteAccount()
                }) { Text(tr(language, "हां, हटाएं", "Yes, Delete"), color = AlertRed) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text(tr(language, "रद्द करें", "Cancel")) } }
        )
    }
}
