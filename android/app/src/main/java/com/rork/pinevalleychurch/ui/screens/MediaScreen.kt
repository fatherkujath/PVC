package com.rork.pinevalleychurch.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rork.pinevalleychurch.ChurchViewModel
import com.rork.pinevalleychurch.data.Dates
import com.rork.pinevalleychurch.data.model.YouTubeSermonSeries
import com.rork.pinevalleychurch.data.model.YouTubeVideo
import com.rork.pinevalleychurch.ui.components.AppCard
import com.rork.pinevalleychurch.ui.components.HeroImage
import com.rork.pinevalleychurch.ui.theme.ThemeController
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaScreen(navController: NavController, viewModel: ChurchViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = ThemeController.palette

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Text(
            text = "Media",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )

        PullToRefreshBox(
            isRefreshing = uiState.isLoadingYouTube,
            onRefresh = { viewModel.fetchYouTubeVideos() },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)
            ) {
                uiState.youtubeError?.let { error ->
                    ErrorCard(error = error, onRetry = { viewModel.fetchYouTubeVideos() })
                }

                val featured = if (uiState.isLive) uiState.liveStream else uiState.latestVideo
                if (featured != null) {
                    FeaturedVideoCard(
                        video = featured,
                        isLive = uiState.isLive,
                        onClick = { navController.navigate("player/${featured.id}") }
                    )
                } else if (uiState.isLoadingYouTube) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().height(220.dp)
                    ) { CircularProgressIndicator() }
                }

                if (!uiState.isLive) {
                    CountdownCard(nextSunday = viewModel.nextSundayDate())
                }

                MediaNavButton(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = "Sermon Notes",
                    subtitle = "Take notes and revisit past messages",
                    onClick = { navController.navigate("sermonNotes") }
                )

                if (uiState.youtubeVideos.isNotEmpty()) {
                    RecentVideosSection(
                        videos = uiState.youtubeVideos.drop(1).take(8),
                        showSeeAll = uiState.youtubeVideos.size > 5,
                        onSeeAll = { navController.navigate("allVideos") },
                        onVideoClick = { navController.navigate("player/${it.id}") }
                    )
                }

                if (uiState.youtubeSermonSeries.isNotEmpty()) {
                    SeriesSection(
                        series = uiState.youtubeSermonSeries,
                        showSeeAll = uiState.youtubeSermonSeries.size > 3,
                        onSeeAll = { navController.navigate("allSeries") },
                        onSeriesClick = { navController.navigate("series/${Uri.encode(it.id)}") }
                    )
                }

                MediaNavButton(
                    icon = Icons.Filled.Archive,
                    title = "Sermon Archive",
                    subtitle = "Browse all ${uiState.youtubeVideos.size} messages",
                    onClick = { navController.navigate("allVideos") }
                )
            }
        }
    }
}

@Composable
private fun ErrorCard(error: String, onRetry: () -> Unit) {
    val palette = ThemeController.palette
    AppCard(modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(20.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = Color(0xFFFF9500),
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "Unable to load videos",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = palette.pineLight)
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Retry")
            }
        }
    }
}

@Composable
private fun FeaturedVideoCard(video: YouTubeVideo, isLive: Boolean, onClick: () -> Unit) {
    HeroImage(
        url = video.thumbnailURL,
        shape = RoundedCornerShape(16.dp),
        backgroundColor = Color(0xFF141414),
        showGradient = true,
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        // Badge
        if (isLive) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Red)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.White))
                Text(
                    text = "LIVE NOW",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = Color.White
                )
            }
        } else {
            Text(
                text = "LATEST MESSAGE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.4f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        Icon(
            imageVector = Icons.Filled.PlayCircle,
            contentDescription = "Play",
            tint = Color.White.copy(alpha = 0.95f),
            modifier = Modifier.align(Alignment.Center).size(56.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
        ) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isLive) "Pine Valley Church" else Dates.format(video.publishedAt, "MMM d, yyyy"),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun CountdownCard(nextSunday: Long) {
    val palette = ThemeController.palette
    var countdownText by remember { mutableStateOf("") }

    LaunchedEffect(nextSunday) {
        while (true) {
            val diff = (nextSunday - System.currentTimeMillis()).coerceAtLeast(0)
            val days = diff / (1000L * 60 * 60 * 24)
            val hours = (diff / (1000L * 60 * 60)) % 24
            val minutes = (diff / (1000L * 60)) % 60
            val seconds = (diff / 1000L) % 60
            countdownText = if (days > 0) {
                "${days}d ${hours}h ${minutes}m ${seconds}s"
            } else {
                "${hours}h ${minutes}m ${seconds}s"
            }
            delay(1000)
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.pineLight.copy(alpha = 0.08f))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            tint = palette.pineLight,
            modifier = Modifier.size(16.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(1.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = "Next Service",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = Dates.format(nextSunday, "EEEE, MMM d"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = countdownText,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = palette.pineLight
        )
    }
}

@Composable
private fun RecentVideosSection(
    videos: List<YouTubeVideo>,
    showSeeAll: Boolean,
    onSeeAll: () -> Unit,
    onVideoClick: (YouTubeVideo) -> Unit
) {
    val palette = ThemeController.palette
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Recent Videos",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            if (showSeeAll) {
                Text(
                    text = "See All",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.pineLight,
                    modifier = Modifier.clickable(onClick = onSeeAll)
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(horizontal = 20.dp)
        ) {
            items(videos, key = { it.id }) { video ->
                VideoCard(video = video, onClick = { onVideoClick(video) })
            }
        }
    }
}

@Composable
private fun VideoCard(video: YouTubeVideo, onClick: () -> Unit) {
    AppCard(
        cornerRadius = 14.dp,
        modifier = Modifier
            .width(260.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column {
            HeroImage(
                url = video.thumbnailURL,
                modifier = Modifier.fillMaxWidth().height(146.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.align(Alignment.Center).size(40.dp)
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(12.dp)
            ) {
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
        }
    }
}

@Composable
private fun SeriesSection(
    series: List<YouTubeSermonSeries>,
    showSeeAll: Boolean,
    onSeeAll: () -> Unit,
    onSeriesClick: (YouTubeSermonSeries) -> Unit
) {
    val palette = ThemeController.palette
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Browse by Month",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            if (showSeeAll) {
                Text(
                    text = "See All",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.pineLight,
                    modifier = Modifier.clickable(onClick = onSeeAll)
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(horizontal = 20.dp)
        ) {
            items(series, key = { it.id }) { s ->
                AppCard(
                    cornerRadius = 14.dp,
                    modifier = Modifier
                        .width(260.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSeriesClick(s) }
                ) {
                    Column {
                        HeroImage(
                            url = s.thumbnailURL,
                            modifier = Modifier.fillMaxWidth().height(150.dp)
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = s.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${s.videos.size} messages",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaNavButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val palette = ThemeController.palette
    AppCard(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.pineLight.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.pineLight,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
