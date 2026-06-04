package com.example.canchapp_kmp.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.example.canchapp_kmp.data.local.CanchaFavorita
import com.example.canchapp_kmp.data.local.db.CanchAppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FavoritesRepository(private val db: CanchAppDatabase) {

    fun getAllFavoritas(): Flow<List<CanchaFavorita>> =
        db.canchaFavoritaQueries.getAllFavoritas()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { list ->
                list.map { row ->
                    CanchaFavorita(
                        complexId   = row.complexId,
                        name        = row.name,
                        address     = row.address,
                        city        = row.city,
                        minPrice    = row.minPrice,
                        fieldsCount = row.fieldsCount,
                        distanceKm  = row.distanceKm,
                        timestamp   = row.timestamp
                    )
                }
            }

    fun getTotalFavoritas(): Flow<Long> =
        db.canchaFavoritaQueries.countFavoritas()
            .asFlow()
            .mapToOne(Dispatchers.Default)

    suspend fun addFavorita(cancha: CanchaFavorita) = withContext(Dispatchers.Default) {
        db.canchaFavoritaQueries.insertFavorita(
            complexId   = cancha.complexId,
            name        = cancha.name,
            address     = cancha.address,
            city        = cancha.city,
            minPrice    = cancha.minPrice,
            fieldsCount = cancha.fieldsCount,
            distanceKm  = cancha.distanceKm,
            timestamp   = System.currentTimeMillis()
        )
    }

    suspend fun removeFavorita(complexId: String) = withContext(Dispatchers.Default) {
        db.canchaFavoritaQueries.deleteFavoritaById(complexId)
    }

    suspend fun isFavorita(complexId: String): Boolean = withContext(Dispatchers.Default) {
        db.canchaFavoritaQueries.getFavoritaById(complexId).executeAsOneOrNull() != null
    }
}
