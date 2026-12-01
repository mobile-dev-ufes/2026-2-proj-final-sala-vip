package com.mobile.salavip.data.client

import com.mobile.salavip.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Cliente Retrofit único do app, que envia o token de leitura do TMDB em todas as requisições. */
class RetrofitClient {
    companion object {
        private lateinit var INSTANCE: Retrofit
        private const val BASE_URL = "https://api.themoviedb.org/3/"
        private val client: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .addHeader("Authorization", "Bearer ${BuildConfig.TMDB_READ_KEY}")
                        .addHeader("accept", "application/json")
                        .build()
                    chain.proceed(request)
                }
                .build()
        }

        private val retrofit: Retrofit by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }

        /**
         * Cria a implementação da interface de serviço [className], como a
         * [com.mobile.salavip.data.service.TmdbService].
         */
        fun <S> createService(className: Class<S>): S {
            return retrofit.create(className)
        }

    }
}