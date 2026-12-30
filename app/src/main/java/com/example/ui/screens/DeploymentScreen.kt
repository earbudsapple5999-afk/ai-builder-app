package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.local.SeedData
import com.example.model.Project
import com.example.model.ProjectFile
import com.example.ui.components.BackendNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AiBuilderTheme

@Composable
fun DeploymentScreen(
    project: Project,
    files: List<ProjectFile>,
    formatExportBundle: (Project, List<ProjectFile>) -> String,
    onRequestDeploy: (String) -> Unit,
    onRequestDomain: (String) -> Unit,
    onExportedFeedback: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val deployments = remember(project.id) { SeedData.deploymentsFor(project.id) }
    var domainInput by remember { mutableStateOf("app.example-clinic.com") }
    var envKeyInput by remember { mutableStateOf("DATABASE_URL") }
    val ext = AiBuilderTheme.extended

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "Deployment & Hosting",
            subtitle = "${project.name} · No live URL provisioned",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BackendNoticeBanner(
                    title = "No Live Deployments Configured",
                    message = "AI Builder does not display fake live URLs. You can export your full blueprint via Android Share now, or configure hosting credentials on the backend later."
                )
            }

            item {
                GlassCard {
                    Text("Source Code & Blueprint Export", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Exports ${files.size} workspace files, architecture summary, and DB blueprint using the native Android Share sheet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GradientPrimaryButton(
                        text = "Export Source Bundle",
                        icon = Icons.Rounded.Download,
                        onClick = {
                            val bundle = formatExportBundle(project, files)
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "${project.name} — AI Builder Export")
                                putExtra(Intent.EXTRA_TEXT, bundle)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export ${project.name} Blueprint"))
                            onExportedFeedback("Opened Android export sheet for ${project.name}")
                        },
                        testTag = "export_source_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Hosting Providers (Backend Ready)", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onRequestDeploy("Platform Hosting") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("Platform Host") }
                        OutlinedButton(
                            onClick = { onRequestDeploy("GitHub Actions") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("GitHub Sync") }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onRequestDeploy("External Cloud Provider") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Connect External Hosting") }
                }
            }

            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Dns, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("Custom Domain & Environment", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = domainInput,
                        onValueChange = { domainInput = it },
                        label = { Text("Custom domain") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onRequestDomain(domainInput.trim()) },
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Verify Domain (Backend Req.)") }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = envKeyInput,
                        onValueChange = { envKeyInput = it },
                        label = { Text("Env variable key (values stored server-side only)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Secrets are never stored or bundled in the Android APK.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.success
                    )
                }
            }

            item {
                Text("Deployment History", style = MaterialTheme.typography.headlineSmall)
            }
            items(deployments, key = { it.id }) { dep ->
                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(dep.provider, style = MaterialTheme.typography.titleSmall)
                        }
                        StatusPill(label = dep.environment, color = ext.warning, containerColor = ext.warningContainer)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(dep.statusLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(dep.urlOrPlaceholder, style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(dep.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
