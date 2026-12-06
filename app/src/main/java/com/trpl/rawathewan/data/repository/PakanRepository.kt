package com.trpl.rawathewan.data.repository

import com.trpl.rawathewan.data.remote.ApiKlien
import com.trpl.rawathewan.data.remote.ProdukPakan
import com.trpl.rawathewan.data.remote.keProdukPakan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class PakanRepository {

    suspend fun cari(kata: String): List<ProdukPakan> = withContext(Dispatchers.IO) {
        val kodeBatang = kata.length >= 8 && kata.all { it.isDigit() }
        if (kodeBatang) {
            try {
                listOfNotNull(ApiKlien.layanan.ambilProduk(kata).produk?.keProdukPakan())
            } catch (e: HttpException) {
                if (e.code() == 404) emptyList() else throw e
            }
        } else {
            ApiKlien.layanan.cariProduk(kata).produk.mapNotNull { it.keProdukPakan() }
        }
    }
}