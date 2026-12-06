package com.trpl.rawathewan.ui.hewan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.trpl.rawathewan.data.local.AppDatabase
import com.trpl.rawathewan.data.model.Hewan
import com.trpl.rawathewan.data.model.JadwalPakan
import com.trpl.rawathewan.data.model.RiwayatPakan
import com.trpl.rawathewan.data.repository.HewanRepository
import kotlinx.coroutines.launch

class HewanViewModel(aplikasi: Application) : AndroidViewModel(aplikasi) {

    private val repo = HewanRepository(AppDatabase.ambil(aplikasi).hewanDao())

    val semuaHewan: LiveData<List<Hewan>> = repo.semua()

    private val _kunci = MutableLiveData("")

    private val daoRiwayat = AppDatabase.ambil(aplikasi).riwayatDao()

    private val cadangan = mutableMapOf<Long, Pair<List<JadwalPakan>, List<RiwayatPakan>>>()

    val daftar: LiveData<List<Hewan>> = _kunci.switchMap { repo.cari(it) }
    val jumlahSeluruh: LiveData<Int> = repo.jumlah()

    fun cari(kunci: String) {
        if (_kunci.value != kunci) _kunci.value = kunci
    }

    fun ambil(id: Long): LiveData<Hewan?> = repo.ambil(id)

    fun kunciPencarian(): String = _kunci.value ?: ""

    fun tambah(h: Hewan) { viewModelScope.launch { repo.simpan(h) } }
    fun perbarui(h: Hewan) { viewModelScope.launch { repo.perbarui(h) } }
    fun hapus(h: Hewan) {
        viewModelScope.launch {
            val jadwal = daoRiwayat.jadwalHewan(h.id)
            val riwayat = daoRiwayat.riwayatJadwal(jadwal.map { it.id })
            cadangan[h.id] = jadwal to riwayat
            repo.hapus(h)
        }
    }

    fun kembalikan(h: Hewan) {
        viewModelScope.launch {
            repo.simpan(h)
            cadangan.remove(h.id)?.let { (jadwal, riwayat) ->
                daoRiwayat.pulihkanJadwal(jadwal)
                daoRiwayat.pulihkanRiwayat(riwayat)
            }
        }
    }
}