package com.github.samenekochan.amagicway.spell;

import java.util.List;
import java.util.Objects;
import com.github.samenekochan.amagicway.item.SpellBookStats;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

// #anchor Spell : Definition And Execution Boundary
/**
 * Common spell data. IDs include the owning mod's namespace, for example
 * {@code amw:fireball} or {@code another_mod:fireball}. Presentation remains in
 * the HUD resource files.
 */
public record SpellDefinition(ResourceLocation id, List<String> attributes, String type, int grade, int castTicks,
    double soulCost, double compatibleMultiplier, double incompatibleMultiplier, Effect effect) {

    @FunctionalInterface
    public interface Effect {
        /** Server, once after accepting the charge. */
        default void onStart(Charge charge) {
        }

        /** Server, while charging and while holding a ready spell. */
        default void onCastingTick(Charge charge) {
        }

        /** Local client only. Submit transient visuals without changing the world. */
        default void onPreview(SpellPreview preview) {
        }

        /** Server, once when an accepted charge ends without a successful cast. */
        default void onCancel(Charge charge, CastingService.ReleaseResult reason) {
        }

        /**
         * Return false if nothing was cast. Soul accounting belongs to CastingService.
         */
        boolean cast(ServerPlayer player, InteractionHand hand);
    }

    public record Charge(ServerPlayer player, InteractionHand hand, CastingParameters parameters, int elapsedTicks) {
        public boolean ready() {
            return elapsedTicks >= parameters.chargeTicks();
        }
    }

    public SpellDefinition {
        Objects.requireNonNull(id);
        attributes = List.copyOf(attributes);
        Objects.requireNonNull(type);
        Objects.requireNonNull(effect);
        if (grade < 0 || grade > 4 || castTicks < 0 || castTicks > 72000 || !Double.isFinite(soulCost) || soulCost < 0
            || !Double.isFinite(compatibleMultiplier) || compatibleMultiplier < 0
            || !Double.isFinite(incompatibleMultiplier) || incompatibleMultiplier < 0)
            throw new IllegalArgumentException("Invalid spell definition: " + id);
    }

    // #anchor Spell : Original Book Efficiency
    /**
     * Attribute/type mismatches affect cost; the original only blocks incompatible
     * grades.
     */
    public double bookEfficiency(SpellBookStats book) {
        double efficiency = 3;
        if (attributes.stream().anyMatch(book.incompatibleAttributes()::contains))
            efficiency--;
        else if (attributes.stream().anyMatch(book.compatibleAttributes()::contains))
            efficiency++;
        if (!book.compatibleTypes().contains(type))
            efficiency--;
        return efficiency > 3 ? efficiency * compatibleMultiplier
            : efficiency < 3 ? efficiency * incompatibleMultiplier : efficiency;
    }
}
