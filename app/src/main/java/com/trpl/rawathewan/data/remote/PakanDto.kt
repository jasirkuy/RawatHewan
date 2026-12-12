package com.trpl.rawathewan.data.remote

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize


data class TanggapanCari(
    @SerializedName("products") val produk: List<ProdukDto> = emptyList(),
    @SerializedName("count") val jumlah: Int = 0
)

data class TanggapanProduk(
    @SerializedName("product") val produk: ProdukDto? = null,
    @SerializedName("status") val status: Int = 0
)

data class ProdukDto(
    @SerializedName("code") val kode: String? = null,
    @SerializedName("product_name") val nama: String? = null,
    @SerializedName("brands") val merek: String? = null,
    @SerializedName("image_small_url") val gambar: String? = null,
    @SerializedName("nutriments") val gizi: GiziDto? = null
)

data class GiziDto(
    @SerializedName("energy-kcal_100g") val kkal: Double? = null,
    @SerializedName("energy_100g") val energiKj: Double? = null
)


@Parcelize
data class ProdukPakan(
    val kode: String,
    val nama: String,
    val merek: String,
    val gambar: String,
    val kkalPer100g: Double?
) : Parcelable

private const val KJ_PER_KKAL = 4.184
private const val KKAL_MAKS_WAJAR = 900.0
private const val KKAL_MIN_WAJAR = 20.0

fun ProdukDto.keProdukPakan(): ProdukPakan? {
    val namaBersih = nama?.trim().orEmpty()
    if (namaBersih.isBlank()) return null

    val dariKkal = gizi?.kkal
    val dariKj = gizi?.energiKj?.let { it / KJ_PER_KKAL }
    val kkal = listOf(dariKkal, dariKj)
        .firstOrNull { it != null && it in KKAL_MIN_WAJAR..KKAL_MAKS_WAJAR }

    return ProdukPakan(
        kode = kode.orEmpty(),
        nama = namaBersih,
        merek = merek?.trim().orEmpty(),
        gambar = gambar.orEmpty(),
        kkalPer100g = kkal
    )
}