package com.github.samenekochan.amagicway.mixin;

import com.github.samenekochan.amagicway.spell.MagicFreeze;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LivingEntity.class)
abstract class FreezeMovementMixin {
    @ModifyVariable(method = "travel", at = @At("HEAD"), argsOnly = true)
    private Vec3 amw$slowMovement(Vec3 input) {
        float amount = MagicFreeze.amount((LivingEntity) (Object) this, 0);
        if (amount <= 0)
            return input;
        // MV normally normalizes diagonal input after this point.
        double speed = MagicFreeze.walk(amount) / Math.max(1, input.horizontalDistance());
        return input.multiply(speed, 1, speed);
    }

    // Only carry existing momentum through MV travel. Never add an impulse to a stationary target.
    @WrapMethod(method = "travel")
    private void amw$iceMomentum(Vec3 input, Operation<Void> original) {
        var entity = (LivingEntity) (Object) this;
        float amount = MagicFreeze.amount(entity, 0);
        var before = entity.getDeltaMovement();
        if (amount <= 0 || before.horizontalDistanceSqr() < .0001 || !entity.isControlledByLocalInstance()
                || entity.isInFluidType() || entity.isFallFlying() || entity.isPassenger() || entity.onClimbable()) {
            original.call(input);
            return;
        }

        boolean grounded = entity.onGround();
        original.call(input);
        var after = entity.getDeltaMovement();
        double gripLoss = grounded && entity.onGround() ? amount * amount : 0;
        double rebound = entity.horizontalCollision ? .45 * amount * amount : 0;
        entity.setDeltaMovement(amw$slide(before.x, after.x, gripLoss, rebound), after.y,
            amw$slide(before.z, after.z, gripLoss, rebound));
    }

    private static double amw$slide(double before, double after, double gripLoss, double rebound) {
        // MV zeroes only the blocked axis. Keep tangential motion and suppress tiny wall jitters.
        if (after == 0 && Math.abs(before) >= .08)
            return -before * rebound;
        if (before * after <= 0)
            return after;
        double retained = Math.max(0, Math.abs(before) * .88 - Math.abs(after));
        return after + Math.copySign(retained * gripLoss, before);
    }

    // A sprint jump adds its own horizontal impulse independently of travel input.
    @ModifyArg(method = "jumpFromGround", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/LivingEntity;addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private Vec3 amw$limitSprintJump(Vec3 impulse) {
        float amount = MagicFreeze.amount((LivingEntity) (Object) this, 0);
        return amount > 0 ? impulse.scale(MagicFreeze.walk(amount)) : impulse;
    }

    @ModifyReturnValue(method = "getJumpPower(F)F", at = @At("RETURN"))
    private float amw$limitJump(float power) {
        return power * MagicFreeze.jump(MagicFreeze.amount((LivingEntity) (Object) this, 0));
    }
}
