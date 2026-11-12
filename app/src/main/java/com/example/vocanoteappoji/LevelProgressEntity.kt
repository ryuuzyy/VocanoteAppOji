
package com.example.vocanoteappoji

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgressEntity(

    @PrimaryKey
    val levelNumber: Int,

    @ColumnInfo(name = "score")
    val score: Int = 0,

    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,

    @ColumnInfo(name = "last_played_at")
    val lastPlayedAt: String = ""
)
