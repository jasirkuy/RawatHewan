package com.trpl.rawathewan.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiLayanan {

    @GET("cgi/search.pl")
    suspend fun cariProduk(
        @Query("search_terms") kata: String,
        @Query("search_simple") sederhana: Int = 1,
        @Query("action") aksi: String = "process",
        @Query("json") json: Int = 1,
        @Query("page_size") ukuran: Int = 20,
        @Query("fields") fields: String = "code,product_name,brands,image_small_url,nutriments"
    ): TanggapanCari

    @GET("api/v2/product/{kode}.json")
    suspend fun ambilProduk(
        @Path("kode") kode: String,
        @Query("fields") fields: String = "code,product_name,brands,image_small_url,nutriments"
    ): TanggapanProduk
}