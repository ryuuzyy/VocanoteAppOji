package com.example.vocanoteappoji

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.IOException
import kotlinx.coroutines.launch
import org.json.JSONException

@Composable
fun DictionaryScreen(
    vocabulary: List<VocabularyEntity>,
    onSave: (VocabularyEntity) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val speak = rememberSpeaker()
    var query by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<DictionaryResult?>(null) }
    var meaning by remember { mutableStateOf("") }
    var example by remember { mutableStateOf("") }
    var level by remember { mutableStateOf(1) }
    var loading by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf("") }

    fun search() {
        scope.launch {
            loading = true
            info = ""
            result = null
            try {
                val found = ApiClient.search(query)
                if (found == null) {
                    info = "Word not found."
                } else {
                    meaning = try {
                        ApiClient.translate(found.word)
                    } catch (e: IOException) {
                        ""
                    } catch (e: JSONException) {
                        ""
                    }
                    example = found.senses.map { it.example }.firstOrNull { it.isNotBlank() } ?: ""
                    level = suggestCategory(found.word, example)
                    result = found
                }
            } catch (e: IOException) {
                info = "Failed: check your internet connection."
            } catch (e: JSONException) {
                info = "Unexpected response from dictionary."
            }
            loading = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back", fontSize = 17.sp) }
        Text("Online Dictionary", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("English word") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { search() }, enabled = query.isNotBlank() && !loading) {
            Text(if (loading) "Searching..." else "Search")
        }
        if (info.isNotEmpty()) Text(info)

        result?.let { found ->
            Text(found.word, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { speak(found.word) }) { Text("Play sound") }
            if (found.forms.isNotEmpty()) Text("Verb forms: " + found.forms.joinToString("; "))
            found.senses.forEach { sense ->
                val label = if (sense.isSlang) "[slang] " else ""
                Text(label + sense.part + ": " + sense.definition)
            }
            OutlinedTextField(
                value = meaning,
                onValueChange = { meaning = it },
                label = { Text("Arti Indonesia (periksa dulu)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = example,
                onValueChange = { example = it },
                label = { Text("Example sentence") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                (1..categoryNames.size).forEach { number ->
                    FilterChip(
                        selected = level == number,
                        onClick = { level = number },
                        label = { Text(categoryName(number)) }
                    )
                }
            }
            Text("Selected: " + categoryName(level))
            Button(
                enabled = meaning.isNotBlank() && example.isNotBlank(),
                onClick = {
                    if (vocabulary.any { it.word.equals(found.word, ignoreCase = true) }) {
                        info = "Word already saved."
                    } else {
                        onSave(
                            VocabularyEntity(
                                word = found.word,
                                meaning = meaning.trim(),
                                example = example.trim(),
                                category = categoryName(level),
                                level = level
                            )
                        )
                    }
                    result = null
                    query = ""
                }
            ) { Text("Save to My Vocabulary") }
            Text("Source: Wiktionary (CC BY-SA 4.0) via FreeDictionaryAPI.com", fontSize = 11.sp)
            Text(found.sourceUrl, fontSize = 11.sp)
        }
    }
}