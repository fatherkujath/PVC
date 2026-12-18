package com.rork.pinevalleychurch.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rork.pinevalleychurch.ChurchViewModel
import com.rork.pinevalleychurch.R
import com.rork.pinevalleychurch.data.Dates
import com.rork.pinevalleychurch.data.model.ChurchEvent
import com.rork.pinevalleychurch.ui.components.AppCard
import com.rork.pinevalleychurch.ui.components.HeroImage
import com.rork.pinevalleychurch.ui.components.openDirections
import com.rork.pinevalleychurch.ui.components.openUrl
import com.rork.pinevalleychurch.ui.theme.ThemeController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: ChurchViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = ThemeController.palette
    var showPrayerChooser by remember { mutableStateOf(false) }
    var showImNew by remember { mutableStateOf(false) }

    val upcomingEvents = uiState.events
        .filter { it.date >= Dates.startOfToday() }
        .sortedBy { it.date }
        .take(3)

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Centered logo header
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.pvc_logo),
                contentDescription = "Pine Valley Church",
                tint = palette.pineLight,
                modifier = Modifier.height(40.dp)
            )
        }

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.refreshAll() },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                HeroBanner()

                ServiceTimesCard()

                QuickActions(
                    onImNew = { showImNew = true },
                    onSermons = { navController.navigate("allSeries") },
                    onGroups = { navController.navigate("groups") },
                    onGive = { navController.navigate("quickgive") },
                    onEvents = { navController.navigate("events") },
                    onPrayer = { showPrayerChooser = true }
                )

                if (uiState.isLive) {
                    WatchLiveButton(liveVideoId = uiState.liveStream?.id)
                }

                UpcomingEventsSection(
                    events = upcomingEvents,
                    isLoading = uiState.isLoadingEvents,
                    onEventClick = { navController.navigate("event/${it.id}") }
                )
            }
        }
    }

    ImNewInfoDialog(open = showImNew, onOpenChange = { showImNew = it })

    if (showPrayerChooser) {
        PrayerPraiseChooserSheet(
            onDismiss = { showPrayerChooser = false },
            onSelect = { kind ->
                showPrayerChooser = false
                navController.navigate("prayerPraiseForm/${kind.value}")
            }
        )
    }
}

@Composable
private fun HeroBanner() {
    val context = LocalContext.current
    val palette = ThemeController.palette

    HeroImage(
        url = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=900&h=600&fit=crop",
        backgroundColor = Color(0xFF1F1F1F),
        showGradient = true,
        modifier = Modifier.fillMaxWidth().height(360.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)
        ) {
            Text(
                text = "Pine Valley Foursquare Church",
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Welcome Home",
                fontSize = 21.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Know God. Find Freedom.\nDiscover your Purpose. Make a Difference.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.15f))
                    .clickable { openDirections(context) }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = null,
                    tint = palette.gold,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Pine Valley Church · Bayfield, CO",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.gold
                )
            }
        }
    }
}


@Composable
private fun ServiceTimesCard() {
    val palette = ThemeController.palette
    AppCard(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp)
            .fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = palette.pineLight,
                modifier = Modifier.size(28.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Sunday Services",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "8:30 AM & 10:30 AM",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.pineLight
                )
                Text(
                    text = "Adult Sunday School at 9:00 AM",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuickActions(
    onImNew: () -> Unit,
    onSermons: () -> Unit,
    onGroups: () -> Unit,
    onGive: () -> Unit,
    onEvents: () -> Unit,
    onPrayer: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            QuickActionButton(Icons.Filled.WavingHand, "I'm New", Modifier.weight(1f), onImNew)
            QuickActionButton(Icons.Filled.Mic, "Sermons", Modifier.weight(1f), onSermons)
            QuickActionButton(Icons.Filled.Group, "Groups", Modifier.weight(1f), onGroups)
            QuickActionButton(Icons.Filled.Favorite, "Give", Modifier.weight(1f), onGive)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.weight(1f))
            QuickActionButton(Icons.Filled.CalendarMonth, "Events", Modifier.weight(1f), onEvents)
            QuickActionButton(Icons.Filled.AutoAwesome, "Prayer & Praise", Modifier.weight(1f), onPrayer)
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = ThemeController.palette
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(palette.pineLight.copy(alpha = 0.12f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.pineLight,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun WatchLiveButton(liveVideoId: String?) {
    val context = LocalContext.current
    val palette = ThemeController.palette
    val url = if (liveVideoId != null) {
        "https://www.youtube.com/watch?v=$liveVideoId"
    } else {
        "https://www.youtube.com/@PineValleyChurch/live"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.pineLight)
            .clickable { openUrl(context, url) }
            .padding(vertical = 14.dp)
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Red))
        Icon(
            imageVector = Icons.Filled.Videocam,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = "Watch Live",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
private fun UpcomingEventsSection(
    events: List<ChurchEvent>,
    isLoading: Boolean,
    onEventClick: (ChurchEvent) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(bottom = 32.dp)
    ) {
        Text(
            text = "Upcoming Events",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        when {
            isLoading && events.isEmpty() -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)
                ) {
                    CircularProgressIndicator()
                }
            }
            events.isEmpty() -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EventAvailable,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "No upcoming events",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp)
                ) {
                    items(events, key = { it.id }) { event ->
                        EventCardCompact(event = event, onClick = { onEventClick(event) })
                    }
                }
            }
        }
    }
}

@Composable
private fun EventCardCompact(event: ChurchEvent, onClick: () -> Unit) {
    val palette = ThemeController.palette
    AppCard(
        cornerRadius = 14.dp,
        modifier = Modifier
            .width(220.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column {
            HeroImage(
                url = event.imageURL,
                modifier = Modifier.fillMaxWidth().height(120.dp)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = event.category.display.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = palette.pineLight
                )
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = Dates.format(event.date, "EEEE, MMM d"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
