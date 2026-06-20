package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.EsterahaTheme
import com.example.ui.viewmodels.MainViewModel
import com.example.utils.Localizer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val language by mainViewModel.language.collectAsState()
            val isDark by mainViewModel.isDarkTheme.collectAsState()

            val isArabic = remember(language) { language == "ar" }

            EsterahaTheme(darkTheme = isDark, isArabic = isArabic) {
                val navController = rememberNavController()

                // List of routes where the Bottom Navigation Bar should be visible
                val bottomNavigationRoutes = listOf("home", "movies", "series", "matches", "favorites")

                // Observe current route
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    modifier = Modifier.fillMaxSize().testTag("app_scaffold"),
                    containerColor = Color(0xFF050505),
                    bottomBar = {
                        if (currentRoute in bottomNavigationRoutes) {
                            NavigationBar(
                                containerColor = Color(0xFF0A0A0A),
                                contentColor = Color(0xFFEAB308),
                                modifier = Modifier.testTag("app_bottom_bar")
                            ) {
                                // Home Tab
                                NavigationBarItem(
                                    selected = currentRoute == "home",
                                    onClick = { navController.navigate("home") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    label = { Text(Localizer.get("home", language), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF050505),
                                        selectedTextColor = Color(0xFFEAB308),
                                        indicatorColor = Color(0xFFEAB308),
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    ),
                                    modifier = Modifier.testTag("bottom_tab_home")
                                )

                                // Movies Tab
                                NavigationBarItem(
                                    selected = currentRoute == "movies",
                                    onClick = { navController.navigate("movies") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    label = { Text(Localizer.get("movies", language), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Movies") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF050505),
                                        selectedTextColor = Color(0xFFEAB308),
                                        indicatorColor = Color(0xFFEAB308),
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    ),
                                    modifier = Modifier.testTag("bottom_tab_movies")
                                )

                                // Series Tab
                                NavigationBarItem(
                                    selected = currentRoute == "series",
                                    onClick = { navController.navigate("series") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    label = { Text(Localizer.get("series", language), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    icon = { Icon(Icons.Default.List, contentDescription = "Series") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF050505),
                                        selectedTextColor = Color(0xFFEAB308),
                                        indicatorColor = Color(0xFFEAB308),
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    ),
                                    modifier = Modifier.testTag("bottom_tab_series")
                                )

                                // Matches Tab
                                NavigationBarItem(
                                    selected = currentRoute == "matches",
                                    onClick = { navController.navigate("matches") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    label = { Text(Localizer.get("matches", language), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    icon = { Icon(Icons.Default.Star, contentDescription = "Matches") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF050505),
                                        selectedTextColor = Color(0xFFEAB308),
                                        indicatorColor = Color(0xFFEAB308),
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    ),
                                    modifier = Modifier.testTag("bottom_tab_matches")
                                )

                                // Favorites Tab
                                NavigationBarItem(
                                    selected = currentRoute == "favorites",
                                    onClick = { navController.navigate("favorites") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    label = { Text(Localizer.get("favorites", language), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF050505),
                                        selectedTextColor = Color(0xFFEAB308),
                                        indicatorColor = Color(0xFFEAB308),
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    ),
                                    modifier = Modifier.testTag("bottom_tab_favorites")
                                )

                                // Settings / Profile Custom Toggle Item
                                NavigationBarItem(
                                    selected = currentRoute == "profile" || currentRoute == "settings",
                                    onClick = { navController.navigate("profile") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    label = { Text(Localizer.get("settings", language), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF050505),
                                        selectedTextColor = Color(0xFFEAB308),
                                        indicatorColor = Color(0xFFEAB308),
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    ),
                                    modifier = Modifier.testTag("bottom_tab_settings")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(
                            bottom = if (currentRoute in bottomNavigationRoutes) innerPadding.calculateBottomPadding() else 0.dp
                        )
                    ) {
                        // 1. Splash Screen
                        composable("splash") {
                            SplashScreen(viewModel = mainViewModel) { destination ->
                                navController.navigate(destination) {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        }

                        // 2. Login & Registration Screen
                        composable("login") {
                            LoginRegisterScreen(viewModel = mainViewModel) {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        }

                        // 3. Main Drawer / Bottom sheets
                        composable("home") {
                            HomeScreen(
                                viewModel = mainViewModel,
                                onNavigateDetail = { type, id ->
                                    navController.navigate("detail/$type/$id")
                                },
                                onNavigateSearch = {
                                    navController.navigate("search")
                                }
                            )
                        }

                        composable("movies") {
                            MoviesScreen(viewModel = mainViewModel) { type, id ->
                                navController.navigate("detail/$type/$id")
                            }
                        }

                        composable("series") {
                            SeriesScreen(viewModel = mainViewModel) { type, id ->
                                navController.navigate("detail/$type/$id")
                            }
                        }

                        composable("matches") {
                            MatchesScreen(viewModel = mainViewModel)
                        }

                        composable("favorites") {
                            FavoritesScreen(viewModel = mainViewModel) { type, id ->
                                navController.navigate("detail/$type/$id")
                            }
                        }

                        composable("search") {
                            SearchScreen(viewModel = mainViewModel) { type, id ->
                                navController.navigate("detail/$type/$id")
                            }
                        }

                        composable("profile") {
                            ProfileScreen(
                                viewModel = mainViewModel,
                                onLogout = {
                                    navController.navigate("login") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("settings") {
                            SettingsScreen(viewModel = mainViewModel)
                        }

                        // 4. Content Cinematic Details Screen
                        composable(
                            route = "detail/{type}/{id}",
                            arguments = listOf(
                                navArgument("type") { type = NavType.StringType },
                                navArgument("id") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val type = backStackEntry.arguments?.getString("type") ?: ""
                            val id = backStackEntry.arguments?.getString("id") ?: ""
                            DetailScreen(
                                type = type,
                                id = id,
                                viewModel = mainViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
