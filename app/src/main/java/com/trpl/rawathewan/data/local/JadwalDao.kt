package com.trpl.rawathewan.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.trpl.rawathewan.data.model.JadwalLengkap
import com.trpl.rawathewan.data.model.JadwalPakan

@Dao
interface JadwalDao {

    @Query(
        "SELECT j.*, h.nama AS namaHewan FROM jadwal_pakan j " +
                "INNER JOIN hewan h ON h.id = j.hewanId " +
                "ORDER BY j.jam ASC, h.nama ASC"
    )
    fun semuaLengkap(): LiveData<List<JadwalLengkap>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun simpan(j: JadwalPakan)

    @Update
    suspend fun perbarui(j: JadwalPakan)

    @Delete
    suspend fun hapus(j: JadwalPakan)
}