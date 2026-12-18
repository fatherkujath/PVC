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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import com.rork.pinevalleychurch.data.model.ChurchEvent
import com.rork.pinevalleychurch.data.model.EventCategory
import com.rork.pinevalleychurch.ui.components.AppCard
import com.rork.pinevalleychurch.ui.components.EmptyState
import com.rork.pinevalleychurch.ui.components.FilterChipPill
import com.rork.pinevalleychurch.ui.theme.ThemeController
import java.util.Calendar

private data class CalendarDayCellData(
    val key: String,
    val dateMillis: Long?,
    val dayNumber: Int?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(navController: NavController, viewModel: ChurchViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedDate by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var displayedMonth by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var selectedCategory by remember { mutableStateOf<EventCategory?>(null) }
    var viewModeIndex by remember { mutableStateOf(0) }

    val allEvents = uiState.events
    val filtered = if (selectedCategory == null) allEvents else allEvents.filter { it.category == selectedCategory }
    val eventsForSelectedDate = filtered.filter { Dates.isSameDay(it.date, selectedDate) }
    val upcomingEvents = filtered.filter { it.date >= Dates.startOfToday() }.sortedBy { it.date }
    val datesWithEvents = remember(allEvents) {
        allEvents.map { Dates.format(it.date, "yyyy-MM-dd") }.toSet()
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        Text(
            text = "Events",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 10.dp)
        ) {
            SegmentedButton(
                selected = viewModeIndex == 0,
                onClick = { viewModeIndex = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
            ) { Text("Calendar") }
            SegmentedButton(
                selected = viewModeIndex == 1,
                onClick = { viewModeIndex = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
            ) { Text("Upcoming") }
        }

        PullToRefreshBox(
            isRefreshing = uiState.isLoadingEvents,
            onRefresh = { viewModel.fetchEvents() },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)
            ) {
                if (viewModeIndex == 0) {
                    CalendarSection(
                        displayedMonth = displayedMonth,
                        selectedDate = selectedDate,
                        datesWithEvents = datesWithEvents,
                        onMonthChange = { displayedMonth = it },
                        onDateSelected = { selectedDate = it }
                    )
                    CategoryFilter(selectedCategory) { selectedCategory = it }
                    EventsForDateSection(
                        selectedDate = selectedDate,
                        events = eventsForSelectedDate,
                        isLoading = uiState.isLoadingEvents && allEvents.isEmpty(),
                        onEventClick = { navController.navigate("event/${it.id}") }
                    )
                } else {
                    CategoryFilter(selectedCategory) { selectedCategory = it }
                    if (uiState.isLoadingEvents && allEvents.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp)
                        ) { CircularProgressIndicator() }
                    } else if (upcomingEvents.isEmpty()) {
                        EmptyState(icon = Icons.Filled.EventBusy, message = "No upcoming events")
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 20.dp)
                        ) {
                            upcomingEvents.forEach { event ->
                                EventCalendarRow(event = event) {
                                    navController.navigate("event/${event.id}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarSection(
    displayedMonth: Long,
    selectedDate: Long,
    datesWithEvents: Set<String>,
    onMonthChange: (Long) -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val palette = ThemeController.palette

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        // Month header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            IconButton(onClick = {
                val cal = Calendar.getInstance().apply { timeInMillis = displayedMonth; add(Calendar.MONTH, -1) }
                onMonthChange(cal.timeInMillis)
            }) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous month", tint = palette.pineLight)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = Dates.format(displayedMonth, "MMMM yyyy"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = {
                val cal = Calendar.getInstance().apply { timeInMillis = displayedMonth; add(Calendar.MONTH, 1) }
                onMonthChange(cal.timeInMillis)
            }) {
                Icon(Icons.Filled.ChevronRight, contentDescription = "Next month", tint = palette.pineLight)
            }
        }

        // Weekday header
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { symbol ->
                Text(
                    text = symbol,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Day grid
        val days = remember(displayedMonth) { calendarDays(displayedMonth) }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(bottom = 8.dp)) {
            days.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        CalendarDayCell(
                            day = day,
                            isSelected = day.dateMillis != null && Dates.isSameDay(day.dateMillis, selectedDate),
                            isToday = day.dateMillis != null && Dates.isToday(day.dateMillis),
                            hasEvent = day.dateMillis != null &&
                                datesWithEvents.contains(Dates.format(day.dateMillis, "yyyy-MM-dd")),
                            modifier = Modifier.weight(1f),
                            onClick = { day.dateMillis?.let(onDateSelected) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: CalendarDayCellData,
    isSelected: Boolean,
    isToday: Boolean,
    hasEvent: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = ThemeController.palette
    val background = when {
        isSelected -> palette.pineLight
        isToday -> palette.pineLight.copy(alpha = 0.1f)
        else -> Color.Transparent
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable(enabled = day.dateMillis != null, onClick = onClick)
    ) {
        Text(
            text = day.dayNumber?.toString() ?: "",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            color = when {
                isSelected -> Color.White
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
        Box(
            modifier = Modifier
                .padding(top = 3.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(if (hasEvent && !isSelected) palette.pineLight else Color.Transparent)
        )
    }
}

@Composable
private fun CategoryFilter(
    selectedCategory: EventCategory?,
    onSelect: (EventCategory?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        item {
            FilterChipPill(title = "All", isSelected = selectedCategory == null) { onSelect(null) }
        }
        EventCategory.entries.forEach { category ->
            item {
                FilterChipPill(title = category.display, isSelected = selectedCategory == category) {
                    onSelect(category)
                }
            }
        }
    }
}

@Composable
private fun EventsForDateSection(
    selectedDate: Long,
    events: List<ChurchEvent>,
    isLoading: Boolean,
    onEventClick: (ChurchEvent) -> Unit
) {
    val palette = ThemeController.palette

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        ) {
            Text(
                text = Dates.format(selectedDate, "EEEE, MMMM d"),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.weight(1f))
            if (Dates.isToday(selectedDate)) {
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.pineLight,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.pineLight.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        when {
            isLoading -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)
            ) { CircularProgressIndicator() }
            events.isEmpty() -> EmptyState(icon = Icons.Filled.EventAvailable, message = "No events on this day")
            else -> Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                events.forEach { event ->
                    EventCalendarRow(event = event) { onEventClick(event) }
                }
            }
        }
    }
}

@Composable
fun EventCalendarRow(event: ChurchEvent, onClick: () -> Unit) {
    val palette = ThemeController.palette
    AppCard(
        cornerRadius = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.pineLight.copy(alpha = 0.1f))
            ) {
                Text(
                    text = Dates.format(event.date, "MMM").uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.pineLight
                )
                Text(
                    text = Dates.format(event.date, "d"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = Dates.format(event.date, "h:mm a"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = event.category.display,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.pineLight,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.pineLight.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = event.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
}

private fun calendarDays(monthMillis: Long): List<CalendarDayCellData> {
    val cal = Calendar.getInstance().apply {
        timeInMillis = monthMillis
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstWeekday = cal.get(Calendar.DAY_OF_WEEK) // 1 = Sunday
    val leadingBlanks = firstWeekday - Calendar.SUNDAY

    val days = mutableListOf<CalendarDayCellData>()
    repeat(leadingBlanks) { idx ->
        days.add(CalendarDayCellData(key = "lead-$idx", dateMillis = null, dayNumber = null))
    }
    for (day in 1..daysInMonth) {
        val dayCal = Calendar.getInstance().apply {
            timeInMillis = cal.timeInMillis
            set(Calendar.DAY_OF_MONTH, day)
        }
        days.add(CalendarDayCellData(key = "day-$day", dateMillis = dayCal.timeInMillis, dayNumber = day))
    }
    val trailing = (7 - days.size % 7) % 7
    repeat(trailing) { idx ->
        days.add(CalendarDayCellData(key = "trail-$idx", dateMillis = null, dayNumber = null))
    }
    return days
}
