package com.example.canchapp_kmp.ui.complex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canchapp_kmp.data.models.ComplexListResponse
import com.example.canchapp_kmp.data.repository.ComplexRepository
import com.example.canchapp_kmp.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ComplexViewModel : ViewModel() {

    private val repository = ComplexRepository()

    private val _complexesState = MutableStateFlow<Resource<ComplexListResponse>?>(null)
    val complexesState = _complexesState.asStateFlow()

    private var userLat: Double? = null
    private var userLon: Double? = null

    init {
        loadComplexes()
    }

    fun loadComplexes(page: Int = 1) {
        viewModelScope.launch {
            _complexesState.value = Resource.Loading
            _complexesState.value = repository.getComplexes(page, userLat, userLon)
        }
    }

    fun updateLocation(lat: Double, lon: Double) {
        userLat = lat
        userLon = lon
        loadComplexes()
    }
}
