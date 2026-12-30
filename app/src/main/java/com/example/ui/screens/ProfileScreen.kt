package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.UserProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientProgressBar
import com.example.ui.components.SecurityPill
import com.example.ui.components.StatusPill
import com.example.ui.theme.AiBuilderTheme

@Composable
fun ProfileScreen(
    user: UserProfile,
    unreadCount: Int,
    onOpenSubscription: () -> Unit,
    onOpenTeam: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAgents: () -> Unit,
    onOpenAuth: () -> Unit,
    onHelpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val avatarPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_profile_avatar) else null
    val ext = AiBuilderTheme.extended

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Profile & Workspace",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = R.drawable.img_profile_avatar,
                        contentDescription = "Founder profile avatar",
                        placeholder = avatarPreview,
                        error = avatarPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.name, style = MaterialTheme.typography.titleLarge)
                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                label = "${user.tier.label} (Placeholder)",
                                color = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                            SecurityPill()
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Sample AI Credits", style = MaterialTheme.typography.labelMedium)
                    Text("${user.aiCreditsUsed} / ${user.aiCreditsLimit}", style = MaterialTheme.typography.labelSmall)
                }
                Spacer(modifier = Modifier.height(6.dp))
                GradientProgressBar(progress = user.aiCreditsUsed.toFloat() / user.aiCreditsLimit.coerceAtLeast(1))
            }
        }

        item {
            GlassCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                ProfileRowItem("Subscription & Plans", "Compare Free, Pro, Business, Enterprise", Icons.Rounded.CreditCard, onOpenSubscription, testTag = "profile_subscription_row")
                ProfileRowItem("Team Collaboration", "Workspaces, roles & invitations", Icons.Rounded.Groups, onOpenTeam, testTag = "profile_team_row")
                ProfileRowItem("AI Agents Orchestrator", "Inspect 10 agent roles & status", Icons.Rounded.Hub, onOpenAgents)
                ProfileRowItem(
                    "Notifications",
                    if (unreadCount > 0) "$unreadCount unread updates" else "All caught up",
                    Icons.Rounded.Notifications,
                    onOpenNotifications
                )
            }
        }

        item {
            GlassCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                ProfileRowItem("Account & Sign-In", "Auth UI preview (backend ready)", Icons.AutoMirrored.Rounded.Login, onOpenAuth)
                ProfileRowItem("Settings & Theme", "Dark Navy / Crisp Light, alerts, privacy", Icons.Rounded.Settings, onOpenSettings, testTag = "profile_settings_row")
                ProfileRowItem("Security & Privacy", "Zero-secret client architecture overview", Icons.Rounded.Security, onOpenSettings)
                ProfileRowItem("Help & Support", "Prototype limitations & roadmap", Icons.AutoMirrored.Rounded.HelpOutline, onHelpClick)
            }
        }

        item {
            Text(
                text = "AI Builder Prototype · v1.0 · Proposed Backend: Next.js API + PostgreSQL + Supabase Auth + Isolated Sandboxes",
                style = MaterialTheme.typography.labelSmall,
                color = ext.textTertiary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun ProfileRowItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
