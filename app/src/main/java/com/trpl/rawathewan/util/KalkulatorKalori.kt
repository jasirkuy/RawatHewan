package com.trpl.rawathewan.util

import com.trpl.rawathewan.data.model.Hewan
import com.trpl.rawathewan.data.model.JadwalPakan
import kotlin.math.pow

object KalkulatorKalori {

    data class Hasil(
        val rer: Double,
        val faktor: Double,
        val der: Double,
        val keterangan: String
    )

    enum class StatusAsupan { KURANG, PAS, LEBIH }

    private const val BATAS_ANAK_BULAN = 4
    private const val BATAS_DEWASA_BULAN = 12
    private const val BATAS_BAWAH_PAS = 0.9
    private const val BATAS_ATAS_PAS = 1.1

    fun rer(beratKg: Double): Double = 70.0 * beratKg.pow(0.75)

    fun faktor(jenis: String, umurBulan: Int, steril: Boolean): Pair<Double, String> {
        val anjing = jenis.equals("Anjing", ignoreCase = true)
        return when {
            umurBulan < BATAS_ANAK_BULAN ->
                (if (anjing) 3.0 else 2.5) to "Anak (di bawah 4 bulan)"

            umurBulan < BATAS_DEWASA_BULAN ->
                2.0 to "Remaja (4–11 bulan)"

            steril ->
                (if (anjing) 1.6 else 1.2) to "Dewasa, sudah steril"

            else ->
                (if (anjing) 1.8 else 1.4) to "Dewasa, belum steril"
        }
    }

    fun hitung(h: Hewan): Hasil {
        val rer = rer(h.beratKg)
        val (faktor, keterangan) = faktor(h.jenis, h.umurBulan, h.steril)
        return Hasil(rer = rer, faktor = faktor, der = rer * faktor, keterangan = keterangan)
    }

    fun gramPerHari(derKkal: Double, kkalPer100g: Double): Double =
        if (kkalPer100g <= 0.0) 0.0 else derKkal / kkalPer100g * 100.0

    fun porsiPerKali(gramPerHari: Double, jumlahPakan: Int): Double =
        if (jumlahPakan <= 0) 0.0 else gramPerHari / jumlahPakan

    fun kkalTerjadwal(jadwal: List<JadwalPakan>): Double =
        jadwal
            .filter { it.aktif && it.kkalPer100g > 0.0 }
            .sumOf { it.porsiGram * it.kkalPer100g / 100.0 }

    fun statusAsupan(terjadwalKkal: Double, derKkal: Double): StatusAsupan {
        if (derKkal <= 0.0) return StatusAsupan.PAS
        val rasio = terjadwalKkal / derKkal
        return when {
            rasio < BATAS_BAWAH_PAS -> StatusAsupan.KURANG
            rasio > BATAS_ATAS_PAS -> StatusAsupan.LEBIH
            else -> StatusAsupan.PAS
        }
    }
}