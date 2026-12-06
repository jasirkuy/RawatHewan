package com.trpl.rawathewan.ui.harini

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.trpl.rawathewan.data.local.AppDatabase
import com.trpl.rawathewan.data.model.RiwayatLengkap
import com.trpl.rawathewan.data.model.RiwayatPakan
import com.trpl.rawathewan.data.repository.RiwayatRepository
import com.trpl.rawathewan.util.Waktu
import kotlinx.coroutines.launch

class RiwayatViewModel(aplikasi: Application) : AndroidViewModel(aplikasi) {

    private val repo = RiwayatRepository(AppDatabase.ambil(aplikasi).riwayatDao())

    private val _tanggal = MutableLiveData(Waktu.hariIni())

    val hariIni: LiveData<List<RiwayatPakan>> = _tanggal.switchMap { repo.untukTanggal(it) }

    val tujuhHari: LiveData<List<RiwayatLengkap>> = _tanggal.switchMap {
        repo.sejak(Waktu.tanggalSejak(6))
    }

    fun segarkanTanggal() {
        val sekarang = Waktu.hariIni()
        if (_tanggal.value != sekarang) _tanggal.value = sekarang
    }

    fun tandai(jadwalId: Long, sudah: Boolean) {
        val tanggal = _tanggal.value ?: Waktu.hariIni()
        viewModelScope.launch { repo.tandai(jadwalId, tanggal, sudah) }
    }
}