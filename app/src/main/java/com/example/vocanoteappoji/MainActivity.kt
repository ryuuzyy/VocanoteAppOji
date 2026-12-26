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

        val database = AppDatabase.getDatabase(this)

        lifecycleScope.launch {
            DatabaseInitializer.initialize(database)

            if (database.userDao().getUser() != null) {
                openHome()
            } else {
                showIdentityScreen(database)
            }
        }
    }

    private fun showIdentityScreen(database: AppDatabase) {
        setContent {
            VocanoteAppOjiTheme {
                IdentityScreen(
                    onContinue = { nama, nim, jurusan ->
                        lifecycleScope.launch {
                            database.userDao().insertUser(
                                UserEntity(
                                    nama = nama,
                                    nim = nim,
                                    jurusan = jurusan
                                )
                            )
                            openHome()
                        }
                    }
                )
            }
        }
    }

    private fun openHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}