package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.ui.MusicViewModel
import com.example.ui.theme.*

enum class ProfileSheet {
    NONE, LIKED_SONGS, DOWNLOADS, SETTINGS, ABOUT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: MusicViewModel, onNavigateToDownloads: () -> Unit = {}) {
    var activeSheet by remember { mutableStateOf(ProfileSheet.NONE) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 40.dp, bottom = 120.dp)
    ) {
        Text(
            "Profile",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Profile Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceDark)
                .padding(24.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = rememberAsyncImagePainter("https://api.dicebear.com/7.x/avataaars/png?seed=Ars1"),
                        contentDescription = "Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("ArsMusic Listener", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Free Plan · since 2026", color = OnBackgroundSecondary, fontSize = 14.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ProfileStatItem("0", "MIN")
                    ProfileStatItem("5", "PLAYS")
                    ProfileStatItem("0", "LIKED")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Menu List
        Column(modifier = Modifier.padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(SurfaceDark)) {
            ProfileListItem(icon = Icons.Default.FavoriteBorder, title = "Liked songs", trailingText = "0", onClick = { activeSheet = ProfileSheet.LIKED_SONGS })
            ProfileListItem(icon = Icons.Default.Download, title = "Downloads", trailingText = "1", onClick = { onNavigateToDownloads() })
            ProfileListItem(icon = Icons.Default.PersonAdd, title = "Invite a friend", onClick = {})
            ProfileListItem(icon = Icons.Default.Settings, title = "Settings", onClick = { activeSheet = ProfileSheet.SETTINGS })
            ProfileListItem(icon = Icons.Default.Info, title = "About ArsMusic", onClick = { activeSheet = ProfileSheet.ABOUT })
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            "ArsMusic — Your A to Z music streaming experience.",
            color = OnBackgroundSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = buildAnnotatedString {
                append("Developer ")
                withStyle(style = SpanStyle(color = CyanPrimary, fontWeight = FontWeight.Bold)) {
                    append("@arsdevs")
                }
            },
            color = OnBackgroundSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (activeSheet != ProfileSheet.NONE) {
        ModalBottomSheet(
            onDismissRequest = { activeSheet = ProfileSheet.NONE },
            sheetState = sheetState,
            containerColor = SurfaceDark,
            dragHandle = null
        ) {
            when (activeSheet) {
                ProfileSheet.LIKED_SONGS -> LikedSongsSheet(onClose = { activeSheet = ProfileSheet.NONE })
                ProfileSheet.SETTINGS -> SettingsSheet(onClose = { activeSheet = ProfileSheet.NONE })
                ProfileSheet.ABOUT -> AboutSheet(onClose = { activeSheet = ProfileSheet.NONE })
                else -> {}
            }
        }
    }
}

@Composable
fun ProfileStatItem(value: String, label: String) {
    Column(
        modifier = Modifier.width(90.dp).height(64.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF10131A)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = OnBackgroundSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ProfileListItem(icon: ImageVector, title: String, trailingText: String? = null, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = OnBackgroundSecondary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        if (trailingText != null) {
            Text(trailingText, color = OnBackgroundSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(12.dp))
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = OnBackgroundSecondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun LikedSongsSheet(onClose: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Liked Songs", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose, modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0x33FFFFFF))) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(modifier = Modifier.height(48.dp))
        Text(
            "No liked songs yet. Tap the heart on any song!",
            color = OnBackgroundSecondary,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Composable
fun DownloadsSheet(onClose: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("Downloads", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(32.dp))
        
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color(0xFF10131A)).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("No downloads yet.", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Songs you download will appear here for offline playback.",
                color = OnBackgroundSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text("Download Songs", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
        Spacer(modifier = Modifier.height(64.dp))
    }
}

@Composable
fun SettingsSheet(onClose: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Settings", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose, modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0x33FFFFFF))) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        
        SettingsItem(Icons.Default.Palette, "Appearance", "Dark")
        SettingsItem(Icons.Default.MusicNote, "Audio Quality", "Highest", valueColor = CyanPrimary)
        SettingsItem(Icons.Default.Notifications, "Notifications", "On")
        SettingsItem(Icons.Default.Download, "Download Quality", "Highest", valueColor = CyanPrimary)
        SettingsItem(Icons.Default.Lock, "Privacy", null)
        SettingsItem(Icons.Default.Info, "Help & Feedback", null)
        
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {}, // pretend copy
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF20242F)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp)
        ) {
            Text("Copied", color = Color.White)
        }
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun SettingsItem(icon: ImageVector, title: String, value: String?, valueColor: Color = OnBackgroundSecondary) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { }.padding(vertical = 16.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = OnBackgroundSecondary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
        if (value != null) {
            Text(value, color = valueColor, fontSize = 14.sp)
        }
    }
}

@Composable
fun AboutSheet(onClose: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("About ArsMusic", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose, modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0x33FFFFFF))) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFF10131A)),
                contentAlignment = Alignment.Center
            ) {
                Text("A", color = CyanPrimary, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("ArsMusic", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Version 1.0.0", color = OnBackgroundSecondary, fontSize = 14.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "ArsMusic is a premium, independent music streaming application designed to deliver the best listening experience. Stream millions of songs, discover new artists, create playlists, and enjoy your music offline — all for free.",
            color = OnBackgroundSecondary,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        AboutFeatureItem(Icons.Default.MusicNote, "Millions of songs available")
        AboutFeatureItem(Icons.Default.Download, "Offline downloads")
        AboutFeatureItem(Icons.Default.CheckCircle, "No ads, ever")
        AboutFeatureItem(Icons.Default.FavoriteBorder, "Personalized recommendations")
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = buildAnnotatedString {
                append("Developed with ❤️ by ")
                withStyle(style = SpanStyle(color = CyanPrimary, fontWeight = FontWeight.Bold)) {
                    append("@arsdevs")
                }
            },
            color = OnBackgroundSecondary,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )
    }
}

@Composable
fun AboutFeatureItem(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text, color = Color.White, fontSize = 15.sp)
    }
}
