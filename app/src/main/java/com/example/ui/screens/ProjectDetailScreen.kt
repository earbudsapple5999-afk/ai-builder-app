package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Project
import com.example.model.ProjectType
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientProgressBar
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AiBuilderTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectDetailScreen(
    project: Project,
    onBack: () -> Unit,
    onOpenWorkspace: () -> Unit,
    onOpenBrain: () -> Unit,
    onOpenAgents: () -> Unit,
    onOpenTesting: () -> Unit,
    onOpenDeployment: () -> Unit,
    onAskAssistant: () -> Unit,
    onUpdateWebsiteSettings: (seoTitle: String, primaryHex: String) -> Unit,
    onRequestCloudBuild: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val (statusColor, statusBg) = statusColors(project.status)
    var seoTitle by remember(project.websiteSeoTitle) { mutableStateOf(project.websiteSeoTitle) }
    var primaryHex by remember(project.websitePrimaryColor) { mutableStateOf(project.websitePrimaryColor) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = project.name,
            subtitle = "${project.type.label} · ${project.platform.label}",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = project.status.label, color = statusColor, containerColor = statusBg, dot = true)
                        StatusPill(
                            label = project.designStyle.label,
                            color = MaterialTheme.colorScheme.secondary,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = project.ideaSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GradientProgressBar(progress = project.progressPercent / 100f, modifier = Modifier.weight(1f))
                        Text(
                            "${project.progressPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        project.plan.recommendedTech.forEach { tech ->
                            StatusPill(
                                label = tech,
                                color = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        }
                    }
                }
            }

            // Core Engineering Modules Grid
            item {
                Text("Project Modules", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModuleNavTile("Workspace", "Files, editor, logs", Icons.Rounded.Code, MaterialTheme.colorScheme.primary, onOpenWorkspace, Modifier.weight(1f).testTag("open_workspace_button"))
                        ModuleNavTile("Project Brain", "Persistent memory", Icons.Rounded.Memory, MaterialTheme.colorScheme.secondary, onOpenBrain, Modifier.weight(1f).testTag("open_brain_button"))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModuleNavTile("AI Agents", "10 specialized roles", Icons.Rounded.Hub, AiBuilderTheme.extended.info, onOpenAgents, Modifier.weight(1f))
                        ModuleNavTile("Testing & Repair", "QC & 8-step fix flow", Icons.Rounded.BugReport, AiBuilderTheme.extended.warning, onOpenTesting, Modifier.weight(1f).testTag("open_testing_button"))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModuleNavTile("Deployment", "Hosting & export", Icons.Rounded.CloudUpload, AiBuilderTheme.extended.success, onOpenDeployment, Modifier.weight(1f).testTag("open_deployment_button"))
                        ModuleNavTile("AI Assistant", "Context-bound chat", Icons.Rounded.SmartToy, MaterialTheme.colorScheme.primary, onAskAssistant, Modifier.weight(1f))
                    }
                }
            }

            // Domain-Specific Builder Module
            if (project.type == ProjectType.WEBSITE) {
                item {
                    GlassCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("AI Website Builder Controls", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = seoTitle,
                            onValueChange = { seoTitle = it },
                            label = { Text("SEO Page Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = primaryHex,
                            onValueChange = { primaryHex = it },
                            label = { Text("Primary Theme Color Hex") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onUpdateWebsiteSettings(seoTitle.trim(), primaryHex.trim()) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Save Website Settings")
                        }
                    }
                }
            } else if (project.type == ProjectType.ANDROID_APP || project.type == ProjectType.IOS_APP) {
                item {
                    GlassCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Mobile Build & Testing Progress", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Build status: ${project.buildStatusLabel}", style = MaterialTheme.typography.bodySmall)
                        Text("Test status: ${project.testStatusLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { onRequestCloudBuild(project.platform.label) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Trigger Cloud Build (Backend Req.)")
                        }
                    }
                }
            } else {
                item {
                    GlassCard {
                        Text("SaaS & Business Module Blueprint", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Includes tenant isolation, role-based permissions, reporting dashboards, audit logs, and workflow integration contracts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        project.plan.features.take(4).forEach { feat ->
                            Text("• $feat", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Cost Estimator Snapshot
            item {
                GlassCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, tint = AiBuilderTheme.extended.warning)
                        Text("Project Cost Estimator", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        project.plan.costEstimate.currencyNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = AiBuilderTheme.extended.warning
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    CostLine("AI API Usage", project.plan.costEstimate.aiApiUsdMonthly)
                    CostLine("Database", project.plan.costEstimate.databaseUsdMonthly)
                    CostLine("Hosting & Storage", project.plan.costEstimate.hostingUsdMonthly + project.plan.costEstimate.storageUsdMonthly)
                    CostLine("External & Deployment", project.plan.costEstimate.externalServicesUsdMonthly + project.plan.costEstimate.deploymentUsdMonthly)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Estimated Monthly", style = MaterialTheme.typography.titleSmall)
                        Text("~$${project.plan.costEstimate.totalMonthlyUsd} USD", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleNavTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}
