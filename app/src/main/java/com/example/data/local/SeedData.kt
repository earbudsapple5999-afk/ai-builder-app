package com.example.data.local

import com.example.model.ActivityEvent
import com.example.model.AgentRole
import com.example.model.AgentTask
import com.example.model.AppNotification
import com.example.model.BuildRecord
import com.example.model.ChatMessage
import com.example.model.Conversation
import com.example.model.CostEstimate
import com.example.model.DeploymentRecord
import com.example.model.DesignConceptStyle
import com.example.model.DevelopmentStage
import com.example.model.MemoryCategory
import com.example.model.NotificationType
import com.example.model.Project
import com.example.model.ProjectFile
import com.example.model.ProjectMemory
import com.example.model.ProjectPlan
import com.example.model.ProjectRequirement
import com.example.model.ProjectStatus
import com.example.model.ProjectTemplate
import com.example.model.ProjectType
import com.example.model.SelfRepairCase
import com.example.model.SelfRepairStep
import com.example.model.SelfRepairStepStatus
import com.example.model.SubscriptionPlan
import com.example.model.SubscriptionTier
import com.example.model.TargetPlatform
import com.example.model.TeamMember
import com.example.model.TeamWorkspace
import com.example.model.TestCategory
import com.example.model.TestIssue
import com.example.model.TestReport
import com.example.model.UsageRecord
import com.example.model.UserProfile

object SeedData {
    private val now = System.currentTimeMillis()
    private const val HOUR = 3_600_000L
    private const val DAY = 86_400_000L

    val defaultUser = UserProfile(
        id = "user_local_founder",
        name = "Aarav Mehta",
        email = "aarav@aibuilder.studio",
        roleTitle = "Principal Architect",
        workspaceName = "AI Builder Core Workspace",
        tier = SubscriptionTier.PRO,
        aiCreditsUsed = 1_420,
        aiCreditsLimit = 5_000,
        isSignedInLocally = true
    )

    val templates = listOf(
        ProjectTemplate(
            id = "tpl_clinic",
            title = "Clinic Management System",
            type = ProjectType.BUSINESS_SOFTWARE,
            platform = TargetPlatform.CROSS_PLATFORM,
            defaultPrompt = "Build a complete clinic management system with patient management, appointments, billing, staff management and analytics.",
            summary = "Patient records, scheduling, invoicing, RBAC staff roles & KPI reporting.",
            suggestedStack = listOf("Next.js", "PostgreSQL", "Supabase Auth", "Android Companion")
        ),
        ProjectTemplate(
            id = "tpl_ecommerce",
            title = "Headless Ecommerce Store",
            type = ProjectType.WEBSITE,
            platform = TargetPlatform.WEB,
            defaultPrompt = "Build a modern ecommerce storefront with product variants, cart drawer, checkout workflow, SEO metadata, and admin inventory dashboard.",
            summary = "Conversion-focused catalog, cart, order workflows & SEO.",
            suggestedStack = listOf("Next.js", "TypeScript", "Tailwind CSS", "Stripe-Ready API")
        ),
        ProjectTemplate(
            id = "tpl_saas",
            title = "B2B SaaS Analytics Suite",
            type = ProjectType.SAAS,
            platform = TargetPlatform.WEB,
            defaultPrompt = "Design a multi-tenant SaaS analytics dashboard with workspace switching, team invitations, usage metering, and subscription plans.",
            summary = "Workspaces, RBAC permissions, telemetry & billing hooks.",
            suggestedStack = listOf("Next.js", "PostgreSQL", "Redis", "Background Workers")
        ),
        ProjectTemplate(
            id = "tpl_mobile",
            title = "Field Operations Android App",
            type = ProjectType.ANDROID_APP,
            platform = TargetPlatform.ANDROID,
            defaultPrompt = "Create a native Kotlin Jetpack Compose Android app for field engineers with offline task queues, photo attachments, and status sync.",
            summary = "Offline-first Kotlin/Compose screens with clean sync layer.",
            suggestedStack = listOf("Kotlin", "Jetpack Compose", "Room", "Retrofit")
        )
    )

    val subscriptionPlans = listOf(
        SubscriptionPlan(
            tier = SubscriptionTier.FREE,
            headline = "Explore AI Builder blueprints",
            aiCreditsMonthly = "250 placeholder credits / mo",
            projectLimit = "Up to 2 local projects",
            highlights = listOf(
                "Basic project planning draft",
                "Local file explorer & preview",
                "Community architecture templates",
                "Standard export options"
            )
        ),
        SubscriptionPlan(
            tier = SubscriptionTier.PRO,
            headline = "For solo founders & engineers",
            aiCreditsMonthly = "5,000 placeholder credits / mo",
            projectLimit = "Up to 15 projects",
            highlights = listOf(
                "Full development workspace & history",
                "Persistent Project Brain memory",
                "AI self-repair workflow (when backend connected)",
                "Design concept generator & cost estimator",
                "Priority queue for future cloud builds"
            ),
            isRecommended = true
        ),
        SubscriptionPlan(
            tier = SubscriptionTier.BUSINESS,
            headline = "For product & agency teams",
            aiCreditsMonthly = "20,000 placeholder credits / mo",
            projectLimit = "Unlimited projects",
            highlights = listOf(
                "Team workspaces & invitations",
                "Role-based access permissions",
                "CRM/ERP workflow modules",
                "GitHub & external hosting integrations",
                "Shared audit logs & activity feeds"
            )
        ),
        SubscriptionPlan(
            tier = SubscriptionTier.ENTERPRISE,
            headline = "Tailored security & scale",
            aiCreditsMonthly = "Custom quota",
            projectLimit = "Unlimited workspaces",
            highlights = listOf(
                "Isolated cloud build sandboxes",
                "SSO / SAML & enterprise security reviews",
                "Custom LLM provider routing",
                "Dedicated SLA & architecture support"
            )
        )
    )

    val usageHistory = listOf(
        UsageRecord("u1", "Plan Draft · ClinicFlow HMS", "180 credits (sample)", now - 3 * HOUR, "Planning"),
        UsageRecord("u2", "Project Brain Seed · PulseCRM", "120 credits (sample)", now - 1 * DAY, "Memory"),
        UsageRecord("u3", "UI Scaffold Spec · NovaCart", "340 credits (sample)", now - 2 * DAY, "Design"),
        UsageRecord("u4", "Security Checklist · FinTrack", "210 credits (sample)", now - 4 * DAY, "Quality")
    )

    val teamWorkspace = TeamWorkspace(
        id = "team_core",
        name = "AI Builder Product Studio",
        sharedProjectCount = 4,
        members = listOf(
            TeamMember("m1", "Aarav Mehta", "aarav@aibuilder.studio", "Owner · Architect", "Local Active"),
            TeamMember("m2", "Priya Nair", "priya@aibuilder.studio", "Lead UI/UX", "Invite Ready (Backend Req.)"),
            TeamMember("m3", "Daniel Kim", "daniel@aibuilder.studio", "Backend Engineer", "Invite Ready (Backend Req.)"),
            TeamMember("m4", "Maya Lin", "maya@aibuilder.studio", "QA & Security", "Pending Setup")
        )
    )

    val projects: List<Project> = listOf(
        Project(
            id = "proj_clinicflow",
            name = "ClinicFlow HMS",
            ideaSummary = "Complete clinic management system with patient records, appointments, billing, staff management, and operational analytics.",
            type = ProjectType.BUSINESS_SOFTWARE,
            platform = TargetPlatform.CROSS_PLATFORM,
            status = ProjectStatus.IN_DEVELOPMENT,
            designStyle = DesignConceptStyle.ENTERPRISE,
            techPreferences = listOf("Next.js", "PostgreSQL", "Supabase Auth", "Kotlin Companion"),
            additionalInstructions = "Include HIPAA-conscious access logging and separate receptionist/doctor views.",
            progressPercent = 68,
            updatedAtMillis = now - 2 * HOUR,
            createdAtMillis = now - 12 * DAY,
            moduleCount = 7,
            fileCount = 4,
            websiteSeoTitle = "ClinicFlow HMS — Modern Healthcare Ops",
            websitePrimaryColor = "#3B82F6",
            buildStatusLabel = "Blueprint Ready · No Cloud Runner",
            testStatusLabel = "Static Checks Listed · Sandbox Offline",
            plan = ProjectPlan(
                overview = "Enterprise-grade clinic operations platform unifying EHR summaries, appointment slots, invoicing, staff rosters, and utilization analytics with strict RBAC.",
                requirements = listOf(
                    ProjectRequirement("r1", "Patient Lifecycle", "Intake, medical history timeline, consent flags, and visit summaries.", "Critical", true),
                    ProjectRequirement("r2", "Appointment Engine", "Doctor schedules, conflict prevention, reminders, and walk-in queue.", "Critical", true),
                    ProjectRequirement("r3", "Billing & Claims", "Itemized invoices, payment status tracking, and exportable statements.", "High", true),
                    ProjectRequirement("r4", "Staff & RBAC", "Doctor, Nurse, Reception, and Admin permission scopes.", "High", true)
                ),
                features = listOf("Patient management CRM", "Multi-doctor calendar", "Billing & receipts", "Staff shift management", "Executive analytics dashboard", "Audit trail & notifications"),
                recommendedTech = listOf("Next.js API", "PostgreSQL", "Supabase Auth", "Background Workers"),
                architectureSummary = "Multi-tenant modular monolith with strict RBAC middleware, immutable billing ledger, and encrypted PII columns on the backend.",
                databaseSummary = "Tables: clinics, users, roles, patients, appointments, invoices, invoice_items, staff_shifts, audit_logs.",
                stages = listOf(
                    DevelopmentStage("s1", 1, "Architecture & Data Model", "ER schema, role matrix, security threat model", 3, true),
                    DevelopmentStage("s2", 2, "Core Admin & Auth", "Workspace isolation, invitations, audit logs", 4, true),
                    DevelopmentStage("s3", 3, "Patients & Appointments", "Intake workflows, conflict-safe scheduler", 6, true),
                    DevelopmentStage("s4", 4, "Billing & Analytics", "Invoice engine, KPI charts, CSV exports", 5, false),
                    DevelopmentStage("s5", 5, "QA, Compliance & Deploy", "Automated tests, penetration checks, hosting setup", 4, false)
                ),
                complexityLabel = "High",
                costEstimate = CostEstimate(55, 35, 30, 15, 25, 15),
                userApproved = true
            )
        ),
        Project(
            id = "proj_novacart",
            name = "NovaCart Storefront",
            ideaSummary = "High-conversion ecommerce website with editorial product pages, smart search, responsive cart drawer, SEO schema, and inventory admin.",
            type = ProjectType.WEBSITE,
            platform = TargetPlatform.WEB,
            status = ProjectStatus.TESTING,
            designStyle = DesignConceptStyle.MINIMAL,
            techPreferences = listOf("Next.js", "TypeScript", "Tailwind CSS", "PostgreSQL"),
            additionalInstructions = "Keep navigation bar compact and optimize Core Web Vitals.",
            progressPercent = 84,
            updatedAtMillis = now - 5 * HOUR,
            createdAtMillis = now - 18 * DAY,
            moduleCount = 5,
            fileCount = 3,
            websiteSeoTitle = "NovaCart — Curated Tech Essentials",
            websitePrimaryColor = "#7C5CFF",
            buildStatusLabel = "Local Files Ready · Preview Mocked",
            testStatusLabel = "Awaiting Live Lighthouse / CI Run",
            plan = ProjectPlan(
                overview = "Responsive ecommerce storefront combining fast SSR product pages, variant inventory, SEO structured data, and a clean admin console.",
                requirements = listOf(
                    ProjectRequirement("nr1", "Catalog & Variants", "Filterable collection grid with SKU-level stock checks.", "Critical", true),
                    ProjectRequirement("nr2", "SEO & Performance", "OpenGraph metadata, sitemap, lazy images.", "High", true)
                ),
                features = listOf("Multi-page storefront", "Responsive navigation", "Reusable product cards", "Cart & checkout scaffold", "SEO control panel", "Source code export"),
                recommendedTech = listOf("Next.js", "TypeScript", "Tailwind CSS", "PostgreSQL"),
                architectureSummary = "Edge-cached storefront routes backed by headless catalog & order API endpoints.",
                databaseSummary = "Tables: products, variants, categories, carts, orders, seo_metadata.",
                stages = listOf(
                    DevelopmentStage("ns1", 1, "Brand & Layout System", "Minimal grid, tokens, typography", 2, true),
                    DevelopmentStage("ns2", 2, "Catalog & Cart", "Dynamic filters, variant picker", 4, true),
                    DevelopmentStage("ns3", 3, "Checkout & SEO", "Webhook-ready payment stub, metadata", 3, false)
                ),
                complexityLabel = "Medium",
                costEstimate = CostEstimate(18, 15, 20, 12, 10, 10),
                userApproved = true
            )
        ),
        Project(
            id = "proj_pulsecrm",
            name = "PulseCRM SaaS",
            ideaSummary = "Multi-tenant B2B CRM and revenue pipeline platform with team roles, lead automation workflows, deal boards, and forecasting.",
            type = ProjectType.SAAS,
            platform = TargetPlatform.WEB,
            status = ProjectStatus.PLANNING,
            designStyle = DesignConceptStyle.FUTURISTIC,
            techPreferences = listOf("Next.js", "PostgreSQL", "Redis", "TypeScript"),
            additionalInstructions = "Prioritize keyboard shortcuts and executive sales dashboard.",
            progressPercent = 28,
            updatedAtMillis = now - 1 * DAY,
            createdAtMillis = now - 6 * DAY,
            moduleCount = 6,
            fileCount = 2,
            websiteSeoTitle = "PulseCRM — Revenue Intelligence",
            websitePrimaryColor = "#22D3EE",
            plan = ProjectPlan(
                overview = "Modern B2B CRM SaaS designed for fast-moving sales teams with tenant isolation, workflow automation, and executive forecasting.",
                requirements = listOf(
                    ProjectRequirement("pr1", "Workspace Isolation", "Row-level tenant separation across accounts and deals.", "Critical", true),
                    ProjectRequirement("pr2", "Pipeline Workflows", "Stage transitions, activity timelines, webhook hooks.", "High", true)
                ),
                features = listOf("Kanban deal pipeline", "Contact & account records", "Role permissions", "Reporting dashboards", "API webhooks"),
                recommendedTech = listOf("Next.js", "PostgreSQL", "Redis Queue", "OAuth2"),
                architectureSummary = "Event-driven SaaS backend with tenant-scoped authorization layer and analytics materialized views.",
                databaseSummary = "Tables: tenants, memberships, contacts, deals, activities, workflow_rules.",
                stages = listOf(
                    DevelopmentStage("ps1", 1, "Scope & Tenant Model", "Data isolation & billing boundaries", 3, true),
                    DevelopmentStage("ps2", 2, "Pipeline Core", "Accounts, contacts, deal stages", 5, false),
                    DevelopmentStage("ps3", 3, "Automation & Forecasts", "Rules engine & reporting", 5, false)
                ),
                complexityLabel = "High",
                costEstimate = CostEstimate(48, 30, 28, 10, 22, 12),
                userApproved = false
            )
        ),
        Project(
            id = "proj_fintrack",
            name = "FieldOps Mobile",
            ideaSummary = "Native Kotlin & Jetpack Compose Android application for field service technicians with task checklists, offline cache, and diagnostics.",
            type = ProjectType.ANDROID_APP,
            platform = TargetPlatform.ANDROID,
            status = ProjectStatus.READY,
            designStyle = DesignConceptStyle.MODERN,
            techPreferences = listOf("Kotlin", "Jetpack Compose", "Room", "Retrofit"),
            additionalInstructions = "Ensure large touch targets for outdoor tablet/phone usage.",
            progressPercent = 92,
            updatedAtMillis = now - 2 * DAY,
            createdAtMillis = now - 24 * DAY,
            moduleCount = 4,
            fileCount = 3,
            buildStatusLabel = "Compose Scaffold Complete (Local)",
            testStatusLabel = "Awaiting CI Instrumented Check",
            plan = ProjectPlan(
                overview = "Offline-capable Android field operations app built around Jetpack Compose, Room local queues, and resilient API sync contracts.",
                requirements = listOf(
                    ProjectRequirement("fr1", "Offline Queue", "Store updates locally and sync when connectivity resumes.", "Critical", true),
                    ProjectRequirement("fr2", "Accessible Touch Targets", "48dp+ controls suited for gloved field work.", "High", true)
                ),
                features = listOf("Work order inbox", "Photo attachment via Photo Picker", "Sync status indicator", "API contract layer"),
                recommendedTech = listOf("Kotlin", "Jetpack Compose", "Room", "WorkManager"),
                architectureSummary = "Single-activity MVVM architecture with offline-first Room cache and Retrofit sync engine.",
                databaseSummary = "Local Room tables: work_orders, checklists, pending_uploads, sync_meta.",
                stages = listOf(
                    DevelopmentStage("fs1", 1, "UI Screens & Navigation", "Compose screens & adaptive layouts", 3, true),
                    DevelopmentStage("fs2", 2, "Local Room Persistence", "DAOs, entities, conflict strategy", 3, true),
                    DevelopmentStage("fs3", 3, "Backend Sync & Release", "Auth, signing, Play checklist", 2, false)
                ),
                complexityLabel = "Medium",
                costEstimate = CostEstimate(15, 18, 12, 16, 8, 8),
                userApproved = true
            )
        )
    )

    val projectFiles: List<ProjectFile> = listOf(
        ProjectFile(
            id = "file_cf_schema",
            projectId = "proj_clinicflow",
            path = "database/schema.sql",
            language = "SQL",
            content = """
                -- ClinicFlow HMS — Draft Relational Schema
                -- Local blueprint only (execute on PostgreSQL backend)

                CREATE TABLE patients (
                    id UUID PRIMARY KEY,
                    tenant_id UUID NOT NULL,
                    full_name TEXT NOT NULL,
                    phone TEXT,
                    consent_verified BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMPTZ DEFAULT NOW()
                );

                CREATE TABLE appointments (
                    id UUID PRIMARY KEY,
                    tenant_id UUID NOT NULL,
                    patient_id UUID REFERENCES patients(id),
                    doctor_id UUID NOT NULL,
                    starts_at TIMESTAMPTZ NOT NULL,
                    status TEXT CHECK (status IN ('SCHEDULED','CHECKED_IN','COMPLETED','CANCELLED'))
                );
            """.trimIndent(),
            lastModifiedMillis = now - 2 * HOUR,
            versionNumber = 2
        ),
        ProjectFile(
            id = "file_cf_api",
            projectId = "proj_clinicflow",
            path = "server/appointments/controller.ts",
            language = "TypeScript",
            content = """
                // Role-aware Appointment Controller (Integration Blueprint)
                export interface CreateAppointmentInput {
                  patientId: string;
                  doctorId: string;
                  startsAtIso: string;
                  notes?: string;
                }

                export async function scheduleAppointment(
                  tenantId: string,
                  actorRole: 'ADMIN' | 'DOCTOR' | 'RECEPTION',
                  input: CreateAppointmentInput
                ) {
                  if (!tenantId) throw new Error('Missing tenant context');
                  // TODO: Validate slot conflict inside DB transaction on backend
                  return { status: 'DRAFT_BLUEPRINT', actorRole, input };
                }
            """.trimIndent(),
            lastModifiedMillis = now - 4 * HOUR,
            versionNumber = 1
        ),
        ProjectFile(
            id = "file_cf_ui",
            projectId = "proj_clinicflow",
            path = "web/src/app/dashboard/page.tsx",
            language = "TSX",
            content = """
                // ClinicFlow Executive Overview Page Blueprint
                export default function ClinicDashboard() {
                  const kpis = [
                    { label: 'Scheduled Today', value: '42' },
                    { label: 'Pending Invoices', value: '11' },
                    { label: 'On-Duty Staff', value: '18' },
                  ];
                  return (
                    <main className="p-6 space-y-6">
                      <h1 className="text-2xl font-semibold">Clinic Operations</h1>
                      {/* Connect live API repository when backend is provisioned */}
                    </main>
                  );
                }
            """.trimIndent(),
            lastModifiedMillis = now - 6 * HOUR,
            versionNumber = 1
        ),
        ProjectFile(
            id = "file_cf_sec",
            projectId = "proj_clinicflow",
            path = "security/rbac_policy.yaml",
            language = "YAML",
            content = """
                # ClinicFlow RBAC Baseline Policy
                version: 1
                roles:
                  ADMIN: [patients:read, patients:write, billing:write, audit:read]
                  DOCTOR: [patients:read, patients:notes, appointments:update]
                  RECEPTION: [patients:intake, appointments:create, billing:draft]
                rules:
                  require_tenant_isolation: true
                  encrypt_pii_at_rest: true
                  audit_sensitive_exports: true
            """.trimIndent(),
            lastModifiedMillis = now - 8 * HOUR,
            versionNumber = 1
        ),
        ProjectFile(
            id = "file_nc_hero",
            projectId = "proj_novacart",
            path = "web/components/HeroSection.tsx",
            language = "TSX",
            content = """
                // NovaCart Minimalist Hero Component
                export function HeroSection({ title, cta }: { title: string; cta: string }) {
                  return (
                    <section className="py-20 border-b border-slate-200">
                      <h1 className="text-5xl tracking-tight font-semibold">{title}</h1>
                      <button className="mt-6 px-5 py-2.5 rounded-lg bg-violet-600 text-white">
                        {cta}
                      </button>
                    </section>
                  );
                }
            """.trimIndent(),
            lastModifiedMillis = now - 5 * HOUR,
            versionNumber = 1
        ),
        ProjectFile(
            id = "file_nc_seo",
            projectId = "proj_novacart",
            path = "web/config/seo.json",
            language = "JSON",
            content = """
                {
                  "title": "NovaCart — Curated Tech Essentials",
                  "description": "Minimalist responsive ecommerce storefront blueprint.",
                  "openGraph": { "type": "website", "locale": "en_US" },
                  "sitemapEnabled": true
                }
            """.trimIndent(),
            lastModifiedMillis = now - 9 * HOUR,
            versionNumber = 1
        ),
        ProjectFile(
            id = "file_nc_cart",
            projectId = "proj_novacart",
            path = "web/hooks/useCart.ts",
            language = "TypeScript",
            content = """
                // Client cart state blueprint (syncs to backend checkout API)
                export type CartItem = { sku: string; qty: number; unitCents: number };
                export function cartSubtotal(items: CartItem[]): number {
                  return items.reduce((sum, item) => sum + item.qty * item.unitCents, 0);
                }
            """.trimIndent(),
            lastModifiedMillis = now - 11 * HOUR,
            versionNumber = 1
        ),
        ProjectFile(
            id = "file_pc_arch",
            projectId = "proj_pulsecrm",
            path = "docs/architecture.md",
            language = "Markdown",
            content = """
                # PulseCRM Multi-Tenant Architecture
                - Strict tenant_id scoping on every query & event
                - Pipeline stage engine with webhook retry queue
                - Billing tier enforcement server-side only
            """.trimIndent(),
            lastModifiedMillis = now - 1 * DAY,
            versionNumber = 1
        ),
        ProjectFile(
            id = "file_pc_db",
            projectId = "proj_pulsecrm",
            path = "database/deals.sql",
            language = "SQL",
            content = """
                CREATE TABLE deals (
                    id UUID PRIMARY KEY,
                    tenant_id UUID NOT NULL,
                    title TEXT NOT NULL,
                    stage TEXT NOT NULL,
                    value_cents BIGINT DEFAULT 0
                );
            """.trimIndent(),
            lastModifiedMillis = now - 1 * DAY,
            versionNumber = 1
        ),
        ProjectFile(
            id = "file_ft_screen",
            projectId = "proj_fintrack",
            path = "app/src/main/java/WorkOrderScreen.kt",
            language = "Kotlin",
            content = """
                // FieldOps Work Order Compose Blueprint
                @Composable
                fun WorkOrderSummaryCard(title: String, status: String) {
                    Card {
                        Column(Modifier.padding(16.dp)) {
                            Text(text = title, style = MaterialTheme.typography.titleMedium)
                            Text(text = status, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            """.trimIndent(),
            lastModifiedMillis = now - 2 * DAY,
            versionNumber = 1
        ),
        ProjectFile(
            id = "file_ft_repo",
            projectId = "proj_fintrack",
            path = "app/src/main/java/SyncRepository.kt",
            language = "Kotlin",
            content = """
                // Offline-first synchronization contract
                interface SyncRepository {
                    suspend fun enqueueWorkOrderUpdate(id: String, payloadJson: String)
                    suspend fun flushPendingQueue(): Int
                }
            """.trimIndent(),
            lastModifiedMillis = now - 2 * DAY,
            versionNumber = 1
        ),
        ProjectFile(
            id = "file_ft_manifest",
            projectId = "proj_fintrack",
            path = "config/release_checklist.md",
            language = "Markdown",
            content = """
                # FieldOps Release Checklist
                - Configure backend OAuth token refresh
                - Enable R8 shrinking & verify crash reporting
                - Verify Photo Picker zero-permission media flow
            """.trimIndent(),
            lastModifiedMillis = now - 3 * DAY,
            versionNumber = 1
        )
    )

    val projectMemories: List<ProjectMemory> = listOf(
        ProjectMemory("mem1", "proj_clinicflow", MemoryCategory.ORIGINAL_IDEA, "Initial Vision", "Build a complete clinic management system with patient management, appointments, billing, staff management, and analytics.", now - 12 * DAY, "User Prompt"),
        ProjectMemory("mem2", "proj_clinicflow", MemoryCategory.DECISION, "Multi-Tenant Data Isolation", "Enforce tenant_id foreign keys and PostgreSQL Row-Level Security policies on every clinical table.", now - 10 * DAY, "Architect Blueprint"),
        ProjectMemory("mem3", "proj_clinicflow", MemoryCategory.TECH_STACK, "Primary Stack", "Next.js API + PostgreSQL + Supabase Auth for web dashboard; native Kotlin/Compose companion app.", now - 9 * DAY, "Planner Draft"),
        ProjectMemory("mem4", "proj_clinicflow", MemoryCategory.DATABASE, "Billing Ledger Design", "Store immutable invoice line items with server-calculated totals to preserve audit trails.", now - 6 * DAY, "Database Blueprint"),
        ProjectMemory("mem5", "proj_clinicflow", MemoryCategory.BUG, "Double-Booking Guard Pending", "Appointment creation controller needs serializable DB transaction check once backend is connected.", now - 2 * HOUR, "Static Review"),
        ProjectMemory("mem6", "proj_clinicflow", MemoryCategory.PENDING_TASK, "Wire PDF Invoice Export", "Add backend worker endpoint to render signed GST-compliant clinic receipts.", now - 5 * HOUR, "Backlog"),
        ProjectMemory("mem7", "proj_novacart", MemoryCategory.DESIGN_SYSTEM, "Minimal Palette & Navbar", "Use compact sticky navigation bar, hairline borders, and electric violet primary actions.", now - 4 * HOUR, "User Preference"),
        ProjectMemory("mem8", "proj_novacart", MemoryCategory.REQUIREMENT, "SEO Readiness", "Auto-generate OpenGraph tags and JSON-LD product schema on catalog pages.", now - 2 * DAY, "User Prompt"),
        ProjectMemory("mem9", "proj_pulsecrm", MemoryCategory.DECISION, "Event-Driven Pipeline", "Emit domain events on deal stage changes so future automation workers stay decoupled.", now - 1 * DAY, "Architect Blueprint"),
        ProjectMemory("mem10", "proj_fintrack", MemoryCategory.DESIGN_SYSTEM, "Outdoor Readability", "Minimum 48dp touch targets and high-contrast status pills across all work order actions.", now - 2 * DAY, "UI/UX Rule")
    )

    val conversations: List<Conversation> = listOf(
        Conversation("conv_clinic", "proj_clinicflow", "ClinicFlow Architecture & RBAC", now - 2 * HOUR),
        Conversation("conv_general", null, "Platform Architecture Q&A", now - 1 * DAY)
    )

    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "msg1",
            conversationId = "conv_clinic",
            isUser = true,
            text = "How should we separate Reception and Doctor permissions in ClinicFlow HMS?",
            timestampMillis = now - 3 * HOUR
        ),
        ChatMessage(
            id = "msg2",
            conversationId = "conv_clinic",
            isUser = false,
            text = "[Local Prototype Sample] Recommended RBAC split stored in security/rbac_policy.yaml:\n• RECEPTION: patient intake, scheduling, draft invoices\n• DOCTOR: assigned patients, clinical notes, appointment completion\n• ADMIN: staff roster, billing overrides, audit log inspection\n\nLive AI reasoning requires connecting the AI Builder backend orchestrator.",
            timestampMillis = now - 2 * HOUR - 50 * 60_000L,
            modeBadge = "Sample · Offline"
        ),
        ChatMessage(
            id = "msg3",
            conversationId = "conv_general",
            isUser = true,
            text = "What backend stack should we connect first?",
            timestampMillis = now - 1 * DAY
        ),
        ChatMessage(
            id = "msg4",
            conversationId = "conv_general",
            isUser = false,
            text = "[Local Prototype Sample] Recommended phased backend rollout:\n1. PostgreSQL + Supabase Auth for tenant isolation & Project Brain persistence\n2. Dedicated AI Orchestrator API for multi-agent routing (keeping API keys server-side)\n3. Isolated sandbox runners for automated builds, tests, and verified self-repair\n4. GitHub & hosting API gateways for real deployments.",
            timestampMillis = now - 1 * DAY + 60_000L,
            modeBadge = "Sample · Offline"
        )
    )

    val notifications: List<AppNotification> = listOf(
        AppNotification("n1", NotificationType.AI_TASK, "Project Plan Draft Saved", "ClinicFlow HMS blueprint is saved locally with 5 development stages.", now - 2 * HOUR, false, "proj_clinicflow"),
        AppNotification("n2", NotificationType.TESTING, "Sandbox Required for CI Checks", "Connect an isolated test runner to execute ClinicFlow security & unit tests.", now - 5 * HOUR, false, "proj_clinicflow"),
        AppNotification("n3", NotificationType.DEPLOYMENT, "Source Export Available", "NovaCart Storefront blueprint can be shared via Android Export sheet.", now - 9 * HOUR, true, "proj_novacart"),
        AppNotification("n4", NotificationType.USAGE, "Prototype Credit Meter", "1,420 / 5,000 sample credits displayed for UI evaluation only.", now - 1 * DAY, true, null),
        AppNotification("n5", NotificationType.SUBSCRIPTION, "Billing Integration Pending", "Placeholder plan tiers configured (₹0 / ₹999 / ₹2,999 / Custom).", now - 2 * DAY, true, null)
    )

    val activities: List<ActivityEvent> = listOf(
        ActivityEvent("a1", "Updated schema.sql in ClinicFlow HMS", "Saved locally as v2 in Workspace", now - 2 * HOUR, "Workspace"),
        ActivityEvent("a2", "Added Project Brain decision", "Multi-Tenant Data Isolation recorded", now - 5 * HOUR, "Brain"),
        ActivityEvent("a3", "Drafted NovaCart SEO metadata", "Blueprint ready for export", now - 9 * HOUR, "Website"),
        ActivityEvent("a4", "Created PulseCRM SaaS blueprint", "Awaiting user plan approval", now - 1 * DAY, "Plan")
    )

    fun buildRecordsFor(projectId: String): List<BuildRecord> = listOf(
        BuildRecord(
            id = "b1_$projectId",
            projectId = projectId,
            versionTag = "blueprint-0.2",
            target = "Structure Validation",
            statusLabel = "Draft Saved Locally",
            durationLabel = "—",
            logSnippet = "No cloud compiler connected. Source files persisted in Room database.",
            timestampMillis = now - 3 * HOUR
        ),
        BuildRecord(
            id = "b2_$projectId",
            projectId = projectId,
            versionTag = "blueprint-0.1",
            target = "Initial Scaffold",
            statusLabel = "Requires Build Runner",
            durationLabel = "—",
            logSnippet = "Awaiting isolated CI runner backend to compile & package artifacts.",
            timestampMillis = now - 2 * DAY
        )
    )

    fun testReportsFor(projectId: String): List<TestReport> = listOf(
        TestReport(
            id = "tr_unit_$projectId",
            projectId = projectId,
            category = TestCategory.UNIT,
            passedCount = 0,
            failedCount = 0,
            warningCount = 1,
            statusLabel = "Awaiting Sandbox",
            summary = "Unit test suite scaffolded; execution requires a connected cloud test runner.",
            issues = listOf(
                TestIssue("ti1", TestCategory.UNIT, "Info", "Test Runner Disconnected", "ci/pipeline.yaml", "Connect backend sandbox to execute unit tests automatically.")
            )
        ),
        TestReport(
            id = "tr_sec_$projectId",
            projectId = projectId,
            category = TestCategory.SECURITY,
            passedCount = 3,
            failedCount = 0,
            warningCount = 1,
            statusLabel = "Static Checklist",
            summary = "Client-side baseline: zero hardcoded API keys, strict RBAC policy defined.",
            issues = listOf(
                TestIssue("ti2", TestCategory.SECURITY, "Warning", "Rate Limiting Not Configured", "server/api/gateway", "Enforce server-side rate limiting & prompt-injection guards before production.")
            )
        ),
        TestReport(
            id = "tr_ui_$projectId",
            projectId = projectId,
            category = TestCategory.ACCESSIBILITY,
            passedCount = 4,
            failedCount = 0,
            warningCount = 0,
            statusLabel = "Design Review Ready",
            summary = "Minimum 48dp touch targets & semantic contrast guidelines applied in design spec.",
            issues = emptyList()
        ),
        TestReport(
            id = "tr_dep_$projectId",
            projectId = projectId,
            category = TestCategory.DEPENDENCIES,
            passedCount = 0,
            failedCount = 0,
            warningCount = 1,
            statusLabel = "Scan Pending Backend",
            summary = "Automated CVE/dependency graph checks require backend scanner integration.",
            issues = listOf(
                TestIssue("ti3", TestCategory.DEPENDENCIES, "Medium", "Lockfile Audit Pending", "package.json / build.gradle.kts", "Enable OSV/Dependabot scanning once GitHub integration is connected.")
            )
        ),
        TestReport(
            id = "tr_perf_$projectId",
            projectId = projectId,
            category = TestCategory.PERFORMANCE,
            passedCount = 0,
            failedCount = 0,
            warningCount = 0,
            statusLabel = "Not Run Yet",
            summary = "Runtime profiling and latency benchmarks are executed in staging environments.",
            issues = emptyList()
        ),
        TestReport(
            id = "tr_int_$projectId",
            projectId = projectId,
            category = TestCategory.INTEGRATION,
            passedCount = 0,
            failedCount = 0,
            warningCount = 0,
            statusLabel = "Awaiting Backend",
            summary = "API & database transaction integration tests require staging PostgreSQL instance.",
            issues = emptyList()
        )
    )

    fun selfRepairCaseFor(projectId: String): SelfRepairCase = SelfRepairCase(
        id = "sr_$projectId",
        projectId = projectId,
        errorSummary = "Potential race condition: concurrent appointment booking lacks transactional slot locking (sample static finding).",
        affectedFiles = listOf("server/appointments/controller.ts", "database/schema.sql"),
        proposedPatch = """
            // Proposed Patch (NOT applied or verified yet)
            + await db.transaction(async (tx) => {
            +   const conflict = await tx.appointments.findConflict(input.doctorId, input.startsAtIso);
            +   if (conflict) throw new ConflictError('Time slot already booked');
            +   return tx.appointments.insert({ ...input, tenantId });
            + });
        """.trimIndent(),
        userApproved = false,
        verificationStatus = "Unverified — Requires Isolated Sandbox Runner",
        steps = listOf(
            SelfRepairStep(1, "Detect Error", "Sample static review flagged missing transaction lock.", SelfRepairStepStatus.COMPLETED_LOCAL),
            SelfRepairStep(2, "Explain Error", "Two receptionists could book the same doctor slot simultaneously.", SelfRepairStepStatus.COMPLETED_LOCAL),
            SelfRepairStep(3, "Identify Affected Files", "server/appointments/controller.ts, database/schema.sql", SelfRepairStepStatus.COMPLETED_LOCAL),
            SelfRepairStep(4, "Suggest Correction", "Wrap conflict check and insert inside a DB transaction.", SelfRepairStepStatus.COMPLETED_LOCAL),
            SelfRepairStep(5, "Request User Approval", "Review patch diff before applying to isolated branch.", SelfRepairStepStatus.AWAITING_APPROVAL),
            SelfRepairStep(6, "Apply in Isolated Sandbox", "Requires connected cloud dev environment.", SelfRepairStepStatus.REQUIRES_SANDBOX),
            SelfRepairStep(7, "Run Relevant Tests", "Requires backend CI runner for concurrency test.", SelfRepairStepStatus.REQUIRES_SANDBOX),
            SelfRepairStep(8, "Report Verified Outcome", "Never marks fixed until automated tests actually pass.", SelfRepairStepStatus.PENDING)
        )
    )

    fun deploymentsFor(projectId: String): List<DeploymentRecord> = listOf(
        DeploymentRecord(
            id = "dep_1_$projectId",
            projectId = projectId,
            provider = "Platform Cloud Hosting",
            environment = "Staging / Production",
            statusLabel = "Not Connected (Blueprint Only)",
            urlOrPlaceholder = "No live URL — hosting backend not provisioned",
            notes = "Connect hosting API credentials on backend to enable deployments.",
            timestampMillis = now - 1 * DAY
        ),
        DeploymentRecord(
            id = "dep_2_$projectId",
            projectId = projectId,
            provider = "GitHub Repository Sync",
            environment = "Source Control",
            statusLabel = "Integration Ready",
            urlOrPlaceholder = "github.com/<org>/<repo> (unlinked)",
            notes = "OAuth repo sync will push versioned workspace files once configured.",
            timestampMillis = now - 3 * DAY
        )
    )

    fun agentTasksFor(projectId: String): List<AgentTask> = listOf(
        AgentTask("at1", projectId, AgentRole.PLANNER, "Refine MVP acceptance criteria", "Convert prompt into prioritized user stories.", false, "Draft Saved Locally"),
        AgentTask("at2", projectId, AgentRole.ARCHITECT, "Review tenant boundary design", "Ensure strict tenant_id isolation across APIs.", true, "Awaiting Backend"),
        AgentTask("at3", projectId, AgentRole.SECURITY, "Audit auth & secret storage", "Confirm zero secrets bundled in Android APK.", true, "Static Rule Checked"),
        AgentTask("at4", projectId, AgentRole.TESTING, "Run regression suite", "Execute unit & integration tests in cloud sandbox.", true, "Requires Cloud Sandbox")
    )
}
