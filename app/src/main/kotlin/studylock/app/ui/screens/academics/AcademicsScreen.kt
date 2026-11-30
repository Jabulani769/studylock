package studylock.app.ui.screens.academics

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import studylock.app.R
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import studylock.app.AppUiState
import studylock.app.ModuleWithTopics
import studylock.app.documents.DocumentMeta
import studylock.app.parseOutline
import studylock.app.ui.components.DetailHeader
import studylock.app.ui.components.DetailRow
import studylock.app.ui.components.EmptyState
import studylock.app.ui.components.HeaderIconButton
import studylock.app.ui.components.OrganicHeroCard
import studylock.app.ui.components.OutlinePillButton
import studylock.app.ui.components.PillButton
import studylock.app.ui.components.PrimaryActionButton
import studylock.app.ui.components.ScreenCanvas
import studylock.app.ui.components.ScreenHeader
import studylock.app.ui.components.SecondaryActionButton
import studylock.app.ui.components.SectionHeading
import studylock.app.ui.components.SoftChip
import studylock.app.ui.components.StatsHeroCard
import studylock.app.ui.components.StatusChip
import studylock.app.ui.components.StudyLockCard
import studylock.app.ui.components.TintedCard
import studylock.app.ui.theme.Spacing
import studylock.domain.Module
import studylock.domain.Topic

@Composable
fun AcademicsScreen(
    state: AppUiState,
    onAddModule: (name: String, code: String?) -> Unit,
    onOpenModule: (UUID) -> Unit,
    onOpenSetup: () -> Unit,
    onConfirmMatch: (UUID) -> Unit,
    onRenameModule: (UUID, String, String?) -> Unit,
    onRemoveModule: (UUID) -> Unit,
    onEditSemester: (String, String) -> Unit
) {
    var showAddModule by remember { mutableStateOf(false) }
    var showEditSemester by remember { mutableStateOf(false) }
    var editingModule by remember { mutableStateOf<ModuleWithTopics?>(null) }
    var removingModule by remember { mutableStateOf<ModuleWithTopics?>(null) }

    ScreenCanvas(blobColor = colorResource(R.color.sl_color_blob_lavender)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
                .padding(bottom = Spacing.xxl)
        ) {
            val semester = state.semester
            if (semester == null) {
                ScreenHeader(eyebrow = "Your studies", title = "Academics")
                Spacer(Modifier.height(Spacing.xl))
                EmptyState(
                    title = "No semester yet",
                    body = "Add the academic year and semester label to start recording modules and topics.",
                    actionLabel = "Set up my semester",
                    onAction = onOpenSetup
                )
            } else {
                ScreenHeader(
                    eyebrow = "${semester.label.uppercase(Locale.getDefault())} · ${semester.academicYear}",
                    title = "Academics",
                    trailing = {
                        HeaderIconButton(
                            icon = Icons.Filled.Edit,
                            label = "Edit semester",
                            onClick = { showEditSemester = true },
                            containerColor = colorResource(R.color.sl_color_accent_light),
                            contentColor = colorResource(R.color.sl_color_on_mint)
                        )
                    }
                )
                Spacer(Modifier.height(Spacing.lg))
                StatsHeroCard(
                    stats = listOf(
                        state.modules.size.toString() to "modules",
                        state.modules.sumOf { it.topics.size }.toString() to "topics",
                        (semester.startDate?.format(
                            DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
                        ) ?: "Not set") to "start date"
                    ),
                    containerColor = colorResource(R.color.sl_color_hero_lavender),
                    onColor = colorResource(R.color.sl_color_on_lavender),
                    circleColor = colorResource(R.color.sl_color_hero_lavender_light),
                    deepCircleColor = colorResource(R.color.sl_color_hero_lavender)
                )

                if (state.pendingTopicMatches.isNotEmpty()) {
                    Spacer(Modifier.height(Spacing.lg))
                    TintedCard(
                        containerColor = colorResource(R.color.sl_color_hero_peach),
                        contentColor = colorResource(R.color.sl_color_on_peach)
                    ) {
                        Text(
                            text = "Studied some of these before?",
                            style = MaterialTheme.typography.titleLarge,
                            color = colorResource(R.color.sl_color_on_peach)
                        )
                        Text(
                            text = "${state.pendingTopicMatches.size} topic(s) look familiar. Confirm prior learning.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.sl_color_on_peach)
                        )
                        Spacer(Modifier.height(Spacing.md))
                        state.pendingTopicMatches.forEach { match ->
                            DetailRow(
                                label = state.topicTitle(match.existingTopicId) ?: "Earlier learning",
                                value = state.topicTitle(match.newTopicId) ?: "New topic"
                            )
                        }
                        Spacer(Modifier.height(Spacing.sm))
                        PillButton(
                            text = "Review ${state.pendingTopicMatches.size} topic(s)",
                            onClick = { onConfirmMatch(state.pendingTopicMatches.first().id) },
                            containerColor = colorResource(R.color.sl_color_hero_green),
                            contentColor = colorResource(R.color.sl_color_on_green),
                            modifier = Modifier.fillMaxWidth(0.62f)
                        )
                    }
                }

                Spacer(Modifier.height(Spacing.xxl))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Modules", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.weight(1f))
                    SoftChip(
                        text = "+ Add",
                        containerColor = colorResource(R.color.sl_color_card_quiet),
                        contentColor = colorResource(R.color.sl_color_text_primary),
                        modifier = Modifier.clickable { showAddModule = true }
                    )
                }
                Spacer(Modifier.height(Spacing.md))

                if (state.modules.isEmpty()) {
                    EmptyState(
                        title = "No modules yet",
                        body = "Add the modules you are registered for. Each module keeps its own topic list and lecturer order.",
                        actionLabel = "Add a module",
                        onAction = { showAddModule = true }
                    )
                } else {
                    state.modules.forEach { moduleWithTopics ->
                        ModuleCard(
                            moduleWithTopics = moduleWithTopics,
                            state = state,
                            onClick = { onOpenModule(moduleWithTopics.module.id) },
                            onEdit = { editingModule = moduleWithTopics },
                            onRemove = { removingModule = moduleWithTopics }
                        )
                        Spacer(Modifier.height(Spacing.md))
                    }
                    OutlinePillButton(text = "+ Add module", onClick = { showAddModule = true })
                }

                Spacer(Modifier.height(Spacing.lg))
                Text(
                    text = "Removing a module hides it from planning. Topics and history stay on this phone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showAddModule) {
        AddModuleDialog(
            onDismiss = { showAddModule = false },
            onConfirm = { name, code ->
                onAddModule(name, code)
                showAddModule = false
            }
        )
    }
    if (showEditSemester && state.semester != null) {
        EditSemesterDialog(
            initialYear = state.semester.academicYear,
            initialLabel = state.semester.label,
            onDismiss = { showEditSemester = false },
            onConfirm = { year, label ->
                onEditSemester(year, label)
                showEditSemester = false
            }
        )
    }
    editingModule?.let { target ->
        EditModuleDialog(
            module = target.module,
            onDismiss = { editingModule = null },
            onConfirm = { name, code ->
                onRenameModule(target.module.id, name, code)
                editingModule = null
            }
        )
    }
    removingModule?.let { target ->
        ConfirmRemoveDialog(
            title = "Delete ${target.module.name}?",
            body = "The module is hidden from your plan. Its topics, topic history and session records are kept on this phone.",
            confirmLabel = "Confirm",
            onDismiss = { removingModule = null },
            onConfirm = {
                onRemoveModule(target.module.id)
                removingModule = null
            }
        )
    }
}

@Composable
fun ModuleDetailScreen(
    state: AppUiState,
    moduleId: UUID,
    onBack: () -> Unit,
    onAddTopic: (title: String) -> Unit,
    onImportOutline: (String) -> Unit,
    onRenameTopic: (UUID, String) -> Unit,
    onRemoveTopic: (UUID) -> Unit,
    onAddTopicDocument: (UUID, Uri) -> Unit,
    onOpenTopicDocument: (String) -> Unit
) {
    var pendingDocumentTopic by remember { mutableStateOf<UUID?>(null) }
    val documentPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        val topicId = pendingDocumentTopic
        if (uri != null && topicId != null) onAddTopicDocument(topicId, uri)
        pendingDocumentTopic = null
    }
    var showAddTopic by remember { mutableStateOf(false) }
    var showImportOutline by remember { mutableStateOf(false) }
    var editingTopic by remember { mutableStateOf<Topic?>(null) }
    var removingTopic by remember { mutableStateOf<Topic?>(null) }
    val moduleWithTopics = state.modules.firstOrNull { it.module.id == moduleId }

    if (moduleWithTopics == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.lg)
        ) {
            EmptyState(
                title = "Module not found",
                body = "This module is no longer in your local data."
            )
        }
    } else {
    ScreenCanvas(blobColor = colorResource(R.color.sl_color_blob_lavender)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
                .padding(bottom = Spacing.xxl)
        ) {
            DetailHeader(
                title = "Module",
                onBack = onBack,
                backIcon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                action = {
                    Box {
                        HeaderIconButton(
                            icon = Icons.Filled.MoreVert,
                            label = "Module options",
                            onClick = { showImportOutline = true },
                            containerColor = colorResource(R.color.sl_color_card),
                            contentColor = colorResource(R.color.sl_color_text_primary)
                        )
                    }
                }
            )
            Spacer(Modifier.height(Spacing.lg))
            OrganicHeroCard(
                eyebrow = moduleWithTopics.module.code ?: "Your module",
                title = moduleWithTopics.module.name,
                containerColor = colorResource(R.color.sl_color_hero_lavender),
                onColor = colorResource(R.color.sl_color_on_lavender),
                circleColor = colorResource(R.color.sl_color_hero_lavender_light),
                deepCircleColor = colorResource(R.color.sl_color_hero_lavender),
                footer = {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        SoftChip(
                            text = "${moduleWithTopics.topics.size} topics",
                            containerColor = colorResource(R.color.sl_color_card_quiet),
                            contentColor = colorResource(R.color.sl_color_on_lavender)
                        )
                        SoftChip(
                            text = outlineStatusLabel(moduleWithTopics.module.outlineStatus),
                            containerColor = colorResource(R.color.sl_color_hero_green),
                            contentColor = Color.White
                        )
                    }
                }
            )
            Spacer(Modifier.height(Spacing.lg))
            PillButton(
                text = "↑  Import outline",
                onClick = { showImportOutline = true },
                containerColor = colorResource(R.color.sl_color_hero_mint),
                contentColor = colorResource(R.color.sl_color_on_mint)
            )

            Spacer(Modifier.height(Spacing.xxl))
            Text(
                "Topics, lecturer order",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(Spacing.md))

            if (moduleWithTopics.topics.isEmpty()) {
                EmptyState(
                    title = "No topics yet",
                    body = "Add the topics you know, in lecturer order. Leave out anything you have not received.",
                    actionLabel = "Add a topic",
                    onAction = { showAddTopic = true }
                )
            } else {
                StudyLockCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    moduleWithTopics.topics.forEachIndexed { index, topic ->
                        TopicRow(
                            index = index,
                            topic = topic,
                            onEdit = { editingTopic = topic },
                            onRemove = { removingTopic = topic },
                            onAddDocument = {
                                pendingDocumentTopic = topic.id
                                documentPicker.launch("*/*")
                            },
                            documents = state.documents.filter { it.topicId == topic.id.toString() },
                            learningEvents = state.learningEvents,
                            onOpenDocument = onOpenTopicDocument
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.lg))
                OutlinePillButton(text = "+  Add topic", onClick = { showAddTopic = true })
            }

            Spacer(Modifier.height(Spacing.lg))
            Text(
                text = "Topics are information you provided, not generated.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    }

    if (showAddTopic) {
        AddTopicDialog(
            onDismiss = { showAddTopic = false },
            onConfirm = { title ->
                onAddTopic(title)
                showAddTopic = false
            }
        )
    }
    if (showImportOutline) {
        ImportOutlineDialog(
            onDismiss = { showImportOutline = false },
            onConfirm = { text ->
                onImportOutline(text)
                showImportOutline = false
            }
        )
    }
    editingTopic?.let { target ->
        EditTopicDialog(
            initialTitle = target.title,
            onDismiss = { editingTopic = null },
            onConfirm = { title ->
                onRenameTopic(target.id, title)
                editingTopic = null
            }
        )
    }
    removingTopic?.let { target ->
        ConfirmRemoveDialog(
            title = "Delete ${target.title}?",
            body = "The topic is marked as removed and hidden from your plan. Past learning records and answers are kept on this phone.",
            confirmLabel = "Confirm",
            onDismiss = { removingTopic = null },
            onConfirm = {
                onRemoveTopic(target.id)
                removingTopic = null
            }
        )
    }
}

@Composable
private fun Stat(text: String, label: String) {
    Column {
        Text(
            text = text,
            style = MaterialTheme.typography.displaySmall,
            color = colorResource(R.color.sl_color_on_lavender)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colorResource(R.color.sl_color_on_lavender)
        )
    }
}

@Composable
private fun ModuleCard(
    moduleWithTopics: ModuleWithTopics,
    state: AppUiState,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val studiedIds = state.learningEvents.map { it.topicId }.toSet()
    val covered = moduleWithTopics.topics.count { it.id in studiedIds }
    val progress = if (moduleWithTopics.topics.isEmpty()) 0f
    else covered.toFloat() / moduleWithTopics.topics.size
    val tint = when (moduleWithTopics.topics.firstOrNull()?.sourceStatus) {
        "RECEIVED", "VERIFIED" -> R.color.sl_color_hero_mint
        else -> R.color.sl_color_hero_lavender
    }
    StudyLockCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colorResource(tint)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = moduleWithTopics.module.code
                        ?.take(3)?.uppercase(Locale.getDefault())
                        ?: moduleWithTopics.module.name.take(2).uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.titleLarge,
                    color = colorResource(R.color.sl_color_on_mint)
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = moduleWithTopics.module.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${moduleWithTopics.module.code ?: "No code"} · ${moduleWithTopics.topics.size} topics",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "Module options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit module") },
                        onClick = { menuOpen = false; onEdit() }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete module") },
                        onClick = { menuOpen = false; onRemove() }
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = colorResource(R.color.sl_color_hero_green),
            trackColor = colorResource(R.color.sl_color_card_quiet)
        )
    }
}

@Composable
private fun TopicRow(
    index: Int,
    topic: Topic,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
    onAddDocument: () -> Unit,
    documents: List<DocumentMeta>,
    learningEvents: List<studylock.domain.LearningEvent>,
    onOpenDocument: (String) -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val evidence = learningEvents.lastOrNull { it.topicId == topic.id }?.evidence
    val statusLabel = when (evidence) {
        "STUDIED", "STUDY" -> "Studied"
        "UNDERSTOOD" -> "Understood"
        "MASTERED" -> "Mastered"
        else -> "New"
    }
    val studied = statusLabel != "New"
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.md)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        colorResource(
                            if (studied) R.color.sl_color_hero_mint else R.color.sl_color_hero_lavender
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (index + 1).toString(),
                    color = colorResource(R.color.sl_color_on_mint),
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                SoftChip(
                    text = statusLabel,
                    containerColor = colorResource(R.color.sl_color_card_quiet),
                    contentColor = colorResource(R.color.sl_color_text_secondary)
                )
            }
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.sl_color_hero_lavender))
                    .clickable(onClick = onAddDocument),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_attach),
                    contentDescription = "Add document for this topic",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "Topic options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(text = { Text("Rename topic") }, onClick = { menuOpen = false; onEdit() })
                    DropdownMenuItem(text = { Text("Delete topic") }, onClick = { menuOpen = false; onRemove() })
                }
            }
        }
        if (documents.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.xs))
            HorizontalDivider()
            documents.forEach { document ->
                Text(
                    text = document.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDocument(document.id) }
                        .padding(vertical = Spacing.xs)
                )
            }
        }
    }
}

@Composable
private fun AddModuleDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, code: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add module") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Module name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.sm))
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Module code (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        text = error.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isBlank()) {
                        error = "Enter a module name."
                    } else {
                        onConfirm(name.trim(), code.trim().ifBlank { null })
                    }
                }
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddTopicDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add topic") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Topic title") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        text = error.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = "It will be added at the end of the lecturer sequence.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isBlank()) {
                        error = "Enter a topic title."
                    } else {
                        onConfirm(title.trim())
                    }
                }
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ImportOutlineDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    val titles = parseOutline(text)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import outline") },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Topic titles, one per line") },
                    minLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = if (titles.isEmpty()) {
                        "Paste the lecturer outline. Numbering and bullets are removed."
                    } else {
                        "${titles.size} topic(s) will be added in this order. Existing titles are skipped."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = titles.isNotEmpty(),
                onClick = { onConfirm(text) }
            ) { Text("Import") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EditTopicDialog(
    initialTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename topic") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Topic title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = { onConfirm(title.trim()) }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EditSemesterDialog(
    initialYear: String,
    initialLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var year by remember { mutableStateOf(initialYear) }
    var label by remember { mutableStateOf(initialLabel) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit semester") },
        text = {
            Column {
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it },
                    label = { Text("Academic year") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.sm))
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Semester label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = year.isNotBlank() && label.isNotBlank(),
                onClick = { onConfirm(year.trim(), label.trim()) }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EditModuleDialog(
    module: Module,
    onDismiss: () -> Unit,
    onConfirm: (String, String?) -> Unit
) {
    var name by remember { mutableStateOf(module.name) }
    var code by remember { mutableStateOf(module.code.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit module") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Module name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.sm))
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Module code (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name.trim(), code.trim().ifBlank { null }) }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ConfirmRemoveDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

fun outlineStatusLabel(status: String): String = when (status) {
    "NOT_PROVIDED" -> "No outline yet"
    "ESTIMATED" -> "Outline estimated"
    "RECEIVED" -> "Outline added"
    "VERIFIED" -> "Outline verified"
    "SUPERSEDED" -> "Outline superseded"
    "CONFLICTING" -> "Outline has conflicts"
    else -> "Outline status unknown"
}
