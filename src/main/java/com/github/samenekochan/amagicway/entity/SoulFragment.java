package com.github.samenekochan.amagicway.entity;

import com.github.samenekochan.amagicway.soul.SoulService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("null")
public final class SoulFragment extends FlyingMob {
    private int remaining = 600 + random.nextInt(1801);
    private Vec3 destination;

    public SoulFragment(EntityType<? extends SoulFragment> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setInvulnerable(true);
    }

    public static boolean canSpawn(EntityType<SoulFragment> type, ServerLevelAccessor level, MobSpawnType reason,
            BlockPos pos, RandomSource random) {
        var floor = level.getBlockState(pos.below());
        return level.getDifficulty() != Difficulty.PEACEFUL && level.getMaxLocalRawBrightness(pos) <= 7
            && !floor.is(Blocks.NETHER_WART_BLOCK) && !floor.is(Blocks.SHROOMLIGHT)
            && checkMobSpawnRules(type, level, reason, pos, random);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (tickCount % 4 == 0)
                level().addParticle(ParticleTypes.SOUL, getX(), getY() + .3, getZ(), 0, .01, 0);
            return;
        }
        if (--remaining <= 0) {
            discard();
            return;
        }
        for (var player : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(2),
                p -> p.isAlive() && !p.isSpectator() && p.getEyePosition().distanceToSqr(position()) <= 4)) {
            SoulService.add(player, random.nextInt(10));
            player.playNotifySound(SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1, 2);
            player.playNotifySound(SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.PLAYERS, 1, 1);
            player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, .9F, 4);
            discard();
            return;
        }
        if (destination == null || tickCount % 35 == 0 || horizontalCollision || verticalCollision)
            destination = position().add(random.nextDouble() * 6 - 3, random.nextDouble() * 2 - 1,
                random.nextDouble() * 6 - 3);
        setDeltaMovement(getDeltaMovement().lerp(destination.subtract(position()).normalize().scale(.15), .2));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Remaining", remaining);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Remaining"))
            remaining = tag.getInt("Remaining");
    }
}
