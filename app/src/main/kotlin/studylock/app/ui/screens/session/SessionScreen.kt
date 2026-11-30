package studylock.app.ui.screens.session

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.abs
import studylock.app.AppUiState
import studylock.app.R
import studylock.app.SessionTimerService
import studylock.app.asClockString
import studylock.app.remainingSeconds
import studylock.app.ui.components.EmptyState
import studylock.app.ui.components.OutlinePillButton
import studylock.app.ui.components.PillButton
import studylock.app.ui.components.SoftChip
import studylock.app.ui.theme.Spacing
import studylock.focus.FocusSession
import studylock.focus.SessionState

@Composable
fun SessionScreen(
    state: AppUiState,
    onClose: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onLostFocus: () -> Unit,
    onEndEarly: () -> Unit,
    onOpenSummary: () -> Unit,
    clockTick: StateFlow<Pair<Long, Long>>
) {
    // The tick is collected inside the countdown ring only; the buttons and
    // static explanations are not recomposed every second during a session.
    var showAttentionReset by remember { mutableStateOf(false) }
    var exitStep by remember { mutableIntStateOf(0) }
    var emergencyStep by remember { mutableIntStateOf(0) }
    var puzzleAnswer by remember { mutableStateOf("") }
    var puzzleError by remember { mutableStateOf(false) }
    val session = state.activeSession
    // Deterministic per session: no random source, no stored puzzle state.
    val puzzle = remember(session?.id) {
        val seed = abs(session?.id?.hashCode() ?: 0)
        (seed % 7 + 3) to (seed % 5 + 3)
    }
    val context = LocalContext.current

    LaunchedEffect(session?.id, session?.state) {
        when (session?.state) {
            SessionState.ACTIVE -> SessionTimerService.start(context)
            SessionState.PAUSED -> SessionTimerService.stop(context)
            else -> Unit
        }
    }

    LaunchedEffect(state.lastSummary) {
        if (state.lastSummary != null) onOpenSummary()
    }

    // The session screen is deliberately dark in both themes: it is the calm,
    // low-stimulation place the user stays for 120 minutes.
    Box(modifier = Modifier.fillMaxSize().background(colorResource(R.color.sl_color_session_canvas))) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 100.dp, y = (-170).dp)
                .size(300.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.sl_color_session_rust))
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-140).dp, y = 140.dp)
                .size(280.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.sl_color_session_green))
        )
        if (session == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Spacing.lg),
                verticalArrangement = Arrangement.Center
            ) {
                EmptyState(
                    title = "No active session",
                    body = "Start a session from Today when you are ready."
                )
            }
        } else {
            val module = state.module(session.moduleId)
            val topic = state.topic(session.moduleId, session.topicId)
            val darkText = Color.White
            val mutedText = Color.White.copy(alpha = 0.72f)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.xl, vertical = Spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    CircleActionButton(
                        icon = Icons.Filled.Close,
                        label = "Back to today",
                        showLabel = false,
                        containerColor = Color.White.copy(alpha = 0.12f),
                        contentColor = darkText,
                        size = 52.dp,
                        onClick = onClose
                    )
                    Surface(
                        shape = CircleShape,
                        color = colorResource(R.color.sl_color_hero_green)
                    ) {
                        Text(
                            text = if (session.state == SessionState.PAUSED) "Paused" else "In progress",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(
                                horizontal = Spacing.lg, vertical = Spacing.sm
                            )
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.xl))
                Text(
                    text = module?.code ?: module?.name ?: "Study session",
                    style = MaterialTheme.typography.labelLarge,
                    color = mutedText
                )
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    text = topic?.title ?: "Continue your session",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    color = darkText
                )
                Spacer(Modifier.height(Spacing.xl))

                SessionCountdownRing(
                    session = session,
                    clockTick = clockTick,
                    fallbackWallMillis = state.timestampMillis,
                    fallbackMonotonicMillis = state.monotonicMillis
                )

                Spacer(Modifier.height(Spacing.xl))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleActionButton(
                        icon = Icons.Filled.Info,
                        label = "I lost focus",
                        containerColor = Color.White.copy(alpha = 0.12f),
                        contentColor = darkText,
                        enabled = session.state == SessionState.ACTIVE,
                        onClick = {
                            onLostFocus()
                            showAttentionReset = true
                        }
                    )
                    if (session.state == SessionState.PAUSED) {
                        ResumeButton(onClick = onResume)
                    } else {
                        CircleActionButton(
                            icon = null,
                            label = "Pause",
                            containerColor = colorResource(R.color.sl_color_accent_light),
                            contentColor = colorResource(R.color.sl_color_on_mint),
                            size = 96.dp,
                            onClick = onPause
                        )
                    }
                    CircleActionButton(
                        icon = Icons.Filled.Close,
                        label = "End early",
                        containerColor = Color.White.copy(alpha = 0.12f),
                        contentColor = darkText,
                        onClick = { exitStep = 1 }
                    )
                }

                Spacer(Modifier.height(Spacing.xl))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = Color.White.copy(alpha = 0.07f)
                ) {
                    Column(Modifier.padding(Spacing.lg)) {
                        if (state.leftAppCount > 0) {
                            Text(
                                text = "Stepped away ${state.leftAppCount} time(s)",
                                style = MaterialTheme.typography.titleMedium,
                                color = darkText
                            )
                            Spacer(Modifier.height(Spacing.xs))
                        }
                        Text(
                            text = "The timer records time spent, not proof of learning.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = mutedText
                        )
                        Spacer(Modifier.height(Spacing.sm))
                        TextButton(onClick = { emergencyStep = 1 }) {
                            Text(
                                text = "Emergency exit · two taps",
                                color = colorResource(R.color.sl_color_hero_peach)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(Spacing.xl))
            }
        }
    }

    if (showAttentionReset) {
        SessionDialog(
            icon = Icons.Filled.Info,
            iconBackground = colorResource(R.color.sl_color_hero_mint),
            iconTint = colorResource(R.color.sl_color_on_mint),
            title = "Lost focus? That is okay",
            onDismiss = { showAttentionReset = false }
        ) {
            Text(
                "Your progress is saved and nothing restarts. Take a moment, then pick up where you left off.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.78f)
            )
            Spacer(Modifier.height(Spacing.md))
            Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.12f)) {
                Text(
                    "Paused at ${session?.let { (it.targetMinutes * 60L - it.remainingSeconds(state.timestampMillis, state.monotonicMillis)) / 60L } ?: 0} min",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                )
            }
            Spacer(Modifier.height(Spacing.lg))
            PillButton(
                text = "Resume now",
                onClick = { showAttentionReset = false; onResume() },
                containerColor = colorResource(R.color.sl_color_hero_mint),
                contentColor = colorResource(R.color.sl_color_on_mint)
            )
            Spacer(Modifier.height(Spacing.sm))
            OutlinePillButton(text = "Stay paused", onClick = { showAttentionReset = false })
        }
    }

    if (exitStep > 0) {
        SessionDialog(
            icon = Icons.Filled.Close,
            iconBackground = colorResource(R.color.sl_color_hero_lavender),
            iconTint = colorResource(R.color.sl_color_on_lavender),
            title = "End session early?",
            onDismiss = {
                exitStep = 0
                puzzleAnswer = ""
                puzzleError = false
            }
        ) {
            if (exitStep == 1) {
                Text(
                    "Your recorded time is kept and nothing is lost. You can continue on another study day.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Spacer(Modifier.height(Spacing.lg))
                OutlinePillButton(text = "End session", onClick = { exitStep = 2 })
                Spacer(Modifier.height(Spacing.sm))
                PillButton(
                    text = "Keep going",
                    onClick = { exitStep = 0 },
                    containerColor = colorResource(R.color.sl_color_hero_mint),
                    contentColor = colorResource(R.color.sl_color_on_mint)
                )
            } else {
                Text(
                    "One quick sum to confirm you mean it.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Spacer(Modifier.height(Spacing.lg))
                Surface(shape = RoundedCornerShape(20.dp), color = Color.White.copy(alpha = 0.12f)) {
                    Text(
                        "${puzzle.first} + ${puzzle.second} = ?",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth().padding(Spacing.lg),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(Spacing.md))
                OutlinedTextField(
                    value = puzzleAnswer,
                    onValueChange = {
                        puzzleAnswer = it
                        puzzleError = false
                    },
                    label = { Text("Your answer") },
                    singleLine = true,
                    isError = puzzleError,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (puzzleError) {
                    Text("Not quite. Try again.", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(Spacing.md))
                OutlinePillButton(
                    text = "Confirm and end",
                    onClick = {
                        if (puzzleAnswer.trim().toIntOrNull() == puzzle.first + puzzle.second) {
                            exitStep = 0
                            puzzleAnswer = ""
                            puzzleError = false
                            onEndEarly()
                        } else {
                            puzzleError = true
                        }
                    }
                )
                Spacer(Modifier.height(Spacing.sm))
                PillButton(
                    text = "Keep going",
                    onClick = {
                        exitStep = 0
                        puzzleAnswer = ""
                        puzzleError = false
                    },
                    containerColor = colorResource(R.color.sl_color_hero_mint),
                    contentColor = colorResource(R.color.sl_color_on_mint)
                )
            }
        }
    }

    if (emergencyStep > 0) {
        SessionDialog(
            icon = Icons.Filled.Info,
            iconBackground = colorResource(R.color.sl_color_hero_peach),
            iconTint = colorResource(R.color.sl_color_on_peach),
            title = "Emergency exit",
            onDismiss = { emergencyStep = 0 }
        ) {
            Text(
                "Recorded time is kept. Emergency calls and essential phone functions stay available. No puzzle, just two taps.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.78f)
            )
            Spacer(Modifier.height(Spacing.md))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SoftChip(
                    text = "Tap 1 of 2",
                    containerColor = colorResource(R.color.sl_color_hero_peach),
                    contentColor = colorResource(R.color.sl_color_on_peach)
                )
                Spacer(Modifier.width(Spacing.sm))
                Text("Confirm below", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
            }
            Spacer(Modifier.height(Spacing.lg))
            PillButton(
                text = "Confirm exit",
                onClick = {
                    if (emergencyStep == 1) emergencyStep = 2
                    else {
                        emergencyStep = 0
                        onEndEarly()
                    }
                },
                containerColor = colorResource(R.color.sl_color_hero_peach),
                contentColor = colorResource(R.color.sl_color_on_peach)
            )
            Spacer(Modifier.height(Spacing.sm))
            OutlinePillButton(text = "Stay in session", onClick = { emergencyStep = 0 })
        }
    }
}

@Composable
private fun SessionDialog(
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    title: String,
    onDismiss: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = colorResource(R.color.sl_color_session_surface),
            shadowElevation = 24.dp
        ) {
            Column(modifier = Modifier.padding(Spacing.xl)) {
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(iconBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.height(Spacing.lg))
                Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Spacer(Modifier.height(Spacing.sm))
                content()
            }
        }
    }
}

@Composable
private fun CircleActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 72.dp,
    enabled: Boolean = true,
    showLabel: Boolean = true,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = containerColor,
            enabled = enabled,
            onClick = onClick,
            modifier = Modifier.size(size)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = contentColor,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    // Pause: two bars, drawn locally because material-icons-core
                    // does not ship a pause glyph. No new dependency.
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            Modifier
                                .size(width = 8.dp, height = 30.dp)
                                .clip(CircleShape)
                                .background(contentColor)
                        )
                        Box(
                            Modifier
                                .size(width = 8.dp, height = 30.dp)
                                .clip(CircleShape)
                                .background(contentColor)
                        )
                    }
                }
            }
        }
        if (showLabel) {
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun ResumeButton(onClick: () -> Unit) {
    CircleActionButton(
        icon = Icons.Filled.PlayArrow,
        label = "Resume",
        containerColor = colorResource(R.color.sl_color_accent_light),
        contentColor = colorResource(R.color.sl_color_on_mint),
        size = 96.dp,
        onClick = onClick
    )
}

/**
 * The one-second tick is collected here, so only the ring recomposes while
 * the 120-minute session runs. The rest of the screen stays composed.
 */
@Composable
private fun SessionCountdownRing(
    session: FocusSession,
    clockTick: StateFlow<Pair<Long, Long>>,
    fallbackWallMillis: Long,
    fallbackMonotonicMillis: Long
) {
    val tick by clockTick.collectAsStateWithLifecycle()
    val nowMillis = if (tick.first == 0L) fallbackWallMillis else tick.first
    val monotonicMillis = if (tick.second == 0L) fallbackMonotonicMillis else tick.second
    val remaining = session.remainingSeconds(nowMillis, monotonicMillis)
    val elapsed = session.targetMinutes * 60L - remaining
    val progress = if (session.targetMinutes > 0) {
        (elapsed.toFloat() / (session.targetMinutes * 60L)).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(modifier = Modifier.size(300.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
            color = colorResource(R.color.sl_color_session_accent),
            trackColor = Color.White.copy(alpha = 0.12f),
            strokeWidth = 14.dp,
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        // A small white thumb marks the exact progress point, as in the reference.
        val angle = (-90f + 360f * progress) * kotlin.math.PI.toFloat() / 180f
        Box(
            Modifier
                .offset(
                    x = (136.dp.value * kotlin.math.cos(angle)).dp,
                    y = (136.dp.value * kotlin.math.sin(angle)).dp
                )
                .size(18.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = remaining.asClockString(),
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = "of ${session.targetMinutes} min",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.75f)
            )
        }
    }
}
