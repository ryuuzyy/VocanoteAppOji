
package com.example.vocanoteappoji

object VocabularyData {

    val defaultVocabulary = listOf(

        // LEVEL 1: BASIC WORDS
        VocabularyEntity(
            word = "Book",
            meaning = "Buku",
            example = "I read a book every night.",
            category = "Basic Words",
            level = 1,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Clock",
            meaning = "Jam",
            example = "The clock is on the wall.",
            category = "Basic Words",
            level = 1,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Chair",
            meaning = "Kursi",
            example = "Please sit on this chair.",
            category = "Basic Words",
            level = 1,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Table",
            meaning = "Meja",
            example = "The keys are on the table.",
            category = "Basic Words",
            level = 1,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Pencil",
            meaning = "Pensil",
            example = "I write with a pencil.",
            category = "Basic Words",
            level = 1,
            isDefault = true
        ),


        // LEVEL 2: DAILY ACTIVITIES
        VocabularyEntity(
            word = "Wake up",
            meaning = "Bangun tidur",
            example = "I wake up at six.",
            category = "Daily Activities",
            level = 2,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Eat",
            meaning = "Makan",
            example = "We eat breakfast together.",
            category = "Daily Activities",
            level = 2,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Study",
            meaning = "Belajar",
            example = "I study English every day.",
            category = "Daily Activities",
            level = 2,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Work",
            meaning = "Bekerja",
            example = "My father works in an office.",
            category = "Daily Activities",
            level = 2,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Sleep",
            meaning = "Tidur",
            example = "I sleep at ten.",
            category = "Daily Activities",
            level = 2,
            isDefault = true
        ),


        // LEVEL 3: FOOD & DRINKS
        VocabularyEntity(
            word = "Bread",
            meaning = "Roti",
            example = "I eat bread for breakfast.",
            category = "Food & Drinks",
            level = 3,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Water",
            meaning = "Air",
            example = "Please drink enough water.",
            category = "Food & Drinks",
            level = 3,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Apple",
            meaning = "Apel",
            example = "She eats an apple.",
            category = "Food & Drinks",
            level = 3,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Rice",
            meaning = "Nasi",
            example = "We eat rice every day.",
            category = "Food & Drinks",
            level = 3,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Milk",
            meaning = "Susu",
            example = "He drinks a glass of milk.",
            category = "Food & Drinks",
            level = 3,
            isDefault = true
        ),


        // LEVEL 4: EDUCATION
        VocabularyEntity(
            word = "Teacher",
            meaning = "Guru / Dosen",
            example = "The teacher explains the lesson.",
            category = "Education",
            level = 4,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Student",
            meaning = "Siswa / Mahasiswa",
            example = "She is a university student.",
            category = "Education",
            level = 4,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Classroom",
            meaning = "Ruang kelas",
            example = "The students are in the classroom.",
            category = "Education",
            level = 4,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Lesson",
            meaning = "Pelajaran",
            example = "Today's lesson is interesting.",
            category = "Education",
            level = 4,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Assignment",
            meaning = "Tugas",
            example = "I have an English assignment.",
            category = "Education",
            level = 4,
            isDefault = true
        ),


        // LEVEL 5: EVERYDAY EXPRESSIONS
        VocabularyEntity(
            word = "Good morning",
            meaning = "Selamat pagi",
            example = "Good morning, everyone!",
            category = "Everyday Expressions",
            level = 5,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Thank you",
            meaning = "Terima kasih",
            example = "Thank you for your help.",
            category = "Everyday Expressions",
            level = 5,
            isDefault = true
        ),

        VocabularyEntity(
            word = "Excuse me",
            meaning = "Permisi",
            example = "Excuse me, where is the library?",
            category = "Everyday Expressions",
            level = 5,
            isDefault = true
        ),

        VocabularyEntity(
            word = "How are you?",
            meaning = "Apa kabar?",
            example = "Hello, how are you?",
            category = "Everyday Expressions",
            level = 5,
            isDefault = true
        ),

        VocabularyEntity(
            word = "See you later",
            meaning = "Sampai jumpa",
            example = "See you later at school.",
            category = "Everyday Expressions",
            level = 5,
            isDefault = true

        )

    )
    // Memasukkan kosakata bawaan jika database masih kosong
    suspend fun insertDefaultVocabularyIfNeeded(dao: VocabularyDao) {

        val totalVocabulary = dao.getVocabularyCount()

        if (totalVocabulary == 0) {
            dao.insertAllVocabulary(defaultVocabulary)
        }
    }
}
