
package com.example.vocanoteappoji

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface UserDao {

    // CREATE: Menyimpan identitas pengguna
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // READ: Mengambil data identitas pengguna
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUser(): UserEntity?

    // UPDATE: Mengubah identitas pengguna
    @Update
    suspend fun updateUser(user: UserEntity)

    // DELETE: Menghapus identitas pengguna
    @Query("DELETE FROM user_profile")
    suspend fun deleteUser()
}
