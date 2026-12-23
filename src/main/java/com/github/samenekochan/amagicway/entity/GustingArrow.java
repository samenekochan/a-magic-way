package com.github.samenekochan.amagicway.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;

@SuppressWarnings("null")
public final class GustingArrow extends Arrow {
    public GustingArrow(EntityType<? extends GustingArrow> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override
    public void tick() {
        // Keep the same velocity on both sides between position updates.
        var velocity = getDeltaMovement();
        super.tick();
        if (inGround) {
            if (!level().isClientSide)
                discard();
        } else if (!isRemoved()) {
            setDeltaMovement(velocity);
        }
    }
}
