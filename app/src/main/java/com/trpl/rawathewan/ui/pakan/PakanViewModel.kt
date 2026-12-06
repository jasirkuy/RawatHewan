package com.trpl.rawathewan.ui.pakan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParseException
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.remote.ProdukPakan
import com.trpl.rawathewan.data.repository.PakanRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class PakanViewModel(aplikasi: Application) : AndroidViewModel(aplikasi) {

    companion object {
        private const val KATA_MIN = 3
    }

    private val repo = PakanRepository()

    private val _hasil = MutableLiveData<List<ProdukPakan>>(emptyList())
    val hasil: LiveData<List<ProdukPakan>> = _hasil

    private val _sedangMuat = MutableLiveData(false)
    val sedangMuat: LiveData<Boolean> = _sedangMuat

    private val _pesanKesalahan = MutableLiveData<String?>(null)
    val pesanKesalahan: LiveData<String?> = _pesanKesalahan

    private val _sudahCari = MutableLiveData(false)
    val sudahCari: LiveData<Boolean> = _sudahCari

    private var kataTerakhir = ""
    private var tugas: Job? = null

    fun kataPencarian(): String = kataTerakhir

    fun cari(masukan: String) {
        val teks = masukan.trim()
        if (teks.length < KATA_MIN) {
            _pesanKesalahan.value = teks(R.string.error_kata_pendek)
            return
        }
        if (tugas?.isActive == true) return

        kataTerakhir = teks
        tugas = viewModelScope.launch {
            _sedangMuat.value = true
            _pesanKesalahan.value = null
            try {
                _hasil.value = repo.cari(teks)
                _sudahCari.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _pesanKesalahan.value = pesanDariKesalahan(e)
            } finally {
                _sedangMuat.value = false
            }
        }
    }

    fun pesanSudahDitampilkan() { _pesanKesalahan.value = null }

    private fun teks(id: Int): String = getApplication<Application>().getString(id)

    private fun pesanDariKesalahan(e: Exception): String = when (e) {
        is UnknownHostException, is ConnectException -> teks(R.string.error_tanpa_internet)
        is SocketTimeoutException -> teks(R.string.error_lambat)
        is HttpException ->
            if (e.code() == 429 || e.code() == 503) teks(R.string.error_terlalu_sering)
            else getApplication<Application>().getString(R.string.error_server, e.code())
        is JsonParseException -> teks(R.string.error_format)
        else -> teks(R.string.error_umum)
    }
}