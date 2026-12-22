package com.github.samenekochan.amagicway.mixin;

import com.github.samenekochan.amagicway.client.FreezeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(MouseHandler.class)
abstract class FreezeTurnMixin {
    @Unique
    private final FreezeInput amw$budget = new FreezeInput();

    @ModifyArgs(method = "turnPlayer", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void amw$limitTurning(Args args) {
        var player = Minecraft.getInstance().player;
        if (player == null)
            return;
        double yaw = args.get(0);
        double pitch = args.get(1);
        double fraction = amw$budget.fraction(player, yaw, pitch);
        args.set(0, yaw * fraction);
        args.set(1, pitch * fraction);
    }
}
