package com.rork.pinevalleychurch.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rork.pinevalleychurch.SermonNotesUiState
import com.rork.pinevalleychurch.SermonNotesViewModel
import com.rork.pinevalleychurch.data.Dates
import com.rork.pinevalleychurch.data.model.SermonNote
import com.rork.pinevalleychurch.data.model.SermonNoteRow
import com.rork.pinevalleychurch.data.model.displaySpeaker
import com.rork.pinevalleychurch.data.model.displayTitle
import com.rork.pinevalleychurch.data.model.formattedDate
import com.rork.pinevalleychurch.data.model.hasBlanks
import com.rork.pinevalleychurch.data.model.monthKey
import com.rork.pinevalleychurch.data.model.scriptureSummary
import com.rork.pinevalleychurch.ui.components.AppCard
import com.rork.pinevalleychurch.ui.theme.ThemeController

/**
 * Sermon Notes home: "This Week" card driven by the live-page matching
 * logic, a browse-by-month archive of published notes from the church
 * `sermon_notes` table, and the user's own saved notes.
 */
@Composable
fun SermonNotesScreen(navController: NavController, notesViewModel: SermonNotesViewModel) {
    val uiState by notesViewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        ScreenHeader(title = "Sermon Notes", onBack = { navController.popBackStack() })

        Column(
            verticalArrangement = Arrangement.spacedBy(28.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            ThisWeekSection(
                uiState = uiState,
                onOpenNote = { row -> navController.navigate("sermonNoteDetail/${row.id}") }
            )

            ArchiveSection(
                uiState = uiState,
                onOpenNote = { row -> navController.navigate("sermonNoteDetail/${row.id}") },
                onRetry = { notesViewModel.refresh() }
            )

            MyNotesSection(
                uiState = uiState,
                onOpenNote = { note -> navController.navigate("noteEditor/${note.id}") }
            )
        }
    }
}

@Composable
private fun ThisWeekSection(
    uiState: SermonNotesUiState,
    onOpenNote: (SermonNoteRow) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NotesSectionHeader(icon = Icons.Filled.AutoAwesome, title = "This Week's Notes")

        val current = uiState.contextPublishedNote
        when {
            current != null -> ThisWeekCard(row = current, onClick = { onOpenNote(current) })
            uiState.isLoadingRemote && uiState.publishedRows.isEmpty() -> {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(20.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
            else -> {
                Text(
                    text = "No sermon notes available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ThisWeekCard(row: SermonNoteRow, onClick: () -> Unit) {
    val palette = ThemeController.palette
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(colors = listOf(NoteNavy, NoteNavyDeep)))
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = row.formattedDate(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            if (row.hasBlanks()) {
                NotesBadge()
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = row.displayTitle(),
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            if (row.displaySpeaker().isNotEmpty()) {
                Text(
                    text = row.displaySpeaker(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        if (row.scriptureSummary().isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = row.scriptureSummary(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = "Tap to open notes",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
internal fun NotesBadge() {
    val palette = ThemeController.palette
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(palette.gold)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = null,
            tint = NoteNavyDeep,
            modifier = Modifier.size(10.dp)
        )
        Text(
            text = "NOTES",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = NoteNavyDeep
        )
    }
}

@Composable
private fun ArchiveSection(
    uiState: SermonNotesUiState,
    onOpenNote: (SermonNoteRow) -> Unit,
    onRetry: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NotesSectionHeader(icon = Icons.Filled.Archive, title = "Browse by Month")

        when {
            uiState.publishedRows.isEmpty() && uiState.isLoadingRemote -> {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(20.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
            uiState.publishedRows.isEmpty() && uiState.remoteError != null -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Couldn't load sermon notes.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    TextButton(onClick = onRetry) {
                        Text(
                            text = "Try again",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NoteNavy
                        )
                    }
                }
            }
            uiState.publishedRows.isEmpty() -> {
                Text(
                    text = "No sermon notes available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(20.dp)
                )
            }
            else -> {
                val groups = remember(uiState.publishedRows) {
                    uiState.publishedRows
                        .groupBy { it.monthKey().ifEmpty { "Undated" } }
                        .map { (month, rows) ->
                            month to rows.sortedByDescending { Dates.parseIso(it.date) ?: 0L }
                        }
                        .sortedByDescending { (_, rows) ->
                            Dates.parseIso(rows.firstOrNull()?.date) ?: 0L
                        }
                }

                groups.forEach { (month, rows) ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = month,
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = NoteNavy,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        rows.forEach { row ->
                            ArchiveCard(row = row, onClick = { onOpenNote(row) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchiveCard(row: SermonNoteRow, onClick: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = row.displayTitle(),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (row.hasBlanks()) {
                NotesBadge()
            }
        }

        val subtitle = listOf(row.displaySpeaker(), row.formattedDate())
            .filter { it.isNotEmpty() }
            .joinToString(" · ")
        if (subtitle.isNotEmpty()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (row.scriptureSummary().isNotEmpty()) {
            Text(
                text = row.scriptureSummary(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MyNotesSection(
    uiState: SermonNotesUiState,
    onOpenNote: (SermonNote) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NotesSectionHeader(icon = Icons.Filled.Edit, title = "My Notes")

        if (uiState.pastNotes.isEmpty()) {
            AppCard(modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                Text(
                    text = "Notes you take during a sermon will appear here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            AppCard(modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                Column {
                    uiState.pastNotes.forEachIndexed { index, note ->
                        PastNoteRow(note = note, onClick = { onOpenNote(note) })
                        if (index < uiState.pastNotes.size - 1) {
                            HorizontalDivider(modifier = Modifier.padding(start = 76.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesSectionHeader(icon: ImageVector, title: String) {
    val palette = ThemeController.palette
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.gold,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun PastNoteRow(note: SermonNote, onClick: () -> Unit) {
    val palette = ThemeController.palette
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.gold.copy(alpha = 0.14f))
        ) {
            Text(
                text = Dates.format(note.date, "MMM"),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = NoteNavy
            )
            Text(
                text = Dates.format(note.date, "d"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = note.title.ifEmpty { "Untitled Sermon" },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = listOf(note.speaker, note.scriptureSummary)
                .filter { it.isNotEmpty() }
                .joinToString(" · ")
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
    }
}
