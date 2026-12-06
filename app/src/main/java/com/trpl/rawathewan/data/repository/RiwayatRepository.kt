package com.trpl.rawathewan.data.repository

import androidx.lifecycle.LiveData
import com.trpl.rawathewan.data.local.RiwayatDao
import com.trpl.rawathewan.data.model.RiwayatLengkap
import com.trpl.rawathewan.data.model.RiwayatPakan

class RiwayatRepository(private val dao: RiwayatDao) {

    fun untukTanggal(tanggal: String): LiveData<List<RiwayatPakan>> = dao.untukTanggal(tanggal)

    fun sejak(tanggal: String): LiveData<List<RiwayatLengkap>> = dao.sejak(tanggal)

    suspend fun tandai(jadwalId: Long, tanggal: String, sudah: Boolean) {
        if (sudah) {
            dao.simpan(RiwayatPakan(jadwalId = jadwalId, tanggal = tanggal, waktu = System.currentTimeMillis()))
        } else {
            dao.hapusCatatan(jadwalId, tanggal)
        }
    }
}