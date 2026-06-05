package com.example.canchapp_kmp.data.repository

import com.example.canchapp_kmp.data.models.ApiError
import com.example.canchapp_kmp.data.models.LoginRequest
import com.example.canchapp_kmp.data.models.LoginResponse
import com.example.canchapp_kmp.data.models.RegisterRequest
import com.example.canchapp_kmp.data.models.RegisterResponse
import com.example.canchapp_kmp.data.network.ApiService
import com.example.canchapp_kmp.util.Resource
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.coroutines.CancellationException

class AuthRepository(private val api: ApiService = ApiService()) {

    private val fieldLabels = mapOf(
        "identifier" to "Usuario/correo",
        "password"   to "Contraseña",
        "email"      to "Correo",
        "username"   to "Usuario",
        "f_name"     to "Nombre",
        "l_name"     to "Apellido",
        "role_name"  to "Tipo de cuenta"
    )

    suspend fun login(identifier: String, password: String): Resource<LoginResponse> =
        safeCall { api.login(LoginRequest(identifier, password)) }

    suspend fun register(
        email: String,
        firstName: String,
        lastName: String,
        password: String,
        roleName: String,
        username: String
    ): Resource<RegisterResponse> = safeCall {
        api.register(RegisterRequest(email, firstName, lastName, password, roleName, username))
    }

    private suspend inline fun <reified T> safeCall(crossinline block: suspend () -> T): Resource<T> {
        return try {
            val result = block()
            Resource.Success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: ClientRequestException) {
            val status = e.response.status.value
            val apiMsg = runCatching { e.response.body<ApiError>().message }.getOrNull()
            val fieldMsg = runCatching {
                e.response.body<ApiError>().details?.entries?.joinToString(" • ") { (k, v) ->
                    "${fieldLabels[k] ?: k}: ${v.joinToString()}"
                }
            }.getOrNull()
            Resource.Error(listOfNotNull(apiMsg, fieldMsg).joinToString(" — ")
                .ifBlank { "Error $status: verifica tus datos" })
        } catch (e: ServerResponseException) {
            Resource.Error("Error interno del servidor, intenta más tarde")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error inesperado")
        }
    }
}
