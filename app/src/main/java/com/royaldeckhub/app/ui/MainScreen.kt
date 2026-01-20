package com.royaldeckhub.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.royaldeckhub.app.R
import com.royaldeckhub.app.ui.components.RoyalAppBar
import com.royaldeckhub.app.ui.navigation.Screen
import com.royaldeckhub.app.ui.screens.AboutScreen
import com.royaldeckhub.app.ui.screens.DetailFavScreen
import com.royaldeckhub.app.ui.screens.DetailItemScreen
import com.royaldeckhub.app.ui.screens.ElemListScreen
import com.royaldeckhub.app.ui.screens.FavListScreen
import com.royaldeckhub.app.ui.screens.ProfileScreen
import com.royaldeckhub.app.ui.theme.RoyalBlue
import com.royaldeckhub.app.ui.theme.RoyalGold

@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel()
) {
    val navController = rememberNavController()
    
    // State Collection
    val searchText by viewModel.searchText.collectAsState()
    val filteredElements by viewModel.filteredElements.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.let { androidx.compose.runtime.mutableStateOf(it) } // Wrapper
    
    val elements = viewModel.elements
    
    // Adaptive Layout
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val isExpanded = screenWidth > 600.dp
    
    val navItems = listOf(Screen.Home, Screen.Favorites, Screen.Profile, Screen.About)

    // Selection State for Master-Detail
    val selectedElement by viewModel.selectedElement.collectAsState()

    Row(modifier = Modifier.fillMaxSize()) {
        if (isExpanded) {
            RoyalNavRail(navController, navItems)
        }
        
        Scaffold(
            topBar = { RoyalTopBarWrapper(navController) },
            bottomBar = { 
                if (!isExpanded) {
                    RoyalBottomBar(navController, navItems)
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(padding)
            ) {
                composable(Screen.Home.route) {
                    if (isExpanded) {
                        RoyalMasterDetailLayout(
                            listContent = {
                                ElemListScreen(
                                    elements = filteredElements,
                                    favoriteIds = com.royaldeckhub.app.data.repository.MockRepository.favoriteIds,
                                    searchText = searchText,
                                    onSearchChange = viewModel::onSearchTextChange,
                                    onElementClick = { viewModel.selectElement(it) },
                                    onFavClick = viewModel::toggleFavorite,
                                    isExpanded = true
                                )
                            },
                            detailContent = {
                                if (selectedElement != null) {
                                    DetailItemScreen(
                                        element = selectedElement!!,
                                        isFavorite = viewModel.isFavorite(selectedElement!!.id),
                                        onFavClick = viewModel::toggleFavorite,
                                        isExpanded = true
                                    )
                                } else {
                                    EmptyDetailPlaceholder()
                                }
                            }
                        )
                    } else {
                        ElemListScreen(
                            elements = filteredElements,
                            favoriteIds = com.royaldeckhub.app.data.repository.MockRepository.favoriteIds,
                            searchText = searchText,
                            onSearchChange = viewModel::onSearchTextChange,
                            onElementClick = { element ->
                                navController.navigate(Screen.Detail.createRoute(element.name))
                            },
                            onFavClick = viewModel::toggleFavorite,
                            isExpanded = false
                        )
                    }
                }

                composable(Screen.Favorites.route) {
                    if (isExpanded) {
                         RoyalMasterDetailLayout(
                            listContent = {
                                FavListScreen(
                                    elements = viewModel.elements,
                                    favoriteIds = com.royaldeckhub.app.data.repository.MockRepository.favoriteIds,
                                    onElementClick = { viewModel.selectElement(it) },
                                    onRemoveFav = viewModel::toggleFavorite,
                                    isExpanded = true
                                )
                            },
                            detailContent = {
                                if (selectedElement != null) {
                                     DetailFavScreen(
                                        element = selectedElement!!,
                                        comments = viewModel.getComments(selectedElement!!.id),
                                        onAddComment = { viewModel.addComment(selectedElement!!.id, "New comment", "User") }
                                     )
                                } else {
                                    EmptyDetailPlaceholder()
                                }
                            }
                        )
                    } else {
                        FavListScreen(
                            elements = viewModel.elements,
                            favoriteIds = com.royaldeckhub.app.data.repository.MockRepository.favoriteIds,
                            onElementClick = { element ->
                                navController.navigate(Screen.FavDetail.createRoute(element.name))
                            },
                            onRemoveFav = viewModel::toggleFavorite,
                            isExpanded = false
                        )
                    }
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        isLoggedIn = viewModel.isLoggedIn,
                        onLoginToggle = viewModel::toggleLogin
                    )
                }

                composable(Screen.About.route) {
                    AboutScreen()
                }

                composable(Screen.Detail.route) { backStackEntry ->
                    val name = backStackEntry.arguments?.getString("elementName")
                    val element = name?.let { viewModel.getElementByName(it) }
                    
                    if (element != null) {
                        DetailItemScreen(
                            element = element,
                            isFavorite = viewModel.isFavorite(element.id),
                            onFavClick = viewModel::toggleFavorite,
                            isExpanded = false
                        )
                    } else {
                        Text(stringResource(R.string.details_not_found))
                    }
                }
                
                composable(Screen.FavDetail.route) { backStackEntry ->
                    val name = backStackEntry.arguments?.getString("elementName")
                    val element = name?.let { viewModel.getElementByName(it) }
                    
                    if (element != null) {
                         DetailFavScreen(
                            element = element,
                            comments = viewModel.getComments(element.id),
                            onAddComment = { viewModel.addComment(element.id, "New comment", "User") }
                         )
                    } else {
                        Text(stringResource(R.string.details_not_found))
                    }
                }
            }
        }
    }
}

@Composable
fun RoyalMasterDetailLayout(
    listContent: @Composable () -> Unit,
    detailContent: @Composable () -> Unit
) {
    Row(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            listContent()
        }
        Divider(modifier = Modifier
            .fillMaxHeight()
            .width(1.dp))
        Box(modifier = Modifier.weight(1f)) {
            detailContent()
        }
    }
}

@Composable
fun EmptyDetailPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(stringResource(R.string.select_item), style = MaterialTheme.typography.headlineSmall, color = Color.Gray)
    }
}

@Composable
fun RoyalTopBarWrapper(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    // Resolve Title from Screen logic
    // We can iterate over screens to find matching route
    val screenTitleRes = when {
        currentRoute == Screen.Home.route -> Screen.Home.titleResId
        currentRoute == Screen.Favorites.route -> Screen.Favorites.titleResId
        currentRoute == Screen.Profile.route -> Screen.Profile.titleResId
        currentRoute == Screen.About.route -> Screen.About.titleResId
        currentRoute?.startsWith("detail") == true -> R.string.card_details
        currentRoute?.startsWith("fav_detail") == true -> R.string.fav_details
        else -> R.string.app_name
    }

    val title = stringResource(screenTitleRes)
    val canNavigateBack = navController.previousBackStackEntry != null
    
    RoyalAppBar(
        title = title,
        canNavigateBack = canNavigateBack,
        navigateUp = { navController.navigateUp() }
    )
}

@Composable
fun RoyalBottomBar(navController: NavHostController, items: List<Screen>) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(containerColor = RoyalBlue) {
        items.forEach { screen ->
            val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
            NavigationBarItem(
                icon = { screen.icon?.let { Icon(it, contentDescription = stringResource(screen.titleResId)) } },
                label = { Text(stringResource(screen.titleResId)) },
                selected = isSelected,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = RoyalBlue,
                    selectedTextColor = RoyalGold,
                    indicatorColor = RoyalGold,
                    unselectedIconColor = Color.LightGray,
                    unselectedTextColor = Color.LightGray
                )
            )
        }
    }
}

@Composable
fun RoyalNavRail(navController: NavHostController, items: List<Screen>) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationRail(containerColor = RoyalBlue) {
        items.forEach { screen ->
            val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
            NavigationRailItem(
                icon = { screen.icon?.let { Icon(it, contentDescription = stringResource(screen.titleResId)) } },
                label = { Text(stringResource(screen.titleResId)) },
                selected = isSelected,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = RoyalBlue,
                    selectedTextColor = RoyalGold,
                    indicatorColor = RoyalGold,
                    unselectedIconColor = Color.LightGray,
                    unselectedTextColor = Color.LightGray
                )
            )
        }
    }
}
