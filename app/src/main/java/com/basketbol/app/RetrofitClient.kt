package com.basketbol.app

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val ESPN_PRIMARY_URL = "https://site.api.espn.com/"
    private const val ESPN_MIRROR_URL = "https://site.web.api.espn.com/"
    private const val ESPN_CORE_URL = "https://sports.core.api.espn.com/"
    private const val THESPORTSDB_URL = "https://www.thesportsdb.com/api/v1/json/123/"

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val api: EspnApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ESPN_PRIMARY_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EspnApiService::class.java)
    }

    val espnMirrorApi: EspnApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ESPN_MIRROR_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EspnApiService::class.java)
    }

    val espnWebApi: EspnWebApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ESPN_MIRROR_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EspnWebApiService::class.java)
    }

    val espnCoreApi: EspnCoreApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ESPN_CORE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EspnCoreApiService::class.java)
    }

    val theSportsDbApi: TheSportsDbApiService by lazy {
        Retrofit.Builder()
            .baseUrl(THESPORTSDB_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TheSportsDbApiService::class.java)
    }

    suspend fun <T> withEspnFallback(call: suspend (EspnApiService) -> T): T {
        return try {
            call(api)
        } catch (primaryErr: Exception) {
            try {
                call(espnMirrorApi)
            } catch (_: Exception) {
                throw primaryErr
            }
        }
    }
}
