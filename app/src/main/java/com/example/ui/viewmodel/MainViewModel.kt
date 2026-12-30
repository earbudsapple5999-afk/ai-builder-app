package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.integration.IntegrationResult
import com.example.data.local.AiBuilderDatabase
import com.example.data.local.SeedData
import com.example.data.local.SettingsDataStore
import com.example.data.repository.AiBuilderRepository
import com.example.model.ActivityEvent
import com.example.model.AgentInfo
import com.example.model.AppNotification
import com.example.model.ChatMessage
import com.example.model.Conversation
import com.example.model.DesignConceptStyle
import com.example.model.FileVersion
import com.example.model.MemoryCategory
import com.example.model.Project
import com.example.model.ProjectFile
import com.example.model.ProjectMemory
import com.example.model.ProjectPlan
import com.example.model.ProjectStatus
import com.example.model.ProjectType
import com.example.model.SubscriptionTier
import com.example.model.TargetPlatform
import com.example.model.ThemeMode
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class BackendNotice(
    val featureName: String,
    val requiredService: String
)

data class CreateDraftState(
    val step: Int = 0,
    val name: String = "",
    val idea: String = "",
    val type: ProjectType = ProjectType.BUSINESS_SOFTWARE,
    val platform: TargetPlatform = TargetPlatform.CROSS_PLATFORM,
    val designStyle: DesignConceptStyle = DesignConceptStyle.FUTURISTIC,
    val techPreferences: List<String> = listOf("Next.js", "PostgreSQL", "Supabase Auth"),
    val additionalInstructions: String = "",
    val referenceImageUri: String? = null,
    val generatedPlan: ProjectPlan? = null,
    val isGeneratingPlan: Boolean = false,
    val error: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AiBuilderDatabase.getInstance(application)
    private val settings = SettingsDataStore(application)
    val repository = AiBuilderRepository(db.dao(), settings)

    val projects: StateFlow<List<Project>> = repository.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allFiles: StateFlow<List<ProjectFile>> = repository.allFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val memories: StateFlow<List<ProjectMemory>> = repository.memories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val conversations: StateFlow<List<Conversation>> = repository.conversations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val messages: StateFlow<List<ChatMessage>> = repository.messages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val notifications: StateFlow<List<AppNotification>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activities: StateFlow<List<ActivityEvent>> = repository.activities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val themeMode: StateFlow<ThemeMode> = settings.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.DARK)

    val notificationsEnabled: StateFlow<Boolean> = settings.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val requireApprovalBeforePatch: StateFlow<Boolean> = settings.requireApprovalBeforePatch
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val telemetryOptIn: StateFlow<Boolean> = settings.telemetryOptIn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _userProfile = MutableStateFlow(SeedData.defaultUser)
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _agents = MutableStateFlow<List<AgentInfo>>(repository.orchestrator.listAgents())
    val agents: StateFlow<List<AgentInfo>> = _agents.asStateFlow()

    private val _createDraft = MutableStateFlow(CreateDraftState())
    val createDraft: StateFlow<CreateDraftState> = _createDraft.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _backendNotice = MutableStateFlow<BackendNotice?>(null)
    val backendNotice: StateFlow<BackendNotice?> = _backendNotice.asStateFlow()

    private val _approvedRepairIds = MutableStateFlow<Set<String>>(emptySet())
    val approvedRepairIds: StateFlow<Set<String>> = _approvedRepairIds.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
        }
    }

    fun clearSnackbar() { _snackbarMessage.value = null }
    fun postMessage(msg: String) { _snackbarMessage.value = msg }
    fun dismissBackendNotice() { _backendNotice.value = null }
    fun showBackendNotice(feature: String, requiredService: String) {
        _backendNotice.value = BackendNotice(feature, requiredService)
    }

    fun observeFiles(projectId: String): Flow<List<ProjectFile>> = repository.observeFiles(projectId)
    fun observeVersions(fileId: String): Flow<List<FileVersion>> = repository.observeVersions(fileId)

    // Create wizard mutations
    fun updateDraft(transform: (CreateDraftState) -> CreateDraftState) {
        _createDraft.update(transform)
    }

    fun applyTemplate(prompt: String, type: ProjectType, platform: TargetPlatform, title: String, stack: List<String>) {
        _createDraft.value = CreateDraftState(
            step = 0,
            name = title,
            idea = prompt,
            type = type,
            platform = platform,
            techPreferences = stack
        )
    }

    fun resetCreateDraft() {
        _createDraft.value = CreateDraftState()
    }

    fun generateLocalPlanDraft() {
        val draft = _createDraft.value
        if (draft.idea.trim().length < 10) {
            _createDraft.update { it.copy(error = "Describe your software idea in at least 10 characters.") }
            return
        }
        val effectiveName = draft.name.trim().ifBlank {
            draft.idea.trim().split(" ").take(3).joinToString(" ")
        }
        viewModelScope.launch {
            _createDraft.update { it.copy(isGeneratingPlan = true, error = null, name = effectiveName) }
            when (val res = repository.orchestrator.draftProjectPlan(
                name = effectiveName,
                idea = draft.idea.trim(),
                type = draft.type,
                platform = draft.platform,
                designStyle = draft.designStyle,
                techPreferences = draft.techPreferences
            )) {
                is IntegrationResult.Success -> {
                    _createDraft.update {
                        it.copy(isGeneratingPlan = false, generatedPlan = res.data, step = 3)
                    }
                }
                is IntegrationResult.BackendRequired -> {
                    _createDraft.update { it.copy(isGeneratingPlan = false, error = res.message) }
                }
                is IntegrationResult.Error -> {
                    _createDraft.update { it.copy(isGeneratingPlan = false, error = res.message) }
                }
            }
        }
    }

    fun finalizeCreateProject(onCreated: (String) -> Unit) {
        val draft = _createDraft.value
        val plan = draft.generatedPlan ?: return
        val now = System.currentTimeMillis()
        val id = "proj_${UUID.randomUUID().toString().take(8)}"
        val project = Project(
            id = id,
            name = draft.name.trim().ifBlank { "Untitled Blueprint" },
            ideaSummary = draft.idea.trim(),
            type = draft.type,
            platform = draft.platform,
            status = ProjectStatus.PLANNING,
            designStyle = draft.designStyle,
            techPreferences = draft.techPreferences,
            additionalInstructions = draft.additionalInstructions.trim(),
            referenceImageUri = draft.referenceImageUri,
            progressPercent = 18,
            updatedAtMillis = now,
            createdAtMillis = now,
            plan = plan.copy(userApproved = true),
            moduleCount = plan.features.size,
            fileCount = 3,
            websiteSeoTitle = "${draft.name.trim()} — Blueprint"
        )
        val starters = repository.buildStarterFilesForProject(project)
        viewModelScope.launch {
            repository.createProject(project, starters)
            _createDraft.value = CreateDraftState()
            _snackbarMessage.value = "Blueprint '${project.name}' saved locally."
            onCreated(id)
        }
    }

    // Project actions
    fun renameProject(project: Project, newName: String) {
        viewModelScope.launch {
            repository.renameProject(project, newName)
            _snackbarMessage.value = "Renamed to $newName"
        }
    }

    fun duplicateProject(project: Project) {
        viewModelScope.launch {
            repository.duplicateProject(project)
            _snackbarMessage.value = "Duplicated '${project.name}'"
        }
    }

    fun toggleArchiveProject(project: Project) {
        viewModelScope.launch {
            val next = !project.isArchived
            repository.setProjectArchived(project, next)
            _snackbarMessage.value = if (next) "Project archived" else "Project restored"
        }
    }

    fun deleteProject(projectId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            _snackbarMessage.value = "Project deleted locally"
            onDeleted()
        }
    }

    fun updateWebsiteSettings(project: Project, seoTitle: String, primaryHex: String) {
        viewModelScope.launch {
            repository.updateProject(project.copy(websiteSeoTitle = seoTitle, websitePrimaryColor = primaryHex))
            _snackbarMessage.value = "Website settings saved locally"
        }
    }

    // Workspace file operations
    fun saveFile(file: ProjectFile, newContent: String, versionLabel: String? = null) {
        viewModelScope.launch {
            repository.saveFileContent(file, newContent, versionLabel)
            _snackbarMessage.value = "Saved ${file.path.substringAfterLast('/')}"
        }
    }

    fun createFile(project: Project, path: String, language: String, content: String) {
        viewModelScope.launch {
            repository.createFile(project, path, language, content)
            _snackbarMessage.value = "Created $path"
        }
    }

    fun deleteFile(file: ProjectFile) {
        viewModelScope.launch {
            repository.deleteFile(file)
            _snackbarMessage.value = "Removed ${file.path.substringAfterLast('/')}"
        }
    }

    // Project Brain operations
    fun addMemory(projectId: String, category: MemoryCategory, title: String, content: String) {
        viewModelScope.launch {
            repository.addMemory(projectId, category, title, content)
            _snackbarMessage.value = "Saved to Project Brain"
        }
    }

    fun deleteMemory(memoryId: String) {
        viewModelScope.launch {
            repository.deleteMemory(memoryId)
            _snackbarMessage.value = "Removed memory entry"
        }
    }

    // AI Assistant
    fun createConversation(projectId: String?, title: String, onReady: (Conversation) -> Unit) {
        viewModelScope.launch {
            val conv = repository.createConversation(projectId, title)
            onReady(conv)
        }
    }

    fun sendPrompt(conversation: Conversation, prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return
        val project = conversation.projectId?.let { pid -> projects.value.find { it.id == pid } }
        val contextSummary = project?.let { "${it.name} (${it.type.label} · ${it.platform.label}) — ${it.designStyle.label}" } ?: ""
        viewModelScope.launch {
            repository.sendAssistantMessage(conversation, contextSummary, trimmed)
        }
    }

    // Self-repair approval (strictly keeps verification honest)
    fun approveRepairProposal(repairCaseId: String) {
        _approvedRepairIds.update { it + repairCaseId }
        _snackbarMessage.value = "Approval recorded locally. Execution & verification require a cloud sandbox."
    }

    // Backend-gated actions (explicitly honest)
    fun requestCloudBuild(projectId: String, target: String) {
        viewModelScope.launch {
            val res = repository.codeExecutionService.triggerCloudBuild(projectId, target)
            if (res is IntegrationResult.BackendRequired) {
                showBackendNotice(res.feature, res.requiredService)
            }
        }
    }

    fun requestTestRun(projectId: String) {
        viewModelScope.launch {
            val res = repository.codeExecutionService.runIsolatedTestSuite(projectId)
            if (res is IntegrationResult.BackendRequired) {
                showBackendNotice(res.feature, res.requiredService)
            }
        }
    }

    fun requestRepairVerification(projectId: String, repairCaseId: String) {
        viewModelScope.launch {
            val res = repository.codeExecutionService.verifyRepairPatch(projectId, repairCaseId)
            if (res is IntegrationResult.BackendRequired) {
                showBackendNotice(res.feature, res.requiredService)
            }
        }
    }

    fun requestDeploy(projectId: String, provider: String) {
        viewModelScope.launch {
            val res = repository.deploymentService.deployToProvider(projectId, provider, "Staging")
            if (res is IntegrationResult.BackendRequired) {
                showBackendNotice(res.feature, res.requiredService)
            }
        }
    }

    fun requestDomainConnect(projectId: String, domain: String) {
        viewModelScope.launch {
            val res = repository.deploymentService.connectCustomDomain(projectId, domain)
            if (res is IntegrationResult.BackendRequired) {
                showBackendNotice(res.feature, res.requiredService)
            }
        }
    }

    fun requestSubscriptionCheckout(tier: SubscriptionTier) {
        viewModelScope.launch {
            val res = repository.billingService.initiateCheckout(tier)
            if (res is IntegrationResult.BackendRequired) {
                showBackendNotice(res.feature, res.requiredService)
            }
        }
    }

    fun requestAuthAction(email: String, password: String, isSignUp: Boolean, name: String) {
        viewModelScope.launch {
            val res = if (isSignUp) {
                repository.authService.signUpWithEmail(name, email, password)
            } else {
                repository.authService.signInWithEmail(email, password)
            }
            if (res is IntegrationResult.BackendRequired) {
                showBackendNotice(res.feature, res.requiredService)
            }
        }
    }

    // Notifications & Settings
    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            _snackbarMessage.value = "All notifications marked read"
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { settings.setNotificationsEnabled(enabled) }
    }

    fun setRequireApprovalBeforePatch(enabled: Boolean) {
        viewModelScope.launch { settings.setRequireApprovalBeforePatch(enabled) }
    }

    fun setTelemetryOptIn(enabled: Boolean) {
        viewModelScope.launch { settings.setTelemetryOptIn(enabled) }
    }

    fun formatExportBundle(project: Project, projectFiles: List<ProjectFile>): String = buildString {
        appendLine("AI BUILDER — PROJECT BLUEPRINT EXPORT")
        appendLine("======================================")
        appendLine("Project: ${project.name}")
        appendLine("Type: ${project.type.label} | Platform: ${project.platform.label}")
        appendLine("Design: ${project.designStyle.label}")
        appendLine("Stack: ${project.plan.recommendedTech.joinToString(", ")}")
        appendLine("Summary: ${project.ideaSummary}")
        appendLine()
        appendLine("ARCHITECTURE")
        appendLine(project.plan.architectureSummary)
        appendLine()
        appendLine("DATABASE")
        appendLine(project.plan.databaseSummary)
        appendLine()
        appendLine("FILES (${projectFiles.size})")
        projectFiles.forEach { file ->
            appendLine("--- ${file.path} (v${file.versionNumber}) ---")
            appendLine(file.content)
            appendLine()
        }
    }
}
