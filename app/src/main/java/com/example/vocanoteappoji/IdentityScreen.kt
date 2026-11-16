
package com.example.vocanoteappoji

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vocanoteappoji.ui.theme.VocanoteAppOjiTheme

@Composable
fun IdentityScreen(
    onContinue: (String, String, String) -> Unit
) {

    // =====================================
    // STATE INPUT FORM
    // =====================================

    var nama by rememberSaveable {
        mutableStateOf("")
    }

    var nim by rememberSaveable {
        mutableStateOf("")
    }

    var jurusan by rememberSaveable {
        mutableStateOf("")
    }

    // =====================================
    // STATE VALIDASI
    // =====================================

    var namaError by rememberSaveable {
        mutableStateOf("")
    }

    var nimError by rememberSaveable {
        mutableStateOf("")
    }

    var jurusanError by rememberSaveable {
        mutableStateOf("")
    }

    var hasAttemptedContinue by rememberSaveable {
        mutableStateOf(false)
    }

    val purple = Color(0xFF7946D8)

    // =====================================
    // BACKGROUND
    // =====================================

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF8F5FF),
                        Color(0xFFEAE2FF),
                        Color(0xFFF8F5FF)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            // =====================================
            // LOGO VOCANOTE
            // =====================================

            Image(
                painter = painterResource(
                    id = R.drawable.vocanote_logo
                ),
                contentDescription = "Logo VOCANOTE",
                modifier = Modifier.size(180.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Learn Vocabulary, Play and Grow!",
                fontSize = 14.sp,
                color = Color(0xFF625A70)
            )

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "Let's Get Started!",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF292333)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Masukkan identitas untuk memulai belajar.",
                fontSize = 13.sp,
                color = Color(0xFF777080)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // =====================================
            // INPUT NAMA
            // =====================================

            OutlinedTextField(
                value = nama,

                onValueChange = {
                    nama = it

                    if (hasAttemptedContinue) {
                        namaError = if (it.isBlank()) {
                            "Nama wajib diisi."
                        } else {
                            ""
                        }
                    }
                },

                label = {
                    Text("Name")
                },

                placeholder = {
                    Text("Masukkan nama lengkap")
                },

                singleLine = true,

                isError = namaError.isNotEmpty(),

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(14.dp)
            )

            if (namaError.isNotEmpty()) {
                Text(
                    text = namaError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // =====================================
            // INPUT NIM
            // =====================================

            OutlinedTextField(
                value = nim,

                onValueChange = {
                    nim = it

                    if (hasAttemptedContinue) {
                        nimError = when {
                            it.isBlank() ->
                                "NIM wajib diisi."

                            !it.trim().all { char ->
                                char.isDigit()
                            } ->
                                "NIM hanya boleh berisi angka."

                            else -> ""
                        }
                    }
                },

                label = {
                    Text("NIM")
                },

                placeholder = {
                    Text("Masukkan NIM")
                },

                singleLine = true,

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),

                isError = nimError.isNotEmpty(),

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(14.dp)
            )

            if (nimError.isNotEmpty()) {
                Text(
                    text = nimError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // =====================================
            // INPUT JURUSAN
            // =====================================

            OutlinedTextField(
                value = jurusan,

                onValueChange = {
                    jurusan = it

                    if (hasAttemptedContinue) {
                        jurusanError = if (it.isBlank()) {
                            "Jurusan wajib diisi."
                        } else {
                            ""
                        }
                    }
                },

                label = {
                    Text("Major")
                },

                placeholder = {
                    Text("Contoh: Sistem Informasi")
                },

                singleLine = true,

                isError = jurusanError.isNotEmpty(),

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(14.dp)
            )

            if (jurusanError.isNotEmpty()) {
                Text(
                    text = jurusanError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // =====================================
            // BUTTON CONTINUE
            // =====================================

            Button(
                onClick = {

                    hasAttemptedContinue = true

                    // Membersihkan spasi di awal dan akhir
                    val namaValue = nama.trim()
                    val nimValue = nim.trim()
                    val jurusanValue = jurusan.trim()

                    // Validasi setiap input
                    val newNamaError =
                        if (namaValue.isBlank()) {
                            "Nama wajib diisi."
                        } else {
                            ""
                        }

                    val newNimError = when {
                        nimValue.isBlank() ->
                            "NIM wajib diisi."

                        !nimValue.all { char ->
                            char.isDigit()
                        } ->
                            "NIM hanya boleh berisi angka."

                        else -> ""
                    }

                    val newJurusanError =
                        if (jurusanValue.isBlank()) {
                            "Jurusan wajib diisi."
                        } else {
                            ""
                        }

                    // Memperbarui pesan kesalahan
                    namaError = newNamaError
                    nimError = newNimError
                    jurusanError = newJurusanError

                    // Melanjutkan hanya jika semua input valid
                    if (
                        newNamaError.isEmpty() &&
                        newNimError.isEmpty() &&
                        newJurusanError.isEmpty()
                    ) {

                        onContinue(
                            namaValue,
                            nimValue,
                            jurusanValue
                        )
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),

                shape = RoundedCornerShape(30.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = purple
                )
            ) {

                Text(
                    text = "Continue",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// =====================================
// PREVIEW
// =====================================

@Preview(showBackground = true)
@Composable
fun IdentityScreenPreview() {
    VocanoteAppOjiTheme {
        IdentityScreen(
            onContinue = { _, _, _ -> }
        )
    }
}
