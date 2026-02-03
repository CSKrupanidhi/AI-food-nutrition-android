package com.krupanidhi.healthlensapp.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val FOOD_FACTS_BASE_URL = "https://world.openfoodfacts.org/api/v0/"
    private const val BACKEND_BASE_URL = "https://ai-food-nutrition-android-1.onrender.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // The OkHttpClient is now configured for maximum resilience during demos
    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        // Increased timeout to 60 seconds to guarantee Render has time to wake up
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private fun getRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .client(httpClient)
            .build()
    }

    val foodFactsApi: FoodFactsApiService by lazy {
        getRetrofit(FOOD_FACTS_BASE_URL).create(FoodFactsApiService::class.java)
    }

    val backendApi: BackendApiService by lazy {
        getRetrofit(BACKEND_BASE_URL).create(BackendApiService::class.java)
    }
}
