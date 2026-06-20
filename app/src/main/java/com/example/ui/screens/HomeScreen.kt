package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.data.MusicTrack
import com.example.ui.MusicViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MusicViewModel,
    onProfileClick: () -> Unit = {},
    onArtistClick: (String) -> Unit = {},
    onNavigateToMadeForYou: () -> Unit = {}
) {
    val history by viewModel.history.collectAsState()
    val minutesListened by viewModel.weeklyMinutes.collectAsState()
    val currentTrack by viewModel.currentTrack.collectAsState()
    val streakDays by viewModel.listeningStreak.collectAsState()

    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    androidx.compose.material3.pulltorefresh.PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            coroutineScope.launch {
                isRefreshing = true
                delay(1000) // Simulate network refresh
                isRefreshing = false
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(top = 40.dp, bottom = 120.dp) // space for status bar and bottom nav
        ) {
            item { HomeTopBar(onProfileClick = onProfileClick) }
            item { GreetingHeader() }
            item { HomeFilters() }
            item { Spacer(modifier = Modifier.height(24.dp)) }
            
            item { SectionTitle("Jump back in") }
            item { JumpBackInGrid(onTrackSelected = { viewModel.playTrack(it) }) }
            item { Spacer(modifier = Modifier.height(32.dp)) }
            
            item { SectionTitleWithAction("Made for you", onActionClick = onNavigateToMadeForYou) }
            item { MadeForYouRow(onTrackSelected = { viewModel.playTrack(it) }, onOptionsClick = { viewModel.showTrackOptions(it) }) }
            item { Spacer(modifier = Modifier.height(32.dp)) }

            item { SectionTitle("Your daily mixes") }
            item { DailyMixesRow() }
            item { Spacer(modifier = Modifier.height(32.dp)) }

            item { SectionTitle("Your top artists") }
            item { TopArtistsRow(onArtistClick = onArtistClick) }
            item { Spacer(modifier = Modifier.height(32.dp)) }

            item { SectionTitle("Hello Summer") }
            item { HelloSummerRow(onTrackSelected = { viewModel.playTrack(it) }, onOptionsClick = { viewModel.showTrackOptions(it) }) }
            item { Spacer(modifier = Modifier.height(32.dp)) }

            item { SectionTitle("Dancing on your own") }
            item { DancingOnYourOwnRow(onTrackSelected = { viewModel.playTrack(it) }, onOptionsClick = { viewModel.showTrackOptions(it) }) }
            item { Spacer(modifier = Modifier.height(32.dp)) }

            item { SectionTitle("More songs for you") }
            
            val moreSongsCount = 100 // endless scroll simulation
            val rows = moreSongsCount / 2
            items(rows) { rowIndex ->
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MoreSongItem(index = rowIndex * 2, onTrackSelected = { viewModel.playTrack(it) }, onOptionsClick = { viewModel.showTrackOptions(it) }, modifier = Modifier.weight(1f))
                    MoreSongItem(index = rowIndex * 2 + 1, onTrackSelected = { viewModel.playTrack(it) }, onOptionsClick = { viewModel.showTrackOptions(it) }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun HomeTopBar(onProfileClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF101018)),
                contentAlignment = Alignment.Center
            ) {
               Text("A", color = CyanPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
               // simple wave decoration
               Row(modifier = Modifier.padding(start = 28.dp, bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                   Box(modifier = Modifier.width(2.dp).height(8.dp).background(CyanPrimary))
                   Box(modifier = Modifier.width(2.dp).height(12.dp).background(PurpleAccent))
                   Box(modifier = Modifier.width(2.dp).height(6.dp).background(CyanPrimary))
               }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "ArsMusic",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SurfaceDark)
                .clickable { onProfileClick() }
        ) {
            Image(
                painter = rememberAsyncImagePainter("https://api.dicebear.com/7.x/avataaars/png?seed=Ars1"),
                contentDescription = "Profile",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun GreetingHeader() {
    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (currentHour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = greeting,
            fontSize = 16.sp,
            color = OnBackgroundSecondary,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = buildAnnotatedString {
                append("What sounds ")
                withStyle(
                    style = SpanStyle(
                        color = CyanPrimary // matching screenshot
                    )
                ) {
                    append("tonight?")
                }
            },
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            letterSpacing = (-0.5).sp
        )
    }
}

@Composable
fun HomeFilters() {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FilterChipSelected(text = "All")
        FilterChipUnselected(text = "Music")
        FilterChipUnselected(text = "Playlists")
        FilterChipUnselected(text = "Podcasts")
        FilterChipUnselected(text = "New")
    }
}

@Composable
fun FilterChipSelected(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(32.dp))
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        Text(text, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun FilterChipUnselected(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(32.dp))
            .background(SurfaceDark)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SectionTitle(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun SectionTitleWithAction(title: String, onActionClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text("See all >", fontSize = 14.sp, color = CyanPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { onActionClick() }.padding(4.dp))
    }
}

fun getImageUrl(title: String): String {
    val seed = kotlin.math.abs(title.hashCode())
    return "https://image.pollinations.ai/prompt/modern%20Music%20album%20cover%20art%20for%20${title.replace(" ", "%20")}?width=400&height=400&nologo=true&seed=$seed"
}

@Composable
fun JumpBackInGrid(onTrackSelected: (MusicTrack) -> Unit) {
    val items = listOf(
        Pair("Downers at Dusk", "Talha Anjum"),
        Pair("MAIN HOON NA", "Sonu Nigam"),
        Pair("Clones", "Young Stunners"),
        Pair("Laapata", "Jokhay")
    )
    val chunks = items.chunked(2)
    
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(chunks) { chunk ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                chunk.forEach { (title, artist) ->
                    val track = MusicTrack(id = title, title = title, artist = artist, thumbnailUrl = getImageUrl(title))
                    Row(
                        modifier = Modifier
                            .width(200.dp)
                            .height(56.dp)
                            .clip(RoundedCornerShape(6.dp)) 
                            .background(SurfaceDark)
                            .clickable { onTrackSelected(track) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(getImageUrl(title)),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxHeight()
                                .aspectRatio(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MadeForYouRow(onTrackSelected: (MusicTrack) -> Unit, onOptionsClick: (MusicTrack) -> Unit) {
    val items = listOf(
        Triple("Downers at Dusk", "Talha Anjum, Umair", "1"),
        Triple("Shikaar", "Talha Anjum, Jokhay", "2"),
        Triple("Mein Bas Kehna Chahta Hoon", "Bella", "3"),
        Triple("Srinagar Anthem", "SOS, Ahmer, NDS", "4"),
        Triple("COME THROUGH", "Umair", "5"),
        Triple("Blunt Force", "Hashim Ishaq", "6")
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(items) { (title, subtitle, id) ->
            val img = getImageUrl(title)
            val track = MusicTrack(id = id, title = title, artist = subtitle, thumbnailUrl = img)
            Column(modifier = Modifier.width(150.dp).clickable {
                onTrackSelected(track)
            }) {
                Image(
                    painter = rememberAsyncImagePainter(img),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(150.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(subtitle, color = OnBackgroundSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { onOptionsClick(track) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = OnBackgroundSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun DailyMixesRow() {
    val mixes = listOf("Daily Mix 1", "Daily Mix 2")
    val mixArtists = listOf("Talha Anjum · Umer Anjum", "Bella Indian Rapper · Straight Outta Srinagar SOS")
    
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(mixes.size) { index ->
            Column(modifier = Modifier.width(170.dp).clickable { }) {
                Box(modifier = Modifier.size(170.dp).clip(RoundedCornerShape(24.dp)).background(Color.Gray)) {
                    // grid of 4 images
                    Column {
                        Row(modifier = Modifier.weight(1f)) {
                            Image(rememberAsyncImagePainter(getImageUrl("${mixes[index]} a")), null, contentScale=ContentScale.Crop, modifier=Modifier.weight(1f).fillMaxHeight())
                            Image(rememberAsyncImagePainter(getImageUrl("${mixes[index]} b")), null, contentScale=ContentScale.Crop, modifier=Modifier.weight(1f).fillMaxHeight())
                        }
                        Row(modifier = Modifier.weight(1f)) {
                            Image(rememberAsyncImagePainter(getImageUrl("${mixes[index]} c")), null, contentScale=ContentScale.Crop, modifier=Modifier.weight(1f).fillMaxHeight())
                            Image(rememberAsyncImagePainter(getImageUrl("${mixes[index]} d")), null, contentScale=ContentScale.Crop, modifier=Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000)))))
                    Text(mixes[index], color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.align(Alignment.BottomStart).padding(start=16.dp, bottom=16.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(mixArtists[index], color = OnBackgroundSecondary, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun TopArtistsRow(onArtistClick: (String) -> Unit) {
    val artists = listOf("Siyaahi", "Naam Sujal", "Vichaar", "Taimour Baig")
    val colors = listOf(CyanPrimary, Color.Red, CyanPrimary, PurpleAccent)
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        items(artists.size) { i ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(96.dp).clickable { onArtistClick(artists[i]) }) {
                Box(modifier = Modifier.size(96.dp).clip(CircleShape).background(colors[i]), contentAlignment = Alignment.Center) {
                    if (i < 3) {
                       Text(artists[i].first().toString(), fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    } else {
                       Image(rememberAsyncImagePainter(getImageUrl(artists[i])), null, contentScale=ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(artists[i], color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun HelloSummerRow(onTrackSelected: (MusicTrack) -> Unit, onOptionsClick: (MusicTrack) -> Unit) {
    val items = listOf(
        Triple("Bekhayali", "Sachet Tandon", "7"),
        Triple("Bekhayali (Arijit Singh)", "Arijit Singh", "8"),
        Triple("Kaise Hua", "Vishal Mishra", "9")
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(items) { (title, subtitle, id) ->
            val img = getImageUrl(title)
            val track = MusicTrack(id = id, title = title, artist = subtitle, thumbnailUrl = img)
            Column(modifier = Modifier.width(150.dp).clickable {
                onTrackSelected(track)
            }) {
                Image(
                    painter = rememberAsyncImagePainter(img),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(150.dp).clip(RoundedCornerShape(24.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(subtitle, color = OnBackgroundSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { onOptionsClick(track) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = OnBackgroundSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun DancingOnYourOwnRow(onTrackSelected: (MusicTrack) -> Unit, onOptionsClick: (MusicTrack) -> Unit) {
    val items = listOf(
        Triple("Departure Lane", "Talha Anjum", "10"),
        Triple("Shikaar ", "Talha Anjum", "11"),
        Triple("COME THROUGH ", "Umair", "12")
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(items) { (title, subtitle, id) ->
            val img = getImageUrl(title)
            val track = MusicTrack(id = id, title = title, artist = subtitle, thumbnailUrl = img)
            Column(modifier = Modifier.width(150.dp).clickable {
                onTrackSelected(track)
            }) {
                Image(
                    painter = rememberAsyncImagePainter(img),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(150.dp).clip(RoundedCornerShape(24.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(subtitle, color = OnBackgroundSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { onOptionsClick(track) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = OnBackgroundSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun MoreSongItem(index: Int, onTrackSelected: (MusicTrack) -> Unit, onOptionsClick: (MusicTrack) -> Unit, modifier: Modifier = Modifier) {
    val items = listOf(
        Triple("Dhun", "Darcy, DEV", "13"),
        Triple("Mrignaini", "Karun", "14"),
        Triple("Masquerade", "Talha Anjum", "15"),
        Triple("Mumtaz", "Munawar Faruqui", "16"),
        Triple("BAAZ (feat. Jokhay)", "JJ47, Talhah Yunus", "17"),
        Triple("Clones ", "Young Stunners", "18")
    )
    val item = items[index % items.size]
    val title = item.first
    val subtitle = item.second
    val id = item.third + index // ensure unique IDs for endless scroll items
    val img = getImageUrl(title)
    val track = MusicTrack(id = id, title = title, artist = subtitle, thumbnailUrl = img)
    
    Column(modifier = modifier.clickable {
        onTrackSelected(track)
    }) {
        Image(
            painter = rememberAsyncImagePainter(img),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(24.dp))
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, color = OnBackgroundSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = { onOptionsClick(track) }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = "More", tint = OnBackgroundSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}


