package com.example.vocanoteappoji

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        val error = task.exception
        if (error != null) continuation.resumeWithException(error)
        else if (task.isCanceled) continuation.cancel()
        else continuation.resume(task.result)
    }
}

class VocabularySync(private val dao: VocabularyDao) {

    private suspend fun userWords(): CollectionReference {
        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid
            ?: withTimeout(8000) { auth.signInAnonymously().awaitResult() }.user!!.uid
        return FirebaseFirestore.getInstance()
            .collection("users").document(uid).collection("vocabulary")
    }

    private suspend fun safely(block: suspend () -> Unit): Boolean =
        try {
            block()
            true
        } catch (e: TimeoutCancellationException) {
            false
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("VocabularySync", "Firebase gagal", e)
            false
        }

    // CREATE dan UPDATE
    suspend fun upload(item: VocabularyEntity): Boolean = safely {
        val words = userWords()
        val document = if (item.remoteId.isEmpty()) words.document() else words.document(item.remoteId)
        // id disimpan dulu supaya kirim ulang tidak membuat data dobel
        dao.updateVocabulary(item.copy(remoteId = document.id))
        val data = mapOf(
            "word" to item.word,
            "meaning" to item.meaning,
            "example" to item.example,
            "level" to item.level
        )
        withTimeout(8000) { document.set(data).awaitResult() }
    }

    // DELETE
    suspend fun delete(item: VocabularyEntity): Boolean = safely {
        if (item.remoteId.isNotEmpty()) {
            val document = userWords().document(item.remoteId)
            withTimeout(8000) { document.delete().awaitResult() }
        }
        dao.deleteVocabulary(item)
    }

    // READ: kirim kata sendiri, lalu ambil yang belum ada di HP
    suspend fun syncAll(): Boolean = safely {
        dao.getAllVocabulary().filter { !it.isDefault }.forEach {
            check(upload(it)) { "Upload gagal" }
        }
        val known = dao.getAllVocabulary().map { it.remoteId }.toSet()
        val words = userWords()
        val snapshot = withTimeout(8000) { words.get(Source.SERVER).awaitResult() }
        snapshot.documents.filter { it.id !in known }.forEach { document ->
            val word = document.getString("word") ?: return@forEach
            val level = document.getLong("level")?.toInt() ?: categoryNames.size
            dao.insertVocabulary(
                VocabularyEntity(
                    word = word,
                    meaning = document.getString("meaning") ?: "",
                    example = document.getString("example") ?: "",
                    category = categoryName(level),
                    level = level,
                    remoteId = document.id
                )
            )
        }
    }
}