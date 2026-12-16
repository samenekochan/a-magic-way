package com.github.samenekochan.amagicway.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

public final class DecoyObelisk extends Mob {
    public DecoyObelisk(EntityType<? extends DecoyObelisk> type, Level level) {
        super(type, level);
        setInvulnerable(true);
        setNoAi(true);
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
