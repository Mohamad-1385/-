package com.example.game.model

const val TILE_SIZE = 16f
const val WORLD_HEIGHT_TILES = 15
const val WORLD_HEIGHT_PX = WORLD_HEIGHT_TILES * TILE_SIZE // 240f
const val AK47_MAG_SIZE = 30

enum class GamePhase {
    TITLE,
    WORLD_INTRO,
    PLAYING,
    PAUSED,
    PIPE_TRANSITION,
    DYING,
    FLAGPOLE_SLIDE,
    CASTLE_WALK,
    BOWSER_DEFEAT,
    GAME_OVER,
    VICTORY
}

enum class LevelTheme {
    OVERWORLD,
    UNDERGROUND,
    ATHLETIC,
    CASTLE
}

enum class MarioForm {
    SMALL,
    SUPER,
    FIRE
}

enum class PlayableCharacter(
    val persianName: String,
    val persianTrait: String,
    val speedMultiplier: Float,
    val jumpMultiplier: Float,
    val canGlide: Boolean
) {
    MARIO("ماریو", "متعادل و کلاسیک", 1.00f, 1.00f, false),
    LUIGI("لوئیجی", "پرش بلندتر", 0.98f, 1.11f, false),
    TOAD("تود", "سرعت بسیار بالا", 1.18f, 0.96f, false),
    PEACH("پرنسس پیچ", "فرود آرام در هوا", 0.96f, 1.00f, true)
}

enum class ControlStyle {
    JOYSTICK,
    DPAD
}

data class GameSettings(
    val controlStyle: ControlStyle = ControlStyle.JOYSTICK,
    val doubleJumpEnabled: Boolean = true,
    val coinMagnetEnabled: Boolean = false,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val hapticEnabled: Boolean = true
)

enum class TileType {
    EMPTY,
    GROUND,
    BRICK,
    QUESTION,
    USED_BLOCK,
    HARD_BLOCK,
    CASTLE_BRICK,
    PIPE_TL,
    PIPE_TR,
    PIPE_BL,
    PIPE_BR,
    INVISIBLE_1UP,
    BRIDGE,
    AXE,
    LAVA_TOP,
    LAVA_BODY,
    TREE_TOP_LEFT,
    TREE_TOP_MID,
    TREE_TOP_RIGHT,
    TREE_TRUNK,
    FLAGPOLE_TOP,
    FLAGPOLE_POLE
}

enum class BlockContent {
    NONE,
    COIN,
    MULTI_COIN,
    POWER_UP,
    STAR,
    ONE_UP
}

data class TileCell(
    var type: TileType = TileType.EMPTY,
    var content: BlockContent = BlockContent.NONE,
    var hitsRemaining: Int = 0,
    var bumpOffset: Float = 0f,
    var bumpVelocity: Float = 0f,
    var warpTarget: WarpTarget? = null
)

data class WarpTarget(
    val toSubArea: Boolean,
    val destX: Float,
    val destY: Float
)

enum class EnemyType {
    GOOMBA,
    GREEN_KOOPA,
    RED_KOOPA,
    PARATROOPA,
    BUZZY_BEETLE,
    PIRANHA_PLANT,
    PODOBOO,
    BOWSER
}

enum class EnemyState {
    WALKING,
    SQUISHED,
    SHELL_IDLE,
    SHELL_MOVING,
    FLIPPED_DYING
}

data class EnemyEntity(
    val id: Int,
    val type: EnemyType,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var width: Float = 14f,
    var height: Float = 16f,
    var facingRight: Boolean = false,
    var state: EnemyState = EnemyState.WALKING,
    var active: Boolean = false,
    var dead: Boolean = false,
    var stateTimer: Float = 0f,
    var animTimer: Float = 0f,
    var shellCombo: Int = 0,
    val baseY: Float = y,
    val minX: Float = 0f,
    val maxX: Float = 0f,
    var hp: Int = 5,
    var bulletHits: Int = 0,
    var hitFlashTimer: Float = 0f,
    var fireTimer: Float = 2.2f,
    var jumpTimer: Float = 1.6f
)

enum class ItemType {
    SUPER_MUSHROOM,
    ONE_UP_MUSHROOM,
    FIRE_FLOWER,
    STARMAN,
    STATIC_COIN
}

data class ItemEntity(
    val id: Int,
    val type: ItemType,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var emergeRemaining: Float = 0f,
    var collected: Boolean = false
)

data class FireballEntity(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var alive: Boolean = true,
    var explodingTimer: Float = 0f,
    var animTimer: Float = 0f
)

data class BulletEntity(
    val id: Int,
    var x: Float,
    var y: Float,
    val prevX: Float = x,
    val prevY: Float = y,
    var vx: Float,
    var vy: Float,
    var life: Float = 0.85f,
    val isFireInfused: Boolean = false,
    val weaponLevel: Int = 1,
    val damage: Int = 1
)

data class ShellCasingParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var angle: Float = 0f,
    var life: Float = 0.9f
)

data class SparkParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var colorArgb: Long,
    var size: Float = 2.5f,
    var life: Float = 0.25f,
    val maxLife: Float = 0.25f
)

data class DashGhost(
    val x: Float,
    val y: Float,
    val height: Float,
    val facingRight: Boolean,
    var life: Float = 0.22f
)

data class BowserFireEntity(
    val id: Int,
    var x: Float,
    var y: Float,
    val targetY: Float,
    var vx: Float = -110f,
    var animTimer: Float = 0f,
    var alive: Boolean = true
)

data class MovingPlatform(
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float = 8f,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val speed: Float,
    var t: Float = 0f,
    var dir: Float = 1f,
    var dx: Float = 0f,
    var dy: Float = 0f
)

data class FireBar(
    val centerX: Float,
    val centerY: Float,
    val count: Int = 6,
    val angularSpeed: Float = 2.1f,
    var angle: Float = 0f
)

data class BrickParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var rotation: Float = 0f,
    var life: Float = 1.2f
)

data class PopCoin(
    var x: Float,
    var y: Float,
    var vy: Float = -255f,
    var life: Float = 0.55f,
    var animTimer: Float = 0f
)

data class ScorePopup(
    val text: String,
    var x: Float,
    var y: Float,
    var colorArgb: Long = 0xFFFFFFFFL,
    var life: Float = 0.80f
)

enum class SceneryType {
    CLOUD_SMALL,
    CLOUD_MED,
    CLOUD_LARGE,
    BUSH_SMALL,
    BUSH_MED,
    BUSH_LARGE,
    HILL_SMALL,
    HILL_LARGE,
    CASTLE
}

data class SceneryObject(
    val type: SceneryType,
    val tileX: Int,
    val tileY: Int
)

data class MarioState(
    var x: Float = 40f,
    var y: Float = 192f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var form: MarioForm = MarioForm.SMALL,
    var facingRight: Boolean = true,
    var onGround: Boolean = false,
    var ducking: Boolean = false,
    var skidding: Boolean = false,
    var invulnerableTimer: Float = 0f,
    var starTimer: Float = 0f,
    var growTimer: Float = 0f,
    var fireThrowTimer: Float = 0f,
    var animDistance: Float = 0f,
    var stompCombo: Int = 0,
    // Modern Abilities + AK-47 State
    var doubleJumpUsed: Boolean = false,
    var dashTimer: Float = 0f,
    var dashCooldown: Float = 0f,
    var dashDir: Float = 1f,
    var hasAk47: Boolean = false,
    var akLevel: Int = 0, // 0=none, 1=Classic, 2=Gold Tactical, 3=Plasma Twin, 4=Dragon Max
    var akAmmo: Int = AK47_MAG_SIZE,
    var akReloadTimer: Float = 0f,
    var akFireCooldown: Float = 0f,
    var akRecoilTimer: Float = 0f,
    var muzzleFlashTimer: Float = 0f
) {
    val width: Float get() = 12f
    val height: Float get() = if (form == MarioForm.SMALL || ducking) 14f else 28f
    val akMagCapacity: Int
        get() = when (akLevel) {
            2 -> 38
            3 -> 45
            4 -> 60
            else -> AK47_MAG_SIZE
        }
}

data class LevelArea(
    val widthTiles: Int,
    val heightTiles: Int = WORLD_HEIGHT_TILES,
    val theme: LevelTheme,
    val grid: Array<Array<TileCell>>,
    val enemies: MutableList<EnemyEntity>,
    val items: MutableList<ItemEntity>,
    val platforms: MutableList<MovingPlatform>,
    val fireBars: MutableList<FireBar>,
    val scenery: List<SceneryObject>,
    val spawnX: Float,
    val spawnY: Float,
    val flagpoleX: Float? = null,
    val castleDoorX: Float? = null,
    val bridgeStartTileX: Int? = null,
    val bridgeEndTileX: Int? = null,
    val bridgeTileY: Int? = null,
    val bowserId: Int? = null
)

data class LevelDefinition(
    val world: Int,
    val stage: Int,
    val name: String,
    val timeLimit: Int,
    val mainArea: LevelArea,
    val subArea: LevelArea? = null
)

data class InputState(
    val left: Boolean = false,
    val right: Boolean = false,
    val down: Boolean = false,
    val analogX: Float = 0f,
    val jumpHeld: Boolean = false,
    val runFireHeld: Boolean = false,
    val dashHeld: Boolean = false
)

data class HudSnapshot(
    val phase: GamePhase = GamePhase.TITLE,
    val score: Int = 0,
    val topScore: Int = 0,
    val coins: Int = 0,
    val lives: Int = 3,
    val world: Int = 1,
    val stage: Int = 1,
    val selectedStartStage: Int = 1,
    val character: PlayableCharacter = PlayableCharacter.MARIO,
    val form: MarioForm = MarioForm.SMALL,
    val hasAk47: Boolean = false,
    val akLevel: Int = 0,
    val akAmmo: Int = AK47_MAG_SIZE,
    val akMaxAmmo: Int = AK47_MAG_SIZE,
    val akReloadProgress: Float = 0f,
    val dashReadyRatio: Float = 1f,
    val settings: GameSettings = GameSettings(),
    val timeRemaining: Int = 400,
    val isTimeUp: Boolean = false,
    val castleMessage: String = "",
    val renderTick: Long = 0L
)
