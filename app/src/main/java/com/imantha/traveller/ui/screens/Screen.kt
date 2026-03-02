package com.imantha.traveller.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Splash        : Screen("splash")
    object Login         : Screen("login")
    object Register      : Screen("register")
    object Home          : Screen("home")
    object TripList      : Screen("trips")
    object CreateTrip    : Screen("trip/create")
    object TripDetail    : Screen("trip/{tripId}") { fun createRoute(id: Int) = "trip/$id" }
    object Journal       : Screen("journal")
    object CreateJournal : Screen("journal/create")
    object JournalDetail : Screen("journal/{entryId}") { fun createRoute(id: Int) = "journal/$id" }
    object Places        : Screen("places")
    object AddPlace      : Screen("places/add")
    object PlaceDetail   : Screen("places/{placeId}") { fun createRoute(id: Int) = "places/$id" }
    object Tips          : Screen("tips")
    object AddTip        : Screen("tips/add")
    object EditTrip    : Screen("trip/edit/{tripId}") { fun createRoute(id: Int) = "trip/edit/$id" }
    object EditJournal : Screen("journal/edit/{entryId}") { fun createRoute(id: Int) = "journal/edit/$id" }
}

data class BottomNavItem(val screen: Screen, val icon: ImageVector, val activeIcon: ImageVector, val label: String)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home,    Icons.Filled.Cottage,       Icons.Filled.Cottage,       "Home"),
    BottomNavItem(Screen.TripList,Icons.Filled.Luggage,       Icons.Filled.Luggage,       "Trips"),
    BottomNavItem(Screen.Journal, Icons.Filled.AutoStories,   Icons.Filled.AutoStories,   "Journal"),
    BottomNavItem(Screen.Places,  Icons.Filled.TravelExplore, Icons.Filled.TravelExplore, "Places"),
    BottomNavItem(Screen.Tips,    Icons.Filled.Lightbulb,     Icons.Filled.Lightbulb,     "Tips"),
)