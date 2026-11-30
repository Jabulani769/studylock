package studylock.app.ui.screens.onboarding

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import studylock.app.R
import studylock.app.enforcement.EnforcementController
import studylock.app.ui.components.PillButton
import studylock.app.ui.components.SoftChip
import studylock.app.ui.components.StudyLockCard
import studylock.app.ui.theme.Spacing

/**
 * Asked on the first launch, before academic setup. Every permission is
 * optional: declining only turns off the feature that needs it. Usage access
 * and Do Not Disturb are special Android accesses, so the only honest way to
 * grant them is to open the system settings screen from here.
 */
@Composable
fun FirstRunPermissionsScreen(
    enforcement: EnforcementController,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    var notificationsGranted by remember { mutableStateOf(notificationsAllowed(context)) }
    var usageGranted by remember { mutableStateOf(enforcement.usageAccessGranted()) }
    var dndGranted by remember { mutableStateOf(enforcement.notificationPolicyAccessGranted()) }

    LifecycleResumeEffect(Unit) {
        notificationsGranted = notificationsAllowed(context)
        usageGranted = enforcement.usageAccessGranted()
        dndGranted = enforcement.notificationPolicyAccessGranted()
        onPauseOrDispose { }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> notificationsGranted = granted }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
                .padding(bottom = Spacing.xl)
        ) {
            PermissionBlobCluster()
            Spacer(Modifier.height(Spacing.xl))
            Text(
                "Permissions,\nasked once",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                "Plain reasons for each. All optional. Change them anytime in Settings.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.xl))

            PermissionRow(
                icon = R.drawable.ic_bell,
                iconColor = R.color.sl_color_hero_mint,
                iconTint = R.color.sl_color_on_mint,
                title = "Notifications",
                description = "Daily reminder and timer.\nNever reads content.",
                granted = notificationsGranted,
                onAction = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
            )
            Spacer(Modifier.height(Spacing.md))
            PermissionRow(
                icon = R.drawable.ic_eye,
                iconColor = R.color.sl_color_hero_lavender,
                iconTint = R.color.sl_color_on_lavender,
                title = "Usage access",
                description = "Sees the front app, not what is inside it.",
                granted = usageGranted,
                onAction = enforcement::openUsageAccessSettings
            )
            Spacer(Modifier.height(Spacing.md))
            PermissionRow(
                icon = R.drawable.ic_moon,
                iconColor = R.color.sl_color_hero_peach,
                iconTint = R.color.sl_color_on_peach,
                title = "Do Not Disturb",
                description = "Quiets non-alarm alerts during a session.",
                granted = dndGranted,
                onAction = enforcement::openNotificationPolicySettings
            )

            Spacer(Modifier.height(Spacing.xl))
            PillButton(
                text = "Continue",
                onClick = onContinue,
                containerColor = colorResource(R.color.sl_color_hero_green),
                contentColor = Color.White
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                "Statuses refresh when you return from system settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PermissionBlobCluster() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            Modifier
                .size(210.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.sl_color_hero_green)),
            contentAlignment = Alignment.Center
        ) {
            PermissionClusterIcon(R.drawable.ic_eye, R.color.sl_color_accent_light, R.color.sl_color_on_mint)
        }
        Box(
            Modifier
                .size(96.dp)
                .offset(x = (-110).dp, y = 70.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.sl_color_hero_lavender)),
            contentAlignment = Alignment.Center
        ) {
            PermissionClusterIcon(R.drawable.ic_bell, R.color.sl_color_card, R.color.sl_color_text_primary)
        }
        Box(
            Modifier
                .size(132.dp)
                .offset(x = 120.dp, y = 96.dp)
                .clip(CircleShape)
                .background(colorResource(R.color.sl_color_hero_peach)),
            contentAlignment = Alignment.Center
        ) {
            PermissionClusterIcon(R.drawable.ic_moon, R.color.sl_color_card, R.color.sl_color_text_primary)
        }
    }
}

@Composable
private fun PermissionClusterIcon(icon: Int, background: Int, tint: Int) {
    Box(
        Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(colorResource(background)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = colorResource(tint),
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
private fun PermissionRow(
    icon: Int,
    iconColor: Int,
    iconTint: Int,
    title: String,
    description: String,
    granted: Boolean,
    onAction: () -> Unit
) {
    StudyLockCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colorResource(iconColor)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint = colorResource(iconTint),
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SoftChip(
                text = if (granted) "Allowed" else "Allow",
                containerColor = if (granted) {
                    colorResource(R.color.sl_color_hero_green)
                } else {
                    colorResource(R.color.sl_color_card_quiet)
                },
                contentColor = if (granted) Color.White else colorResource(R.color.sl_color_text_primary),
                modifier = Modifier.clickable(onClick = onAction)
            )
        }
    }
}

private fun notificationsAllowed(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
