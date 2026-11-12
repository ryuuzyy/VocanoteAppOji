
package com.example.vocanoteappoji

object DatabaseInitializer {

    // Menyiapkan data awal VOCANOTE
    suspend fun initialize(database: AppDatabase) {

        // Memasukkan 25 kosakata bawaan
        VocabularyData.insertDefaultVocabularyIfNeeded(
            database.vocabularyDao()
        )

        // Memasukkan lima data progres level
        LevelProgressData.insertDefaultProgressIfNeeded(
            database.levelProgressDao()
        )
    }
}
