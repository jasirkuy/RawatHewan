package com.trpl.rawathewan.data.repository

import androidx.lifecycle.LiveData
import com.trpl.rawathewan.data.local.HewanDao
import com.trpl.rawathewan.data.model.Hewan

class HewanRepository(private val dao: HewanDao) {

    fun cari(kunci: String): LiveData<List<Hewan>> = dao.cari(kunci)
    fun semua(): LiveData<List<Hewan>> = dao.semua()
    fun ambil (id: Long) : LiveData<Hewan?> = dao.ambil(id)
    fun jumlah(): LiveData<Int> = dao.jumlah()

    suspend fun simpan(h: Hewan) = dao.simpan(h)
    suspend fun perbarui(h: Hewan) = dao.perbarui(h)
    suspend fun hapus(h: Hewan) = dao.hapus(h)
}