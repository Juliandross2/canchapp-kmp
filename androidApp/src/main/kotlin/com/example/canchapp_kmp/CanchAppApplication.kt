package com.example.canchapp_kmp

import android.app.Application
import android.content.pm.PackageManager
import android.util.Log
import com.mapbox.common.MapboxOptions

class CanchAppApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        val token = readTokenFromManifest()
        if (!token.isNullOrBlank()) {
            MapboxOptions.accessToken = token
            Log.i("CanchApp", "Mapbox access token initialized (${token.take(10)}…)")
        } else {
            Log.e("CanchApp", "Mapbox access token missing in manifest meta-data")
        }
    }

    private fun readTokenFromManifest(): String? = try {
        packageManager.getApplicationInfo(
            packageName,
            PackageManager.GET_META_DATA
        ).metaData?.getString("com.mapbox.token")
    } catch (e: Exception) {
        Log.e("CanchApp", "Failed to read Mapbox token from manifest", e)
        null
    }
}
