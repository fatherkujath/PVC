package com.rork.pinevalleychurch.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rork.pinevalleychurch.BibleViewModel
import com.rork.pinevalleychurch.SermonNotesViewModel
import com.rork.pinevalleychurch.data.model.BibleBook
import com.rork.pinevalleychurch.data.model.BibleSearchData
import com.rork.pinevalleychurch.data.model.BibleSummary
import com.rork.pinevalleychurch.data.model.BibleVerseLine
import com.rork.pinevalleychurch.ui.theme.ThemeController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleScreen(viewModel: BibleViewModel, notesViewModel: SermonNotesViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = ThemeController.palette

    var showBookPicker by remember { mutableStateOf(false) }
    var showTranslationPicker by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showNotes by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadInitial() }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Title bar
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
            Text(
                text = "Bible",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center)
            )
            IconButton(
                onClick = { showSearch = true },
                enabled = uiState.selectedBible != null,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search Scripture",
                    tint = palette.pineLight
                )
            }
        }

        when {
            uiState.chapter == null && uiState.isLoading -> LoadingState()
            uiState.chapter == null && uiState.errorMessage != null -> BibleErrorState(
                message = uiState.errorMessage.orEmpty(),
                onRetry = { viewModel.retry() }
            )
            uiState.chapter != null -> ReaderContent(
                viewModel = viewModel,
                onShowBooks = { showBookPicker = true },
                onShowTranslations = { showTranslationPicker = true },
                onShowNotes = { showNotes = true }
            )
            else -> LoadingState()
        }
    }

    if (showBookPicker) {
        BibleBookPickerSheet(
            books = uiState.books,
            currentChapterId = uiState.chapter?.id,
            onSelect = { chapterId ->
                showBookPicker = false
                viewModel.openChapter(chapterId)
            },
            onDismiss = { showBookPicker = false }
        )
    }

    if (showTranslationPicker) {
        BibleTranslationSheet(
            bibles = uiState.bibles,
            selectedId = uiState.selectedBible?.id,
            onSelect = { bible ->
                showTranslationPicker = false
                viewModel.selectBible(bible)
            },
            onDismiss = { showTranslationPicker = false }
        )
    }

    if (showNotes) {
        BibleNotesSheet(
            notesViewModel = notesViewModel,
            onDismiss = { showNotes = false }
        )
    }

    if (showSearch) {
        BibleSearchSheet(
            viewModel = viewModel,
            bible = uiState.selectedBible,
            onSelect = { chapterId, verseNumber ->
                showSearch = false
                viewModel.openChapter(chapterId, scrollToVerse = verseNumber)
            },
            onDismiss = { showSearch = false }
        )
    }
}

// Reader

@Composable
private fun ReaderContent(
    viewModel: BibleViewModel,
    onShowBooks: () -> Unit,
    onShowTranslations: () -> Unit,
    onShowNotes: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = ThemeController.palette
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Restore / apply pending scroll position when the chapter renders.
    LaunchedEffect(uiState.chapter?.id, uiState.pendingScrollVerse) {
        val target = uiState.pendingScrollVerse
        if (target != null && uiState.verses.isNotEmpty()) {
            val index = uiState.verses.indexOfFirst { it.id == target }
            if (index >= 0) {
                // +1 for the chapter header item
                listState.scrollToItem(index + 1)
            }
            viewModel.clearPendingScroll()
        } else if (uiState.verses.isNotEmpty() && target == null) {
            // New chapter without a target: leave position as-is (start of list on fresh chapters)
        }
    }

    // Persist the topmost visible verse as the reading position.
    LaunchedEffect(listState, uiState.chapter?.id) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .collect { index ->
                val verse = uiState.verses.getOrNull(index - 1) ?: return@collect
                viewModel.saveScrollVerse(verse.id.takeIf { it > 0 })
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Control bar: chapter reference + translation
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClick = onShowBooks)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = uiState.chapter?.reference.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(15.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(palette.pineLight)
                    .clickable(onClick = onShowTranslations)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = uiState.selectedBible?.displayAbbreviation ?: "—",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = "Change translation",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "header") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = uiState.chapter?.reference.orEmpty(),
                            fontSize = 30.sp,
                            lineHeight = 34.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                        uiState.selectedBible?.let { bible ->
                            Text(
                                text = bible.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(uiState.verses, key = { it.id }) { line ->
                    VerseLine(line)
                }

                val inlineError = uiState.errorMessage
                if (inlineError != null && uiState.chapter != null) {
                    item(key = "inline-error") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                        ) {
                            Text(
                                text = inlineError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Try Again",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.pineLight,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.retry() }
                                    .padding(8.dp)
                            )
                        }
                    }
                }

                val copyright = uiState.chapter?.copyright
                if (!copyright.isNullOrEmpty()) {
                    item(key = "copyright") {
                        Text(
                            text = copyright,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.6f))
                ) {
                    CircularProgressIndicator()
                }
            }

            FloatingActionButton(
                onClick = onShowNotes,
                containerColor = palette.pineLight,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 16.dp)
                    .size(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Sermon Notes"
                )
            }
        }

        // Chapter navigation bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            ChapterNavButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Previous chapter",
                enabled = uiState.canGoPrevious && !uiState.isLoading,
                onClick = {
                    scope.launch { listState.scrollToItem(0) }
                    viewModel.goPrevious()
                }
            )
            Text(
                text = uiState.chapter?.reference.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            ChapterNavButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Next chapter",
                enabled = uiState.canGoNext && !uiState.isLoading,
                onClick = {
                    scope.launch { listState.scrollToItem(0) }
                    viewModel.goNext()
                }
            )
        }
    }
}

@Composable
private fun ChapterNavButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val palette = ThemeController.palette
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) palette.pineLight
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun VerseLine(line: BibleVerseLine) {
    val palette = ThemeController.palette
    if (line.number != null) {
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = palette.pineLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                ) {
                    append("${line.number}  ")
                }
                append(line.text)
            },
            fontSize = 17.sp,
            lineHeight = 28.sp,
            fontFamily = FontFamily.Serif,
            color = MaterialTheme.colorScheme.onBackground
        )
    } else {
        Text(
            text = line.text,
            fontSize = 15.sp,
            lineHeight = 24.sp,
            fontFamily = FontFamily.Serif,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// States

@Composable
private fun LoadingState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        modifier = Modifier.fillMaxSize()
    ) {
        CircularProgressIndicator()
        Text(
            text = "Loading Scripture…",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BibleErrorState(message: String, onRetry: () -> Unit) {
    val palette = ThemeController.palette
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.WifiOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = "Couldn't Load Scripture",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Try Again",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier
                .padding(top = 6.dp)
                .clip(RoundedCornerShape(50))
                .background(palette.pineLight)
                .clickable(onClick = onRetry)
                .padding(horizontal = 28.dp, vertical = 12.dp)
        )
    }
}

// Book & chapter picker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BibleBookPickerSheet(
    books: List<BibleBook>,
    currentChapterId: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = ThemeController.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var expandedBook by remember { mutableStateOf<BibleBook?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        val book = expandedBook
        if (book == null) {
            Text(
                text = "Books",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
            ) {
                items(books, key = { it.id }) { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { expandedBook = item }
                            .padding(horizontal = 8.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (currentChapterId?.startsWith("${item.id}.") == true) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(palette.pineLight)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp).padding(start = 4.dp)
                        )
                    }
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            ) {
                IconButton(onClick = { expandedBook = null }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to books"
                    )
                }
                Text(
                    text = book.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.size(48.dp))
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
            ) {
                items(book.readableChapters, key = { it.id }) { chapterRef ->
                    val isCurrent = chapterRef.id == currentChapterId
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isCurrent) palette.pineLight
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { onSelect(chapterRef.id) }
                    ) {
                        Text(
                            text = chapterRef.number,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// Translation picker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BibleTranslationSheet(
    bibles: List<BibleSummary>,
    selectedId: String?,
    onSelect: (BibleSummary) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = ThemeController.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var filterText by remember { mutableStateOf("") }

    val filtered = remember(bibles, filterText) {
        val query = filterText.trim()
        if (query.isEmpty()) bibles
        else bibles.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.displayAbbreviation.contains(query, ignoreCase = true) ||
                it.language.name.contains(query, ignoreCase = true)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Text(
            text = "Translation",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = filterText,
            onValueChange = { filterText = it },
            placeholder = { Text("Filter translations") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        )
        if (filtered.isEmpty()) {
            Text(
                text = "No translations match \"$filterText\"",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
            ) {
                items(filtered, key = { it.id }) { bible ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(bible) }
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(width = 54.dp, height = 32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.pineLight.copy(alpha = 0.12f))
                        ) {
                            Text(
                                text = bible.displayAbbreviation,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.pineLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = bible.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = bible.language.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (bible.id == selectedId) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = palette.pineLight
                            )
                        }
                    }
                }
            }
        }
    }
}

// Search

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BibleSearchSheet(
    viewModel: BibleViewModel,
    bible: BibleSummary?,
    onSelect: (chapterId: String, verseNumber: Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = ThemeController.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<BibleSearchData?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun runSearch() {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || bible == null) return
        isSearching = true
        errorMessage = null
        scope.launch {
            try {
                results = viewModel.search(trimmed)
            } catch (error: Exception) {
                errorMessage = error.message
                    ?: "Search failed. Check your connection and try again."
            }
            isSearching = false
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Search Scripture",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Keyword or reference (e.g. John 3:16)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = {
                            query = ""
                            results = null
                            errorMessage = null
                        }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    imeAction = androidx.compose.ui.text.input.ImeAction.Search
                ),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                    onSearch = { runSearch() }
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            )

            when {
                isSearching -> Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    CircularProgressIndicator()
                }
                errorMessage != null -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 32.dp)
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Try Again",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.pineLight,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { runSearch() }
                            .padding(8.dp)
                    )
                }
                results != null -> SearchResultsList(
                    data = results ?: BibleSearchData(),
                    fallbackQuery = query,
                    bible = bible,
                    onSelect = onSelect,
                    modifier = Modifier.weight(1f)
                )
                else -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "Search by keyword or verse reference",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (bible != null) {
                        Text(
                            text = "Searching in ${bible.displayAbbreviation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultsList(
    data: BibleSearchData,
    fallbackQuery: String,
    bible: BibleSummary?,
    onSelect: (chapterId: String, verseNumber: Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ThemeController.palette
    val verses = data.verses ?: emptyList()
    val passages = data.passages ?: emptyList()

    if (verses.isEmpty() && passages.isEmpty()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp)
        ) {
            Text(
                text = "No Results",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Nothing found for \"${data.query ?: fallbackQuery}\" in ${bible?.displayAbbreviation ?: "this translation"}.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        if (passages.isNotEmpty()) {
            item(key = "passages-header") {
                SearchSectionHeader("Passages")
            }
            items(passages, key = { "passage-${it.id}" }) { passage ->
                SearchResultRow(
                    reference = passage.reference,
                    text = cleanedPassageText(passage.content),
                    accent = palette.pineLight,
                    onClick = {
                        val chapterId = passage.chapterIds?.firstOrNull()
                            ?: chapterIdFromVerseId(passage.id)
                        onSelect(chapterId, verseNumberFromVerseId(passage.id))
                    }
                )
            }
        }
        if (verses.isNotEmpty()) {
            item(key = "verses-header") {
                val total = data.total
                SearchSectionHeader(
                    if (total != null && total > verses.size) "Verses (${verses.size} of $total)"
                    else "Verses"
                )
            }
            items(verses, key = { "verse-${it.id}" }) { verse ->
                SearchResultRow(
                    reference = verse.reference,
                    text = verse.text.orEmpty(),
                    accent = palette.pineLight,
                    onClick = {
                        val chapterId = verse.chapterId ?: chapterIdFromVerseId(verse.id)
                        onSelect(chapterId, verseNumberFromVerseId(verse.id))
                    }
                )
            }
        }
    }
}

@Composable
private fun SearchSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun SearchResultRow(
    reference: String,
    text: String,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text(
            text = reference,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        if (text.isNotEmpty()) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Converts a verse id like "JHN.3.16" to its chapter id "JHN.3". */
private fun chapterIdFromVerseId(id: String): String {
    val parts = id.split(".")
    return if (parts.size >= 2) parts.take(2).joinToString(".") else id
}

private fun verseNumberFromVerseId(id: String): Int? {
    val parts = id.split(".")
    if (parts.size < 3) return null
    return parts[2].split("-").firstOrNull()?.toIntOrNull()
}

private fun cleanedPassageText(content: String?): String {
    if (content == null) return ""
    return content
        .replace(Regex("""\[\d+]"""), "")
        .replace(Regex("<[^>]+>"), " ")
        .replace(Regex("""\s+"""), " ")
        .trim()
}
