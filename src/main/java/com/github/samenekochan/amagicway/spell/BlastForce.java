package com.github.samenekochan.amagicway.spell;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

final class BlastForce extends EntityBasedExplosionDamageCalculator {
    private BlastForce(Entity caster) {
        super(caster);
    }

    // #anchor Blast Force : Water transmits the blast. Solid blocks keep their own resistance.
    @Override
    public Optional<Float> getBlockExplosionResistance(Explosion explosion, BlockGetter level, BlockPos pos,
            BlockState state, FluidState fluid) {
        if (fluid.is(FluidTags.WATER)) {
            if (state.is(Blocks.WATER) || state.is(Blocks.BUBBLE_COLUMN))
                return Optional.empty();
            fluid = Fluids.EMPTY.defaultFluidState();
        }
        return super.getBlockExplosionResistance(explosion, level, pos, state, fluid);
    }

    @Override
    public boolean shouldBlockExplode(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state,
            float power) {
        return !state.is(Blocks.WATER) && !state.is(Blocks.BUBBLE_COLUMN)
            && super.shouldBlockExplode(explosion, level, pos, state, power);
    }

    // #anchor Blast Force : Sample the original line even after explosions move nearby targets.
    static void cast(SpellCast cast) {
        var level = cast.level;
        var origin = cast.player.getEyePosition();
        var calculator = new BlastForce(cast.player);
        double damage = 15 + 2 * (cast.power + BasicSpells.bonus(cast.player, cast.spell.definition, "void_magic"));
        for (double range = 3; range < 32; range += .5) {
            var point = origin.add(cast.look.scale(range + .01));
            var block = BlockPos.containing(point);
            if (!level.isLoaded(block) || !level.getWorldBorder().isWithinBounds(block))
                break;
            level.explode(cast.player, null, calculator, point, 2, false, Level.ExplosionInteraction.MOB);
            for (var target : cast.near(point, 3))
                cast.damage(target, damage);
        }
        SpellEffect.BLAST_FORCE_EFFECT.spawn(cast, origin, cast.look.scale(32));
    }
}
