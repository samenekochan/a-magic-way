package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.spell.MagicFreeze;
import net.minecraft.client.player.LocalPlayer;

// A shared budget for all mouse events in one tick, including diagonal turns.
public final class FreezeInput {
    private int tick = -1;
    private double spent;

    public double fraction(LocalPlayer player, double yaw, double pitch) {
        float amount = MagicFreeze.amount(player, 0);
        if (amount <= 0)
            return 1;
        if (tick != player.tickCount) {
            tick = player.tickCount;
            spent = 0;
        }
        // Entity.turn converts mouse deltas to degrees with this multiplier.
        double angle = Math.hypot(yaw, pitch) * .15;
        if (angle == 0)
            return 1;
        double allowed = Math.min(angle, Math.max(0, MagicFreeze.turn(amount) - spent));
        spent += allowed;
        return allowed / angle;
    }
}
