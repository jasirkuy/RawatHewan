package com.trpl.rawathewan.ui.jadwal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.trpl.rawathewan.data.local.AppDatabase
import com.trpl.rawathewan.data.model.JadwalLengkap
import com.trpl.rawathewan.data.model.JadwalPakan
import com.trpl.rawathewan.data.repository.JadwalRepository
import kotlinx.coroutines.launch

class JadwalViewModel(aplikasi: Application) : AndroidViewModel(aplikasi) {

    private val repo = JadwalRepository(AppDatabase.ambil(aplikasi).jadwalDao())

    val daftar: LiveData<List<JadwalLengkap>> = repo.semuaLengkap()

    fun tambah(j: JadwalPakan) { viewModelScope.launch { repo.simpan(j) } }
    fun perbarui(j: JadwalPakan) { viewModelScope.launch { repo.perbarui(j) } }
    fun hapus(j: JadwalPakan) { viewModelScope.launch { repo.hapus(j) } }
    fun kembalikan(j: JadwalPakan) { viewModelScope.launch { repo.simpan(j) } }

    fun ubahAktif(j: JadwalPakan, aktif: Boolean) {
        viewModelScope.launch { repo.perbarui(j.copy(aktif = aktif)) }
    }
}