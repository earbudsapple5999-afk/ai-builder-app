package com.example.data.repository

import com.example.data.integration.AiOrchestrator
import com.example.data.integration.AiProviderClient
import com.example.data.integration.AuthService
import com.example.data.integration.BillingService
import com.example.data.integration.CodeExecutionService
import com.example.data.integration.DeploymentService
import com.example.data.integration.IntegrationResult
import com.example.data.integration.LocalPrototypeAiClient
import com.example.data.integration.LocalPrototypeAuthService
import com.example.data.integration.LocalPrototypeOrchestrator
import com.example.data.integration.UnconnectedBillingService
import com.example.data.integration.UnconnectedCodeExecutionService
import com.example.data.integration.UnconnectedDeploymentService
import com.example.data.local.ActivityEntity
import com.example.data.local.AiBuilderDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.FileVersionEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectFileEntity
import com.example.data.local.ProjectMemoryEntity
import com.example.data.local.SeedData
import com.example.data.local.SettingsDataStore
import com.example.model.ActivityEvent
import com.example.model.AppNotification
import com.example.model.ChatMessage
import com.example.model.Conversation
import com.example.model.DesignConceptStyle
import com.example.model.FileVersion
import com.example.model.MemoryCategory
import com.example.model.NotificationType
import com.example.model.Project
import com.example.model.ProjectFile
import com.example.model.ProjectMemory
import com.example.model.ProjectPlan
import com.example.model.ProjectStatus
import com.example.model.ProjectType
import com.example.model.TargetPlatform
import com.example.model.ThemeMode
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class AiBuilderRepository(
    private val dao: AiBuilderDao,
    val settings: SettingsDataStore,
    val orchestrator: AiOrchestrator = LocalPrototypeOrchestrator(),
    val aiClient: AiProviderClient = LocalPrototypeAiClient(),
    val codeExecutionService: CodeExecutionService = UnconnectedCodeExecutionService(),
    val deploymentService: DeploymentService = UnconnectedDeploymentService(),
    val billingService: BillingService = UnconnectedBillingService(),
    val authService: AuthService = LocalPrototypeAuthService()
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val planAdapter = moshi.adapter(ProjectPlan::class.java)
    private val stringListAdapter = moshi.adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java)
    )

    val projects: Flow<List<Project>> = dao.observeProjects().map { list -> list.map { it.toDomain() } }
    val allFiles: Flow<List<ProjectFile>> = dao.observeAllFiles().map { list -> list.map { it.toDomain() } }
    val memories: Flow<List<ProjectMemory>> = dao.observeAllMemories().map { list -> list.map { it.toDomain() } }
    val conversations: Flow<List<Conversation>> = dao.observeConversations().map { list -> list.map { it.toDomain() } }
    val messages: Flow<List<ChatMessage>> = dao.observeAllMessages().map { list -> list.map { it.toDomain() } }
    val notifications: Flow<List<AppNotification>> = dao.observeNotifications().map { list -> list.map { it.toDomain() } }
    val activities: Flow<List<ActivityEvent>> = dao.observeActivity().map { list -> list.map { it.toDomain() } }

    fun observeFiles(projectId: String): Flow<List<ProjectFile>> =
        dao.observeFilesForProject(projectId).map { list -> list.map { it.toDomain() } }

    fun observeVersions(fileId: String): Flow<List<FileVersion>> =
        dao.observeVersionsForFile(fileId).map { list -> list.map { it.toDomain() } }

    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.countProjects() == 0) {
            dao.upsertProjects(SeedData.projects.map { it.toEntity() })
            dao.upsertFiles(SeedData.projectFiles.map { it.toEntity() })
            SeedData.projectFiles.forEach { file ->
                dao.insertVersion(
                    FileVersionEntity(
                        id = "ver_init_${file.id}",
                        fileId = file.id,
                        label = "v1 · Initial blueprint",
                        content = file.content,
                        timestampMillis = file.lastModifiedMillis
                    )
                )
            }
            dao.upsertMemories(SeedData.projectMemories.map { it.toEntity() })
            dao.upsertConversations(SeedData.conversations.map { it.toEntity() })
            dao.insertMessages(SeedData.messages.map { it.toEntity() })
            dao.upsertNotifications(SeedData.notifications.map { it.toEntity() })
            dao.insertActivities(SeedData.activities.map { it.toEntity() })
        }
    }

    suspend fun createProject(project: Project, starterFiles: List<ProjectFile>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        dao.upsertProject(project.copy(fileCount = starterFiles.size, updatedAtMillis = now).toEntity())
        if (starterFiles.isNotEmpty()) {
            dao.upsertFiles(starterFiles.map { it.toEntity() })
            starterFiles.forEach { file ->
                dao.insertVersion(
                    FileVersionEntity(
                        id = UUID.randomUUID().toString(),
                        fileId = file.id,
                        label = "v1 · Generated scaffold",
                        content = file.content,
                        timestampMillis = now
                    )
                )
            }
        }
        // Seed Project Brain automatically
        dao.upsertMemories(
            listOf(
                ProjectMemory(
                    id = UUID.randomUUID().toString(),
                    projectId = project.id,
                    category = MemoryCategory.ORIGINAL_IDEA,
                    title = "Original Concept",
                    content = project.ideaSummary,
                    updatedAtMillis = now,
                    sourceLabel = "Project Creation"
                ).toEntity(),
                ProjectMemory(
                    id = UUID.randomUUID().toString(),
                    projectId = project.id,
                    category = MemoryCategory.TECH_STACK,
                    title = "Selected Stack",
                    content = project.plan.recommendedTech.joinToString(", "),
                    updatedAtMillis = now,
                    sourceLabel = "Planner Draft"
                ).toEntity(),
                ProjectMemory(
                    id = UUID.randomUUID().toString(),
                    projectId = project.id,
                    category = MemoryCategory.DESIGN_SYSTEM,
                    title = "Design Concept",
                    content = "${project.designStyle.label}: ${project.designStyle.tagline}",
                    updatedAtMillis = now,
                    sourceLabel = "Design Selection"
                ).toEntity()
            )
        )
        dao.insertActivity(
            ActivityEntity(
                id = UUID.randomUUID().toString(),
                title = "Created ${project.name}",
                subtitle = "${project.type.label} · ${project.platform.label} blueprint saved locally",
                timestampMillis = now,
                category = "Project"
            )
        )
        dao.upsertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                type = NotificationType.GENERATION.name,
                title = "Blueprint Saved: ${project.name}",
                message = "Local project plan and ${starterFiles.size} starter files created.",
                timestampMillis = now,
                isRead = false,
                relatedProjectId = project.id
            )
        )
    }

    suspend fun updateProject(project: Project) = withContext(Dispatchers.IO) {
        dao.upsertProject(project.copy(updatedAtMillis = System.currentTimeMillis()).toEntity())
    }

    suspend fun renameProject(project: Project, newName: String) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        dao.upsertProject(project.copy(name = newName, updatedAtMillis = now).toEntity())
        dao.insertActivity(
            ActivityEntity(
                id = UUID.randomUUID().toString(),
                title = "Renamed project to $newName",
                subtitle = "Updated locally",
                timestampMillis = now,
                category = "Project"
            )
        )
    }

    suspend fun duplicateProject(project: Project) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val copyId = "proj_${UUID.randomUUID().toString().take(8)}"
        val copy = project.copy(
            id = copyId,
            name = "${project.name} (Copy)",
            status = ProjectStatus.PLANNING,
            updatedAtMillis = now,
            createdAtMillis = now,
            isArchived = false
        )
        dao.upsertProject(copy.toEntity())
        dao.insertActivity(
            ActivityEntity(
                id = UUID.randomUUID().toString(),
                title = "Duplicated ${project.name}",
                subtitle = "Created local copy '${copy.name}'",
                timestampMillis = now,
                category = "Project"
            )
        )
    }

    suspend fun setProjectArchived(project: Project, archived: Boolean) = withContext(Dispatchers.IO) {
        dao.upsertProject(project.copy(isArchived = archived, updatedAtMillis = System.currentTimeMillis()).toEntity())
    }

    suspend fun deleteProject(projectId: String) = withContext(Dispatchers.IO) {
        dao.deleteFilesForProject(projectId)
        dao.deleteMemoriesForProject(projectId)
        dao.deleteProjectById(projectId)
    }

    suspend fun saveFileContent(file: ProjectFile, newContent: String, versionLabel: String? = null) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val nextVersion = file.versionNumber + 1
        val updated = file.copy(content = newContent, lastModifiedMillis = now, versionNumber = nextVersion)
        dao.upsertFile(updated.toEntity())
        dao.insertVersion(
            FileVersionEntity(
                id = UUID.randomUUID().toString(),
                fileId = file.id,
                label = versionLabel ?: "v$nextVersion · Manual edit",
                content = newContent,
                timestampMillis = now
            )
        )
        dao.insertActivity(
            ActivityEntity(
                id = UUID.randomUUID().toString(),
                title = "Saved ${file.path.substringAfterLast('/')}",
                subtitle = "Version v$nextVersion stored in workspace history",
                timestampMillis = now,
                category = "Workspace"
            )
        )
    }

    suspend fun createFile(project: Project, path: String, language: String, content: String) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val file = ProjectFile(
            id = "file_${UUID.randomUUID().toString().take(8)}",
            projectId = project.id,
            path = path,
            language = language,
            content = content,
            lastModifiedMillis = now,
            versionNumber = 1
        )
        dao.upsertFile(file.toEntity())
        dao.insertVersion(
            FileVersionEntity(
                id = UUID.randomUUID().toString(),
                fileId = file.id,
                label = "v1 · Created",
                content = content,
                timestampMillis = now
            )
        )
        dao.upsertProject(project.copy(fileCount = project.fileCount + 1, updatedAtMillis = now).toEntity())
    }

    suspend fun deleteFile(file: ProjectFile) = withContext(Dispatchers.IO) {
        dao.deleteFileById(file.id)
    }

    suspend fun addMemory(projectId: String, category: MemoryCategory, title: String, content: String) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        dao.upsertMemory(
            ProjectMemory(
                id = UUID.randomUUID().toString(),
                projectId = projectId,
                category = category,
                title = title,
                content = content,
                updatedAtMillis = now,
                sourceLabel = "User Entry"
            ).toEntity()
        )
        dao.insertActivity(
            ActivityEntity(
                id = UUID.randomUUID().toString(),
                title = "Updated Project Brain",
                subtitle = title,
                timestampMillis = now,
                category = "Brain"
            )
        )
    }

    suspend fun deleteMemory(memoryId: String) = withContext(Dispatchers.IO) {
        dao.deleteMemoryById(memoryId)
    }

    suspend fun createConversation(projectId: String?, title: String): Conversation = withContext(Dispatchers.IO) {
        val conv = Conversation(
            id = "conv_${UUID.randomUUID().toString().take(8)}",
            projectId = projectId,
            title = title,
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertConversation(conv.toEntity())
        conv
    }

    suspend fun sendAssistantMessage(
        conversation: Conversation,
        projectContextSummary: String,
        prompt: String
    ): IntegrationResult<String> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        dao.insertMessage(
            ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                conversationId = conversation.id,
                isUser = true,
                text = prompt,
                timestampMillis = now,
                modeBadge = null
            )
        )
        dao.upsertConversation(conversation.copy(updatedAtMillis = now).toEntity())
        val result = aiClient.sendProjectPrompt(conversation.projectId, projectContextSummary, prompt)
        if (result is IntegrationResult.Success) {
            dao.insertMessage(
                ChatMessageEntity(
                    id = UUID.randomUUID().toString(),
                    conversationId = conversation.id,
                    isUser = false,
                    text = result.data,
                    timestampMillis = System.currentTimeMillis(),
                    modeBadge = "Local Draft · Offline"
                )
            )
        }
        result
    }

    suspend fun markNotificationRead(id: String) = withContext(Dispatchers.IO) {
        dao.markNotificationRead(id)
    }

    suspend fun markAllNotificationsRead() = withContext(Dispatchers.IO) {
        dao.markAllNotificationsRead()
    }

    suspend fun setThemeMode(mode: ThemeMode) = settings.setThemeMode(mode)

    fun buildStarterFilesForProject(project: Project): List<ProjectFile> {
        val now = System.currentTimeMillis()
        val slug = project.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "app" }
        return listOf(
            ProjectFile(
                id = "file_${UUID.randomUUID().toString().take(8)}",
                projectId = project.id,
                path = "README.md",
                language = "Markdown",
                content = "# ${project.name}\n\n${project.ideaSummary}\n\n- Type: ${project.type.label}\n- Platform: ${project.platform.label}\n- Design Style: ${project.designStyle.label}\n- Stack: ${project.plan.recommendedTech.joinToString(", ")}\n\n> Generated as a local blueprint in AI Builder. Connect backend services for live execution and hosting.",
                lastModifiedMillis = now
            ),
            ProjectFile(
                id = "file_${UUID.randomUUID().toString().take(8)}",
                projectId = project.id,
                path = "docs/architecture.md",
                language = "Markdown",
                content = "# Architecture Blueprint\n\n${project.plan.architectureSummary}\n\n## Database Summary\n${project.plan.databaseSummary}\n\n## Stages\n${project.plan.stages.joinToString("\n") { "${it.order}. ${it.title} — ${it.deliverables}" }}",
                lastModifiedMillis = now
            ),
            ProjectFile(
                id = "file_${UUID.randomUUID().toString().take(8)}",
                projectId = project.id,
                path = if (project.platform == TargetPlatform.ANDROID) "app/src/main/java/${slug}_Screen.kt" else "src/app/${slug}.tsx",
                language = if (project.platform == TargetPlatform.ANDROID) "Kotlin" else "TSX",
                content = if (project.platform == TargetPlatform.ANDROID) {
                    "// ${project.name} — Starter Compose Blueprint\n@Composable\nfun ${slug.replaceFirstChar { it.uppercase() }}Screen() {\n    // TODO: Connect ViewModel & repository\n}\n"
                } else {
                    "// ${project.name} — Starter Page Blueprint\nexport default function ${slug.replaceFirstChar { it.uppercase() }}Page() {\n  return <main><h1>${project.name}</h1></main>;\n}\n"
                },
                lastModifiedMillis = now
            )
        )
    }

    // Mappers
    private fun Project.toEntity() = ProjectEntity(
        id = id,
        name = name,
        ideaSummary = ideaSummary,
        type = type.name,
        platform = platform.name,
        status = status.name,
        designStyle = designStyle.name,
        techPreferencesJson = stringListAdapter.toJson(techPreferences),
        additionalInstructions = additionalInstructions,
        referenceImageUri = referenceImageUri,
        progressPercent = progressPercent,
        isArchived = isArchived,
        updatedAtMillis = updatedAtMillis,
        createdAtMillis = createdAtMillis,
        planJson = planAdapter.toJson(plan),
        moduleCount = moduleCount,
        fileCount = fileCount,
        websiteSeoTitle = websiteSeoTitle,
        websitePrimaryColor = websitePrimaryColor,
        buildStatusLabel = buildStatusLabel,
        testStatusLabel = testStatusLabel
    )

    private fun ProjectEntity.toDomain(): Project {
        val fallbackPlan = SeedData.projects.first().plan
        val parsedPlan = runCatching { planAdapter.fromJson(planJson) }.getOrNull() ?: fallbackPlan
        val parsedTech = runCatching { stringListAdapter.fromJson(techPreferencesJson) }.getOrNull() ?: emptyList()
        return Project(
            id = id,
            name = name,
            ideaSummary = ideaSummary,
            type = runCatching { ProjectType.valueOf(type) }.getOrDefault(ProjectType.SAAS),
            platform = runCatching { TargetPlatform.valueOf(platform) }.getOrDefault(TargetPlatform.WEB),
            status = runCatching { ProjectStatus.valueOf(status) }.getOrDefault(ProjectStatus.PLANNING),
            designStyle = runCatching { DesignConceptStyle.valueOf(designStyle) }.getOrDefault(DesignConceptStyle.MODERN),
            techPreferences = parsedTech,
            additionalInstructions = additionalInstructions,
            referenceImageUri = referenceImageUri,
            progressPercent = progressPercent,
            isArchived = isArchived,
            updatedAtMillis = updatedAtMillis,
            createdAtMillis = createdAtMillis,
            plan = parsedPlan,
            moduleCount = moduleCount,
            fileCount = fileCount,
            websiteSeoTitle = websiteSeoTitle,
            websitePrimaryColor = websitePrimaryColor,
            buildStatusLabel = buildStatusLabel,
            testStatusLabel = testStatusLabel
        )
    }

    private fun ProjectFile.toEntity() = ProjectFileEntity(id, projectId, path, language, content, lastModifiedMillis, versionNumber)
    private fun ProjectFileEntity.toDomain() = ProjectFile(id, projectId, path, language, content, lastModifiedMillis, versionNumber)
    private fun FileVersionEntity.toDomain() = FileVersion(id, fileId, label, content, timestampMillis)
    private fun ProjectMemory.toEntity() = ProjectMemoryEntity(id, projectId, category.name, title, content, updatedAtMillis, sourceLabel)
    private fun ProjectMemoryEntity.toDomain() = ProjectMemory(
        id, projectId,
        runCatching { MemoryCategory.valueOf(category) }.getOrDefault(MemoryCategory.DECISION),
        title, content, updatedAtMillis, sourceLabel
    )
    private fun Conversation.toEntity() = ConversationEntity(id, projectId, title, updatedAtMillis)
    private fun ConversationEntity.toDomain() = Conversation(id, projectId, title, updatedAtMillis)
    private fun ChatMessage.toEntity() = ChatMessageEntity(id, conversationId, isUser, text, timestampMillis, modeBadge)
    private fun ChatMessageEntity.toDomain() = ChatMessage(id, conversationId, isUser, text, timestampMillis, modeBadge)
    private fun AppNotification.toEntity() = NotificationEntity(id, type.name, title, message, timestampMillis, isRead, relatedProjectId)
    private fun NotificationEntity.toDomain() = AppNotification(
        id,
        runCatching { NotificationType.valueOf(type) }.getOrDefault(NotificationType.AI_TASK),
        title, message, timestampMillis, isRead, relatedProjectId
    )
    private fun ActivityEvent.toEntity() = ActivityEntity(id, title, subtitle, timestampMillis, category)
    private fun ActivityEntity.toDomain() = ActivityEvent(id, title, subtitle, timestampMillis, category)
}
