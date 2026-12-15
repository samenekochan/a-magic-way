package com.github.samenekochan.amagicway.mixin;

import com.github.samenekochan.amagicway.spell.SelectionInput;
import com.github.samenekochan.amagicway.item.CastingWeaponUse;
import com.github.samenekochan.amagicway.spell.CastingService;
import com.github.samenekochan.amagicway.spell.SpellSwapMenu;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// #anchor Mixin : Casting Weapon Use
// Apply to ItemStack so command-created and other mods' items can use the same component.
@Mixin(ItemStack.class)
public abstract class CastingWeaponStackMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void amw$use(Level level, Player player, InteractionHand hand,
        CallbackInfoReturnable<InteractionResultHolder<ItemStack>> callback) {
        if (hand != null) {
            ItemStack stack = (ItemStack) (Object) this;
            if (CastingWeaponUse.canUse(stack)) {
                // Modifier-use is reserved for spell selection, not a casting animation.
                if (SelectionInput.down(player)) {
                    SpellSwapMenu.use(player, hand);
                    callback.setReturnValue(InteractionResultHolder.consume(stack));
                    return;
                }
                player.startUsingItem(hand);
                if (player instanceof ServerPlayer serverPlayer) {
                    CastingService.start(serverPlayer, hand, stack);
                }
                callback.setReturnValue(InteractionResultHolder.consume(stack));
            }
        }
    }

    @Inject(method = "getUseDuration", at = @At("HEAD"), cancellable = true)
    private void amw$duration(LivingEntity entity, CallbackInfoReturnable<Integer> callback) {
        if (CastingWeaponUse.canUse((ItemStack) (Object) this)) {
            callback.setReturnValue(CastingWeaponUse.USE_DURATION);
        }
    }

    @Inject(method = "getUseAnimation", at = @At("HEAD"), cancellable = true)
    private void amw$animation(CallbackInfoReturnable<UseAnim> callback) {
        if (CastingWeaponUse.canUse((ItemStack) (Object) this)) {
            // PAL supplies the pose; suppress an underlying item's eating/bow animation.
            callback.setReturnValue(UseAnim.NONE);
        }
    }

    // Component-bearing items use casting instead of their original
    // consumable/weapon behaviour.
    @Inject(method = "onUseTick", at = @At("HEAD"), cancellable = true)
    private void amw$tick(Level level, LivingEntity entity, int count, CallbackInfo callback) {
        if (CastingWeaponUse.canUse((ItemStack) (Object) this)) {
            callback.cancel();
        }
    }

    @Inject(method = "releaseUsing", at = @At("HEAD"), cancellable = true)
    private void amw$release(Level level, LivingEntity entity, int timeLeft, CallbackInfo callback) {
        ItemStack stack = (ItemStack) (Object) this;
        if (CastingWeaponUse.canUse(stack)) {
            if (entity instanceof ServerPlayer player) {
                CastingService.release(player, stack);
            }
            callback.cancel();
        }
    }

    @Inject(method = "useOnRelease", at = @At("HEAD"), cancellable = true)
    private void amw$useOnRelease(CallbackInfoReturnable<Boolean> callback) {
        if (CastingWeaponUse.canUse((ItemStack) (Object) this)) {
            callback.setReturnValue(false);
        }
    }

    @Inject(method = "finishUsingItem", at = @At("HEAD"), cancellable = true)
    private void amw$finish(Level level, LivingEntity entity, CallbackInfoReturnable<ItemStack> callback) {
        ItemStack stack = (ItemStack) (Object) this;
        if (CastingWeaponUse.canUse(stack)) {
            callback.setReturnValue(stack);
        }
    }
}
