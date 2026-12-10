package com.smartkeyboard.ime

object FrancoEngine {

    private val arabicToFrancoDict = mapOf(
        // تحيات ومجاملات وعبارات من الدليل والمحادثات اليومية
        "كيفك" to "kifak",
        "كيفك؟" to "kifak?",
        "كيفكن" to "kifkon",
        "شو أخبارك" to "chou a5barak",
        "شو اخبارك" to "chou a5barak",
        "شو أخبارك اليوم؟" to "chou a5barak l yom?",
        "شو اخبارك اليوم؟" to "chou a5barak l yom?",
        "شو أخبارك اليوم" to "chou a5barak l yom",
        "شو اخبارك اليوم" to "chou a5barak l yom",
        "عن جد ما معي خبر بهالموضوع" to "3anjad ma ma3e 5abar b hal mawdou3",
        "عنجد ما معي خبر بهالموضوع" to "3anjad ma ma3e 5abar b hal mawdou3",
        "يلاّ بعدين منحكي، على راسي" to "yalla ba3den mne7ke, 3a rasi",
        "يلا بعدين منحكي، على راسي" to "yalla ba3den mne7ke, 3a rasi",
        "هيدا الشي كتير حلو ومرتّب" to "hayda l chi ktir 7elow w mrattab",
        "هيدا الشي كتير حلو ومرتب" to "hayda l chi ktir 7elow w mrattab",
        "ما تؤاخذني، هلّق وصلت عالبيت" to "ma twa5ezne, halla2 wsolt 3al bet",
        "ما تواخذني، هلأ وصلت عالبيت" to "ma twa5ezne, halla2 wsolt 3al bet",
        "ما تؤاخذني" to "ma twa5ezne",
        "ما تواخذني" to "ma twa5ezne",
        "مرحبا" to "marhaba",
        "أهلا" to "ahla",
        "اهلا" to "ahla",
        "أهلا وسهلا" to "ahla w sahla",
        "اهلا وسهلا" to "ahla w sahla",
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
        "الحمد لله" to "lhamdella",
        "إن شاء الله" to "nshallah",
        "ان شاء الله" to "nshallah",
        "ما شاء الله" to "machallah",
        "الله" to "allah",

        // كلمات لبنانية أساسية وأمثلة الدليل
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
        "هلّق" to "halla2",
        "هلا" to "halla",
        "بدي" to "badde",
        "بدّي" to "badde",
        "بدك" to "baddak",
        "بدن" to "baddon",
        "بدو" to "baddo",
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
        "خلّص" to "khallas",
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
        "قلبي" to "2alb",
        "حياتي" to "hayati",
        "روحي" to "ro7i",
        "خيي" to "5ayye",
        "أخي" to "akhi",
        "أختي" to "ukhti",
        "أمي" to "emmi",
        "أبي" to "bayyi",
        "بيي" to "bayyi",
        "بيروت" to "beirut",
        "لبنان" to "lebnen",
        "مدرسة" to "madrase",
        "كبيرة" to "kbire",
        "مجنون" to "majnoun",
        "شوف" to "chouf",
        "حلو" to "7elo",
        "حلوة" to "7elwe",
        "حب" to "7ob",
        "درس" to "dars",
        "ضروري" to "darouri",
        "ذكي" to "zake",
        "طابط" to "zabet",
        "روح" to "ro7",
        "رواق" to "rawa2",
        "ساعة" to "se3a",
        "صبح" to "sobo7",
        "شباب" to "shabeb",
        "عاقل" to "3a2el",
        "غالي" to "8ale",
        "غيّر" to "ghayyar",
        "فهم" to "fhem",
        "قال" to "2al",
        "كل" to "kell",
        "لأ" to "la2",
        "ليلة" to "layle",
        "نهار" to "nahar",
        "علّم" to "3allam"
    )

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
        'ط' to "t",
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

        arabicToFrancoDict[clean]?.let { return it }

        val withoutMarks = clean.replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
        arabicToFrancoDict[withoutMarks]?.let { return it }

        var working = withoutMarks
        var prefix = ""
        if (working.length > 3 && working.startsWith("ال")) {
            prefix = "el "
            working = working.removePrefix("ال")
            arabicToFrancoDict[working]?.let { return prefix + it }
        }

        // إمالة التاء المربوطة في نهاية الكلمة إلى e حسب القاعدة اللبنانية
        val endsWithTaMarbuta = working.endsWith("ة")
        if (endsWithTaMarbuta) {
            working = working.dropLast(1)
        }

        val sb = StringBuilder(prefix)
        for (i in working.indices) {
            val ch = working[i]
            val mapped = charToFranco[ch] ?: ch.toString()
            if (i > 0 && working[i - 1] == ch) {
                if (mapped in listOf("a", "i", "ou")) continue
                sb.append(mapped)
            } else {
                sb.append(mapped)
            }
        }
        if (endsWithTaMarbuta) {
            sb.append("e")
        }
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
