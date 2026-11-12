
package com.example.vocanoteappoji

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun VocabularyScreen(
    vocabulary: List<VocabularyEntity>,
    onBack: () -> Unit,
    onAddVocabulary: (VocabularyEntity) -> Unit,
    onUpdateVocabulary: (VocabularyEntity) -> Unit,
    onDeleteVocabulary: (VocabularyEntity) -> Unit
) {

    val purple = Color(0xFF7946D8)
    val background = Color(0xFFF8F5FF)

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedLevel by rememberSaveable {
        mutableStateOf(0)
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var editingVocabulary by remember {
        mutableStateOf<VocabularyEntity?>(null)
    }

    var deletingVocabulary by remember {
        mutableStateOf<VocabularyEntity?>(null)
    }

    val filteredVocabulary = vocabulary
        .filter { item ->

            val matchesLevel =
                selectedLevel == 0 ||
                        item.level == selectedLevel

            val matchesSearch =
                item.word.contains(
                    searchQuery,
                    ignoreCase = true
                ) ||
                        item.meaning.contains(
                            searchQuery,
                            ignoreCase = true
                        ) ||
                        item.example.contains(
                            searchQuery,
                            ignoreCase = true
                        )

            matchesLevel && matchesSearch
        }
        .sortedWith(
            compareBy<VocabularyEntity> { it.level }
                .thenBy { it.word.lowercase() }
        )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // HEADER
        TextButton(
            onClick = onBack
        ) {
            Text(
                text = "← Back to Home",
                color = purple
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "My Vocabulary",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF292333)
        )

        Text(
            text = "Manage and improve your vocabulary.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(22.dp))

        // TOTAL KOSAKATA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = purple
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Total Vocabulary",
                    color = Color.White,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "${vocabulary.size} Words",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // TOMBOL TAMBAH
        Button(
            onClick = {
                showAddDialog = true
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
                text = "+ Add New Vocabulary",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SEARCH
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text("Search vocabulary...")
            },
            shape = RoundedCornerShape(15.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // FILTER LEVEL
        Text(
            text = "Learning Level",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF292333)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.horizontalScroll(
                rememberScrollState()
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            FilterChip(
                selected = selectedLevel == 0,
                onClick = {
                    selectedLevel = 0
                },
                label = {
                    Text("All")
                }
            )

            (1..5).forEach { level ->

                FilterChip(
                    selected = selectedLevel == level,
                    onClick = {
                        selectedLevel = level
                    },
                    label = {
                        Text("Level $level")
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // DAFTAR KOSAKATA
        Text(
            text = "Vocabulary List",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF292333)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredVocabulary.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {

                Text(
                    text = "No vocabulary found.",
                    modifier = Modifier.padding(20.dp),
                    color = Color.Gray
                )
            }

        } else {

            filteredVocabulary.forEach { item ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = "Level ${item.level} • ${item.category}",
                            fontSize = 12.sp,
                            color = purple,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = item.word,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF292333)
                        )

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        Text(
                            text = item.meaning,
                            fontSize = 16.sp,
                            color = purple,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = "Example:",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        Text(
                            text = item.example,
                            fontSize = 14.sp,
                            color = Color.DarkGray
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(
                            text = if (item.isDefault) {
                                "Built-in Vocabulary"
                            } else {
                                "My Vocabulary"
                            },
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        // KOSAKATA TAMBAHAN BISA DIEDIT
                        if (!item.isDefault) {

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(10.dp)
                            ) {

                                TextButton(
                                    onClick = {
                                        editingVocabulary = item
                                    }
                                ) {

                                    Text(
                                        text = "Edit",
                                        color = purple
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        deletingVocabulary = item
                                    }
                                ) {

                                    Text(
                                        text = "Delete",
                                        color = Color(0xFFD32F2F)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // DIALOG TAMBAH
    if (showAddDialog) {

        VocabularyFormDialog(
            initialVocabulary = null,
            onDismiss = {
                showAddDialog = false
            },
            onSave = { newVocabulary ->

                onAddVocabulary(newVocabulary)
                showAddDialog = false
            }
        )
    }

    // DIALOG EDIT
    editingVocabulary?.let { item ->

        VocabularyFormDialog(
            initialVocabulary = item,
            onDismiss = {
                editingVocabulary = null
            },
            onSave = { updatedVocabulary ->

                onUpdateVocabulary(updatedVocabulary)
                editingVocabulary = null
            }
        )
    }

    // KONFIRMASI DELETE
    deletingVocabulary?.let { item ->

        AlertDialog(
            onDismissRequest = {
                deletingVocabulary = null
            },
            title = {
                Text("Delete Vocabulary?")
            },
            text = {
                Text(
                    "Are you sure you want to delete " +
                            "\"${item.word}\"?"
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        onDeleteVocabulary(item)
                        deletingVocabulary = null
                    }
                ) {

                    Text(
                        text = "Delete",
                        color = Color(0xFFD32F2F)
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        deletingVocabulary = null
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}


// FORM TAMBAH DAN EDIT KOSAKATA

@Composable
private fun VocabularyFormDialog(
    initialVocabulary: VocabularyEntity?,
    onDismiss: () -> Unit,
    onSave: (VocabularyEntity) -> Unit
) {

    val purple = Color(0xFF7946D8)

    var word by rememberSaveable(initialVocabulary?.id) {
        mutableStateOf(initialVocabulary?.word ?: "")
    }

    var meaning by rememberSaveable(initialVocabulary?.id) {
        mutableStateOf(initialVocabulary?.meaning ?: "")
    }

    var example by rememberSaveable(initialVocabulary?.id) {
        mutableStateOf(initialVocabulary?.example ?: "")
    }

    var level by rememberSaveable(initialVocabulary?.id) {
        mutableStateOf(initialVocabulary?.level ?: 1)
    }

    var errorMessage by rememberSaveable(initialVocabulary?.id) {
        mutableStateOf("")
    }

    val categories = listOf(
        "Basic Words",
        "Daily Activities",
        "Food & Drinks",
        "Education",
        "Everyday Expressions"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialVocabulary == null) {
                    "Add Vocabulary"
                } else {
                    "Edit Vocabulary"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                OutlinedTextField(
                    value = word,
                    onValueChange = {
                        word = it
                    },
                    label = {
                        Text("English Word")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = meaning,
                    onValueChange = {
                        meaning = it
                    },
                    label = {
                        Text("Indonesian Meaning")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = example,
                    onValueChange = {
                        example = it
                    },
                    label = {
                        Text("Example Sentence")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3
                )

                Text(
                    text = "Select Level",
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {

                    (1..5).forEach { number ->

                        FilterChip(
                            selected = level == number,
                            onClick = {
                                level = number
                            },
                            label = {
                                Text("$number")
                            }
                        )
                    }
                }

                Text(
                    text = "Category: ${categories[level - 1]}",
                    fontSize = 13.sp,
                    color = purple
                )

                if (errorMessage.isNotEmpty()) {

                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }
            }
        },
        confirmButton = {

            Button(
                onClick = {

                    if (
                        word.isBlank() ||
                        meaning.isBlank() ||
                        example.isBlank()
                    ) {

                        errorMessage =
                            "All fields must be completed."

                    } else {

                        onSave(
                            VocabularyEntity(
                                id = initialVocabulary?.id ?: 0,
                                word = word.trim(),
                                meaning = meaning.trim(),
                                example = example.trim(),
                                category = categories[level - 1],
                                level = level,
                                isDefault =
                                    initialVocabulary?.isDefault ?: false
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = purple
                )
            ) {

                Text("Save")
            }
        },
        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text("Cancel")
            }
        }
    )
}
