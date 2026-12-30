package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SeedData
import com.example.model.FileVersion
import com.example.model.Project
import com.example.model.ProjectFile
import com.example.ui.components.BackendNoticeBanner
import com.example.ui.components.CreateFileDialog
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AiBuilderTheme
import com.example.ui.theme.CodeDefault
import com.example.ui.theme.ConsoleBackground
import com.example.ui.theme.ConsoleGutter
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.flow.Flow

@Composable
fun WorkspaceScreen(
    project: Project,
    files: List<ProjectFile>,
    observeVersions: (String) -> Flow<List<FileVersion>>,
    onSaveFile: (ProjectFile, String, String?) -> Unit,
    onCreateFile: (String, String, String) -> Unit,
    onDeleteFile: (ProjectFile) -> Unit,
    onRequestCloudBuild: (String) -> Unit,
    onRequestBackendNotice: (String, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Files", "Editor", "Preview", "History", "Logs")
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedFileId by remember(files) { mutableStateOf(files.firstOrNull()?.id) }
    val activeFile = files.find { it.id == selectedFileId } ?: files.firstOrNull()
    var editorText by remember(activeFile?.id, activeFile?.versionNumber) {
        mutableStateOf(activeFile?.content ?: "")
    }
    var showCreateFile by remember { mutableStateOf(false) }

    val versionsFlow = remember(activeFile?.id) {
        activeFile?.let { observeVersions(it.id) }
    }
    val versions by versionsFlow?.collectAsStateWithLifecycle(initialValue = emptyList())
        ?: remember { mutableStateOf(emptyList()) }

    val terminalLines = remember {
        mutableStateListOf(
            "ai-builder local-shell v0.1 (read-only inspection)",
            "Notice: Arbitrary code execution is disabled on device for security.",
            "Type 'help', 'status', or 'files'."
        )
    }
    var terminalInput by remember { mutableStateOf("") }

    LaunchedEffect(activeFile?.id) {
        if (activeFile != null) editorText = activeFile.content
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = "Workspace",
            subtitle = "${project.name} · ${files.size} files",
            onBack = onBack,
            actions = {
                IconButton(onClick = { showCreateFile = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Create file")
                }
            }
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, maxLines = 1) }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        BackendNoticeBanner(
                            title = "Local Workspace Storage",
                            message = "Edit, add, version, and delete project blueprint files locally. Cloud execution requires a connected sandbox."
                        )
                    }
                    items(files, key = { it.id }) { file ->
                        val isSelected = file.id == activeFile?.id
                        GlassCard(
                            onClick = {
                                selectedFileId = file.id
                                editorText = file.content
                                selectedTab = 1
                            },
                            borderColor = if (isSelected) MaterialTheme.colorScheme.primary else AiBuilderTheme.extended.borderSubtle,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.path,
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${file.language} · v${file.versionNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteFile(file) }) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Delete file",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = { showCreateFile = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New File")
                        }
                    }
                }
            }

            1 -> {
                if (activeFile == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Select or create a file to edit.")
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    activeFile.path,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${activeFile.language} · Editing v${activeFile.versionNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onSaveFile(activeFile, editorText, null) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("workspace_save_file_button")
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save")
                            }
                        }

                        // Dark Console Editable Code Editor
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = ConsoleBackground,
                            border = BorderStroke(1.dp, AiBuilderTheme.extended.border)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                val lineCount = editorText.lines().size.coerceAtLeast(1)
                                Column(
                                    modifier = Modifier
                                        .background(ConsoleGutter)
                                        .padding(horizontal = 10.dp, vertical = 12.dp)
                                ) {
                                    for (i in 1..lineCount) {
                                        Text(
                                            text = i.toString().padStart(2, ' '),
                                            style = TextStyle(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 12.5.sp,
                                                lineHeight = 20.sp,
                                                color = Color(0xFF5D7094)
                                            )
                                        )
                                    }
                                }
                                BasicTextField(
                                    value = editorText,
                                    onValueChange = { editorText = it },
                                    textStyle = TextStyle(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 12.5.sp,
                                        lineHeight = 20.sp,
                                        color = CodeDefault
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .width(520.dp)
                                        .testTag("workspace_code_editor")
                                )
                            }
                        }

                        // AI Edit / Refactor Actions (Honest Backend Gate)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onRequestBackendNotice("AI Code Refactor", "AI Orchestrator + Sandbox Runner")
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Refactor")
                            }
                            OutlinedButton(
                                onClick = {
                                    onRequestBackendNotice("Explain / Debug Code", "Live AI Provider Backend")
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Explain Code")
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        BackendNoticeBanner(
                            title = "Blueprint Wireframe Preview",
                            message = "Shows structural layout preview based on your project metadata. Live interactive rendering requires a cloud dev server."
                        )
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, AiBuilderTheme.extended.border)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Text(project.name, style = MaterialTheme.typography.titleSmall)
                                    }
                                    StatusPill(
                                        label = project.designStyle.label,
                                        color = MaterialTheme.colorScheme.primary,
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                                    )
                                }
                                Text(project.websiteSeoTitle.ifBlank { project.name }, style = MaterialTheme.typography.headlineSmall)
                                Text(project.ideaSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    project.plan.features.take(2).forEach { feat ->
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Text(
                                                feat,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "Version History · ${activeFile?.path ?: "Select a file"}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    if (versions.isEmpty()) {
                        item {
                            Text(
                                "No saved snapshots yet. Edit and save a file to capture versions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(versions, key = { it.id }) { ver ->
                            GlassCard(contentPadding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Text(ver.label, style = MaterialTheme.typography.titleSmall)
                                    }
                                    if (activeFile != null) {
                                        OutlinedButton(
                                            onClick = {
                                                editorText = ver.content
                                                onSaveFile(activeFile, ver.content, "Reverted from ${ver.label}")
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Revert")
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    ver.content.take(140) + if (ver.content.length > 140) "..." else "",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                val buildLogs = remember(project.id) { SeedData.buildRecordsFor(project.id) }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Build & Error Logs", style = MaterialTheme.typography.titleMedium)
                            OutlinedButton(
                                onClick = { onRequestCloudBuild(project.platform.label) },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Run Build") }
                        }
                    }
                    items(buildLogs, key = { it.id }) { log ->
                        GlassCard(contentPadding = PaddingValues(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(log.target, style = MaterialTheme.typography.titleSmall)
                                StatusPill(
                                    label = log.versionTag,
                                    color = AiBuilderTheme.extended.warning,
                                    containerColor = AiBuilderTheme.extended.warningContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(log.statusLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(log.logSnippet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ConsoleBackground,
                            border = BorderStroke(1.dp, AiBuilderTheme.extended.border)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Terminal, contentDescription = null, tint = AiBuilderTheme.extended.info, modifier = Modifier.size(16.dp))
                                    Text("Local Inspection Terminal", style = MaterialTheme.typography.labelLarge, color = CodeDefault)
                                }
                                terminalLines.forEach { line ->
                                    Text(
                                        line,
                                        style = TextStyle(fontFamily = JetBrainsMonoFamily, fontSize = 11.5.sp, color = Color(0xFFB5C5E0))
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = terminalInput,
                                        onValueChange = { terminalInput = it },
                                        placeholder = { Text("Enter command (help, files, status)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            val cmd = terminalInput.trim().lowercase()
                                            if (cmd.isNotEmpty()) {
                                                terminalLines.add("$ $cmd")
                                                val out = when (cmd) {
                                                    "help" -> "Commands: help, files, status, clear"
                                                    "files" -> files.joinToString(", ") { it.path }
                                                    "status" -> "Cloud runner: NOT CONNECTED. Local Room DB: ACTIVE."
                                                    "clear" -> {
                                                        terminalLines.clear()
                                                        "Cleared."
                                                    }
                                                    else -> "Disabled in local mode: '$cmd'. Connect isolated backend sandbox."
                                                }
                                                terminalLines.add(out)
                                                terminalInput = ""
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    ) { Text("Run") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateFile) {
        CreateFileDialog(
            onConfirm = { path, lang, content ->
                onCreateFile(path, lang, content)
                showCreateFile = false
            },
            onDismiss = { showCreateFile = false }
        )
    }
}
