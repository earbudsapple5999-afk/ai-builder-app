package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DesignConceptStyle
import com.example.model.ProjectType
import com.example.model.TargetPlatform
import com.example.ui.components.BackendNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PipelineStepIndicator
import com.example.ui.components.SelectableOptionChip
import com.example.ui.components.StatusPill
import com.example.ui.theme.AiBuilderTheme
import com.example.ui.viewmodel.CreateDraftState

private val TECH_CHOICES = listOf(
    "Next.js", "TypeScript", "Tailwind CSS", "PostgreSQL",
    "Supabase Auth", "Kotlin", "Jetpack Compose", "Room",
    "SwiftUI", "Redis", "REST API", "Workers"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateProjectScreen(
    draft: CreateDraftState,
    onUpdateDraft: ((CreateDraftState) -> CreateDraftState) -> Unit,
    onGeneratePlan: () -> Unit,
    onConfirmCreate: () -> Unit,
    onResetDraft: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateDraft { it.copy(referenceImageUri = uri.toString()) }
        }
    }

    val minimalPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_concept_minimal) else null
    val futuristicPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_concept_futuristic) else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Create Project",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = when (draft.step) {
                            0 -> "Step 1 of 4 · Idea & Software Type"
                            1 -> "Step 2 of 4 · Platform, Stack & References"
                            2 -> "Step 3 of 4 · Visual Design Concept"
                            else -> "Step 4 of 4 · Review AI Blueprint & Estimate"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onResetDraft) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset")
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            PipelineStepIndicator(currentStep = draft.step, totalSteps = 4)
        }

        if (draft.error != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AiBuilderTheme.extended.dangerContainer
                ) {
                    Text(
                        text = draft.error,
                        style = MaterialTheme.typography.bodySmall,
                        color = AiBuilderTheme.extended.danger,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        when (draft.step) {
            0 -> {
                item {
                    GlassCard {
                        Text("Project Identity", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = draft.name,
                            onValueChange = { v -> onUpdateDraft { it.copy(name = v, error = null) } },
                            label = { Text("Project name") },
                            placeholder = { Text("e.g. MedCore Clinic HMS") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_name_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = draft.idea,
                            onValueChange = { v -> onUpdateDraft { it.copy(idea = v, error = null) } },
                            label = { Text("Describe your software idea & requirements") },
                            placeholder = {
                                Text("Build a complete clinic management system with patient records, appointments, billing, staff management and analytics.")
                            },
                            minLines = 4,
                            maxLines = 7,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_idea_input")
                        )
                    }
                }
                item {
                    Text("Software Type", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProjectType.entries.forEach { type ->
                            SelectableOptionChip(
                                label = type.label,
                                selected = draft.type == type,
                                onClick = { onUpdateDraft { it.copy(type = type) } }
                            )
                        }
                    }
                }
                item {
                    GradientPrimaryButton(
                        text = "Continue to Configuration",
                        onClick = {
                            if (draft.idea.trim().length < 10) {
                                onUpdateDraft { it.copy(error = "Please enter at least 10 characters describing your project idea.") }
                            } else {
                                onUpdateDraft { it.copy(step = 1, error = null) }
                            }
                        },
                        testTag = "create_next_step_0",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            1 -> {
                item {
                    GlassCard {
                        Text("Target Platform", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TargetPlatform.entries.forEach { platform ->
                                SelectableOptionChip(
                                    label = platform.label,
                                    selected = draft.platform == platform,
                                    onClick = { onUpdateDraft { it.copy(platform = platform) } }
                                )
                            }
                        }
                    }
                }
                item {
                    GlassCard {
                        Text("Technology Preferences", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Select preferred frameworks or leave flexible for planner recommendations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TECH_CHOICES.forEach { tech ->
                                val selected = tech in draft.techPreferences
                                SelectableOptionChip(
                                    label = tech,
                                    selected = selected,
                                    onClick = {
                                        onUpdateDraft {
                                            val updated = if (selected) it.techPreferences - tech else it.techPreferences + tech
                                            it.copy(techPreferences = updated)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                item {
                    GlassCard {
                        Text("Reference Image & Notes", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (draft.referenceImageUri != null) "Change Reference Image" else "Attach Reference Image (Photo Picker)")
                        }
                        if (draft.referenceImageUri != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Attached locally: ${draft.referenceImageUri.takeLast(32)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AiBuilderTheme.extended.success
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = draft.additionalInstructions,
                            onValueChange = { v -> onUpdateDraft { it.copy(additionalInstructions = v) } },
                            label = { Text("Additional instructions / constraints") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onUpdateDraft { it.copy(step = 0) } },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(52.dp)
                        ) { Text("Back") }
                        GradientPrimaryButton(
                            text = "Choose Design Direction",
                            onClick = { onUpdateDraft { it.copy(step = 2) } },
                            testTag = "create_next_step_1",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            2 -> {
                item {
                    Text("Multiple Design Concepts", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Preview visual directions and select the tone for your project blueprint.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ConceptPreviewCard(
                            title = "Minimal Light",
                            style = DesignConceptStyle.MINIMAL,
                            selected = draft.designStyle == DesignConceptStyle.MINIMAL,
                            imageRes = R.drawable.img_concept_minimal,
                            previewPainter = minimalPreview,
                            onClick = { onUpdateDraft { it.copy(designStyle = DesignConceptStyle.MINIMAL) } },
                            modifier = Modifier.weight(1f)
                        )
                        ConceptPreviewCard(
                            title = "Futuristic Dark",
                            style = DesignConceptStyle.FUTURISTIC,
                            selected = draft.designStyle == DesignConceptStyle.FUTURISTIC,
                            imageRes = R.drawable.img_concept_futuristic,
                            previewPainter = futuristicPreview,
                            onClick = { onUpdateDraft { it.copy(designStyle = DesignConceptStyle.FUTURISTIC) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DesignConceptStyle.entries.forEach { style ->
                            SelectableOptionChip(
                                label = style.label,
                                selected = draft.designStyle == style,
                                onClick = { onUpdateDraft { it.copy(designStyle = style) } }
                            )
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onUpdateDraft { it.copy(step = 1) } },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(52.dp)
                        ) { Text("Back") }
                        GradientPrimaryButton(
                            text = if (draft.isGeneratingPlan) "Drafting Plan..." else "Generate Project Plan",
                            icon = Icons.Rounded.AutoAwesome,
                            enabled = !draft.isGeneratingPlan,
                            onClick = onGeneratePlan,
                            testTag = "generate_plan_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (draft.isGeneratingPlan) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }

            else -> {
                val plan = draft.generatedPlan
                item {
                    BackendNoticeBanner(
                        title = "Local Structured Blueprint Draft",
                        message = "This plan was drafted locally via the Planner integration adapter. Live multi-agent AI reasoning will activate once the backend is connected."
                    )
                }
                if (plan != null) {
                    item {
                        var editableOverview by remember(plan.overview) { mutableStateOf(plan.overview) }
                        GlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Project Plan Overview", style = MaterialTheme.typography.titleMedium)
                                StatusPill(
                                    label = plan.complexityLabel,
                                    color = MaterialTheme.colorScheme.secondary,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = editableOverview,
                                onValueChange = { text ->
                                    editableOverview = text
                                    onUpdateDraft { st ->
                                        st.copy(generatedPlan = st.generatedPlan?.copy(overview = text))
                                    }
                                },
                                minLines = 3,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    item {
                        GlassCard {
                            Text("Key Features & Tech Stack", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            plan.features.forEach { feat ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(vertical = 3.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = AiBuilderTheme.extended.success,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(feat, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                plan.recommendedTech.forEach { tech ->
                                    StatusPill(
                                        label = tech,
                                        color = MaterialTheme.colorScheme.primary,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                }
                            }
                        }
                    }
                    item {
                        GlassCard {
                            Text("Architecture & Database", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(plan.architectureSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(plan.databaseSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    item {
                        GlassCard {
                            Text("Development Stages", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            plan.stages.forEach { stage ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${stage.order}. ${stage.title}", style = MaterialTheme.typography.titleSmall)
                                        Text(stage.deliverables, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("~${stage.estimatedDays}d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                    item {
                        GlassCard {
                            Text("Estimated Monthly Infrastructure Cost", style = MaterialTheme.typography.titleMedium)
                            Text(
                                plan.costEstimate.currencyNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = AiBuilderTheme.extended.warning
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            CostLine("AI API Usage", plan.costEstimate.aiApiUsdMonthly)
                            CostLine("Database", plan.costEstimate.databaseUsdMonthly)
                            CostLine("Hosting", plan.costEstimate.hostingUsdMonthly)
                            CostLine("Storage", plan.costEstimate.storageUsdMonthly)
                            CostLine("External Services", plan.costEstimate.externalServicesUsdMonthly)
                            CostLine("CI / Deployment", plan.costEstimate.deploymentUsdMonthly)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Estimated Total", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "~$${plan.costEstimate.totalMonthlyUsd} / mo",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onUpdateDraft { it.copy(step = 2) } },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(52.dp)
                        ) { Text("Back") }
                        GradientPrimaryButton(
                            text = "Approve & Save Blueprint",
                            onClick = onConfirmCreate,
                            testTag = "approve_create_project_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConceptPreviewCard(
    title: String,
    style: DesignConceptStyle,
    selected: Boolean,
    imageRes: Int,
    previewPainter: androidx.compose.ui.graphics.painter.Painter?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else AiBuilderTheme.extended.borderSubtle
        )
    ) {
        Column {
            AsyncImage(
                model = imageRes,
                contentDescription = "$title design concept preview",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )
            Column(modifier = Modifier.padding(10.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    style.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun CostLine(label: String, usd: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("~$usd USD", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}
