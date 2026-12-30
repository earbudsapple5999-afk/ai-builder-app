package com.example.model

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val roleTitle: String,
    val workspaceName: String,
    val tier: SubscriptionTier,
    val aiCreditsUsed: Int,
    val aiCreditsLimit: Int,
    val isSignedInLocally: Boolean = true
)

data class ProjectRequirement(
    val id: String,
    val title: String,
    val description: String,
    val priority: String = "High",
    val accepted: Boolean = true
)

data class DevelopmentStage(
    val id: String,
    val order: Int,
    val title: String,
    val deliverables: String,
    val estimatedDays: Int,
    val completed: Boolean = false
)

data class CostEstimate(
    val aiApiUsdMonthly: Int,
    val databaseUsdMonthly: Int,
    val hostingUsdMonthly: Int,
    val storageUsdMonthly: Int,
    val externalServicesUsdMonthly: Int,
    val deploymentUsdMonthly: Int,
    val currencyNote: String = "Estimates only — actual cloud costs vary by usage and provider."
) {
    val totalMonthlyUsd: Int
        get() = aiApiUsdMonthly + databaseUsdMonthly + hostingUsdMonthly +
            storageUsdMonthly + externalServicesUsdMonthly + deploymentUsdMonthly
}

data class ProjectPlan(
    val overview: String,
    val requirements: List<ProjectRequirement>,
    val features: List<String>,
    val recommendedTech: List<String>,
    val architectureSummary: String,
    val databaseSummary: String,
    val stages: List<DevelopmentStage>,
    val complexityLabel: String,
    val costEstimate: CostEstimate,
    val userApproved: Boolean = false
)

data class Project(
    val id: String,
    val name: String,
    val ideaSummary: String,
    val type: ProjectType,
    val platform: TargetPlatform,
    val status: ProjectStatus,
    val designStyle: DesignConceptStyle,
    val techPreferences: List<String>,
    val additionalInstructions: String,
    val referenceImageUri: String? = null,
    val progressPercent: Int,
    val isArchived: Boolean = false,
    val updatedAtMillis: Long,
    val createdAtMillis: Long,
    val plan: ProjectPlan,
    val moduleCount: Int,
    val fileCount: Int,
    val websiteSeoTitle: String = "",
    val websitePrimaryColor: String = "#3B82F6",
    val buildStatusLabel: String = "Blueprint Only (No Cloud Runner)",
    val testStatusLabel: String = "Pending Sandbox Execution"
)

data class FileVersion(
    val id: String,
    val fileId: String,
    val label: String,
    val content: String,
    val timestampMillis: Long
)

data class ProjectFile(
    val id: String,
    val projectId: String,
    val path: String,
    val language: String,
    val content: String,
    val lastModifiedMillis: Long,
    val versionNumber: Int = 1
)

data class AgentInfo(
    val role: AgentRole,
    val connectionState: AgentConnectionState,
    val queueCount: Int,
    val lastNote: String
)

data class AgentTask(
    val id: String,
    val projectId: String,
    val agentRole: AgentRole,
    val title: String,
    val description: String,
    val requiresApproval: Boolean,
    val statusLabel: String,
    val approvedByUser: Boolean = false
)

data class ProjectMemory(
    val id: String,
    val projectId: String,
    val category: MemoryCategory,
    val title: String,
    val content: String,
    val updatedAtMillis: Long,
    val sourceLabel: String = "User / Local Prototype"
)

data class Conversation(
    val id: String,
    val projectId: String?,
    val title: String,
    val updatedAtMillis: Long
)

data class ChatMessage(
    val id: String,
    val conversationId: String,
    val isUser: Boolean,
    val text: String,
    val timestampMillis: Long,
    val modeBadge: String? = null
)

data class BuildRecord(
    val id: String,
    val projectId: String,
    val versionTag: String,
    val target: String,
    val statusLabel: String,
    val durationLabel: String,
    val logSnippet: String,
    val timestampMillis: Long
)

data class TestIssue(
    val id: String,
    val category: TestCategory,
    val severity: String,
    val title: String,
    val affectedFile: String,
    val recommendation: String
)

data class TestReport(
    val id: String,
    val projectId: String,
    val category: TestCategory,
    val passedCount: Int,
    val failedCount: Int,
    val warningCount: Int,
    val statusLabel: String,
    val summary: String,
    val issues: List<TestIssue>
)

data class SelfRepairStep(
    val order: Int,
    val title: String,
    val detail: String,
    val status: SelfRepairStepStatus
)

data class SelfRepairCase(
    val id: String,
    val projectId: String,
    val errorSummary: String,
    val affectedFiles: List<String>,
    val proposedPatch: String,
    val userApproved: Boolean,
    val verificationStatus: String,
    val steps: List<SelfRepairStep>
)

data class DeploymentRecord(
    val id: String,
    val projectId: String,
    val provider: String,
    val environment: String,
    val statusLabel: String,
    val urlOrPlaceholder: String,
    val notes: String,
    val timestampMillis: Long
)

data class SubscriptionPlan(
    val tier: SubscriptionTier,
    val headline: String,
    val aiCreditsMonthly: String,
    val projectLimit: String,
    val highlights: List<String>,
    val isRecommended: Boolean = false
)

data class UsageRecord(
    val id: String,
    val label: String,
    val amountLabel: String,
    val timestampMillis: Long,
    val category: String
)

data class AppNotification(
    val id: String,
    val type: NotificationType,
    val title: String,
    val message: String,
    val timestampMillis: Long,
    val isRead: Boolean = false,
    val relatedProjectId: String? = null
)

data class TeamMember(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val status: String
)

data class TeamWorkspace(
    val id: String,
    val name: String,
    val members: List<TeamMember>,
    val sharedProjectCount: Int
)

data class ActivityEvent(
    val id: String,
    val title: String,
    val subtitle: String,
    val timestampMillis: Long,
    val category: String
)

data class ProjectTemplate(
    val id: String,
    val title: String,
    val type: ProjectType,
    val platform: TargetPlatform,
    val defaultPrompt: String,
    val summary: String,
    val suggestedStack: List<String>
)
