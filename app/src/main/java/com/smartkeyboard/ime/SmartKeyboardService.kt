package com.smartkeyboard.ime

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class SmartKeyboardService : InputMethodService() {

    enum class Mode { FRANCO, ARABIC, ENGLISH, SYMBOLS, EMOJI }

    private var currentMode = Mode.FRANCO
    private var isShifted = false
    private val composingWord = StringBuilder()

    private lateinit var rootLayout: LinearLayout
    private lateinit var suggestionBar: LinearLayout
    private lateinit var keysContainer: LinearLayout

    private val repeatHandler = Handler(Looper.getMainLooper())
    private var isDeleting = false
    private var isReceiverRegistered = false

    // خيارات الكبس المطوّل على الحروف العربية (مثل Gboard)
    private val longPressVariants = mapOf(
        "ى" to listOf("ئ", "ء", "ي", "ى"),
        "ي" to listOf("ئ", "ى", "ي"),
        "ا" to listOf("أ", "إ", "آ", "ا"),
        "ه" to listOf("ة", "ه"),
        "و" to listOf("ؤ", "و"),
        "ك" to listOf("ك"),
        "ت" to listOf("ة", "ت")
    )

    // قائمة إيموجي شائعة ومرتبة
    private val emojis = listOf(
        "😂", "❤️", "😍", "🙏", "👍", "🔥", "😊", "😭", "🥰", "😘",
        "😎", "🤔", "👏", "🙌", "💯", "✨", "💔", "😢", "😡", "🤩",
        "🌹", "🇱🇧", "☕", "🚗", "🎶", "📱", "👌", "🤝", "🎉", "😴",
        "🙄", "😅", "🤗", "💪", "🫡", "🫶"
    )

    private val deleteRunnable = object : Runnable {
        override fun run() {
            if (isDeleting) {
                handleBackspace()
                repeatHandler.postDelayed(this, 55)
            }
        }
    }

    private val flushVoiceRunnable = Runnable {
        flushPendingVoiceText()
    }

    private val voiceResultReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == VoiceInputActivity.ACTION_VOICE_RESULT) {
                repeatHandler.postDelayed(flushVoiceRunnable, 150)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerVoiceReceiver()
    }

    override fun onDestroy() {
        repeatHandler.removeCallbacks(flushVoiceRunnable)
        repeatHandler.removeCallbacks(deleteRunnable)
        unregisterVoiceReceiver()
        super.onDestroy()
    }

    private fun registerVoiceReceiver() {
        if (isReceiverRegistered) return
        val filter = IntentFilter(VoiceInputActivity.ACTION_VOICE_RESULT)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(voiceResultReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(voiceResultReceiver, filter)
        }
        isReceiverRegistered = true
    }

    private fun unregisterVoiceReceiver() {
        if (!isReceiverRegistered) return
        try {
            unregisterReceiver(voiceResultReceiver)
        } catch (_: Exception) {
        }
        isReceiverRegistered = false
    }

    override fun onCreateInputView(): View {
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#000000"))
            setPadding(dp(4), dp(6), dp(4), dp(10))
        }

        suggestionBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
            )
            setPadding(dp(4), dp(2), dp(4), dp(6))
        }

        keysContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        rootLayout.addView(suggestionBar)
        rootLayout.addView(keysContainer)

        renderKeyboard()
        updateSuggestions()
        return rootLayout
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        composingWord.clear()
        updateSuggestions()
        repeatHandler.postDelayed(flushVoiceRunnable, 150)
    }

    override fun onWindowShown() {
        super.onWindowShown()
        repeatHandler.postDelayed(flushVoiceRunnable, 150)
    }

    private fun flushPendingVoiceText() {
        val spoken = VoiceBus.pendingText
        if (spoken.isNullOrBlank()) return
        val ic = currentInputConnection ?: return
        VoiceBus.pendingText = null
        applySpokenText(spoken, ic)
    }

    // لوحة عربية كاملة تشمل ذ، د، ز، و، ة، ى، لا، إلخ
    private fun getArabicRows(): List<List<String>> {
        return listOf(
            listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د"),
            listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط", "ذ"),
            listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ", "⌫")
        )
    }

    private fun getRowsForCurrentMode(): List<List<String>> {
        return when (currentMode) {
            Mode.FRANCO -> getArabicRows() + listOf(
                listOf("😊", "🌐", "🎤", "مسافة → Franco", "⏎")
            )
            Mode.ARABIC -> getArabicRows() + listOf(
                listOf("😊", "🌐", "🎤", "عربي عادي", "⏎")
            )
            Mode.ENGLISH -> listOf(
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                listOf("⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"),
                listOf("😊", "🌐", "🎤", "English", "⏎")
            )
            Mode.SYMBOLS -> listOf(
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/"),
                listOf("*", "\"", "'", ":", ";", "!", "?", "؟", "،", "⌫"),
                listOf("ABC", "🌐", "🎤", "مسافة / Space", "⏎")
            )
            Mode.EMOJI -> emptyList()
        }
    }

    private fun renderKeyboard() {
        keysContainer.removeAllViews()

        if (currentMode == Mode.EMOJI) {
            renderEmojiGrid()
            return
        }

        val rows = getRowsForCurrentMode()

        for (row in rows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(58)
                ).apply {
                    topMargin = dp(5)
                }
            }

            for (rawKey in row) {
                val label = if (isShifted && rawKey.length == 1 && rawKey[0].isLetter()) {
                    rawKey.uppercase()
                } else {
                    rawKey
                }

                val isSpace = rawKey.contains("مسافة") || rawKey.contains("Space") ||
                    rawKey == "English" || rawKey == "عربي عادي"
                val isAction = rawKey in listOf("⌫", "⇧", "123", "ABC", "🌐", "🎤", "😊", "⏎")

                val keyBtn = TextView(this).apply {
                    text = label
                    gravity = Gravity.CENTER
                    setTextColor(
                        when {
                            rawKey == "⏎" -> Color.WHITE
                            rawKey == "🎤" || rawKey == "😊" -> Color.WHITE
                            rawKey == "🌐" -> Color.parseColor("#E5E5E5")
                            else -> Color.parseColor("#FFFFFF")
                        }
                    )
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, if (isSpace) 15f else 19f)
                    typeface = Typeface.DEFAULT_BOLD

                    val bgColor = when {
                        rawKey == "⏎" -> Color.parseColor("#1F1F1F")
                        rawKey == "🎤" || rawKey == "😊" -> Color.parseColor("#181818")
                        isAction -> Color.parseColor("#141414")
                        else -> Color.parseColor("#0C0C0C")
                    }
                    background = createKeyBackground(bgColor)

                    val weight = when {
                        isSpace -> 3.4f
                        isAction -> 1.35f
                        else -> 1f
                    }
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, weight).apply {
                        marginStart = dp(2)
                        marginEnd = dp(2)
                    }

                    if (rawKey == "⌫") {
                        setOnTouchListener { _, event ->
                            when (event.action) {
                                MotionEvent.ACTION_DOWN -> {
                                    handleBackspace()
                                    isDeleting = true
                                    repeatHandler.postDelayed(deleteRunnable, 350)
                                    true
                                }
                                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                    isDeleting = false
                                    repeatHandler.removeCallbacks(deleteRunnable)
                                    true
                                }
                                else -> false
                            }
                        }
                    } else {
                        setOnClickListener { onKeyClicked(label) }
                        if (longPressVariants.containsKey(rawKey)) {
                            setOnLongClickListener {
                                showLongPressBar(longPressVariants[rawKey].orEmpty())
                                true
                            }
                        }
                    }
                }

                rowLayout.addView(keyBtn)
            }
            keysContainer.addView(rowLayout)
        }
    }

    private fun renderEmojiGrid() {
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(235)
            )
        }

        val grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val cols = 6
        val chunks = emojis.chunked(cols)
        for (chunk in chunks) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(54)
                ).apply {
                    topMargin = dp(4)
                }
            }
            for (emo in chunk) {
                val btn = TextView(this).apply {
                    text = emo
                    gravity = Gravity.CENTER
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
                    background = createKeyBackground(Color.parseColor("#0C0C0C"))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                        marginStart = dp(2)
                        marginEnd = dp(2)
                    }
                    setOnClickListener {
                        currentInputConnection?.commitText(emo, 1)
                    }
                }
                row.addView(btn)
            }
            grid.addView(row)
        }

        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            ).apply {
                topMargin = dp(6)
            }
        }

        val backBtn = TextView(this).apply {
            text = "ABC"
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = Typeface.DEFAULT_BOLD
            background = createKeyBackground(Color.parseColor("#181818"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.5f).apply {
                marginEnd = dp(3)
            }
            setOnClickListener {
                currentMode = Mode.FRANCO
                renderKeyboard()
                updateSuggestions()
            }
        }

        val delBtn = TextView(this).apply {
            text = "⌫"
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
            typeface = Typeface.DEFAULT_BOLD
            background = createKeyBackground(Color.parseColor("#181818"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.5f).apply {
                marginStart = dp(3)
            }
            setOnClickListener { handleBackspace() }
        }

        bottomBar.addView(backBtn)
        bottomBar.addView(delBtn)

        scroll.addView(grid)
        keysContainer.addView(scroll)
        keysContainer.addView(bottomBar)
    }

    private fun showLongPressBar(variants: List<String>) {
        suggestionBar.removeAllViews()
        for (variant in variants) {
            val chip = TextView(this).apply {
                text = variant
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                typeface = Typeface.DEFAULT_BOLD
                background = createKeyBackground(Color.parseColor("#1B1B1B"))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                    marginStart = dp(3)
                    marginEnd = dp(3)
                }
                setOnClickListener {
                    if (currentMode == Mode.FRANCO) {
                        composingWord.append(variant)
                        currentInputConnection?.setComposingText(composingWord.toString(), 1)
                    } else {
                        currentInputConnection?.commitText(variant, 1)
                    }
                    updateSuggestions()
                }
            }
            suggestionBar.addView(chip)
        }
    }

    private fun launchVoiceInput() {
        commitComposingIfNeeded()
        val targetLang = when (currentMode) {
            Mode.ENGLISH -> "en-US"
            else -> "ar-LB"
        }
        val intent = Intent(this, VoiceInputActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(VoiceInputActivity.EXTRA_LANGUAGE, targetLang)
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun applySpokenText(spokenText: String, ic: android.view.inputmethod.InputConnection) {
        val finalText = if (currentMode == Mode.FRANCO) {
            spokenText.split(Regex("\\s+"))
                .filter { it.isNotBlank() }
                .joinToString(" ") { FrancoEngine.arabicToFranco(it) }
        } else {
            spokenText
        }
        ic.commitText("$finalText ", 1)
    }

    private fun onKeyClicked(key: String) {
        val ic = currentInputConnection ?: return

        when {
            key == "😊" -> {
                commitComposingIfNeeded()
                currentMode = Mode.EMOJI
                renderKeyboard()
            }
            key == "🎤" -> {
                launchVoiceInput()
            }
            key == "🌐" -> {
                commitComposingIfNeeded()
                currentMode = when (currentMode) {
                    Mode.FRANCO -> Mode.ARABIC
                    Mode.ARABIC -> Mode.ENGLISH
                    Mode.ENGLISH -> Mode.FRANCO
                    Mode.SYMBOLS -> Mode.FRANCO
                    Mode.EMOJI -> Mode.FRANCO
                }
                isShifted = false
                renderKeyboard()
                updateSuggestions()
            }
            key == "123" -> {
                commitComposingIfNeeded()
                currentMode = Mode.SYMBOLS
                renderKeyboard()
            }
            key == "ABC" -> {
                currentMode = Mode.FRANCO
                renderKeyboard()
                updateSuggestions()
            }
            key == "⇧" -> {
                isShifted = !isShifted
                renderKeyboard()
            }
            key == "⏎" -> {
                commitComposingIfNeeded()
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
            key.contains("مسافة") || key.contains("Space") ||
                key == "English" || key == "عربي عادي" -> {
                commitComposingIfNeeded()
                ic.commitText(" ", 1)
            }
            else -> {
                if (currentMode == Mode.FRANCO) {
                    composingWord.append(key)
                    ic.setComposingText(composingWord.toString(), 1)
                    updateSuggestions()
                } else {
                    commitComposingIfNeeded()
                    ic.commitText(key, 1)
                }

                if (isShifted) {
                    isShifted = false
                    renderKeyboard()
                }
            }
        }
    }

    private fun commitComposingIfNeeded() {
        val ic = currentInputConnection ?: return
        if (composingWord.isNotEmpty()) {
            val finalWord = if (currentMode == Mode.FRANCO) {
                FrancoEngine.arabicToFranco(composingWord.toString())
            } else {
                composingWord.toString()
            }
            ic.commitText(finalWord, 1)
            composingWord.clear()
            updateSuggestions()
        }
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        if (composingWord.isNotEmpty()) {
            composingWord.deleteCharAt(composingWord.length - 1)
            if (composingWord.isEmpty()) {
                ic.commitText("", 1)
            } else {
                ic.setComposingText(composingWord.toString(), 1)
            }
            updateSuggestions()
        } else {
            val selected = ic.getSelectedText(0)
            if (TextUtils.isEmpty(selected)) {
                ic.deleteSurroundingText(1, 0)
            } else {
                ic.commitText("", 1)
            }
        }
    }

    private fun updateSuggestions() {
        suggestionBar.removeAllViews()

        if (currentMode != Mode.FRANCO || composingWord.isEmpty()) {
            val modeBadge = TextView(this).apply {
                text = when (currentMode) {
                    Mode.FRANCO -> "عربي → فرانكو • اضغط مطوّلاً على ى/ا/ه/و للهمزات"
                    Mode.ARABIC -> "لوحة المفاتيح العربية الكاملة"
                    Mode.ENGLISH -> "English Keyboard"
                    Mode.SYMBOLS -> "الأرقام والرموز"
                    Mode.EMOJI -> "الإيموجي"
                }
                setTextColor(Color.parseColor("#A3A3A3"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            }
            suggestionBar.addView(modeBadge)
            return
        }

        val suggestions = FrancoEngine.getFrancoSuggestions(composingWord.toString())
        val options = suggestions + listOf(composingWord.toString())

        for (word in options) {
            val chip = TextView(this).apply {
                text = word
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor("#FFFFFF"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                typeface = Typeface.DEFAULT_BOLD
                background = createKeyBackground(Color.parseColor("#141414"))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                    marginStart = dp(3)
                    marginEnd = dp(3)
                }
                setOnClickListener {
                    currentInputConnection?.commitText("$word ", 1)
                    composingWord.clear()
                    updateSuggestions()
                }
            }
            suggestionBar.addView(chip)
        }
    }

    private fun createKeyBackground(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(9).toFloat()
            setStroke(dp(1), Color.parseColor("#262626"))
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
