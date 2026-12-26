package com.example.vocanoteappoji

private data class Category(val name: String, val keywords: String = "")

// Urutan = nomor di database. Kategori baru tambahkan di PALING BAWAH.
private val categoryList = listOf(
    Category("Basic Words", "book,clock,chair,table,pencil,pen,bag"),
    Category("Daily Activities", "wake,sleep,eat,study,wash,cook,read,write"),
    Category("Food & Drinks", "food,drink,bread,water,apple,rice,milk,meat,fruit,breakfast,lunch,dinner,coffee,tea"),
    Category("Education", "school,teacher,student,class,classroom,lesson,assignment,exam,university,homework"),
    Category("Everyday Expressions", "hello,thank,sorry,please,excuse,goodbye,morning"),
    Category("Family & Friends", "family,father,mother,brother,sister,friend,uncle,aunt,child,parent,cousin"),
    Category("House & Appliances", "house,home,room,kitchen,bed,door,window,lamp,fridge,bathroom,garden"),
    Category("Clothes", "clothes,shirt,shoe,shoes,hat,jacket,dress,jeans,wear"),
    Category("Colors", "color,colour,red,blue,green,black,white,yellow,purple,orange"),
    Category("Health & Body", "health,doctor,hospital,medicine,head,hand,eye,sick,pain,body,nurse"),
    Category("Technology & Communication", "computer,phone,internet,email,laptop,website,message,screen,password"),
    Category("Entertainment & Hobbies", "music,film,movie,game,song,hobby,guitar,dance,photo,draw"),
    Category("Sport", "sport,football,ball,swim,run,team,match,badminton,gym"),
    Category("Places & Services", "city,street,bank,library,park,hospital,station,office,museum,village"),
    Category("Travel & Transport", "travel,bus,train,car,airport,ticket,road,plane,hotel,trip"),
    Category("Shopping & Money", "buy,shop,money,price,cheap,expensive,pay,market,sell"),
    Category("Work & Jobs", "work,job,boss,company,manager,farmer,engineer,meeting"),
    Category("Nature & Weather", "rain,sun,tree,river,mountain,sea,weather,hot,cold,animal,flower"),
    Category("Time & Numbers", "time,day,week,month,year,hour,today,tomorrow,number"),
    Category("Feelings & Adjectives", "happy,sad,angry,afraid,tired,good,bad,big,small,beautiful"),
    Category("Others")
)

val categoryNames: List<String> = categoryList.map { it.name }

const val PASS_SCORE = 4

fun categoryName(number: Int): String =
    categoryNames.getOrElse(number - 1) { "Category $number" }

fun suggestCategory(word: String, example: String): Int {
    val target = word.trim().lowercase()
    val sentence = example.lowercase().split(Regex("[^a-z]+")).toSet()
    val scores = categoryList.map { category ->
        val keys = category.keywords.split(",").filter { it.isNotEmpty() }
        (if (target in keys) 3 else 0) + keys.count { it in sentence }
    }
    val best = scores.maxOrNull() ?: 0
    return if (best == 0) categoryNames.indexOf("Others") + 1 else scores.indexOf(best) + 1
}