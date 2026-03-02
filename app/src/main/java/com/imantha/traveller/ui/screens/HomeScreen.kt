package com.imantha.traveller.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.imantha.traveller.data.local.entity.JournalEntryEntity
import com.imantha.traveller.data.local.entity.TripEntity
import com.imantha.traveller.ui.components.*
import com.imantha.traveller.ui.theme.TealBright
import com.imantha.traveller.ui.theme.TealPrimary
import com.imantha.traveller.util.*
import com.imantha.traveller.viewmodel.HomeViewModel
import com.imantha.traveller.viewmodel.WeatherUiState
import java.util.concurrent.TimeUnit

@Composable
fun HomeScreen(navController: NavHostController, vm: HomeViewModel = viewModel()) {
    val trips by vm.recentTrips.collectAsState(initial = emptyList())
    val journals by vm.recentJournals.collectAsState(initial = emptyList())
    val weather by vm.weather.collectAsState()
    val name = vm.displayName

    LaunchedEffect(trips) {
        trips.firstOrNull()?.let { vm.fetchWeather(it.destination.split(",").first().trim()) }
    }

    Scaffold(bottomBar = { TravellerBottomBar(navController) },
        containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {


            item {
                Box(Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(TealPrimary, TealBright)))
                    .padding(horizontal = 20.dp, vertical = 20.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Centered logo
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.TravelExplore, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Traveller", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                                color = Color.White, letterSpacing = 1.sp)
                        }
                        // Greeting row
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(getGreeting(name), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Where to next? ✈️", fontSize = 13.sp, color = Color.White.copy(0.85f))
                            }
                            UserAvatar(initial = getInitial(name), size = 46)
                        }
                    }
                }
            }

            // ── Weather card ──────────────────────────────────────────────────
            item {
                when (val w = weather) {
                    is WeatherUiState.Success -> WeatherMiniCard(
                        "${w.data.main.temp.toInt()}°C",
                        w.data.weather.firstOrNull()?.description ?: "",
                        "${w.data.name}, ${w.data.sys.country}",
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
                    is WeatherUiState.Loading -> Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = TealPrimary)
                    }
                    else -> {}
                }
            }

            // ── Stats row ─────────────────────────────────────────────────────
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Trips",   trips.size.toString(),   Icons.Filled.Luggage,     Modifier.weight(1f))
                    StatCard("Journal", journals.size.toString(), Icons.Filled.AutoStories, Modifier.weight(1f))
                    StatCard("Days",
                        trips.sumOf { TimeUnit.MILLISECONDS.toDays(it.endDate - it.startDate).coerceAtLeast(0) }.toString(),
                        Icons.Filled.CalendarMonth, Modifier.weight(1f))
                }
            }

            //  Upcoming trip banner
            val upcoming = trips.filter { it.startDate > System.currentTimeMillis() }.minByOrNull { it.startDate }
            if (upcoming != null) {
                item {
                    val daysLeft = TimeUnit.MILLISECONDS.toDays(upcoming.startDate - System.currentTimeMillis())
                    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("🗓️", fontSize = 28.sp)
                            Column(Modifier.weight(1f)) {
                                Text("Upcoming Trip", fontSize = 11.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
                                Text(upcoming.destination, fontWeight = FontWeight.Bold)
                                Text("in $daysLeft days · ${formatDate(upcoming.startDate)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = TealPrimary)
                        }
                    }
                }
            }

            // Quick actions
            item {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quick Actions", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Triple("+ Trip",    Icons.Default.Luggage,       Screen.CreateTrip.route),
                            Triple("+ Journal", Icons.Default.AutoStories,   Screen.CreateJournal.route),
                            Triple("+ Place",   Icons.Default.TravelExplore, Screen.AddPlace.route),
                            Triple("+ Tip",     Icons.Default.Lightbulb,     Screen.AddTip.route),
                        ).forEach { (label, icon, route) ->
                            AssistChip(onClick = { navController.navigate(route) },
                                label = { Text(label, fontSize = 11.sp) },
                                leadingIcon = { Icon(icon, null, Modifier.size(14.dp)) },
                                shape = RoundedCornerShape(50),
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    labelColor = TealPrimary, leadingIconContentColor = TealPrimary))
                        }
                    }
                }
            }

            // ── Recent Trips ──────────────────────────────────────────────────
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Recent Trips", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    TextButton(onClick = { navController.navigate(Screen.TripList.route) }) { Text("View all", color = TealPrimary, fontSize = 13.sp) }
                }
            }
            if (trips.isEmpty()) {
                item { HomeEmptyCard("No trips yet — plan your first adventure! ✈️") }
            } else {
                items(trips.take(3), key = { it.id }) { trip: TripEntity ->
                    HomeItemCard(
                        icon = { Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer), Alignment.Center) { Icon(Icons.Filled.Luggage, null, tint = TealPrimary, modifier = Modifier.size(24.dp)) } },
                        title = trip.title, subtitle = "📍 ${trip.destination}",
                        meta = "${formatDate(trip.startDate)} → ${formatDate(trip.endDate)}",
                        onClick = { navController.navigate(Screen.TripDetail.createRoute(trip.id)) })
                }
            }

            // ── Recent Journal ────────────────────────────────────────────────
            item {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Recent Journal", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    TextButton(onClick = { navController.navigate(Screen.Journal.route) }) { Text("View all", color = TealPrimary, fontSize = 13.sp) }
                }
            }
            if (journals.isEmpty()) {
                item { HomeEmptyCard("No journal entries yet — capture your memories! 📓") }
            } else {
                items(journals.take(3), key = { it.id }) { entry: JournalEntryEntity ->
                    HomeItemCard(
                        icon = { Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.secondaryContainer), Alignment.Center) { Text(entry.mood.ifEmpty { "📓" }, fontSize = 22.sp) } },
                        title = entry.title, subtitle = if (entry.locationName.isNotEmpty()) "📍 ${entry.locationName}" else "",
                        meta = formatDate(entry.timestamp),
                        onClick = { navController.navigate(Screen.JournalDetail.createRoute(entry.id)) })
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun HomeItemCard(icon: @Composable () -> Unit, title: String, subtitle: String, meta: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            icon()
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                if (subtitle.isNotEmpty()) Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(meta, fontSize = 11.sp, color = TealPrimary)
            }
            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun HomeEmptyCard(text: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Box(Modifier.fillMaxWidth().padding(20.dp), Alignment.Center) {
            Text(text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}
