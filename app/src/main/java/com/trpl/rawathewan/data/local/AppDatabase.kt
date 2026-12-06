package com.trpl.rawathewan.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.trpl.rawathewan.data.model.Hewan
import com.trpl.rawathewan.data.model.JadwalPakan
import com.trpl.rawathewan.data.model.RiwayatPakan

@Database(
    entities = [Hewan::class, JadwalPakan::class, RiwayatPakan::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun hewanDao(): HewanDao
    abstract fun jadwalDao(): JadwalDao
    abstract fun riwayatDao(): RiwayatDao

    companion object {
        @Volatile
        private var contoh: AppDatabase? = null

        private val MIGRASI_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `riwayat_pakan` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`jadwalId` INTEGER NOT NULL, " +
                            "`tanggal` TEXT NOT NULL, " +
                            "`waktu` INTEGER NOT NULL, " +
                            "FOREIGN KEY(`jadwalId`) REFERENCES `jadwal_pakan`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS " +
                            "`index_riwayat_pakan_jadwalId_tanggal` ON `riwayat_pakan` (`jadwalId`, `tanggal`)"
                )
            }
        }

        fun ambil(konteks: Context): AppDatabase =
            contoh ?: synchronized(this) {
                contoh ?: Room.databaseBuilder(
                    konteks.applicationContext,
                    AppDatabase::class.java,
                    "rawathewan.db"
                )
                    .addMigrations(MIGRASI_2_3)
                    .fallbackToDestructiveMigration(true)
                    .build().also { contoh = it }
            }
    }
}