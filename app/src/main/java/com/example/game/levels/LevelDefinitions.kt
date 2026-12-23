package com.example.game.levels

import com.example.game.model.*

object LevelDefinitions {

    fun buildLevel(stage: Int): LevelDefinition {
        LevelBuilderHelpers.resetIds()
        val s = stage.coerceIn(1, TOTAL_STORY_STAGES)
        return if (s <= CLASSIC_STAGE_COUNT) {
            ClassicLevels.buildWorld1Stage(s)
        } else {
            EvolutionLevels.buildStage(s)
        }
    }

    fun buildLevel(world: Int, stage: Int): LevelDefinition {
        if (world <= 1) return buildLevel(stage.coerceIn(1, CLASSIC_STAGE_COUNT))
        return buildLevel(WorldCatalog.flatStage(world, stage))
    }

    fun buildBossRush(bossStep: Int): LevelDefinition {
        LevelBuilderHelpers.resetIds()
        return EvolutionLevels.buildBossRushStage(bossStep)
    }

    fun buildSurvival(): LevelDefinition {
        LevelBuilderHelpers.resetIds()
        return EvolutionLevels.buildSurvivalArena()
    }

    fun stageLabel(flatStage: Int): String = WorldCatalog.stageLabel(flatStage)
}
