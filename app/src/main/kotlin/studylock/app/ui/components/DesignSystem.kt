package studylock.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import studylock.app.ui.theme.Spacing

/**
 * The shared visual language of the Nov-29 redesign: an off-white canvas with
 * a restrained tinted circle bleeding in from the top-right corner. It is kept
 * small enough to sit behind the header only and never stretches over cards.
 */
@Composable
fun ScreenCanvas(
    blobColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 120.dp, y = (-180).dp)
                .size(280.dp)
                .clip(CircleShape)
                .background(blobColor)
        )
        content()
    }
}

/** Uppercase eyebrow + heavy title used at the top of every redesigned screen. */
@Composable
fun ScreenHeader(
    title: String,
    eyebrow: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            if (eyebrow != null) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Spacing.xs))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(Spacing.sm))
            trailing()
        }
    }
}

/** Circular icon button used for header actions (edit, profile, back, menu). */
@Composable
fun HeaderIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 48.dp
) {
    Surface(
        modifier = modifier.size(size).clickable(onClick = onClick),
        shape = CircleShape,
        color = containerColor,
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(22.dp))
        }
    }
}

/**
 * Hero with the irregular silhouette from the reference: one strongly rounded
 * bottom-left corner, softer corners elsewhere, and two overlapping circles.
 */
@Composable
fun OrganicHeroCard(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    containerColor: Color,
    onColor: Color,
    circleColor: Color,
    deepCircleColor: Color,
    modifier: Modifier = Modifier,
    titleStyle: TextStyle? = null,
    trailing: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(186.dp)
            .clip(
                RoundedCornerShape(
                    topStart = 28.dp,
                    topEnd = 28.dp,
                    bottomStart = 92.dp,
                    bottomEnd = 28.dp
                )
            )
            .background(containerColor)
    ) {
        Box(
            modifier = Modifier
                .size(210.dp)
                .offset(x = 218.dp, y = (-104).dp)
                .clip(CircleShape)
                .background(circleColor)
        )
        Box(
            modifier = Modifier
                .size(176.dp)
                .offset(x = 262.dp, y = 96.dp)
                .clip(CircleShape)
                .background(deepCircleColor)
        )
        Column(
            modifier = Modifier
                .padding(start = Spacing.xl, top = Spacing.xl, bottom = Spacing.sm)
                .fillMaxWidth(0.82f)
        ) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = onColor.copy(alpha = 0.86f)
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = title,
                style = titleStyle ?: MaterialTheme.typography.displaySmall,
                color = onColor
            )
            if (subtitle != null) {
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = onColor.copy(alpha = 0.92f)
                )
            }
            if (footer != null) {
                Spacer(Modifier.height(Spacing.md))
                footer()
            }
        }
        if (trailing != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = Spacing.xl, top = Spacing.md)
            ) {
                trailing()
            }
        }
    }
}

/** Hero used by Academics: a horizontal row of figures, no heading text. */
@Composable
fun StatsHeroCard(
    stats: List<Pair<String, String>>,
    containerColor: Color,
    onColor: Color,
    circleColor: Color,
    deepCircleColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(
                RoundedCornerShape(
                    topStart = 28.dp,
                    topEnd = 28.dp,
                    bottomStart = 88.dp,
                    bottomEnd = 28.dp
                )
            )
            .background(containerColor)
    ) {
        Box(
            Modifier
                .size(190.dp)
                .offset(x = 210.dp, y = (-96).dp)
                .clip(CircleShape)
                .background(circleColor)
        )
        Box(
            Modifier
                .size(150.dp)
                .offset(x = 250.dp, y = 88.dp)
                .clip(CircleShape)
                .background(deepCircleColor)
        )
        Row(
            modifier = Modifier
                .padding(start = Spacing.xl, top = Spacing.xl)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xl)
        ) {
            stats.forEach { (value, label) ->
                Column {
                    Text(value, style = MaterialTheme.typography.displaySmall, color = onColor)
                    Text(label, style = MaterialTheme.typography.bodyMedium, color = onColor)
                }
            }
        }
    }
}

/** Soft pill chip with a semantic background from the reference palette. */
@Composable
fun SoftChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
        )
    }
}

/** Full-width pill button. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(Spacing.touchTarget),
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(Spacing.sm))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Outlined full-width pill button. */
@Composable
fun OutlinePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    outlineColor: Color = MaterialTheme.colorScheme.outline,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(Spacing.touchTarget),
        enabled = enabled,
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, outlineColor)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = contentColor)
    }
}

/** Week strip: weekday circles, peach/rust weekend circles and a highlighted today. */
@Composable
fun WeekStrip(
    today: LocalDate?,
    modifier: Modifier = Modifier,
    selectedColor: Color,
    onSelectedColor: Color,
    weekendColor: Color,
    onWeekendColor: Color,
    weekdayColor: Color,
    onWeekdayColor: Color
) {
    if (today == null) return
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val labels = listOf("M", "T", "W", "T", "F", "S", "S")
    Row(modifier = modifier, horizontalArrangement = Arrangement.SpaceBetween) {
        labels.forEachIndexed { index, label ->
            val date = monday.plusDays(index.toLong())
            val weekend = index >= 5
            val selected = date == today
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = onWeekdayColor
                )
                Spacer(Modifier.height(Spacing.xs))
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                selected -> selectedColor
                                weekend -> weekendColor
                                else -> weekdayColor
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = when {
                            selected -> onSelectedColor
                            weekend -> onWeekendColor
                            else -> onWeekdayColor
                        }
                    )
                }
            }
        }
    }
}

/** Circular progress ring with centred content, used on Today and the session. */
@Composable
fun ProgressRing(
    progress: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 9.dp,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.matchParentSize(),
            color = color,
            trackColor = trackColor,
            strokeWidth = strokeWidth
        )
        content()
    }
}

/** Two-column tinted statistic tile. */
@Composable
fun StatTile(
    value: String,
    label: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(136.dp),
        shape = RoundedCornerShape(24.dp),
        color = containerColor
    ) {
        Column(Modifier.padding(Spacing.lg)) {
            if (icon != null) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.height(Spacing.sm))
            }
            Text(value, style = MaterialTheme.typography.displaySmall, color = contentColor)
            Text(label, style = MaterialTheme.typography.bodyMedium, color = contentColor)
        }
    }
}

/** Segmented step indicator used in onboarding. */
@Composable
fun StepSegments(
    count: Int,
    current: Int,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        repeat(count) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(if (index <= current) color else trackColor)
            )
        }
    }
}

/** A single weekday circle used by Settings and Setup. */
@Composable
fun WeekdayCircle(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    selectedColor: Color,
    onSelectedColor: Color,
    unselectedColor: Color,
    onUnselectedColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(if (selected) selectedColor else unselectedColor)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = if (selected) onSelectedColor else onUnselectedColor
        )
    }
}

/** Compact title used on detail screens where a back arrow is present. */
@Composable
fun DetailHeader(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    backIcon: ImageVector,
    surfaceColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        HeaderIconButton(icon = backIcon, label = "Back", onClick = onBack, containerColor = surfaceColor, contentColor = contentColor)
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = contentColor, textAlign = TextAlign.Center)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (action != null) {
            action()
        } else {
            Spacer(Modifier.size(48.dp))
        }
    }
}
