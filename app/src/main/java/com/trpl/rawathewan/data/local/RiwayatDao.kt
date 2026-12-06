package com.trpl.rawathewan.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trpl.rawathewan.data.model.JadwalLengkap
import com.trpl.rawathewan.data.model.JadwalPakan
import com.trpl.rawathewan.data.model.RiwayatPakan
import com.trpl.rawathewan.data.model.RiwayatLengkap

@Dao
interface RiwayatDao {

    @Query("SELECT * FROM riwayat_pakan WHERE tanggal = :tanggal")
    fun untukTanggal(tanggal: String): LiveData<List<RiwayatPakan>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun simpan(r: RiwayatPakan)

    @Query("DELETE FROM riwayat_pakan WHERE jadwalId = :jadwalId AND tanggal = :tanggal")
    suspend fun hapusCatatan(jadwalId: Long, tanggal: String)

    @Query("SELECT COUNT(*) FROM riwayat_pakan WHERE jadwalId = :jadwalId AND tanggal = :tanggal")
    suspend fun jumlahCatatan(jadwalId: Long, tanggal: String): Int

    @Query(
        "SELECT j.*, h.nama AS namaHewan FROM jadwal_pakan j " +
                "INNER JOIN hewan h ON h.id = j.hewanId WHERE j.id = :id"
    )
    suspend fun jadwalLengkap(id: Long): JadwalLengkap?

    @Query(
        "SELECT j.*, h.nama AS namaHewan FROM jadwal_pakan j " +
                "INNER JOIN hewan h ON h.id = j.hewanId WHERE j.aktif = 1"
    )
    suspend fun semuaAktif(): List<JadwalLengkap>

    @Query("SELECT * FROM jadwal_pakan WHERE hewanId = :hewanId")
    suspend fun jadwalHewan(hewanId: Long): List<JadwalPakan>

    @Query("SELECT * FROM riwayat_pakan WHERE jadwalId IN (:ids)")
    suspend fun riwayatJadwal(ids: List<Long>): List<RiwayatPakan>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun pulihkanJadwal(daftar: List<JadwalPakan>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun pulihkanRiwayat(daftar: List<RiwayatPakan>)

    @Query(
        "SELECT r.*, h.nama AS namaHewan, j.namaPakan AS namaPakan, " +
                "j.porsiGram AS porsiGram, j.jam AS jam FROM riwayat_pakan r " +
                "INNER JOIN jadwal_pakan j ON j.id = r.jadwalId " +
                "INNER JOIN hewan h ON h.id = j.hewanId " +
                "WHERE r.tanggal >= :sejak ORDER BY r.tanggal DESC, j.jam DESC"
    )
    fun sejak(sejak: String): LiveData<List<RiwayatLengkap>>
}