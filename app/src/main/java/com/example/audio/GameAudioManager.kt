package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.SoundPool
import android.net.Uri
import android.os.Build
import com.example.R
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

class GameAudioManager(context: Context) {
  private val appContext = context.applicationContext

  private val soundPool: SoundPool =
    SoundPool.Builder()
      .setMaxStreams(6)
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_GAME)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      )
      .build()

  private val loadedSoundIds = mutableSetOf<Int>()
  private var grabSoundId: Int = 0
  private var placeSoundId: Int = 0
  private var uiClickSoundId: Int = 0
  private var lineSoundId: Int = 0
  private var loseSoundId: Int = 0
  @Volatile private var lastUiClickMs: Long = 0L

  private var bgmPlayer: MediaPlayer? = null
  private var synthTrack: AudioTrack? = null
  private var musicEnabled: Boolean = true
  private var sfxEnabled: Boolean = true
  private var comboMusicScaleEnabled: Boolean = true
  private var isForeground: Boolean = true

  private var activeTrackId: String = "CLASSIC"
  private var musicTempoPercent: Int = 100
  private var musicVolumePercent: Int = 70
  private var sfxPitchPercent: Int = 100
  private var personalCustomAudioUri: Uri? = null

  init {
    soundPool.setOnLoadCompleteListener { _, sampleId, status ->
      if (status == 0) {
        loadedSoundIds.add(sampleId)
      }
    }
    grabSoundId = soundPool.load(appContext, R.raw.sfx_swoosh, 1)
    placeSoundId = soundPool.load(appContext, R.raw.sfx_colocar, 1)
    uiClickSoundId = soundPool.load(appContext, R.raw.sfx_ui_click, 1)
    lineSoundId = soundPool.load(appContext, R.raw.sfx_linea, 1)
    loseSoundId = soundPool.load(appContext, R.raw.sfx_perder, 1)

    prepareClassicMediaPlayer()
  }

  private fun prepareClassicMediaPlayer() {
    releaseBgmPlayer()
    bgmPlayer =
      MediaPlayer.create(appContext, R.raw.bgm_sassy_shells)?.apply {
        isLooping = true
        applyVolumeAndSpeedToMediaPlayer(this)
      }
  }

  private fun prepareCustomUriMediaPlayer(uri: Uri): Boolean {
    releaseBgmPlayer()
    return try {
      val mp = MediaPlayer()
      mp.setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_GAME)
          .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
          .build()
      )
      mp.setDataSource(appContext, uri)
      mp.isLooping = true
      mp.prepare()
      applyVolumeAndSpeedToMediaPlayer(mp)
      bgmPlayer = mp
      true
    } catch (_: Throwable) {
      prepareClassicMediaPlayer()
      false
    }
  }

  private fun applyVolumeAndSpeedToMediaPlayer(player: MediaPlayer) {
    val vol = ((musicVolumePercent.coerceIn(0, 100) / 100f) * MAX_BGM_VOLUME).coerceIn(0f, 1f)
    try {
      player.setVolume(vol, vol)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val speed = (musicTempoPercent.coerceIn(70, 150) / 100f)
        val wasPlaying = player.isPlaying
        player.playbackParams = PlaybackParams().setSpeed(speed).setPitch(1.0f)
        if (!wasPlaying && player.isPlaying) {
          player.pause()
        }
      }
    } catch (_: Throwable) {
      // Ignore unsupported device playback speed errors
    }
  }

  fun setPersonalCustomAudioUri(uri: Uri?) {
    if (personalCustomAudioUri == uri) return
    personalCustomAudioUri = uri
    rebuildActiveMusicSource()
    syncMusicPlayback()
  }

  fun applyMusicRules(
    trackId: String,
    tempoPercent: Int,
    volumePercent: Int,
    sfxPitchPct: Int,
  ) {
    val safeTrack = trackId.ifBlank { "CLASSIC" }
    val safeTempo = tempoPercent.coerceIn(70, 150)
    val safeVol = volumePercent.coerceIn(0, 100)
    val safeSfxPitch = sfxPitchPct.coerceIn(70, 150)

    sfxPitchPercent = safeSfxPitch
    val sourceChanged = (safeTrack != activeTrackId) || (safeTempo != musicTempoPercent && safeTrack != "CLASSIC")
    val volumeChanged = safeVol != musicVolumePercent
    val tempoChanged = safeTempo != musicTempoPercent

    activeTrackId = safeTrack
    musicTempoPercent = safeTempo
    musicVolumePercent = safeVol

    if (sourceChanged) {
      rebuildActiveMusicSource()
    } else if (volumeChanged || tempoChanged) {
      bgmPlayer?.let { applyVolumeAndSpeedToMediaPlayer(it) }
      synthTrack?.let { track ->
        val vol = ((musicVolumePercent / 100f) * MAX_SYNTH_VOLUME).coerceIn(0f, 1f)
        try {
          track.setVolume(vol)
        } catch (_: Throwable) {
          // Ignore
        }
      }
    }
    syncMusicPlayback()
  }

  private fun rebuildActiveMusicSource() {
    releaseSynthTrack()
    releaseBgmPlayer()

    val customUri = personalCustomAudioUri
    if (customUri != null && activeTrackId != "SILENT") {
      if (prepareCustomUriMediaPlayer(customUri)) return
    }

    when (activeTrackId) {
      "SILENT" -> Unit
      "CLASSIC" -> prepareClassicMediaPlayer()
      else -> prepareSynthLoopTrack(activeTrackId, musicTempoPercent)
    }
  }

  private fun prepareSynthLoopTrack(trackId: String, tempoPercent: Int) {
    try {
      val pcm = ProceduralMusicSynth.renderLoop(trackId, tempoPercent)
      if (pcm.isEmpty()) return
      val byteCount = pcm.size * 2
      val track =
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(ProceduralMusicSynth.SAMPLE_RATE)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(byteCount)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

      track.write(pcm, 0, pcm.size)
      track.setLoopPoints(0, pcm.size, -1)
      val vol = ((musicVolumePercent.coerceIn(0, 100) / 100f) * MAX_SYNTH_VOLUME).coerceIn(0f, 1f)
      track.setVolume(vol)
      synthTrack = track
    } catch (_: Throwable) {
      // Fallback safely to classic music if AudioTrack fails
      prepareClassicMediaPlayer()
    }
  }

  fun setMusicEnabled(enabled: Boolean) {
    musicEnabled = enabled
    syncMusicPlayback()
  }

  fun setSfxEnabled(enabled: Boolean) {
    sfxEnabled = enabled
  }

  fun setComboMusicScaleEnabled(enabled: Boolean) {
    comboMusicScaleEnabled = enabled
  }

  fun onAppForegrounded() {
    isForeground = true
    syncMusicPlayback()
  }

  fun onAppBackgrounded() {
    isForeground = false
    pauseMusic()
  }

  private fun syncMusicPlayback() {
    if (musicEnabled && isForeground && activeTrackId != "SILENT" && musicVolumePercent > 0) {
      startOrResumeMusic()
    } else {
      pauseMusic()
    }
  }

  private fun startOrResumeMusic() {
    try {
      bgmPlayer?.let { player ->
        if (!player.isPlaying) {
          player.start()
        }
      }
    } catch (_: IllegalStateException) {
      // Ignore transient MediaPlayer state errors
    }
    try {
      synthTrack?.let { track ->
        if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
          track.play()
        }
      }
    } catch (_: IllegalStateException) {
      // Ignore transient AudioTrack state errors
    }
  }

  private fun pauseMusic() {
    try {
      bgmPlayer?.let { player ->
        if (player.isPlaying) {
          player.pause()
        }
      }
    } catch (_: IllegalStateException) {
      // Ignore
    }
    try {
      synthTrack?.let { track ->
        if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
          track.pause()
        }
      }
    } catch (_: IllegalStateException) {
      // Ignore
    }
  }

  fun playGrabBlock() {
    playSfx(grabSoundId, volume = 0.9f)
  }

  fun playPlaceBlock() {
    playSfx(placeSoundId, volume = 0.95f)
  }

  fun playUiClick() {
    val now = System.currentTimeMillis()
    if (now - lastUiClickMs < 45L) return
    lastUiClickMs = now
    playSfx(uiClickSoundId, volume = 0.5f)
  }

  fun playLineCleared(comboCount: Int = 1) {
    val pitchMultiplier =
      if (comboMusicScaleEnabled && comboCount >= 1) {
        val semitones = MAJOR_SCALE_SEMITONES[(comboCount - 1).coerceIn(0, MAJOR_SCALE_SEMITONES.lastIndex)]
        2.0.pow(semitones / 12.0).toFloat()
      } else {
        1.0f
      }
    playSfx(lineSoundId, volume = 1.0f, pitchMultiplier = pitchMultiplier)
  }

  fun playGameOver() {
    playSfx(loseSoundId, volume = 1.0f)
  }

  /** Crisp mechanical wheel/roulette click played each time the chest prize square changes. */
  fun playChestRouletteClick(pitchFactor: Float = 1.0f) {
    if (!sfxEnabled) return
    val basePitch = (sfxPitchPercent.coerceIn(70, 150) / 100.0) * pitchFactor.coerceIn(0.75f, 1.45f)
    Thread {
      var track: AudioTrack? = null
      try {
        val sampleRate = 22050
        val count = (sampleRate * 0.036).toInt() // 36ms crisp click transient
        val pcm = ShortArray(count)
        var rng = 987654321
        for (i in 0 until count) {
          val t = i.toDouble() / sampleRate
          val envFast = kotlin.math.exp(-t * 165.0)
          val envWood = kotlin.math.exp(-t * 95.0)
          rng = rng * 1664525 + 1013904223
          val noise = ((rng ushr 16) and 0xFFFF) / 32768.0 - 1.0
          val body = sin(2.0 * PI * (1480.0 * basePitch) * t) * 0.52 * envWood
          val snap = sin(2.0 * PI * (3450.0 * basePitch) * t) * 0.34 * envFast
          val perc = noise * 0.28 * envFast
          val sample = (body + snap + perc).coerceIn(-1.0, 1.0)
          pcm[i] = (sample * Short.MAX_VALUE * 0.85).toInt().toShort()
        }
        val bytes = count * 2
        val tObj =
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(bytes)
            .build()
        track = tObj
        tObj.write(pcm, 0, pcm.size)
        tObj.setVolume(0.9f)
        tObj.play()
        Thread.sleep(60L)
      } catch (_: Throwable) {
        // Ignore transient audio allocation failures
      } finally {
        try { track?.stop() } catch (_: Throwable) {}
        try { track?.release() } catch (_: Throwable) {}
      }
    }.start()
  }

  /** Shimmering burst sound when the chest lid pops open with a rarity flash. */
  fun playChestOpenBurst(rarityIndex: Int) {
    if (!sfxEnabled) return
    val pitchScale = (sfxPitchPercent.coerceIn(70, 150) / 100.0)
    Thread {
      var track: AudioTrack? = null
      try {
        val sampleRate = 22050
        val durationSec = when (rarityIndex) {
          0 -> 0.28
          1 -> 0.45
          2 -> 0.62
          else -> 0.78
        }
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        val freqs = when (rarityIndex) {
          0 -> doubleArrayOf(523.25, 659.25)
          1 -> doubleArrayOf(587.33, 783.99, 1046.50)
          2 -> doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
          else -> doubleArrayOf(261.63, 392.00, 523.25, 783.99, 1046.50, 1567.98)
        }
        for (i in 0 until count) {
          val t = i.toDouble() / sampleRate
          val attack = (t / 0.018).coerceAtMost(1.0)
          val decay = kotlin.math.exp(-t * (4.5 / durationSec))
          var mix = 0.0
          for (fIdx in freqs.indices) {
            val f = freqs[fIdx] * pitchScale * (1.0 + t * 0.06)
            mix += sin(2.0 * PI * f * t) / freqs.size
          }
          val sample = (mix * attack * decay).coerceIn(-1.0, 1.0)
          pcm[i] = (sample * Short.MAX_VALUE * 0.72).toInt().toShort()
        }
        val tObj =
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(count * 2)
            .build()
        track = tObj
        tObj.write(pcm, 0, pcm.size)
        tObj.setVolume(0.85f)
        tObj.play()
        Thread.sleep((durationSec * 1000).toLong() + 50L)
      } catch (_: Throwable) {
        // Ignore
      } finally {
        try { track?.stop() } catch (_: Throwable) {}
        try { track?.release() } catch (_: Throwable) {}
      }
    }.start()
  }

  fun playBossScream(finalPhase: Boolean = false) {
    playBossScreamSound(if (finalPhase) "DEMON_ROAR" else "SKULL_SHRIEK")
  }

  fun playBossScreamSound(soundPresetId: String, customAudioUri: String = "") {
    if (!sfxEnabled) return
    if (soundPresetId == "CUSTOM_AUDIO" && customAudioUri.isNotBlank()) {
      val played = playCustomOneShotUri(customAudioUri)
      if (played) return
    }
    val pitchScale = (sfxPitchPercent.coerceIn(70, 150) / 100.0)
    val preset = soundPresetId.ifBlank { "SKULL_SHRIEK" }
    Thread {
      var track: AudioTrack? = null
      try {
        val sampleRate = 22050
        val durationSec =
          when (preset) {
            "DEMON_ROAR" -> 1.15
            "EVIL_LAUGH" -> 1.25
            "GHOST_WAIL" -> 1.10
            "ABYSS_THUNDER" -> 1.05
            "TOXIC_SCREECH" -> 0.90
            else -> 0.85
          }
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        var phase1 = 0.0
        var phase2 = 0.0
        var phaseNoise = 1234567
        var lowPass = 0.0

        for (i in 0 until count) {
          val t = i.toDouble() / count.toDouble()
          phaseNoise = (phaseNoise * 1664525 + 1013904223)
          val noise = ((phaseNoise ushr 16) and 0xFFFF) / 32768.0 - 1.0

          val sample =
            when (preset) {
              "DEMON_ROAR" -> {
                val baseFreq = (135.0 + 180.0 * sin(t * PI) - 55.0 * t) * pitchScale
                val vib = sin(t * 2.0 * PI * 28.0) * 18.0
                val f1 = (baseFreq + vib).coerceIn(55.0, 900.0)
                val f2 = (f1 * 1.498).coerceIn(75.0, 1400.0)
                phase1 += 2.0 * PI * f1 / sampleRate
                phase2 += 2.0 * PI * f2 / sampleRate
                val env = (t / 0.06).coerceAtMost(1.0) * ((1.0 - t) / 0.28).coerceAtMost(1.0)
                (kotlin.math.tanh(sin(phase1) * 3.1) * 0.48 +
                  kotlin.math.tanh(sin(phase2) * 2.4) * 0.28 +
                  noise * 0.30) * env
              }
              "GHOST_WAIL" -> {
                val baseFreq = (520.0 + 260.0 * sin(t * PI * 1.6) - 180.0 * t) * pitchScale
                val vib = sin(t * 2.0 * PI * 9.0) * 45.0
                val f1 = (baseFreq + vib).coerceIn(180.0, 1800.0)
                val f2 = (f1 * 2.01).coerceIn(300.0, 2600.0)
                phase1 += 2.0 * PI * f1 / sampleRate
                phase2 += 2.0 * PI * f2 / sampleRate
                val echoMod = 0.72 + 0.28 * sin(t * 2.0 * PI * 5.0)
                val env = (t / 0.14).coerceAtMost(1.0) * ((1.0 - t) / 0.32).coerceAtMost(1.0)
                (sin(phase1) * 0.58 + sin(phase2) * 0.22 + noise * 0.08) * env * echoMod
              }
              "EVIL_LAUGH" -> {
                val syllablePos = (t * 4.0) % 1.0
                val syllableIdx = (t * 4.0).toInt().coerceIn(0, 3)
                val burstEnv =
                  if (syllablePos < 0.72) {
                    val p = syllablePos / 0.72
                    (p / 0.12).coerceAtMost(1.0) * ((1.0 - p) / 0.35).coerceAtMost(1.0)
                  } else 0.0
                val baseFreq = (320.0 - syllableIdx * 42.0 - syllablePos * 60.0) * pitchScale
                val f1 = baseFreq.coerceIn(90.0, 1200.0)
                val f2 = (f1 * 1.5).coerceIn(120.0, 1800.0)
                phase1 += 2.0 * PI * f1 / sampleRate
                phase2 += 2.0 * PI * f2 / sampleRate
                (kotlin.math.tanh(sin(phase1) * 2.4) * 0.55 + sin(phase2) * 0.28 + noise * 0.14) * burstEnv
              }
              "ABYSS_THUNDER" -> {
                val f1 = (110.0 * (1.0 - 0.65 * t) + 32.0) * pitchScale
                phase1 += 2.0 * PI * f1.coerceIn(30.0, 400.0) / sampleRate
                lowPass = lowPass * 0.88 + noise * 0.12
                val boomEnv = kotlin.math.exp(-t * 3.6)
                val rumbleEnv = (t / 0.03).coerceAtMost(1.0) * ((1.0 - t) / 0.45).coerceAtMost(1.0)
                sin(phase1) * boomEnv * 0.72 + lowPass * rumbleEnv * 1.8
              }
              "TOXIC_SCREECH" -> {
                val baseFreq = (420.0 + 520.0 * sin(t * PI * 2.2) + 120.0 * t) * pitchScale
                val vib = sin(t * 2.0 * PI * 38.0) * 65.0
                val f1 = (baseFreq + vib).coerceIn(140.0, 2200.0)
                val f2 = (f1 * 1.71).coerceIn(200.0, 3200.0)
                phase1 += 2.0 * PI * f1 / sampleRate
                phase2 += 2.0 * PI * f2 / sampleRate
                val env = (t / 0.05).coerceAtMost(1.0) * ((1.0 - t) / 0.22).coerceAtMost(1.0)
                (kotlin.math.tanh(sin(phase1) * 3.2) * 0.44 +
                  kotlin.math.tanh(sin(phase2) * 2.5) * 0.30 +
                  noise * 0.22) * env
              }
              else -> { // SKULL_SHRIEK
                val baseFreq = (280.0 + 380.0 * sin(t * PI) - 80.0 * t) * pitchScale
                val vibrato = sin(t * 2.0 * PI * 20.0) * 28.0
                val f1 = (baseFreq + vibrato).coerceIn(70.0, 1600.0)
                val f2 = (f1 * 1.334).coerceIn(90.0, 2200.0)
                phase1 += 2.0 * PI * f1 / sampleRate
                phase2 += 2.0 * PI * f2 / sampleRate
                val env = (t / 0.07).coerceAtMost(1.0) * ((1.0 - t) / 0.25).coerceAtMost(1.0)
                (kotlin.math.tanh(sin(phase1) * 2.6) * 0.45 +
                  kotlin.math.tanh(sin(phase2) * 2.2) * 0.30 +
                  noise * 0.20) * env
              }
            }
          pcm[i] = (sample.coerceIn(-1.0, 1.0) * 24000.0).toInt().toShort()
        }
        val byteCount = pcm.size * 2
        track =
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            )
            .setBufferSizeInBytes(byteCount)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        track.setVolume(0.95f)
        track.play()
        Thread.sleep((durationSec * 1000).toLong() + 80L)
      } catch (_: Throwable) {
        // Ignore audio hardware failures on emulators
      } finally {
        try {
          track?.stop()
        } catch (_: Throwable) {}
        try {
          track?.release()
        } catch (_: Throwable) {}
      }
    }.apply {
      isDaemon = true
      start()
    }
  }

  private fun playCustomOneShotUri(uriString: String): Boolean {
    return try {
      val uri = Uri.parse(uriString)
      val mp = MediaPlayer()
      mp.setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_GAME)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      )
      mp.setDataSource(appContext, uri)
      mp.setVolume(1.0f, 1.0f)
      mp.setOnCompletionListener { player ->
        try {
          player.release()
        } catch (_: Throwable) {}
      }
      mp.setOnErrorListener { player, _, _ ->
        try {
          player.release()
        } catch (_: Throwable) {}
        true
      }
      mp.prepare()
      mp.start()
      true
    } catch (_: Throwable) {
      false
    }
  }

  private fun playSfx(soundId: Int, volume: Float, pitchMultiplier: Float = 1.0f) {
    if (!sfxEnabled || soundId == 0) return
    if (soundId in loadedSoundIds) {
      val baseRate = sfxPitchPercent.coerceIn(70, 150) / 100f
      val rate = (baseRate * pitchMultiplier).coerceIn(0.5f, 2.0f)
      soundPool.play(soundId, volume, volume, 1, 0, rate)
    }
  }

  private fun releaseBgmPlayer() {
    try {
      bgmPlayer?.stop()
    } catch (_: IllegalStateException) {
      // Ignore
    }
    try {
      bgmPlayer?.release()
    } catch (_: Exception) {
      // Ignore
    }
    bgmPlayer = null
  }

  private fun releaseSynthTrack() {
    try {
      synthTrack?.stop()
    } catch (_: IllegalStateException) {
      // Ignore
    }
    try {
      synthTrack?.release()
    } catch (_: Exception) {
      // Ignore
    }
    synthTrack = null
  }

  fun release() {
    releaseBgmPlayer()
    releaseSynthTrack()
    soundPool.release()
    loadedSoundIds.clear()
  }

  private companion object {
    const val MAX_BGM_VOLUME = 0.52f
    const val MAX_SYNTH_VOLUME = 0.42f
    val MAJOR_SCALE_SEMITONES = intArrayOf(0, 2, 4, 5, 7, 9, 11, 12)
  }
}

/** Synthesizes clean, seamless looping PCM soundtracks for the Owner's Panel de Reglas. */
private object ProceduralMusicSynth {
  const val SAMPLE_RATE = 22050

  private fun midiToFreq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

  fun renderLoop(trackId: String, tempoPercent: Int): ShortArray {
    val speedScale = tempoPercent.coerceIn(70, 150) / 100.0
    val (baseBpm, leadMidi, bassMidi, waveMode) =
      when (trackId) {
        "ARCADE_NEON" ->
          TrackSpec(
            bpm = 128.0,
            lead = intArrayOf(64, 67, 71, 76, 74, 71, 67, 71, 62, 66, 69, 74, 71, 69, 66, 67),
            bass = intArrayOf(40, 40, 47, 47, 45, 45, 43, 43, 38, 38, 45, 45, 43, 43, 47, 47),
            style = 1,
          )
        "LOFI_CHILL" ->
          TrackSpec(
            bpm = 84.0,
            lead = intArrayOf(60, 64, 67, 71, 69, 67, 64, 62, 60, 64, 69, 72, 71, 67, 64, 60),
            bass = intArrayOf(48, 48, 48, 48, 45, 45, 45, 45, 41, 41, 41, 41, 43, 43, 43, 43),
            style = 2,
          )
        "BOSS_EPIC" ->
          TrackSpec(
            bpm = 144.0,
            lead = intArrayOf(57, 60, 64, 63, 64, 67, 64, 60, 55, 59, 62, 60, 62, 64, 60, 57),
            bass = intArrayOf(33, 33, 33, 36, 33, 33, 38, 36, 31, 31, 31, 35, 33, 33, 36, 33),
            style = 3,
          )
        "RETRO_8BIT" ->
          TrackSpec(
            bpm = 136.0,
            lead = intArrayOf(72, 76, 79, 84, 79, 76, 74, 71, 69, 72, 76, 81, 79, 76, 74, 72),
            bass = intArrayOf(48, 55, 48, 55, 43, 50, 43, 50, 45, 52, 45, 52, 41, 48, 43, 50),
            style = 4,
          )
        else -> // COSMIC_SPACE
          TrackSpec(
            bpm = 96.0,
            lead = intArrayOf(69, 72, 76, 81, 79, 76, 72, 69, 65, 69, 72, 77, 76, 72, 69, 67),
            bass = intArrayOf(45, 45, 45, 45, 48, 48, 48, 48, 41, 41, 41, 41, 43, 43, 43, 43),
            style = 5,
          )
      }

    val effectiveBpm = (baseBpm * speedScale).coerceIn(55.0, 210.0)
    val stepDurationSec = (60.0 / effectiveBpm) * 0.5 // eighth notes
    val steps = leadMidi.size
    val samplesPerStep = (SAMPLE_RATE * stepDurationSec).toInt().coerceAtLeast(1000)
    val totalSamples = samplesPerStep * steps
    val out = ShortArray(totalSamples)

    for (step in 0 until steps) {
      val fLead = midiToFreq(leadMidi[step])
      val fBass = midiToFreq(bassMidi[step])
      val fChord = midiToFreq(bassMidi[step] + 19) // fifth pad
      val startIdx = step * samplesPerStep

      for (i in 0 until samplesPerStep) {
        val t = i.toDouble() / SAMPLE_RATE
        val frac = i.toDouble() / samplesPerStep
        val envLead =
          when {
            frac < 0.06 -> frac / 0.06
            frac > 0.85 -> ((1.0 - frac) / 0.15).coerceAtLeast(0.0)
            else -> 1.0 - (frac - 0.06) * 0.45
          }
        val envBass = if (frac < 0.04) frac / 0.04 else (1.0 - frac * 0.35)

        val leadSample =
          when (waveMode) {
            1 -> { // Synthwave bright saw-sine blend
              val s1 = sin(2.0 * PI * fLead * t)
              val s2 = sin(4.0 * PI * fLead * t) * 0.35
              (s1 + s2) * 0.42
            }
            2 -> { // Lo-Fi mellow warm sine + subtle 2nd harmonic
              (sin(2.0 * PI * fLead * t) + sin(4.0 * PI * fLead * t) * 0.12) * 0.40
            }
            3 -> { // Boss epic punchy pulse + sub
              val sq = if (sin(2.0 * PI * fLead * t) >= 0) 0.55 else -0.55
              (sq * 0.5 + sin(2.0 * PI * fLead * t) * 0.5) * 0.42
            }
            4 -> { // Retro 8-bit square chiptune
              (if (sin(2.0 * PI * fLead * t) >= 0) 0.45 else -0.45) * 0.55
            }
            else -> { // Cosmic shimmer bell
              (sin(2.0 * PI * fLead * t) + sin(6.0 * PI * fLead * t) * 0.20) * 0.38
            }
          }

        val bassSample = sin(2.0 * PI * fBass * t) * 0.38
        val padSample = sin(2.0 * PI * fChord * t) * 0.14
        val mixed = (leadSample * envLead + bassSample * envBass + padSample).coerceIn(-0.92, 0.92)
        out[startIdx + i] = (mixed * Short.MAX_VALUE * 0.65).toInt().toShort()
      }
    }
    return out
  }

  private data class TrackSpec(
    val bpm: Double,
    val lead: IntArray,
    val bass: IntArray,
    val style: Int,
  )
}
