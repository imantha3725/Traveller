package com.imantha.traveller.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.imantha.traveller.ui.screens.bottomNavItems
import com.imantha.traveller.ui.screens.navigateTab
import com.imantha.traveller.ui.theme.TealBright
import com.imantha.traveller.ui.theme.TealPrimary

@Composable
fun TravellerBottomBar(navController: NavHostController) {
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp) {
        bottomNavItems.forEach { item ->
            val selected = current == item.screen.route
            NavigationBarItem(
                selected = selected,
                onClick = { navController.navigateTab(item.screen.route) },
                icon = { Icon(if (selected) item.activeIcon else item.icon, item.label, Modifier.size(24.dp)) },
                label = { Text(item.label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TealPrimary, selectedTextColor = TealPrimary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            )
        }
    }
}

@Composable
fun TravellerHeader() {
    Box(
        modifier = Modifier.fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(TealPrimary, TealBright)))
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.TravelExplore, null,
                tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Traveller", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 1.sp)
        }
    }
}

@Composable
fun UserAvatar(initial: String, size: Int = 44, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(size.dp).clip(CircleShape)
            .background(Brush.linearGradient(listOf(TealBright, TealPrimary))),
        contentAlignment = Alignment.Center
    ) { Text(initial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size * 0.4).sp) }
}

@Composable
fun StatCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = TealPrimary, modifier = Modifier.size(22.dp))
            }
            Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TealPrimary)
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = TealPrimary)
    }
}

@Composable
fun EmptyState(message: String, icon: @Composable () -> Unit = {}) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        icon()
        Spacer(Modifier.height(16.dp))
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp))
    }
}

@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
               enabled: Boolean = true, loading: Boolean = false) {
    Button(onClick = onClick, modifier = modifier.height(52.dp), enabled = enabled && !loading,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)) {
        if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
        else Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun WeatherMiniCard(temp: String, description: String, city: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TealPrimary)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("🌤️", fontSize = 28.sp)
            Column {
                Text(temp, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                Text(description.replaceFirstChar { it.uppercase() }, fontSize = 12.sp, color = Color.White.copy(0.85f))
                Text(city, fontSize = 11.sp, color = Color.White.copy(0.7f))
            }
        }
    }
}

val moods = listOf("😊" to "Happy", "🤩" to "Excited", "😌" to "Peaceful", "😴" to "Tired", "😰" to "Anxious", "😍" to "In Love")