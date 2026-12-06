package com.trpl.rawathewan.data.model

import android.os.Parcelable
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(
    tableName = "jadwal_pakan",
    foreignKeys = [
        ForeignKey(
            entity = Hewan::class,
            parentColumns = ["id"],
            childColumns = ["hewanId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("hewanId")]
)
data class JadwalPakan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hewanId: Long,
    val jam: String,              // format "HH:mm"
    val namaPakan: String,
    val porsiGram: Double,
    val kkalPer100g: Double = 0.0, // dipakai di tahap 4-5 (dari API)
    val aktif: Boolean = true
) : Parcelable

data class JadwalLengkap(
    @Embedded val jadwal: JadwalPakan,
    val namaHewan: String
)