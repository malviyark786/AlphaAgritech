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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ChatMessage
import com.example.data.model.MarketplaceChat
import com.example.data.model.UiState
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
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MarketplaceChatScreen(
    language: AppLanguage,
    currentUserId: String,
    chat: MarketplaceChat,
    messagesState: UiState<List<ChatMessage>>,
    listingStillActive: Boolean,
    onSendMessage: (String) -> Unit,
    onFinalizeDeal: () -> Unit,
    onDeleteListing: () -> Unit,
    onBack: () -> Unit
) {
    val isSeller = chat.sellerId == currentUserId
    val otherPartyName = if (isSeller) chat.buyerName else chat.sellerName
    val isFinalized = chat.dealStatus == "DEAL_FINALIZED"

    var messageText by remember { mutableStateOf("") }
    var showFinalizeConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val listState = rememberLazyListState()
    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    val quickReplies = remember(language, isSeller) {
        if (language == AppLanguage.EN) {
            if (isSeller) {
                listOf("Yes, it is still available", "Please share your offer", "Pickup at my village", "Deal confirmed!")
            } else {
                listOf("Is this still available?", "What is your final price?", "When can we finalize?", "Deal confirmed!")
            }
        } else {
            if (isSeller) {
                listOf("हाँ, यह अभी उपलब्ध है", "अपना भाव बताएं", "मेरे गांव से पिकअप होगा", "सौदा पक्का!")
            } else {
                listOf("क्या यह अभी उपलब्ध है?", "अंतिम भाव क्या रहेगा?", "सौदा कब पक्का करें?", "सौदा पक्का!")
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            KisanTopBar(
                title = otherPartyName.ifBlank { tr(language, "किसान चैट", "Farmer Chat") },
                subtitle = "${tr(language, "1-से-1 निजी चैट", "1-to-1 Private Chat")} • ${if (isFinalized) tr(language, "सौदा पक्का", "Deal Finalized") else tr(language, "बातचीत जारी", "Negotiating")}",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Listing Context & Deal Controls Banner
            Surface(
                color = if (isFinalized) MintSurface else MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chat.listingTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                            if (chat.listingSummary.isNotBlank()) {
                                Text(
                                    text = chat.listingSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        InfoBadge(
                            text = if (isFinalized) tr(language, "सौदा पक्का", "Deal Finalized")
                            else tr(language, "बातचीत जारी", "Negotiating"),
                            containerColor = if (isFinalized) FieldGreen else HarvestGoldContainer,
                            contentColor = if (isFinalized) Color.White else DeepAmber
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isFinalized) {
                            Button(
                                onClick = { showFinalizeConfirm = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_finalize_deal_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr(language, "सौदा पक्का करें", "Finalize Deal"))
                            }
                        }
                        if (isSeller && listingStillActive) {
                            OutlinedButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_delete_listing_button"),
                                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr(language, "लिस्टिंग हटाएं", "Delete Listing"))
                            }
                        }
                    }
                }
            }

            // Messages Stream
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (messagesState) {
                    is UiState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    is UiState.Error -> {
                        EmptyStateCard(
                            icon = Icons.AutoMirrored.Filled.Chat,
                            title = tr(language, "संदेश लोड नहीं हो सके", "Could not load messages"),
                            subtitle = messagesState.message,
                            modifier = Modifier.padding(16.dp).align(Alignment.Center)
                        )
                    }
                    is UiState.Success -> {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item(key = "privacy_header") {
                                Surface(
                                    color = MintSurface.copy(alpha = 0.75f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = ForestGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                         Text(
                                             text = tr(
                                                 language,
                                                 "निजी 1-से-1 चैट (केवल आप और ${otherPartyName.ifBlank { "किसान" }})। सीधी कॉल बंद है — यहीं भाव और सौदा पक्का करें।",
                                                 "Private 1-to-1 chat (only you and ${otherPartyName.ifBlank { "this farmer" }}). Direct calls are disabled — negotiate and finalize safely here."
                                             ),
                                             style = MaterialTheme.typography.bodySmall,
                                             color = ForestGreen
                                         )
                                    }
                                }
                            }

                            if (messages.isEmpty()) {
                                item(key = "empty_chat") {
                                    EmptyStateCard(
                                        icon = Icons.AutoMirrored.Filled.Chat,
                                        title = tr(language, "बातचीत शुरू करें", "Start the conversation"),
                                        subtitle = tr(
                                            language,
                                            "नीचे दिए त्वरित संदेश चुनें या अपना संदेश लिखकर सौदा तय करें।",
                                            "Pick a quick message below or write your own to discuss price and finalize the deal."
                                        )
                                    )
                                }
                            } else {
                                items(messages, key = { it.id }) { msg ->
                                    val timeLabel = remember(msg.id, msg.createdAt) {
                                        msg.createdAt?.toDate()?.let { timeFormatter.format(it) } ?: ""
                                    }
                                    if (msg.messageType == "DEAL_UPDATE") {
                                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            Surface(
                                                color = MintSurface,
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(1.dp, FieldGreen.copy(alpha = 0.4f))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = FieldGreen,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = msg.text,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = ForestGreen,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        val isMine = msg.senderId == currentUserId
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                                        ) {
                                            Surface(
                                                color = if (isMine) FieldGreen else MaterialTheme.colorScheme.surface,
                                                shape = RoundedCornerShape(
                                                    topStart = 16.dp,
                                                    topEnd = 16.dp,
                                                    bottomStart = if (isMine) 16.dp else 4.dp,
                                                    bottomEnd = if (isMine) 4.dp else 16.dp
                                                ),
                                                border = if (isMine) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                                modifier = Modifier.widthIn(max = 290.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                                    Text(
                                                        text = msg.text,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (timeLabel.isNotBlank()) {
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Text(
                                                            text = timeLabel,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isMine) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.align(Alignment.End)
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

            // Quick Replies Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickReplies, key = { it }) { quickText ->
                    SuggestionChip(
                        onClick = { onSendMessage(quickText) },
                        label = { Text(quickText, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            // Bottom Message Composer
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it.take(1000) },
                        placeholder = {
                            Text(
                                tr(
                                    language,
                                    "संदेश लिखें...",
                                    "Type a message..."
                                )
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val canSend = messageText.trim().isNotEmpty()
                    IconButton(
                        onClick = {
                            val trimmed = messageText.trim()
                            if (trimmed.isNotEmpty()) {
                                onSendMessage(trimmed)
                                messageText = ""
                            }
                        },
                        enabled = canSend,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (canSend) FieldGreen else MaterialTheme.colorScheme.surfaceVariant)
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = tr(language, "संदेश भेजें", "Send message"),
                            tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showFinalizeConfirm) {
        AlertDialog(
            onDismissRequest = { showFinalizeConfirm = false },
            title = { Text(tr(language, "सौदा पक्का करें?", "Finalize This Deal?")) },
            text = {
                Text(
                    tr(
                        language,
                        "इस बातचीत को 'सौदा पक्का' के रूप में चिह्नित किया जाएगा। विक्रेता बाद में बाज़ार सूची से अपनी एंट्री हटा सकते हैं।",
                        "This chat will be marked as Deal Finalized. Once completed, the seller can delete the entry from the Marketplace."
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFinalizeConfirm = false
                        onFinalizeDeal()
                    }
                ) { Text(tr(language, "हाँ, पक्का करें", "Yes, Finalize"), color = FieldGreen) }
            },
            dismissButton = {
                TextButton(onClick = { showFinalizeConfirm = false }) {
                    Text(tr(language, "रद्द करें", "Cancel"))
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(tr(language, "सौदा पूरा • लिस्टिंग हटाएं?", "Deal Completed • Delete Entry?")) },
            text = {
                Text(
                    tr(
                        language,
                        "क्या आपका सौदा पूरा हो गया है? यह एंट्री बाज़ार से स्थायी रूप से हटा दी जाएगी।",
                        "Have you completed your deal? This listing will be permanently removed from the Marketplace."
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteListing()
                    }
                ) { Text(tr(language, "हाँ, हटाएं", "Yes, Delete"), color = AlertRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(tr(language, "रद्द करें", "Cancel"))
                }
            }
        )
    }
}
