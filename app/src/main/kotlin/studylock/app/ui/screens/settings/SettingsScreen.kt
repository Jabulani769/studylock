package studylock.app.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import studylock.app.AppUiState
import studylock.app.R
import studylock.academic.engine.RedesignOption
import studylock.app.BuildConfig
import studylock.app.profile.ProfilePhotoStore
import studylock.app.settings.PlanningMode
import studylock.app.settings.RedesignChoice
import studylock.app.profile.UserProfile
import studylock.app.settings.ThemePreference
import studylock.app.ui.components.CircleBadge
import studylock.app.ui.components.OrganicHeroCard
import studylock.app.ui.components.OutlinePillButton
import studylock.app.ui.components.PillButton
import studylock.app.ui.components.PrimaryActionButton
import studylock.app.ui.components.ReminderTimeSelector
import studylock.app.ui.components.ScreenCanvas
import studylock.app.ui.components.ScreenHeader
import studylock.app.ui.components.SecondaryActionButton
import studylock.app.ui.components.SectionHeading
import studylock.app.ui.components.SegmentedTabs
import studylock.app.ui.components.SoftChip
import studylock.app.ui.components.StatusChip
import studylock.app.ui.components.StudyLockCard
import studylock.app.ui.components.TintedCard
import studylock.app.ui.theme.Spacing

@Composable
fun SettingsScreen(
    state: AppUiState,
    onSetAvailabilityDay: (dayOfWeek: Int, available: Boolean) -> Unit,
    onCreateBackup: () -> Unit,
    onRestoreBackup: (String) -> Unit,
    onOpenSetup: () -> Unit,
    onOpenUsageAccess: () -> Unit,
    onOpenNotificationPolicy: () -> Unit,
    onAcknowledgeInterruption: () -> Unit,
    onSetThemePreference: (ThemePreference) -> Unit,
    onSetReminderEnabled: (Boolean) -> Unit,
    onSetReminderStartMinutes: (Int) -> Unit,
    onSetPlanningMode: (PlanningMode) -> Unit,
    onSetRedesignChoice: (RedesignChoice) -> Unit,
    onSetProfileName: (String) -> Unit,
    onPickProfilePhoto: (Uri) -> Unit,
    onClearProfilePhoto: () -> Unit,
    onOpenDocuments: () -> Unit,
    photoStore: ProfilePhotoStore
) {
    var editingProfile by remember { mutableStateOf(false) }
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> pendingPhotoUri = uri }
    var nameText by remember(state.profile.displayName, editingProfile) {
        mutableStateOf(state.profile.displayName)
    }
    val context = LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    ScreenCanvas(blobColor = colorResource(R.color.sl_color_blob)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
                .padding(bottom = Spacing.xxl)
        ) {
        ScreenHeader(title = "Settings")
        Spacer(Modifier.height(Spacing.lg))

        OrganicHeroCard(
            eyebrow = "Your profile",
            title = state.profile.displayLabel,
            subtitle = "Stored only on this phone. No account.",
            containerColor = colorResource(R.color.sl_color_hero_green),
            onColor = Color.White,
            circleColor = colorResource(R.color.sl_color_hero_green_light),
            deepCircleColor = colorResource(R.color.sl_color_hero_green_dark),
            trailing = {
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable {
                            editingProfile = true
                            photoPicker.launch("image/*")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ProfileAvatar(
                        profile = state.profile,
                        photoStore = photoStore,
                        onPickPhoto = { photoPicker.launch("image/*") }
                    )
                }
            }
        )
        if (editingProfile) {
            Spacer(Modifier.height(Spacing.md))
            StudyLockCard {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Display name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.sm))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    PillButton(
                        modifier = Modifier.weight(1f),
                        text = "Save profile",
                        onClick = {
                            onSetProfileName(nameText)
                            pendingPhotoUri?.let { onPickProfilePhoto(it) }
                            pendingPhotoUri = null
                            editingProfile = false
                        },
                        containerColor = colorResource(R.color.sl_color_hero_green),
                        contentColor = Color.White
                    )
                    OutlinePillButton(
                        modifier = Modifier.weight(1f),
                        text = "Cancel",
                        onClick = { pendingPhotoUri = null; editingProfile = false }
                    )
                }
            }
        }

        Spacer(Modifier.height(Spacing.xxl))
        SectionHeading(
            title = "Study commitment",
            supporting = "One continuous 120-minute session on each study weekday."
        )
        Spacer(Modifier.height(Spacing.md))
        StudyLockCard {
            Text(
                text = "Choose your weekdays. Weekends stay locked as rest days.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                (1..5).forEach { day ->
                    val available = state.availability
                        .firstOrNull { it.dayOfWeek == day }?.available == true &&
                        state.semester != null
                    val label = DayOfWeek.of(day)
                        .getDisplayName(TextStyle.SHORT, Locale.getDefault())
                        .take(1)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(Spacing.xs))
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (available) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable(enabled = state.semester != null) {
                                    onSetAvailabilityDay(day, !available)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (available) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(Spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                StatusChip(text = "Sat · Rest")
                StatusChip(text = "Sun · Rest")
            }
            if (state.semester == null) {
                Spacer(Modifier.height(Spacing.md))
                Text(
                    text = "Set up a semester to change these days.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(Modifier.height(Spacing.xxl))
        SectionHeading(
            title = "Appearance",
            supporting = "Choose how StudyLock looks on this phone."
        )
        Spacer(Modifier.height(Spacing.md))
        SegmentedTabs(
            labels = listOf("System", "Light", "Dark"),
            selectedIndex = ThemePreference.entries.indexOf(state.themePreference),
            onSelect = { index -> onSetThemePreference(ThemePreference.entries[index]) }
        )

        Spacer(Modifier.height(Spacing.xxl))
        SectionHeading(
            title = "Reminders",
            supporting = "A gentle weekday nudge. Weekends stay free."
        )
        Spacer(Modifier.height(Spacing.md))
        StudyLockCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Daily nudge",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = state.reminderEnabled,
                    onCheckedChange = onSetReminderEnabled
                )
            }
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = "A gentle nudge on study weekdays. Reminders are inexact and may arrive a few minutes late.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.md))
            ReminderTimeSelector(
                minutes = state.reminderStartMinutes,
                onMinutesChange = onSetReminderStartMinutes,
                compact = true
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Spacer(Modifier.height(Spacing.xs))
                TextButton(
                    onClick = { notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }
                ) {
                    Text("Allow notifications")
                }
            }
        }

        Spacer(Modifier.height(Spacing.xxl))
        SectionHeading(
            title = "Study plan",
            supporting = "You can switch approach at any time."
        )
        Spacer(Modifier.height(Spacing.md))
        StudyLockCard {
            SegmentedTabs(
                labels = listOf("Recommended", "Routine"),
                selectedIndex = PlanningMode.entries.indexOf(state.planningMode),
                onSelect = { index -> onSetPlanningMode(PlanningMode.entries[index]) }
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = if (state.planningMode == PlanningMode.RECOMMENDED) {
                    "Offers a plan redesign if your goal needs more sessions than you have."
                } else {
                    "One automatic session a day, without an exam-driven timetable."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val proposal = state.redesignProposal
            if (state.planningMode == PlanningMode.RECOMMENDED &&
                proposal != null && proposal.needed
            ) {
                Spacer(Modifier.height(Spacing.md))
                HorizontalDivider(color = MaterialTheme.colorScheme.surface)
                Spacer(Modifier.height(Spacing.md))
                Text(
                    text = "This plan needs more time",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    text = proposal.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = "About ${proposal.requiredSessions} session(s) needed, " +
                        "${proposal.availableSessions} available. Estimated topic times are " +
                        "defaults, not official requirements.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (proposal.goalAchievable && proposal.recommendedOption != RedesignOption.NONE) {
                    Spacer(Modifier.height(Spacing.md))
                    PrimaryActionButton(
                        text = "Apply recommended redesign",
                        onClick = {
                            onSetRedesignChoice(RedesignChoice.valueOf(proposal.recommendedOption.name))
                        }
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        text = "Only applies if you choose it. You can switch back any time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        text = "No automatic option closes this gap. StudyLock will not claim " +
                            "the goal is met. Consider discussing the workload with your lecturer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (state.redesignChoice != RedesignChoice.NONE) {
                    Spacer(Modifier.height(Spacing.sm))
                    SecondaryActionButton(
                        text = "Return to the standard plan",
                        onClick = { onSetRedesignChoice(RedesignChoice.NONE) }
                    )
                }
            }
        }

        Spacer(Modifier.height(Spacing.xxl))
        SectionHeading(
            title = "Privacy",
            supporting = "Local-first and offline."
        )
        Spacer(Modifier.height(Spacing.md))
        TintedCard(
            containerColor = colorResource(R.color.sl_color_hero_mint),
            contentColor = colorResource(R.color.sl_color_on_mint)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleBadge(
                    icon = Icons.Filled.Lock,
                    containerColor = Color.White,
                    contentColor = colorResource(R.color.sl_color_accent_primary)
                )
                Spacer(Modifier.width(Spacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Private by design",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorResource(R.color.sl_color_on_mint)
                    )
                    Text(
                        text = "Offline. No accounts, analytics, crash reports or sync.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorResource(R.color.sl_color_on_mint)
                    )
                }
            }
        }

        Spacer(Modifier.height(Spacing.xxl))
        SectionHeading(
            title = "Focus support",
            supporting = "Monitoring and notification quieting with honest limits."
        )
        Spacer(Modifier.height(Spacing.md))
        StudyLockCard {
            Text(
                text = state.enforcementState.name.replace('_', ' ').lowercase()
                    .replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = state.enforcementDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.md))
            Text(
                text = "During a session StudyLock notes which app is in the foreground and can silence non-alarm notifications with your permission. It does not block apps, read messages or typed text, capture your screen, or guarantee that every distraction is stopped.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.md))
            Spacer(Modifier.height(Spacing.md))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenUsageAccess() }
                    .padding(vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleBadge(
                    icon = Icons.Filled.Info,
                    containerColor = colorResource(R.color.sl_color_accent_light),
                    contentColor = colorResource(R.color.sl_color_on_mint)
                )
                Spacer(Modifier.width(Spacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Usage access",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Notes the front app",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusChip(text = "Optional")
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenNotificationPolicy() }
                    .padding(vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleBadge(
                    icon = Icons.Filled.Notifications,
                    containerColor = colorResource(R.color.sl_color_hero_peach),
                    contentColor = colorResource(R.color.sl_color_on_peach)
                )
                Spacer(Modifier.width(Spacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quiet notifications",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Do Not Disturb",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusChip(text = "Optional")
            }
            if (state.enforcementState == studylock.focus.EnforcementState.ENFORCEMENT_INTERRUPTED) {
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = "A control was revoked or interrupted. StudyLock is showing its reduced state, not a false locked state.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(Spacing.sm))
                SecondaryActionButton(
                    text = "Acknowledge and continue",
                    onClick = onAcknowledgeInterruption
                )
            }
        }

        Spacer(Modifier.height(Spacing.xxl))
        SectionHeading(
            title = "Backup",
            supporting = "Protect your records."
        )
        Spacer(Modifier.height(Spacing.md))
        StudyLockCard {
            Text(
                text = "Local backups",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = "Backups are JSON files in this app's private storage. They never leave the phone. Clearing app storage also removes them.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                PillButton(
                    modifier = Modifier.weight(1f),
                    text = "Create backup",
                    onClick = onCreateBackup,
                    containerColor = colorResource(R.color.sl_color_hero_mint),
                    contentColor = colorResource(R.color.sl_color_on_mint)
                )
                OutlinePillButton(
                    modifier = Modifier.weight(1f),
                    text = "Restore",
                    onClick = { state.backups.firstOrNull()?.let(onRestoreBackup) },
                    enabled = state.backups.isNotEmpty()
                )
            }
            if (state.backups.isEmpty()) {
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = "No backups yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                state.backups.forEach { name ->
                    TextButton(onClick = { onRestoreBackup(name) }) {
                        Text(text = "Restore ${name.removeSuffix(".json")}")
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.xxl))
        SectionHeading(
            title = "Study materials",
            supporting = "Read your documents inside StudyLock."
        )
        Spacer(Modifier.height(Spacing.md))
        StudyLockCard(modifier = Modifier.clickable(onClick = onOpenDocuments)) {
            SecondaryActionButton(
                text = "Open study materials",
                onClick = onOpenDocuments
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = "PDFs, images and plain text stay on this phone in app-private storage.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(Spacing.xxl))
        SectionHeading(title = "Setup")
        Spacer(Modifier.height(Spacing.md))
        PrimaryActionButton(
            text = "Review semester and modules",
            onClick = onOpenSetup
        )

        Spacer(Modifier.height(Spacing.xxl))
        StudyLockCard {
            Text(
                text = "StudyLock ${BuildConfig.VERSION_NAME} · first version",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Appearance: ${state.themePreference.name.lowercase()}. Device time zone: ${state.timezone}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = "Academic planning is local and deterministic. No topics, dates or exam requirements are invented.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(Spacing.xxl))
        SectionHeading(
            title = "Acknowledgments",
            supporting = "The people behind this first version."
        )
        Spacer(Modifier.height(Spacing.md))
        StudyLockCard {
            Text(
                text = "Developer",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = "Jabulani Kapherachoka",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "github.com/Jabulani769/",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Jabulani769/"))
                    )
                }
            )
        }
        Spacer(Modifier.height(Spacing.xl))
        }
    }
}

/** Avatar with a small camera affordance for changing the local photo. */
@Composable
private fun ProfileAvatar(
    profile: UserProfile,
    photoStore: ProfilePhotoStore,
    onPickPhoto: () -> Unit
) {
    val bitmap = remember(profile.photoFileName) {
        photoStore.decode(profile.photoFileName)?.asImageBitmap()
    }
    Box(modifier = Modifier.size(64.dp)) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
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
                    style = MaterialTheme.typography.headlineMedium,
                    color = colorResource(R.color.sl_color_accent_primary)
                )
            }
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .align(Alignment.BottomCenter)
                .offset(y = 9.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = onPickPhoto),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_camera),
                contentDescription = "Change profile photo",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
