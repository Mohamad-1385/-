package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.model.LevelTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Authentic NES 2A03 chiptune engine + realistic synthesized AK-47 burst gunfire & modern ability SFX.
 */
class ChiptuneEngine {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var audioJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile
    var musicEnabled: Boolean = true

    @Volatile
    var sfxEnabled: Boolean = true

    @Volatile
    private var isPaused: Boolean = false

    @Volatile
    private var currentTheme: MusicTrack = MusicTrack.NONE

    private val lock = Any()
    private val activeSfx = mutableListOf<SfxInstance>()
    private var musicStepIndex = 0
    private var musicSampleCounter = 0

    private var p1Phase = 0.0
    private var p2Phase = 0.0
    private var triPhase = 0.0
    private var noiseState = 1

    enum class MusicTrack {
        NONE,
        OVERWORLD,
        UNDERGROUND,
        CASTLE,
        STARMAN
    }

    enum class SfxType {
        JUMP_SMALL,
        JUMP_BIG,
        DOUBLE_JUMP,
        DASH,
        COIN,
        POWERUP_APPEAR,
        POWERUP_COLLECT,
        ONE_UP,
        BRICK_BREAK,
        BUMP,
        STOMP,
        KICK,
        FIREBALL,
        AK47_SHOT,
        AK47_EQUIP,
        AK47_RELOAD,
        RICOCHET,
        PIPE,
        FLAGPOLE,
        STAGE_CLEAR,
        BOWSER_FALL,
        DIE,
        GAME_OVER,
        PAUSE
    }

    private data class NoteStep(
        val p1Hz: Float,
        val p2Hz: Float,
        val triHz: Float,
        val samples: Int,
        val noiseHit: Boolean = false
    )

    private class SfxInstance(
        val type: SfxType,
        var elapsedSamples: Int = 0,
        val totalSamples: Int
    ) {
        var phase = 0.0
        var lpFilter = 0f
    }

    fun start() {
        if (audioJob != null) return
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            track.play()
            audioTrack = track

            audioJob = scope.launch {
                val chunk = ShortArray(512)
                while (isActive) {
                    renderBuffer(chunk)
                    try {
                        track.write(chunk, 0, chunk.size)
                    } catch (_: Throwable) {
                        break
                    }
                }
            }
        } catch (_: Throwable) {
        }
    }

    fun setMusic(theme: LevelTheme?, starActive: Boolean = false) {
        val target = when {
            theme == null -> MusicTrack.NONE
            starActive -> MusicTrack.STARMAN
            theme == LevelTheme.UNDERGROUND -> MusicTrack.UNDERGROUND
            theme == LevelTheme.CASTLE -> MusicTrack.CASTLE
            else -> MusicTrack.OVERWORLD
        }
        if (target != currentTheme) {
            synchronized(lock) {
                currentTheme = target
                musicStepIndex = 0
                musicSampleCounter = 0
            }
        }
    }

    fun stopMusic() {
        synchronized(lock) {
            currentTheme = MusicTrack.NONE
            musicStepIndex = 0
            musicSampleCounter = 0
        }
    }

    fun setPaused(paused: Boolean) {
        isPaused = paused
    }

    fun playSfx(type: SfxType) {
        if (!sfxEnabled) return
        val durSec = when (type) {
            SfxType.JUMP_SMALL, SfxType.JUMP_BIG -> 0.16f
            SfxType.DOUBLE_JUMP -> 0.15f
            SfxType.DASH -> 0.17f
            SfxType.COIN -> 0.42f
            SfxType.POWERUP_APPEAR -> 0.45f
            SfxType.POWERUP_COLLECT -> 0.72f
            SfxType.ONE_UP -> 0.80f
            SfxType.BRICK_BREAK -> 0.18f
            SfxType.BUMP -> 0.10f
            SfxType.STOMP -> 0.12f
            SfxType.KICK -> 0.12f
            SfxType.FIREBALL -> 0.11f
            SfxType.AK47_SHOT -> 0.12f
            SfxType.AK47_EQUIP -> 0.24f
            SfxType.AK47_RELOAD -> 0.28f
            SfxType.RICOCHET -> 0.14f
            SfxType.PIPE -> 0.55f
            SfxType.FLAGPOLE -> 0.90f
            SfxType.STAGE_CLEAR -> 2.10f
            SfxType.BOWSER_FALL -> 0.65f
            SfxType.DIE -> 1.35f
            SfxType.GAME_OVER -> 2.00f
            SfxType.PAUSE -> 0.22f
        }
        synchronized(lock) {
            if (type == SfxType.BUMP || type == SfxType.FIREBALL || type == SfxType.COIN) {
                activeSfx.removeAll { it.type == type && it.elapsedSamples < sampleRate / 12 }
            }
            // Limit simultaneous AK47 overlapping voices to avoid clipping while keeping rapid burst crisp
            if (type == SfxType.AK47_SHOT && activeSfx.count { it.type == SfxType.AK47_SHOT } >= 3) {
                val oldest = activeSfx.firstOrNull { it.type == SfxType.AK47_SHOT }
                if (oldest != null) activeSfx.remove(oldest)
            }
            activeSfx.add(SfxInstance(type, 0, (durSec * sampleRate).toInt()))
        }
    }

    fun release() {
        audioJob?.cancel()
        audioJob = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Throwable) {
        }
        audioTrack = null
        scope.cancel()
    }

    private fun renderBuffer(out: ShortArray) {
        if (!musicEnabled && !sfxEnabled) {
            out.fill(0)
            try {
                Thread.sleep(15)
            } catch (_: InterruptedException) {
            }
            return
        }

        val track = currentTheme
        val pattern = when (track) {
            MusicTrack.OVERWORLD -> overworldPattern
            MusicTrack.UNDERGROUND -> undergroundPattern
            MusicTrack.CASTLE -> castlePattern
            MusicTrack.STARMAN -> starmanPattern
            MusicTrack.NONE -> emptyList()
        }

        for (i in out.indices) {
            var sample = 0f

            if (musicEnabled && !isPaused && pattern.isNotEmpty()) {
                val step = pattern[musicStepIndex % pattern.size]
                val gateRatio = musicSampleCounter.toFloat() / step.samples.coerceAtLeast(1)
                val gateOn = gateRatio < 0.88f
                val noteEnv = (1f - gateRatio * 0.35f).coerceIn(0.45f, 1f)

                if (gateOn && step.p1Hz > 0f) {
                    p1Phase += step.p1Hz / sampleRate
                    if (p1Phase >= 1.0) p1Phase -= 1.0
                    sample += (if (p1Phase < 0.25) 1f else -1f) * 0.14f * noteEnv
                }
                if (gateOn && step.p2Hz > 0f) {
                    p2Phase += step.p2Hz / sampleRate
                    if (p2Phase >= 1.0) p2Phase -= 1.0
                    sample += (if (p2Phase < 0.50) 1f else -1f) * 0.095f * noteEnv
                }
                if (step.triHz > 0f) {
                    triPhase += step.triHz / sampleRate
                    if (triPhase >= 1.0) triPhase -= 1.0
                    val tri = (1f - 4f * kotlin.math.abs(triPhase.toFloat() - 0.5f))
                    sample += tri * 0.16f
                }
                if (step.noiseHit && musicSampleCounter < 680) {
                    val n = ((noiseState * 1103515245 + 12345) ushr 16) and 0x7fff
                    noiseState = n
                    sample += ((n / 16384f) - 1f) * 0.065f * (1f - musicSampleCounter / 680f)
                }

                musicSampleCounter++
                if (musicSampleCounter >= step.samples) {
                    musicSampleCounter = 0
                    musicStepIndex = (musicStepIndex + 1) % pattern.size
                }
            }

            if (sfxEnabled) {
                synchronized(lock) {
                    val iter = activeSfx.iterator()
                    while (iter.hasNext()) {
                        val sfx = iter.next()
                        val t = sfx.elapsedSamples.toFloat() / sampleRate
                        val progress = sfx.elapsedSamples.toFloat() / sfx.totalSamples
                        sample += renderSfxSample(sfx, t, progress)
                        sfx.elapsedSamples++
                        if (sfx.elapsedSamples >= sfx.totalSamples) {
                            iter.remove()
                        }
                    }
                }
            }

            val clamped = (sample * 32767f).coerceIn(-32767f, 32767f)
            out[i] = clamped.toInt().toShort()
        }
    }

    private fun renderSfxSample(sfx: SfxInstance, t: Float, p: Float): Float {
        val env = (1f - p).coerceIn(0f, 1f)
        return when (sfx.type) {
            SfxType.JUMP_SMALL -> {
                val hz = 320f + p * 540f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.24f * env
            }
            SfxType.JUMP_BIG -> {
                val hz = 220f + p * 420f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.25f * env
            }
            SfxType.DOUBLE_JUMP -> {
                val hz = 520f + p * 480f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.22f * env
            }
            SfxType.DASH -> {
                val white = (Random.nextFloat() * 2f - 1f)
                sfx.lpFilter += 0.22f * (white - sfx.lpFilter)
                sfx.lpFilter * 0.30f * env
            }
            SfxType.AK47_SHOT -> {
                // Realistic punchy 7.62x39mm rifle crack: sharp chamber thump + crisp filtered gunpowder snap
                val thumpEnv = exp((-t * 95f).toDouble()).toFloat()
                val thumpHz = 185f - t * 1400f
                sfx.phase = (sfx.phase + thumpHz.coerceAtLeast(55f) / sampleRate) % 1.0
                val thump = sin(2.0 * PI * sfx.phase).toFloat() * thumpEnv * 0.42f

                val noise = (Random.nextFloat() * 2f - 1f)
                sfx.lpFilter += 0.48f * (noise - sfx.lpFilter)
                val crackEnv = exp((-t * 36f).toDouble()).toFloat()
                val crack = (noise * 0.45f + sfx.lpFilter * 0.55f) * crackEnv * 0.36f
                (thump + crack).coerceIn(-0.6f, 0.6f)
            }
            SfxType.AK47_EQUIP -> {
                // Two-stage metallic bolt rack "cha-chk!"
                val click1 = if (t < 0.04f) (Random.nextFloat() * 2f - 1f) * 0.28f else 0f
                val click2 = if (t in 0.10f..0.16f) (Random.nextFloat() * 2f - 1f) * 0.32f else 0f
                val pingHz = if (t < 0.08f) 1400f else 1950f
                sfx.phase = (sfx.phase + pingHz / sampleRate) % 1.0
                val ring = sin(2.0 * PI * sfx.phase).toFloat() * 0.14f * env
                click1 + click2 + ring
            }
            SfxType.AK47_RELOAD -> {
                val magOut = if (t < 0.05f) (Random.nextFloat() * 2f - 1f) * 0.22f else 0f
                val magIn = if (t in 0.16f..0.22f) (Random.nextFloat() * 2f - 1f) * 0.30f else 0f
                magOut + magIn
            }
            SfxType.RICOCHET -> {
                val hz = 2400f - p * 1400f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.20f * env
            }
            SfxType.COIN -> {
                val hz = if (t < 0.075f) 987.77f else 1318.51f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.26f * (1f - (p * p))
            }
            SfxType.POWERUP_APPEAR -> {
                val step = (p * 8).toInt()
                val hz = 330f + step * 55f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.25) 1f else -1f) * 0.22f
            }
            SfxType.POWERUP_COLLECT -> {
                val notes = floatArrayOf(523.25f, 392f, 523.25f, 659.25f, 783.99f, 1046.5f, 783.99f, 1046.5f, 1318.5f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.25f
            }
            SfxType.ONE_UP -> {
                val notes = floatArrayOf(329.63f, 392f, 659.25f, 523.25f, 587.33f, 783.99f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.26f
            }
            SfxType.BRICK_BREAK -> {
                val n = (Random.nextFloat() * 2f - 1f)
                val low = sin(2.0 * PI * 110.0 * t).toFloat()
                (n * 0.22f + low * 0.15f) * env
            }
            SfxType.BUMP -> {
                val hz = 160f - p * 75f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.22f * env
            }
            SfxType.STOMP -> {
                val hz = 420f - p * 290f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.26f * env
            }
            SfxType.KICK -> {
                val hz = 260f + p * 360f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.25f * env
            }
            SfxType.FIREBALL -> {
                val hz = 880f - p * 520f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.25) 1f else -1f) * 0.20f * env
            }
            SfxType.PIPE -> {
                val hz = 440f - ((p * 5).toInt() * 55f)
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.24f * env
            }
            SfxType.FLAGPOLE -> {
                val hz = 880f - p * 440f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.24f
            }
            SfxType.STAGE_CLEAR -> {
                val notes = floatArrayOf(
                    392f, 523.25f, 659.25f, 783.99f, 659.25f, 783.99f,
                    415.30f, 523.25f, 622.25f, 830.61f, 622.25f, 830.61f,
                    466.16f, 587.33f, 698.46f, 932.33f, 932.33f, 932.33f, 1046.50f
                )
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.26f
            }
            SfxType.BOWSER_FALL -> {
                val hz = 240f - p * 185f
                val n = (Random.nextFloat() * 2f - 1f) * 0.14f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                ((if (sfx.phase < 0.5) 1f else -1f) * 0.22f + n) * env
            }
            SfxType.DIE -> {
                val notes = floatArrayOf(
                    493.88f, 698.46f, 0f, 698.46f, 698.46f, 659.25f, 587.33f, 523.25f, 329.63f, 329.63f, 261.63f
                )
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                if (hz <= 0f) return 0f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.26f
            }
            SfxType.GAME_OVER -> {
                val notes = floatArrayOf(
                    523.25f, 0f, 392f, 0f, 329.63f, 440f, 493.88f, 440f, 415.30f, 466.16f, 415.30f, 392f, 349.23f, 392f
                )
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                if (hz <= 0f) return 0f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.25f
            }
            SfxType.PAUSE -> {
                val notes = floatArrayOf(659.25f, 523.25f, 659.25f, 523.25f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.24f
            }
        }
    }

    private fun n(midi: Int): Float {
        if (midi <= 0) return 0f
        return (440.0 * Math.pow(2.0, (midi - 69) / 12.0)).toFloat()
    }

    // Authentic SMB1 Overworld ~200 BPM (1/8 note = 150ms -> 1/16 = 75ms)
    private val s16 = (0.074f * sampleRate).toInt()
    private val overworldPattern: List<NoteStep> by lazy {
        val e5 = 76; val c5 = 72; val g5 = 79; val g4 = 67; val e4 = 64
        val a4 = 69; val b4 = 71; val bb4 = 70; val d5 = 74; val f5 = 77
        val a5 = 81; val fs5 = 78; val ds5 = 75; val gs4 = 68; val f4 = 65; val cs5 = 73
        val c3 = 48; val g2 = 43; val d3 = 50; val f3 = 53; val ab2 = 44; val bb2 = 46; val c4 = 60; val e3 = 52

        fun step(m1: Int, m2: Int, bass: Int, len: Int = 2, drum: Boolean = false) =
            NoteStep(n(m1), n(m2), n(bass), s16 * len, drum)

        listOf(
            // Intro Bar: E5 E5 _ E5 _ C5 E5 _ | G5 _ _ _ G4 _ _ _
            step(e5, fs5, d3, 2, true), step(e5, fs5, d3, 2), step(0, 0, 0, 2), step(e5, fs5, d3, 2, true),
            step(0, 0, 0, 2), step(c5, e4, d3, 2), step(e5, fs5, d3, 2, true), step(0, 0, 0, 2),
            step(g5, b4, g2, 4, true), step(0, 0, 0, 4), step(g4, g4, g2, 4, true), step(0, 0, 0, 4),

            // Section A (repeated twice faithfully)
            step(c5, e4, g2, 3, true), step(0, 0, 0, 3), step(g4, c4, e3, 2, true), step(0, 0, 0, 4),
            step(e4, g4, c3, 3, true), step(0, 0, 0, 3), step(a4, c4, f3, 2, true), step(b4, d5, g2, 2),
            step(bb4, cs5, 66, 2), step(a4, c4, f3, 2, true),
            step(g4, e4, c3, 2), step(e5, g4, e4, 3, true), step(g5, b4, g2, 3),
            step(a5, c5, f3, 2, true), step(0, 0, 0, 2), step(f5, a4, d3, 2), step(g5, b4, g2, 2, true),
            step(0, 0, 0, 2), step(e5, g4, c3, 2), step(0, 0, 0, 2), step(c5, e4, f3, 2, true),
            step(d5, f5, g2, 2), step(b4, d5, g2, 3, true), step(0, 0, 0, 3),

            step(c5, e4, g2, 3, true), step(0, 0, 0, 3), step(g4, c4, e3, 2, true), step(0, 0, 0, 4),
            step(e4, g4, c3, 3, true), step(0, 0, 0, 3), step(a4, c4, f3, 2, true), step(b4, d5, g2, 2),
            step(bb4, cs5, 66, 2), step(a4, c4, f3, 2, true),
            step(g4, e4, c3, 2), step(e5, g4, e4, 3, true), step(g5, b4, g2, 3),
            step(a5, c5, f3, 2, true), step(0, 0, 0, 2), step(f5, a4, d3, 2), step(g5, b4, g2, 2, true),
            step(0, 0, 0, 2), step(e5, g4, c3, 2), step(0, 0, 0, 2), step(c5, e4, f3, 2, true),
            step(d5, f5, g2, 2), step(b4, d5, g2, 3, true), step(0, 0, 0, 3),

            // Section B
            step(0, 0, c3, 2, true), step(g5, e5, c3, 2), step(fs5, ds5, c3, 2), step(f5, d5, g2, 2, true),
            step(ds5, b4, g2, 2), step(0, 0, 0, 2), step(e5, c5, c3, 2, true), step(0, 0, 0, 2),
            step(gs4, e4, ab2, 2), step(a4, f4, f3, 2, true), step(c5, e4, c3, 2), step(0, 0, 0, 2),
            step(a4, c4, f3, 2, true), step(c5, e4, g2, 2), step(d5, f4, bb2, 2, true), step(0, 0, 0, 2),

            step(0, 0, c3, 2, true), step(g5, e5, c3, 2), step(fs5, ds5, c3, 2), step(f5, d5, g2, 2, true),
            step(ds5, b4, g2, 2), step(0, 0, 0, 2), step(e5, c5, c3, 2, true), step(0, 0, 0, 2),
            step(c5 + 12, g5, c3, 2), step(0, 0, 0, 2), step(c5 + 12, g5, c3, 2, true), step(c5 + 12, g5, c3, 2),
            step(0, 0, 0, 4),

            step(0, 0, c3, 2, true), step(g5, e5, c3, 2), step(fs5, ds5, c3, 2), step(f5, d5, g2, 2, true),
            step(ds5, b4, g2, 2), step(0, 0, 0, 2), step(e5, c5, c3, 2, true), step(0, 0, 0, 2),
            step(gs4, e4, ab2, 2), step(a4, f4, f3, 2, true), step(c5, e4, c3, 2), step(0, 0, 0, 2),
            step(a4, c4, f3, 2, true), step(c5, e4, g2, 2), step(d5, f4, bb2, 2, true), step(0, 0, 0, 2),

            step(0, 0, ab2, 2, true), step(ds5, c5, ab2, 3), step(d5, bb4, bb2, 3, true),
            step(c5, g4, c3, 4, true), step(0, 0, 0, 4)
        )
    }

    private val undergroundPattern: List<NoteStep> by lazy {
        val len = s16 * 2
        val notes = listOf(
            60, 72, 57, 69, 58, 70, 0, 0, 0, 0, 0, 0,
            60, 72, 57, 69, 58, 70, 0, 0, 0, 0, 0, 0,
            53, 65, 50, 62, 51, 63, 0, 0, 0, 0, 0, 0,
            53, 65, 50, 62, 51, 63, 0, 0, 0, 0,
            51, 50, 49, 48, 51, 50, 44, 43, 49, 48, 54, 53, 52, 58, 57, 56,
            51, 47, 46, 45, 44, 0, 0, 0
        )
        notes.mapIndexed { idx, midi ->
            val triMidi = if (midi > 12) midi - 12 else 0
            NoteStep(n(midi), 0f, n(triMidi), if (idx >= 46 && idx <= 66) (s16 * 1.4f).toInt() else len, false)
        }
    }

    private val castlePattern: List<NoteStep> by lazy {
        val len = (s16 * 1.35f).toInt()
        val seq = listOf(
            62, 67, 70, 62, 67, 70, 62, 67,
            63, 68, 72, 63, 68, 72, 63, 68,
            62, 66, 69, 62, 66, 69, 62, 66,
            60, 63, 67, 60, 63, 67, 58, 62
        )
        seq.mapIndexed { idx, midi ->
            NoteStep(n(midi), n(midi - 12), n(if (idx % 4 == 0) midi - 24 else 0), len, idx % 4 == 0)
        }
    }

    private val starmanPattern: List<NoteStep> by lazy {
        val len = (s16 * 1.15f).toInt()
        val seq = listOf(
            72, 72, 72, 62, 72, 72, 62, 72, 62, 72,
            71, 71, 71, 60, 71, 71, 60, 71, 60, 71
        )
        seq.mapIndexed { idx, midi ->
            NoteStep(n(midi), n(midi - 5), n(midi - 24), len, idx % 2 == 0)
        }
    }
}
