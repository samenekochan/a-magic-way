package com.github.samenekochan.amagicway.spell;

import java.util.Optional;
import com.github.samenekochan.amagicway.item.CastingWeaponBehavior;
import com.github.samenekochan.amagicway.item.CastingWeaponStats;
import com.github.samenekochan.amagicway.item.SpellBookStats;

// #anchor Casting : Immutable Cost And Timing Calculation
/**
 * Pure calculation; no player mutation, networking, sounds or effect execution.
 */
public record CastingParameters(int chargeTicks, double soulCost, int cooldownTicks) {
    public CastingParameters {
        if (chargeTicks < 0 || chargeTicks > 72000 || !Double.isFinite(soulCost) || soulCost < 0 || cooldownTicks < 0
            || cooldownTicks > 12000)
            throw new IllegalArgumentException("Invalid casting cost or timing");
    }

    /** Element ratio is the average participating attribute divided by ten. */
    public static Optional<CastingParameters> calculate(SpellDefinition spell, CastingWeaponStats weapon,
        SpellBookStats book, CastingWeaponBehavior behavior, double elementRatio) {
        if (!Double.isFinite(weapon.castEfficiency()) || !Double.isFinite(weapon.soulEfficiency())
            || !Double.isFinite(elementRatio) || behavior.cooldownTicks() < 0 || behavior.cooldownTicks() > 12000
            || !behavior.hasValidMovementMultiplier())
            return Optional.empty();
        // Original reductions: 0.4 cast and 0.5 soul per ten average attribute points.
        double duration = Math.ceil(spell.castTicks() * Math.max(0.1, weapon.castEfficiency() - elementRatio * 0.4));
        double bookEfficiency = spell.bookEfficiency(book);
        if (!Double.isFinite(bookEfficiency))
            return Optional.empty();
        double cost = Math.ceil(spell.soulCost() * Math.max(0, 3 - bookEfficiency / 2)
            * Math.max(0.1, weapon.soulEfficiency() - elementRatio * 0.5));
        if (!Double.isFinite(duration) || duration > 72000 || !Double.isFinite(cost))
            return Optional.empty();
        return Optional.of(new CastingParameters((int) duration, cost, behavior.cooldownTicks()));
    }
}
