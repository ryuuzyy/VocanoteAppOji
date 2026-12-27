package com.example.vocanoteappoji

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.vocanoteappoji.ui.theme.VocanoteAppOjiTheme
import kotlinx.coroutines.launch

class HomeActivity : ComponentActivity() {

    private fun message(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()

    private fun openLogin() {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val userDao = database.userDao()
        val dao = database.vocabularyDao()
        val sync = VocabularySync(dao)

        setContent {
            VocanoteAppOjiTheme {
                var user by remember { mutableStateOf<UserEntity?>(null) }
                var vocabulary by remember { mutableStateOf<List<VocabularyEntity>>(emptyList()) }
                var screen by rememberSaveable { mutableStateOf("HOME") }
                var category by rememberSaveable { mutableStateOf(0) }
                var exam by rememberSaveable { mutableStateOf(false) }
                var protectedWord by rememberSaveable { mutableStateOf("") }

                BackHandler(enabled = screen != "HOME") { screen = "HOME" }

                LaunchedEffect(Unit) {
                    DatabaseInitializer.initialize(database)
                    val saved = userDao.getUser()
                    if (saved == null) {
                        openLogin()
                    } else {
                        vocabulary = dao.getAllVocabulary()
                        user = saved
                    }
                }

                val addWord: (VocabularyEntity) -> Unit = { item ->
                    lifecycleScope.launch {
                        val id = dao.insertVocabulary(item).toInt()
                        val sent = sync.upload(item.copy(id = id))
                        vocabulary = dao.getAllVocabulary()
                        message(if (sent) "Saved to phone and server" else "Saved on phone only")
                    }
                }

                Surface(modifier = Modifier.fillMaxSize()) {
                    val current = user
                    if (current == null) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        when (screen) {
                            "HOME" -> HomeScreen(
                                nama = current.nama,
                                vocabulary = vocabulary,
                                onPractice = { category = it; exam = false; screen = "PRACTICE" },
                                onExam = { category = 0; exam = true; screen = "PRACTICE" },
                                onOpen = { screen = it },
                                onSync = {
                                    lifecycleScope.launch {
                                        val ok = sync.syncAll()
                                        vocabulary = dao.getAllVocabulary()
                                        message(if (ok) "Sync done" else "Sync failed")
                                    }
                                }
                            )

                            "DICTIONARY" -> DictionaryScreen(
                                vocabulary = vocabulary,
                                onSave = addWord,
                                onBack = { screen = "HOME" }
                            )

                            "PRACTICE" -> PracticeScreen(
                                title = if (exam) "Exam Mode" else categoryName(category),
                                words = if (category == 0) vocabulary else vocabulary.filter { it.level == category },
                                allWords = vocabulary,
                                examMode = exam,
                                onAnswer = { word, correct ->
                                    lifecycleScope.launch {
                                        val next = (word.mastery + if (correct) 1 else -1).coerceIn(0, 5)
                                        dao.setMastery(word.id, next)
                                        vocabulary = dao.getAllVocabulary()
                                    }
                                },
                                onBack = { screen = "HOME" }
                            )

                            "VOCABULARY" -> VocabularyScreen(
                                vocabulary = vocabulary,
                                onBack = { screen = "HOME" },
                                onAddVocabulary = addWord,
                                onUpdateVocabulary = { item ->
                                    lifecycleScope.launch {
                                        val old = dao.getVocabularyById(item.id) ?: return@launch
                                        val merged = item.copy(remoteId = old.remoteId, mastery = old.mastery)
                                        dao.updateVocabulary(merged)
                                        val sent = sync.upload(merged)
                                        vocabulary = dao.getAllVocabulary()
                                        message(if (sent) "Updated on server" else "Updated on phone only")
                                    }
                                },
                                onDeleteVocabulary = { item ->
                                    if (item.isDefault) {
                                        protectedWord = item.word
                                    } else {
                                        lifecycleScope.launch {
                                            val ok = sync.delete(item)
                                            vocabulary = dao.getAllVocabulary()
                                            message(if (ok) "Deleted" else "Delete needs internet")
                                        }
                                    }
                                }
                            )

                            "PROFILE" -> ProfileScreen(
                                nama = current.nama,
                                nim = current.nim,
                                jurusan = current.jurusan,
                                completedLevels = (1..categoryNames.size).count { number ->
                                    val words = vocabulary.filter { it.level == number }
                                    words.isNotEmpty() && words.all { it.mastery >= 4 }
                                },
                                onBack = { screen = "HOME" },
                                onResetProgress = {
                                    lifecycleScope.launch {
                                        dao.resetMastery()
                                        vocabulary = dao.getAllVocabulary()
                                    }
                                },
                                onLogout = {
                                    lifecycleScope.launch {
                                        userDao.deleteUser()
                                        dao.resetMastery()
                                        openLogin()
                                    }
                                }
                            )
                        }
                    }
                }

                if (protectedWord.isNotEmpty()) {
                    AlertDialog(
                        onDismissRequest = { protectedWord = "" },
                        title = { Text("Default Vocabulary") },
                        text = { Text(protectedWord + " is built-in and cannot be deleted.") },
                        confirmButton = { TextButton(onClick = { protectedWord = "" }) { Text("OK") } }
                    )
                }
            }
        }
    }
}