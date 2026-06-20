package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodels.MainViewModel
import com.example.utils.Localizer
import com.example.data.WatchHistoryEntity
import com.example.models.Movie
import com.example.models.Series
import com.example.models.SportMatch
import com.example.models.MatchStatus
import com.example.R

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateDetail: (String, String) -> Unit,
    onNavigateSearch: () -> Unit
) {
    val lang by viewModel.language.collectAsState()
    val movies by viewModel.movies.collectAsState()
    val series by viewModel.series.collectAsState()
    val matches by viewModel.matches.collectAsState()
    val userHistory by viewModel.watchHistory.collectAsState()

    val scrollState = rememberScrollState()

    val featuredMovies = remember(movies) { movies.take(3) }
    var activeFeaturedIndex by remember { mutableStateOf(0) }

    // Auto rotate featured banner slider every 5 seconds
    LaunchedEffect(key1 = featuredMovies) {
        if (featuredMovies.isNotEmpty()) {
            while (true) {
                kotlinx.coroutines.delay(5000)
                activeFeaturedIndex = (activeFeaturedIndex + 1) % featuredMovies.size
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .verticalScroll(scrollState)
            .testTag("home_screen")
    ) {
        // 1. Custom Hero Banner (Shahid / Netflix Slider)
        if (featuredMovies.isNotEmpty() && activeFeaturedIndex < featuredMovies.size) {
            val featured = featuredMovies[activeFeaturedIndex]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                // Banner Background image
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "Featured Background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.55f
                )

                // Atmospheric Gradient Cover overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF050505).copy(alpha = 0.2f),
                                    Color(0xFF050505).copy(alpha = 0.7f),
                                    Color(0xFF050505)
                                )
                            )
                        )
                )

                // Inline header controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "استراحة",
                        color = Color(0xFFEAB308),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )

                    Row {
                        IconButton(onClick = onNavigateSearch) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                        }
                        IconButton(onClick = { /* Simulated Notification indicator toggler */ }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
                        }
                    }
                }

                // Featured Description content on bottom inside the banner
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    // Category Badge
                    Surface(
                        color = Color(0xFFEAB308),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = Localizer.get("featured", lang),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF050505),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    // Film Title
                    Text(
                        text = if (lang == "ar") featured.titleAr else featured.titleEn,
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (lang == "ar") featured.categoryAr else featured.categoryEn,
                            color = Color.LightGray,
                            fontSize = 13.sp
                        )
                        Text(text = "•", color = Color.LightGray)
                        Text(text = "⭐ ${featured.rating}", color = Color(0xFFFFD700), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = "•", color = Color.LightGray)
                        Text(text = featured.year, color = Color.LightGray, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onNavigateDetail("movie", featured.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Black)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(Localizer.get("play", lang), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        // Sliding dots indicating which slide is active
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(start = 12.dp)
                        ) {
                            featuredMovies.forEachIndexed { i, _ ->
                                Box(
                                    modifier = Modifier
                                        .size(if (i == activeFeaturedIndex) 16.dp else 8.dp, 8.dp)
                                        .clip(CircleShape)
                                        .background(if (i == activeFeaturedIndex) Color(0xFFEAB308) else Color.Gray.copy(alpha = 0.5f))
                                        .animateContentSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Recently Watched Section (Dynamic from Database state!)
        if (userHistory.isNotEmpty()) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = Localizer.get("recent_watched", lang),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(userHistory.take(5)) { item ->
                        HistoryCard(item = item, lang = lang) {
                            onNavigateDetail(item.type.lowercase(), item.id)
                        }
                    }
                }
            }
        }

        // 3. LIVE & Matches Section (مباريات رياضية مباشرة)
        val liveMatches = remember(matches) { matches.filter { it.status == MatchStatus.LIVE } }
        if (liveMatches.isNotEmpty()) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Localizer.get("live", lang),
                        color = Color.Red,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Pulse effect
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(liveMatches) { match ->
                        MatchCardItem(match = match, lang = lang)
                    }
                }
            }
        }

        // 4. Trending Movies (أحدث الأفلام)
        Column(modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)) {
            Text(
                text = Localizer.get("latest_movies", lang),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(movies) { movie ->
                    MediaPosterCard(
                        title = if (lang == "ar") movie.titleAr else movie.titleEn,
                        category = if (lang == "ar") movie.categoryAr else movie.categoryEn,
                        rating = movie.rating,
                        year = movie.year,
                        accentColor = movie.accentColor,
                        onClick = { onNavigateDetail("movie", movie.id) }
                    )
                }
            }
        }

        // 5. Featured Series (المسلسلات المميزة)
        Column(modifier = Modifier.padding(top = 16.dp, bottom = 100.dp)) {
            Text(
                text = Localizer.get("series", lang),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(series) { show ->
                    MediaPosterCard(
                        title = if (lang == "ar") show.titleAr else show.titleEn,
                        category = if (lang == "ar") show.categoryAr else show.categoryEn,
                        rating = show.rating,
                        year = show.year,
                        accentColor = show.accentColor,
                        onClick = { onNavigateDetail("series", show.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun MediaPosterCard(
    title: String,
    category: String,
    rating: Double,
    year: String,
    accentColor: Long,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(135.dp)
            .height(200.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Elegant Background representing movie art using modern dynamic gradients & patterns
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(accentColor).copy(alpha = 0.65f),
                                Color(0xFF1A1A24)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(300f, 400f)
                        )
                    )
            )

            // Inner styling lines
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(0f, size.height * 0.2f),
                    end = Offset(size.width, size.height * 0.8f),
                    strokeWidth = 3f
                )
            }

            // Top score badge
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.TopEnd)
            ) {
                Text(
                    text = "⭐ $rating",
                    color = Color(0xFFFFD700),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            // Title & Info container at bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.8f),
                                Color.Black
                            )
                        )
                    )
                    .padding(8.dp)
                    .align(Alignment.BottomCenter)
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = category,
                        color = Color.LightGray,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                    Text(
                        text = year,
                        color = Color.LightGray,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
fun MatchCardItem(
    match: SportMatch,
    lang: String
) {
    Card(
        modifier = Modifier
            .width(260.dp)
            .height(110.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // League Indicator
            Text(
                text = if (lang == "ar") match.leagueAr else match.leagueEn,
                color = Color.Gray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Score Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Team A
                Text(
                    text = if (lang == "ar") match.teamAAr else match.teamAEn,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Score block
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Surface(
                        color = Color(0xFFEAB308),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "${match.scoreA ?: 0}",
                            color = Color(0xFF050505),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                    Text(text = ":", color = Color(0xFFEAB308), fontWeight = FontWeight.Bold)
                    Surface(
                        color = Color(0xFFEAB308),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "${match.scoreB ?: 0}",
                            color = Color(0xFF050505),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                }

                // Team B
                Text(
                    text = if (lang == "ar") match.teamBAr else match.teamBEn,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // LIVE & Channel Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${Localizer.get("live", lang)} ${match.matchTime}",
                        color = Color.Red,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = if (lang == "ar") match.channelsAr else match.channelsEn,
                    color = Color.LightGray,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun HistoryCard(
    item: WatchHistoryEntity,
    lang: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(85.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF2C2C35), Color(0xFF101015))
                        )
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Played",
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier
                        .size(36.dp)
                        .align(Alignment.Center)
                )

                // Bottom Played timeline simulated progress
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.Gray.copy(alpha = 0.4f))
                        .align(Alignment.BottomCenter)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .height(3.dp)
                            .background(Color(0xFFEAB308))
                    )
                }
            }

            // Info details
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = if (lang == "ar") item.titleAr else item.titleEn,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.type,
                    color = Color(0xFFEAB308),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
