package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.local.SeedData
import com.example.model.AgentConnectionState
import com.example.model.AgentInfo
import com.example.ui.components.BackendNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AiBuilderTheme

@Composable
fun AgentsOrchestratorScreen(
    agents: List<AgentInfo>,
    projectId: String?,
    onBack: () -> Unit,
    onRequestExecution: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tasks = remember(projectId) { SeedData.agentTasksFor(projectId ?: "proj_clinicflow") }
    val ext = AiBuilderTheme.extended

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "AI Orchestrator",
            subtitle = "10 specialized agents · architecture ready",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BackendNoticeBanner(
                    title = "Orchestration Agents Offline",
                    message = "All 10 specialized agent roles, contracts, and task queues are defined below. Live agent execution activates when connected to the backend orchestration service."
                )
            }

            item {
                Text("Orchestrator Responsibilities", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    listOf(
                        "Decomposes user specs into scoped tasks",
                        "Routes tasks across specialized agents",
                        "Attaches Project Brain memory on every turn",
                        "Pauses for user approval on sensitive edits",
                        "Tracks failures & incomplete deliverables"
                    ).forEach { line ->
                        Text("• $line", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            item {
                Text("Specialized Agents (${agents.size})", style = MaterialTheme.typography.headlineSmall)
            }

            items(agents, key = { it.role.name }) { agent ->
                val (badgeColor, badgeBg) = when (agent.connectionState) {
                    AgentConnectionState.INTERFACE_READY -> ext.info to ext.infoContainer
                    AgentConnectionState.AWAITING_BACKEND -> ext.warning to ext.warningContainer
                    AgentConnectionState.BLOCKED_SANDBOX -> ext.danger to ext.dangerContainer
                }
                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Hub, contentDescription = null, tint = badgeColor, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(agent.role.title, style = MaterialTheme.typography.titleSmall)
                            Text("${agent.queueCount} drafted tasks", style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                        }
                        StatusPill(label = agent.connectionState.label, color = badgeColor, containerColor = badgeBg)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(agent.role.responsibility, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            onRequestExecution(agent.role.title, "AI Orchestration Backend & Worker Queue")
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Run Task (Backend Req.)")
                    }
                }
            }

            item {
                Text("Sample Task Queue", style = MaterialTheme.typography.headlineSmall)
            }
            items(tasks, key = { it.id }) { task ->
                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(task.agentRole.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        StatusPill(
                            label = task.statusLabel,
                            color = ext.warning,
                            containerColor = ext.warningContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(task.title, style = MaterialTheme.typography.titleSmall)
                    Text(task.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
