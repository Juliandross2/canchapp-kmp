package com.example.canchapp_kmp.data.local

data class CanchaFavorita(
    val complexId: String,
    val name: String,
    val address: String,
    val city: String,
    val minPrice: Double,
    val fieldsCount: Long,
    val distanceKm: Double? = null,
    val timestamp: Long = 0L
)

data class Reserva(
    val id: Long = 0L,
    val complexId: String,
    val complexName: String,
    val address: String,
    val city: String,
    val fecha: String,
    val hora: String,
    val duracionHoras: Long,
    val precioTotal: Double,
    val timestamp: Long = 0L
)
