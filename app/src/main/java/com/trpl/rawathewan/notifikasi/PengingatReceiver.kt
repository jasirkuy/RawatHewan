package com.trpl.rawathewan.notifikasi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.trpl.rawathewan.data.local.AppDatabase
import com.trpl.rawathewan.data.model.RiwayatPakan
import com.trpl.rawathewan.util.Waktu
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PengingatReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(Pengingat.EX_ID, -1L)
        if (id < 0) return

        val app = context.applicationContext
        val aksi = intent.action
        val pending = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.ambil(app).riwayatDao()
                val hariIni = Waktu.hariIni()

                when (aksi) {
                    Pengingat.AKSI_ALARM -> {
                        val j = dao.jadwalLengkap(id)
                        if (j != null && j.jadwal.aktif) {
                            Pengingat.jadwalkan(app, j)
                            if (dao.jumlahCatatan(id, hariIni) == 0) Pengingat.tampilkan(app, j)
                        }
                    }
                    Pengingat.AKSI_SUDAH -> {
                        dao.simpan(
                            RiwayatPakan(
                                jadwalId = id,
                                tanggal = hariIni,
                                waktu = System.currentTimeMillis()
                            )
                        )
                        Pengingat.hapusNotifikasi(app, id)
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }
}