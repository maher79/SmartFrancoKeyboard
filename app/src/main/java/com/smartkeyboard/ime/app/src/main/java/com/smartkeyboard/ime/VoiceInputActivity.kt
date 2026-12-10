package com.smartkeyboard.ime

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent

object VoiceBus {
    @Volatile
    var pendingText: String? = null
}

class VoiceInputActivity : Activity() {

    companion object {
        const val EXTRA_LANGUAGE = "extra_language"
        const val ACTION_VOICE_RESULT = "com.smartkeyboard.ime.VOICE_RESULT"
        private const val REQUEST_VOICE = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val lang = intent.getStringExtra(EXTRA_LANGUAGE) ?: "ar-LB"
        val voiceIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "تحدث الآن...")
        }

        try {
            startActivityForResult(voiceIntent, REQUEST_VOICE)
        } catch (_: Exception) {
            finish()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_VOICE && resultCode == RESULT_OK) {
            val matches = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val bestText = matches?.firstOrNull()?.trim().orEmpty()
            if (bestText.isNotEmpty()) {
                VoiceBus.pendingText = bestText
                val broadcast = Intent(ACTION_VOICE_RESULT).apply {
                    setPackage(packageName)
                }
                sendBroadcast(broadcast)
            }
        }
        finish()
    }
}
