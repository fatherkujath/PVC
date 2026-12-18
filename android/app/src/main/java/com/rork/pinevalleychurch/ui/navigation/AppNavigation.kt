package com.rork.pinevalleychurch.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rork.pinevalleychurch.BibleViewModel
import com.rork.pinevalleychurch.ChurchViewModel
import com.rork.pinevalleychurch.SermonNotesViewModel
import com.rork.pinevalleychurch.ui.screens.AboutScreen
import com.rork.pinevalleychurch.ui.screens.AllSeriesScreen
import com.rork.pinevalleychurch.ui.screens.AllVideosScreen
import com.rork.pinevalleychurch.ui.screens.BibleScreen
import com.rork.pinevalleychurch.ui.screens.ContactFormScreen
import com.rork.pinevalleychurch.ui.screens.ContactScreen
import com.rork.pinevalleychurch.ui.screens.EventDetailScreen
import com.rork.pinevalleychurch.ui.screens.EventsScreen
import com.rork.pinevalleychurch.ui.screens.GiveScreen
import com.rork.pinevalleychurch.ui.screens.GroupsScreen
import com.rork.pinevalleychurch.ui.screens.HomeScreen
import com.rork.pinevalleychurch.ui.screens.LeadershipScreen
import com.rork.pinevalleychurch.ui.screens.MediaScreen
import com.rork.pinevalleychurch.ui.screens.MinistriesScreen
import com.rork.pinevalleychurch.ui.screens.MissionsScreen
import com.rork.pinevalleychurch.ui.screens.MoreScreen
import com.rork.pinevalleychurch.ui.screens.PVHAScreen
import com.rork.pinevalleychurch.ui.screens.PlayerScreen
import com.rork.pinevalleychurch.ui.screens.PrayerFormKind
import com.rork.pinevalleychurch.ui.screens.PrayerPraiseFormScreen
import com.rork.pinevalleychurch.ui.screens.PrayerScreen
import com.rork.pinevalleychurch.ui.screens.QuickGiveScreen
import com.rork.pinevalleychurch.ui.screens.SermonNoteDetailScreen
import com.rork.pinevalleychurch.ui.screens.SermonNoteEditorScreen
import com.rork.pinevalleychurch.ui.screens.SermonNotesScreen
import com.rork.pinevalleychurch.ui.screens.SeriesDetailScreen
import com.rork.pinevalleychurch.ui.screens.ServeScreen
import com.rork.pinevalleychurch.ui.screens.SocialsScreen
import com.rork.pinevalleychurch.ui.theme.ThemeController

private data class TabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val tabs = listOf(
    TabItem("home", "Home", Icons.Filled.Home),
    TabItem("bible", "Bible", Icons.AutoMirrored.Filled.MenuBook),
    TabItem("give", "Give", Icons.Filled.Favorite),
    TabItem("media", "Media", Icons.Filled.PlayCircle),
    TabItem("more", "More", Icons.Filled.MoreHoriz)
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val churchViewModel: ChurchViewModel = viewModel()
    val notesViewModel: SermonNotesViewModel = viewModel()
    val bibleViewModel: BibleViewModel = viewModel()
    val palette = ThemeController.palette

    LaunchedEffect(Unit) { churchViewModel.loadAllData() }

    // Refresh live data every time the app returns to the foreground so
    // reopening the app shows fresh content without pull-to-refresh.
    LifecycleResumeEffect(Unit) {
        churchViewModel.refreshAll(force = false)
        onPauseOrDispose { }
    }

    // Keep the notes ViewModel aware of the live stream and recent uploads
    // so sermon notes resolve against the correct video.
    val churchState by churchViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(churchState.liveStream, churchState.youtubeVideos) {
        notesViewModel.updateVideoContext(churchState.liveStream, churchState.youtubeVideos)
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = palette.pineLight,
                            selectedTextColor = palette.pineLight,
                            indicatorColor = palette.pineLight.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            // Tabs
            composable("home") { HomeScreen(navController, churchViewModel) }
            composable("bible") { BibleScreen(bibleViewModel, notesViewModel) }
            composable("give") { GiveScreen() }
            composable("media") { MediaScreen(navController, churchViewModel) }
            composable("more") { MoreScreen(navController) }

            // Details
            composable("events") { EventsScreen(navController, churchViewModel) }
            composable("event/{eventId}") { entry ->
                val eventId = entry.arguments?.getString("eventId").orEmpty()
                EventDetailScreen(navController, churchViewModel, eventId)
            }
            composable("player/{videoId}") { entry ->
                val videoId = entry.arguments?.getString("videoId").orEmpty()
                PlayerScreen(navController, churchViewModel, notesViewModel, videoId)
            }
            composable("series/{seriesId}") { entry ->
                val seriesId = Uri.decode(entry.arguments?.getString("seriesId").orEmpty())
                SeriesDetailScreen(navController, churchViewModel, seriesId)
            }
            composable("allSeries") { AllSeriesScreen(navController, churchViewModel) }
            composable("allVideos") { AllVideosScreen(navController, churchViewModel) }

            // Sermon notes
            composable("sermonNotes") { SermonNotesScreen(navController, notesViewModel) }
            composable("noteEditor/{noteId}") { entry ->
                val noteId = entry.arguments?.getString("noteId").orEmpty()
                SermonNoteEditorScreen(navController, notesViewModel, noteId)
            }
            composable("sermonNoteDetail/{noteId}") { entry ->
                val noteId = entry.arguments?.getString("noteId").orEmpty()
                SermonNoteDetailScreen(navController, notesViewModel, noteId)
            }

            // Sheets / forms
            composable("quickgive") { QuickGiveScreen(navController) }
            composable("prayer") { PrayerScreen(navController) }
            composable("prayerPraiseForm/{kind}") { entry ->
                val kind = PrayerFormKind.fromValue(entry.arguments?.getString("kind"))
                PrayerPraiseFormScreen(navController, kind)
            }
            composable("contactForm") { ContactFormScreen(navController) }

            // More pages
            composable("about") { AboutScreen(navController) }
            composable("leadership") { LeadershipScreen(navController, churchViewModel) }
            composable("missions") { MissionsScreen(navController, churchViewModel) }
            composable("pvha") { PVHAScreen(navController) }
            composable("contact") { ContactScreen(navController) }
            composable("socials") { SocialsScreen(navController) }
            composable("groups") { GroupsScreen(navController) }
            composable("ministries") { MinistriesScreen(navController) }
            composable("serve") { ServeScreen(navController) }
        }
    }
}
