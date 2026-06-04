package com.example.canchapp_kmp.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.canchapp_kmp.data.local.Reserva
import com.example.canchapp_kmp.data.local.db.CanchAppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ReservaRepository(private val db: CanchAppDatabase) {

    fun getAllFlow(): Flow<List<Reserva>> =
        db.reservaQueries.getAllReservas()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { list ->
                list.map { row ->
                    Reserva(
                        id            = row.id,
                        complexId     = row.complexId,
                        complexName   = row.complexName,
                        address       = row.address,
                        city          = row.city,
                        fecha         = row.fecha,
                        hora          = row.hora,
                        duracionHoras = row.duracionHoras,
                        precioTotal   = row.precioTotal,
                        timestamp     = row.timestamp
                    )
                }
            }

    suspend fun add(reserva: Reserva) = withContext(Dispatchers.Default) {
        db.reservaQueries.insertReserva(
            complexId     = reserva.complexId,
            complexName   = reserva.complexName,
            address       = reserva.address,
            city          = reserva.city,
            fecha         = reserva.fecha,
            hora          = reserva.hora,
            duracionHoras = reserva.duracionHoras,
            precioTotal   = reserva.precioTotal,
            timestamp     = System.currentTimeMillis()
        )
    }

    suspend fun remove(id: Long) = withContext(Dispatchers.Default) {
        db.reservaQueries.deleteReservaById(id)
    }

    suspend fun hasReserva(complexId: String): Boolean = withContext(Dispatchers.Default) {
        db.reservaQueries.countByComplexId(complexId).executeAsOne() > 0
    }
}
