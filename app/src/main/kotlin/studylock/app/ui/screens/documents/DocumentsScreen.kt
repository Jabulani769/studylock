package studylock.app.ui.screens.documents

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import studylock.app.AppUiState
import studylock.app.R
import studylock.app.documents.DocumentType
import studylock.app.ui.components.DetailHeader
import studylock.app.ui.components.OrganicHeroCard
import studylock.app.ui.components.SoftChip
import studylock.app.ui.components.StudyLockCard
import studylock.app.ui.theme.Spacing

@Composable
fun DocumentsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onImport: (Uri) -> Unit,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) onImport(uri) }
    var menuOpen by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.lg, vertical = Spacing.lg)
                    .padding(bottom = 96.dp)
            ) {
                DetailHeader(
                    title = "Study materials",
                    onBack = onBack,
                    backIcon = Icons.AutoMirrored.Filled.KeyboardArrowLeft
                )
                Spacer(Modifier.height(Spacing.lg))
                OrganicHeroCard(
                    eyebrow = "Private to this phone",
                    title = "Files stay in app storage. Nothing is uploaded and documents are left out of backups.",
                    titleStyle = MaterialTheme.typography.bodyLarge,
                    containerColor = colorResource(R.color.sl_color_hero_green),
                    onColor = Color.White,
                    circleColor = colorResource(R.color.sl_color_hero_green_light),
                    deepCircleColor = colorResource(R.color.sl_color_hero_green_dark)
                )
                Spacer(Modifier.height(Spacing.md))
                SoftChip(
                    text = "Up to 25 MB each",
                    containerColor = colorResource(R.color.sl_color_card_quiet),
                    contentColor = colorResource(R.color.sl_color_text_primary)
                )
                Spacer(Modifier.height(Spacing.xl))
                Text("Your files", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(Spacing.md))

                if (state.documents.isEmpty()) {
                    StudyLockCard {
                        Text("No documents yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            "Import a study document to read it here. Your place is remembered.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    state.documents.forEach { document ->
                        StudyLockCard {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(colorResource(fileTint(document.type))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(fileIcon(document.type)),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(Modifier.width(Spacing.md))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(document.displayName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "${document.type.name} · ${
                                            if (document.type == DocumentType.PDF) "page ${document.lastPosition + 1}"
                                            else "position ${document.lastPosition + 1}"
                                        }",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                SoftChip(
                                    text = "Read",
                                    containerColor = colorResource(R.color.sl_color_hero_mint),
                                    contentColor = colorResource(R.color.sl_color_on_mint),
                                    modifier = Modifier.clickable { onOpen(document.id) }
                                )
                                Spacer(Modifier.width(Spacing.sm))
                                Icon(
                                    painter = painterResource(R.drawable.ic_remove),
                                    contentDescription = "Remove ${document.displayName}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clickable { onDelete(document.id) }
                                )
                            }
                        }
                        Spacer(Modifier.height(Spacing.md))
                    }
                }
            }

            AddMenu(
                expanded = menuOpen,
                onToggle = { menuOpen = !menuOpen },
                onPick = { menuOpen = false; picker.launch("*/*") }
            )
        }
    }
}

@Composable
private fun AddMenu(expanded: Boolean, onToggle: () -> Unit, onPick: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
        Column(
            modifier = Modifier
                .padding(end = Spacing.lg, bottom = 96.dp)
                .width(250.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + scaleIn(initialScale = 0.8f),
                exit = fadeOut() + scaleOut(targetScale = 0.8f)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    AddMenuItem("PDF document", "Slides, papers, scans", R.drawable.ic_file, R.color.sl_color_hero_peach, onPick)
                    AddMenuItem("Image", "Photos of boards or notes", R.drawable.ic_image, R.color.sl_color_hero_lavender, onPick)
                    AddMenuItem("Text file", "Plain .txt notes", R.drawable.ic_text, R.color.sl_color_hero_mint, onPick)
                    Text(
                        "Up to 25 MB each",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = Spacing.sm)
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onToggle),
                shape = RoundedCornerShape(20.dp),
                color = colorResource(R.color.sl_color_hero_green),
                shadowElevation = 10.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (expanded) Icons.Filled.Close else Icons.Filled.Add,
                        contentDescription = if (expanded) "Close add menu" else "Add document",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AddMenuItem(
    title: String,
    subtitle: String,
    icon: Int,
    tint: Int,
    onClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Surface(shape = RoundedCornerShape(20.dp), color = colorResource(R.color.sl_color_card), shadowElevation = 6.dp) {
            Column(
                modifier = Modifier
                    .width(178.dp)
                    .clickable(onClick = onClick)
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(colorResource(tint))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        }
    }
}

private fun fileTint(type: DocumentType): Int = when (type) {
    DocumentType.PDF -> R.color.sl_color_hero_peach
    DocumentType.IMAGE -> R.color.sl_color_hero_lavender
    DocumentType.TEXT -> R.color.sl_color_hero_mint
}

private fun fileIcon(type: DocumentType): Int = when (type) {
    DocumentType.PDF -> R.drawable.ic_file
    DocumentType.IMAGE -> R.drawable.ic_image
    DocumentType.TEXT -> R.drawable.ic_text
}
