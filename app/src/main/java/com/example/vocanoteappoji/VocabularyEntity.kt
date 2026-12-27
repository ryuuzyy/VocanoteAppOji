package com.example.vocanoteappoji

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocabulary")
data class VocabularyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "word") val word: String,
    @ColumnInfo(name = "meaning") val meaning: String,
    @ColumnInfo(name = "example") val example: String,
    @ColumnInfo(name = "category") val category: String,
    @ColumnInfo(name = "level") val level: Int,
    @ColumnInfo(name = "is_default") val isDefault: Boolean = false,
    @ColumnInfo(name = "remote_id", defaultValue = "''") val remoteId: String = "",
    @ColumnInfo(name = "mastery", defaultValue = "0") val mastery: Int = 0
)