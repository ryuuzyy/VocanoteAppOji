
package com.example.vocanoteappoji

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserEntity(

    @PrimaryKey
    val id: Int = 1,

    @ColumnInfo(name = "nama")
    val nama: String,

    @ColumnInfo(name = "nim")
    val nim: String,

    @ColumnInfo(name = "jurusan")
    val jurusan: String
)
