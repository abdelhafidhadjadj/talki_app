package com.example.auth.di

import com.example.auth.data.local.TokenManager
import com.example.auth.data.remote.api.AuthApiService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Network module providing Retrofit and OkHttp instances
 * Configures API service with interceptors for logging and authentication
 */
object NetworkModule {

    // Base URL - Use 10.0.2.2 for Android Emulator, or your IP for physical device
    //private const val BASE_URL = "http://10.0.2.2:3000/v1/"

    // For physical device, uncomment and add your IP:
     private const val BASE_URL = "http://192.168.100.12:3000/v1/"

    /**
     * Provide Gson instance with custom configuration
     */
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }

    /**
     * Provide logging interceptor for debugging
     */
    private fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    /**
     * Provide auth interceptor to add Bearer token to requests
     * Note: For registration, no token is needed
     */
    private fun provideAuthInterceptor(tokenManager: TokenManager): Interceptor {
        return Interceptor { chain ->
            val originalRequest = chain.request()

            // Get token synchronously (this runs on IO thread)
            val token = kotlinx.coroutines.runBlocking {
                tokenManager.getAccessToken()
            }

            val newRequest = if (!token.isNullOrEmpty()) {
                originalRequest.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                originalRequest
            }

            chain.proceed(newRequest)
        }
    }

    /**
     * Provide OkHttp client with interceptors
     */
    fun provideOkHttpClient(tokenManager: TokenManager): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(provideLoggingInterceptor())
            .addInterceptor(provideAuthInterceptor(tokenManager))
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Provide Retrofit instance
     */
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    /**
     * Provide Auth API Service
     */
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }
}