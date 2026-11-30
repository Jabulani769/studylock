package studylock.app.ui.components

import android.app.Activity
import android.app.TimePickerDialog
import android.content.ContextWrapper
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import studylock.app.reminders.ReminderTime
import studylock.app.ui.theme.Spacing

/**
 * One compact row that opens the platform time picker. Used by both onboarding
 * and Settings so the reminder has the same interaction everywhere.
 *
 * The platform dialog is used because the pinned Compose Material 3 version
 * does not yet provide TimePickerDialog. It must be given the real Activity:
 * MainActivity replaces LocalContext with a configuration context so colours
 * follow the manual theme, and a dialog shown from that context throws
 * BadTokenException. Only one dialog is ever shown, so rapid taps are safe.
 */
@Composable
fun ReminderTimeSelector(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    label: String = "Reminder time",
    compact: Boolean = false
) {
    val context = LocalContext.current
    val owner = LocalActivityResultRegistryOwner.current
    val activityContext = owner as? Activity
        ?: generateSequence(context) { (it as? ContextWrapper)?.baseContext }
            .filterIsInstance<Activity>()
            .firstOrNull()
        ?: context

    var dialog by remember { mutableStateOf<TimePickerDialog?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            dialog?.dismiss()
            dialog = null
        }
    }

    val onClick = {
        if (dialog == null) {
            TimePickerDialog(
                activityContext,
                { _, hour, minute -> onMinutesChange(hour * 60 + minute) },
                minutes / 60,
                minutes % 60,
                true
            ).apply {
                setOnDismissListener { dialog = null }
                dialog = this
                // A finishing activity can still reject a window; never crash.
                runCatching { show() }.onFailure { dialog = null }
            }
        }
    }
    if (compact) {
        Button(
            onClick = onClick,
            shape = CircleShape,
            modifier = Modifier.height(44.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(ReminderTime.format(minutes))
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("$label: ${ReminderTime.format(minutes)}")
            Spacer(Modifier.width(Spacing.sm))
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Change reminder time",
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
