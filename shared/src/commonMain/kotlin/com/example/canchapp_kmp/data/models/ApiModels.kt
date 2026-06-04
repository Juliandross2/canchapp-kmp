package com.example.canchapp_kmp.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ── AUTH ────────────────────────────────────────────────────────────────────

@Serializable
data class LoginRequest(
    val identifier: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val success: Boolean,
    val message: String? = null,
    val data: LoginData? = null,
    val error: ApiError? = null
)

@Serializable
data class LoginData(
    val access: String,
    val refresh: String,
    val user: UserDto
)

@Serializable
data class RegisterRequest(
    val email: String,
    @SerialName("f_name") val firstName: String,
    @SerialName("l_name") val lastName: String,
    val password: String,
    @SerialName("role_name") val roleName: String,
    val username: String
)

@Serializable
data class RegisterResponse(
    val success: Boolean,
    val message: String? = null,
    val data: UserDto? = null,
    val error: ApiError? = null
)

@Serializable
data class UserDto(
    @SerialName("user_id")    val userId: String,
    val username: String,
    val email: String,
    @SerialName("f_name")     val firstName: String,
    @SerialName("l_name")     val lastName: String,
    @SerialName("role_name")  val roleName: String,
    val status: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("is_guest")   val isGuest: Boolean
)

@Serializable
data class ApiError(
    val code: String? = null,
    val message: String? = null,
    val details: Map<String, List<String>>? = null
)

// ── COMPLEXES ────────────────────────────────────────────────────────────────

@Serializable
data class ComplexDto(
    @SerialName("complex_id")   val complexId: String,
    @SerialName("owner_id")     val ownerId: String,
    val name: String,
    val address: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val status: String,
    @SerialName("fields_count") val fieldsCount: Int,
    @SerialName("min_price")    val minPrice: Double,
    @SerialName("max_price")    val maxPrice: Double,
    @SerialName("distance_km")  val distanceKm: Double? = null
)

@Serializable
data class ComplexListData(
    val items: List<ComplexDto>,
    val total: Int,
    val page: Int,
    @SerialName("page_size")   val pageSize: Int,
    @SerialName("total_pages") val totalPages: Int
)

@Serializable
data class ComplexListResponse(
    val success: Boolean,
    val message: String? = null,
    val data: ComplexListData? = null,
    val error: ApiError? = null
)
