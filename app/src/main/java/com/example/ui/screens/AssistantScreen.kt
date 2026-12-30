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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ChatMessage
import com.example.model.Conversation
import com.example.model.Project
import com.example.ui.components.BackendNoticeBanner
import com.example.ui.components.SelectableOptionChip
import com.example.ui.components.StatusPill
import com.example.ui.theme.AiBuilderTheme

private val QUICK_PROMPTS = listOf(
    "Review database schema",
    "Suggest RBAC permissions",
    "List MVP security checks",
    "Draft API endpoints"
)

@Composable
fun AssistantScreen(
    projects: List<Project>,
    conversations: List<Conversation>,
    allMessages: List<ChatMessage>,
    initialProjectId: String?,
    onCreateConversation: (projectId: String?, title: String, onReady: (Conversation) -> Unit) -> Unit,
    onSendPrompt: (Conversation, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedProjectId by remember(initialProjectId) { mutableStateOf(initialProjectId) }
    var activeConversationId by remember(conversations) {
        mutableStateOf(
            conversations.firstOrNull { initialProjectId != null && it.projectId == initialProjectId }?.id
                ?: conversations.firstOrNull()?.id
        )
    }
    var promptText by remember { mutableStateOf("") }
    val activeConversation = conversations.find { it.id == activeConversationId } ?: conversations.firstOrNull()
    val threadMessages = remember(allMessages, activeConversation?.id) {
        if (activeConversation == null) emptyList()
        else allMessages.filter { it.conversationId == activeConversation.id }
    }
    val listState = rememberLazyListState()

    LaunchedEffect(threadMessages.size) {
        if (threadMessages.isNotEmpty()) {
            listState.animateScrollToItem(threadMessages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AI Assistant",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Project-context aware · Local prototype mode",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = {
                    val proj = projects.find { it.id == selectedProjectId }
                    val title = proj?.let { "${it.name} Thread" } ?: "Architecture Chat"
                    onCreateConversation(selectedProjectId, title) { conv ->
                        activeConversationId = conv.id
                    }
                },
                modifier = Modifier.testTag("assistant_new_chat_button")
            ) {
                Icon(Icons.Rounded.AddComment, contentDescription = "New conversation")
            }
        }

        // Conversation Switcher
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(conversations, key = { it.id }) { conv ->
                SelectableOptionChip(
                    label = conv.title,
                    selected = conv.id == activeConversation?.id,
                    onClick = {
                        activeConversationId = conv.id
                        selectedProjectId = conv.projectId
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Project Context Switcher
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                SelectableOptionChip(
                    label = "General",
                    selected = selectedProjectId == null,
                    onClick = { selectedProjectId = null }
                )
            }
            items(projects.filter { !it.isArchived }, key = { it.id }) { project ->
                SelectableOptionChip(
                    label = project.name,
                    selected = selectedProjectId == project.id,
                    onClick = { selectedProjectId = project.id }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                BackendNoticeBanner(
                    title = "Offline Prototype Conversation",
                    message = "Messages are saved locally with your selected project context. Connect the AI Orchestrator backend for live code edits and reasoning."
                )
            }
            items(threadMessages, key = { it.id }) { msg ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (msg.isUser) 16.dp else 4.dp,
                            bottomEnd = if (msg.isUser) 4.dp else 16.dp
                        ),
                        color = if (msg.isUser) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = if (msg.isUser) null else BorderStroke(1.dp, AiBuilderTheme.extended.borderSubtle),
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!msg.isUser) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.SmartToy,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    StatusPill(
                                        label = msg.modeBadge ?: "Local",
                                        color = AiBuilderTheme.extended.warning,
                                        containerColor = AiBuilderTheme.extended.warningContainer
                                    )
                                }
                            }
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Quick Prompts
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(QUICK_PROMPTS) { suggestion ->
                SelectableOptionChip(
                    label = suggestion,
                    selected = false,
                    onClick = { promptText = suggestion }
                )
            }
        }

        // Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = promptText,
                onValueChange = { promptText = it },
                placeholder = { Text("Ask about architecture, code, or debugging...") },
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = AiBuilderTheme.extended.border
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("assistant_prompt_input")
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                IconButton(
                    onClick = {
                        val trimmed = promptText.trim()
                        if (trimmed.isNotEmpty()) {
                            if (activeConversation != null) {
                                onSendPrompt(activeConversation, trimmed)
                            } else {
                                onCreateConversation(selectedProjectId, "New Session") { conv ->
                                    activeConversationId = conv.id
                                    onSendPrompt(conv, trimmed)
                                }
                            }
                            promptText = ""
                        }
                    },
                    modifier = Modifier.testTag("assistant_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send prompt",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
