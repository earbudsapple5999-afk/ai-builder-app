package com.example.data.integration

import com.example.model.AgentConnectionState
import com.example.model.AgentInfo
import com.example.model.AgentRole
import com.example.model.AgentTask
import com.example.model.CostEstimate
import com.example.model.DesignConceptStyle
import com.example.model.DevelopmentStage
import com.example.model.ProjectPlan
import com.example.model.ProjectRequirement
import com.example.model.ProjectType
import com.example.model.SubscriptionTier
import com.example.model.TargetPlatform
import com.example.model.UserProfile
import java.util.UUID

/**
 * Local prototype adapter implementing [AiOrchestrator].
 * Generates structured planning blueprints locally on-device so users can test
 * the end-to-end UX while transparently marking remote AI agents as offline.
 */
class LocalPrototypeOrchestrator : AiOrchestrator {
    override val connectionState: BackendConnectionState = BackendConnectionState.DISCONNECTED_PROTOTYPE

    override fun listAgents(): List<AgentInfo> = AgentRole.entries.mapIndexed { idx, role ->
        AgentInfo(
            role = role,
            connectionState = when (role) {
                AgentRole.TESTING, AgentRole.DEBUGGING, AgentRole.DEPLOYMENT ->
                    AgentConnectionState.BLOCKED_SANDBOX
                AgentRole.PLANNER, AgentRole.ARCHITECT, AgentRole.UI_UX_DESIGNER ->
                    AgentConnectionState.INTERFACE_READY
                else -> AgentConnectionState.AWAITING_BACKEND
            },
            queueCount = if (idx < 3) 2 else if (idx % 2 == 0) 1 else 0,
            lastNote = "Integration contract ready. Connect orchestration backend to execute live agent tasks."
        )
    }

    override suspend fun draftProjectPlan(
        name: String,
        idea: String,
        type: ProjectType,
        platform: TargetPlatform,
        designStyle: DesignConceptStyle,
        techPreferences: List<String>
    ): IntegrationResult<ProjectPlan> {
        val cleanStack = techPreferences.ifEmpty {
            when (type) {
                ProjectType.WEBSITE -> listOf("Next.js", "TypeScript", "Tailwind CSS", "PostgreSQL")
                ProjectType.ANDROID_APP -> listOf("Kotlin", "Jetpack Compose", "Material 3", "Room / Supabase")
                ProjectType.IOS_APP -> listOf("Swift", "SwiftUI", "Combine", "PostgreSQL API")
                ProjectType.SAAS, ProjectType.BUSINESS_SOFTWARE -> listOf("Next.js API", "PostgreSQL", "Supabase Auth", "Workers")
                ProjectType.CUSTOM -> listOf("REST API", "PostgreSQL", "Redis Queue", "Cloud Storage")
            }
        }
        val baseAiCost = when (type) {
            ProjectType.WEBSITE -> 12
            ProjectType.SAAS, ProjectType.BUSINESS_SOFTWARE -> 45
            else -> 28
        }
        val plan = ProjectPlan(
            overview = "Structured local draft blueprint for $name (${type.label} · ${platform.label}). Scope derived from your prompt: \"${idea.take(180)}\". Review and customize modules before connecting a live generation backend.",
            requirements = listOf(
                ProjectRequirement(
                    id = UUID.randomUUID().toString(),
                    title = "Core domain workflows",
                    description = "Implement primary user flows described for $name with clean validation and empty/error states.",
                    priority = "Critical"
                ),
                ProjectRequirement(
                    id = UUID.randomUUID().toString(),
                    title = "Authentication & access control",
                    description = "Role-aware login, session isolation, and protected API endpoints.",
                    priority = "High"
                ),
                ProjectRequirement(
                    id = UUID.randomUUID().toString(),
                    title = "Responsive ${designStyle.label} UI system",
                    description = "Reusable tokens, accessible touch targets, and dark/light theme support.",
                    priority = "High"
                ),
                ProjectRequirement(
                    id = UUID.randomUUID().toString(),
                    title = "Observability & error recovery",
                    description = "Structured build logs, test reports, and audit-ready event history.",
                    priority = "Medium"
                )
            ),
            features = when (type) {
                ProjectType.WEBSITE -> listOf(
                    "Multi-page responsive layout & navigation",
                    "SEO metadata & semantic structure",
                    "Reusable hero, card, and lead-capture form components",
                    "Theme customization & live preview panel",
                    "Exportable source-code scaffold"
                )
                ProjectType.ANDROID_APP, ProjectType.IOS_APP -> listOf(
                    "Modular screen hierarchy & type-safe navigation",
                    "Authentication-ready repository layer",
                    "API client & offline cache abstractions",
                    "Separate build & automated test status panels"
                )
                else -> listOf(
                    "Role-based user & team management",
                    "Operational dashboard & reporting widgets",
                    "CRUD data management with audit history",
                    "Notification & webhook integration hooks",
                    "Configurable business workflow engine"
                )
            },
            recommendedTech = cleanStack,
            architectureSummary = "Layered Clean Architecture (UI → ViewModel/State → Repository → Remote API & Local Cache). Zero secrets stored in the client; privileged operations isolated behind backend services.",
            databaseSummary = "Normalized relational schema (PostgreSQL recommended) covering workspaces, users, roles, domain entities, audit logs, and versioned artifacts with Row-Level Security.",
            stages = listOf(
                DevelopmentStage(UUID.randomUUID().toString(), 1, "Discovery & Specification", "Requirements, Project Brain seed, data models", 2, true),
                DevelopmentStage(UUID.randomUUID().toString(), 2, "Design System & Wireframes", "${designStyle.label} tokens, adaptive layouts, navigation map", 3),
                DevelopmentStage(UUID.randomUUID().toString(), 3, "Core Feature Implementation", "Primary CRUD flows, state management, forms", 6),
                DevelopmentStage(UUID.randomUUID().toString(), 4, "Security, Testing & QC", "Unit/UI/integration suites, RBAC & dependency checks", 3),
                DevelopmentStage(UUID.randomUUID().toString(), 5, "Deployment Prep & Handoff", "Env config, CI/CD manifest, source export", 2)
            ),
            complexityLabel = if (type == ProjectType.WEBSITE) "Low–Medium" else "Medium–High",
            costEstimate = CostEstimate(
                aiApiUsdMonthly = baseAiCost,
                databaseUsdMonthly = if (type == ProjectType.WEBSITE) 10 else 25,
                hostingUsdMonthly = 18,
                storageUsdMonthly = 8,
                externalServicesUsdMonthly = if (type == ProjectType.SAAS || type == ProjectType.BUSINESS_SOFTWARE) 20 else 5,
                deploymentUsdMonthly = 10
            ),
            userApproved = false
        )
        return IntegrationResult.Success(plan, isLocalDraft = true)
    }

    override suspend fun assignTask(projectId: String, task: AgentTask): IntegrationResult<AgentTask> {
        return IntegrationResult.BackendRequired(
            feature = "Live Agent Task Execution",
            requiredService = "AI Orchestration Backend & Worker Queue",
            message = "Task '${task.title}' is saved locally for ${task.agentRole.title}, but remote execution requires a connected backend."
        )
    }
}

class LocalPrototypeAiClient : AiProviderClient {
    override val connectionState: BackendConnectionState = BackendConnectionState.DISCONNECTED_PROTOTYPE

    override suspend fun sendProjectPrompt(
        projectId: String?,
        projectContextSummary: String,
        prompt: String
    ): IntegrationResult<String> {
        val contextLine = if (projectContextSummary.isBlank()) {
            "No project is currently bound to this thread."
        } else {
            "Bound project context: $projectContextSummary"
        }
        val reply = buildString {
            appendLine("[Local Prototype Mode — Live AI Provider Not Connected]")
            appendLine()
            appendLine(contextLine)
            appendLine()
            appendLine("Your prompt was recorded locally:")
            appendLine("\"${prompt.trim()}\"")
            appendLine()
            appendLine("When the backend AI Orchestrator is connected, this message will route through the Planner, Architect, and Domain Developer agents with your Project Brain memory attached.")
            appendLine()
            append("Suggested next local actions: inspect the Project Brain, edit files in Workspace, or refine your project plan.")
        }
        return IntegrationResult.Success(reply, isLocalDraft = true)
    }
}

class UnconnectedCodeExecutionService : CodeExecutionService {
    override val connectionState: BackendConnectionState = BackendConnectionState.DISCONNECTED_PROTOTYPE

    override suspend fun triggerCloudBuild(projectId: String, target: String): IntegrationResult<String> =
        IntegrationResult.BackendRequired(
            feature = "Cloud Build Pipeline",
            requiredService = "Isolated Cloud Build Runner (Docker / CI)",
            message = "Arbitrary code compilation is disabled on-device for security. Connect a cloud build backend to execute '$target' builds."
        )

    override suspend fun runIsolatedTestSuite(projectId: String): IntegrationResult<String> =
        IntegrationResult.BackendRequired(
            feature = "Automated Test Execution",
            requiredService = "Sandboxed CI Testing Environment",
            message = "Live unit, integration, and security scanners require a connected sandbox runner."
        )

    override suspend fun verifyRepairPatch(projectId: String, repairCaseId: String): IntegrationResult<String> =
        IntegrationResult.BackendRequired(
            feature = "Self-Repair Verification",
            requiredService = "Isolated Sandbox Runner + Test Suite",
            message = "AI Builder never marks a repair as verified without executing tests in an isolated backend environment."
        )
}

class UnconnectedDeploymentService : DeploymentService {
    override val connectionState: BackendConnectionState = BackendConnectionState.DISCONNECTED_PROTOTYPE

    override suspend fun deployToProvider(projectId: String, provider: String, environment: String): IntegrationResult<String> =
        IntegrationResult.BackendRequired(
            feature = "Live Deployment ($provider)",
            requiredService = "Deployment Gateway & Hosting API",
            message = "No fake live deployment was created. Export your project blueprint or connect $provider credentials on the backend."
        )

    override suspend fun connectCustomDomain(projectId: String, domain: String): IntegrationResult<String> =
        IntegrationResult.BackendRequired(
            feature = "Custom Domain Routing",
            requiredService = "DNS Verification & TLS Provisioning Service",
            message = "Domain '$domain' cannot be verified without an active hosting backend."
        )
}

class UnconnectedBillingService : BillingService {
    override val connectionState: BackendConnectionState = BackendConnectionState.DISCONNECTED_PROTOTYPE

    override suspend fun initiateCheckout(tier: SubscriptionTier): IntegrationResult<String> =
        IntegrationResult.BackendRequired(
            feature = "${tier.label} Plan Checkout",
            requiredService = "Secure Payment Gateway & Backend Webhooks",
            message = "Pricing shown (${tier.monthlyPlaceholderPrice}) is placeholder only. Real billing is disabled until a payment provider is configured server-side."
        )
}

class LocalPrototypeAuthService : AuthService {
    override val connectionState: BackendConnectionState = BackendConnectionState.DISCONNECTED_PROTOTYPE

    override suspend fun signInWithEmail(email: String, password: String): IntegrationResult<UserProfile> =
        IntegrationResult.BackendRequired(
            feature = "Cloud Authentication",
            requiredService = "Supabase Auth / OIDC Backend",
            message = "Account sign-in for '$email' requires a secure authentication backend. You are currently viewing a local prototype profile."
        )

    override suspend fun signUpWithEmail(name: String, email: String, password: String): IntegrationResult<UserProfile> =
        IntegrationResult.BackendRequired(
            feature = "Account Registration",
            requiredService = "Supabase Auth / OIDC Backend",
            message = "Real account creation for '$name' requires a configured auth backend."
        )

    override suspend fun requestPasswordReset(email: String): IntegrationResult<String> =
        IntegrationResult.BackendRequired(
            feature = "Password Reset",
            requiredService = "Auth Email Provider Backend",
            message = "Password recovery email cannot be sent from an offline prototype."
        )
}
