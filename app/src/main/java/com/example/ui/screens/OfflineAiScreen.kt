package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AiChatMessageEntity
import com.example.ui.theme.CyanTelemetry
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.RescueCrimson
import com.example.ui.theme.RescueOrange
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TextSecondary

@Composable
fun OfflineAiScreen(
    deviceName: String,
    totalRamGb: Int,
    messages: List<AiChatMessageEntity>,
    onSendQuery: (String) -> Unit,
    onClearChat: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var inputQuery by remember { mutableStateOf("") }

    val quickPrompts = remember {
        listOf(
            "🐍 Snakebite / Saanp kaatne par kya karein?",
            "❤️ Hands-Only CPR steps",
            "🩸 Severe Bleeding / Khoon kaise rokein?",
            "💧 Jungle mein paani kaise saaf karein?",
            "⛰️ Earthquake / Malbe mein phansne par",
            "🧭 Lost in Forest (S.T.O.P. Rule)",
            "🔥 Thermal Burn / Aag se jalne par first aid"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("offline_ai_screen")
    ) {
        // 1. Honest Offline Triage Engine Status Banner
        Surface(
            color = SlateSurface,
            border = BorderStroke(1.dp, TacticalBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = null,
                        tint = EmeraldReady,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "OFFLINE SURVIVAL PROTOCOL TRIAGE",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Deterministic Keyword Matcher (Not an LLM/RAG) • $deviceName (${totalRamGb}GB RAM)",
                            style = MaterialTheme.typography.labelMedium,
                            color = TacticalAmber
                        )
                    }
                }
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier.testTag("clear_ai_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Reset Triage Session",
                        tint = TextSecondary
                    )
                }
            }
        }

        // 2. Quick Triage Prompt Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                AssistChip(
                    onClick = { onSendQuery(prompt) },
                    label = {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = SlateSurfaceVariant
                    ),
                    border = AssistChipDefaults.assistChipBorder(
                        enabled = true,
                        borderColor = TacticalAmber.copy(alpha = 0.45f)
                    )
                )
            }
        }

        // 3. Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("ai_chat_messages_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                AiChatBubble(message = msg)
            }
        }

        // 4. Offline Input Bar
        Surface(
            color = SlateSurface,
            border = BorderStroke(1.dp, TacticalBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = inputQuery,
                    onValueChange = { inputQuery = it },
                    placeholder = {
                        Text(
                            "Ask offline survival/first-aid (English or Hinglish)...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("offline_ai_input"),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TacticalAmber,
                        unfocusedBorderColor = TacticalBorder,
                        focusedContainerColor = SlateSurfaceVariant,
                        unfocusedContainerColor = SlateSurfaceVariant
                    )
                )

                FilledIconButton(
                    onClick = {
                        if (inputQuery.isNotBlank()) {
                            onSendQuery(inputQuery)
                            inputQuery = ""
                        }
                    },
                    enabled = inputQuery.isNotBlank(),
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("offline_ai_send_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = RescueOrange,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Ask Offline AI"
                    )
                }
            }
        }
    }
}

@Composable
private fun AiChatBubble(message: AiChatMessageEntity) {
    val isCritical = message.triageTag.contains("CRITICAL")
    val badgeColor = when {
        message.isUser -> CyanTelemetry
        isCritical -> RescueCrimson
        else -> TacticalAmber
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(if (message.isUser) 0.85f else 0.96f),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isUser) Color(0xFF1E293B) else SlateSurface
            ),
            border = BorderStroke(
                1.dp,
                if (isCritical && !message.isUser) RescueCrimson.copy(alpha = 0.65f) else TacticalBorder
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (message.isUser) Icons.Default.Bolt else Icons.Default.Psychology,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (message.isUser) "FIELD OPERATOR" else message.triageTag,
                            style = MaterialTheme.typography.labelMedium,
                            color = badgeColor
                        )
                    }
                    if (!message.isUser) {
                        Text(
                            text = "OFFLINE MATCH",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldReady
                        )
                    }
                }

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
            }
        }
    }
}
