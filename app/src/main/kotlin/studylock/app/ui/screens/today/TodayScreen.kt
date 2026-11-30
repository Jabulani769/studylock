package studylock.app.ui.screens.today

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import studylock.app.AppUiState
import studylock.app.NextAssignment
import studylock.app.R
import studylock.app.TodayState
import studylock.app.asClockString
import studylock.app.profile.ProfilePhotoStore
import studylock.app.profile.UserProfile
import studylock.app.remainingSeconds
import studylock.app.settings.RedesignChoice
import studylock.app.ui.components.EmptyState
import studylock.app.ui.components.HeaderIconButton
import studylock.app.ui.components.OrganicHeroCard
import studylock.app.ui.components.OutlinePillButton
import studylock.app.ui.components.PillButton
import studylock.app.ui.components.ProgressRing
import studylock.app.ui.components.ScreenCanvas
import studylock.app.ui.components.ScreenHeader
import studylock.app.ui.components.SoftChip
import studylock.app.ui.components.StatTile
import studylock.app.ui.components.StudyLockCard
import studylock.app.ui.components.TintedCard
import studylock.app.ui.components.WeekStrip
import studylock.app.ui.theme.Spacing
import studylock.focus.FocusSession
import studylock.focus.SessionState

@Composable
fun TodayScreen(
    state: AppUiState,
    onStartSession: () -> Unit,
    onResumeSession: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenAcademics: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSummary: () -> Unit,
    clockTick: StateFlow<Pair<Long, Long>>,
    photoStore: ProfilePhotoStore
) {
    val dateText = state.todayDate?.format(
        DateTimeFormatter.ofPattern("EEEE · d MMM", Locale.getDefault())
    )?.uppercase(Locale.getDefault())

    val today = state.today
    val greeting = when (today) {
        TodayState.NeedsSemester, TodayState.NeedsModules, TodayState.NeedsTopics -> "Let us get\nstarted"
        is TodayState.Unavailable -> "Nothing today"
        is TodayState.RestDay -> "Enjoy your\nrest day"
        is TodayState.Active -> "Keep going,\n${state.profile.displayLabel.trim().ifBlank { "Student" }}"
        else -> greetingFor(state.profile.displayLabel)
    }
    val eyebrow = if (today is TodayState.NeedsSemester ||
        today is TodayState.NeedsModules || today is TodayState.NeedsTopics
    ) "WELCOME" else dateText

    val heroMinutes = when (today) {
        is TodayState.Planned -> today.plan.requiredMinutes
        is TodayState.Active -> today.session.targetMinutes
        else -> 120
    }
    val heroProgress = if (today is TodayState.Active) {
        val session = today.session
        if (session.targetMinutes > 0) {
            (session.elapsedActiveMinutes.toFloat() / session.targetMinutes).coerceIn(0f, 1f)
        } else 0f
    } else 0f

    ScreenCanvas(blobColor = colorResource(R.color.sl_color_blob)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
                .padding(bottom = Spacing.xxl)
        ) {
            ScreenHeader(
                eyebrow = eyebrow,
                title = greeting,
                trailing = {
                    HeaderIconButton(
                        icon = Icons.Filled.Person,
                        label = "Profile and settings",
                        onClick = onOpenSettings,
                        containerColor = colorResource(R.color.sl_color_accent_light),
                        contentColor = colorResource(R.color.sl_color_on_mint)
                    )
                }
            )
            Spacer(Modifier.height(Spacing.lg))

            WeekStrip(
                today = state.todayDate,
                modifier = Modifier.fillMaxWidth(),
                selectedColor = colorResource(R.color.sl_color_day_selected),
                onSelectedColor = Color.White,
                weekendColor = colorResource(R.color.sl_color_day_weekend),
                onWeekendColor = colorResource(R.color.sl_color_on_peach),
                weekdayColor = colorResource(R.color.sl_color_card),
                onWeekdayColor = colorResource(R.color.sl_color_text_primary)
            )
            Spacer(Modifier.height(Spacing.lg))

            when (today) {
                TodayState.NeedsSemester, TodayState.NeedsModules, TodayState.NeedsTopics -> {
                    OrganicHeroCard(
                        eyebrow = "One clear plan",
                        title = "Let us set it up",
                        subtitle = "Four quick steps and Today will tell you what to do.",
                        containerColor = colorResource(R.color.sl_color_hero_green),
                        onColor = colorResource(R.color.sl_color_on_green),
                        circleColor = colorResource(R.color.sl_color_hero_green_light),
                        deepCircleColor = colorResource(R.color.sl_color_hero_green_dark)
                    )
                    Spacer(Modifier.height(Spacing.lg))
                    SetupChecklist(state = state)
                    Spacer(Modifier.height(Spacing.lg))
                    PillButton(
                        text = "Set up my plan",
                        onClick = onOpenSetup,
                        containerColor = colorResource(R.color.sl_color_hero_green),
                        contentColor = colorResource(R.color.sl_color_on_green)
                    )
                    Spacer(Modifier.height(Spacing.md))
                    OutlinePillButton(text = "Look around first", onClick = onOpenAcademics)
                    Spacer(Modifier.height(Spacing.lg))
                    DataReadinessCard(state)
                }

                is TodayState.Unavailable -> {
                    val dayName = state.todayDate?.dayOfWeek
                        ?.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())
                        ?: "Today"
                    OrganicHeroCard(
                        eyebrow = "Nothing scheduled",
                        title = "A free $dayName",
                        subtitle = "$dayName is not one of your study days.",
                        containerColor = colorResource(R.color.sl_color_hero_lavender),
                        onColor = colorResource(R.color.sl_color_on_lavender),
                        circleColor = colorResource(R.color.sl_color_hero_lavender_light),
                        deepCircleColor = colorResource(R.color.sl_color_hero_lavender)
                    )
                    Spacer(Modifier.height(Spacing.lg))
                    if (today.next != null) {
                        NextSessionCard(today.next)
                        Spacer(Modifier.height(Spacing.lg))
                    }
                    StudyLockCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(colorResource(R.color.sl_color_hero_mint)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_tab_today),
                                    contentDescription = null,
                                    tint = colorResource(R.color.sl_color_on_mint),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(Spacing.md))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Want to study today?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "Add $dayName to your study days.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            SoftChip(
                                text = "Change",
                                containerColor = colorResource(R.color.sl_color_card_quiet),
                                contentColor = colorResource(R.color.sl_color_text_primary),
                                modifier = Modifier.clip(CircleShape).clickableCompat(onOpenSettings)
                            )
                        }
                    }
                }

                is TodayState.RestDay -> {
                    OrganicHeroCard(
                        eyebrow = "Rest day",
                        title = "Recharge",
                        subtitle = "Rest is part of the plan. Nothing is scheduled today.",
                        containerColor = colorResource(R.color.sl_color_hero_peach),
                        onColor = colorResource(R.color.sl_color_on_peach),
                        circleColor = colorResource(R.color.sl_color_hero_peach),
                        deepCircleColor = colorResource(R.color.sl_color_hero_rust)
                    )
                    Spacer(Modifier.height(Spacing.lg))
                    if (today.next != null) {
                        NextSessionCard(today.next)
                        Spacer(Modifier.height(Spacing.lg))
                    }
                    val week = weekStats(state)
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        StatTile(
                            modifier = Modifier.weight(1f),
                            value = week.first.toString(),
                            label = "sessions finished this week",
                            containerColor = colorResource(R.color.sl_color_hero_mint),
                            contentColor = colorResource(R.color.sl_color_on_mint)
                        )
                        StatTile(
                            modifier = Modifier.weight(1f),
                            value = "${week.second / 60}h",
                            label = "recorded · not a streak",
                            containerColor = colorResource(R.color.sl_color_hero_lavender),
                            contentColor = colorResource(R.color.sl_color_on_lavender)
                        )
                    }
                    Spacer(Modifier.height(Spacing.lg))
                    TintedCard(
                        containerColor = colorResource(R.color.sl_color_hero_lavender),
                        contentColor = colorResource(R.color.sl_color_on_lavender)
                    ) {
                        Text(
                            "Weekends stay locked",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorResource(R.color.sl_color_on_lavender)
                        )
                        Text(
                            "You can change study days in Settings.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.sl_color_on_lavender)
                        )
                    }
                }

                is TodayState.Planned -> {
                    OrganicHeroCard(
                        eyebrow = "One clear plan",
                        title = "$heroMinutes min",
                        subtitle = "a day. One topic, no choices.",
                        containerColor = colorResource(R.color.sl_color_hero_green),
                        onColor = colorResource(R.color.sl_color_on_green),
                        circleColor = colorResource(R.color.sl_color_hero_green_light),
                        deepCircleColor = colorResource(R.color.sl_color_hero_green_dark),
                        trailing = {
                            ProgressRing(
                                progress = 0f,
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.28f),
                                modifier = Modifier.size(88.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("0", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text("of $heroMinutes", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                    )
                    Spacer(Modifier.height(Spacing.lg))
                    val moduleWithTopics = state.modules.firstOrNull {
                        it.module.id == today.plan.module.id
                    }
                    val position = moduleWithTopics?.topics?.indexOfFirst {
                        it.id == today.plan.topic.id
                    }?.let { index ->
                        if (index >= 0) "Topic ${index + 1} of ${moduleWithTopics.topics.size}" else null
                    }
                    NextUpCard(
                        moduleName = today.plan.module.code ?: today.plan.module.name,
                        moduleFullName = today.plan.module.name,
                        topicTitle = today.plan.topic.title,
                        requiredMinutes = today.plan.requiredMinutes,
                        topicPosition = position,
                        slot = today.plan.slot,
                        slotsToday = today.plan.slotsToday,
                        onStartSession = onStartSession
                    )
                    Spacer(Modifier.height(Spacing.lg))
                    TintedCard(
                        containerColor = colorResource(R.color.sl_color_hero_lavender),
                        contentColor = colorResource(R.color.sl_color_on_lavender)
                    ) {
                        Text(
                            "Why this topic?",
                            style = MaterialTheme.typography.titleLarge,
                            color = colorResource(R.color.sl_color_on_lavender)
                        )
                        Spacer(Modifier.height(Spacing.md))
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = colorResource(R.color.sl_color_on_lavender),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(Spacing.md))
                            Text(
                                text = today.plan.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorResource(R.color.sl_color_on_lavender),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(Spacing.lg))
                    DataReadinessCard(state)
                }

                is TodayState.Active -> {
                    ActiveSessionHero(
                        session = today.session,
                        moduleName = state.module(today.session.moduleId)?.let { it.code ?: it.name }
                            ?: "Study session",
                        topicTitle = state.topic(today.session.moduleId, today.session.topicId)?.title,
                        clockTick = clockTick,
                        fallbackWallMillis = state.timestampMillis,
                        fallbackMonotonicMillis = state.monotonicMillis,
                        onResumeSession = onResumeSession,
                        leftAppCount = state.leftAppCount
                    )
                }
            }

            if (state.lastSummary != null) {
                Spacer(Modifier.height(Spacing.lg))
                SessionRecordedCard(onOpenSummary = onOpenSummary)
            }

            val proposal = state.redesignProposal
            if (proposal != null && proposal.needed && state.redesignChoice == RedesignChoice.NONE) {
                Spacer(Modifier.height(Spacing.lg))
                TintedCard(
                    containerColor = colorResource(R.color.sl_color_hero_peach),
                    contentColor = colorResource(R.color.sl_color_on_peach)
                ) {
                    Text(
                        text = if (proposal.goalAchievable) {
                            "Your plan may need a different shape"
                        } else {
                            "This goal may not fit the time available"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colorResource(R.color.sl_color_on_peach)
                    )
                    Text(
                        text = proposal.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorResource(R.color.sl_color_on_peach)
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    OutlinePillButton(
                        text = "Review planning options",
                        onClick = onOpenSettings,
                        contentColor = colorResource(R.color.sl_color_on_peach),
                        outlineColor = colorResource(R.color.sl_color_on_peach).copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}

private fun Modifier.clickableCompat(onClick: () -> Unit): Modifier =
    this.clickable(onClick = onClick)

@Composable
private fun SetupChecklist(state: AppUiState) {
    val steps = listOf(
        "Semester" to "Year and label",
        "Modules" to "Name and code",
        "Availability" to "Study days and reminder",
        "Topics" to "Add from outlines in Academics"
    )
    val done = listOf(
        state.semester != null,
        state.modules.isNotEmpty(),
        true,
        state.modules.any { it.topics.isNotEmpty() }
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
        color = colorResource(R.color.sl_color_card),
        shadowElevation = 4.dp
    ) {
        Column(Modifier.padding(Spacing.lg)) {
            steps.forEachIndexed { index, (title, subtitle) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (done[index]) colorResource(R.color.sl_color_hero_green)
                                else colorResource(R.color.sl_color_card_quiet)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            (index + 1).toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (done[index]) Color.White else colorResource(R.color.sl_color_text_primary)
                        )
                    }
                    Spacer(Modifier.width(Spacing.md))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (index == 0) {
                        SoftChip(
                            text = "Next",
                            containerColor = colorResource(R.color.sl_color_card_quiet),
                            contentColor = colorResource(R.color.sl_color_text_primary)
                        )
                    }
                }
                if (index != steps.lastIndex) Spacer(Modifier.height(Spacing.md))
            }
        }
    }
}

@Composable
private fun NextUpCard(
    moduleName: String,
    moduleFullName: String,
    topicTitle: String,
    requiredMinutes: Int,
    topicPosition: String?,
    slot: Int,
    slotsToday: Int,
    onStartSession: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
        color = colorResource(R.color.sl_color_card),
        shadowElevation = 6.dp
    ) {
        Column(Modifier.padding(Spacing.xl)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SoftChip(
                    text = moduleName,
                    containerColor = colorResource(R.color.sl_color_card_quiet),
                    contentColor = colorResource(R.color.sl_color_text_primary)
                )
                if (topicPosition != null) {
                    Spacer(Modifier.width(Spacing.sm))
                    SoftChip(
                        text = topicPosition,
                        containerColor = colorResource(R.color.sl_color_card_quiet),
                        contentColor = colorResource(R.color.sl_color_text_primary)
                    )
                }
            }
            Spacer(Modifier.height(Spacing.md))
            Text(
                text = topicTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = "$moduleFullName · $requiredMinutes min",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.lg))
            PillButton(
                text = if (slotsToday > 1) "Start session $slot of $slotsToday ($requiredMinutes min)" else "Start session",
                onClick = onStartSession,
                icon = Icons.Filled.PlayArrow,
                containerColor = colorResource(R.color.sl_color_hero_green),
                contentColor = colorResource(R.color.sl_color_on_green)
            )
        }
    }
}

@Composable
private fun ActiveSessionHero(
    session: FocusSession,
    moduleName: String,
    topicTitle: String?,
    clockTick: StateFlow<Pair<Long, Long>>,
    fallbackWallMillis: Long,
    fallbackMonotonicMillis: Long,
    onResumeSession: () -> Unit,
    leftAppCount: Int
) {
    OrganicHeroCard(
        eyebrow = "Session running",
        title = CountdownText(
            session = session,
            clockTick = clockTick,
            fallbackWallMillis = fallbackWallMillis,
            fallbackMonotonicMillis = fallbackMonotonicMillis
        ),
        subtitle = "left of ${session.targetMinutes} min",
        containerColor = colorResource(R.color.sl_color_hero_green),
        onColor = colorResource(R.color.sl_color_on_green),
        circleColor = colorResource(R.color.sl_color_hero_green_light),
        deepCircleColor = colorResource(R.color.sl_color_hero_green_dark),
        trailing = {
            ProgressRing(
                progress = if (session.targetMinutes > 0) {
                    (session.elapsedActiveMinutes.toFloat() / session.targetMinutes).coerceIn(0f, 1f)
                } else 0f,
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.28f),
                modifier = Modifier.size(88.dp)
            ) {
                Text(
                    "${(if (session.targetMinutes > 0) session.elapsedActiveMinutes * 100 / session.targetMinutes else 0)}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
        }
    )
    Spacer(Modifier.height(Spacing.lg))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
        color = colorResource(R.color.sl_color_card),
        shadowElevation = 6.dp
    ) {
        Column(Modifier.padding(Spacing.xl)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SoftChip(
                    text = moduleName,
                    containerColor = colorResource(R.color.sl_color_card_quiet),
                    contentColor = colorResource(R.color.sl_color_text_primary)
                )
                Spacer(Modifier.width(Spacing.sm))
                SoftChip(
                    text = if (session.state == SessionState.PAUSED) "Paused" else "In progress",
                    containerColor = colorResource(R.color.sl_color_hero_green).copy(alpha = 0.16f),
                    contentColor = colorResource(R.color.sl_color_hero_green)
                )
            }
            Spacer(Modifier.height(Spacing.md))
            Text(
                text = topicTitle ?: "Continue your session",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(Spacing.lg))
            PillButton(
                text = "Resume session",
                onClick = onResumeSession,
                icon = Icons.Filled.PlayArrow,
                containerColor = colorResource(R.color.sl_color_hero_green),
                contentColor = colorResource(R.color.sl_color_on_green)
            )
        }
    }
    Spacer(Modifier.height(Spacing.lg))
    TintedCard(
        containerColor = colorResource(R.color.sl_color_hero_lavender),
        contentColor = colorResource(R.color.sl_color_on_lavender)
    ) {
        Text(
            if (leftAppCount > 0) "Stepped away $leftAppCount time${if (leftAppCount == 1) "" else "s"}"
            else "Stay with one topic",
            style = MaterialTheme.typography.titleMedium,
            color = colorResource(R.color.sl_color_on_lavender)
        )
        Text(
            "The timer keeps running in your notification while you are away.",
            style = MaterialTheme.typography.bodyMedium,
            color = colorResource(R.color.sl_color_on_lavender)
        )
    }
    Spacer(Modifier.height(Spacing.lg))
    TintedCard(
        containerColor = colorResource(R.color.sl_color_hero_peach),
        contentColor = colorResource(R.color.sl_color_on_peach)
    ) {
        Text("Reminder", style = MaterialTheme.typography.titleMedium, color = colorResource(R.color.sl_color_on_peach))
        Text(
            "Time recorded is time spent, not proof of learning.",
            style = MaterialTheme.typography.bodyMedium,
            color = colorResource(R.color.sl_color_on_peach)
        )
    }
}

/** Isolated so the one-second tick does not recompose the whole Today screen. */
@Composable
private fun CountdownText(
    session: FocusSession,
    clockTick: StateFlow<Pair<Long, Long>>,
    fallbackWallMillis: Long,
    fallbackMonotonicMillis: Long
): String {
    val tick by clockTick.collectAsStateWithLifecycle()
    val nowMillis = if (tick.first == 0L) fallbackWallMillis else tick.first
    val monotonicMillis = if (tick.second == 0L) fallbackMonotonicMillis else tick.second
    return session.remainingSeconds(nowMillis, monotonicMillis).asClockString()
}

@Composable
private fun NextSessionCard(next: NextAssignment) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
        color = colorResource(R.color.sl_color_card),
        shadowElevation = 6.dp
    ) {
        Column(Modifier.padding(Spacing.xl)) {
            Text(
                "NEXT SESSION",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                next.topic.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                "${next.module.code ?: next.module.name} · ${
                    next.date.format(DateTimeFormatter.ofPattern("EEEE d MMM", Locale.getDefault()))
                } · 120 min",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SoftChip(
                    text = next.module.code ?: next.module.name,
                    containerColor = colorResource(R.color.sl_color_card_quiet),
                    contentColor = colorResource(R.color.sl_color_text_primary)
                )
            }
        }
    }
}

@Composable
private fun SessionRecordedCard(onOpenSummary: () -> Unit) {
    Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
        color = colorResource(R.color.sl_color_card),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Session recorded", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("Open it to review what you recorded.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SoftChip(
                text = "View",
                containerColor = colorResource(R.color.sl_color_hero_green),
                contentColor = Color.White,
                modifier = Modifier.clickableCompat(onOpenSummary)
            )
        }
    }
}

@Composable
private fun DataReadinessCard(state: AppUiState) {
    val topicCount = state.modules.sumOf { it.topics.size }
    val readiness = academicReadiness(
        hasSemester = state.semester != null,
        hasModules = state.modules.isNotEmpty(),
        hasTopics = topicCount > 0,
        hasExams = state.exams.isNotEmpty(),
        hasExamDates = state.exams.any { it.exam.dateTime != null }
    )
    TintedCard(
        containerColor = colorResource(R.color.sl_color_hero_peach),
        contentColor = colorResource(R.color.sl_color_on_peach)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Data readiness", style = MaterialTheme.typography.titleMedium, color = colorResource(R.color.sl_color_on_peach))
            Text(readiness.label, style = MaterialTheme.typography.titleMedium, color = colorResource(R.color.sl_color_on_peach))
        }
        Spacer(Modifier.height(Spacing.sm))
        LinearProgressIndicator(
            progress = { readiness.readyCount / readiness.totalCount.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = colorResource(R.color.sl_color_hero_rust),
            trackColor = Color.White.copy(alpha = 0.6f)
        )
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = if (readiness.missing.isEmpty()) {
                "Everything you have entered is ready for planning."
            } else {
                "Still missing: ${readiness.missing.joinToString(", ")}."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colorResource(R.color.sl_color_on_peach)
        )
    }
}

private fun weekStats(state: AppUiState): Pair<Int, Int> {
    val zone = runCatching { ZoneId.of(state.timezone) }.getOrDefault(ZoneId.systemDefault())
    val today = state.todayDate ?: LocalDate.now(zone)
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val inWeek = state.history.filter { session ->
        val end = session.endTime ?: return@filter false
        !end.atZone(zone).toLocalDate().isBefore(monday) &&
            !end.atZone(zone).toLocalDate().isAfter(today)
    }
    return inWeek.count { it.state == SessionState.COMPLETED } to
        inWeek.sumOf { it.elapsedActiveMinutes }
}

/** A neutral greeting derived from the user's own name, never invented. */
private fun greetingFor(displayLabel: String): String {
    val name = displayLabel.trim()
    return if (name.isEmpty() || name == "Student") {
        "Good morning,"
    } else {
        "Good morning,\n$name"
    }
}

@Composable
private fun ProfileAvatar(profile: UserProfile, photoStore: ProfilePhotoStore) {
    val bitmap = remember(profile.photoFileName) {
        photoStore.decode(profile.photoFileName)?.asImageBitmap()
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        } else {
            Text(
                text = profile.initial,
                style = MaterialTheme.typography.titleLarge,
                color = colorResource(R.color.sl_color_on_mint)
            )
        }
    }
}
