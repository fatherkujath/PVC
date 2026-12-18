package com.rork.pinevalleychurch.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rork.pinevalleychurch.ChurchViewModel
import com.rork.pinevalleychurch.data.Dates
import com.rork.pinevalleychurch.data.model.YouTubeSermonSeries
import com.rork.pinevalleychurch.data.model.YouTubeVideo
import com.rork.pinevalleychurch.ui.components.HeroImage
import com.rork.pinevalleychurch.ui.theme.ThemeController

@Composable
fun ScreenHeader(title: String, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun AllSeriesScreen(navController: NavController, viewModel: ChurchViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = ThemeController.palette
    var searchText by remember { mutableStateOf("") }

    val filteredSeries = if (searchText.isEmpty()) {
        uiState.youtubeSermonSeries
    } else {
        uiState.youtubeSermonSeries.filter { series ->
            series.name.contains(searchText, ignoreCase = true) ||
                series.videos.any { it.title.contains(searchText, ignoreCase = true) }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(title = "Messages", onBack = { navController.popBackStack() })

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 32.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("Search messages") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                )
            }

            uiState.youtubeSermonSeries.firstOrNull()?.videos?.firstOrNull()?.let { latest ->
                item {
                    HeroImage(
                        url = latest.thumbnailURL,
                        shape = RoundedCornerShape(20.dp),
                        backgroundColor = Color(0xFF1F1F1F),
                        showGradient = true,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { navController.navigate("player/${latest.id}") }
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)
                        ) {
                            Text(
                                text = "LATEST MESSAGE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                color = palette.gold
                            )
                            Text(
                                text = latest.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = Dates.format(latest.publishedAt, "MMMM d, yyyy"),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Browse by Month",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            if (uiState.isLoadingYouTube && uiState.youtubeVideos.isEmpty()) {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)
                    ) { CircularProgressIndicator() }
                }
            } else {
                items(filteredSeries, key = { it.id }) { series ->
                    SeriesRow(series = series) {
                        navController.navigate("series/${Uri.encode(series.id)}")
                    }
                }
            }
        }
    }
}

@Composable
private fun SeriesRow(series: YouTubeSermonSeries, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        HeroImage(
            url = series.thumbnailURL,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.width(100.dp).height(68.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = series.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${series.videos.size} messages",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun SeriesDetailScreen(navController: NavController, viewModel: ChurchViewModel, seriesId: String) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = ThemeController.palette
    val series = uiState.youtubeSermonSeries.firstOrNull { it.id == seriesId } ?: return

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(title = series.name, onBack = { navController.popBackStack() })

        LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 32.dp)) {
            item {
                HeroImage(
                    url = series.thumbnailURL,
                    backgroundColor = Color(0xFF1F1F1F),
                    showGradient = true,
                    modifier = Modifier.fillMaxWidth().height(260.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)
                    ) {
                        Text(
                            text = series.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${series.videos.size} messages",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            items(series.videos.size) { index ->
                val video = series.videos[index]
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("player/${video.id}") }
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.pineLight,
                        modifier = Modifier.width(36.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = Dates.format(video.publishedAt, "MMM d, yyyy"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.PlayCircle,
                        contentDescription = "Play",
                        tint = palette.pineLight,
                        modifier = Modifier.size(28.dp)
                    )
                }
                if (index < series.videos.size - 1) {
                    HorizontalDivider(modifier = Modifier.padding(start = 68.dp))
                }
            }
        }
    }
}

@Composable
fun AllVideosScreen(navController: NavController, viewModel: ChurchViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val months = uiState.youtubeSermonSeries

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(title = "Sermon Archive", onBack = { navController.popBackStack() })

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp)
        ) {
            if (months.isEmpty()) {
                items(uiState.archiveVideos.ifEmpty { uiState.youtubeVideos }, key = { it.id }) { video ->
                    VideoArchiveRow(video = video) {
                        navController.navigate("player/${video.id}")
                    }
                }
            } else {
                months.forEachIndexed { index, month ->
                    item(key = "month-${month.id}") {
                        Text(
                            text = month.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = if (index == 0) 0.dp else 8.dp)
                        )
                    }
                    items(month.videos, key = { it.id }) { video ->
                        VideoArchiveRow(video = video) {
                            navController.navigate("player/${video.id}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoArchiveRow(video: YouTubeVideo, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        HeroImage(
            url = video.thumbnailURL,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.width(140.dp).height(80.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PlayCircle,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.align(Alignment.Center).size(28.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = Dates.format(video.publishedAt, "MMM d, yyyy"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(0.dp))
    }
}
