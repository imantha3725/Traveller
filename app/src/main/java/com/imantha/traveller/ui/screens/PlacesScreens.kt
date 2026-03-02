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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.imantha.traveller.data.local.entity.PlaceEntity
import com.imantha.traveller.ui.components.*
import com.imantha.traveller.ui.theme.TealPrimary
import com.imantha.traveller.util.*
import com.imantha.traveller.viewmodel.OperationState
import com.imantha.traveller.viewmodel.PlacesViewModel
import com.imantha.traveller.viewmodel.WeatherUiState
import kotlinx.coroutines.launch
import java.io.File
import kotlinx.coroutines.delay
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacesScreen(navController: NavHostController, vm: PlacesViewModel = viewModel()) {
    val places by vm.places.collectAsState()
    val query by vm.searchQuery.collectAsState()
    LaunchedEffect(Unit) {
        vm.syncPlaces()
    }

    Scaffold(
        topBar = { TravellerHeader() },
        bottomBar = { TravellerBottomBar(navController) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { navController.navigate(Screen.AddPlace.route) },
                icon = { Icon(Icons.Default.Add, null) }, text = { Text("Add Place") },
                containerColor = TealPrimary, contentColor = Color.White, shape = RoundedCornerShape(50))
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(value = query, onValueChange = { vm.updateQuery(it) },
                placeholder = { Text("Search places...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { vm.updateQuery("") }) { Icon(Icons.Default.Clear, null) } },
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(50), singleLine = true)
            if (places.isEmpty()) {
                EmptyState("No places yet!\nTap + to add a destination 🗺️",
                    icon = { Icon(Icons.Default.TravelExplore, null, Modifier.size(64.dp), tint = TealPrimary) })
            } else {
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(places, key = { it.id }) { place ->
                        PlaceCard(place, onClick = { navController.navigate(Screen.PlaceDetail.createRoute(place.id)) })
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun PlaceCard(place: PlaceEntity, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(3.dp)) {
        Column {
            if (place.photoUrl.isNotEmpty()) {
                Box {
                    AsyncImage(model = if (place.photoUrl.startsWith("/")) File(place.photoUrl) else place.photoUrl,
                        contentDescription = null, modifier = Modifier.fillMaxWidth().height(140.dp),
                        contentScale = ContentScale.Crop)
                    if (place.isMustVisit) Surface(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                        color = Color(0xFFF59E0B), shape = RoundedCornerShape(50)) {
                        Text("⭐ Must Visit", Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(place.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                        Text(String.format("%.1f", place.averageRating), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(place.description, maxLines = 2, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (place.category.isNotEmpty()) FilterChip(selected = false, onClick = {}, label = { Text(place.category, fontSize = 11.sp) }, shape = RoundedCornerShape(50))
                    if (place.openTime.isNotEmpty()) FilterChip(selected = false, onClick = {}, label = { Text("🕒 ${place.openTime}", fontSize = 11.sp) }, shape = RoundedCornerShape(50))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceDetailScreen(navController: NavHostController, placeId: Int, vm: PlacesViewModel = viewModel()) {
    LaunchedEffect(placeId) { vm.loadPlace(placeId) }
    val place by vm.selectedPlace.collectAsState()
    val reviews by vm.reviews.collectAsState()
    val weather by vm.weather.collectAsState()
    LaunchedEffect(place) { place?.let { vm.fetchWeather(it.name) } }
    if (place == null) { LoadingScreen(); return }

    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewRating by remember { mutableStateOf(5f) }
    var reviewComment by remember { mutableStateOf("") }

    if (showReviewDialog) AlertDialog(
        onDismissRequest = { showReviewDialog = false },
        title = { Text("Write a Review") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row { (1..5).forEach { star -> IconButton(onClick = { reviewRating = star.toFloat() }) {
                    Icon(if (star <= reviewRating) Icons.Default.Star else Icons.Default.StarBorder, null, tint = Color(0xFFF59E0B)) } } }
                OutlinedTextField(value = reviewComment, onValueChange = { reviewComment = it },
                    label = { Text("Your review") }, minLines = 3, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = { TextButton(onClick = { vm.submitReview(placeId, reviewRating, reviewComment); showReviewDialog = false }) { Text("Submit") } },
        dismissButton = { TextButton(onClick = { showReviewDialog = false }) { Text("Cancel") } },
        shape = RoundedCornerShape(20.dp))

    Scaffold(topBar = {
        TopAppBar(title = { Text(place!!.name, maxLines = 1) },
            navigationIcon = { IconButton(onClick = { navController.navigateUp() }) { Icon(Icons.Default.ArrowBack, null) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = TealPrimary,
                titleContentColor = Color.White, navigationIconContentColor = Color.White))
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                if (place!!.photoUrl.isNotEmpty()) AsyncImage(
                    model = if (place!!.photoUrl.startsWith("/")) File(place!!.photoUrl) else place!!.photoUrl,
                    contentDescription = null, modifier = Modifier.fillMaxWidth().height(240.dp), contentScale = ContentScale.Crop)
            }
            item {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(place!!.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Star, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                                Text("${String.format("%.1f", place!!.averageRating)} (${place!!.reviewCount} reviews)", fontSize = 13.sp)
                            }
                        }
                        if (place!!.isMustVisit) Surface(color = Color(0xFFF59E0B), shape = RoundedCornerShape(50)) {
                            Text("⭐ Must Visit", Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    when (val w = weather) {
                        is WeatherUiState.Success -> WeatherMiniCard("${w.data.main.temp.toInt()}°C",
                            w.data.weather.firstOrNull()?.description ?: "", "${w.data.name}, ${w.data.sys.country}",
                            modifier = Modifier.fillMaxWidth())
                        else -> {}
                    }
                    Text(place!!.description, fontSize = 14.sp, lineHeight = 22.sp)
                    if (place!!.openTime.isNotEmpty()) PlaceInfoRow(Icons.Default.AccessTime, "Hours", "${place!!.openTime} – ${place!!.closeTime}")
                    if (place!!.dressCode.isNotEmpty()) PlaceInfoRow(Icons.Default.Checkroom, "Dress Code", place!!.dressCode)
                    if (place!!.safetyTips.isNotEmpty()) PlaceInfoRow(Icons.Default.Security, "Safety Tips", place!!.safetyTips)
                    if (place!!.localPhrases.isNotEmpty()) PlaceInfoRow(Icons.Default.Translate, "Local Phrases", place!!.localPhrases)
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Reviews", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    OutlinedButton(onClick = { showReviewDialog = true }, shape = RoundedCornerShape(50)) { Text("Write Review", fontSize = 12.sp) }
                }
            }
            if (reviews.isEmpty()) item { Text("No reviews yet — be the first!", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp)) }
            items(reviews) { review ->
                Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            UserAvatar(review.userName.firstOrNull()?.uppercase() ?: "T", size = 32)
                            Column(Modifier.weight(1f)) {
                                Text(review.userName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row { (1..5).forEach { star -> Icon(if (star <= review.rating) Icons.Default.Star else Icons.Default.StarBorder, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(12.dp)) } }
                            }
                            OutlinedButton(onClick = { vm.upvoteReview(review) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp), shape = RoundedCornerShape(50)) {
                                Icon(Icons.Default.ThumbUp, null, Modifier.size(12.dp)); Spacer(Modifier.width(2.dp)); Text("${review.upvotes}", fontSize = 11.sp)
                            }
                        }
                        Text(review.comment, fontSize = 13.sp)
                        Text(formatDate(review.timestamp), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun PlaceInfoRow(icon: ImageVector, label: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, null, tint = TealPrimary, modifier = Modifier.size(18.dp))
            Column {
                Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = TealPrimary)
                Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlaceScreen(navController: NavHostController, vm: PlacesViewModel = viewModel()) {
    val opState by vm.operationState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationHelper = remember { LocationHelper(context) }

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var openTime by remember { mutableStateOf("") }
    var closeTime by remember { mutableStateOf("") }
    var dressCode by remember { mutableStateOf("") }
    var safetyTips by remember { mutableStateOf("") }
    var localPhrases by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf(0.0) }
    var lng by remember { mutableStateOf(0.0) }
    var locationName by remember { mutableStateOf("") }
    var locationLoading by remember { mutableStateOf(false) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var capturedUri by remember { mutableStateOf<Uri?>(null) }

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

    val categories = listOf("Temple", "Beach", "Restaurant", "Museum", "Market", "Hotel", "Park", "Adventure", "Other")

    Scaffold(snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(title = { Text("Add New Place") },
                navigationIcon = { IconButton(onClick = { navController.navigateUp() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TealPrimary,
                    titleContentColor = Color.White, navigationIconContentColor = Color.White))
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Place Name *") },
                leadingIcon = { Icon(Icons.Default.Place, null) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") },
                minLines = 3, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Category", fontSize = 13.sp, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        categories.forEach { cat -> FilterChip(selected = category == cat, onClick = { category = cat },
                            label = { Text(cat, fontSize = 11.sp) }, shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primaryContainer, selectedLabelColor = TealPrimary)) }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = openTime, onValueChange = { openTime = it }, label = { Text("Open") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = closeTime, onValueChange = { closeTime = it }, label = { Text("Close") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
            }
            OutlinedTextField(value = dressCode, onValueChange = { dressCode = it }, label = { Text("Dress Code") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = safetyTips, onValueChange = { safetyTips = it }, label = { Text("Safety Tips") }, minLines = 2, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = localPhrases, onValueChange = { localPhrases = it }, label = { Text("Local Phrases") }, minLines = 2, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Photo", fontSize = 13.sp, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                    if (photoUri != null) AsyncImage(model = photoUri, contentDescription = null, modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { cameraPermission.launch(Manifest.permission.CAMERA) }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Icon(Icons.Default.CameraAlt, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Camera", fontSize = 12.sp) }
                        OutlinedButton(onClick = { galleryLauncher.launch("image/*") }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Icon(Icons.Default.PhotoLibrary, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Gallery", fontSize = 12.sp) }
                    }
                }
            }
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.LocationOn, null, tint = TealPrimary)
                    Column(Modifier.weight(1f)) {
                        Text("Location", fontSize = 13.sp, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                        Text(when { locationLoading -> "Getting location..."; locationName.isNotEmpty() -> locationName; else -> "Not set" }, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (locationLoading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = TealPrimary)
                    else OutlinedButton(onClick = { locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) }, shape = RoundedCornerShape(50)) { Text("Get GPS", fontSize = 12.sp) }
                }
            }
            Spacer(Modifier.height(8.dp))
            PillButton("Add Place", onClick = { vm.addPlace(name, description, lat, lng, photoUri, openTime, closeTime, dressCode, safetyTips, localPhrases, category) }, modifier = Modifier.fillMaxWidth(), loading = opState is OperationState.Loading)
        }
    }
}