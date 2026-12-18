package com.rork.pinevalleychurch.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rork.pinevalleychurch.SermonNotesViewModel
import com.rork.pinevalleychurch.data.Dates
import com.rork.pinevalleychurch.ui.theme.ThemeController

/**
 * Quick sermon-notes panel presented over the Bible reader.
 * Reads and writes the same SermonNotesViewModel storage used by the
 * Sermon Notes section on the Media tab, editing the note linked to the
 * currently active sermon video so both entry points stay in sync.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleNotesSheet(
    notesViewModel: SermonNotesViewModel,
    onDismiss: () -> Unit
) {
    val palette = ThemeController.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val uiState by notesViewModel.uiState.collectAsStateWithLifecycle()
    var noteId by remember { mutableStateOf(notesViewModel.uiState.value.contextNote?.id) }
    var text by remember { mutableStateOf(notesViewModel.uiState.value.contextNote?.personalNotes.orEmpty()) }

    // Handles the context note changing while the sheet is open: either the
    // remote template for this sermon just synced (our local note was merged
    // into it — keep the typed text), or the context resolved for the first
    // time (prefill).
    LaunchedEffect(uiState.contextNote?.id) {
        val incoming = uiState.contextNote ?: return@LaunchedEffect
        if (incoming.id == noteId) return@LaunchedEffect
        val loaded = noteId?.let { notesViewModel.noteById(it) }
        when {
            loaded != null -> {
                // Context switched to a different sermon note — flush pending
                // text into the old note, then load the new sermon's notes.
                if (loaded.personalNotes != text) {
                    notesViewModel.upsert(loaded.copy(personalNotes = text))
                }
                text = incoming.personalNotes
                noteId = incoming.id
            }
            noteId != null -> {
                // Our loaded local note was merged into the published template
                // for the same video — keep whatever the user typed.
                if (text.isNotEmpty() && incoming.personalNotes != text) {
                    notesViewModel.upsert(incoming.copy(personalNotes = text))
                } else {
                    text = incoming.personalNotes
                }
                noteId = incoming.id
            }
            else -> {
                // Nothing loaded yet — prefill, or push typed text into it.
                if (text.isEmpty()) {
                    text = incoming.personalNotes
                } else if (incoming.personalNotes != text) {
                    notesViewModel.upsert(incoming.copy(personalNotes = text))
                }
                noteId = incoming.id
            }
        }
    }

    fun save(value: String) {
        text = value
        val existing = noteId?.let { notesViewModel.noteById(it) }
        if (existing != null) {
            notesViewModel.upsert(existing.copy(personalNotes = value))
            return
        }
        if (value.isBlank()) return
        val current = notesViewModel.uiState.value.contextNote
        if (current != null) {
            // A linked note appeared since the sheet opened — write into it
            // instead of creating a second, disconnected note.
            noteId = current.id
            notesViewModel.upsert(current.copy(personalNotes = value))
        } else {
            // No note exists for this sermon yet — create one linked to the
            // active/live/most-recent video so it stays per-sermon.
            val created = notesViewModel.createContextNote(value)
            noteId = created.id
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Sermon Notes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            val headerNote = uiState.notes.firstOrNull { it.id == noteId } ?: uiState.contextNote
            val contextVideo = uiState.contextVideo
            if (headerNote != null) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = headerNote.title.ifEmpty { "Sermon Notes" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = buildString {
                        append(Dates.format(headerNote.date, "MMM d, yyyy"))
                        if (headerNote.speaker.isNotEmpty()) {
                            append(" · ")
                            append(headerNote.speaker)
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else if (contextVideo != null) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = contextVideo.title.ifEmpty { "Sermon Notes" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = Dates.format(contextVideo.publishedAt, "MMM d, yyyy"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = palette.earthBrown,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Personal Notes",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedTextField(
                value = text,
                onValueChange = { save(it) },
                placeholder = { Text("What is God saying to you?") },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.Sync,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "Auto-saves · Linked to this sermon · Synced with the Media tab",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
