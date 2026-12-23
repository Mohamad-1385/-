package com.example.game.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import java.util.Locale

enum class VoiceCue(val speaker: String, val text: String, val accentArgb: Long = 0xFFFACC15L) {
    STAGE_START("راهنما", "آماده نبرد شو قهرمان!", 0xFF38BDF8L),
    CHECKPOINT("سیستم", "چک‌پوینت ذخیره شد!", 0xFF34D399L),
    WEAPON_PICKUP("زرادخانه", "سلاح قدرتمند آماده شلیک است!", 0xFFFB7185L),
    ELEMENT_COMBO("جادوی ترکیبی", "ترکیب دو عنصر فعال شد!", 0xFFA78BFAL),
    ULTIMATE_READY("اوج قدرت", "قدرت نهایی آماده انفجار است!", 0xFFFACC15L),
    BOSS_APPEAR("هشدار باس", "باس مرحله وارد میدان شد!", 0xFFEF4444L),
    BOSS_ENRAGED("هشدار خشم", "باس خشمگین‌تر شد! مراقب باش!", 0xFFDC2626L),
    BOSS_DEFEATED("پیروزی", "عالی بود! باس شکست خورد!", 0xFF4ADE80L),
    EMERGENCY_REVIVE("احیای اضطراری", "احیای اضطراری تو را نجات داد!", 0xFF22D3EEL),
    YOSHI_MOUNT("یوشی", "یوشی آماده حرکت است!", 0xFF4ADE80L),
    EVENT_WARNING("رویداد ناگهانی", "هشدار! یک رویداد خطرناک آغاز شد!", 0xFFF97316L),
    SECRET_FOUND("کشف راز", "آفرین! یک گنج مخفی پیدا کردی!", 0xFFFACC15L),
    ITEM_TUTORIAL("آموزش آیتم", "آیتم جدید کشف شد!", 0xFF38BDF8L),
    COMPANION_READY("همراه ویژه", "همراه وفادار کنار تو می‌جنگد!", 0xFF34D399L),
    CHALLENGE_COMPLETE("چالش ویژه", "تبریک! چالش با موفقیت کامل شد!", 0xFFFACC15L)
}

class PersianVoiceManager(context: Context? = null) {
    private var tts: TextToSpeech? = null
    private var ready: Boolean = false

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var volume: Float = 1.0f

    private var lastCueTimeMs = 0L

    init {
        if (context != null) {
            try {
                tts = TextToSpeech(context.applicationContext) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        val faLocale = Locale.forLanguageTag("fa-IR")
                        val res = tts?.setLanguage(faLocale)
                        ready = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                        if (!ready) {
                            // Still keep TTS usable with fallback rate if Persian voice pack isn't installed on emulator
                            tts?.setSpeechRate(1.05f)
                        }
                    }
                }
            } catch (_: Throwable) {
                tts = null
                ready = false
            }
        }
    }

    fun speak(cue: VoiceCue, customText: String? = null) {
        val vol = volume.coerceIn(0f, 1f)
        if (!enabled || vol <= 0.01f || tts == null || !ready) return
        val now = System.currentTimeMillis()
        if (now - lastCueTimeMs < 1350L) return
        lastCueTimeMs = now
        try {
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, vol)
            }
            tts?.speak(customText ?: cue.text, TextToSpeech.QUEUE_FLUSH, params, cue.name)
        } catch (_: Throwable) {
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        tts = null
        ready = false
    }
}
