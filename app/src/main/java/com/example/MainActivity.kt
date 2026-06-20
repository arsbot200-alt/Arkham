package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.MusicViewModel
import com.example.ui.components.AppBottomNavigation
import com.example.ui.components.MiniPlayer
import com.example.ui.components.TrackOptionsSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.ArtistScreen
import com.example.ui.screens.MadeForYouScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    val navController = rememberNavController()
    var isPlayerOpen by remember { mutableStateOf(false) }
    val musicViewModel: MusicViewModel = viewModel()
    val selectedTrackOptions by musicViewModel.selectedTrackOptions.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = { AppBottomNavigation(navController) }
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize()) { // Padding handled in screens
                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") { 
                        HomeScreen(
                            viewModel = musicViewModel, 
                            onProfileClick = { navController.navigate("profile") },
                            onNavigateToMadeForYou = { navController.navigate("madeForYou") },
                            onArtistClick = { artistName -> navController.navigate("artist/$artistName") }
                        ) 
                    }
                    composable("search") { SearchScreen(musicViewModel) }
                    composable("library") { LibraryScreen(musicViewModel) } // Wait, navigate to downloads?
                    composable("stats") { StatsScreen(musicViewModel) }
                    composable("profile") { ProfileScreen(musicViewModel, onNavigateToDownloads = { navController.navigate("downloads") }) }
                    composable("madeForYou") { MadeForYouScreen(musicViewModel, onBack = { navController.popBackStack() }) }
                    composable("downloads") { DownloadsScreen(musicViewModel, onBack = { navController.popBackStack() }) }
                    composable("artist/{artistId}") { navBackStackEntry -> 
                        val artistId = navBackStackEntry.arguments?.getString("artistId") ?: "Artist"
                        ArtistScreen(musicViewModel, artistName = artistId, onBack = { navController.popBackStack() }) 
                    }
                }

                // MiniPlayer positioned above the bottom nav
                val currentTrack = musicViewModel.currentTrack.collectAsState().value
                if (currentTrack.id.isNotEmpty()) {
                    Box(modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(paddingValues)) {
                        MiniPlayer(
                            viewModel = musicViewModel,
                            modifier = Modifier.clickable { isPlayerOpen = true }
                        )
                    }
                }
            }
        }

        // Full Screen Player Overlay
        AnimatedVisibility(
            visible = isPlayerOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.fillMaxSize()
        ) {
            PlayerScreen(viewModel = musicViewModel, onClose = { isPlayerOpen = false })
        }

        // Track Options Bottom Sheet
        if (selectedTrackOptions != null) {
            TrackOptionsSheet(
                track = selectedTrackOptions!!,
                viewModel = musicViewModel,
                onDismiss = { musicViewModel.hideTrackOptions() }
            )
        }
    }
}

