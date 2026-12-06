package com.trpl.rawathewan.data.repository

import androidx.lifecycle.LiveData
import com.trpl.rawathewan.data.local.JadwalDao
import com.trpl.rawathewan.data.model.JadwalLengkap
import com.trpl.rawathewan.data.model.JadwalPakan

class JadwalRepository(private val dao: JadwalDao) {

    fun semuaLengkap(): LiveData<List<JadwalLengkap>> = dao.semuaLengkap()

    suspend fun simpan(j: JadwalPakan) = dao.simpan(j)
    suspend fun perbarui(j: JadwalPakan) = dao.perbarui(j)
    suspend fun hapus(j: JadwalPakan) = dao.hapus(j)
}