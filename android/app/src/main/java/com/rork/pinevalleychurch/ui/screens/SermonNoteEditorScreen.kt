package com.rork.pinevalleychurch.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rork.pinevalleychurch.SermonNotesViewModel
import com.rork.pinevalleychurch.data.Dates
import com.rork.pinevalleychurch.data.model.FillInBlank
import com.rork.pinevalleychurch.data.model.ScripturePassage
import com.rork.pinevalleychurch.data.model.SermonNote
import com.rork.pinevalleychurch.ui.components.AppCard
import com.rork.pinevalleychurch.ui.components.FillablePrompt
import com.rork.pinevalleychurch.ui.theme.ThemeController

@Composable
fun SermonNoteEditorScreen(
    navController: NavController,
    notesViewModel: SermonNotesViewModel,
    noteId: String
) {
    val palette = ThemeController.palette
    val context = LocalContext.current
    val initial = remember(noteId) { notesViewModel.noteById(noteId) }
    var note by remember(noteId) { mutableStateOf(initial ?: SermonNote(id = noteId)) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    fun update(transform: (SermonNote) -> SermonNote) {
        note = transform(note)
        notesViewModel.upsert(note)
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = note.title.ifEmpty { "Notes" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText(note))
                }
                runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share Notes")) }
            }) {
                Icon(Icons.Filled.Share, contentDescription = "Share Notes")
            }
            IconButton(onClick = { showDeleteConfirm = true }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFD32F2F))
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Header card
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    FieldLabel("Sermon Title")
                    if (note.isRemoteTemplate) {
                        Text(
                            text = note.title.ifEmpty { "Untitled Sermon" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        EditorTextField(
                            value = note.title,
                            placeholder = "Untitled Sermon",
                            onValueChange = { value -> update { it.copy(title = value) } }
                        )
                    }
                    HorizontalDivider()
                    FieldLabel("Speaker")
                    if (note.isRemoteTemplate) {
                        Text(
                            text = note.speaker.ifEmpty { "—" },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        EditorTextField(
                            value = note.speaker,
                            placeholder = "Speaker name",
                            onValueChange = { value -> update { it.copy(speaker = value) } }
                        )
                    }
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FieldLabel("Date")
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = Dates.format(note.date, "MMM d, yyyy"),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (note.isRemoteTemplate) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = palette.pineLight,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Synced from Pine Valley",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Scripture card
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    CardTitle(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        tint = palette.pineLight,
                        title = if (note.scriptures.size > 1) "Scriptures" else "Scripture"
                    )
                    if (note.isRemoteTemplate) {
                        if (note.scriptures.isEmpty()) {
                            Text(text = "—", style = MaterialTheme.typography.bodyLarge)
                        } else {
                            note.scriptures.forEachIndexed { idx, passage ->
                                if (idx > 0) HorizontalDivider()
                                ScripturePassageRow(passage)
                            }
                        }
                    } else {
                        EditorTextField(
                            value = note.scriptures.firstOrNull()?.reference.orEmpty(),
                            placeholder = "e.g. John 3:16",
                            onValueChange = { value ->
                                update { n ->
                                    val updated = if (n.scriptures.isEmpty()) {
                                        listOf(ScripturePassage(reference = value))
                                    } else {
                                        n.scriptures.mapIndexed { i, s ->
                                            if (i == 0) s.copy(reference = value) else s
                                        }
                                    }
                                    n.copy(scriptures = updated)
                                }
                            }
                        )
                    }
                }
            }

            // Fill in the blanks
            if (note.blanks.isNotEmpty()) {
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        CardTitle(icon = Icons.Filled.Edit, tint = palette.gold, title = "Fill in the Blanks")
                        note.blanks.forEachIndexed { idx, blank ->
                            if (idx > 0) HorizontalDivider()
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(palette.gold)
                                    )
                                    if (note.isRemoteTemplate) {
                                        FillablePrompt(
                                            prompt = blank.prompt.ifEmpty { "" },
                                            answer = blank.answer,
                                            onAnswerChange = { value ->
                                                update { n ->
                                                    n.copy(blanks = n.blanks.mapIndexed { i, b ->
                                                        if (i == idx) b.copy(answer = value) else b
                                                    })
                                                }
                                            },
                                            textStyle = MaterialTheme.typography.bodyMedium
                                        )
                                    } else {
                                        EditorTextField(
                                            value = blank.prompt,
                                            placeholder = "Prompt (optional)",
                                            onValueChange = { value ->
                                                update { n ->
                                                    n.copy(blanks = n.blanks.mapIndexed { i, b ->
                                                        if (i == idx) b.copy(prompt = value) else b
                                                    })
                                                }
                                            }
                                        )
                                    }
                                }
                                if (blank.verseRef.isNotEmpty()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(start = 28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = palette.pineLight,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = blank.verseRef,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = palette.pineLight
                                        )
                                    }
                                }
                                if (!note.isRemoteTemplate) {
                                    EditorTextField(
                                        value = blank.answer,
                                        placeholder = "Your answer",
                                        onValueChange = { value ->
                                            update { n ->
                                                n.copy(blanks = n.blanks.mapIndexed { i, b ->
                                                    if (i == idx) b.copy(answer = value) else b
                                                })
                                            }
                                        }
                                    )
                                }
                            }
                        }
                        if (!note.isRemoteTemplate) {
                            AddBlankButton { update { it.copy(blanks = it.blanks + FillInBlank()) } }
                        }
                    }
                }
            } else if (!note.isRemoteTemplate) {
                AppCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { update { it.copy(blanks = it.blanks + FillInBlank()) } }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircle,
                            contentDescription = null,
                            tint = palette.gold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Add Fill-in-the-Blank",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            LongFieldCard(
                title = "Key Points",
                icon = Icons.AutoMirrored.Filled.List,
                tint = palette.pineLight,
                value = note.keyPoints,
                placeholder = "Main ideas from today's message...",
                onValueChange = { value -> update { it.copy(keyPoints = value) } }
            )
            LongFieldCard(
                title = "Personal Notes",
                icon = Icons.Filled.Edit,
                tint = palette.earthBrown,
                value = note.personalNotes,
                placeholder = "What is God saying to you?",
                onValueChange = { value -> update { it.copy(personalNotes = value) } }
            )
            LongFieldCard(
                title = "Prayer Response",
                icon = Icons.Filled.AutoAwesome,
                tint = palette.gold,
                value = note.prayerResponse,
                placeholder = "How will you respond in prayer?",
                onValueChange = { value -> update { it.copy(prayerResponse = value) } }
            )
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete these notes?") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    notesViewModel.delete(noteId)
                    navController.popBackStack()
                }) { Text("Delete", color = Color(0xFFD32F2F)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ScripturePassageRow(passage: ScripturePassage) {
    val palette = ThemeController.palette
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = passage.reference.ifEmpty { "Scripture" },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (passage.translation.isNotEmpty()) {
                Text(
                    text = passage.translation,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.pineLight,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.pineLight.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        if (passage.text.isNotEmpty()) {
            Text(
                text = passage.text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FieldLabel(label: String) {
    Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun CardTitle(icon: ImageVector, tint: Color, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun EditorTextField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun AddBlankButton(onClick: () -> Unit) {
    val palette = ThemeController.palette
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(4.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.AddCircle,
            contentDescription = null,
            tint = palette.gold,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "Add Blank",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = palette.gold
        )
    }
}

@Composable
private fun LongFieldCard(
    title: String,
    icon: ImageVector,
    tint: Color,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(18.dp)
        ) {
            CardTitle(icon = icon, tint = tint, title = title)
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder) },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp)
            )
        }
    }
}

private fun shareText(note: SermonNote): String {
    val lines = mutableListOf<String>()
    lines.add("✦ ${note.title.ifEmpty { "Sermon Notes" }}")
    if (note.speaker.isNotEmpty()) lines.add("Speaker: ${note.speaker}")
    lines.add("Date: ${Dates.format(note.date, "MMMM d, yyyy")}")
    if (note.scriptureSummary.isNotEmpty()) lines.add("Scripture: ${note.scriptureSummary}")
    lines.add("")
    val filled = note.blanks.filter { it.prompt.isNotEmpty() || it.answer.isNotEmpty() }
    if (filled.isNotEmpty()) {
        lines.add("— Key Ideas —")
        filled.forEach { blank ->
            val prompt = blank.prompt.ifEmpty { "•" }
            val ref = if (blank.verseRef.isEmpty()) "" else " (${blank.verseRef})"
            lines.add("$prompt ${blank.answer}$ref")
        }
        lines.add("")
    }
    if (note.keyPoints.isNotEmpty()) {
        lines.add("— Key Points —")
        lines.add(note.keyPoints)
        lines.add("")
    }
    if (note.personalNotes.isNotEmpty()) {
        lines.add("— Personal Notes —")
        lines.add(note.personalNotes)
        lines.add("")
    }
    if (note.prayerResponse.isNotEmpty()) {
        lines.add("— Prayer Response —")
        lines.add(note.prayerResponse)
        lines.add("")
    }
    lines.add("Shared from Pine Valley Church app")
    return lines.joinToString("\n")
}
