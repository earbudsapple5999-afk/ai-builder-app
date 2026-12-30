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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.local.SeedData
import com.example.model.Project
import com.example.model.SelfRepairStepStatus
import com.example.ui.components.BackendNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.ScoreRing
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AiBuilderTheme
import com.example.ui.theme.CodeString
import com.example.ui.theme.ConsoleBackground
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun TestingRepairScreen(
    project: Project,
    approvedRepairIds: Set<String>,
    onApproveRepair: (String) -> Unit,
    onRequestTestRun: () -> Unit,
    onRequestVerifyRepair: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reports = remember(project.id) { SeedData.testReportsFor(project.id) }
    val repairCase = remember(project.id) { SeedData.selfRepairCaseFor(project.id) }
    val isApproved = repairCase.id in approvedRepairIds
    val ext = AiBuilderTheme.extended

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "Testing & Self-Repair",
            subtitle = "${project.name} · Quality control",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BackendNoticeBanner(
                    title = "Sandbox Execution Required",
                    message = "Automated test execution and self-repair verification are never faked. Connect an isolated cloud runner to execute suites and confirm fixes.",
                    actionLabel = "Request CI Runner",
                    onAction = onRequestTestRun
                )
            }

            item {
                GlassCard {
                    Text("QC Readiness Overview", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ScoreRing(100, "Spec A11y", ext.success)
                        ScoreRing(75, "Security Base", ext.info)
                        ScoreRing(0, "Live CI Run", ext.warning)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onRequestTestRun,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Run Isolated Test Suite (Backend Req.)")
                    }
                }
            }

            item {
                Text("Test & Analysis Reports", style = MaterialTheme.typography.headlineSmall)
            }
            items(reports, key = { it.id }) { report ->
                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(report.category.label, style = MaterialTheme.typography.titleSmall)
                        StatusPill(
                            label = report.statusLabel,
                            color = if (report.failedCount > 0) ext.danger else ext.warning,
                            containerColor = if (report.failedCount > 0) ext.dangerContainer else ext.warningContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(report.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Passed: ${report.passedCount}", style = MaterialTheme.typography.labelSmall, color = ext.success)
                        Text("Failed: ${report.failedCount}", style = MaterialTheme.typography.labelSmall, color = ext.danger)
                        Text("Warnings: ${report.warningCount}", style = MaterialTheme.typography.labelSmall, color = ext.warning)
                    }
                    report.issues.forEach { issue ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${issue.severity} · ${issue.title}", style = MaterialTheme.typography.labelLarge)
                                Text(issue.affectedFile, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(issue.recommendation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // AI Self-Repair 8-Step Workflow
            item {
                Text("AI Self-Repair Workflow", style = MaterialTheme.typography.headlineSmall)
            }
            item {
                GlassCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("Sample Finding · Unverified", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(repairCase.errorSummary, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ConsoleBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            repairCase.proposedPatch,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, color = CodeString),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    repairCase.steps.forEach { step ->
                        val effectiveStatus = if (step.order == 5 && isApproved) {
                            SelfRepairStepStatus.COMPLETED_LOCAL
                        } else {
                            step.status
                        }
                        val dotColor = when (effectiveStatus) {
                            SelfRepairStepStatus.COMPLETED_LOCAL -> ext.success
                            SelfRepairStepStatus.AWAITING_APPROVAL -> ext.warning
                            SelfRepairStepStatus.REQUIRES_SANDBOX -> ext.info
                            SelfRepairStepStatus.PENDING -> ext.textTertiary
                        }
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${step.order}. ${step.title}", style = MaterialTheme.typography.titleSmall)
                                Text(step.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    StatusPill(
                        label = if (isApproved) "Approved locally · Verification still requires sandbox" else repairCase.verificationStatus,
                        color = ext.warning,
                        containerColor = ext.warningContainer,
                        icon = Icons.Rounded.Shield
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onApproveRepair(repairCase.id) },
                            enabled = !isApproved,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isApproved) "Approved" else "Approve Patch")
                        }
                        OutlinedButton(
                            onClick = { onRequestVerifyRepair(repairCase.id) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Verify in Sandbox")
                        }
                    }
                }
            }
        }
    }
}
