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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.imantha.traveller.data.local.entity.TravelTipEntity
import com.imantha.traveller.ui.components.*
import com.imantha.traveller.ui.theme.TealPrimary
import com.imantha.traveller.util.formatDate
import com.imantha.traveller.viewmodel.OperationState
import com.imantha.traveller.viewmodel.TravelTipsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsScreen(navController: NavHostController, vm: TravelTipsViewModel = viewModel()) {
    val tips by vm.tips.collectAsState()
    val query by vm.searchQuery.collectAsState()
    LaunchedEffect(Unit) {
        vm.syncTips()
        vm.syncUserTips()
    }


    Scaffold(
        topBar = { TravellerHeader() },
        bottomBar = { TravellerBottomBar(navController) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { navController.navigate(Screen.AddTip.route) },
                icon = { Icon(Icons.Default.Add, null) }, text = { Text("Share Tip") },
                containerColor = TealPrimary, contentColor = Color.White, shape = RoundedCornerShape(50))
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(value = query, onValueChange = { vm.updateQuery(it) },
                placeholder = { Text("Search tips by country, city...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { vm.updateQuery("") }) { Icon(Icons.Default.Clear, null) } },
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(50), singleLine = true)
            if (tips.isEmpty()) {
                EmptyState("No travel tips yet!\nBe the first to share a tip 💡",
                    icon = { Icon(Icons.Default.Lightbulb, null, Modifier.size(64.dp), tint = TealPrimary) })
            } else {
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(tips, key = { it.id }) { tip ->
                        TipCard(tip, onUpvote = { vm.upvoteTip(tip) }, onDelete = { vm.deleteTip(tip) })
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun TipCard(tip: TravelTipEntity, onUpvote: () -> Unit, onDelete: () -> Unit) {
    val categoryColors = mapOf(
        "Safety" to Color(0xFFEF4444), "Food" to Color(0xFFF59E0B),
        "Transport" to Color(0xFF3B82F6), "Culture" to Color(0xFF8B5CF6),
        "Budget" to Color(0xFF10B981), "General" to TealPrimary
    )
    val catColor = categoryColors[tip.category] ?: TealPrimary

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                UserAvatar(tip.userInitial.ifEmpty { "T" }, size = 38)
                Column(Modifier.weight(1f)) {
                    Text(tip.userName.ifEmpty { "Traveller" }, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("📍 ${tip.country}${if (tip.city.isNotEmpty()) ", ${tip.city}" else ""}",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(color = catColor.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
                    Text(tip.category, Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 11.sp, color = catColor, fontWeight = FontWeight.SemiBold)
                }
            }
            Text(tip.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(tip.content, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 4)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDate(tip.timestamp), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = onUpvote, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp), shape = RoundedCornerShape(50)) {
                        Icon(Icons.Default.ThumbUp, null, Modifier.size(14.dp), tint = TealPrimary)
                        Spacer(Modifier.width(4.dp))
                        Text("${tip.upvotes}", fontSize = 12.sp, color = TealPrimary)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTipScreen(navController: NavHostController, vm: TravelTipsViewModel = viewModel()) {
    val opState by vm.operationState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }

    LaunchedEffect(opState) {
        when (opState) {
            is OperationState.Success -> { vm.resetOperationState(); navController.navigateUp() }
            is OperationState.Error -> { snackbar.showSnackbar((opState as OperationState.Error).message); vm.resetOperationState() }
            else -> {}
        }
    }

    val categories = listOf("General", "Safety", "Food", "Transport", "Culture", "Budget", "Accommodation", "Activities")

    Scaffold(snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(title = { Text("Share a Travel Tip") },
                navigationIcon = { IconButton(onClick = { navController.navigateUp() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TealPrimary,
                    titleContentColor = Color.White, navigationIconContentColor = Color.White))
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tip Title *") },
                leadingIcon = { Icon(Icons.Default.Lightbulb, null) }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country *") },
                    singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") },
                    singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
            }

            // Category selector
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Category", fontSize = 13.sp, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        categories.forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat },
                                label = { Text(cat, fontSize = 11.sp) }, shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = TealPrimary))
                        }
                    }
                }
            }

            OutlinedTextField(value = content, onValueChange = { content = it },
                label = { Text("Your tip *") }, placeholder = { Text("Share what you know...") },
                minLines = 5, maxLines = 10, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

            Spacer(Modifier.height(8.dp))
            PillButton("Share Tip", onClick = { vm.postTip(title, content, country, city, category) },
                modifier = Modifier.fillMaxWidth(), loading = opState is OperationState.Loading)
        }
    }
}