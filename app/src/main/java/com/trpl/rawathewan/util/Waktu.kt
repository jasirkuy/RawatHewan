package com.trpl.rawathewan.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Waktu {

    fun hariIni(sekarang: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(sekarang))

    fun tanggalPanjang(sekarang: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(sekarang))

    fun waktuBerikut(jam: String, sekarang: Long = System.currentTimeMillis()): Long {
        val bagian = jam.split(":")
        val h = bagian.getOrNull(0)?.toIntOrNull() ?: 0
        val m = bagian.getOrNull(1)?.toIntOrNull() ?: 0
        val c = Calendar.getInstance().apply {
            timeInMillis = sekarang
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (c.timeInMillis <= sekarang) c.add(Calendar.DAY_OF_YEAR, 1)
        return c.timeInMillis
    }

    fun tanggalSejak(hari: Int, sekarang: Long = System.currentTimeMillis()): String {
        val c = Calendar.getInstance().apply {
            timeInMillis = sekarang
            add(Calendar.DAY_OF_YEAR, -hari)
        }
        return hariIni(c.timeInMillis)
    }

    fun tanggalPendek(tanggal: String): String {
        val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(tanggal) ?: return tanggal
        return SimpleDateFormat("EEE, d MMM", Locale.forLanguageTag("id-ID")).format(d)
    }
}