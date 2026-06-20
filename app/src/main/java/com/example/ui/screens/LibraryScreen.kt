package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Schedule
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
fun LibraryScreen(viewModel: MusicViewModel) {
    val history by viewModel.history.collectAsState()
    val likedTracksSet by viewModel.likedTracks.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 40.dp, bottom = 120.dp) // space for status bar, bottom nav, mini player
    ) {
        item {
            Text(
                "Your Library",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
        item {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilterChipSelected(text = "All")
                FilterChipUnselected(text = "Liked")
                FilterChipUnselected(text = "Recent")
                FilterChipUnselected(text = "History")
            }
        }
        
        item { Spacer(modifier = Modifier.height(16.dp)) }
        
        item {
            // 2x2 Grid using Columns and Rows
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    LibraryGridCard(icon = { Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.Black) }, iconColor = Color(0xFFFF85E4), title = "Liked", subtitle = "${likedTracksSet.size} songs", modifier = Modifier.weight(1f), isCircle = true)
                    LibraryGridCard(icon = { Icon(Icons.Default.Download, contentDescription = null, tint = Color.Black) }, iconColor = Color(0xFF00E676), title = "Offline", subtitle = "1 song", modifier = Modifier.weight(1f), isCircle = false)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    LibraryGridCard(icon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.Black) }, iconColor = Color(0xFF18FFFF), title = "Recent", subtitle = "${history.size} songs", modifier = Modifier.weight(1f), isCircle = true)
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(24.dp)) }
        
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("All in library", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Icon(Icons.Default.QueueMusic, contentDescription = "Sort", tint = OnBackgroundSecondary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Use actual history and mock items
        val libraryItems = if (history.isNotEmpty()) history else listOf(
            MusicTrack("1", "Downers at Dusk", "Talha Anjum, Umair", getImageUrl("Downers at Dusk")),
            MusicTrack("2", "MAIN HOON NA", "SONU NIGAM", getImageUrl("MAIN HOON NA")),
            MusicTrack("3", "Clones", "Young Stunners", getImageUrl("Clones")),
            MusicTrack("4", "Laapata", "Jokhay", getImageUrl("Laapata"))
        )

        items(libraryItems.distinctBy { it.id }) { track ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.playTrack(track) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = rememberAsyncImagePainter(track.thumbnailUrl),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(track.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, color = OnBackgroundSecondary, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { viewModel.showTrackOptions(track) }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = OnBackgroundSecondary)
                }
            }
        }
    }
}

@Composable
fun LibraryGridCard(icon: @Composable () -> Unit, iconColor: Color, title: String, subtitle: String, modifier: Modifier = Modifier, isCircle: Boolean = false) {
    Row(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val shape = if (isCircle) CircleShape else RoundedCornerShape(12.dp)
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(shape)
                .background(iconColor),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = OnBackgroundSecondary, fontSize = 13.sp)
        }
    }
}

