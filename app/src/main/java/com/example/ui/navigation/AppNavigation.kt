package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.BackendRequiredDialog
import com.example.ui.screens.AgentsOrchestratorScreen
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateProjectScreen
import com.example.ui.screens.DeploymentScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProjectBrainScreen
import com.example.ui.screens.ProjectDetailScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.screens.TeamCollaborationScreen
import com.example.ui.screens.TestingRepairScreen
import com.example.ui.screens.WorkspaceScreen
import com.example.ui.theme.AiBuilderTheme
import com.example.ui.viewmodel.MainViewModel

object Routes {
    const val HOME = "home"
    const val PROJECTS = "projects"
    const val CREATE = "create"
    const val ASSISTANT = "assistant"
    const val PROFILE = "profile"

    const val PROJECT_DETAIL = "project/{projectId}"
    const val WORKSPACE = "workspace/{projectId}"
    const val PROJECT_BRAIN = "brain/{projectId}"
    const val AGENTS = "agents?projectId={projectId}"
    const val TESTING = "testing/{projectId}"
    const val DEPLOYMENT = "deployment/{projectId}"
    const val ASSISTANT_PROJECT = "assistant?projectId={projectId}"
    const val SUBSCRIPTION = "subscription"
    const val SETTINGS = "settings"
    const val NOTIFICATIONS = "notifications"
    const val TEAM = "team"
    const val AUTH = "auth"

    fun projectDetail(id: String) = "project/$id"
    fun workspace(id: String) = "workspace/$id"
    fun brain(id: String) = "brain/$id"
    fun agents(id: String? = null) = if (id != null) "agents?projectId=$id" else "agents?projectId="
    fun testing(id: String) = "testing/$id"
    fun deployment(id: String) = "deployment/$id"
    fun assistantForProject(id: String) = "assistant?projectId=$id"
}

private data class TopLevelTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopTabs = listOf(
    TopLevelTab(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    TopLevelTab(Routes.PROJECTS, "Projects", Icons.Rounded.Folder, Icons.Outlined.Folder, "nav_projects"),
    TopLevelTab(Routes.CREATE, "Create", Icons.Rounded.AddCircle, Icons.Outlined.AddCircleOutline, "nav_create"),
    TopLevelTab(Routes.ASSISTANT, "Assistant", Icons.Rounded.SmartToy, Icons.Outlined.SmartToy, "nav_assistant"),
    TopLevelTab(Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
fun AiBuilderApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val currentRoute = currentDest?.route

    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val allFiles by viewModel.allFiles.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    val user by viewModel.userProfile.collectAsStateWithLifecycle()
    val agents by viewModel.agents.collectAsStateWithLifecycle()
    val createDraft by viewModel.createDraft.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val requireApproval by viewModel.requireApprovalBeforePatch.collectAsStateWithLifecycle()
    val telemetryOptIn by viewModel.telemetryOptIn.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val backendNotice by viewModel.backendNotice.collectAsStateWithLifecycle()
    val approvedRepairIds by viewModel.approvedRepairIds.collectAsStateWithLifecycle()

    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val showChrome = currentRoute in TopTabs.map { it.route } || currentRoute == Routes.ASSISTANT_PROJECT

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp && showChrome

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 0.dp
                    ) {
                        TopTabs.forEach { tab ->
                            val selected = currentDest?.hierarchy?.any {
                                it.route == tab.route || (tab.route == Routes.ASSISTANT && it.route == Routes.ASSISTANT_PROJECT)
                            } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        TopTabs.forEach { tab ->
                            val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                user = user,
                                projects = projects,
                                activities = activities,
                                unreadNotificationCount = unreadCount,
                                onBuildNewClick = {
                                    viewModel.resetCreateDraft()
                                    navigateTopTab(Routes.CREATE)
                                },
                                onPromptSubmit = { prompt ->
                                    viewModel.updateDraft { it.copy(idea = prompt, step = 0) }
                                    navigateTopTab(Routes.CREATE)
                                },
                                onCategorySelected = { type ->
                                    viewModel.updateDraft { it.copy(type = type, step = 0) }
                                    navigateTopTab(Routes.CREATE)
                                },
                                onProjectClick = { id -> navController.navigate(Routes.projectDetail(id)) },
                                onTemplateClick = { tpl ->
                                    viewModel.applyTemplate(tpl.defaultPrompt, tpl.type, tpl.platform, tpl.title, tpl.suggestedStack)
                                    navigateTopTab(Routes.CREATE)
                                },
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenProfile = { navigateTopTab(Routes.PROFILE) },
                                onOpenAgents = { navController.navigate(Routes.agents()) },
                                onOpenSubscription = { navController.navigate(Routes.SUBSCRIPTION) },
                                onOpenProjectsTab = { navigateTopTab(Routes.PROJECTS) }
                            )
                        }

                        composable(Routes.PROJECTS) {
                            ProjectsScreen(
                                projects = projects,
                                onCreateClick = {
                                    viewModel.resetCreateDraft()
                                    navigateTopTab(Routes.CREATE)
                                },
                                onProjectClick = { id -> navController.navigate(Routes.projectDetail(id)) },
                                onRename = { p, newName -> viewModel.renameProject(p, newName) },
                                onDuplicate = { p -> viewModel.duplicateProject(p) },
                                onToggleArchive = { p -> viewModel.toggleArchiveProject(p) },
                                onDelete = { id -> viewModel.deleteProject(id) }
                            )
                        }

                        composable(Routes.CREATE) {
                            CreateProjectScreen(
                                draft = createDraft,
                                onUpdateDraft = { transform -> viewModel.updateDraft(transform) },
                                onGeneratePlan = { viewModel.generateLocalPlanDraft() },
                                onConfirmCreate = {
                                    viewModel.finalizeCreateProject { newId ->
                                        navController.navigate(Routes.projectDetail(newId))
                                    }
                                },
                                onResetDraft = { viewModel.resetCreateDraft() }
                            )
                        }

                        composable(Routes.ASSISTANT) {
                            AssistantScreen(
                                projects = projects,
                                conversations = conversations,
                                allMessages = messages,
                                initialProjectId = null,
                                onCreateConversation = { pid, title, onReady ->
                                    viewModel.createConversation(pid, title, onReady)
                                },
                                onSendPrompt = { conv, prompt -> viewModel.sendPrompt(conv, prompt) }
                            )
                        }

                        composable(
                            route = Routes.ASSISTANT_PROJECT,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType; defaultValue = "" })
                        ) { entry ->
                            val pid = entry.arguments?.getString("projectId")?.takeIf { it.isNotBlank() }
                            AssistantScreen(
                                projects = projects,
                                conversations = conversations,
                                allMessages = messages,
                                initialProjectId = pid,
                                onCreateConversation = { projectId, title, onReady ->
                                    viewModel.createConversation(projectId, title, onReady)
                                },
                                onSendPrompt = { conv, prompt -> viewModel.sendPrompt(conv, prompt) }
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                user = user,
                                unreadCount = unreadCount,
                                onOpenSubscription = { navController.navigate(Routes.SUBSCRIPTION) },
                                onOpenTeam = { navController.navigate(Routes.TEAM) },
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                onOpenAgents = { navController.navigate(Routes.agents()) },
                                onOpenAuth = { navController.navigate(Routes.AUTH) },
                                onHelpClick = {
                                    viewModel.showBackendNotice(
                                        "Roadmap & Support",
                                        "Connect backend services (Next.js API, PostgreSQL, Supabase Auth, AI Orchestrator, Cloud Sandboxes) to unlock live builds, agents, billing, and deployments."
                                    )
                                }
                            )
                        }

                        composable(
                            route = Routes.PROJECT_DETAIL,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { entry ->
                            val pid = entry.arguments?.getString("projectId")
                            val project = projects.find { it.id == pid } ?: return@composable
                            ProjectDetailScreen(
                                project = project,
                                onBack = { navController.popBackStack() },
                                onOpenWorkspace = { navController.navigate(Routes.workspace(project.id)) },
                                onOpenBrain = { navController.navigate(Routes.brain(project.id)) },
                                onOpenAgents = { navController.navigate(Routes.agents(project.id)) },
                                onOpenTesting = { navController.navigate(Routes.testing(project.id)) },
                                onOpenDeployment = { navController.navigate(Routes.deployment(project.id)) },
                                onAskAssistant = { navController.navigate(Routes.assistantForProject(project.id)) },
                                onUpdateWebsiteSettings = { seo, color ->
                                    viewModel.updateWebsiteSettings(project, seo, color)
                                },
                                onRequestCloudBuild = { target -> viewModel.requestCloudBuild(project.id, target) }
                            )
                        }

                        composable(
                            route = Routes.WORKSPACE,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { entry ->
                            val pid = entry.arguments?.getString("projectId")
                            val project = projects.find { it.id == pid } ?: return@composable
                            val projectFiles = remember(allFiles, project.id) {
                                allFiles.filter { it.projectId == project.id }
                            }
                            WorkspaceScreen(
                                project = project,
                                files = projectFiles,
                                observeVersions = { fileId -> viewModel.observeVersions(fileId) },
                                onSaveFile = { file, content, label -> viewModel.saveFile(file, content, label) },
                                onCreateFile = { path, lang, content -> viewModel.createFile(project, path, lang, content) },
                                onDeleteFile = { file -> viewModel.deleteFile(file) },
                                onRequestCloudBuild = { target -> viewModel.requestCloudBuild(project.id, target) },
                                onRequestBackendNotice = { feat, svc -> viewModel.showBackendNotice(feat, svc) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = Routes.PROJECT_BRAIN,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { entry ->
                            val pid = entry.arguments?.getString("projectId")
                            val project = projects.find { it.id == pid } ?: return@composable
                            val projectMemories = remember(memories, project.id) {
                                memories.filter { it.projectId == project.id }
                            }
                            ProjectBrainScreen(
                                project = project,
                                memories = projectMemories,
                                onAddMemory = { title, content, cat -> viewModel.addMemory(project.id, cat, title, content) },
                                onDeleteMemory = { memId -> viewModel.deleteMemory(memId) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = Routes.AGENTS,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType; defaultValue = "" })
                        ) { entry ->
                            val pid = entry.arguments?.getString("projectId")?.takeIf { it.isNotBlank() }
                            AgentsOrchestratorScreen(
                                agents = agents,
                                projectId = pid,
                                onBack = { navController.popBackStack() },
                                onRequestExecution = { feat, svc -> viewModel.showBackendNotice(feat, svc) }
                            )
                        }

                        composable(
                            route = Routes.TESTING,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { entry ->
                            val pid = entry.arguments?.getString("projectId")
                            val project = projects.find { it.id == pid } ?: return@composable
                            TestingRepairScreen(
                                project = project,
                                approvedRepairIds = approvedRepairIds,
                                onApproveRepair = { id -> viewModel.approveRepairProposal(id) },
                                onRequestTestRun = { viewModel.requestTestRun(project.id) },
                                onRequestVerifyRepair = { caseId -> viewModel.requestRepairVerification(project.id, caseId) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = Routes.DEPLOYMENT,
                            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                        ) { entry ->
                            val pid = entry.arguments?.getString("projectId")
                            val project = projects.find { it.id == pid } ?: return@composable
                            val projectFiles = remember(allFiles, project.id) {
                                allFiles.filter { it.projectId == project.id }
                            }
                            DeploymentScreen(
                                project = project,
                                files = projectFiles,
                                formatExportBundle = { p, f -> viewModel.formatExportBundle(p, f) },
                                onRequestDeploy = { provider -> viewModel.requestDeploy(project.id, provider) },
                                onRequestDomain = { domain -> viewModel.requestDomainConnect(project.id, domain) },
                                onExportedFeedback = { msg -> viewModel.postMessage(msg) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.SUBSCRIPTION) {
                            SubscriptionScreen(
                                user = user,
                                onSelectPlan = { tier -> viewModel.requestSubscriptionCheckout(tier) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                themeMode = themeMode,
                                notificationsEnabled = notificationsEnabled,
                                requireApproval = requireApproval,
                                telemetryOptIn = telemetryOptIn,
                                onThemeModeChange = { viewModel.setThemeMode(it) },
                                onNotificationsToggle = { viewModel.setNotificationsEnabled(it) },
                                onRequireApprovalToggle = { viewModel.setRequireApprovalBeforePatch(it) },
                                onTelemetryToggle = { viewModel.setTelemetryOptIn(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notifications = notifications,
                                onMarkRead = { id -> viewModel.markNotificationRead(id) },
                                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                                onOpenProject = { id -> navController.navigate(Routes.projectDetail(id)) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.TEAM) {
                            TeamCollaborationScreen(
                                onInviteMember = { feat, svc -> viewModel.showBackendNotice(feat, svc) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.AUTH) {
                            AuthScreen(
                                onSubmitAuth = { email, pwd, isSignUp, name ->
                                    viewModel.requestAuthAction(email, pwd, isSignUp, name)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    backendNotice?.let { notice ->
        BackendRequiredDialog(
            featureName = notice.featureName,
            requiredBackend = notice.requiredService,
            onDismiss = { viewModel.dismissBackendNotice() }
        )
    }
}
