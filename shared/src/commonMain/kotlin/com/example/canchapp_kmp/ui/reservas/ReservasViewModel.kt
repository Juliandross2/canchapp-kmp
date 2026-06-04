package com.example.canchapp_kmp.ui.reservas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canchapp_kmp.data.local.Reserva
import com.example.canchapp_kmp.data.local.db.CanchAppDatabase
import com.example.canchapp_kmp.data.repository.ReservaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReservasViewModel(db: CanchAppDatabase) : ViewModel() {

    private val repo = ReservaRepository(db)

    val reservas: StateFlow<List<Reserva>> = repo.getAllFlow()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun add(reserva: Reserva) {
        viewModelScope.launch { repo.add(reserva) }
    }

    fun remove(id: Long) {
        viewModelScope.launch { repo.remove(id) }
    }

    suspend fun hasReserva(complexId: String): Boolean = repo.hasReserva(complexId)
}
