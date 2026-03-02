package com.imantha.traveller.ui.screens

import androidx.compose.runtime.Composable
import androidx.navigation.*
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*

@Composable
fun TravellerNavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route)        { SplashScreen(navController) }
        composable(Screen.Login.route)         { LoginScreen(navController) }
        composable(Screen.Register.route)      { RegisterScreen(navController) }
        composable(Screen.Home.route)          { HomeScreen(navController) }
        composable(Screen.TripList.route)      { TripListScreen(navController) }
        composable(Screen.CreateTrip.route)    { CreateTripScreen(navController) }
        composable(Screen.TripDetail.route,
            arguments = listOf(navArgument("tripId") { type = NavType.IntType })
        ) { TripDetailScreen(navController, it.arguments?.getInt("tripId") ?: 0) }
        composable(Screen.Journal.route)       { JournalScreen(navController) }
        composable(Screen.CreateJournal.route) { CreateJournalScreen(navController) }
        composable(Screen.JournalDetail.route,
            arguments = listOf(navArgument("entryId") { type = NavType.IntType })
        ) { JournalDetailScreen(navController, it.arguments?.getInt("entryId") ?: 0) }
        composable(Screen.Places.route)        { PlacesScreen(navController) }
        composable(Screen.AddPlace.route)      { AddPlaceScreen(navController) }
        composable(Screen.PlaceDetail.route,
            arguments = listOf(navArgument("placeId") { type = NavType.IntType })
        ) { PlaceDetailScreen(navController, it.arguments?.getInt("placeId") ?: 0) }
        composable(Screen.Tips.route)          { TipsScreen(navController) }
        composable(Screen.AddTip.route)        { AddTipScreen(navController) }

        composable(
            Screen.EditTrip.route,
            arguments = listOf(navArgument("tripId") { type = NavType.IntType })
        ) { CreateTripScreen(navController, it.arguments?.getInt("tripId") ?: 0) }

        composable(
            Screen.EditJournal.route,
            arguments = listOf(navArgument("entryId") { type = NavType.IntType })
        ) { EditJournalScreen(navController, it.arguments?.getInt("entryId") ?: 0) }
    }

}

fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
