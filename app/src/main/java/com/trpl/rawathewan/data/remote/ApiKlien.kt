package com.trpl.rawathewan.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiKlien {
    private const val BASE_URL = "https://world.openpetfoodfacts.org/"
    private const val USER_AGENT = "RawatHewan/1.0 (jasirnashir@gmail.com)"

    private val pencatat = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val klienHttp = OkHttpClient.Builder()
        .addInterceptor { rantai ->
            val permintaan = rantai.request().newBuilder()
                .header("User-Agent", USER_AGENT)
                .build()
            rantai.proceed(permintaan)
        }
        .addInterceptor(pencatat)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val layanan: ApiLayanan by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(klienHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiLayanan::class.java)
    }
}