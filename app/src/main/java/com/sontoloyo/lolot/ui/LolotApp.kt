package com.sontoloyo.lolot.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sontoloyo.lolot.R
import com.sontoloyo.lolot.ui.feed.FeedScreen
import com.sontoloyo.lolot.ui.profile.ProfileScreen
import com.sontoloyo.lolot.ui.search.SearchScreen
import com.sontoloyo.lolot.ui.settings.SettingsScreen
import com.sontoloyo.lolot.ui.theme.LolotPurple
import com.sontoloyo.lolot.ui.upload.UploadScreen

private enum class Tab(val route: String, val labelRes: Int, val icon: ImageVector) {
    Home("home", R.string.nav_home, Icons.Filled.Home),
    Search("search", R.string.nav_search, Icons.Filled.Search),
    Upload("upload", R.string.nav_upload, Icons.Filled.AddCircle),
    Profile("profile", R.string.nav_profile, Icons.Filled.Person),
    Settings("settings", R.string.nav_settings, Icons.Filled.Settings)
}

@Composable
fun LolotApp(vm: LolotViewModel = viewModel()) {
    val navController = rememberNavController()
    val state by vm.state.collectAsStateWithLifecycle()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    fun goTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = Color.Black,
        // Konten (terutama feed) tampil penuh; setiap layar mengatur inset sendiri.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(containerColor = Color.Black, contentColor = Color.White) {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = { goTo(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                        label = { Text(stringResource(tab.labelRes)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = LolotPurple,
                            unselectedIconColor = Color(0xFFB0B0B0),
                            unselectedTextColor = Color(0xFFB0B0B0)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Tab.Home.route) { FeedScreen(state, vm) }
            composable(Tab.Search.route) { SearchScreen(state, vm) }
            composable(Tab.Upload.route) { UploadScreen(vm, onUploaded = { goTo(Tab.Profile.route) }) }
            composable(Tab.Profile.route) { ProfileScreen(state, vm) }
            composable(Tab.Settings.route) { SettingsScreen(state, vm) }
        }
    }
}
