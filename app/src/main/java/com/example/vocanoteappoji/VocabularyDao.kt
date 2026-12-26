package com.example.vocanoteappoji

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface VocabularyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabulary(vocabulary: VocabularyEntity): Long

    @Insert
    suspend fun insertAllVocabulary(vocabulary: List<VocabularyEntity>)

    @Query("SELECT * FROM vocabulary ORDER BY id ASC")
    suspend fun getAllVocabulary(): List<VocabularyEntity>

    @Query("SELECT * FROM vocabulary WHERE id = :id LIMIT 1")
    suspend fun getVocabularyById(id: Int): VocabularyEntity?

    @Query("SELECT COUNT(*) FROM vocabulary")
    suspend fun getVocabularyCount(): Int

    @Update
    suspend fun updateVocabulary(vocabulary: VocabularyEntity)

    @Delete
    suspend fun deleteVocabulary(vocabulary: VocabularyEntity)

    @Query("UPDATE vocabulary SET mastery = :mastery WHERE id = :id")
    suspend fun setMastery(id: Int, mastery: Int)

    @Query("UPDATE vocabulary SET mastery = 0")
    suspend fun resetMastery()
}