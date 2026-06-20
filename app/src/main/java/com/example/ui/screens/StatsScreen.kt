package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MusicViewModel
import com.example.ui.theme.*

@Composable
fun StatsScreen(viewModel: MusicViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 40.dp, bottom = 120.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("Your Stats", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text("Your listening at a glance", fontSize = 14.sp, color = OnBackgroundSecondary)
            }
        }
        
        item { Spacer(modifier = Modifier.height(8.dp)) }
        
        item {
            // 2x2 Grid using Columns and Rows
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatGridCard(icon = Icons.Default.Schedule, iconColor = Color(0xFF18FFFF), title = "Minutes listened", value = "0", modifier = Modifier.weight(1f))
                    StatGridCard(icon = Icons.Default.MusicNote, iconColor = Color(0xFFB04AE3), title = "Songs played", value = "5", modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatGridCard(icon = Icons.Default.ShowChart, iconColor = Color(0xFFFF4081), title = "Liked", value = "0", modifier = Modifier.weight(1f))
                    StatGridCard(icon = Icons.Default.LocalFireDepartment, iconColor = Color(0xFFFFB300), title = "Streak", value = "12d", modifier = Modifier.weight(1f))
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(24.dp)) }
        
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Listening activity", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("THIS WEEK", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyanPrimary, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF1A1A1A)).padding(horizontal = 8.dp, vertical = 4.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            // Mock chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceDark),
                contentAlignment = Alignment.BottomCenter
            ) {
                // A very simplified mock bar chart inside the area
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 40.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    val heights = listOf(30.dp, 50.dp, 20.dp, 80.dp, 60.dp, 20.dp, 70.dp)
                    heights.forEach { h ->
                        Box(modifier = Modifier.width(16.dp).height(h).clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)).background(CyanPrimary))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val days = listOf("M", "T", "W", "T", "F", "S", "S")
                    days.forEach { day ->
                        Text(day, color = OnBackgroundSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(24.dp)) }
        
        item {
            Column {
                Text("Top artists", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TopArtistCard(name = "SONU NIGAM")
                    TopArtistCard(name = "Talha Anjum")
                    TopArtistCard(name = "Young Stunners")
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(32.dp)) }
        
        item {
            Column {
                Text("Top songs", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(modifier = Modifier.height(16.dp))
                // Minimal placeholder for top songs (similar UI structure)
                 Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TopSongCard(name = "Downers at Dusk")
                    TopSongCard(name = "MAIN HOON NA")
                }
            }
        }
    }
}

@Composable
fun StatGridCard(icon: ImageVector, iconColor: Color, title: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(value, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(title, color = OnBackgroundSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun TopArtistCard(name: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(96.dp)) {
        Box(modifier = Modifier.size(96.dp).clip(CircleShape).background(Color(0xFF333333)))
        Spacer(modifier = Modifier.height(8.dp))
        Text(name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
fun TopSongCard(name: String) {
    Column(modifier = Modifier.width(120.dp)) {
        Box(modifier = Modifier.size(120.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF333333)))
        Spacer(modifier = Modifier.height(8.dp))
        Text(name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}
