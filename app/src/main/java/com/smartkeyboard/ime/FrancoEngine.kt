package com.smartkeyboard.ime

object FrancoEngine {

    private val arabicToFrancoDict = mapOf(
        // تحيات ومجاملات
        "مرحبا" to "marhaba",
        "أهلا" to "ahla",
        "اهلا" to "ahla",
        "أهلا وسهلا" to "ahla w sahla",
        "اهلا وسهلا" to "ahla w sahla",
        "كيفك" to "kifak",
        "كيفكن" to "kifkon",
        "كيفكون" to "kifkon",
        "شو أخبارك" to "chou akhbarak",
        "شو اخبارك" to "chou akhbarak",
        "يعطيك العافية" to "ya3tik el 3afye",
        "يعطيك" to "ya3tik",
        "العافية" to "el 3afye",
        "يسلمو" to "yislamou",
        "يسلموا" to "yislamou",
        "ميرسي" to "merci",
        "شكراً" to "shukran",
        "شكرا" to "shukran",
        "عفواً" to "3afwan",
        "عفوا" to "3afwan",
        "تسلم" to "tislam",
        "تسلمي" to "tislami",
        "الله يسلمك" to "allah yisallmak",
        "الحمد لله" to "lhamdella",
        "إن شاء الله" to "nchallah",
        "ان شاء الله" to "nchallah",
        "ما شاء الله" to "machallah",
        "الله" to "allah",

        // أدوات سؤال وكلمات لبنانية أساسية
        "شو" to "chou",
        "ليش" to "lesh",
        "ليه" to "leh",
        "وين" to "wen",
        "إيمتى" to "emta",
        "ايمتى" to "emta",
        "كيف" to "kif",
        "مين" to "min",
        "قديش" to "2addesh",
        "أديش" to "2addesh",
        "اديش" to "2addesh",
        "هلأ" to "halla2",
        "هلا" to "halla",
        "بدي" to "baddi",
        "بدك" to "baddak",
        "بدن" to "baddon",
        "بدو" to "baddo",
        "عم" to "3am",
        "رح" to "ra7",
        "في" to "fi",
        "ما في" to "ma fi",
        "مافي" to "mafi",
        "ما فيش" to "ma fich",
        "مافيش" to "mafich",
        "بس" to "bas",
        "كمان" to "kaman",
        "هيك" to "heik",
        "كتير" to "ktir",
        "شوي" to "chway",
        "شوية" to "shwaye",
        "بكرا" to "bukra",
        "بكرة" to "bukra",
        "اليوم" to "lyom",
        "مبارح" to "mberi7",
        "منيح" to "mni7",
        "منيحة" to "mni7a",
        "مزبوط" to "mazbout",
        "تمام" to "tamam",
        "ماشي" to "mashi",
        "يلا" to "yalla",
        "خلص" to "khalas",
        "أكيد" to "akid",
        "اكيد" to "akid",
        "طبعاً" to "tab3an",
        "طبعا" to "tab3an",
        "ممكن" to "mumkin",
        "عنجد" to "3anjad",
        "عن جد" to "3an jad",
        "صحيح" to "sahih",
        "غلط" to "ghalat",
        "بلا" to "bala",
        "مع" to "ma3",
        "معي" to "ma3i",
        "معك" to "ma3ak",
        "معو" to "ma3o",
        "معها" to "ma3a",
        "معن" to "ma3on",
        "عندي" to "3andi",
        "عندك" to "3andak",
        "عندو" to "3ando",
        "عندها" to "3anda",
        "عندنا" to "3anna",
        "عندن" to "3andon",
        "حبيبي" to "habibi",
        "حبيبتي" to "habibti",
        "قلبي" to "albi",
        "حياتي" to "hayati",
        "روحي" to "rohi",
        "خيي" to "khayye",
        "أخي" to "akhi",
        "أختي" to "ukhti",
        "أمي" to "emmi",
        "أبي" to "bayyi",
        "بيي" to "bayyi",
        "بيروت" to "beirut",
        "لبنان" to "lebnen",
        "الروشة" to "el rawche",
        "الحمرا" to "el hamra",
        "الأشرفية" to "el achrafieh",
        "الجونية" to "jounieh",
        "طرابلس" to "trablous",
        "صيدا" to "sayda",
        "صور" to "sour",
        "بعلبك" to "baalbek",
        "زحلة" to "zahle"
    )

    // خريطة تحويل الحروف العربية إلى فرانكو لبناني أدق
    private val charToFranco = mapOf(
        'ا' to "a",
        'أ' to "a",
        'إ' to "i",
        'آ' to "a",
        'ب' to "b",
        'ت' to "t",
        'ث' to "s",
        'ج' to "j",
        'ح' to "7",
        'خ' to "5",
        'د' to "d",
        'ذ' to "z",
        'ر' to "r",
        'ز' to "z",
        'س' to "s",
        'ش' to "ch",
        'ص' to "s",
        'ض' to "d",
        'ط' to "6",
        'ظ' to "z",
        'ع' to "3",
        'غ' to "8",
        'ف' to "f",
        'ق' to "2",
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

        val withoutMarks = clean.replace(Regex("[\\u064B-\\u065F\\u0670]"), "")

        // 1. بحث مباشر في القاموس
        arabicToFrancoDict[clean]?.let { return it }
        arabicToFrancoDict[withoutMarks]?.let { return it }

        // 2. معالجة "ال" التعريف
        var working = withoutMarks
        var prefix = ""
        if (working.length > 3 && working.startsWith("ال")) {
            prefix = "el "
            working = working.removePrefix("ال")
            arabicToFrancoDict[working]?.let { return prefix + it }
        }

        // 3. تحسين النهايات اللبنانية الشائعة عندما لا تكون الكلمة في القاموس
        var suffix = ""
        when {
            working.length > 3 && working.endsWith("كن") -> {
                suffix = "kon"
                working = working.dropLast(2)
            }
            working.length > 2 && working.endsWith("ني") -> {
                suffix = "ni"
                working = working.dropLast(2)
            }
            working.length > 2 && working.endsWith("تي") -> {
                suffix = "ti"
                working = working.dropLast(2)
            }
            working.length > 2 && working.endsWith("تك") -> {
                suffix = "tak"
                working = working.dropLast(2)
            }
            working.length > 2 && working.endsWith("تو") -> {
                suffix = "to"
                working = working.dropLast(2)
            }
            working.length > 2 && working.endsWith("تن") -> {
                suffix = "ton"
                working = working.dropLast(2)
            }
            working.length > 2 && working.endsWith("نا") -> {
                suffix = "na"
                working = working.dropLast(2)
            }
            working.length > 2 && working.endsWith("ها") -> {
                suffix = "ha"
                working = working.dropLast(2)
            }
            working.length > 2 && working.endsWith("ية") -> {
                suffix = "iye"
                working = working.dropLast(2)
            }
        }

        arabicToFrancoDict[working]?.let { return prefix + it + suffix }

        val sb = StringBuilder(prefix)
        for (i in working.indices) {
            val ch = working[i]
            // تجنب تكرار الحرف الصوتي المتتالي بشكل مزعج
            val mapped = charToFranco[ch] ?: ch.toString()
            if (i > 0 && working[i - 1] == ch && mapped in listOf("a", "i", "ou")) {
                continue
            }
            sb.append(mapped)
        }
        sb.append(suffix)
        return sb.toString()
    }

    fun getFrancoSuggestions(currentArabicWord: String): List<String> {
        val clean = currentArabicWord.trim().replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
        if (clean.isEmpty()) return emptyList()

        val primary = arabicToFranco(clean)
        val matches = arabicToFrancoDict.filterKeys { it.startsWith(clean) }
            .values
            .distinct()
            .take(3)

        return (listOf(primary) + matches).distinct().take(3)
    }
}
