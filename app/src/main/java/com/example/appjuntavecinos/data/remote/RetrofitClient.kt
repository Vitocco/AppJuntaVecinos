package com.example.appjuntavecinos.data.remote

import com.google.gson.Gson
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Crea UNA sola vez el cliente HTTP y Retrofit (patrón singleton con "object").
 * Los repositorios usan RetrofitClient.api y Coil usa RetrofitClient.okHttp
 * (así las imágenes protegidas también llevan el token, que agrega AuthInterceptor).
 */
object RetrofitClient {

    val gson: Gson = Gson()

    val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor())
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}
