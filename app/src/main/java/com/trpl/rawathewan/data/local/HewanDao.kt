package com.trpl.rawathewan.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.trpl.rawathewan.data.model.Hewan

@Dao
interface HewanDao {

    @Query("SELECT * FROM hewan WHERE nama LIKE '%' || :kunci || '%' ORDER BY nama ASC")
    fun cari(kunci: String): LiveData<List<Hewan>>

    @Query("SELECT * FROM hewan ORDER BY nama ASC")
    fun semua(): LiveData<List<Hewan>>

    @Query("SELECT COUNT(*) FROM hewan")
    fun jumlah(): LiveData<Int>

    @Query("SELECT * FROM hewan WHERE id = :id")
    fun ambil(id: Long): LiveData<Hewan?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun simpan(h: Hewan)

    @Update
    suspend fun perbarui(h: Hewan)

    @Delete
    suspend fun hapus(h: Hewan)
}