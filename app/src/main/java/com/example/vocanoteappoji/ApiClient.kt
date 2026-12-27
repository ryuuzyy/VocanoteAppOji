package com.example.vocanoteappoji

import android.net.Uri
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class Sense(val part: String, val definition: String, val example: String, val isSlang: Boolean)

data class DictionaryResult(
    val word: String,
    val senses: List<Sense>,
    val forms: List<String>,
    val sourceUrl: String
)

object ApiClient {

    private suspend fun request(url: String): String =
        withContext(Dispatchers.IO) {
            val connection = URL(url).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "VOCANOTE/1.1")
                val code = connection.responseCode
                if (code !in 200..299) throw IOException("HTTP $code")
                connection.inputStream.bufferedReader().use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }

    private fun JSONArray?.objects(): List<JSONObject> =
        if (this == null) emptyList() else (0 until length()).map { getJSONObject(it) }

    private fun JSONArray?.strings(): List<String> =
        if (this == null) emptyList() else (0 until length()).map { getString(it) }

    suspend fun search(word: String): DictionaryResult? {
        val text = request("https://freedictionaryapi.com/api/v1/entries/en/" + Uri.encode(word.trim().lowercase()))
        val json = JSONObject(text)
        val entries = json.optJSONArray("entries").objects()
        if (entries.isEmpty()) return null

        val senses = entries.flatMap { entry ->
            entry.optJSONArray("senses").objects().map { sense ->
                Sense(
                    part = entry.optString("partOfSpeech"),
                    definition = sense.optString("definition"),
                    example = sense.optJSONArray("examples").strings().firstOrNull() ?: "",
                    isSlang = "slang" in sense.optJSONArray("tags").strings()
                )
            }
        }

        val forms = entries
            .filter { it.optString("partOfSpeech") == "verb" }
            .flatMap { it.optJSONArray("forms").objects() }
            .mapNotNull { form ->
                val tags = form.optJSONArray("tags").strings()
                if ("past" in tags || "participle" in tags) {
                    form.optString("word") + " (" + tags.joinToString() + ")"
                } else null
            }
            .distinct()
            .take(6)

        return DictionaryResult(
            word = json.optString("word", word),
            senses = senses.filter { !it.isSlang }.take(5) + senses.filter { it.isSlang }.take(3),
            forms = forms,
            sourceUrl = json.optJSONObject("source")?.optString("url") ?: ""
        )
    }

    suspend fun translate(word: String): String {
        val url = "https://api.mymemory.translated.net/get?q=" + Uri.encode(word) + "&langpair=en%7Cid"
        return JSONObject(request(url)).getJSONObject("responseData").getString("translatedText")
    }
}