package com.github.samenekochan.amagicway.entity;

import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

@SuppressWarnings("null")
public final class TrappedSoul extends ThrowableItemProjectile {
    public TrappedSoul(EntityType<? extends TrappedSoul> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.TRAPPED_SOUL.get();
    }

    @Override
    protected double getDefaultGravity() {
        return .05;
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(level() instanceof ServerLevel level) || isRemoved())
            return;
        level.levelEvent(2002, blockPosition(), 0x66edff);
        ExperienceOrb.award(level, hit.getLocation(), random.nextInt(2));
        int count = 1 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            var soul = ModEntities.SOUL_FRAGMENT.get().create(level);
            if (soul == null)
                continue;
            double x = random.nextDouble() * 2 - 1;
            double z = random.nextDouble() * 2 - 1;
            soul.setPos(hit.getLocation().add(x, 0, z));
            soul.setDeltaMovement(x * .1, .1, z * .1);
            level.addFreshEntity(soul);
        }
        discard();
    }
}
