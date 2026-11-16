
package com.example.vocanoteappoji

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.vocanoteappoji.ui.theme.VocanoteAppOjiTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)

        val userDao = database.userDao()
        val vocabularyDao = database.vocabularyDao()
        val progressDao = database.levelProgressDao()

        setContent {
            VocanoteAppOjiTheme {

                // STATE DATA APLIKASI
                var user by remember {
                    mutableStateOf<UserEntity?>(null)
                }

                var vocabulary by remember {
                    mutableStateOf<List<VocabularyEntity>>(emptyList())
                }

                var progress by remember {
                    mutableStateOf<List<LevelProgressEntity>>(emptyList())
                }

                // STATE NAVIGASI
                var currentScreen by rememberSaveable {
                    mutableStateOf("HOME")
                }

                // MENGATUR TOMBOL BACK HP
                BackHandler(enabled = currentScreen != "HOME") {
                    currentScreen = "HOME"
                }

                // STATE QUIZ
                var activeQuizLevel by rememberSaveable {
                    mutableStateOf(1)
                }

                var quizQuestions by remember {
                    mutableStateOf<List<VocabularyEntity>>(emptyList())
                }

                var isQuizLoading by remember {
                    mutableStateOf(false)
                }

                var showQuizResult by rememberSaveable {
                    mutableStateOf(false)
                }

                var quizResultScore by rememberSaveable {
                    mutableStateOf(0)
                }

                var quizResultLevel by rememberSaveable {
                    mutableStateOf(1)
                }

                // STATE PESAN
                var quizDataError by rememberSaveable {
                    mutableStateOf("")
                }

                var protectedWord by rememberSaveable {
                    mutableStateOf("")
                }

                // =====================================
                // INISIALISASI DATABASE
                // =====================================

                LaunchedEffect(Unit) {

                    DatabaseInitializer.initialize(database)

                    val savedUser = userDao.getUser()

                    if (savedUser == null) {

                        startActivity(
                            Intent(
                                this@HomeActivity,
                                MainActivity::class.java
                            ).apply {
                                flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                        )

                        finish()

                    } else {

                        user = savedUser
                        vocabulary = vocabularyDao.getAllVocabulary()
                        progress = progressDao.getAllProgress()
                    }
                }

                // =====================================
                // MEMUAT SOAL QUIZ
                // =====================================

                LaunchedEffect(currentScreen, activeQuizLevel) {

                    if (currentScreen == "QUIZ") {

                        isQuizLoading = true
                        quizQuestions = emptyList()

                        val allVocabulary =
                            vocabularyDao.getAllVocabulary()

                        val selectedQuestions = allVocabulary
                            .filter {
                                it.level == activeQuizLevel &&
                                        it.isDefault
                            }
                            .sortedBy { it.id }
                            .take(5)

                        vocabulary = allVocabulary

                        if (selectedQuestions.size == 5) {

                            quizQuestions = selectedQuestions

                        } else {

                            quizDataError =
                                "Level $activeQuizLevel membutuhkan " +
                                        "5 kosakata bawaan. Data saat ini hanya " +
                                        "${selectedQuestions.size}."

                            currentScreen = "HOME"
                        }

                        isQuizLoading = false
                    }
                }

                // =====================================
                // PERHITUNGAN PROGRES
                // =====================================

                val completedLevels =
                    progress.count { it.isCompleted }

                val currentLevel =
                    progress.firstOrNull {
                        !it.isCompleted
                    }?.levelNumber ?: 5

                // =====================================
                // MEMBUKA QUIZ
                // =====================================

                val openQuiz: (Int) -> Unit = { level ->

                    activeQuizLevel = level
                    quizQuestions = emptyList()
                    currentScreen = "QUIZ"
                }

                // =====================================
                // TAMPILAN UTAMA
                // =====================================

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF8F5FF)
                ) {

                    if (user == null) {

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF7946D8)
                            )
                        }

                    } else {

                        when (currentScreen) {

                            "HOME" -> {

                                HomeScreen(
                                    nama = user!!.nama,
                                    nim = user!!.nim,
                                    jurusan = user!!.jurusan,
                                    progress = progress,
                                    onStartLevel = openQuiz,

                                    onOpenVocabulary = {
                                        lifecycleScope.launch {

                                            vocabulary =
                                                vocabularyDao.getAllVocabulary()

                                            currentScreen = "VOCABULARY"
                                        }
                                    },

                                    onOpenProfile = {
                                        currentScreen = "PROFILE"
                                    }
                                )
                            }

                            "QUIZ" -> {

                                if (
                                    isQuizLoading ||
                                    quizQuestions.size != 5
                                ) {

                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = Color(0xFF7946D8)
                                        )
                                    }

                                } else {

                                    QuizScreen(
                                        level = activeQuizLevel,
                                        questions = quizQuestions,
                                        allVocabulary = vocabulary,
                                        onBack = {
                                            currentScreen = "HOME"
                                        },
                                        onFinish = { score ->

                                            lifecycleScope.launch {

                                                val previousProgress =
                                                    progressDao.getProgressByLevel(
                                                        activeQuizLevel
                                                    )

                                                val date =
                                                    SimpleDateFormat(
                                                        "dd MMM yyyy, HH:mm",
                                                        Locale("id", "ID")
                                                    ).format(Date())

                                                progressDao.insertProgress(
                                                    LevelProgressEntity(
                                                        levelNumber =
                                                            activeQuizLevel,

                                                        score = score,

                                                        isCompleted =
                                                            previousProgress
                                                                ?.isCompleted == true ||
                                                                    score >= 4,

                                                        lastPlayedAt = date
                                                    )
                                                )

                                                progress =
                                                    progressDao.getAllProgress()

                                                quizResultLevel =
                                                    activeQuizLevel

                                                quizResultScore = score

                                                quizQuestions = emptyList()

                                                currentScreen = "HOME"

                                                showQuizResult = true
                                            }
                                        }
                                    )
                                }
                            }

                            "VOCABULARY" -> {

                                VocabularyScreen(
                                    vocabulary = vocabulary,

                                    onBack = {
                                        currentScreen = "HOME"
                                    },

                                    onAddVocabulary = { newVocabulary ->

                                        lifecycleScope.launch {

                                            vocabularyDao.insertVocabulary(
                                                newVocabulary
                                            )

                                            vocabulary =
                                                vocabularyDao.getAllVocabulary()
                                        }
                                    },

                                    onUpdateVocabulary = { updatedVocabulary ->

                                        lifecycleScope.launch {

                                            vocabularyDao.updateVocabulary(
                                                updatedVocabulary
                                            )

                                            vocabulary =
                                                vocabularyDao.getAllVocabulary()
                                        }
                                    },

                                    onDeleteVocabulary = { item ->

                                        lifecycleScope.launch {

                                            if (item.isDefault) {

                                                protectedWord = item.word

                                            } else {

                                                vocabularyDao.deleteVocabulary(
                                                    item
                                                )

                                                vocabulary =
                                                    vocabularyDao.getAllVocabulary()
                                            }
                                        }
                                    }
                                )
                            }

                            "PROFILE" -> {

                                ProfileScreen(
                                    nama = user!!.nama,
                                    nim = user!!.nim,
                                    jurusan = user!!.jurusan,

                                    currentLevel = currentLevel,
                                    completedLevels = completedLevels,

                                    onBack = {
                                        currentScreen = "HOME"
                                    },

                                    // RESET PROGRES
                                    onResetProgress = {

                                        lifecycleScope.launch {

                                            progressDao.deleteAllProgress()

                                            LevelProgressData
                                                .insertDefaultProgressIfNeeded(
                                                    progressDao
                                                )

                                            progress =
                                                progressDao.getAllProgress()
                                        }
                                    },

                                    // LOGOUT
                                    onLogout = {

                                        lifecycleScope.launch {

                                            // Hapus identitas pengguna
                                            userDao.deleteUser()

                                            // Reset semua progres
                                            progressDao.deleteAllProgress()

                                            LevelProgressData
                                                .insertDefaultProgressIfNeeded(
                                                    progressDao
                                                )

                                            // Hapus kosakata tambahan pengguna
                                            val allVocabulary =
                                                vocabularyDao.getAllVocabulary()

                                            allVocabulary
                                                .filter { !it.isDefault }
                                                .forEach { item ->
                                                    vocabularyDao.deleteVocabulary(
                                                        item
                                                    )
                                                }

                                            // Kembali ke halaman identitas
                                            startActivity(
                                                Intent(
                                                    this@HomeActivity,
                                                    MainActivity::class.java
                                                ).apply {
                                                    flags =
                                                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                                                }
                                            )

                                            finish()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // =====================================
                // HASIL QUIZ
                // =====================================

                if (showQuizResult) {

                    val passed = quizResultScore >= 4

                    AlertDialog(
                        onDismissRequest = {
                            showQuizResult = false
                        },

                        title = {
                            Text(
                                text = when {
                                    !passed -> "Level Not Passed"
                                    quizResultLevel == 5 ->
                                        "VOCANOTE V1 Completed!"
                                    else -> "Level Passed!"
                                }
                            )
                        },

                        text = {
                            Text(
                                text = if (passed) {
                                    "Your score is $quizResultScore / 5. " +
                                            "Congratulations! You passed Level " +
                                            "$quizResultLevel."
                                } else {
                                    "Your score is $quizResultScore / 5. " +
                                            "You need at least 4 correct answers " +
                                            "to pass. Please try again."
                                }
                            )
                        },

                        confirmButton = {

                            TextButton(
                                onClick = {

                                    showQuizResult = false

                                    if (!passed) {
                                        openQuiz(quizResultLevel)
                                    }
                                }
                            ) {
                                Text(
                                    text = if (passed) {
                                        "Continue"
                                    } else {
                                        "Retry Level"
                                    },
                                    color = Color(0xFF7946D8)
                                )
                            }
                        }
                    )
                }

                // =====================================
                // PERLINDUNGAN KOSAKATA BAWAAN
                // =====================================

                if (protectedWord.isNotEmpty()) {

                    AlertDialog(
                        onDismissRequest = {
                            protectedWord = ""
                        },

                        title = {
                            Text("Default Vocabulary")
                        },

                        text = {
                            Text(
                                "\"$protectedWord\" is a built-in " +
                                        "vocabulary used in the learning levels. " +
                                        "It cannot be deleted."
                            )
                        },

                        confirmButton = {

                            TextButton(
                                onClick = {
                                    protectedWord = ""
                                }
                            ) {
                                Text("OK")
                            }
                        }
                    )
                }

                // =====================================
                // PERINGATAN DATA QUIZ
                // =====================================

                if (quizDataError.isNotEmpty()) {

                    AlertDialog(
                        onDismissRequest = {
                            quizDataError = ""
                        },

                        title = {
                            Text("Quiz Data Error")
                        },

                        text = {
                            Text(quizDataError)
                        },

                        confirmButton = {

                            TextButton(
                                onClick = {
                                    quizDataError = ""
                                }
                            ) {
                                Text("OK")
                            }
                        }
                    )
                }
            }
        }
    }
}

// =============================================
// HOME SCREEN
// =============================================

@Composable
fun HomeScreen(
    nama: String,
    nim: String,
    jurusan: String,
    progress: List<LevelProgressEntity>,
    onStartLevel: (Int) -> Unit,
    onOpenVocabulary: () -> Unit,
    onOpenProfile: () -> Unit
) {

    val purple = Color(0xFF7946D8)
    val background = Color(0xFFF8F5FF)

    val levelNames = listOf(
        "Basic Words",
        "Daily Activities",
        "Food & Drinks",
        "Education",
        "Everyday Expressions"
    )

    val completedLevels =
        progress.count { it.isCompleted }

    val currentLevel =
        progress.firstOrNull {
            !it.isCompleted
        }?.levelNumber ?: 5

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        // HEADER
        Text(
            text = "Good Morning,",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Text(
            text = "$nama 👋",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF292333)
        )

        Spacer(modifier = Modifier.height(22.dp))

        // LEARNING PROGRESS
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = purple
            ),
            shape = RoundedCornerShape(20.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Learning Progress",
                    color = Color.White,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$completedLevels of 5 Levels Completed",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = {
                        completedLevels / 5f
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Color.White,
                    trackColor = Color(0xFFB99BE9)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (completedLevels == 5) {
                        "You completed all learning levels!"
                    } else {
                        "Current Level: $currentLevel of 5"
                    },
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // MENU FITUR
        Text(
            text = "Explore VOCANOTE",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF292333)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        onOpenVocabulary()
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "📚",
                        fontSize = 28.sp
                    )

                    Text(
                        text = "Vocabulary",
                        color = purple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        onOpenProfile()
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "👤",
                        fontSize = 28.sp
                    )

                    Text(
                        text = "My Profile",
                        color = purple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // LEARNING PATH
        Text(
            text = "Learning Path",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF292333)
        )

        Spacer(modifier = Modifier.height(12.dp))

        val progressByLevel =
            progress.associateBy { it.levelNumber }

        // LIMA LEVEL
        levelNames.forEachIndexed { index, level ->

            val levelNumber = index + 1

            val isCompleted =
                progressByLevel[levelNumber]?.isCompleted == true

            val isUnlocked =
                levelNumber == 1 ||
                        (1 until levelNumber).all { previousLevel ->
                            progressByLevel[previousLevel]?.isCompleted == true
                        }

            val status = when {
                isCompleted -> "Completed"
                isUnlocked -> "Start"
                else -> "Locked"
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable(enabled = isUnlocked) {
                        onStartLevel(levelNumber)
                    },

                shape = RoundedCornerShape(15.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Level $levelNumber",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF292333)
                        )

                        Text(
                            text = level,
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }

                    Text(
                        text = status,
                        color = when {
                            isCompleted -> Color(0xFF238443)
                            isUnlocked -> purple
                            else -> Color.Gray
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // IDENTITAS PENGGUNA
        Text(
            text = "NIM: $nim",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Major: $jurusan",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}
