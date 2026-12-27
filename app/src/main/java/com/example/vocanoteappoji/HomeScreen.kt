package com.example.vocanoteappoji

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    nama: String,
    vocabulary: List<VocabularyEntity>,
    onPractice: (Int) -> Unit,
    onExam: () -> Unit,
    onOpen: (String) -> Unit,
    onSync: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text("Welcome back,", fontSize = 14.sp)
        Text(nama, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Mastered words: " + vocabulary.count { it.mastery >= 4 } + " / " + vocabulary.size)

        Button(onClick = { onOpen("DICTIONARY") }, modifier = Modifier.fillMaxWidth()) { Text("Online Dictionary") }
        Button(onClick = { onOpen("VOCABULARY") }, modifier = Modifier.fillMaxWidth()) { Text("My Vocabulary") }
        Button(onClick = onExam, modifier = Modifier.fillMaxWidth()) { Text("Exam Mode") }
        OutlinedButton(onClick = onSync, modifier = Modifier.fillMaxWidth()) { Text("Sync with Server") }
        OutlinedButton(onClick = { onOpen("PROFILE") }, modifier = Modifier.fillMaxWidth()) { Text("My Profile") }

        Text("Categories", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        categoryNames.forEachIndexed { index, name ->
            val words = vocabulary.filter { it.level == index + 1 }
            Card(
                modifier = Modifier.fillMaxWidth().clickable(enabled = words.isNotEmpty()) { onPractice(index + 1) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(name, fontWeight = FontWeight.Bold)
                    Text(
                        if (words.isEmpty()) "Empty" else "" + words.count { it.mastery >= 4 } + " / " + words.size + " mastered",
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}