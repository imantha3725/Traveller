package com.imantha.traveller.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.imantha.traveller.data.local.entity.TripEntity
import com.imantha.traveller.data.local.entity.TripPlaceEntity
import com.imantha.traveller.ui.components.*
import com.imantha.traveller.ui.theme.TealPrimary
import com.imantha.traveller.util.formatDate
import com.imantha.traveller.viewmodel.OperationState
import com.imantha.traveller.viewmodel.TripViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripListScreen(navController: NavHostController, vm: TripViewModel = viewModel()) {
    val trips by vm.trips.collectAsState()
    LaunchedEffect(Unit) { vm.syncFromFirestore() }
    Scaffold(
        topBar = { TravellerHeader() },
        bottomBar = { TravellerBottomBar(navController) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { navController.navigate(Screen.CreateTrip.route) },
                icon = { Icon(Icons.Default.Add, null) }, text = { Text("New Trip") },
                containerColor = TealPrimary, contentColor = Color.White, shape = RoundedCornerShape(50))
        }
    ) { padding ->
        if (trips.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                EmptyState("No trips planned yet!\nTap + to create your first adventure ✈️",
                    icon = { Icon(Icons.Default.Luggage, null, Modifier.size(64.dp), tint = TealPrimary) })
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(trips, key = { it.id }) { trip ->
                    TripCard(
                        trip = trip,
                        onClick = { navController.navigate(Screen.TripDetail.createRoute(trip.id)) },
                        onDelete = { vm.deleteTrip(trip) },
                        onEdit = { navController.navigate(Screen.EditTrip.createRoute(trip.id)) }
                    )
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun TripCard(trip: TripEntity, onClick: () -> Unit, onDelete: () -> Unit, onEdit: () -> Unit) {
    var showDelete by remember { mutableStateOf(false) }
    if (showDelete) AlertDialog(onDismissRequest = { showDelete = false },
        title = { Text("Delete Trip") }, text = { Text("Delete '${trip.title}'?") },
        confirmButton = { TextButton(onClick = { onDelete(); showDelete = false }) { Text("Delete", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancel") } },
        shape = RoundedCornerShape(20.dp))

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(3.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(trip.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("📍 ${trip.destination}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, null, tint = TealPrimary) }
                IconButton(onClick = { showDelete = true }) { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) }
            }
            AssistChip(onClick = {},
                label = { Text("${formatDate(trip.startDate)} → ${formatDate(trip.endDate)}", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.CalendarToday, null, Modifier.size(14.dp)) },
                shape = RoundedCornerShape(50))
            if (trip.notes.isNotEmpty()) Text(trip.notes, fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTripScreen(navController: NavHostController, tripId: Int = 0, vm: TripViewModel = viewModel()) {
    val opState by vm.operationState.collectAsState()
    val selectedTrip by vm.selectedTrip.collectAsState()
    
    var title by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var startDate by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var endDate by remember { mutableLongStateOf(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(tripId) {
        if (tripId != 0) vm.loadTrip(tripId)
        else vm.resetOperationState()
    }

    LaunchedEffect(selectedTrip) {
        selectedTrip?.let {
            if (tripId != 0) {
                title = it.title
                destination = it.destination
                notes = it.notes
                startDate = it.startDate
                endDate = it.endDate
            }
        }
    }

    LaunchedEffect(opState) {
        when (opState) {
            is OperationState.Success -> { vm.resetOperationState(); navController.navigateUp() }
            is OperationState.Error -> { snackbar.showSnackbar((opState as OperationState.Error).message); vm.resetOperationState() }
            else -> {}
        }
    }

    if (showStartPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = startDate)
        DatePickerDialog(onDismissRequest = { showStartPicker = false },
            confirmButton = { TextButton(onClick = { state.selectedDateMillis?.let { startDate = it }; showStartPicker = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { showStartPicker = false }) { Text("Cancel") } },
            shape = RoundedCornerShape(20.dp)) { DatePicker(state = state) }
    }
    if (showEndPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = endDate)
        DatePickerDialog(onDismissRequest = { showEndPicker = false },
            confirmButton = { TextButton(onClick = { state.selectedDateMillis?.let { endDate = it }; showEndPicker = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { showEndPicker = false }) { Text("Cancel") } },
            shape = RoundedCornerShape(20.dp)) { DatePicker(state = state) }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(title = { Text(if (tripId == 0) "Plan New Trip" else "Edit Trip") },
                navigationIcon = { IconButton(onClick = { navController.navigateUp() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TealPrimary,
                    titleContentColor = Color.White, navigationIconContentColor = Color.White))
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Trip Title *") },
                leadingIcon = { Icon(Icons.Default.Flight, null) }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = destination, onValueChange = { destination = it }, label = { Text("Destination *") },
                leadingIcon = { Icon(Icons.Default.LocationOn, null) }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Trip Dates", fontWeight = FontWeight.SemiBold, color = TealPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { showStartPicker = true }, modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Start", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatDate(startDate), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                        OutlinedButton(onClick = { showEndPicker = true }, modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("End", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatDate(endDate), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Notes, null) }, minLines = 3, maxLines = 5,
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.weight(1f))
            PillButton(if (tripId == 0) "Create Trip" else "Save Changes", 
                onClick = { vm.saveTrip(id = tripId, title = title, destination = destination, startDate = startDate, endDate = endDate, notes = notes) },
                modifier = Modifier.fillMaxWidth(), loading = opState is OperationState.Loading)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(navController: NavHostController, tripId: Int, vm: TripViewModel = viewModel()) {
    LaunchedEffect(tripId) { vm.loadTrip(tripId) }
    val trip by vm.selectedTrip.collectAsState()
    val tripPlaces by vm.tripPlaces.collectAsState()
    if (trip == null) { LoadingScreen(); return }

    Scaffold(topBar = {
        TopAppBar(title = { Text(trip!!.title, maxLines = 1) },
            navigationIcon = { IconButton(onClick = { navController.navigateUp() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
            actions = {
                IconButton(onClick = { navController.navigate(Screen.EditTrip.createRoute(trip!!.id)) }) {
                    Icon(Icons.Default.Edit, null)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = TealPrimary,
                titleContentColor = Color.White, navigationIconContentColor = Color.White))
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("📍 ${trip!!.destination}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("${formatDate(trip!!.startDate)} → ${formatDate(trip!!.endDate)}", fontSize = 13.sp)
                        if (trip!!.notes.isNotEmpty()) Text(trip!!.notes, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { Text("Itinerary", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TealPrimary) }
            if (tripPlaces.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Box(Modifier.padding(24.dp).fillMaxWidth(), Alignment.Center) {
                            Text("No places added yet.\nGo to Places to add spots to your trip.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                tripPlaces.groupBy { it.dayNumber }.forEach { (day, places) ->
                    item { Text("Day $day", fontWeight = FontWeight.Bold, color = TealPrimary, fontSize = 14.sp) }
                    items(places) { tp ->
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Place, null, tint = TealPrimary)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Place #${tp.placeId}", 
                                        fontWeight = FontWeight.Medium)
                                    Text("${tp.visitTime}", 
                                        fontSize = 12.sp, 
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
