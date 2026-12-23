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
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Multi-channel NES/16-bit synthesizer with biome themes (including Underwater, Forest, Ice, Desert, Boss)
 * and crisp weapon, elemental combo, swimming, and feedback SFX.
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
    var musicVolume: Float = 0.85f

    @Volatile
    var sfxVolume: Float = 0.90f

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
        UNDERWATER,
        FOREST,
        ICE,
        DESERT,
        DARK_CAVES,
        STORM_LAND,
        SHADOW_WORLD,
        ANCIENT_WORLD,
        BOSS_BATTLE,
        STARMAN
    }

    enum class SfxType {
        JUMP_SMALL,
        JUMP_BIG,
        DOUBLE_JUMP,
        SWIM_STROKE,
        DASH,
        COIN,
        POWERUP_APPEAR,
        POWERUP_COLLECT,
        ONE_UP,
        HEART_HEAL,
        CHECKPOINT,
        BRICK_BREAK,
        BUMP,
        STOMP,
        KICK,
        YOSHI_MOUNT,
        YOSHI_GULP,
        FIREBALL,
        AK47_SHOT,
        AK47_EQUIP,
        AK47_RELOAD,
        MP4_SHOT,
        RPG_LAUNCH,
        EXPLOSION,
        CALIBER_SHOT,
        BOW_TWANG,
        HAMMER_SLAM,
        MAGIC_LIGHTNING,
        MAGIC_ICE,
        MAGIC_WIND,
        ELEMENT_COMBO,
        ULTIMATE_SURGE,
        POISON_SPLASH,
        ELECTRIC_CHAIN,
        SWORD_SLASH,
        SWORD_UNLOCK,
        RICOCHET,
        BOSS_HIT,
        BOSS_ROAR,
        BOSS_DEFEAT,
        EMPTY_CLIP,
        SHOTGUN_BLAST,
        LASER_BEAM,
        MINIGUN_SPIN,
        FLAMETHROWER,
        GROUND_POUND,
        SPRING_BOUNCE,
        SHIELD_BLOCK,
        OVERDRIVE_SURGE,
        CRIT_HIT,
        VORTEX_PULL,
        EARTHQUAKE,
        CLONE_SUMMON,
        WEAPON_SWAP,
        PIPE,
        FLAGPOLE,
        STAGE_CLEAR,
        BOWSER_FALL,
        DIE,
        GAME_OVER,
        PAUSE,
        DANGER_ALERT,
        ITEM_TUTORIAL,
        TREASURE_OPEN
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

    fun setMusic(theme: LevelTheme?, starActive: Boolean = false, bossActive: Boolean = false) {
        val target = when {
            theme == null -> MusicTrack.NONE
            starActive -> MusicTrack.STARMAN
            bossActive -> MusicTrack.BOSS_BATTLE
            theme == LevelTheme.UNDERGROUND || theme == LevelTheme.BONE_GRAVEYARD -> MusicTrack.UNDERGROUND
            theme == LevelTheme.CASTLE || theme == LevelTheme.FIRE_LAND || theme == LevelTheme.DARK_CASTLE ||
                theme == LevelTheme.MAGMA_FACTORY || theme == LevelTheme.OBSIDIAN_CITADEL || theme == LevelTheme.OMEGA_THRONE -> MusicTrack.CASTLE
            theme == LevelTheme.UNDERWATER || theme == LevelTheme.HAUNTED_OCEAN -> MusicTrack.UNDERWATER
            theme == LevelTheme.FOREST || theme == LevelTheme.TOXIC_JUNGLE -> MusicTrack.FOREST
            theme == LevelTheme.ICE || theme == LevelTheme.CRYSTAL_ABYSS || theme == LevelTheme.MIRROR_LABYRINTH -> MusicTrack.ICE
            theme == LevelTheme.DESERT || theme == LevelTheme.GOLDEN_MIRAGE -> MusicTrack.DESERT
            theme == LevelTheme.DARK_CAVES || theme == LevelTheme.CLOCKWORK_GEARS -> MusicTrack.DARK_CAVES
            theme == LevelTheme.STORM_LAND || theme == LevelTheme.ABANDONED_CITY || theme == LevelTheme.NEON_CYBERGRID || theme == LevelTheme.GRAVITY_RIFT -> MusicTrack.STORM_LAND
            theme == LevelTheme.SHADOW_WORLD || theme == LevelTheme.MUSHROOM_GALAXY || theme == LevelTheme.CHRONO_CHAOS -> MusicTrack.SHADOW_WORLD
            theme == LevelTheme.ANCIENT_WORLD || theme == LevelTheme.SECRET_REALM -> MusicTrack.ANCIENT_WORLD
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
            SfxType.SWIM_STROKE -> 0.14f
            SfxType.DASH -> 0.17f
            SfxType.COIN -> 0.42f
            SfxType.POWERUP_APPEAR -> 0.45f
            SfxType.POWERUP_COLLECT -> 0.72f
            SfxType.ONE_UP -> 0.80f
            SfxType.HEART_HEAL -> 0.36f
            SfxType.CHECKPOINT -> 0.58f
            SfxType.BRICK_BREAK -> 0.18f
            SfxType.BUMP -> 0.10f
            SfxType.STOMP -> 0.12f
            SfxType.KICK -> 0.12f
            SfxType.YOSHI_MOUNT -> 0.35f
            SfxType.YOSHI_GULP -> 0.22f
            SfxType.FIREBALL -> 0.11f
            SfxType.AK47_SHOT -> 0.12f
            SfxType.AK47_EQUIP -> 0.24f
            SfxType.AK47_RELOAD -> 0.28f
            SfxType.MP4_SHOT -> 0.08f
            SfxType.RPG_LAUNCH -> 0.34f
            SfxType.EXPLOSION -> 0.48f
            SfxType.CALIBER_SHOT -> 0.24f
            SfxType.BOW_TWANG -> 0.16f
            SfxType.HAMMER_SLAM -> 0.30f
            SfxType.MAGIC_LIGHTNING -> 0.26f
            SfxType.MAGIC_ICE -> 0.24f
            SfxType.MAGIC_WIND -> 0.34f
            SfxType.ELEMENT_COMBO -> 0.62f
            SfxType.ULTIMATE_SURGE -> 0.78f
            SfxType.POISON_SPLASH -> 0.22f
            SfxType.ELECTRIC_CHAIN -> 0.26f
            SfxType.SWORD_SLASH -> 0.16f
            SfxType.SWORD_UNLOCK -> 0.90f
            SfxType.RICOCHET -> 0.14f
            SfxType.BOSS_HIT -> 0.18f
            SfxType.BOSS_ROAR -> 0.55f
            SfxType.BOSS_DEFEAT -> 1.15f
            SfxType.EMPTY_CLIP -> 0.08f
            SfxType.SHOTGUN_BLAST -> 0.22f
            SfxType.LASER_BEAM -> 0.20f
            SfxType.MINIGUN_SPIN -> 0.06f
            SfxType.FLAMETHROWER -> 0.16f
            SfxType.GROUND_POUND -> 0.24f
            SfxType.SPRING_BOUNCE -> 0.28f
            SfxType.SHIELD_BLOCK -> 0.22f
            SfxType.OVERDRIVE_SURGE -> 0.65f
            SfxType.CRIT_HIT -> 0.16f
            SfxType.VORTEX_PULL -> 0.42f
            SfxType.EARTHQUAKE -> 0.55f
            SfxType.CLONE_SUMMON -> 0.34f
            SfxType.WEAPON_SWAP -> 0.10f
            SfxType.PIPE -> 0.55f
            SfxType.FLAGPOLE -> 0.90f
            SfxType.STAGE_CLEAR -> 2.10f
            SfxType.BOWSER_FALL -> 0.65f
            SfxType.DIE -> 1.35f
            SfxType.GAME_OVER -> 2.00f
            SfxType.PAUSE -> 0.22f
            SfxType.DANGER_ALERT -> 0.48f
            SfxType.ITEM_TUTORIAL -> 0.44f
            SfxType.TREASURE_OPEN -> 0.65f
        }
        synchronized(lock) {
            if (type == SfxType.BUMP || type == SfxType.FIREBALL || type == SfxType.COIN || type == SfxType.SWIM_STROKE) {
                activeSfx.removeAll { it.type == type && it.elapsedSamples < sampleRate / 12 }
            }
            if ((type == SfxType.AK47_SHOT || type == SfxType.MP4_SHOT || type == SfxType.MINIGUN_SPIN || type == SfxType.FLAMETHROWER) &&
                activeSfx.count { it.type == type } >= 3
            ) {
                val oldest = activeSfx.firstOrNull { it.type == type }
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
            MusicTrack.UNDERWATER -> underwaterPattern
            MusicTrack.FOREST -> forestPattern
            MusicTrack.ICE -> icePattern
            MusicTrack.DESERT -> desertPattern
            MusicTrack.DARK_CAVES -> darkCavesPattern
            MusicTrack.STORM_LAND -> stormLandPattern
            MusicTrack.SHADOW_WORLD -> shadowWorldPattern
            MusicTrack.ANCIENT_WORLD -> ancientWorldPattern
            MusicTrack.BOSS_BATTLE -> bossBattlePattern
            MusicTrack.STARMAN -> starmanPattern
            MusicTrack.NONE -> emptyList()
        }

        val mVol = musicVolume.coerceIn(0f, 1f)
        val sVol = sfxVolume.coerceIn(0f, 1f)

        for (i in out.indices) {
            var musicSample = 0f
            var sfxSample = 0f

            if (musicEnabled && mVol > 0.01f && !isPaused && pattern.isNotEmpty()) {
                val step = pattern[musicStepIndex % pattern.size]
                val gateRatio = musicSampleCounter.toFloat() / step.samples.coerceAtLeast(1)
                val gateOn = gateRatio < 0.88f
                val noteEnv = (1f - gateRatio * 0.35f).coerceIn(0.45f, 1f)

                if (gateOn && step.p1Hz > 0f) {
                    p1Phase += step.p1Hz / sampleRate
                    if (p1Phase >= 1.0) p1Phase -= 1.0
                    val wave = if (track == MusicTrack.UNDERWATER || track == MusicTrack.ICE) {
                        sin(2.0 * PI * p1Phase).toFloat()
                    } else {
                        if (p1Phase < 0.25) 1f else -1f
                    }
                    musicSample += wave * 0.13f * noteEnv
                }
                if (gateOn && step.p2Hz > 0f) {
                    p2Phase += step.p2Hz / sampleRate
                    if (p2Phase >= 1.0) p2Phase -= 1.0
                    musicSample += (if (p2Phase < 0.50) 1f else -1f) * 0.085f * noteEnv
                }
                if (step.triHz > 0f) {
                    triPhase += step.triHz / sampleRate
                    if (triPhase >= 1.0) triPhase -= 1.0
                    val tri = (1f - 4f * abs(triPhase.toFloat() - 0.5f))
                    musicSample += tri * 0.15f
                }
                if (step.noiseHit && musicSampleCounter < 680) {
                    val n = ((noiseState * 1103515245 + 12345) ushr 16) and 0x7fff
                    noiseState = n
                    musicSample += ((n / 16384f) - 1f) * 0.065f * (1f - musicSampleCounter / 680f)
                }

                musicSampleCounter++
                if (musicSampleCounter >= step.samples) {
                    musicSampleCounter = 0
                    musicStepIndex = (musicStepIndex + 1) % pattern.size
                }
            }

            if (sfxEnabled && sVol > 0.01f) {
                synchronized(lock) {
                    val iter = activeSfx.iterator()
                    while (iter.hasNext()) {
                        val sfx = iter.next()
                        val t = sfx.elapsedSamples.toFloat() / sampleRate
                        val progress = sfx.elapsedSamples.toFloat() / sfx.totalSamples
                        sfxSample += renderSfxSample(sfx, t, progress)
                        sfx.elapsedSamples++
                        if (sfx.elapsedSamples >= sfx.totalSamples) iter.remove()
                    }
                }
            }

            val sample = musicSample * mVol + sfxSample * sVol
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
            SfxType.SWIM_STROKE -> {
                val hz = 240f + sin(p * PI * 3.0).toFloat() * 90f + p * 160f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                val bubble = sin(2.0 * PI * sfx.phase).toFloat() * 0.22f
                val water = (Random.nextFloat() * 2f - 1f) * 0.08f
                (bubble + water) * env
            }
            SfxType.DASH -> {
                val white = (Random.nextFloat() * 2f - 1f)
                sfx.lpFilter += 0.22f * (white - sfx.lpFilter)
                sfx.lpFilter * 0.30f * env
            }
            SfxType.HEART_HEAL -> {
                val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.26f * env
            }
            SfxType.CHECKPOINT -> {
                val notes = floatArrayOf(440f, 554.37f, 659.25f, 880f, 1108.73f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.35) 1f else -1f) * 0.24f * env
            }
            SfxType.YOSHI_MOUNT -> {
                val hz = if (p < 0.45f) 420f + p * 350f else 620f + (p - 0.45f) * 480f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.4) 1f else -1f) * 0.24f * env
            }
            SfxType.YOSHI_GULP -> {
                val hz = 760f - p * 440f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.26f * env
            }
            SfxType.BOW_TWANG -> {
                val hz = 340f + sin(p * PI * 8.0).toFloat() * 45f - p * 120f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.25f * exp((-t * 14f).toDouble()).toFloat()
            }
            SfxType.HAMMER_SLAM -> {
                val hz = 110f - p * 65f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                val low = sin(2.0 * PI * sfx.phase).toFloat() * 0.46f
                val crunch = (Random.nextFloat() * 2f - 1f) * 0.28f
                (low + crunch) * exp((-t * 10f).toDouble()).toFloat()
            }
            SfxType.ELEMENT_COMBO -> {
                val notes = floatArrayOf(392f, 523.25f, 659.25f, 783.99f, 987.77f, 1318.5f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (sin(2.0 * PI * sfx.phase).toFloat() * 0.28f + (Random.nextFloat() * 2f - 1f) * 0.08f) * env
            }
            SfxType.ULTIMATE_SURGE -> {
                val hz = 180f + p * 960f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.35) 1f else -1f) * 0.28f * sin(p * PI).toFloat()
            }
            SfxType.POISON_SPLASH -> {
                val white = (Random.nextFloat() * 2f - 1f)
                sfx.lpFilter += 0.26f * (white - sfx.lpFilter)
                val hz = 420f - p * 220f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (sfx.lpFilter * 0.24f + sin(2.0 * PI * sfx.phase).toFloat() * 0.16f) * env
            }
            SfxType.ELECTRIC_CHAIN -> {
                val hz = 1600f - p * 900f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                ((if (sfx.phase < 0.25) 1f else -1f) * 0.22f + (Random.nextFloat() * 2f - 1f) * 0.20f) * env
            }
            SfxType.AK47_SHOT -> {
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
                val click1 = if (t < 0.04f) (Random.nextFloat() * 2f - 1f) * 0.28f else 0f
                val click2 = if (t in 0.10f..0.16f) (Random.nextFloat() * 2f - 1f) * 0.32f else 0f
                val pingHz = if (t < 0.08f) 1400f else 1950f
                sfx.phase = (sfx.phase + pingHz / sampleRate) % 1.0
                click1 + click2 + sin(2.0 * PI * sfx.phase).toFloat() * 0.14f * env
            }
            SfxType.AK47_RELOAD -> {
                val magOut = if (t < 0.05f) (Random.nextFloat() * 2f - 1f) * 0.22f else 0f
                val magIn = if (t in 0.16f..0.22f) (Random.nextFloat() * 2f - 1f) * 0.30f else 0f
                magOut + magIn
            }
            SfxType.MP4_SHOT -> {
                val thumpEnv = exp((-t * 130f).toDouble()).toFloat()
                sfx.phase = (sfx.phase + 250f / sampleRate) % 1.0
                val thump = sin(2.0 * PI * sfx.phase).toFloat() * thumpEnv * 0.34f
                val noise = (Random.nextFloat() * 2f - 1f) * exp((-t * 58f).toDouble()).toFloat() * 0.28f
                (thump + noise).coerceIn(-0.55f, 0.55f)
            }
            SfxType.RPG_LAUNCH -> {
                val hz = 160f + p * 180f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                val whoosh = (Random.nextFloat() * 2f - 1f)
                sfx.lpFilter += 0.18f * (whoosh - sfx.lpFilter)
                (sin(2.0 * PI * sfx.phase).toFloat() * 0.24f + sfx.lpFilter * 0.35f) * env
            }
            SfxType.EXPLOSION -> {
                val noise = (Random.nextFloat() * 2f - 1f)
                sfx.lpFilter += 0.14f * (noise - sfx.lpFilter)
                val rumble = sin(2.0 * PI * (68.0 - p * 34.0) * t).toFloat() * 0.38f
                val boomEnv = exp((-t * 6.5f).toDouble()).toFloat()
                (sfx.lpFilter * 0.60f + rumble) * boomEnv
            }
            SfxType.CALIBER_SHOT -> {
                val thumpEnv = exp((-t * 40f).toDouble()).toFloat()
                sfx.phase = (sfx.phase + (140f - p * 80f) / sampleRate) % 1.0
                val cannon = sin(2.0 * PI * sfx.phase).toFloat() * thumpEnv * 0.50f
                val crack = (Random.nextFloat() * 2f - 1f) * exp((-t * 24f).toDouble()).toFloat() * 0.44f
                (cannon + crack).coerceIn(-0.65f, 0.65f)
            }
            SfxType.MAGIC_LIGHTNING -> {
                val noise = (Random.nextFloat() * 2f - 1f)
                val zapHz = 1400f - p * 1050f
                sfx.phase = (sfx.phase + zapHz / sampleRate) % 1.0
                ((if (sfx.phase < 0.3) 1f else -1f) * 0.24f + noise * 0.25f) * env
            }
            SfxType.MAGIC_ICE -> {
                val chimeHz = 1280f + ((p * 6f).toInt() * 180f)
                sfx.phase = (sfx.phase + chimeHz / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.24f * env
            }
            SfxType.MAGIC_WIND -> {
                val noise = (Random.nextFloat() * 2f - 1f)
                sfx.lpFilter += (0.08f + 0.16f * sin(p * PI).toFloat()) * (noise - sfx.lpFilter)
                sfx.lpFilter * 0.36f * sin(p * PI).toFloat()
            }
            SfxType.SWORD_SLASH -> {
                val sweep = 980f - p * 700f
                sfx.phase = (sfx.phase + sweep / sampleRate) % 1.0
                (sin(2.0 * PI * sfx.phase).toFloat() * 0.24f + (Random.nextFloat() * 2f - 1f) * 0.22f) * env
            }
            SfxType.SWORD_UNLOCK -> {
                val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f, 1318.5f, 1567.98f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.35) 1f else -1f) * 0.26f
            }
            SfxType.RICOCHET -> {
                val hz = 2400f - p * 1400f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.20f * env
            }
            SfxType.BOSS_HIT -> {
                val hz = 180f - p * 110f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                ((if (sfx.phase < 0.45) 1f else -1f) * 0.28f + (Random.nextFloat() * 2f - 1f) * 0.18f) * env
            }
            SfxType.BOSS_ROAR -> {
                val hz = 120f + sin(p * PI * 6).toFloat() * 45f - p * 35f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (((sfx.phase * 2.0 - 1.0).toFloat()) * 0.25f + (Random.nextFloat() * 2f - 1f) * 0.20f) * sin(p * PI).toFloat()
            }
            SfxType.BOSS_DEFEAT -> {
                val notes = floatArrayOf(261.63f, 329.63f, 392f, 523.25f, 659.25f, 783.99f, 1046.5f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.24f + (Random.nextFloat() * 2f - 1f) * 0.16f * (1f - p)
            }
            SfxType.EMPTY_CLIP -> {
                sfx.phase = (sfx.phase + 1200f / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.16f * env * env
            }
            SfxType.SHOTGUN_BLAST -> {
                val noise = (Random.nextFloat() * 2f - 1f)
                sfx.lpFilter += 0.28f * (noise - sfx.lpFilter)
                val boom = sin(2.0 * PI * (120.0 - p * 70.0) * t).toFloat() * 0.45f
                (sfx.lpFilter * 0.52f + boom) * exp((-t * 14f).toDouble()).toFloat()
            }
            SfxType.LASER_BEAM -> {
                val hz = 1500f - p * 1100f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.22) 1f else -1f) * 0.26f * env
            }
            SfxType.MINIGUN_SPIN -> {
                sfx.phase = (sfx.phase + 320f / sampleRate) % 1.0
                (sin(2.0 * PI * sfx.phase).toFloat() * 0.30f + (Random.nextFloat() * 2f - 1f) * 0.24f) * exp((-t * 45f).toDouble()).toFloat()
            }
            SfxType.FLAMETHROWER -> {
                val white = (Random.nextFloat() * 2f - 1f)
                sfx.lpFilter += 0.16f * (white - sfx.lpFilter)
                sfx.lpFilter * 0.36f * env
            }
            SfxType.GROUND_POUND -> {
                val hz = 140f - p * 95f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (sin(2.0 * PI * sfx.phase).toFloat() * 0.42f + (Random.nextFloat() * 2f - 1f) * 0.25f) * exp((-t * 11f).toDouble()).toFloat()
            }
            SfxType.SPRING_BOUNCE -> {
                val hz = 240f + sin(p * PI * 3.0).toFloat() * 140f + p * 520f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.26f * env
            }
            SfxType.SHIELD_BLOCK -> {
                val hz = 760f + p * 680f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.4) 1f else -1f) * 0.24f * env
            }
            SfxType.OVERDRIVE_SURGE -> {
                val notes = floatArrayOf(440f, 554.37f, 659.25f, 880f, 1108.73f, 1318.51f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.28f
            }
            SfxType.CRIT_HIT -> {
                val hz = 1320f + p * 620f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.3) 1f else -1f) * 0.24f * env
            }
            SfxType.VORTEX_PULL -> {
                val hz = 220f + sin(p * PI * 5.0).toFloat() * 180f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.28f * sin(p * PI).toFloat()
            }
            SfxType.EARTHQUAKE -> {
                val noise = (Random.nextFloat() * 2f - 1f)
                sfx.lpFilter += 0.08f * (noise - sfx.lpFilter)
                (sfx.lpFilter * 0.55f + sin(2.0 * PI * 52.0 * t).toFloat() * 0.40f) * exp((-t * 4.2f).toDouble()).toFloat()
            }
            SfxType.CLONE_SUMMON -> {
                val hz = 520f + ((p * 4).toInt() * 160f)
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.24f * env
            }
            SfxType.WEAPON_SWAP -> {
                val hz = 720f + p * 340f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.3) 1f else -1f) * 0.18f * env
            }
            SfxType.COIN -> {
                val hz = if (t < 0.075f) 987.77f else 1318.51f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.26f * (1f - (p * p))
            }
            SfxType.POWERUP_APPEAR -> {
                val hz = 330f + (p * 8).toInt() * 55f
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
            SfxType.BRICK_BREAK -> ((Random.nextFloat() * 2f - 1f) * 0.22f + sin(2.0 * PI * 110.0 * t).toFloat() * 0.15f) * env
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
                val notes = floatArrayOf(392f, 523.25f, 659.25f, 783.99f, 659.25f, 783.99f, 415.30f, 523.25f, 622.25f, 830.61f, 622.25f, 830.61f, 466.16f, 587.33f, 698.46f, 932.33f, 932.33f, 932.33f, 1046.50f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.26f
            }
            SfxType.BOWSER_FALL -> {
                val hz = 240f - p * 185f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                ((if (sfx.phase < 0.5) 1f else -1f) * 0.22f + (Random.nextFloat() * 2f - 1f) * 0.14f) * env
            }
            SfxType.DIE -> {
                val notes = floatArrayOf(493.88f, 698.46f, 0f, 698.46f, 698.46f, 659.25f, 587.33f, 523.25f, 329.63f, 329.63f, 261.63f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                if (hz <= 0f) return 0f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.5) 1f else -1f) * 0.26f
            }
            SfxType.GAME_OVER -> {
                val notes = floatArrayOf(523.25f, 0f, 392f, 0f, 329.63f, 440f, 493.88f, 440f, 415.30f, 466.16f, 415.30f, 392f, 349.23f, 392f)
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
            SfxType.DANGER_ALERT -> {
                val hz = if ((p * 4f).toInt() % 2 == 0) 920f else 660f
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.45) 1f else -1f) * 0.28f * env
            }
            SfxType.ITEM_TUTORIAL -> {
                val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                sin(2.0 * PI * sfx.phase).toFloat() * 0.24f * env
            }
            SfxType.TREASURE_OPEN -> {
                val notes = floatArrayOf(440f, 554.37f, 659.25f, 880f, 1108.73f, 1318.51f)
                val hz = notes[(p * notes.size).toInt().coerceIn(0, notes.lastIndex)]
                sfx.phase = (sfx.phase + hz / sampleRate) % 1.0
                (if (sfx.phase < 0.35) 1f else -1f) * 0.26f * env
            }
        }
    }

    private fun n(midi: Int): Float {
        if (midi <= 0) return 0f
        return (440.0 * Math.pow(2.0, (midi - 69) / 12.0)).toFloat()
    }

    private val s16 = (0.074f * sampleRate).toInt()
    private val overworldPattern: List<NoteStep> by lazy {
        val e5 = 76; val c5 = 72; val g5 = 79; val g4 = 67; val e4 = 64
        val a4 = 69; val b4 = 71; val bb4 = 70; val d5 = 74; val f5 = 77
        val a5 = 81; val fs5 = 78; val ds5 = 75; val gs4 = 68; val f4 = 65; val cs5 = 73
        val c3 = 48; val g2 = 43; val d3 = 50; val f3 = 53; val ab2 = 44; val bb2 = 46; val c4 = 60; val e3 = 52
        fun step(m1: Int, m2: Int, bass: Int, len: Int = 2, drum: Boolean = false) = NoteStep(n(m1), n(m2), n(bass), s16 * len, drum)
        listOf(
            step(e5, fs5, d3, 2, true), step(e5, fs5, d3, 2), step(0, 0, 0, 2), step(e5, fs5, d3, 2, true),
            step(0, 0, 0, 2), step(c5, e4, d3, 2), step(e5, fs5, d3, 2, true), step(0, 0, 0, 2),
            step(g5, b4, g2, 4, true), step(0, 0, 0, 4), step(g4, g4, g2, 4, true), step(0, 0, 0, 4),
            step(c5, e4, g2, 3, true), step(0, 0, 0, 3), step(g4, c4, e3, 2, true), step(0, 0, 0, 4),
            step(e4, g4, c3, 3, true), step(0, 0, 0, 3), step(a4, c4, f3, 2, true), step(b4, d5, g2, 2),
            step(bb4, cs5, 66, 2), step(a4, c4, f3, 2, true),
            step(g4, e4, c3, 2), step(e5, g4, e4, 3, true), step(g5, b4, g2, 3),
            step(a5, c5, f3, 2, true), step(0, 0, 0, 2), step(f5, a4, d3, 2), step(g5, b4, g2, 2, true),
            step(0, 0, 0, 2), step(e5, g4, c3, 2), step(0, 0, 0, 2), step(c5, e4, f3, 2, true),
            step(d5, f5, g2, 2), step(b4, d5, g2, 3, true), step(0, 0, 0, 3),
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
            51, 50, 49, 48, 51, 50, 44, 43, 49, 48, 54, 53
        )
        notes.map { midi -> NoteStep(n(midi), 0f, n(if (midi > 12) midi - 12 else 0), len, false) }
    }

    private val castlePattern: List<NoteStep> by lazy {
        val len = (s16 * 1.35f).toInt()
        val seq = listOf(62, 67, 70, 62, 67, 70, 62, 67, 63, 68, 72, 63, 68, 72, 63, 68, 62, 66, 69, 62, 66, 69, 62, 66, 60, 63, 67, 60, 63, 67, 58, 62)
        seq.mapIndexed { idx, midi -> NoteStep(n(midi), n(midi - 12), n(if (idx % 4 == 0) midi - 24 else 0), len, idx % 4 == 0) }
    }

    private val underwaterPattern: List<NoteStep> by lazy {
        val len = s16 * 3
        val seq = listOf(64, 67, 71, 72, 76, 72, 71, 67, 65, 69, 72, 74, 77, 74, 72, 69)
        seq.map { midi -> NoteStep(n(midi), n(midi - 5), n(midi - 24), len, false) }
    }

    private val forestPattern: List<NoteStep> by lazy {
        val len = s16 * 2
        val seq = listOf(67, 71, 74, 79, 76, 74, 71, 67, 69, 72, 76, 81, 79, 76, 72, 69)
        seq.mapIndexed { idx, midi -> NoteStep(n(midi), n(midi - 7), n(midi - 19), len, idx % 4 == 0) }
    }

    private val icePattern: List<NoteStep> by lazy {
        val len = (s16 * 2.2f).toInt()
        val seq = listOf(76, 83, 79, 88, 76, 83, 79, 86, 74, 81, 78, 86, 74, 81, 78, 84)
        seq.map { midi -> NoteStep(n(midi), n(midi - 12), n(midi - 24), len, false) }
    }

    private val desertPattern: List<NoteStep> by lazy {
        val len = s16 * 2
        val seq = listOf(64, 65, 68, 71, 72, 71, 68, 65, 64, 68, 69, 72, 71, 68, 65, 64)
        seq.mapIndexed { idx, midi -> NoteStep(n(midi), n(midi - 12), n(40), len, idx % 2 == 0) }
    }

    private val bossBattlePattern: List<NoteStep> by lazy {
        val len = (s16 * 1.1f).toInt()
        val seq = listOf(57, 64, 60, 69, 57, 64, 60, 70, 55, 62, 58, 67, 53, 60, 56, 65)
        seq.mapIndexed { idx, midi -> NoteStep(n(midi + 12), n(midi), n(midi - 12), len, idx % 2 == 0) }
    }

    private val darkCavesPattern: List<NoteStep> by lazy {
        val len = (s16 * 2.1f).toInt()
        val seq = listOf(55, 62, 58, 67, 55, 62, 58, 66, 53, 60, 56, 65, 51, 58, 55, 63)
        seq.mapIndexed { idx, midi -> NoteStep(n(midi), n(midi - 12), n(midi - 24), len, idx % 4 == 0) }
    }

    private val stormLandPattern: List<NoteStep> by lazy {
        val len = (s16 * 1.4f).toInt()
        val seq = listOf(64, 71, 67, 76, 64, 71, 67, 74, 62, 69, 65, 72, 60, 67, 64, 71)
        seq.mapIndexed { idx, midi -> NoteStep(n(midi), n(midi - 5), n(midi - 17), len, idx % 2 == 0) }
    }

    private val shadowWorldPattern: List<NoteStep> by lazy {
        val len = (s16 * 1.8f).toInt()
        val seq = listOf(58, 65, 61, 70, 58, 65, 61, 69, 56, 63, 60, 68, 54, 61, 58, 66)
        seq.mapIndexed { idx, midi -> NoteStep(n(midi), n(midi - 7), n(midi - 19), len, idx % 4 == 2) }
    }

    private val ancientWorldPattern: List<NoteStep> by lazy {
        val len = (s16 * 1.7f).toInt()
        val seq = listOf(62, 69, 74, 69, 60, 67, 72, 67, 58, 65, 70, 65, 60, 64, 69, 72)
        seq.mapIndexed { idx, midi -> NoteStep(n(midi), n(midi - 12), n(midi - 24), len, idx % 4 == 0) }
    }

    private val starmanPattern: List<NoteStep> by lazy {
        val len = (s16 * 1.15f).toInt()
        val seq = listOf(72, 72, 72, 62, 72, 72, 62, 72, 62, 72, 71, 71, 71, 60, 71, 71, 60, 71, 60, 71)
        seq.mapIndexed { idx, midi -> NoteStep(n(midi), n(midi - 5), n(midi - 24), len, idx % 2 == 0) }
    }
}
