package com.example.data.integration

import com.example.model.AgentInfo
import com.example.model.AgentTask
import com.example.model.DesignConceptStyle
import com.example.model.ProjectPlan
import com.example.model.ProjectType
import com.example.model.SubscriptionTier
import com.example.model.TargetPlatform
import com.example.model.UserProfile

/**
 * Explicit status envelope so the UI never disguises offline/prototype responses
 * as live cloud execution, operational AI agents, payments, or deployments.
 */
enum class BackendConnectionState(val label: String) {
    CONNECTED("Connected"),
    DISCONNECTED_PROTOTYPE("Local Prototype · Backend Not Connected")
}

sealed interface IntegrationResult<out T> {
    data class Success<T>(val data: T, val isLocalDraft: Boolean = false) : IntegrationResult<T>
    data class BackendRequired(val feature: String, val requiredService: String, val message: String) : IntegrationResult<Nothing>
    data class Error(val message: String, val cause: Throwable? = null) : IntegrationResult<Nothing>
}

interface AiProviderClient {
    val connectionState: BackendConnectionState
    suspend fun sendProjectPrompt(
        projectId: String?,
        projectContextSummary: String,
        prompt: String
    ): IntegrationResult<String>
}

interface AiOrchestrator {
    val connectionState: BackendConnectionState
    fun listAgents(): List<AgentInfo>
    suspend fun draftProjectPlan(
        name: String,
        idea: String,
        type: ProjectType,
        platform: TargetPlatform,
        designStyle: DesignConceptStyle,
        techPreferences: List<String>
    ): IntegrationResult<ProjectPlan>
    suspend fun assignTask(projectId: String, task: AgentTask): IntegrationResult<AgentTask>
}

interface CodeExecutionService {
    val connectionState: BackendConnectionState
    suspend fun triggerCloudBuild(projectId: String, target: String): IntegrationResult<String>
    suspend fun runIsolatedTestSuite(projectId: String): IntegrationResult<String>
    suspend fun verifyRepairPatch(projectId: String, repairCaseId: String): IntegrationResult<String>
}

interface DeploymentService {
    val connectionState: BackendConnectionState
    suspend fun deployToProvider(projectId: String, provider: String, environment: String): IntegrationResult<String>
    suspend fun connectCustomDomain(projectId: String, domain: String): IntegrationResult<String>
}

interface BillingService {
    val connectionState: BackendConnectionState
    suspend fun initiateCheckout(tier: SubscriptionTier): IntegrationResult<String>
}

interface AuthService {
    val connectionState: BackendConnectionState
    suspend fun signInWithEmail(email: String, password: String): IntegrationResult<UserProfile>
    suspend fun signUpWithEmail(name: String, email: String, password: String): IntegrationResult<UserProfile>
    suspend fun requestPasswordReset(email: String): IntegrationResult<String>
}
