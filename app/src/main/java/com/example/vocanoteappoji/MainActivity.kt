
package com.example.vocanoteappoji

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.vocanoteappoji.ui.theme.VocanoteAppOjiTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Mengambil database VOCANOTE
        val database = AppDatabase.getDatabase(this)

        // Menyiapkan data awal aplikasi
        lifecycleScope.launch {
            DatabaseInitializer.initialize(database)
        }

        setContent {
            VocanoteAppOjiTheme {

                // Menampilkan halaman input identitas
                IdentityScreen(
                    onContinue = { nama, nim, jurusan ->

                        lifecycleScope.launch {

                            // Menyimpan identitas ke database Room
                            database.userDao().insertUser(
                                UserEntity(
                                    nama = nama,
                                    nim = nim,
                                    jurusan = jurusan
                                )
                            )

                            // Berpindah ke HomeActivity
                            val intent = Intent(
                                this@MainActivity,
                                HomeActivity::class.java
                            ).apply {
                                putExtra("EXTRA_NAME", nama)
                                putExtra("EXTRA_NIM", nim)
                                putExtra("EXTRA_MAJOR", jurusan)
                            }

                            startActivity(intent)

// Menghapus halaman Login dari Back Stack
                            finish()
                        }
                    }
                )
            }
        }
    }
}
