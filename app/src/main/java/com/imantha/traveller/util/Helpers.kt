package com.imantha.traveller.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import androidx.core.content.FileProvider
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import kotlin.coroutines.resume

class LocationHelper(private val context: Context) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? = suspendCancellableCoroutine { cont ->
        fusedClient.lastLocation
            .addOnSuccessListener { cont.resume(it) }
            .addOnFailureListener { cont.resume(null) }
    }

    fun getLocationName(lat: Double, lng: Double): String =
        try {
            val addresses = Geocoder(context, Locale.getDefault()).getFromLocation(lat, lng, 1)
            addresses?.firstOrNull()?.let { listOfNotNull(it.locality, it.countryName).joinToString(", ") } ?: ""
        } catch (_: Exception) { "" }
}

fun createImageUri(context: Context): Uri {
    val file = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
}

suspend fun savePhotoLocally(context: Context, sourceUri: Uri): String =
    withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "photos").also { it.mkdirs() }
        val dest = File(dir, "img_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { i -> dest.outputStream().use { o -> i.copyTo(o) } }
        dest.absolutePath
    }

fun formatDate(ts: Long): String = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(ts))
fun formatDateTime(ts: Long): String = SimpleDateFormat("MMM dd, yyyy · HH:mm", Locale.getDefault()).format(Date(ts))
fun getInitial(name: String): String = name.firstOrNull()?.uppercase() ?: "T"
fun getGreeting(name: String): String {
    val firstName = name.split(" ").firstOrNull() ?: name
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val g = when { hour < 12 -> "Good morning"; hour < 17 -> "Good afternoon"; else -> "Good evening" }
    return "$g, $firstName 👋"
}
