package com.imantha.traveller.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.imantha.traveller.ui.theme.TealBright
import com.imantha.traveller.ui.theme.TealPrimary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1.1f, animationSpec = tween(400, easing = EaseOutBack))
        scale.animateTo(1f, animationSpec = tween(150))
        alpha.animateTo(1f, animationSpec = tween(300))
        delay(2000)
        val dest = if (Firebase.auth.currentUser != null) Screen.Home.route else Screen.Login.route
        navController.navigate(dest) { popUpTo(Screen.Splash.route) { inclusive = true } }
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(TealPrimary, TealBright))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(
                modifier = Modifier.size(110.dp).scale(scale.value).clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.TravelExplore, null, tint = Color.White, modifier = Modifier.size(60.dp)) }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Traveller", fontSize = 38.sp, fontWeight = FontWeight.Bold,
                    color = Color.White, letterSpacing = 2.sp, modifier = Modifier.scale(scale.value))
                Text("Explore. Discover. Remember.", fontSize = 14.sp,
                    color = Color.White.copy(alpha = alpha.value), letterSpacing = 0.5.sp)
            }

            Spacer(Modifier.height(40.dp))
            CircularProgressIndicator(color = Color.White.copy(0.7f), strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
        }
    }
}