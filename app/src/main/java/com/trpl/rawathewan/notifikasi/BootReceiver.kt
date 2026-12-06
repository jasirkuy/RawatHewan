package com.trpl.rawathewan.notifikasi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.trpl.rawathewan.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val app = context.applicationContext
        val pending = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val aktif = AppDatabase.ambil(app).riwayatDao().semuaAktif()
                Pengingat.sinkron(app, aktif)
            } finally {
                pending.finish()
            }
        }
    }
}