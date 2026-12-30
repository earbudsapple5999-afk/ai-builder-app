package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SeedData
import com.example.model.SubscriptionTier
import com.example.model.UserProfile
import com.example.ui.components.BackendNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.StackedDistributionBar
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AiBuilderTheme

@Composable
fun SubscriptionScreen(
    user: UserProfile,
    onSelectPlan: (SubscriptionTier) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = AiBuilderTheme.extended
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "Subscription & Billing",
            subtitle = "Placeholder pricing hypotheses",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BackendNoticeBanner(
                    title = "Payments Not Active",
                    message = "Prices (₹0 / ₹999 / ₹2,999 / Custom) are configurable placeholders. Real checkout requires a server-side payment gateway & webhook backend."
                )
            }

            item {
                GlassCard {
                    Text("Sample Usage Breakdown", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    StackedDistributionBar(
                        segments = listOf(
                            "Planning" to 38f,
                            "Design" to 28f,
                            "Brain" to 19f,
                            "QC" to 15f
                        ),
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                            ext.info,
                            ext.success
                        )
                    )
                }
            }

            items(SeedData.subscriptionPlans, key = { it.tier.name }) { plan ->
                val isCurrent = plan.tier == user.tier
                GlassCard(
                    borderColor = when {
                        plan.isRecommended -> MaterialTheme.colorScheme.primary
                        isCurrent -> ext.success
                        else -> ext.borderSubtle
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(plan.tier.label, style = MaterialTheme.typography.headlineSmall)
                            Text(plan.headline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (plan.isRecommended) {
                            StatusPill("Recommended", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                        } else if (isCurrent) {
                            StatusPill("Mock Active", ext.success, ext.successContainer)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = plan.tier.monthlyPlaceholderPrice,
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${plan.aiCreditsMonthly} · ${plan.projectLimit}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    plan.highlights.forEach { bullet ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.success, modifier = Modifier.size(16.dp))
                            Text(bullet, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (plan.isRecommended) {
                        Button(
                            onClick = { onSelectPlan(plan.tier) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Preview ${plan.tier.label} Checkout (Backend Req.)")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onSelectPlan(plan.tier) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Select ${plan.tier.label} (Placeholder)")
                        }
                    }
                }
            }

            item {
                Text("Recent Sample Usage History", style = MaterialTheme.typography.titleMedium)
            }
            items(SeedData.usageHistory, key = { it.id }) { usage ->
                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(usage.label, style = MaterialTheme.typography.titleSmall)
                            Text(usage.category, style = MaterialTheme.typography.labelSmall, color = ext.textTertiary)
                        }
                        Text(usage.amountLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
