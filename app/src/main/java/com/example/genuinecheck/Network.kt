package com.example.genuinecheck

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

// --- Data Models ---

data class UserDto(
    val id: String,
    val full_name: String,
    val company_name: String,
    val email: String?,
    val phone: String?,
    val status: String, // "pending", "approved", "rejected"
    val rejection_reason: String?,
    val document_filename: String?,
    val created_at: String
)

data class AuthTokenResponse(
    val status: String,
    val message: String,
    val access_token: String,
    val token_type: String,
    val user: UserDto
)

data class LoginRequest(
    val identifier: String,
    val password: String
)

data class AdminRejectRequest(
    val reason: String
)

data class ProductRegisterRequest(
    val name: String,
    val brand: String,
    val category: String,
    val model: String = "",
    val description: String = "",
    val batch_number: String = "",
    val expiry_date: String = ""
)

data class ProductRegisterResponse(
    val status: String,
    val message: String,
    val product_id: String?,
    val unique_code: String?,
    val signature: String?
)

data class ScanRequest(
    val unique_code: String,
    val signature: String
)

data class ScanResponse(
    val status: String,
    val verification: String?,
    val message: String?,
    val product: Map<String, Any?>?
)

// --- Retrofit Interface ---

interface ApiService {
    @Multipart
    @POST("api/v1/auth/signup")
    suspend fun signupManufacturer(
        @Part("full_name") fullName: RequestBody,
        @Part("company_name") companyName: RequestBody,
        @Part("email") email: RequestBody?,
        @Part("phone") phone: RequestBody?,
        @Part("password") password: RequestBody,
        @Part("confirmation_accepted") confirmationAccepted: RequestBody,
        @Part licence_document: MultipartBody.Part
    ): Response<AuthTokenResponse>

    @POST("api/v1/auth/login")
    suspend fun loginManufacturer(
        @Body request: LoginRequest
    ): Response<AuthTokenResponse>

    @GET("api/v1/auth/status")
    suspend fun getAccountStatus(
        @Header("Authorization") authorization: String
    ): Response<UserDto>

    @Multipart
    @POST("api/v1/auth/resubmit-licence")
    suspend fun resubmitLicence(
        @Header("Authorization") authorization: String,
        @Part licence_document: MultipartBody.Part
    ): Response<UserDto>

    @POST("api/product/register")
    suspend fun registerProduct(
        @Body request: ProductRegisterRequest,
        @Header("Authorization") authorization: String? = null
    ): Response<ProductRegisterResponse>

    @POST("api/product/scan")
    suspend fun scanProduct(
        @Body request: ScanRequest
    ): Response<ScanResponse>

    // Admin Endpoints for Verification Testing
    @GET("api/v1/admin/applications")
    suspend fun getAdminApplications(): Response<List<UserDto>>

    @POST("api/v1/admin/approve/{user_id}")
    suspend fun approveManufacturer(
        @Path("user_id") userId: String
    ): Response<UserDto>

    @POST("api/v1/admin/reject/{user_id}")
    suspend fun rejectManufacturer(
        @Path("user_id") userId: String,
        @Body request: AdminRejectRequest
    ): Response<UserDto>
}

// --- Retrofit Instance ---

object RetrofitClient {
    // 10.0.2.2 points to host machine localhost from Android Emulator
    private const val BASE_URL = "http://127.0.0.1:5000/"
    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
