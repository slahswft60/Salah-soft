package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodels.MainViewModel
import com.example.utils.Localizer
import com.example.models.SportMatch
import com.example.models.MatchStatus

@Composable
fun MatchesScreen(viewModel: MainViewModel) {
    val lang by viewModel.language.collectAsState()
    val matches by viewModel.matches.collectAsState()

    var activeStatusFilter by remember { mutableStateOf<MatchStatus?>(null) }

    val filteredMatches = remember(matches, activeStatusFilter) {
        if (activeStatusFilter == null) {
            matches
        } else {
            matches.filter { it.status == activeStatusFilter }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(top = 40.dp)
            .testTag("matches_screen")
    ) {
        // Page Title
        Text(
            text = Localizer.get("today_matches", lang),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // Status Tabs (LIVE, UPCOMING, FINISHED, ALL)
        ScrollableTabRow(
            selectedTabIndex = when (activeStatusFilter) {
                null -> 0
                MatchStatus.LIVE -> 1
                MatchStatus.UPCOMING -> 2
                MatchStatus.FINISHED -> 3
            },
            containerColor = Color.Transparent,
            contentColor = Color(0xFFEAB308),
            edgePadding = 16.dp,
            divider = {},
            indicator = { tabPositions ->
                val index = when (activeStatusFilter) {
                    null -> 0
                    MatchStatus.LIVE -> 1
                    MatchStatus.UPCOMING -> 2
                    MatchStatus.FINISHED -> 3
                }
                if (index < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[index]),
                        color = Color(0xFFEAB308)
                    )
                }
            },
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Tab(
                selected = activeStatusFilter == null,
                onClick = { activeStatusFilter = null },
                text = { Text(Localizer.get("all", lang), fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeStatusFilter == MatchStatus.LIVE,
                onClick = { activeStatusFilter = MatchStatus.LIVE },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color.Red)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Localizer.get("live", lang), fontWeight = FontWeight.Bold)
                    }
                }
            )
            Tab(
                selected = activeStatusFilter == MatchStatus.UPCOMING,
                onClick = { activeStatusFilter = MatchStatus.UPCOMING },
                text = { Text(Localizer.get("upcoming", lang), fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeStatusFilter == MatchStatus.FINISHED,
                onClick = { activeStatusFilter = MatchStatus.FINISHED },
                text = { Text(Localizer.get("finished", lang), fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // List of Matches
        if (filteredMatches.isEmpty()) {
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
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                items(filteredMatches) { match ->
                    MatchLargeCard(match = match, lang = lang)
                }
            }
        }
    }
}

@Composable
fun MatchLargeCard(
    match: SportMatch,
    lang: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
        border = if (match.status == MatchStatus.LIVE) BorderStroke(1.dp, Color(0xFFEAB308)) else BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: League & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == "ar") match.leagueAr else match.leagueEn,
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                // Match Status badge
                Surface(
                    color = when (match.status) {
                        MatchStatus.LIVE -> Color.Red
                        MatchStatus.UPCOMING -> Color.DarkGray
                        MatchStatus.FINISHED -> Color(0xFF4CAF50)
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = when (match.status) {
                            MatchStatus.LIVE -> Localizer.get("live", lang)
                            MatchStatus.UPCOMING -> Localizer.get("upcoming", lang)
                            MatchStatus.FINISHED -> Localizer.get("finished", lang)
                        },
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            // Teams & Score details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Team A Label
                Text(
                    text = if (lang == "ar") match.teamAAr else match.teamAEn,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Center Score or Time Block
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    if (match.status == MatchStatus.UPCOMING) {
                        // Show upcoming schedule
                        Text(
                            text = match.matchTime,
                            color = Color(0xFFEAB308),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = if (lang == "ar") match.matchDateAr else match.matchDateEn,
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    } else {
                        // Show Score
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = if (match.status == MatchStatus.LIVE) Color(0xFFEAB308) else Color.Gray.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${match.scoreA ?: 0}",
                                    color = if (match.status == MatchStatus.LIVE) Color(0xFF050505) else Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Text(
                                text = ":",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Surface(
                                color = if (match.status == MatchStatus.LIVE) Color(0xFFEAB308) else Color.Gray.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${match.scoreB ?: 0}",
                                    color = if (match.status == MatchStatus.LIVE) Color(0xFF050505) else Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (match.status == MatchStatus.LIVE) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = match.matchTime,
                                color = Color.Red,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Team B Label
                Text(
                    text = if (lang == "ar") match.teamBAr else match.teamBEn,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Footer Broadcasters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${Localizer.get("channels_trans", lang)}: ${if (lang == "ar") match.channelsAr else match.channelsEn}",
                    color = Color.Gray,
                    fontSize = 11.sp
                )

                if (match.status == MatchStatus.LIVE) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(Color.Red)
                        )
                        Text(
                            text = Localizer.get("live", lang),
                            color = Color.Red,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
