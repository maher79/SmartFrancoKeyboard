package com.smartkeyboard.ime

object FrancoEngine {

    private val lebaneseDictionary = mapOf(
        "kifak" to "كيفك",
        "kifik" to "كيفك",
        "kifkon" to "كيفكن",
        "chou" to "شو",
        "shu" to "شو",
        "leh" to "ليه",
        "lesh" to "ليش",
        "lech" to "ليش",
        "wen" to "وين",
        "wein" to "وين",
        "emta" to "إيمتى",
        "eimta" to "إيمتى",
        "halla2" to "هلأ",
        "halla" to "هلا",
        "marhaba" to "مرحبا",
        "ahla" to "أهلا",
        "ya3tik" to "يعطيك",
        "el3afye" to "العافية",
        "l3afye" to "العافية",
        "yislamou" to "يسلمو",
        "yeslamo" to "يسلمو",
        "merci" to "ميرسي",
        "shukran" to "شكراً",
        "choukran" to "شكراً",
        "3afwan" to "عفواً",
        "tislam" to "تسلم",
        "teslam" to "تسلم",
        "habibi" to "حبيبي",
        "habibti" to "حبيبتي",
        "albi" to "قلبي",
        "2albi" to "قلبي",
        "hayati" to "حياتي",
        "rohi" to "روحي",
        "rouhi" to "روحي",
        "mni7" to "منيح",
        "mnih" to "منيح",
        "mni7a" to "منيحة",
        "mniha" to "منيحة",
        "tamam" to "تمام",
        "mashi" to "ماشي",
        "machi" to "ماشي",
        "yalla" to "يلا",
        "khalas" to "خلص",
        "5alas" to "خلص",
        "akid" to "أكيد",
        "akeed" to "أكيد",
        "tab3an" to "طبعاً",
        "mumkin" to "ممكن",
        "momken" to "ممكن",
        "baddi" to "بدي",
        "baddak" to "بدك",
        "baddik" to "بدك",
        "baddon" to "بدن",
        "3am" to "عم",
        "ra7" to "رح",
        "rah" to "رح",
        "fi" to "في",
        "mafi" to "ما في",
        "mafich" to "ما فيش",
        "bas" to "بس",
        "bass" to "بس",
        "kaman" to "كمان",
        "heik" to "هيك",
        "hek" to "هيك",
        "ktir" to "كتير",
        "kteer" to "كتير",
        "chway" to "شوي",
        "shway" to "شوي",
        "shwaye" to "شوية",
        "bukra" to "بكرا",
        "bokra" to "بكرا",
        "lyom" to "اليوم",
        "lyoum" to "اليوم",
        "mberi7" to "مبارح",
        "mberih" to "مبارح",
        "beirut" to "بيروت",
        "lebnen" to "لبنان",
        "allah" to "الله",
        "nchallah" to "إن شاء الله",
        "nshallah" to "إن شاء الله",
        "inshallah" to "إن شاء الله",
        "machallah" to "ما شاء الله",
        "mashallah" to "ما شاء الله",
        "lhamdella" to "الحمد لله",
        "alhamdullilah" to "الحمد لله"
    )

    private val digraphs = listOf(
        "ch" to "ش",
        "sh" to "ش",
        "kh" to "خ",
        "gh" to "غ",
        "th" to "ث",
        "dh" to "ذ",
        "zh" to "ظ",
        "ou" to "و",
        "oo" to "و",
        "ee" to "ي",
        "ei" to "ي",
        "ai" to "اي"
    )

    private val singleMap = mapOf(
        '2' to "ء",
        '3' to "ع",
        '4' to "ذ",
        '5' to "خ",
        '6' to "ط",
        '7' to "ح",
        '8' to "غ",
        '9' to "ق",
        'a' to "ا",
        'b' to "ب",
        'c' to "س",
        'd' to "د",
        'e' to "ي",
        'f' to "ف",
        'g' to "غ",
        'h' to "ه",
        'i' to "ي",
        'j' to "ج",
        'k' to "ك",
        'l' to "ل",
        'm' to "م",
        'n' to "ن",
        'o' to "و",
        'p' to "ب",
        'q' to "ق",
        'r' to "ر",
        's' to "س",
        't' to "ت",
        'u' to "و",
        'v' to "ف",
        'w' to "و",
        'x' to "كس",
        'y' to "ي",
        'z' to "ز"
    )

    fun francoToArabic(input: String): String {
        val clean = input.trim().lowercase()
        if (clean.isEmpty()) return ""

        lebaneseDictionary[clean]?.let { return it }

        var working = clean
        var prefix = ""
        if (working.length > 3 && (working.startsWith("el") || working.startsWith("al"))) {
            prefix = "ال"
            working = working.substring(2)
            lebaneseDictionary[working]?.let { return prefix + it }
        }

        val result = StringBuilder(prefix)
        var i = 0
        while (i < working.length) {
            val ch = working[i]

            if (i + 1 < working.length && working[i + 1] == ch && ch.isLetter()) {
                i++
                continue
            }

            if (i + 1 < working.length) {
                val pair = working.substring(i, i + 2)
                val mappedPair = digraphs.firstOrNull { it.first == pair }?.second
                if (mappedPair != null) {
                    result.append(mappedPair)
                    i += 2
                    continue
                }
            }

            when {
                i == 0 && (ch == 'a' || ch == 'e' || ch == 'i') -> result.append("أ")
                i == 0 && (ch == 'o' || ch == 'u') -> result.append("أو")
                i == working.lastIndex && ch == 'a' -> result.append("ا")
                i == working.lastIndex && ch == 'e' -> result.append("ة")
                i > 0 && i < working.lastIndex && (ch == 'a' || ch == 'e') -> {
                }
                else -> result.append(singleMap[ch] ?: ch)
            }
            i++
        }
        return result.toString()
    }

    fun getSuggestions(currentWord: String): List<String> {
        val clean = currentWord.trim().lowercase()
        if (clean.isEmpty()) return emptyList()

        val primary = francoToArabic(clean)
        val matches = lebaneseDictionary.filterKeys { it.startsWith(clean) }
            .values
            .distinct()
            .take(3)

        return (listOf(primary) + matches).distinct().take(3)
    }
}
