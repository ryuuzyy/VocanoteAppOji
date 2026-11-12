
    package com.example.vocanoteappoji

    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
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
    fun QuizScreen(
        level: Int,
        questions: List<VocabularyEntity>,
        allVocabulary: List<VocabularyEntity>,
        onBack: () -> Unit,
        onFinish: (Int) -> Unit
    ) {

        val purple = Color(0xFF7946D8)
        val background = Color(0xFFF8F5FF)

        var currentQuestionIndex by rememberSaveable(level) {
            mutableStateOf(0)
        }

        var correctAnswers by rememberSaveable(level) {
            mutableStateOf(0)
        }

        var selectedAnswer by rememberSaveable(
            level,
            currentQuestionIndex
        ) {
            mutableStateOf<String?>(null)
        }

        val question = questions.getOrNull(currentQuestionIndex)

        val answerOptions = remember(question?.id, allVocabulary) {

            if (question == null) {
                emptyList()
            } else {

                val wrongAnswers = allVocabulary
                    .map { it.meaning }
                    .filter {
                        it.isNotBlank() &&
                                it != question.meaning
                    }
                    .distinct()
                    .shuffled()
                    .take(3)

                (wrongAnswers + question.meaning).shuffled()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            TextButton(
                onClick = onBack
            ) {
                Text(
                    text = "← Back to Home",
                    color = purple,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "VOCANOTE",
                color = purple,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Level $level Quiz",
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF292333)
            )

            Text(
                text = "Test your vocabulary knowledge!",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(25.dp))

            if (questions.size != 5) {

                Text(
                    text = "Quiz membutuhkan tepat 5 kosakata. " +
                            "Silakan periksa data level terlebih dahulu.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )

            } else if (question != null) {

                Text(
                    text = "Question ${currentQuestionIndex + 1} of 5",
                    fontWeight = FontWeight.SemiBold,
                    color = purple,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = (currentQuestionIndex + 1) / 5f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = purple,
                    trackColor = Color(0xFFE3D9F5)
                )

                Spacer(modifier = Modifier.height(30.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(25.dp)
                    ) {

                        Text(
                            text = "What is the meaning of:",
                            fontSize = 15.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = question.word,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = purple
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Choose the correct meaning.",
                            fontSize = 14.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    text = "Select your answer",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF292333)
                )

                Spacer(modifier = Modifier.height(12.dp))

                answerOptions.forEachIndexed { index, option ->

                    val isSelected = selectedAnswer == option

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clickable(
                                enabled = selectedAnswer == null
                            ) {
                                selectedAnswer = option
                            },
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                purple
                            } else {
                                Color.White
                            }
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(17.dp),
                            horizontalArrangement = Arrangement.Start
                        ) {

                            Text(
                                text = "${'A' + index}. ",
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) {
                                    Color.White
                                } else {
                                    purple
                                }
                            )

                            Text(
                                text = option,
                                color = if (isSelected) {
                                    Color.White
                                } else {
                                    Color(0xFF292333)
                                },
                                fontSize = 15.sp
                            )
                        }
                    }
                }

                if (selectedAnswer != null) {

                    Spacer(modifier = Modifier.height(15.dp))

                    val isCorrect = selectedAnswer == question.meaning

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCorrect) {
                                Color(0xFFE5F6E9)
                            } else {
                                Color(0xFFFFE9E9)
                            }
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = if (isCorrect) {
                                    "Correct! Excellent!"
                                } else {
                                    "Not quite! Keep learning."
                                },
                                fontWeight = FontWeight.Bold,
                                color = if (isCorrect) {
                                    Color(0xFF238443)
                                } else {
                                    Color(0xFFC62828)
                                }
                            )

                            if (!isCorrect) {

                                Text(
                                    text = "Correct answer: ${question.meaning}",
                                    color = Color(0xFF292333),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(25.dp))

                Button(
                    onClick = {

                        val finalScore = correctAnswers +
                                if (selectedAnswer == question.meaning) {
                                    1
                                } else {
                                    0
                                }

                        if (currentQuestionIndex < 4) {

                            if (selectedAnswer == question.meaning) {
                                correctAnswers++
                            }

                            currentQuestionIndex++

                        } else {

                            onFinish(finalScore)
                        }
                    },
                    enabled = selectedAnswer != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = purple
                    )
                ) {

                    Text(
                        text = if (currentQuestionIndex == 4) {
                            "Finish Quiz"
                        } else {
                            "Next Question →"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Minimum score to pass: 4 / 5",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }
    }
