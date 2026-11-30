package studylock.app.ui.screens.exams

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import studylock.app.AppUiState
import studylock.app.ExamWithSections
import studylock.app.R
import studylock.app.StudyExamType
import studylock.app.ui.components.EmptyState
import studylock.app.ui.components.PillButton
import studylock.app.ui.components.PrimaryActionButton
import studylock.app.ui.components.ScreenCanvas
import studylock.app.ui.components.ScreenHeader
import studylock.app.ui.components.SectionHeading
import studylock.app.ui.components.SoftChip
import studylock.app.ui.components.StatusChip
import studylock.app.ui.components.StudyLockCard
import studylock.app.ui.components.TintedCard
import androidx.compose.ui.res.colorResource
import studylock.app.ui.theme.Spacing
import studylock.domain.DataStatus

@Composable
fun ExamsScreen(
    state: AppUiState,
    onAddExam: (moduleId: UUID, type: StudyExamType, date: LocalDate?, status: DataStatus) -> Unit,
    onOpenAcademics: () -> Unit,
    onDeleteExam: (UUID) -> Unit
) {
    var showAddExam by remember { mutableStateOf(false) }
    var examToDelete by remember { mutableStateOf<ExamWithSections?>(null) }

    ScreenCanvas(blobColor = colorResource(R.color.sl_color_blob)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
                .padding(bottom = Spacing.xxl)
        ) {
            ScreenHeader(
                eyebrow = state.semester?.let {
                    "${it.label.uppercase(Locale.getDefault())} · ${it.academicYear}"
                } ?: "Your studies",
                title = "Exams"
            )
            Spacer(Modifier.height(Spacing.lg))

            if (state.modules.isEmpty()) {
                EmptyState(
                    title = "Add modules before exams",
                    body = "An exam belongs to a registered module. Add at least one module first.",
                    actionLabel = "Open Academics",
                    onAction = onOpenAcademics
                )
            } else {
                TintedCard(
                    containerColor = colorResource(R.color.sl_color_hero_peach),
                    contentColor = colorResource(R.color.sl_color_on_peach)
                ) {
                    Text(
                        text = "Only dates you enter",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorResource(R.color.sl_color_on_peach)
                    )
                    Text(
                        text = "The app never invents an official date. Accurate dates can raise a topic's priority later.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorResource(R.color.sl_color_on_peach)
                    )
                }

                Spacer(Modifier.height(Spacing.xxl))
                Text("Exams", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(Spacing.md))

                if (state.exams.isEmpty()) {
                    EmptyState(
                        title = "No exam information yet",
                        body = "You can record the confirmed structure now, even if the date has not been released.",
                        actionLabel = "Add an exam",
                        onAction = { showAddExam = true }
                    )
                } else {
                    state.exams
                        .sortedBy { it.exam.dateTime ?: java.time.LocalDateTime.MAX }
                        .forEach { exam ->
                            ExamCard(
                                exam = exam,
                                state = state,
                                onRemove = { examToDelete = exam }
                            )
                            Spacer(Modifier.height(Spacing.md))
                        }
                    PillButton(
                        text = "+  Add exam",
                        onClick = { showAddExam = true },
                        containerColor = colorResource(R.color.sl_color_hero_mint),
                        contentColor = colorResource(R.color.sl_color_on_mint)
                    )
                }

                Spacer(Modifier.height(Spacing.lg))
                Text(
                    text = "Accurate dates can change prioritisation later. An estimated date is labelled as estimated and is not treated as official.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showAddExam) {
        AddExamDialog(
            state = state,
            onDismiss = { showAddExam = false },
            onConfirm = { moduleId, type, date, status ->
                onAddExam(moduleId, type, date, status)
                showAddExam = false
            }
        )
    }
    examToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { examToDelete = null },
            title = { Text("Delete this exam?") },
            text = { Text("The stored exam structure and date will be removed from your plan.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteExam(target.exam.id)
                    examToDelete = null
                }) {
                    Text("Confirm", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { examToDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ExamCard(
    exam: ExamWithSections,
    state: AppUiState,
    onRemove: () -> Unit
) {
    val module = state.module(exam.exam.moduleId)
    val type = StudyExamType.entries.firstOrNull { it.stored == exam.exam.examType }
    StudyLockCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            val dateTime = exam.exam.dateTime
            Column(
                modifier = Modifier
                    .width(72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colorResource(R.color.sl_color_hero_lavender))
                    .padding(vertical = Spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (dateTime != null) {
                    Text(
                        text = dateTime.format(DateTimeFormatter.ofPattern("d")),
                        style = MaterialTheme.typography.displaySmall,
                        color = colorResource(R.color.sl_color_on_lavender)
                    )
                    Text(
                        text = dateTime.format(DateTimeFormatter.ofPattern("MMM"))
                            .uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelMedium,
                        color = colorResource(R.color.sl_color_on_lavender)
                    )
                } else {
                    Text(
                        text = "—",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colorResource(R.color.sl_color_on_lavender)
                    )
                }
            }
            Spacer(Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = module?.name ?: "Module removed",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${type?.label ?: exam.exam.examType} · ${exam.exam.examType.lowercase().replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Spacing.sm))
                SoftChip(
                    text = dateStatusLabel(exam.exam.dateStatus),
                    containerColor = colorResource(R.color.sl_color_card_quiet),
                    contentColor = colorResource(R.color.sl_color_text_primary)
                )
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = examDateLabel(exam),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (dateTime != null) {
                    Text(
                        text = "Date only. Exam time is not recorded.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = state.examStructureLabel(exam.exam),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    painter = painterResource(R.drawable.ic_remove),
                    contentDescription = "Remove exam",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddExamDialog(
    state: AppUiState,
    onDismiss: () -> Unit,
    onConfirm: (UUID, StudyExamType, LocalDate?, DataStatus) -> Unit
) {
    var selectedModuleId by remember { mutableStateOf(state.modules.firstOrNull()?.module?.id) }
    var selectedType by remember { mutableStateOf(StudyExamType.ENDSEM) }
    var dateKnown by remember { mutableStateOf(false) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedStatus by remember { mutableStateOf(DataStatus.ESTIMATED) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add exam") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Text(
                    text = "Module",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    state.modules.forEach { moduleWithTopics ->
                        FilterChip(
                            selected = selectedModuleId == moduleWithTopics.module.id,
                            onClick = { selectedModuleId = moduleWithTopics.module.id },
                            label = { Text(moduleWithTopics.module.code ?: moduleWithTopics.module.name) }
                        )
                    }
                }

                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = "Exam",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    StudyExamType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.label) }
                        )
                    }
                }
                Text(
                    text = when (selectedType) {
                        StudyExamType.MIDSEM ->
                            "3 compulsory questions · 20 + 20 + 10 · 50 marks"
                        StudyExamType.ENDSEM ->
                            "Section A: 2 compulsory × 20 · Section B: choose 3 of 5 × 20 · 100 marks"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(Spacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "I know the date",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Leave this off while the timetable is unknown.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = dateKnown,
                        onCheckedChange = {
                            dateKnown = it
                            if (it) showDatePicker = true
                        }
                    )
                }

                if (dateKnown) {
                    TextButton(onClick = { showDatePicker = true }) {
                        Text(
                            selectedDateMillis?.let {
                                Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                                    .format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
                            } ?: "Choose a date"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        FilterChip(
                            selected = selectedStatus == DataStatus.ESTIMATED,
                            onClick = { selectedStatus = DataStatus.ESTIMATED },
                            label = { Text("Estimated") }
                        )
                        FilterChip(
                            selected = selectedStatus == DataStatus.VERIFIED,
                            onClick = { selectedStatus = DataStatus.VERIFIED },
                            label = { Text("Verified") }
                        )
                    }
                }

                if (error != null) {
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
                    val moduleId = selectedModuleId
                    if (moduleId == null) {
                        error = "Choose a module."
                    } else if (dateKnown && selectedDateMillis == null) {
                        error = "Choose the date or turn the date switch off."
                    } else {
                        val date = selectedDateMillis?.let {
                            Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                        }
                        val status = if (date == null) DataStatus.NOT_PROVIDED else selectedStatus
                        onConfirm(moduleId, selectedType, date, status)
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedDateMillis = pickerState.selectedDateMillis
                        showDatePicker = false
                    }
                ) { Text("Use date") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private fun examDateLabel(exam: ExamWithSections): String {
    val dateTime = exam.exam.dateTime
    return if (dateTime == null) {
        "Date not provided"
    } else {
        dateTime.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
    }
}

private fun dateStatusLabel(status: DataStatus): String = when (status) {
    DataStatus.VERIFIED -> "Official"
    DataStatus.RECEIVED -> "Received"
    DataStatus.ESTIMATED -> "Estimated"
    DataStatus.CONFLICTING -> "Conflicting"
    DataStatus.SUPERSEDED -> "Superseded"
    DataStatus.NOT_PROVIDED -> "No date"
}
