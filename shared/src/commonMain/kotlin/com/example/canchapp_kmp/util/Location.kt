package com.example.canchapp_kmp.util

data class LocationData(val latitude: Double, val longitude: Double)

expect suspend fun getCurrentLocation(context: PlatformContext): LocationData?
