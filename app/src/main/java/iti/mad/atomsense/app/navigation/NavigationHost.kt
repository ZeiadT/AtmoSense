package iti.mad.atomsense.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import iti.mad.atomsense.ui.presentation.home.screen.HomeScreen

@Composable
fun NavigationHost(navController: NavHostController, modifier: Modifier) {
    NavHost(navController = navController, startDestination = Screen.Home) {
        composable<Screen.Home> { HomeScreen(modifier) }
    }
}