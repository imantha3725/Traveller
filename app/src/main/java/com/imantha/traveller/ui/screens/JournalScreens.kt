package com.imantha.traveller.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.imantha.traveller.ui.components.*
import com.imantha.traveller.ui.theme.TealPrimary
import com.imantha.traveller.util.*
import com.imantha.traveller.viewmodel.JournalViewModel
import com.imantha.traveller.viewmodel.OperationState
import kotlinx.coroutines.launch
import java.io.File
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(navController: NavHostController, vm: JournalViewModel = viewModel()) {
    val entries by vm.entries.collectAsState()
    val query by vm.searchQuery.collectAsState()
    LaunchedEffect(Unit) { vm.syncFromFirestore() }
    Scaffold(
        topBar = { TravellerHeader() },
        bottomBar = { TravellerBottomBar(navController) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Screen.CreateJournal.route) },
                icon = { Icon(Icons.Default.Add, null) }, text = { Text("New Entry") },
                containerColor = TealPrimary, contentColor = Color.White, shape = RoundedCornerShape(50))
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query, onValueChange = { vm.updateQuery(it) },
                placeholder = { Text("Search journal...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { vm.updateQuery("") }) { Icon(Icons.Default.Clear, null) } },
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(50), singleLine = true)
            if (entries.isEmpty()) {
                EmptyState("No journal entries yet!\nTap + to capture your first memory 📝",
                    icon = { Icon(Icons.Default.AutoStories, null, Modifier.size(64.dp), tint = TealPrimary) })
            } else {
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(entries, key = { it.id }) { entry ->
                        JournalCard(
                            title = entry.title, content = entry.content, mood = entry.mood,
                            location = entry.locationName, date = formatDateTime(entry.timestamp),
                            photoUrl = entry.photoUrl,
                            onClick = { navController.navigate(Screen.JournalDetail.createRoute(entry.id)) },
                            onDelete = { vm.deleteEntry(entry) })
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun JournalCard(title: String, content: String, mood: String, location: String,
                date: String, photoUrl: String, onClick: () -> Unit, onDelete: () -> Unit) {
    var showDelete by remember { mutableStateOf(false) }
    if (showDelete) AlertDialog(onDismissRequest = { showDelete = false },
        title = { Text("Delete Entry") }, text = { Text("Delete '$title'?") },
        confirmButton = { TextButton(onClick = { onDelete(); showDelete = false }) { Text("Delete", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancel") } },
        shape = RoundedCornerShape(20.dp))

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(2.dp)) {
        Column {
            if (photoUrl.isNotEmpty()) {
                AsyncImage(model = if (photoUrl.startsWith("/")) File(photoUrl) else photoUrl,
                    contentDescription = null, modifier = Modifier.fillMaxWidth().height(140.dp),
                    contentScale = ContentScale.Crop)
            }
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (mood.isNotEmpty()) { Text(mood, fontSize = 20.sp); Spacer(Modifier.width(8.dp)) }
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { showDelete = true }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    }
                }
                Text(content, maxLines = 2, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (location.isNotEmpty()) Text("📍 $location", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("· $date", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateJournalScreen(navController: NavHostController, vm: JournalViewModel = viewModel()) {
    val opState by vm.operationState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationHelper = remember { LocationHelper(context) }

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var capturedUri by remember { mutableStateOf<Uri?>(null) }
    var lat by remember { mutableStateOf(0.0) }
    var lng by remember { mutableStateOf(0.0) }
    var locationName by remember { mutableStateOf("") }
    var locationLoading by remember { mutableStateOf(false) }

    LaunchedEffect(opState) {
        when (opState) {
            is OperationState.Success -> { vm.resetOperationState(); navController.navigateUp() }
            is OperationState.Error -> { snackbar.showSnackbar((opState as OperationState.Error).message); vm.resetOperationState() }
            else -> {}
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()) { ok -> if (ok) photoUri = capturedUri }

    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val uri = createImageUri(context)
            capturedUri = uri
            cameraLauncher.launch(uri)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> uri?.let { photoUri = it } }
    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true
                || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch {
                locationLoading = true
                delay(500)
                val loc = locationHelper.getCurrentLocation()
                if (loc != null) {
                    lat = loc.latitude
                    lng = loc.longitude
                    locationName = locationHelper.getLocationName(lat, lng)
                }
                locationLoading = false
            }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(title = { Text("New Journal Entry") },
                navigationIcon = { IconButton(onClick = { navController.navigateUp() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TealPrimary,
                    titleContentColor = Color.White, navigationIconContentColor = Color.White))
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") },
                leadingIcon = { Icon(Icons.Default.Title, null) }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            // Mood selector
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("How are you feeling?", fontSize = 13.sp, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        moods.forEach { (emoji, label) ->
                            FilterChip(selected = mood == emoji, onClick = { mood = if (mood == emoji) "" else emoji },
                                label = { Text("$emoji $label", fontSize = 11.sp) }, shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = TealPrimary))
                        }
                    }
                }
            }

            OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Write your story *") },
                minLines = 5, maxLines = 10, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            // Photo picker
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Photo", fontSize = 13.sp, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                    if (photoUri != null) {
                        AsyncImage(model = photoUri, contentDescription = null,
                            modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { cameraPermission.launch(Manifest.permission.CAMERA) },
                            shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.CameraAlt, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp)); Text("Camera", fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = { galleryLauncher.launch("image/*") },
                            shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.PhotoLibrary, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp)); Text("Gallery", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Location
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.LocationOn, null, tint = TealPrimary)
                    Column(Modifier.weight(1f)) {
                        Text("Location", fontSize = 13.sp, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                        Text(when { locationLoading -> "Getting location..."; locationName.isNotEmpty() -> locationName; else -> "Not set" },
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (locationLoading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = TealPrimary)
                    else OutlinedButton(onClick = {
                        locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    }, shape = RoundedCornerShape(50)) { Text("Get GPS", fontSize = 12.sp) }
                }
            }

            Spacer(Modifier.height(8.dp))
            PillButton("Save Entry",
                onClick = { vm.saveEntry(id = 0, title = title, content = content, mood = mood, photoUri = photoUri, lat = lat, lng = lng, locationName = locationName) },
                modifier = Modifier.fillMaxWidth(), loading = opState is OperationState.Loading)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalDetailScreen(navController: NavHostController, entryId: Int, vm: JournalViewModel = viewModel()) {
    LaunchedEffect(entryId) { vm.loadEntry(entryId) }
    val entry by vm.selectedEntry.collectAsState()
    if (entry == null) { LoadingScreen(); return }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text(text = entry!!.title, maxLines = 1) },
            navigationIcon = {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.Default.ArrowBack, null)
                }
            },
            actions = {
                IconButton(onClick = {
                    navController.navigate(Screen.EditJournal.createRoute(entryId))
                }) {
                    Icon(Icons.Default.Edit, null, tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = TealPrimary,
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White
            )
        )
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (entry!!.photoUrl.isNotEmpty()) {
                AsyncImage(model = if (entry!!.photoUrl.startsWith("/")) File(entry!!.photoUrl) else entry!!.photoUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (entry!!.mood.isNotEmpty()) Text(entry!!.mood, fontSize = 28.sp)
                Column {
                    Text(entry!!.title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(formatDateTime(entry!!.timestamp), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (entry!!.locationName.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.LocationOn, null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                    Text(entry!!.locationName, fontSize = 13.sp, color = TealPrimary)
                }
            }
            HorizontalDivider()
            Text(entry!!.content, fontSize = 15.sp, lineHeight = 24.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditJournalScreen(
    navController: NavHostController,
    entryId: Int,
    vm: JournalViewModel = viewModel()
) {
    LaunchedEffect(entryId) { vm.loadEntry(entryId) }
    val entry by vm.selectedEntry.collectAsState()
    val opState by vm.operationState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    // Pre-fill fields when entry loads
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf("") }

    LaunchedEffect(entry) {
        entry?.let {
            title = it.title
            content = it.content
            mood = it.mood
        }
    }

    LaunchedEffect(opState) {
        when (opState) {
            is OperationState.Success -> {
                vm.resetOperationState()
                navController.navigateUp()
            }
            is OperationState.Error -> {
                snackbar.showSnackbar((opState as OperationState.Error).message)
                vm.resetOperationState()
            }
            else -> {}
        }
    }

    if (entry == null) { LoadingScreen(); return }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Edit Journal Entry") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TealPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = title, onValueChange = { title = it },
                label = { Text("Title *") },
                leadingIcon = { Icon(Icons.Default.Title, null) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Mood selector
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mood", fontSize = 13.sp,
                        color = TealPrimary, fontWeight = FontWeight.SemiBold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        moods.forEach { (emoji, label) ->
                            FilterChip(
                                selected = mood == emoji,
                                onClick = { mood = if (mood == emoji) "" else emoji },
                                label = { Text("$emoji $label", fontSize = 11.sp) },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = TealPrimary
                                )
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = content, onValueChange = { content = it },
                label = { Text("Content *") },
                minLines = 6, maxLines = 12,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(8.dp))
            PillButton(
                "Save Changes",
                onClick = {
                    vm.saveEntry(
                        id = entryId,
                        title = title,
                        content = content,
                        mood = mood,
                        photoUri = null, // Don't change photo during basic edit
                        lat = entry?.latitude ?: 0.0,
                        lng = entry?.longitude ?: 0.0,
                        locationName = entry?.locationName ?: ""
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                loading = opState is OperationState.Loading
            )
        }
    }
}
