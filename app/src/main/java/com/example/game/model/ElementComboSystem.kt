package com.example.game.model

object ElementComboSystem {

    fun elementalMultiplier(attackElement: ElementType?, targetType: EnemyType): Float {
        if (attackElement == null) return 1.0f
        return when {
            targetType.weakness == attackElement -> 1.55f
            targetType.resistance == attackElement -> 0.72f
            else -> 1.0f
        }
    }

    fun resolveCombo(primary: ElementType?, secondary: ElementType?): ElementComboType? =
        ElementComboType.resolve(primary, secondary)

    fun comboMultiplier(combo: ElementComboType?, targetType: EnemyType): Float {
        if (combo == null) return 1.0f
        val m1 = elementalMultiplier(combo.e1, targetType)
        val m2 = elementalMultiplier(combo.e2, targetType)
        return maxOf(m1, m2, 1.35f)
    }

    fun elementForMagic(magic: MagicType): ElementType? = when (magic) {
        MagicType.FIRE, MagicType.METEOR_SHOWER -> ElementType.FIRE
        MagicType.ICE, MagicType.CHRONO_FREEZE -> ElementType.WATER
        MagicType.WIND -> ElementType.WIND
        MagicType.EARTHQUAKE -> ElementType.EARTH
        else -> null
    }
}
