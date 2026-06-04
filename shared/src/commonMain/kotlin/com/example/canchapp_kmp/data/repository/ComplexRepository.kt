package com.example.canchapp_kmp.data.repository

import com.example.canchapp_kmp.data.models.ComplexListResponse
import com.example.canchapp_kmp.data.network.ApiService
import com.example.canchapp_kmp.util.Resource
import kotlinx.coroutines.CancellationException

class ComplexRepository(private val api: ApiService = ApiService()) {

    suspend fun getComplexes(
        page: Int = 1,
        lat: Double? = null,
        lon: Double? = null
    ): Resource<ComplexListResponse> {
        return try {
            val response = api.getComplexes(page, lat, lon)
            if (response.success) {
                Resource.Success(response)
            } else {
                Resource.Error(response.message ?: "Error al obtener complejos")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error de conexión")
        }
    }
}
