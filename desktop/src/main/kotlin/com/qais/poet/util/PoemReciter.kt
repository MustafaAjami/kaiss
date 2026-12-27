package com.qais.poet.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Base64
import java.util.concurrent.Executors

class PoemReciter {

    private val executor = Executors.newSingleThreadExecutor()

    private val _speakingPoemId = MutableStateFlow<String?>(null)
    val speakingPoemId: StateFlow<String?> = _speakingPoemId.asStateFlow()

    @Volatile
    private var isReady: Boolean = false

    @Volatile
    private var arabicVoiceName: String? = null

    @Volatile
    private var currentProcess: Process? = null

    init {
        executor.execute {
            try {
                val script = """
                    Add-Type -AssemblyName System.Speech
                    ${'$'}s = New-Object System.Speech.Synthesis.SpeechSynthesizer
                    ${'$'}v = ${'$'}s.GetInstalledVoices() | Where-Object { ${'$'}_.Enabled -and ${'$'}_.VoiceInfo.Culture.Name -like 'ar*' } | Select-Object -First 1
                    if (${'$'}v) { Write-Output ${'$'}v.VoiceInfo.Name }
                """.trimIndent()
                val encoded = Base64.getEncoder().encodeToString(script.toByteArray(Charsets.UTF_16LE))
                val proc = ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-EncodedCommand", encoded)
                    .redirectErrorStream(true)
                    .start()
                val out = proc.inputStream.bufferedReader().readText().trim()
                proc.waitFor()
                if (out.isNotEmpty()) {
                    arabicVoiceName = out
                }
            } catch (_: Exception) {
            } finally {
                isReady = true
            }
        }
    }

    fun toggleSpeak(poemId: String, text: String): String? {
        if (!isReady) {
            return "محرك الإلقاء الصوتي قيد التهيئة، حاول بعد لحظة 🌙"
        }
        if (_speakingPoemId.value == poemId) {
            stop()
            return null
        }
        val voice = arabicVoiceName
            ?: return "صوت القراءة العربية غير مثبّت في ويندوز؛ يمكنك إضافة حزمة الصوت العربي من إعدادات Windows (Time & Language → Speech)."

        stop()
        _speakingPoemId.value = poemId
        executor.execute {
            try {
                val safeVoice = voice.replace("'", "''")
                val safeText = text.replace("'", "''")
                val script = """
                    Add-Type -AssemblyName System.Speech
                    ${'$'}s = New-Object System.Speech.Synthesis.SpeechSynthesizer
                    ${'$'}s.SelectVoice('$safeVoice')
                    ${'$'}s.Rate = -2
                    ${'$'}s.Speak('$safeText')
                """.trimIndent()
                val encoded = Base64.getEncoder().encodeToString(script.toByteArray(Charsets.UTF_16LE))
                val proc = ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-EncodedCommand", encoded)
                    .start()
                currentProcess = proc
                proc.waitFor()
            } catch (_: Exception) {
            } finally {
                if (_speakingPoemId.value == poemId) {
                    _speakingPoemId.value = null
                }
            }
        }
        return null
    }

    fun stop() {
        try {
            currentProcess?.destroyForcibly()
        } catch (_: Exception) {
        }
        currentProcess = null
        _speakingPoemId.value = null
    }

    fun shutdown() {
        stop()
        executor.shutdownNow()
    }
}
