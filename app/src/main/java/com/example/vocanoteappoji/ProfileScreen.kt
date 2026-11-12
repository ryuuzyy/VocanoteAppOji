
package com.example.vocanoteappoji

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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

@Composable
fun ProfileScreen(
    nama: String,
    nim: String,
    jurusan: String,
    currentLevel: Int = 1,
    completedLevels: Int = 0,
    onBack: () -> Unit,
    onResetProgress: () -> Unit,
    onLogout: () -> Unit
) {

    val purple = Color(0xFF7946D8)
    val background = Color(0xFFF8F5FF)

    var showResetDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showLogoutDialog by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // HEADER
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = onBack
            ) {

                Text(
                    text = "← Back",
                    color = purple
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "My Profile",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF292333)
            )

            Spacer(modifier = Modifier.weight(1f))

            Spacer(modifier = Modifier.width(55.dp))
        }

        Spacer(modifier = Modifier.height(28.dp))

        // AVATAR SEMENTARA
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = nama.trim()
                    .firstOrNull()
                    ?.uppercaseChar()
                    ?.toString() ?: "V",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = purple
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = nama,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF292333)
        )

        Text(
            text = "VOCANOTE LEARNER",
            fontSize = 12.sp,
            color = purple,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(28.dp))

        // IDENTITY INFORMATION
        ProfileCard(
            title = "Personal Information"
        ) {

            ProfileInformation(
                label = "Full Name",
                value = nama
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp)
            )

            ProfileInformation(
                label = "Student ID (NIM)",
                value = nim
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp)
            )

            ProfileInformation(
                label = "Major",
                value = jurusan
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // LEARNING PROGRESS
        ProfileCard(
            title = "Learning Progress"
        ) {

            Text(
                text = "Level $currentLevel of 5",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = purple
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = {
                    (completedLevels.coerceIn(0, 5) / 5f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = purple,
                trackColor = Color(0xFFE8DDFC)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$completedLevels of 5 levels completed",
                fontSize = 13.sp,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // RESET PROGRESS
        Button(
            onClick = {
                showResetDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = purple
            )
        ) {

            Text(
                text = "Reset Learning Progress",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // LOGOUT
        OutlinedButton(
            onClick = {
                showLogoutDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFD32F2F)
            )
        ) {

            Text(
                text = "Log Out",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "VOCANOTE V1",
            fontSize = 11.sp,
            color = Color.Gray
        )
    }

    // RESET CONFIRMATION
    if (showResetDialog) {

        AlertDialog(
            onDismissRequest = {
                showResetDialog = false
            },
            title = {
                Text("Reset Learning Progress?")
            },
            text = {
                Text(
                    "All learning levels will return to Level 1. " +
                            "Your personal information and vocabulary will remain."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    }
                ) {

                    Text(
                        text = "Reset",
                        color = purple
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showResetDialog = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }

    // LOGOUT CONFIRMATION
    if (showLogoutDialog) {

        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {
                Text("Log Out?")
            },
            text = {
                Text(
                    "You will return to the identity page. " +
                            "Your profile and learning progress will be reset. " +
                            "You will need to enter your identity again."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {

                    Text(
                        text = "Log Out",
                        color = Color(0xFFD32F2F)
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}


// COMPONENT KARTU PROFILE

@Composable
private fun ProfileCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF292333)
            )

            Spacer(modifier = Modifier.height(16.dp))

            content()
        }
    }
}


// COMPONENT INFORMASI PENGGUNA

@Composable
private fun ProfileInformation(
    label: String,
    value: String
) {

    Column {

        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF292333)
        )
    }
}
