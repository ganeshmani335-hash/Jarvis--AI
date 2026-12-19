package com.jarvis.massassistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var status: TextView? = null
    private var listening = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 48, 28, 32)
            setBackgroundColor(0xFF071426.toInt())
        }
        val heading = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(0xFF54D7FF.toInt())
        }
        val sub = TextView(this).apply {
            text = "MASS ASSISTANT  •  TAMIL VOICE"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(0xFF9CB8D0.toInt())
        }
        status = TextView(this).apply {
            text = "சொல்லு Boss! என்ன பண்ணணும்?"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(8, 48, 8, 48)
        }
        val listen = Button(this).apply {
            text = "🎙  HEY JARVIS"
            textSize = 18f
            setOnClickListener { startListening() }
        }
        val note = TextView(this).apply {
            text = "Button அழுத்தி பேசு: YouTube open பண்ணு, Chrome திற, time சொல்லு"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(0xFF9CB8D0.toInt())
            setPadding(8, 28, 8, 8)
        }
        root.addView(heading)
        root.addView(sub)
        root.addView(status)
        root.addView(listen)
        root.addView(note)
        setContentView(root)
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            reply("Boss, இந்த போனில் Speech Recognition கிடைக்கவில்லை.")
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ta-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ta-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "சொல்லு Boss")
        }
        try {
            startActivityForResult(intent, 11)
        } catch (_: Exception) {
            reply("Boss, voice input start ஆகவில்லை. Google Speech Services check பண்ணு.")
        }
    }

    @Deprecated("Deprecated by Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 11 && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            handleCommand(spoken)
        }
    }

    private fun handleCommand(raw: String) {
        val command = raw.lowercase(Locale.ROOT)
        when {
            "youtube" in command -> openApp("com.google.android.youtube", "YouTube")
            "chrome" in command -> openApp("com.android.chrome", "Chrome")
            "whatsapp" in command -> openApp("com.whatsapp", "WhatsApp")
            "camera" in command || "கேமரா" in command -> {
                try { startActivity(Intent("android.media.action.IMAGE_CAPTURE")); reply("Boss, Camera திறக்கிறேன்.") }
                catch (_: Exception) { reply("Camera திறக்க முடியவில்லை Boss.") }
            }
            "settings" in command || "செட்டிங்" in command -> {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                reply("Settings திறக்கிறேன் Boss.")
            }
            "time" in command || "நேரம்" in command -> {
                val now = java.text.SimpleDateFormat("h:mm a", Locale.getDefault()).format(java.util.Date())
                reply("Boss, இப்போ நேரம் $now.")
            }
            else -> reply("Boss, நீ சொன்னது: $raw. இந்த command இன்னும் add பண்ணலை.")
        }
    }

    private fun openApp(packageName: String, label: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            startActivity(launch)
            reply("$label திறக்கிறேன் Boss.")
        } else reply("$label இந்த போனில் install ஆகவில்லை Boss.")
    }

    private fun reply(message: String) {
        status?.text = message
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts?.language = Locale("ta", "IN")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
