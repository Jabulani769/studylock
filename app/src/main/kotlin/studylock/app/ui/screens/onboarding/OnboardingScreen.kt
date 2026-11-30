package studylock.app.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import studylock.app.NewModuleDraft
import studylock.app.R
import studylock.app.ui.components.HeaderIconButton
import studylock.app.ui.components.OrganicHeroCard
import studylock.app.ui.components.OutlinePillButton
import studylock.app.ui.components.PillButton
import studylock.app.ui.components.PrimaryActionButton
import studylock.app.ui.components.ReminderTimeSelector
import studylock.app.ui.components.ScreenCanvas
import studylock.app.ui.components.ScreenHeader
import studylock.app.ui.components.SecondaryActionButton
import studylock.app.ui.components.SoftChip
import studylock.app.ui.components.StepSegments
import studylock.app.ui.components.StudyLockCard
import studylock.app.ui.components.TintedCard
import studylock.app.ui.components.WeekdayCircle
import studylock.app.reminders.ReminderTime
import studylock.app.ui.theme.Spacing
import studylock.domain.Semester

private const val STEP_COUNT = 4

@Composable
fun OnboardingScreen(
    existingSemester: Semester?,
    initialAvailableDays: Set<Int>,
    busy: Boolean,
    onFinish: (academicYear: String, label: String, modules: List<NewModuleDraft>, availableDays: Set<Int>, reminderStartMinutes: Int) -> Unit,
    onSkip: () -> Unit,
    onCancel: (() -> Unit)? = null
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var academicYear by rememberSaveable {
        mutableStateOf(existingSemester?.academicYear ?: LocalDate.now().year.toString())
    }
    var semesterLabel by rememberSaveable {
        mutableStateOf(existingSemester?.label.orEmpty())
    }
    val draftSaver = listSaver<List<NewModuleDraft>, String>(
        save = { list -> list.flatMap { listOf(it.name, it.code.orEmpty()) } },
        restore = { saved ->
            saved.chunked(2).map { values ->
                NewModuleDraft(values[0], values.getOrNull(1)?.ifBlank { null })
            }
        }
    )
    var moduleDrafts by rememberSaveable(stateSaver = draftSaver) {
        mutableStateOf(emptyList<NewModuleDraft>())
    }
    var moduleName by rememberSaveable { mutableStateOf("") }
    var moduleCode by rememberSaveable { mutableStateOf("") }
    var newModuleError by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedDaysSaver = listSaver<Set<Int>, Int>(
        save = { it.toList() },
        restore = { it.toSet() }
    )
    var selectedDays by rememberSaveable(stateSaver = selectedDaysSaver) {
        mutableStateOf(initialAvailableDays.ifEmpty { (1..5).toSet() })
    }
    var reminderStartMinutes by rememberSaveable { mutableIntStateOf(18 * 60) }

    ScreenCanvas(blobColor = colorResource(R.color.sl_color_blob_lavender)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
                .padding(bottom = Spacing.xxl)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeaderIconButton(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    label = "Back",
                    onClick = { if (onCancel != null) onCancel() else if (step > 0) step-- },
                    containerColor = colorResource(R.color.sl_color_card),
                    contentColor = colorResource(R.color.sl_color_text_primary),
                    size = 44.dp
                )
                Spacer(Modifier.weight(1f))
                SoftChip(
                    text = "Step ${step + 1} of $STEP_COUNT",
                    containerColor = colorResource(R.color.sl_color_card_quiet),
                    contentColor = colorResource(R.color.sl_color_text_primary)
                )
            }
            Spacer(Modifier.height(Spacing.lg))
            StepSegments(
                count = STEP_COUNT,
                current = step,
                color = MaterialTheme.colorScheme.primary,
                trackColor = colorResource(R.color.sl_color_card_quiet)
            )
            Spacer(Modifier.height(Spacing.xxl))

            when (step) {
                0 -> WelcomeStep()
                1 -> SemesterStep(
                    academicYear = academicYear,
                    onAcademicYearChange = { academicYear = it },
                    semesterLabel = semesterLabel,
                    onSemesterLabelChange = { semesterLabel = it }
                )
                2 -> ModulesStep(
                    moduleDrafts = moduleDrafts,
                    moduleName = moduleName,
                    onModuleNameChange = { moduleName = it },
                    moduleCode = moduleCode,
                    onModuleCodeChange = { moduleCode = it },
                    error = newModuleError,
                    onAdd = {
                        val name = moduleName.trim()
                        when {
                            name.isEmpty() -> newModuleError = "Enter a module name."
                            moduleDrafts.any { it.name.equals(name, ignoreCase = true) } ->
                                newModuleError = "That module is already in the list."
                            else -> {
                                moduleDrafts = moduleDrafts + NewModuleDraft(
                                    name,
                                    moduleCode.trim().ifBlank { null }
                                )
                                moduleName = ""
                                moduleCode = ""
                                newModuleError = null
                            }
                        }
                    },
                    onRemove = { draft -> moduleDrafts = moduleDrafts - draft }
                )
                else -> AvailabilityStep(
                    selectedDays = selectedDays,
                    onToggle = { day, selected ->
                        if (day <= 5) {
                            selectedDays = if (selected) selectedDays + day else selectedDays - day
                        }
                    },
                    reminderStartMinutes = reminderStartMinutes,
                    onReminderStartMinutesChange = { reminderStartMinutes = it }
                )
            }

            Spacer(Modifier.height(Spacing.xxl))

            when (step) {
                0 -> {
                    PrimaryActionButton(
                        text = "Set up my plan",
                        onClick = { step = 1 }
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    SecondaryActionButton(
                        text = "Look around first",
                        onClick = onSkip
                    )
                }
                1 -> {
                    PrimaryActionButton(
                        text = "Continue",
                        enabled = academicYear.isNotBlank() && semesterLabel.isNotBlank(),
                        onClick = { step = 2 }
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    TextButton(onClick = { step = 0 }) { Text("Back") }
                }
                2 -> {
                    PrimaryActionButton(
                        text = if (moduleDrafts.isEmpty()) "Skip for now" else "Continue",
                        onClick = { step = 3 }
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    TextButton(onClick = { step = 1 }) { Text("Back") }
                }
                else -> {
                    PillButton(
                        text = if (busy) "Saving..." else "Finish setup",
                        enabled = !busy && selectedDays.isNotEmpty(),
                        onClick = {
                            onFinish(
                                academicYear,
                                semesterLabel,
                                moduleDrafts.toList(),
                                selectedDays.toSet(),
                                reminderStartMinutes
                            )
                        },
                        containerColor = colorResource(R.color.sl_color_hero_green),
                        contentColor = Color.White
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    OutlinePillButton(text = "Back", onClick = { step = 2 }, enabled = !busy)
                }
            }
            Spacer(Modifier.height(Spacing.xl))
        }
    }
}

@Composable
private fun WelcomeStep() {
    Text(
        text = "One clear plan for the day.",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(Modifier.height(Spacing.lg))
    Text(
        text = "StudyLock plans one continuous 120-minute study session on each study weekday. Saturday and Sunday are rest days.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(Spacing.lg))
    Text(
        text = "It starts with what you know. Add modules now, then outlines and exam dates whenever you receive them.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(Spacing.xl))
    StudyLockCard {
        Text(
            text = "What this app can and cannot do",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = "This build keeps your data on this phone and does not use accounts, analytics or a server. With your permission it notes which app is in the foreground and can silence notifications during a session. It does not block apps or guarantee that every distraction is stopped, and it makes no universal enforcement claim.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SemesterStep(
    academicYear: String,
    onAcademicYearChange: (String) -> Unit,
    semesterLabel: String,
    onSemesterLabelChange: (String) -> Unit
) {
    Text(
        text = "Which semester is this?",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(Modifier.height(Spacing.lg))
    OutlinedTextField(
        value = academicYear,
        onValueChange = onAcademicYearChange,
        label = { Text("Academic year") },
        placeholder = { Text("e.g. 2026") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(Spacing.md))
    OutlinedTextField(
        value = semesterLabel,
        onValueChange = onSemesterLabelChange,
        label = { Text("Semester label") },
        placeholder = { Text("e.g. Semester 2") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(Spacing.lg))
    Text(
        text = "An official start date is not required. Your plan starts today if no start date is known. You can correct the setup later.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun ModulesStep(
    moduleDrafts: List<NewModuleDraft>,
    moduleName: String,
    onModuleNameChange: (String) -> Unit,
    moduleCode: String,
    onModuleCodeChange: (String) -> Unit,
    error: String?,
    onAdd: () -> Unit,
    onRemove: (NewModuleDraft) -> Unit
) {
    Text(
        text = "Add the modules you know.",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(Modifier.height(Spacing.sm))
    Text(
        text = "Only add modules that are registered. Topics and outlines can arrive later.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(Spacing.lg))
    OutlinedTextField(
        value = moduleName,
        onValueChange = onModuleNameChange,
        label = { Text("Module name") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(Spacing.md))
    OutlinedTextField(
        value = moduleCode,
        onValueChange = onModuleCodeChange,
        label = { Text("Module code (optional)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        modifier = Modifier.fillMaxWidth()
    )
    if (error != null) {
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = error,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
    Spacer(Modifier.height(Spacing.md))
    SecondaryActionButton(text = "Add module", onClick = onAdd)

    if (moduleDrafts.isNotEmpty()) {
        Spacer(Modifier.height(Spacing.lg))
        StudyLockCard {
            moduleDrafts.forEachIndexed { index, draft ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = draft.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (draft.code != null) {
                            Text(
                                text = draft.code,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { onRemove(draft) }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Remove ${draft.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (index != moduleDrafts.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surface)
                }
            }
        }
    }
}

@Composable
private fun AvailabilityStep(
    selectedDays: Set<Int>,
    onToggle: (day: Int, selected: Boolean) -> Unit,
    reminderStartMinutes: Int,
    onReminderStartMinutesChange: (Int) -> Unit
) {
    ScreenHeader(
        eyebrow = "Availability",
        title = "When can you\nstudy?"
    )
    Spacer(Modifier.height(Spacing.sm))
    Text(
        "Choose your weekdays. Weekends stay locked as rest days.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(Spacing.lg))
    StudyLockCard {
        Text("WEEKDAYS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(Spacing.md))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (1..5).forEach { day ->
                WeekdayCircle(
                    label = DayOfWeek.of(day).getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(1),
                    selected = day in selectedDays,
                    onClick = { onToggle(day, day !in selectedDays) },
                    selectedColor = MaterialTheme.colorScheme.primary,
                    onSelectedColor = MaterialTheme.colorScheme.onPrimary,
                    unselectedColor = colorResource(R.color.sl_color_card_quiet),
                    onUnselectedColor = colorResource(R.color.sl_color_text_primary)
                )
            }
        }
        Spacer(Modifier.height(Spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SoftChip("🔒 Sat · Rest", colorResource(R.color.sl_color_hero_peach), colorResource(R.color.sl_color_on_peach))
            SoftChip("🔒 Sun · Rest", colorResource(R.color.sl_color_hero_peach), colorResource(R.color.sl_color_on_peach))
        }
    }
    Spacer(Modifier.height(Spacing.lg))
    StudyLockCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.sl_color_hero_mint)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Notifications, contentDescription = null, tint = colorResource(R.color.sl_color_on_mint))
            }
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text("Daily reminder", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("A gentle nudge on study days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            ReminderTimeSelector(
                minutes = reminderStartMinutes,
                onMinutesChange = onReminderStartMinutesChange,
                compact = true
            )
        }
    }
    Spacer(Modifier.height(Spacing.lg))
    val studyDays = selectedDays.count { it in 1..5 }
    OrganicHeroCard(
        eyebrow = "Your plan",
        title = "$studyDays days · ${studyDays * 2}h a week",
        subtitle = "120 min a day. Topics are chosen for you.",
        containerColor = colorResource(R.color.sl_color_hero_green),
        onColor = Color.White,
        circleColor = colorResource(R.color.sl_color_hero_green_light),
        deepCircleColor = colorResource(R.color.sl_color_hero_green_dark)
    )
}

private fun dayName(day: Int): String =
    DayOfWeek.of(day).getDisplayName(TextStyle.FULL, Locale.getDefault())
