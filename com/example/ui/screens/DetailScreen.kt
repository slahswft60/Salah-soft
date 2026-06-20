package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.models.Episode
import com.example.models.Season
import com.example.R

@Composable
fun DetailScreen(
    type: String, // "movie" or "series"
    id: String,
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val lang by viewModel.language.collectAsState()
    val movies by viewModel.movies.collectAsState()
    val series by viewModel.series.collectAsState()
    val favorites by viewModel.favorites.collectAsState()

    // 1. Resolve content
    val movieContent = remember(movies, id) { movies.firstOrNull { it.id == id } }
    val seriesContent = remember(series, id) { series.firstOrNull { it.id == id } }

    val title = if (type == "movie") {
        movieContent?.let { if (lang == "ar") it.titleAr else it.titleEn } ?: ""
    } else {
        seriesContent?.let { if (lang == "ar") it.titleAr else it.titleEn } ?: ""
    }

    val desc = if (type == "movie") {
        movieContent?.let { if (lang == "ar") it.descriptionAr else it.descriptionEn } ?: ""
    } else {
        seriesContent?.let { if (lang == "ar") it.descriptionAr else it.descriptionEn } ?: ""
    }

    val category = if (type == "movie") {
        movieContent?.let { if (lang == "ar") it.categoryAr else it.categoryEn } ?: ""
    } else {
        seriesContent?.let { if (lang == "ar") it.categoryAr else it.categoryEn } ?: ""
    }

    val rating = if (type == "movie") movieContent?.rating ?: 0.0 else seriesContent?.rating ?: 0.0
    val year = if (type == "movie") movieContent?.year ?: "" else seriesContent?.year ?: ""
    val duration = if (type == "movie") {
        movieContent?.let { if (lang == "ar") it.durationAr else it.durationEn } ?: ""
    } else ""

    val accentColor = if (type == "movie") movieContent?.accentColor ?: 0xFFE50914 else seriesContent?.accentColor ?: 0xFFE50914

    // 2. Favorite State
    val isFav = favorites.any { it.id == id }

    // 3. Series-specific states (Seasons selection)
    var selectedSeasonIndex by remember { mutableStateOf(0) }
    val seasons = seriesContent?.seasons ?: emptyList()
    val currentSeason = if (seasons.isNotEmpty() && selectedSeasonIndex < seasons.size) seasons[selectedSeasonIndex] else null

    // 4. Interactive Simulation Play triggers
    var isSimulatedPlaying by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .testTag("detail_screen")
    ) {
        // Vertical scrollable viewport
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Hero Billboard block
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = "Details cover background",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.5f
                    )

                    // Cinematic atmospheric shading
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF050505).copy(alpha = 0.7f),
                                        Color(0xFF050505)
                                    )
                                )
                            )
                    )

                    // Toolbar overlay with Back Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp, start = 12.dp, end = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (lang == "ar") Icons.Default.ArrowForward else Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }

                        IconButton(
                            onClick = { viewModel.toggleFavorite(id, type.uppercase()) },
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFav) Color(0xFFEAB308) else Color.White
                            )
                        }
                    }

                    // Metadata Overlay Box on center-bottom
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Surface(
                            color = Color(0xFFEAB308),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = category,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF050505),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "⭐ $rating", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "•", color = Color.Gray)
                            Text(text = year, color = Color.LightGray, fontSize = 14.sp)
                            if (type == "movie") {
                                Text(text = "•", color = Color.Gray)
                                Text(text = duration, color = Color.LightGray, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // Description block & Main Watch Simulator CTA
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = desc,
                        color = Color.LightGray,
                        fontSize = 14.sp,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    if (type == "movie") {
                        // Watch Movie CTA
                        Button(
                            onClick = {
                                isSimulatedPlaying = true
                                viewModel.markAsWatched(id, "MOVIE", movieContent?.titleAr ?: "", movieContent?.titleEn ?: "")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEAB308)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("play_movie_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color(0xFF050505))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Localizer.get("play", lang),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF050505)
                            )
                        }
                    }
                }
            }

            // Series-specific content: Seasons selectors & Episodes display lists
            if (type == "series" && seasons.isNotEmpty()) {
                // Seasons Tabs Header
                item {
                    Text(
                        text = Localizer.get("seasons", lang),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )

                    ScrollableTabRow(
                        selectedTabIndex = selectedSeasonIndex,
                        containerColor = Color.Transparent,
                        contentColor = Color(0xFFEAB308),
                        edgePadding = 16.dp,
                        divider = {},
                        indicator = { tabPositions ->
                            if (selectedSeasonIndex < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSeasonIndex]),
                                    color = Color(0xFFEAB308)
                                )
                            }
                        }
                    ) {
                        seasons.forEachIndexed { index, season ->
                            Tab(
                                selected = selectedSeasonIndex == index,
                                onClick = { selectedSeasonIndex = index },
                                text = {
                                    Text(
                                        text = if (lang == "ar") season.titleAr else season.titleEn,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Listing Episodes for selected season
                if (currentSeason != null) {
                    items(currentSeason.episodes) { episode ->
                        EpisodeCardItem(
                            episode = episode,
                            lang = lang,
                            onPlay = {
                                // Simulate play and add series (episode context) to watch history database
                                isSimulatedPlaying = true
                                val seriesNameAr = "${seriesContent?.titleAr} - ${currentSeason.titleAr} - حلقة ${episode.number}"
                                val seriesNameEn = "${seriesContent?.titleEn} - ${currentSeason.titleEn} - Ep ${episode.number}"
                                viewModel.markAsWatched(id, "SERIES", seriesNameAr, seriesNameEn)
                            }
                        )
                    }
                }
            }
        }

        // Animated full overlay simulator representing video watching content
        AnimatedVisibility(
            visible = isSimulatedPlaying,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Pulse live play icon
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEAB308).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Playing video",
                            tint = Color(0xFFEAB308),
                            modifier = Modifier.size(54.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "جاري تشغيل: $title",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Simulating premium media stream. Added to watch history.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = { isSimulatedPlaying = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                    ) {
                        Text("إغلاق المشغل / Close Player", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun EpisodeCardItem(
    episode: Episode,
    lang: String,
    onPlay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Title & number
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${episode.number}. ${if (lang == "ar") episode.titleAr else episode.titleEn}",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lang == "ar") episode.durationAr else episode.durationEn,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }

                // Interactive Watch Circle
                IconButton(
                    onClick = onPlay,
                    modifier = Modifier
                        .background(Color(0xFFEAB308), CircleShape)
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play Episode",
                        tint = Color(0xFF050505),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Episode summary
            Text(
                text = if (lang == "ar") episode.descriptionAr else episode.descriptionEn,
                color = Color.LightGray,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
