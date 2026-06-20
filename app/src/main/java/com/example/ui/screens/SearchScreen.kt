package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.data.MusicTrack
import com.example.ui.MusicViewModel
import com.example.ui.theme.*

@Composable
fun SearchScreen(viewModel: MusicViewModel) {
    val query by viewModel.searchQuery.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val results by viewModel.searchResults.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 40.dp, bottom = 120.dp) // space for status bar, bottom nav, mini player
    ) {
        item {
            SearchTopBar(query, onQueryChanged = { viewModel.onSearchQueryChanged(it) })
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (query.trim().isNotEmpty()) {
            if (isSearching) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CyanPrimary)
                    }
                }
            } else {
                item {
                    Text(
                        text = "Search Results",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                items(results) { track ->
                    SearchResultItem(track, onPlay = { viewModel.playTrack(track) }, onOptionsClick = { viewModel.showTrackOptions(track) })
                }
            }
        } else {
            item {
                Text("Trending", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = OnBackgroundSecondary, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                Spacer(modifier = Modifier.height(8.dp))
                TrendingRow()
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            item {
                Text("Mood", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                Spacer(modifier = Modifier.height(8.dp))
                MoodGrid()
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Text("Genres", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                Spacer(modifier = Modifier.height(8.dp))
                GenresGrid()
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun SearchTopBar(query: String, onQueryChanged: (String) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text("Search", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(24.dp))

        TextField(
            value = query,
            onValueChange = onQueryChanged,
            placeholder = { Text("Songs, artists, albums...", color = OnBackgroundSecondary, fontSize = 15.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = OnBackgroundSecondary) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp)),
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = SurfaceDark,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
    }
}

@Composable
fun TrendingRow() {
    val trendingItems = listOf("Drake", "Taylor Swift", "Lo-fi beats", "Billie Eilish", "K-Pop", "Workout", "Chill", "Anime OST")
    
    Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                trendingItems.take(4).forEach { item ->
                    Box(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(SurfaceDark).padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(item, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                trendingItems.drop(4).forEach { item ->
                    Box(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(SurfaceDark).padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(item, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun MoodGrid() {
    val moods = listOf(
        "Happy" to Color(0xFFFFB300), "Chill" to Color(0xFF00E676),
        "Focus" to Color(0xFF00B8D4), "Workout" to Color(0xFFFF5252),
        "Sleep" to Color(0xFF2979FF), "Drive" to Color(0xFF0288D1),
        "Romance" to Color(0xFFFF4081), "Party" to Color(0xFFB04AE3)
    )
    
    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        moods.chunked(2).forEach { chunk ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                chunk.forEach { (name, color) ->
                    CategoryCard(name, color, Modifier.weight(1f))
                }
                if (chunk.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun GenresGrid() {
    val genres = listOf(
        "Pop" to Color(0xFFB04AE3), "Hip-Hop" to Color(0xFFFF5252)
    )
    
    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        genres.chunked(2).forEach { chunk ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                chunk.forEach { (name, color) ->
                    CategoryCard(name, color, Modifier.weight(1f))
                }
                if (chunk.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}


@Composable
fun CategoryCard(name: String, backgroundColor: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(90.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor),
    ) {
        // Cut-off circle decoration at bottom right
        Box(modifier = Modifier.align(Alignment.BottomEnd).offset(x = 16.dp, y = 16.dp).size(64.dp).clip(RoundedCornerShape(topStart = 32.dp)).background(Color.Black.copy(alpha = 0.15f)))
        Text(name, color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun SearchResultItem(track: MusicTrack, onPlay: () -> Unit, onOptionsClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlay() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = rememberAsyncImagePainter(track.thumbnailUrl),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                track.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                track.artist,
                color = OnBackgroundSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onOptionsClick) {
            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = OnBackgroundSecondary)
        }
    }
}
