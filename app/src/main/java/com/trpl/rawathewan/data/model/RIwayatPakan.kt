package com.trpl.rawathewan.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Embedded

@Entity(
    tableName = "riwayat_pakan",
    foreignKeys = [
        ForeignKey(
            entity = JadwalPakan::class,
            parentColumns = ["id"],
            childColumns = ["jadwalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["jadwalId", "tanggal"], unique = true)]
)
data class RiwayatPakan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jadwalId: Long,
    val tanggal: String,
    val waktu: Long
)
data class RiwayatLengkap(
    @Embedded val riwayat: RiwayatPakan,
    val namaHewan: String,
    val namaPakan: String,
    val porsiGram: Double,
    val jam: String
)