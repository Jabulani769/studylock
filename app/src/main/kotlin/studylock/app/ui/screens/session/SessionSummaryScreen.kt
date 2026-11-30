package studylock.app.ui.screens.session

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.util.Locale
import studylock.app.AppUiState
import studylock.app.R
import studylock.app.TodayState
import studylock.app.ui.components.DetailHeader
import studylock.app.ui.components.DetailRow
import studylock.app.ui.components.EmptyState
import studylock.app.ui.components.OrganicHeroCard
import studylock.app.ui.components.OutlinePillButton
import studylock.app.ui.components.PillButton
import studylock.app.ui.components.PrimaryActionButton
import studylock.app.ui.components.ScreenCanvas
import studylock.app.ui.components.SecondaryActionButton
import studylock.app.ui.components.SectionHeading
import studylock.app.ui.components.SegmentedTabs
import studylock.app.ui.components.SoftChip
import studylock.app.ui.components.StatTile
import studylock.app.ui.components.StatusChip
import studylock.app.ui.components.StudyLockCard
import studylock.app.ui.components.TintedCard
import studylock.app.ui.theme.Spacing
import studylock.focus.LearningEvidence
import studylock.focus.SessionInterruption
import studylock.focus.SessionState

@Composable
fun SessionSummaryScreen(
    state: AppUiState,
    onSetLearningEvidence: (LearningEvidence?) -> Unit,
    onRecordAssessment: (correct: Int, total: Int) -> Unit,
    onDone: () -> Unit
) {
    var showRecall by remember { mutableStateOf(false) }
    var correctText by remember { mutableStateOf("") }
    var totalText by remember { mutableStateOf("") }
    val session = state.lastSummary
    if (session == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.xl)
        ) {
            EmptyState(
                title = "No session to summarise",
                body = "Start a session from Today to record one."
            )
            Spacer(Modifier.height(Spacing.lg))
            PrimaryActionButton(text = "Back to Today", onClick = onDone)
        }
    } else {
        ScreenCanvas(blobColor = colorResource(R.color.sl_color_blob)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
                .padding(bottom = Spacing.xxl)
        ) {
            val module = state.module(session.moduleId)
            val topic = state.topic(session.moduleId, session.topicId)

            DetailHeader(
                title = "Session summary",
                onBack = onDone,
                backIcon = Icons.AutoMirrored.Filled.KeyboardArrowLeft
            )
            Spacer(Modifier.height(Spacing.lg))

            OrganicHeroCard(
                eyebrow = if (session.state == SessionState.EARLY_EXIT) "Ended early" else "Completed",
                title = "${session.elapsedActiveMinutes} min",
                subtitle = "${module?.code ?: module?.name ?: "Study session"} · ${topic?.title ?: "Session"}",
                containerColor = colorResource(R.color.sl_color_hero_green),
                onColor = Color.White,
                circleColor = colorResource(R.color.sl_color_hero_green_light),
                deepCircleColor = colorResource(R.color.sl_color_hero_green_dark),
                trailing = {
                    Box(
                        Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = colorResource(R.color.sl_color_hero_green),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            )

            Spacer(Modifier.height(Spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                StatTile(
                    modifier = Modifier.weight(1f),
                    containerColor = colorResource(R.color.sl_color_hero_lavender),
                    contentColor = colorResource(R.color.sl_color_on_lavender),
                    value = session.interruptionCount.toString(),
                    label = interruptionSummary(session.interruptionCount, session.interruptionSeconds)
                )
                StatTile(
                    modifier = Modifier.weight(1f),
                    containerColor = colorResource(R.color.sl_color_hero_peach),
                    contentColor = colorResource(R.color.sl_color_on_peach),
                    value = if (session.state == SessionState.EARLY_EXIT) "Early exit" else "On time",
                    label = "no early exit"
                )
            }

            if (state.summaryInterruptions.isNotEmpty()) {
                Spacer(Modifier.height(Spacing.xl))
                SectionHeading(
                    title = "Interruption detail",
                    supporting = "Each pause is recorded separately. It is not counted twice."
                )
                Spacer(Modifier.height(Spacing.md))
                StudyLockCard {
                    state.summaryInterruptions.forEach { interruption ->
                        DetailRow(
                            label = interruptionLabel(interruption),
                            value = formatSeconds(interruption.durationSeconds)
                        )
                    }
                }
            }

            Spacer(Modifier.height(Spacing.xxl))
            SectionHeading(
                title = "Learning status",
                supporting = "Recorded only when you choose it, never inferred from the timer."
            )
            Spacer(Modifier.height(Spacing.md))
            val recordedEvidence = session.learningEvidence
            StudyLockCard {
                SegmentedTabs(
                    labels = LearningEvidence.entries.map { it.label() },
                    selectedIndex = LearningEvidence.entries.indexOf(recordedEvidence).coerceAtLeast(0),
                    onSelect = { index ->
                        val evidence = LearningEvidence.entries[index]
                        onSetLearningEvidence(if (recordedEvidence == evidence) null else evidence)
                    }
                )
                Spacer(Modifier.height(Spacing.md))
                Text(
                    text = if (recordedEvidence == null) {
                        "Not recorded. Choose a status only if you have evidence such as notes, recall or practice. Tap a selected status again to clear it."
                    } else {
                        "Recorded by you: ${recordedEvidence.label()}. This is your explicit report, not a timer result."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val next = when (val today = state.today) {
                is TodayState.Planned -> today.next
                is TodayState.RestDay -> today.next
                is TodayState.Unavailable -> today.next
                else -> null
            }
            if (session.topicId != null) {
                StudyLockCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(colorResource(R.color.sl_color_hero_lavender)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("?", style = MaterialTheme.typography.titleLarge, color = colorResource(R.color.sl_color_on_lavender))
                        }
                        Spacer(Modifier.width(Spacing.md))
                        Column(Modifier.weight(1f)) {
                            Text("Recall check", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text("From memory, no notes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        SoftChip(
                            text = "Add score",
                            containerColor = colorResource(R.color.sl_color_card_quiet),
                            contentColor = colorResource(R.color.sl_color_text_primary),
                            modifier = Modifier.clickable { showRecall = true }
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.lg))
            }
            if (next != null) {
                TintedCard(
                    containerColor = colorResource(R.color.sl_color_hero_peach),
                    contentColor = colorResource(R.color.sl_color_on_peach)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Up next", style = MaterialTheme.typography.bodyMedium, color = colorResource(R.color.sl_color_on_peach))
                            Text(
                                "${next.topic.title} · ${
                                    next.date.format(java.time.format.DateTimeFormatter.ofPattern("EEEE", Locale.getDefault()))
                                }",
                                style = MaterialTheme.typography.titleMedium,
                                color = colorResource(R.color.sl_color_on_peach)
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colorResource(R.color.sl_color_on_peach)
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.lg))
            }
            PillButton(
                text = "Back to Today",
                onClick = onDone,
                containerColor = colorResource(R.color.sl_color_hero_green),
                contentColor = Color.White
            )
            Spacer(Modifier.height(Spacing.xl))
        }
        }
    }

    if (showRecall && session?.topicId != null) {
        val correct = correctText.toIntOrNull() ?: 7
        val total = (totalText.toIntOrNull() ?: 10).coerceAtLeast(1)
        androidx.compose.ui.window.Dialog(onDismissRequest = { showRecall = false }) {
            Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
                color = colorResource(R.color.sl_color_card),
                shadowElevation = 24.dp
            ) {
                Column(modifier = Modifier.padding(Spacing.xl)) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colorResource(R.color.sl_color_hero_mint)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = colorResource(R.color.sl_color_on_mint))
                    }
                    Spacer(Modifier.height(Spacing.md))
                    Text("Recall check", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        "From memory, no notes. How many questions did you get right?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Spacing.lg))
                    ScoreStepper(label = "Correct", value = correct, onValueChange = { correctText = it.toString() })
                    Spacer(Modifier.height(Spacing.md))
                    ScoreStepper(label = "Total", value = total, onValueChange = { totalText = it.toString() })
                    Spacer(Modifier.height(Spacing.lg))
                    PillButton(
                        text = "Save result",
                        onClick = {
                            onRecordAssessment(correct.coerceIn(0, total), total)
                            correctText = ""
                            totalText = ""
                            showRecall = false
                        },
                        containerColor = colorResource(R.color.sl_color_hero_green),
                        contentColor = Color.White
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    OutlinePillButton(text = "Cancel", onClick = { showRecall = false })
                }
            }
        }
    }
}

@Composable
private fun ScoreStepper(label: String, value: Int, onValueChange: (Int) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        StepCircle("−") { onValueChange((value - 1).coerceAtLeast(0)) }
        Spacer(Modifier.width(Spacing.md))
        Text(value.toString(), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.width(Spacing.md))
        StepCircle("+") { onValueChange(value + 1) }
    }
}

@Composable
private fun StepCircle(symbol: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(colorResource(R.color.sl_color_hero_mint))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, style = MaterialTheme.typography.headlineMedium, color = colorResource(R.color.sl_color_on_mint))
    }
}

private fun LearningEvidence.label(): String = when (this) {
    LearningEvidence.STUDIED -> "Studied"
    LearningEvidence.UNDERSTOOD -> "Understood"
    LearningEvidence.MASTERED -> "Mastered"
}

private fun interruptionSummary(count: Int, seconds: Int): String {
    if (count == 0 && seconds == 0) return "None"
    return "$count · ${formatSeconds(seconds)}"
}

private fun interruptionLabel(interruption: SessionInterruption): String =
    when (interruption.reason) {
        "lost_focus" -> "Lost focus"
        "user_pause" -> "Paused"
        else -> interruption.reason.replace('_', ' ')
    }

private fun formatSeconds(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return if (safe < 60) {
        "${safe}s"
    } else {
        "${safe / 60}m ${safe % 60}s"
    }
}

private fun formatElapsed(seconds: Int, minutes: Int): String {
    val safe = if (seconds > 0) seconds else minutes.coerceAtLeast(0) * 60
    return if (safe < 60) "${safe}s" else "${safe / 60} min"
}
