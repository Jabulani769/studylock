package studylock.app.ui.screens.progress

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import studylock.app.AppUiState
import studylock.app.R
import studylock.app.ui.components.DetailRow
import studylock.app.ui.components.EmptyState
import studylock.app.ui.components.ProgressRing
import studylock.app.ui.components.ScreenCanvas
import studylock.app.ui.components.ScreenHeader
import studylock.app.ui.components.SectionHeading
import studylock.app.ui.components.SoftChip
import studylock.app.ui.components.StatTile
import studylock.app.ui.components.StatusChip
import studylock.app.ui.components.StudyLockCard
import studylock.app.ui.theme.Spacing
import studylock.focus.FocusSession
import studylock.focus.LearningEvidence
import studylock.focus.SessionState

@Composable
fun ProgressScreen(
    state: AppUiState,
    onOpenSummary: (FocusSession) -> Unit
) {
    val recorded = state.history
        .filter {
            it.state == SessionState.COMPLETED ||
                it.state == SessionState.EARLY_EXIT ||
                it.state == SessionState.INTERRUPTED
        }
        .sortedByDescending { it.endTime ?: it.lastUpdated }
    val completedCount = recorded.count { it.state == SessionState.COMPLETED }
    val totalMinutes = recorded.sumOf { it.elapsedActiveMinutes }

    ScreenCanvas(blobColor = colorResource(R.color.sl_color_blob)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
                .padding(bottom = Spacing.xxl)
        ) {
            ScreenHeader(
                eyebrow = "Weekly overview",
                title = "Progress",
                trailing = {
                    SoftChip(
                        text = "Weekly ▾",
                        containerColor = colorResource(R.color.sl_color_card_quiet),
                        contentColor = colorResource(R.color.sl_color_text_primary)
                    )
                }
            )
            Spacer(Modifier.height(Spacing.lg))

            if (recorded.isEmpty()) {
                EmptyState(
                    title = "No sessions recorded yet",
                    body = "After your first focus session, its time and interruptions appear here. Nothing is counted as mastered from time alone."
                )
            } else {
                WeeklyOverviewCard(recorded, state)
                Spacer(Modifier.height(Spacing.md))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    StatTile(
                        modifier = Modifier.weight(1f),
                        containerColor = colorResource(R.color.sl_color_hero_mint),
                        contentColor = colorResource(R.color.sl_color_on_mint),
                        value = completedCount.toString(),
                        label = "Finished sessions",
                        icon = Icons.Filled.CheckCircle
                    )
                    StatTile(
                        modifier = Modifier.weight(1f),
                        containerColor = colorResource(R.color.sl_color_hero_lavender),
                        contentColor = colorResource(R.color.sl_color_on_lavender),
                        value = "${totalMinutes / 60}h ${totalMinutes % 60}m",
                        label = "Recorded time",
                        icon = Icons.Filled.Info
                    )
                }
                Spacer(Modifier.height(Spacing.xl))

                Text("Recent sessions", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(Spacing.md))
                StudyLockCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    recorded.take(6).forEachIndexed { index, session ->
                        SessionHistoryRow(
                            session = session,
                            state = state,
                            onClick = { onOpenSummary(session) }
                        )
                        if (index != minOf(recorded.size, 6) - 1) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = Spacing.lg),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }

                val assessments = state.learningEvents
                    .filter { it.eventType == "ASSESSMENT" }
                    .takeLast(1)
                if (assessments.isNotEmpty()) {
                    val event = assessments.first()
                    val correct = event.evidence?.substringBefore("/")?.toIntOrNull()
                    val total = event.evidence?.substringAfter("/")?.toIntOrNull()
                    val topicTitle = state.modules.flatMap { it.topics }
                        .firstOrNull { it.id == event.topicId }?.title ?: "Topic"
                    Spacer(Modifier.height(Spacing.lg))
                    StudyLockCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProgressRing(
                                progress = if (correct != null && total != null && total > 0) correct.toFloat() / total else 0f,
                                color = colorResource(R.color.sl_color_hero_lavender),
                                trackColor = colorResource(R.color.sl_color_card_quiet),
                                modifier = Modifier.size(56.dp),
                                strokeWidth = 6.dp
                            ) {
                                Text(
                                    event.evidence ?: "—",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.width(Spacing.md))
                            Column {
                                Text("Last recall check", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text("${topicTitle}. Time is not proof of understanding.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyOverviewCard(recorded: List<FocusSession>, state: AppUiState) {
    val zone = runCatching { ZoneId.of(state.timezone) }.getOrDefault(ZoneId.systemDefault())
    val minutesByDay = IntArray(7)
    recorded.forEach { session ->
        val end = session.endTime ?: return@forEach
        val index = end.atZone(zone).dayOfWeek.value - 1
        if (index in minutesByDay.indices) {
            minutesByDay[index] += session.elapsedActiveMinutes
        }
    }
    val total = minutesByDay.sum()
    val max = minutesByDay.maxOrNull()?.coerceAtLeast(1) ?: 1
    val todayIndex = state.todayDate?.dayOfWeek?.value?.minus(1) ?: -1

    StudyLockCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${total / 60}h ${total % 60}m",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "recorded this week",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusChip(text = "Not a streak")
        }
        Spacer(Modifier.height(Spacing.lg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            val labels = listOf("M", "T", "W", "T", "F", "S", "S")
            minutesByDay.forEachIndexed { index, minutes ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (minutes > 0) {
                        Text(
                            text = "${minutes}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(Spacing.xs))
                    }
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height((minutes.toFloat() / max * 120f).dp.coerceAtLeast(4.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (index == todayIndex) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primaryContainer
                            )
                    )
                    Spacer(Modifier.height(Spacing.xs))
                    Text(
                        text = labels[index],
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    value: String,
    label: String
) {
    Card(
        modifier = modifier,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = containerColor
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(Modifier.padding(Spacing.lg)) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.height(Spacing.md))
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                color = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor
            )
        }
    }
}

@Composable
private fun SessionHistoryRow(
    session: FocusSession,
    state: AppUiState,
    onClick: () -> Unit
) {
    val module = state.module(session.moduleId)
    val topic = state.topic(session.moduleId, session.topicId)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    colorResource(
                        if (module?.code?.startsWith("MA") == true) R.color.sl_color_hero_lavender
                        else R.color.sl_color_hero_mint
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                module?.code?.take(2)?.uppercase(Locale.getDefault()) ?: "SL",
                style = MaterialTheme.typography.titleMedium,
                color = colorResource(R.color.sl_color_on_mint)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = topic?.title ?: "Session",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = session.endTime?.let { instant ->
                    val zone = runCatching { ZoneId.of(state.timezone) }.getOrDefault(ZoneId.systemDefault())
                    instant.atZone(zone).format(
                        DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault())
                    )
                } ?: "Time not recorded",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${session.elapsedActiveMinutes} min",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SoftChip(
            text = stateLabel(session.state),
            containerColor = colorResource(R.color.sl_color_card_quiet),
            contentColor = colorResource(R.color.sl_color_text_primary)
        )
    }
}

private fun stateLabel(state: SessionState): String = when (state) {
    SessionState.COMPLETED -> "Completed"
    SessionState.EARLY_EXIT -> "Ended early"
    SessionState.INTERRUPTED -> "Interrupted"
    SessionState.PAUSED -> "Paused"
    SessionState.ACTIVE -> "In progress"
    SessionState.IDLE -> "Not started"
}

private fun LearningEvidence.label(): String = when (this) {
    LearningEvidence.STUDIED -> "Studied"
    LearningEvidence.UNDERSTOOD -> "Understood"
    LearningEvidence.MASTERED -> "Mastered"
}

private fun formatSeconds(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return if (safe < 60) "${safe}s" else "${safe / 60}m ${safe % 60}s"
}
