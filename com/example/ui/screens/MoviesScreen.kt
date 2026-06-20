package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun MoviesScreen(
    viewModel: MainViewModel,
    onNavigateDetail: (String, String) -> Unit
) {
    val lang by viewModel.language.collectAsState()
    val movies by viewModel.movies.collectAsState()
    val selectedCategory by viewModel.selectedMovieCategory.collectAsState()

    // Dynamically collect unique categories
    val categories = remember(movies, lang) {
        val unique = movies.map { if (lang == "ar") it.categoryAr else it.categoryEn }.distinct()
        listOf(Localizer.get("all", lang)) + unique
    }

    val filteredMovies = remember(movies, selectedCategory, lang) {
        if (selectedCategory == null || selectedCategory == Localizer.get("all", lang)) {
            movies
        } else {
            movies.filter {
                val cat = if (lang == "ar") it.categoryAr else it.categoryEn
                cat == selectedCategory
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(top = 40.dp)
            .testTag("movies_screen")
    ) {
        // Page Title
        Text(
            text = Localizer.get("movies", lang),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // Horizontal Category Filter Chips row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            items(categories) { category ->
                val isSelected = if (selectedCategory == null) category == Localizer.get("all", lang) else category == selectedCategory
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (category == Localizer.get("all", lang)) {
                            viewModel.selectMovieCategory(null)
                        } else {
                            viewModel.selectMovieCategory(category)
                        }
                    },
                    label = {
                        Text(
                            text = category,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color(0xFF121212),
                        labelColor = Color.LightGray,
                        selectedContainerColor = Color(0xFFEAB308),
                        selectedLabelColor = Color(0xFF050505)
                    ),
                    border = null,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.testTag("movie_chip_${category.lowercase().replace(" ", "_")}")
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Grid contents representation
        if (filteredMovies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = Localizer.get("empty_search", lang),
                    color = Color.Gray,
                    fontSize = 15.sp
                )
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
                items(filteredMovies) { movie ->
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
    }
}
