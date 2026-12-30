package com.example.model

enum class ProjectType(val label: String, val shortLabel: String, val description: String) {
    WEBSITE("Website", "Web", "Landing pages, ecommerce, corporate & booking sites"),
    ANDROID_APP("Android App", "Android", "Native Kotlin & Jetpack Compose mobile apps"),
    IOS_APP("iOS App", "iOS", "SwiftUI mobile application blueprints"),
    SAAS("SaaS Platform", "SaaS", "Multi-tenant dashboards, auth, billing & analytics"),
    BUSINESS_SOFTWARE("Business Software", "Business", "CRM, ERP, clinic, inventory & internal tools"),
    CUSTOM("Custom Software", "Custom", "Tailored APIs, workflows & enterprise platforms")
}

enum class TargetPlatform(val label: String) {
    WEB("Web"),
    ANDROID("Android"),
    IOS("iOS"),
    CROSS_PLATFORM("Cross-platform")
}

enum class ProjectStatus(val label: String) {
    PLANNING("Planning"),
    GENERATING("Generating"),
    IN_DEVELOPMENT("In Development"),
    TESTING("Testing"),
    READY("Ready"),
    DEPLOYED("Deployed"),
    FAILED("Failed")
}

enum class DesignConceptStyle(val label: String, val tagline: String) {
    MINIMAL("Minimal", "Airy whitespace, hairline borders, sharp focus"),
    MODERN("Modern", "Balanced contrast, soft elevations, clean rhythm"),
    CORPORATE("Corporate", "Trust-forward slate palette, structured grids"),
    FUTURISTIC("Futuristic", "Deep obsidian glass, electric blue & cyan depth"),
    CREATIVE("Creative", "Expressive editorial typography & bold accents"),
    ENTERPRISE("Enterprise", "High-density workflows, role-aware layouts")
}

enum class AgentRole(val title: String, val responsibility: String) {
    PLANNER("Planner Agent", "Translates product ideas into structured milestones, scopes, and requirement specs."),
    ARCHITECT("Architect Agent", "Designs system topology, module boundaries, API contracts, and resilience patterns."),
    UI_UX_DESIGNER("UI/UX Designer Agent", "Defines design tokens, screen hierarchy, adaptive layouts, and accessibility rules."),
    FRONTEND_DEVELOPER("Frontend Developer Agent", "Scaffolds responsive screens, state bindings, forms, and reusable UI components."),
    BACKEND_DEVELOPER("Backend Developer Agent", "Architects REST/GraphQL endpoints, auth middleware, workers, and integrations."),
    DATABASE("Database Agent", "Models relational schemas, indexes, migrations, backups, and access policies."),
    TESTING("Testing Agent", "Generates unit, integration, UI, accessibility, and regression test suites."),
    SECURITY("Security Agent", "Audits secrets handling, RBAC, prompt-injection guards, and dependency CVEs."),
    DEBUGGING("Debugging Agent", "Isolates build/runtime errors, proposes minimal patches, and tracks verification."),
    DEPLOYMENT("Deployment Agent", "Prepares CI/CD pipelines, env manifests, custom domains, and rollback configs.")
}

enum class AgentConnectionState(val label: String) {
    INTERFACE_READY("Interface Ready · Offline"),
    AWAITING_BACKEND("Awaiting Backend"),
    BLOCKED_SANDBOX("Requires Cloud Sandbox")
}

enum class MemoryCategory(val label: String, val shortLabel: String) {
    ORIGINAL_IDEA("Original Idea", "Idea"),
    REQUIREMENT("Requirement", "Req"),
    FEATURE("Feature", "Feature"),
    DECISION("Architecture Decision", "Decision"),
    TECH_STACK("Tech Stack", "Stack"),
    DATABASE("Database Schema", "DB"),
    DESIGN_SYSTEM("Design System", "Design"),
    BUG("Known Bug", "Bug"),
    PENDING_TASK("Pending Task", "Task"),
    HISTORY("Development History", "History")
}

enum class SubscriptionTier(val label: String, val monthlyPlaceholderPrice: String) {
    FREE("Free", "₹0"),
    PRO("Pro", "₹999/mo"),
    BUSINESS("Business", "₹2,999/mo"),
    ENTERPRISE("Enterprise", "Custom")
}

enum class NotificationType(val label: String) {
    GENERATION("Generation"),
    BUILD("Build"),
    AI_TASK("AI Task"),
    TESTING("Testing"),
    DEPLOYMENT("Deployment"),
    USAGE("Usage"),
    SUBSCRIPTION("Subscription")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System Default"),
    DARK("Dark Navy"),
    LIGHT("Crisp Light")
}

enum class ProjectSortOption(val label: String) {
    RECENT("Recently Updated"),
    NAME("Name A–Z"),
    PROGRESS("Progress")
}

enum class TestCategory(val label: String) {
    UNIT("Unit Tests"),
    INTEGRATION("Integration"),
    UI("UI Tests"),
    DEPENDENCIES("Dependencies"),
    PERFORMANCE("Performance"),
    ACCESSIBILITY("Accessibility"),
    SECURITY("Security Analysis")
}

enum class SelfRepairStepStatus {
    COMPLETED_LOCAL,
    AWAITING_APPROVAL,
    REQUIRES_SANDBOX,
    PENDING
}
