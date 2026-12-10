package com.smartkeyboard.ime

object FrancoEngine {

    private val arabicToFrancoDict = mapOf(
        "كيفك" to "kifak",
        "كيفكن" to "kifkon",
        "شو" to "chou",
        "ليه" to "leh",
        "ليش" to "lesh",
        "وين" to "wen",
        "إيمتى" to "emta",
        "ايمتى" to "emta",
        "هلأ" to "halla2",
        "هلا" to "halla",
        "مرحبا" to "marhaba",
        "أهلا" to "ahla",
        "اهلا" to "ahla",
        "يعطيك" to "ya3tik",
        "العافية" to "el 3afye",
        "يسلمو" to "yislamou",
        "ميرسي" to "merci",
        "شكراً" to "shukran",
        "شكرا" to "shukran",
        "عفواً" to "3afwan",
        "عفوا" to "3afwan",
        "تسلم" to "tislam",
        "حبيبي" to "habibi",
        "حبيبتي" to "habibti",
        "قلبي" to "albi",
        "حياتي" to "hayati",
        "روحي" to "rohi",
        "منيح" to "mni7",
        "منيحة" to "mni7a",
        "تمام" to "tamam",
        "ماشي" to "mashi",
        "يلا" to "yalla",
        "خلص" to "khalas",
        "أكيد" to "akid",
        "اكيد" to "akid",
        "طبعاً" to "tab3an",
        "طبعا" to "tab3an",
        "ممكن" to "mumkin",
        "بدي" to "baddi",
        "بدك" to "baddak",
        "بدن" to "baddon",
        "عم" to "3am",
        "رح" to "ra7",
        "في" to "fi",
        "ما في" to "ma fi",
        "مافي" to "mafi",
        "بس" to "bas",
        "كمان" to "kaman",
        "هيك" to "heik",
        "كتير" to "ktir",
        "شوي" to "chway",
        "شوية" to "shwaye",
        "بكرا" to "bukra",
        "اليوم" to "lyom",
        "مبارح" to "mberi7",
        "بيروت" to "beirut",
        "لبنان" to "lebnen",
        "الله" to "allah",
        "إن شاء الله" to "nchallah",
        "ان شاء الله" to "nchallah",
        "ما شاء الله" to "machallah",
        "الحمد لله" to "lhamdella"
    )

    private val charToFranco = mapOf(
        'ا' to "a",
        'أ' to "a",
        'إ' to "i",
        'آ' to "aa",
        'ب' to "b",
        'ت' to "t",
        'ث' to "th",
        'ج' to "j",
        'ح' to "7",
        'خ' to "5",
        'د' to "d",
        'ذ' to "dh",
        'ر' to "r",
        'ز' to "z",
        'س' to "s",
        'ش' to "ch",
        'ص' to "s",
        'ض' to "d",
        'ط' to "6",
        'ظ' to "zh",
        'ع' to "3",
        'غ' to "8",
        'ف' to "f",
        'ق' to "9",
        'ك' to "k",
        'ل' to "l",
        'م' to "m",
        'ن' to "n",
        'ه' to "h",
        'ة' to "e",
        'و' to "ou",
        'ؤ' to "o",
        'ي' to "i",
        'ى' to "a",
        'ئ' to "e",
        'ء' to "2"
    )

    fun arabicToFranco(input: String): String {
        val clean = input.trim()
        if (clean.isEmpty()) return ""

        arabicToFrancoDict[clean]?.let { return it }

        val withoutMarks = clean.replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
        arabicToFrancoDict[withoutMarks]?.let { return it }

        val sb = StringBuilder()
        for (ch in withoutMarks) {
            sb.append(charToFranco[ch] ?: ch.toString())
        }
        return sb.toString()
    }

    fun getFrancoSuggestions(currentArabicWord: String): List<String> {
        val clean = currentArabicWord.trim()
        if (clean.isEmpty()) return emptyList()

        val primary = arabicToFranco(clean)
        val matches = arabicToFrancoDict.filterKeys { it.startsWith(clean) }
            .values
            .distinct()
            .take(3)

        return (listOf(primary) + matches).distinct().take(3)
    }
}
