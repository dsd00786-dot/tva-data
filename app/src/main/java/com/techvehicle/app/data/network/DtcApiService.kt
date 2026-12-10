package com.techvehicle.app.data.network

import com.techvehicle.app.BuildConfig
import com.techvehicle.app.data.model.DtcApiSearchResponse
import com.techvehicle.app.data.model.DtcApiStatsResponse
import com.techvehicle.app.data.model.DtcHindiTranslateRequest
import com.techvehicle.app.data.model.DtcHindiTranslateResponse
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface DtcApiService {

    @GET("api/dtc/v2/search")
    suspend fun searchDtc(
        @Query("q") query: String,
        @Query("category") category: String = "ALL",
        @Query("classification") classification: String = "ALL",
        @Query("manufacturer") manufacturer: String = "ALL",
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20
    ): DtcApiSearchResponse

    @GET("api/dtc/v2/code/{code}")
    suspend fun getDtcByCodeRaw(
        @Path("code") code: String
    ): JsonElement

    @GET("api/dtc/v2/stats")
    suspend fun getDtcStats(): DtcApiStatsResponse

    @POST("api/translate/dtc-hindi")
    suspend fun translateDtcToHindi(
        @Body request: DtcHindiTranslateRequest
    ): DtcHindiTranslateResponse

    companion object {
        const val CLOUD_RUN_DTC_BASE_URL =
            "https://ais-pre-2e2b5ufxnfsqntrdgk6qhe-92909419036.asia-northeast1.run.app/"

        val networkJson = Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
            encodeDefaults = true
        }

        fun create(baseUrl: String = defaultBaseUrl()): DtcApiService {
            val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            val client = OkHttpClient.Builder()
                .connectTimeout(4, TimeUnit.SECONDS)
                .readTimeout(6, TimeUnit.SECONDS)
                .writeTimeout(6, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(normalizedUrl)
                .client(client)
                .addConverterFactory(networkJson.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(DtcApiService::class.java)
        }

        fun defaultBaseUrl(): String {
            return BuildConfig.TVA_DTC_API_BASE_URL
                .takeIf { it.startsWith("http://") || it.startsWith("https://") }
                ?: CLOUD_RUN_DTC_BASE_URL
        }
    }
}
