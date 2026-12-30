package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.SeedData
import com.example.model.ActivityEvent
import com.example.model.Project
import com.example.model.ProjectStatus
import com.example.model.ProjectTemplate
import com.example.model.ProjectType
import com.example.model.UserProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.GradientProgressBar
import com.example.ui.components.MetricTile
import com.example.ui.components.PrototypeEstimateBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.UsageSparkline
import com.example.ui.theme.AiBuilderTheme

@Composable
fun HomeScreen(
    user: UserProfile,
    projects: List<Project>,
    activities: List<ActivityEvent>,
    unreadNotificationCount: Int,
    onBuildNewClick: () -> Unit,
    onPromptSubmit: (String) -> Unit,
    onCategorySelected: (ProjectType) -> Unit,
    onProjectClick: (String) -> Unit,
    onTemplateClick: (ProjectTemplate) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAgents: () -> Unit,
    onOpenSubscription: () -> Unit,
    onOpenProjectsTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    var quickPrompt by remember { mutableStateOf("") }
    val activeProjects = remember(projects) { projects.filter { !it.isArchived } }
    val ext = AiBuilderTheme.extended
    val heroPreviewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_studio) else null
    val avatarPreviewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_profile_avatar) else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = R.drawable.img_profile_avatar,
                    contentDescription = "User profile avatar",
                    placeholder = avatarPreviewPainter,
                    error = avatarPreviewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenProfile)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Welcome back, ${user.name.substringBefore(' ')}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = user.workspaceName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Box {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    if (unreadNotificationCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(ext.danger)
                        )
                    }
                }
            }
        }

        // Hero Studio Card with Image & Build Something New CTA
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_studio,
                    contentDescription = "AI Builder development studio backdrop",
                    placeholder = heroPreviewPainter,
                    error = heroPreviewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xE8070B18),
                                    Color(0xAA0B1020),
                                    Color(0x400B1020)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    PrototypeEstimateBadge(label = "Local Prototype · Backend Ready")
                    Column {
                        Text(
                            text = "AI Builder Studio",
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 26.sp),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Turn product specs into structured software blueprints, workspaces & Project Brain memory.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD1DBF0),
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        GradientPrimaryButton(
                            text = "Build Something New",
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = onBuildNewClick,
                            testTag = "build_something_new_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // AI Generation Prompt Box
        item {
            GlassCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Quick Project Prompt",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "Drafts Plan Locally",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textTertiary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = quickPrompt,
                    onValueChange = { quickPrompt = it },
                    placeholder = {
                        Text(
                            "e.g. Build a complete clinic management system with billing & analytics...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = ext.border
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (quickPrompt.isNotBlank()) {
                                    onPromptSubmit(quickPrompt.trim())
                                    quickPrompt = ""
                                } else {
                                    onBuildNewClick()
                                }
                            },
                            modifier = Modifier.testTag("home_prompt_submit")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Send,
                                contentDescription = "Start project from prompt",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_prompt_input")
                )
            }
        }

        // Software Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Categories",
                    subtitle = "Select a software domain to start",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val categories = listOf(
                        Triple(ProjectType.WEBSITE, "Websites", Icons.Rounded.Language),
                        Triple(ProjectType.ANDROID_APP, "Mobile Apps", Icons.Rounded.PhoneAndroid),
                        Triple(ProjectType.SAAS, "SaaS", Icons.Rounded.CloudQueue),
                        Triple(ProjectType.BUSINESS_SOFTWARE, "Business Software", Icons.Rounded.BusinessCenter)
                    )
                    items(categories) { (type, label, icon) ->
                        CategoryCard(
                            label = label,
                            count = activeProjects.count { it.type == type },
                            icon = icon,
                            onClick = { onCategorySelected(type) }
                        )
                    }
                }
            }
        }

        // Project Statistics & AI Credits
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(title = "Workspace Metrics", subtitle = "Local prototype state & sample quota")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = "Active Projects",
                        value = "${activeProjects.size}",
                        icon = Icons.Rounded.FolderOpen,
                        accent = MaterialTheme.colorScheme.primary,
                        caption = "${activeProjects.count { it.status == ProjectStatus.READY }} ready blueprints",
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Agents Defined",
                        value = "10",
                        icon = Icons.Rounded.Hub,
                        accent = MaterialTheme.colorScheme.secondary,
                        caption = "Interfaces ready",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Credits & Sparkline Card
                GlassCard(onClick = onOpenSubscription) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "AI Credits (Placeholder)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${user.aiCreditsUsed} / ${user.aiCreditsLimit} · ${user.tier.label} tier mock",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            label = "Plans",
                            color = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    GradientProgressBar(
                        progress = user.aiCreditsUsed.toFloat() / user.aiCreditsLimit.coerceAtLeast(1)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    UsageSparkline(
                        values = listOf(120f, 240f, 180f, 360f, 310f, 440f, 490f)
                    )
                }
            }
        }

        // Quick Actions
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Quick Actions")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile("Agents Hub", Icons.Rounded.Hub, Modifier.weight(1f), onOpenAgents)
                    QuickActionTile("All Projects", Icons.Rounded.Code, Modifier.weight(1f), onOpenProjectsTab)
                    QuickActionTile("Plans & Usage", Icons.Rounded.Bolt, Modifier.weight(1f), onOpenSubscription)
                }
            }
        }

        // Recent Projects
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Recent Projects",
                    actionLabel = "View all",
                    onActionClick = onOpenProjectsTab,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                activeProjects.take(3).forEach { project ->
                    HomeProjectRowCard(
                        project = project,
                        onClick = { onProjectClick(project.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Templates
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Blueprint Templates",
                    subtitle = "Launch a structured plan draft faster",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(SeedData.templates, key = { it.id }) { tpl ->
                        TemplateCard(template = tpl, onClick = { onTemplateClick(tpl) })
                    }
                }
            }
        }

        // Recent Activity
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Recent Activity", subtitle = "Latest local workspace updates")
                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    activities.take(4).forEachIndexed { idx, event ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 3.dp)
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (event.category) {
                                        "Brain" -> Icons.Rounded.Memory
                                        "Website" -> Icons.Rounded.Language
                                        else -> Icons.Rounded.RocketLaunch
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = event.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = event.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textTertiary
                            )
                        }
                        if (idx < activities.take(4).lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(ext.borderSubtle)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    label: String,
    count: Int,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(136.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, AiBuilderTheme.extended.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$count active",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(78.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, AiBuilderTheme.extended.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HomeProjectRowCard(
    project: Project,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = AiBuilderTheme.extended
    val (statusColor, statusBg) = statusColors(project.status)
    GlassCard(
        modifier = modifier.testTag("home_project_${project.id}"),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${project.type.label} · ${project.platform.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(label = project.status.label, color = statusColor, containerColor = statusBg, dot = true)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GradientProgressBar(
                progress = project.progressPercent / 100f,
                height = 6.dp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${project.progressPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = ext.textTertiary
            )
        }
    }
}

@Composable
private fun TemplateCard(
    template: ProjectTemplate,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(236.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, AiBuilderTheme.extended.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusPill(
                    label = template.type.shortLabel,
                    color = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
                StatusPill(
                    label = template.platform.label,
                    color = MaterialTheme.colorScheme.secondary,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = template.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = template.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = AiBuilderTheme.extended.success,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Use template blueprint",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun statusColors(status: ProjectStatus): Pair<Color, Color> {
    val ext = AiBuilderTheme.extended
    return when (status) {
        ProjectStatus.PLANNING -> MaterialTheme.colorScheme.secondary to MaterialTheme.colorScheme.secondaryContainer
        ProjectStatus.GENERATING -> ext.info to ext.infoContainer
        ProjectStatus.IN_DEVELOPMENT -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
        ProjectStatus.TESTING -> ext.warning to ext.warningContainer
        ProjectStatus.READY, ProjectStatus.DEPLOYED -> ext.success to ext.successContainer
        ProjectStatus.FAILED -> ext.danger to ext.dangerContainer
    }
}
