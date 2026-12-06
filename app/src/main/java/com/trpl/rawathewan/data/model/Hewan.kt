package com.trpl.rawathewan.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "hewan")
data class Hewan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val jenis: String,
    val beratKg: Double,
    val umurBulan: Int,
    val steril: Boolean,
    val foto: String = ""
) : Parcelable {

    fun inisial(): String = nama.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    fun umurTeks(): String {
        val tahun = umurBulan / 12
        val bulan = umurBulan % 12
        return when {
            tahun == 0 -> "$bulan bln"
            bulan == 0 -> "$tahun th"
            else -> "$tahun th $bulan bln"
        }
    }
}