package com.trpl.rawathewan.notifikasi

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.trpl.rawathewan.MainActivity
import com.trpl.rawathewan.R
import com.trpl.rawathewan.data.model.JadwalLengkap
import com.trpl.rawathewan.ui.jadwal.JadwalAdapter
import com.trpl.rawathewan.util.Waktu

object Pengingat {

    const val AKSI_ALARM = "com.trpl.rawathewan.ALARM_PAKAN"
    const val AKSI_SUDAH = "com.trpl.rawathewan.SUDAH_DIBERI"
    const val EX_ID = "jadwal_id"

    private const val SALURAN = "pengingat_pakan"
    private const val PREF = "pengingat"
    private const val KUNCI_ID = "id_terjadwal"

    fun sinkron(konteks: Context, daftar: List<JadwalLengkap>) {
        val app = konteks.applicationContext
        val pref = app.getSharedPreferences(PREF, Context.MODE_PRIVATE)

        val aktif = daftar.filter { it.jadwal.aktif }
        val idBaru = aktif.map { it.jadwal.id }.toSet()
        val idLama = pref.getStringSet(KUNCI_ID, emptySet()).orEmpty().mapNotNull { it.toLongOrNull() }

        (idLama - idBaru).forEach { batalkan(app, it) }
        aktif.forEach { jadwalkan(app, it) }

        pref.edit().putStringSet(KUNCI_ID, idBaru.map { it.toString() }.toSet()).apply()
    }

    fun jadwalkan(konteks: Context, j: JadwalLengkap) {
        val am = konteks.getSystemService(AlarmManager::class.java) ?: return
        val waktu = Waktu.waktuBerikut(j.jadwal.jam)
        val pi = pendingAlarm(konteks, j.jadwal.id)

        try {
            val info = AlarmManager.AlarmClockInfo(waktu, pendingBukaAplikasi(konteks, j.jadwal.id))
            am.setAlarmClock(info, pi)
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, waktu, pi)
        }
    }

    fun batalkan(konteks: Context, jadwalId: Long) {
        val am = konteks.getSystemService(AlarmManager::class.java) ?: return
        am.cancel(pendingAlarm(konteks, jadwalId))
    }

    private fun pendingAlarm(konteks: Context, id: Long): PendingIntent {
        val intent = Intent(konteks, PengingatReceiver::class.java)
            .setAction(AKSI_ALARM)
            .putExtra(EX_ID, id)
        return PendingIntent.getBroadcast(
            konteks, id.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun pendingSudah(konteks: Context, id: Long): PendingIntent {
        val intent = Intent(konteks, PengingatReceiver::class.java)
            .setAction(AKSI_SUDAH)
            .putExtra(EX_ID, id)
        return PendingIntent.getBroadcast(
            konteks, (id + 500_000).toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun pendingBukaAplikasi(konteks: Context, id: Long): PendingIntent {
        val intent = Intent(konteks, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(
            konteks, (id + 900_000).toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buatSaluran(konteks: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val saluran = NotificationChannel(
            SALURAN,
            konteks.getString(R.string.saluran_nama),
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = konteks.getString(R.string.saluran_deskripsi) }
        konteks.getSystemService(NotificationManager::class.java)?.createNotificationChannel(saluran)
    }

    @SuppressLint("MissingPermission")
    fun tampilkan(konteks: Context, j: JadwalLengkap) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(konteks, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        buatSaluran(konteks)

        val isi = konteks.getString(
            R.string.format_pakan_porsi,
            JadwalAdapter.teksGram(j.jadwal.porsiGram),
            j.jadwal.namaPakan
        )

        val notif = NotificationCompat.Builder(konteks, SALURAN)
            .setSmallIcon(R.drawable.ic_notifikasi)
            .setContentTitle(konteks.getString(R.string.notif_judul, j.namaHewan))
            .setContentText(isi)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingBukaAplikasi(konteks, j.jadwal.id))
            .addAction(0, konteks.getString(R.string.notif_aksi_sudah), pendingSudah(konteks, j.jadwal.id))
            .build()

        NotificationManagerCompat.from(konteks).notify(j.jadwal.id.toInt(), notif)
    }

    fun hapusNotifikasi(konteks: Context, jadwalId: Long) {
        NotificationManagerCompat.from(konteks).cancel(jadwalId.toInt())
    }
}