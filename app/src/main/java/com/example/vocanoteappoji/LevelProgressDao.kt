
package com.example.vocanoteappoji

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface LevelProgressDao {

    // CREATE: Menyimpan progres satu level
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: LevelProgressEntity)

    // CREATE: Menyimpan lima progres level sekaligus
    @Insert
    suspend fun insertAllProgress(progress: List<LevelProgressEntity>)

    // READ: Mengambil seluruh progres level
    @Query("SELECT * FROM level_progress ORDER BY levelNumber ASC")
    suspend fun getAllProgress(): List<LevelProgressEntity>

    // READ: Mengambil progres berdasarkan nomor level
    @Query("SELECT * FROM level_progress WHERE levelNumber = :levelNumber LIMIT 1")
    suspend fun getProgressByLevel(levelNumber: Int): LevelProgressEntity?

    // READ: Menghitung jumlah data progres
    @Query("SELECT COUNT(*) FROM level_progress")
    suspend fun getProgressCount(): Int

    // UPDATE: Memperbarui progres level
    @Update
    suspend fun updateProgress(progress: LevelProgressEntity)

    // DELETE: Menghapus seluruh data progres
    @Query("DELETE FROM level_progress")
    suspend fun deleteAllProgress()
}
