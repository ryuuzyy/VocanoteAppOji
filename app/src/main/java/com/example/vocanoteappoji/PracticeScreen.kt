package com.example.vocanoteappoji

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

@Composable
fun PracticeScreen(
    title: String,
    words: List<VocabularyEntity>,
    allWords: List<VocabularyEntity>,
    examMode: Boolean,
    onAnswer: (VocabularyEntity, Boolean) -> Unit,
    onBack: () -> Unit
) {
    var sessionNumber by remember { mutableStateOf(0) }
    // 10 kata, yang hafalnya rendah lebih sering muncul
    val session = remember(sessionNumber) {
        words.map { it to it.mastery + Random.nextFloat() * 2f }
            .sortedBy { it.second }
            .take(10)
            .map { it.first }
    }
    var index by remember(sessionNumber) { mutableStateOf(0) }
    var score by remember(sessionNumber) { mutableStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back", fontSize = 17.sp) }
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold)

        val word = session.getOrNull(index)
        if (word == null) {
            Text(if (session.isEmpty()) "No words yet." else "Score: $score / ${session.size}")
            Button(onClick = { sessionNumber++ }) { Text("Next session") }
        } else {
            Text("Question ${index + 1} of ${session.size}")
            key(sessionNumber, index) {
                Question(
                    word = word,
                    allWords = allWords,
                    examMode = examMode,
                    onChecked = { correct ->
                        if (correct) score++
                        onAnswer(word, correct)
                    },
                    onNext = { index++ }
                )
            }
        }
    }
}

private fun normalize(text: String) =
    text.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()

@Composable
private fun Question(
    word: VocabularyEntity,
    allWords: List<VocabularyEntity>,
    examMode: Boolean,
    onChecked: (Boolean) -> Unit,
    onNext: () -> Unit
) {
    val speak = rememberSpeaker()
    val tokens = remember { word.example.split(" ").filter { it.isNotBlank() } }
    // 0 = pilihan ganda, 1 = susun kalimat, 2 = dengar lalu tulis
    val type = remember {
        val wanted = if (examMode) Random.nextInt(3) else when {
            word.mastery <= 1 -> 0
            word.mastery <= 3 -> 1
            else -> 2
        }
        if (wanted == 1 && tokens.size < 2) 0 else wanted
    }
    var result by remember { mutableStateOf<Boolean?>(null) }

    fun check(correct: Boolean) {
        if (result == null) {
            result = correct
            onChecked(correct)
        }
    }

    if (type == 0) {
        val options = remember {
            (allWords.map { it.meaning }
                .filter { !it.equals(word.meaning, ignoreCase = true) }
                .distinct()
                .shuffled()
                .take(3) + word.meaning).shuffled()
        }
        Text("What is the meaning of: " + word.word, fontSize = 20.sp)
        options.forEach { option ->
            OutlinedButton(
                onClick = { check(option == word.meaning) },
                enabled = result == null,
                modifier = Modifier.fillMaxWidth()
            ) { Text(option) }
        }
    } else if (type == 1) {
        val order = remember { tokens.indices.shuffled() }
        val picked = remember { mutableStateListOf<Int>() }
        Text("Arrange the sentence for: " + word.word, fontSize = 20.sp)
        Text(picked.joinToString(" ") { tokens[it] })
        order.filter { it !in picked }.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { i ->
                    OutlinedButton(onClick = { picked.add(i) }, enabled = result == null) { Text(tokens[i]) }
                }
            }
        }
        TextButton(onClick = { picked.clear() }, enabled = result == null) { Text("Clear") }
        Button(
            onClick = { check(normalize(picked.joinToString(" ") { tokens[it] }) == normalize(word.example)) },
            enabled = result == null && picked.size == tokens.size
        ) { Text("Check") }
    } else {
        val target = word.example.ifBlank { word.word }
        var typed by remember { mutableStateOf("") }
        Text("Listen and write what you hear", fontSize = 20.sp)
        Button(onClick = { speak(target) }) { Text("Play audio") }
        OutlinedTextField(value = typed, onValueChange = { typed = it }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { check(normalize(typed) == normalize(target)) },
            enabled = result == null && typed.isNotBlank()
        ) { Text("Check") }
    }

    result?.let { correct ->
        val answer = if (type == 0) word.meaning else word.example.ifBlank { word.word }
        Text(if (correct) "Correct!" else "Wrong. Answer: " + answer, fontWeight = FontWeight.Bold)
        Button(onClick = onNext) { Text("Next") }
    }
}