package com.example.canchapp_kmp.data.network

import com.example.canchapp_kmp.data.models.ComplexListResponse
import com.example.canchapp_kmp.data.models.LoginRequest
import com.example.canchapp_kmp.data.models.LoginResponse
import com.example.canchapp_kmp.data.models.RegisterRequest
import com.example.canchapp_kmp.data.models.RegisterResponse
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class ApiService(private val client: io.ktor.client.HttpClient = KtorClient.httpClient) {

    private val base = KtorClient.BASE_URL

    suspend fun login(request: LoginRequest): LoginResponse =
        client.post("$base/api/identity/auth/login/") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun register(request: RegisterRequest): RegisterResponse =
        client.post("$base/api/identity/register/") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun getComplexes(
        page: Int = 1,
        lat: Double? = null,
        lon: Double? = null
    ): ComplexListResponse =
        client.get("$base/api/complexes/") {
            parameter("page", page)
            if (lat != null) parameter("lat", lat)
            if (lon != null) parameter("lon", lon)
        }.body()
}
