package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: MainViewModel,
    onNavigateDetail: (String, String) -> Unit
) {
    val lang by viewModel.language.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val movies by viewModel.movies.collectAsState()
    val series by viewModel.series.collectAsState()

    // Filtered lists combining movies and series based on Arabic or English search terms
    val filteredResults = remember(movies, series, searchQuery, lang) {
        if (searchQuery.isBlank()) {
            emptyList()
        } else {
            val q = searchQuery.lowercase().trim()

            // Search in movies
            val movieResults = movies.filter {
                it.titleAr.lowercase().contains(q) ||
                it.titleEn.lowercase().contains(q) ||
                it.categoryAr.lowercase().contains(q) ||
                it.categoryEn.lowercase().contains(q)
            }.map { Pair("movie", it) }

            // Search in series
            val seriesResults = series.filter {
                it.titleAr.lowercase().contains(q) ||
                it.titleEn.lowercase().contains(q) ||
                it.categoryAr.lowercase().contains(q) ||
                it.categoryEn.lowercase().contains(q)
            }.map { Pair("series", it) }

            movieResults + seriesResults
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(top = 40.dp)
            .testTag("search_screen")
    ) {
        // Page Title
        Text(
            text = Localizer.get("search", lang),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // Custom Outlined TextField Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text(Localizer.get("search_hint", lang), color = Color.Gray, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon", tint = Color.LightGray) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear Search", tint = Color.LightGray)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFEAB308),
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Color(0xFFEAB308)
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("search_text_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Search Results display grid
        if (searchQuery.isBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search placeholder",
                        tint = Color.Gray.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = Localizer.get("search_hint", lang),
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
        } else if (filteredResults.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = Localizer.get("empty_search", lang),
                    color = Color.Gray,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().weight(1f)) {
                Text(
                    text = "${Localizer.get("search_results", lang)} (${filteredResults.size})",
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredResults) { (type, media) ->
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
}
