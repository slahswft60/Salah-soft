package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodels.MainViewModel
import com.example.utils.Localizer

@Composable
fun FavoritesScreen(
    viewModel: MainViewModel,
    onNavigateDetail: (String, String) -> Unit
) {
    val lang by viewModel.language.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val movies by viewModel.movies.collectAsState()
    val series by viewModel.series.collectAsState()

    // Map Room favorites entities back to actual Movies and Series structures
    val favoriteItems = remember(favorites, movies, series) {
        favorites.mapNotNull { favEntity ->
            if (favEntity.type == "MOVIE") {
                val found = movies.firstOrNull { it.id == favEntity.id }
                if (found != null) Pair("movie", found) else null
            } else {
                val found = series.firstOrNull { it.id == favEntity.id }
                if (found != null) Pair("series", found) else null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(top = 40.dp)
            .testTag("favorites_screen")
    ) {
        // Page Title
        Text(
            text = Localizer.get("favorites", lang),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (favoriteItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "No Favorites",
                        tint = Color.Gray.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = Localizer.get("no_fav", lang),
                        color = Color.Gray,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                items(favoriteItems) { (type, media) ->
                    if (media is com.example.models.Movie) {
                        MediaPosterCard(
                            title = if (lang == "ar") media.titleAr else media.titleEn,
                            category = if (lang == "ar") media.categoryAr else media.categoryEn,
                            rating = media.rating,
                            year = media.year,
                            accentColor = media.accentColor,
                            onClick = { onNavigateDetail(type, media.id) }
                        )
                    } else if (media is com.example.models.Series) {
                        MediaPosterCard(
                            title = if (lang == "ar") media.titleAr else media.titleEn,
                            category = if (lang == "ar") media.categoryAr else media.categoryEn,
                            rating = media.rating,
                            year = media.year,
                            accentColor = media.accentColor,
                            onClick = { onNavigateDetail(type, media.id) }
                        )
                    }
                }
            }
        }
    }
}
