package com.example.data.api

import com.example.data.database.ActivityLog
import com.example.data.database.ChildProfile
import com.example.data.database.DiagnosticResult
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit
import com.example.BuildConfig

// Data Transfer Objects for Sync requests
data class SyncResponse(val success: Boolean, val message: String, val syncedAt: Long = System.currentTimeMillis())

interface NasheetApiService {
    @POST("api/v1/sync/profile")
    suspend fun syncProfile(
        @Header("Authorization") apiKey: String,
        @Body profile: ChildProfile
    ): SyncResponse

    @POST("api/v1/sync/logs")
    suspend fun syncActivityLogs(
        @Header("Authorization") apiKey: String,
        @Body logs: List<ActivityLog>
    ): SyncResponse

    @POST("api/v1/sync/diagnostic")
    suspend fun syncDiagnosticResults(
        @Header("Authorization") apiKey: String,
        @Body results: List<DiagnosticResult>
    ): SyncResponse
}

object NasheetApiClient {
    // A development base URL that can easily be pointed to an active production GCP/Firebase or Spring Cloud server
    private const val BASE_URL = "https://api.nasheet.app/"

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .readTimeout(15, TimeUnit.SECONDS)
            .connectTimeout(15, TimeUnit.SECONDS)
        if (BuildConfig.DEBUG) {
            // Only log full bodies in debug builds — never in release (leaks PII + API keys).
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            builder.addInterceptor(logging)
        }
        builder.build()
    }

    val service: NasheetApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(NasheetApiService::class.java)
    }
}

