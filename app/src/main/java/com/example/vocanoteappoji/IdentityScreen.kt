
    package com.example.vocanoteappoji

    import androidx.compose.foundation.background
    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.CircleShape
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

        var nama by rememberSaveable { mutableStateOf("") }
        var nim by rememberSaveable { mutableStateOf("") }
        var jurusan by rememberSaveable { mutableStateOf("") }

        var errorMessage by rememberSaveable { mutableStateOf("") }

        val purple = Color(0xFF7946D8)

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

                // Logo sementara VOCANOTE
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(Color.White, CircleShape),

                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "A",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = purple
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "VOCANOTE",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = purple
                )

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

                // INPUT NAMA
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Name") },
                    placeholder = { Text("Masukkan nama lengkap") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // INPUT NIM
                OutlinedTextField(
                    value = nim,
                    onValueChange = { nim = it },
                    label = { Text("NIM") },
                    placeholder = { Text("Masukkan NIM") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // INPUT JURUSAN
                OutlinedTextField(
                    value = jurusan,
                    onValueChange = { jurusan = it },
                    label = { Text("Major") },
                    placeholder = { Text("Contoh: Sistem Informasi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // PESAN VALIDASI
                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // TOMBOL LANJUTKAN
                Button(
                    onClick = {

                        if (
                            nama.isBlank() ||
                            nim.isBlank() ||
                            jurusan.isBlank()
                        ) {
                            errorMessage =
                                "Semua data wajib diisi terlebih dahulu."

                        } else if (!nim.trim().all { it.isDigit() }) {
                            errorMessage =
                                "NIM hanya boleh berisi angka."

                        } else {
                            errorMessage = ""

                            onContinue(
                                nama.trim(),
                                nim.trim(),
                                jurusan.trim()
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
                        text = "Continue →",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun IdentityScreenPreview() {
        VocanoteAppOjiTheme {
            IdentityScreen(
                onContinue = { _, _, _ -> }
            )
        }
    }
