package com.example.snaoreo.golaundry.data.api

import com.example.snaoreo.golaundry.data.model.PesananModel
import com.example.snaoreo.golaundry.data.model.TarifModel
import com.example.snaoreo.golaundry.data.model.UserModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApiService {

    // ==================== 1. USERS (REGISTER) ====================
    @POST("users")
    suspend fun registerUser(@Body user: UserModel): Response<List<UserModel>>

    @GET("users")
    suspend fun getUsers(): Response<List<UserModel>>

    // ==================== 2. CRUD PESANAN ====================
    @GET("pesanan?order=id.desc")
    suspend fun getAllPesanan(): Response<List<PesananModel>>

    @POST("pesanan")
    suspend fun createPesanan(@Body pesanan: PesananModel): Response<List<PesananModel>>

    @PATCH("pesanan")
    suspend fun updatePesanan(
        @Query("id") idFilter: String, // format: "eq.1"
        @Body updates: Map<String, String>
    ): Response<List<PesananModel>>

    @DELETE("pesanan")
    suspend fun deletePesanan(
        @Query("id") idFilter: String // format: "eq.1"
    ): Response<Unit>

    // ==================== 3. CRUD TARIF ====================
    @GET("tarif?order=id.asc")
    suspend fun getAllTarif(): Response<List<TarifModel>>

    @POST("tarif")
    suspend fun createTarif(@Body tarif: TarifModel): Response<List<TarifModel>>

    @PATCH("tarif")
    suspend fun updateTarif(
        @Query("id") idFilter: String, // format: "eq.1"
        @Body updates: Map<String, String>
    ): Response<List<TarifModel>>

    @DELETE("tarif")
    suspend fun deleteTarif(
        @Query("id") idFilter: String // format: "eq.1"
    ): Response<Unit>
}