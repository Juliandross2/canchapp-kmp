package com.example.canchapp_kmp.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canchapp_kmp.data.local.CanchaFavorita
import com.example.canchapp_kmp.data.local.db.CanchAppDatabase
import com.example.canchapp_kmp.data.repository.FavoritesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(db: CanchAppDatabase) : ViewModel() {

    private val repository = FavoritesRepository(db)

    val favoritas: StateFlow<List<CanchaFavorita>> = repository.getAllFavoritas()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val totalFavoritas: StateFlow<Long> = repository.getTotalFavoritas()
        .stateIn(viewModelScope, SharingStarted.Lazily, 0L)

    fun addFavorita(cancha: CanchaFavorita) {
        viewModelScope.launch { repository.addFavorita(cancha) }
    }

    fun removeFavorita(complexId: String) {
        viewModelScope.launch { repository.removeFavorita(complexId) }
    }

    suspend fun isFavorita(complexId: String): Boolean = repository.isFavorita(complexId)
}
