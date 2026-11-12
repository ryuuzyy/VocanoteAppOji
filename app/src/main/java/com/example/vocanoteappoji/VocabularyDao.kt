
    package com.example.vocanoteappoji

    import androidx.room.Dao
    import androidx.room.Delete
    import androidx.room.Insert
    import androidx.room.OnConflictStrategy
    import androidx.room.Query
    import androidx.room.Update

    @Dao
    interface VocabularyDao {

        // CREATE: Menambahkan satu kosakata
        @Insert(onConflict = OnConflictStrategy.REPLACE)
        suspend fun insertVocabulary(vocabulary: VocabularyEntity)

        // CREATE: Menambahkan kosakata bawaan aplikasi
        @Insert
        suspend fun insertAllVocabulary(vocabulary: List<VocabularyEntity>)

        // READ: Mengambil seluruh kosakata
        @Query("SELECT * FROM vocabulary ORDER BY id ASC")
        suspend fun getAllVocabulary(): List<VocabularyEntity>

        // READ: Mengambil kosakata berdasarkan level
        @Query("SELECT * FROM vocabulary WHERE level = :level ORDER BY id ASC")
        suspend fun getVocabularyByLevel(level: Int): List<VocabularyEntity>

        // READ: Mengambil kosakata berdasarkan ID
        @Query("SELECT * FROM vocabulary WHERE id = :id LIMIT 1")
        suspend fun getVocabularyById(id: Int): VocabularyEntity?

        // READ: Menghitung jumlah kosakata
        @Query("SELECT COUNT(*) FROM vocabulary")
        suspend fun getVocabularyCount(): Int

        // UPDATE: Memperbarui kosakata
        @Update
        suspend fun updateVocabulary(vocabulary: VocabularyEntity)

        // DELETE: Menghapus berdasarkan objek
        @Delete
        suspend fun deleteVocabulary(vocabulary: VocabularyEntity)

        // DELETE: Menghapus berdasarkan ID
        @Query("DELETE FROM vocabulary WHERE id = :id")
        suspend fun deleteById(id: Int)

        // DELETE: Menghapus seluruh kosakata
        @Query("DELETE FROM vocabulary")
        suspend fun deleteAllVocabulary()
    }
