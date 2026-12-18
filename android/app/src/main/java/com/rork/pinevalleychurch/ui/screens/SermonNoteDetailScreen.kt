package com.rork.pinevalleychurch.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rork.pinevalleychurch.SermonNotesViewModel
import com.rork.pinevalleychurch.data.model.BlankScriptureView
import com.rork.pinevalleychurch.data.model.ParsedScriptureView
import com.rork.pinevalleychurch.data.model.RenderedBlank
import com.rork.pinevalleychurch.data.model.SermonNoteRow
import com.rork.pinevalleychurch.data.model.displaySeries
import com.rork.pinevalleychurch.data.model.displaySpeaker
import com.rork.pinevalleychurch.data.model.displayTitle
import com.rork.pinevalleychurch.data.model.formattedDate
import com.rork.pinevalleychurch.data.model.linkedVideoId
import com.rork.pinevalleychurch.data.model.mainScriptures
import com.rork.pinevalleychurch.data.model.renderedBlanks
import com.rork.pinevalleychurch.ui.components.FillablePrompt
import com.rork.pinevalleychurch.ui.components.YouTubeEmbedView
import com.rork.pinevalleychurch.ui.theme.ThemeController

// Sermon Notes brand colors — navy & gold, independent of the palette picker
// so the notes archive keeps a consistent, print-like identity.
internal val NoteNavy = Color(0xFF131C33)
internal val NoteNavyDeep = Color(0xFF0D1221)

/**
 * Detail view for a published `sermon_notes` row: navy/gold serif design,
 * Main Scripture section, and fill-in-the-blanks with per-blank Reveal.
 * Personal notes stay available through the "Take personal notes" action,
 * which opens the existing editor bound to the local note for this row.
 */
@Composable
fun SermonNoteDetailScreen(
    navController: NavController,
    notesViewModel: SermonNotesViewModel,
    noteId: String
) {
    val uiState by notesViewModel.uiState.collectAsStateWithLifecycle()
    val row = uiState.publishedRows.firstOrNull { it.id == noteId }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        ScreenHeader(title = "Sermon Notes", onBack = { navController.popBackStack() })

        if (row == null) {
            Text(
                text = "No sermon notes available.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(20.dp)
            )
            return@Column
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            DetailHero(row = row)
            if (row.mainScriptures().isNotEmpty()) {
                MainScriptureSection(row = row)
            }
            if (row.renderedBlanks().isNotEmpty()) {
                BlanksSection(
                    row = row,
                    answers = uiState.notes.firstOrNull { it.id == row.id }
                        ?.blanks?.map { it.answer }.orEmpty(),
                    onAnswerChange = { blankIndex, value ->
                        val source = uiState.notes.firstOrNull { it.id == row.id } ?: return@BlanksSection
                        if (blankIndex !in source.blanks.indices) return@BlanksSection
                        notesViewModel.upsert(
                            source.copy(
                                blanks = source.blanks.mapIndexed { i, b ->
                                    if (i == blankIndex) b.copy(answer = value) else b
                                }
                            )
                        )
                    }
                )
            }
            PersonalNotesButton(onClick = { navController.navigate("noteEditor/${row.id}") })
        }
    }
}

@Composable
private fun DetailHero(row: SermonNoteRow) {
    val palette = ThemeController.palette
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(colors = listOf(NoteNavy, NoteNavyDeep)))
            .padding(20.dp)
    ) {
        val series = row.displaySeries()
        if (series.isNotEmpty()) {
            Text(
                text = series,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = palette.gold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(palette.gold.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }

        Text(
            text = row.displayTitle(),
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (row.displaySpeaker().isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = row.displaySpeaker(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = row.formattedDate(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }

        val videoId = row.linkedVideoId()
        if (videoId != null) {
            YouTubeEmbed(row)
        }
    }
}

@Composable
private fun YouTubeEmbed(row: SermonNoteRow) {
    val context = LocalContext.current
    val videoId = row.linkedVideoId() ?: return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        YouTubeEmbedView(
            videoId = videoId,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp))
        )
        TextButton(
            onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId"))
                runCatching { context.startActivity(intent) }
            }
        ) {
            Icon(
                imageVector = Icons.Filled.OpenInNew,
                contentDescription = null,
                tint = ThemeController.palette.gold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = "Watch on YouTube",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ThemeController.palette.gold
            )
        }
    }
}

@Composable
private fun MainScriptureSection(row: SermonNoteRow) {
    val palette = ThemeController.palette
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "MAIN SCRIPTURE",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = palette.gold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(18.dp)
        ) {
            row.mainScriptures().forEach { scripture ->
                ScriptureBlock(scripture)
            }
        }
    }
}

/**
 * Reference in bold serif, passage below; reference-only when the row
 * carries no passage text. References always wrap — never truncated.
 */
@Composable
private fun ScriptureBlock(scripture: ParsedScriptureView) {
    val displayReference = scripture.translation?.takeIf { it.isNotBlank() }
        ?.let { "${scripture.reference} ($it)" }
        ?: scripture.reference

    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Text(
            text = displayReference,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = NoteNavy
        )
        if (!scripture.passageText.isNullOrBlank()) {
            Text(
                text = scripture.passageText,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun BlanksSection(
    row: SermonNoteRow,
    answers: List<String>,
    onAnswerChange: (Int, String) -> Unit
) {
    val palette = ThemeController.palette
    val blanks = row.renderedBlanks()
    var revealedIds by remember(row.id) { mutableStateOf(setOf<Int>()) }
    val allRevealed = blanks.isNotEmpty() && blanks.all { it.index in revealedIds }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "FILL IN THE BLANKS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = palette.gold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = {
                revealedIds = if (allRevealed) emptySet() else blanks.map { it.index }.toSet()
            }) {
                Text(
                    text = if (allRevealed) "Hide all" else "Reveal all",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NoteNavy
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            blanks.forEach { blank ->
                BlankCard(
                    blank = blank,
                    answer = answers.getOrElse(blank.index) { "" },
                    isRevealed = blank.index in revealedIds,
                    onToggle = {
                        revealedIds = if (blank.index in revealedIds) {
                            revealedIds - blank.index
                        } else {
                            revealedIds + blank.index
                        }
                    },
                    onAnswerChange = { onAnswerChange(blank.index, it) }
                )
            }
        }
    }
}

@Composable
private fun BlankCard(
    blank: RenderedBlank,
    answer: String,
    isRevealed: Boolean,
    onToggle: () -> Unit,
    onAnswerChange: (String) -> Unit
) {
    val palette = ThemeController.palette
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(NoteNavy)
            ) {
                Text(
                    text = "${blank.index + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onToggle) {
                Icon(
                    imageVector = if (isRevealed) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = null,
                    tint = NoteNavy,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = if (isRevealed) "Hide" else "Reveal",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NoteNavy
                )
            }
        }

        FillablePrompt(
            prompt = blank.prompt,
            answer = answer,
            onAnswerChange = onAnswerChange,
            isRevealed = isRevealed,
            publishedAnswers = blank.filledAnswers,
            textStyle = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp)
        )

        if (isRevealed) {
            val answers = blank.filledAnswers
            if (answers.isEmpty()) {
                Text(
                    text = "Answer not provided yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                answers.forEach { answer ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = palette.gold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = answer,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NoteNavy
                        )
                    }
                }
            }
        }

        if (blank.scriptures.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                blank.scriptures.forEach { scripture ->
                    BlankScriptureBlock(scripture)
                }
            }
        }
    }
}

@Composable
private fun BlankScriptureBlock(scripture: BlankScriptureView) {
    val palette = ThemeController.palette
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.gold.copy(alpha = 0.1f))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = scripture.reference,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = NoteNavy
        )
        if (!scripture.passageText.isNullOrBlank()) {
            Text(
                text = scripture.passageText,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PersonalNotesButton(onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = null,
            tint = NoteNavy,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = "Take personal notes",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
    }
}
