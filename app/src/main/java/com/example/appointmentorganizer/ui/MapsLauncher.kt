package com.example.appointmentorganizer.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.net.toUri

// opens google maps (the app if installed, otherwise the browser).
// we use the public maps links so no api key is needed
object MapsLauncher {

    fun mapUri(location: String): Uri =
        ("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(location)).toUri()

    fun directionsUri(location: String): Uri =
        ("https://www.google.com/maps/dir/?api=1&destination=" + Uri.encode(location)).toUri()

    fun showOnMap(context: Context, location: String) = open(context, mapUri(location))

    fun openDirections(context: Context, location: String) = open(context, directionsUri(location))

    private fun open(context: Context, uri: Uri) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No maps app or browser found", Toast.LENGTH_SHORT).show()
        }
    }
}
