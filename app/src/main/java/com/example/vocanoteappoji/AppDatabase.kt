
    package com.example.vocanoteappoji

    import android.content.Context
    import androidx.room.Database
    import androidx.room.Room
    import androidx.room.RoomDatabase

    @Database(
        entities = [
            VocabularyEntity::class,
            UserEntity::class,
            LevelProgressEntity::class
        ],
        version = 1,
        exportSchema = false
    )
    abstract class AppDatabase : RoomDatabase() {

        abstract fun vocabularyDao(): VocabularyDao

        abstract fun userDao(): UserDao

        abstract fun levelProgressDao(): LevelProgressDao

        companion object {

            // Membuat satu instance database untuk seluruh aplikasi
            @Volatile
            private var INSTANCE: AppDatabase? = null

            fun getDatabase(context: Context): AppDatabase {

                return INSTANCE ?: synchronized(this) {

                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "vocanote_database"
                    ).build()

                    INSTANCE = instance
                    instance
                }
            }
        }
    }
