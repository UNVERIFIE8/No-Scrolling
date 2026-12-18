package com.example.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.model.GlobalShieldPrefs
import com.example.data.model.NotificationSoundPreset
import com.example.data.model.VibrationPatternOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object SoundAndVibrationPlayer {

    private val playerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mediaLock = Any()
    private var activeMediaPlayer: MediaPlayer? = null
    private var stopPlaybackJob: Job? = null
    private var currentPlayRequestId: Long = 0L

    fun playAlertFeedback(
        context: Context,
        prefs: GlobalShieldPrefs,
        isPauseEnd: Boolean = false
    ) {
        val shouldVibrate = if (isPauseEnd) prefs.vibrateOnPauseEnd else true
        if (shouldVibrate) {
            playVibration(context, prefs.vibrationPattern)
        }
        playSound(context, prefs.soundPreset, prefs.customSoundUri)
    }

    fun playVibration(context: Context, pattern: VibrationPatternOption) {
        val timings = pattern.timingsMs
        if (timings.isEmpty()) return

        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createWaveform(timings, -1)
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(timings, -1)
        }
    }

    fun playSound(
        context: Context,
        preset: NotificationSoundPreset,
        customUriString: String = ""
    ) {
        val appContext = context.applicationContext
        stopCurrentSound()

        when (preset) {
            NotificationSoundPreset.SILENT -> return
            NotificationSoundPreset.CHIME -> {
                playChimeTones()
                return
            }
            NotificationSoundPreset.ALERT_BELL -> {
                val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                if (alarmUri != null) {
                    playUriWithAutoStop(appContext, alarmUri, maxDurationMs = 2600L)
                } else {
                    playChimeTones(urgent = true)
                }
                return
            }
            NotificationSoundPreset.DEFAULT -> {
                val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                if (defaultUri != null) {
                    playUriWithAutoStop(appContext, defaultUri, maxDurationMs = 3000L)
                } else {
                    playChimeTones()
                }
                return
            }
            NotificationSoundPreset.CUSTOM -> {
                val parsed = customUriString.takeIf { it.isNotBlank() }?.let { runCatching { Uri.parse(it) }.getOrNull() }
                val fallback = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val targetUri = parsed ?: fallback ?: return
                playUriWithAutoStop(appContext, targetUri, maxDurationMs = 4000L, fallbackUri = fallback)
            }
        }
    }

    fun resolveAudioTitle(
        context: Context,
        uri: Uri,
        fallbackTitle: String = "Custom Tone"
    ): String {
        return runCatching {
            val ringtone = RingtoneManager.getRingtone(context, uri)
            val title = ringtone?.getTitle(context)?.takeIf { it.isNotBlank() }
            title ?: uri.lastPathSegment?.substringAfterLast('/') ?: fallbackTitle
        }.getOrDefault(fallbackTitle)
    }

    fun stopCurrentSound() {
        synchronized(mediaLock) {
            currentPlayRequestId++
            stopPlaybackJob?.cancel()
            stopPlaybackJob = null
            val player = activeMediaPlayer
            activeMediaPlayer = null
            if (player != null) {
                runCatching {
                    if (player.isPlaying) player.stop()
                }
                runCatching {
                    player.release()
                }
            }
        }
    }

    private fun playUriWithAutoStop(
        context: Context,
        uri: Uri,
        maxDurationMs: Long,
        fallbackUri: Uri? = null
    ) {
        val requestId = synchronized(mediaLock) { ++currentPlayRequestId }
        playerScope.launch(Dispatchers.IO) {
            val mp = prepareMediaPlayer(context, uri)
                ?: if (fallbackUri != null && fallbackUri != uri) {
                    prepareMediaPlayer(context, fallbackUri)
                } else {
                    null
                }
            if (mp == null) return@launch

            val installed = synchronized(mediaLock) {
                if (currentPlayRequestId != requestId) {
                    false
                } else {
                    activeMediaPlayer = mp
                    true
                }
            }
            if (!installed) {
                runCatching { mp.release() }
                return@launch
            }

            val started = runCatching {
                mp.start()
                true
            }.getOrDefault(false)
            if (!started) {
                synchronized(mediaLock) {
                    if (activeMediaPlayer === mp) activeMediaPlayer = null
                }
                runCatching { mp.release() }
                return@launch
            }

            val autoStopJob = playerScope.launch {
                delay(maxDurationMs)
                synchronized(mediaLock) {
                    if (currentPlayRequestId == requestId) {
                        stopCurrentSound()
                    }
                }
            }
            synchronized(mediaLock) {
                if (currentPlayRequestId == requestId) {
                    stopPlaybackJob = autoStopJob
                } else {
                    autoStopJob.cancel()
                }
            }
        }
    }

    private fun prepareMediaPlayer(context: Context, uri: Uri): MediaPlayer? {
        return runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                isLooping = false
                prepare()
                setOnCompletionListener { player ->
                    synchronized(mediaLock) {
                        if (activeMediaPlayer === player) {
                            activeMediaPlayer = null
                        }
                    }
                    runCatching { player.release() }
                }
            }
        }.getOrNull()
    }

    private fun playChimeTones(urgent: Boolean = false) {
        playerScope.launch(Dispatchers.Default) {
            runCatching {
                val generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
                try {
                    if (urgent) {
                        generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
                        delay(420L)
                        generator.startTone(ToneGenerator.TONE_PROP_ACK, 360)
                    } else {
                        generator.startTone(ToneGenerator.TONE_PROP_ACK, 260)
                        delay(300L)
                        generator.startTone(ToneGenerator.TONE_PROP_BEEP, 220)
                    }
                } finally {
                    delay(450L)
                    generator.release()
                }
            }
        }
    }
}
