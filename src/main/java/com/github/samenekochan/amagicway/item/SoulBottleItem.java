package com.github.samenekochan.amagicway.item;

import com.github.samenekochan.amagicway.registry.ModEntities;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@SuppressWarnings("null")
public final class SoulBottleItem extends Item {
    public SoulBottleItem() {
        super(new Properties().stacksTo(8));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            var bottle = ModEntities.TRAPPED_SOUL.get().create(level);
            if (bottle == null)
                return InteractionResultHolder.fail(stack);
            bottle.setOwner(player);
            bottle.setItem(stack);
            bottle.setPos(player.getEyePosition().add(0, -.1, 0));
            bottle.shootFromRotation(player, player.getXRot(), player.getYRot(), -20, .9F, 1);
            if (!level.addFreshEntity(bottle))
                return InteractionResultHolder.fail(stack);
            stack.consume(1, player);
        }
        level.playSound(player, player.blockPosition(), SoundEvents.EXPERIENCE_BOTTLE_THROW, SoundSource.PLAYERS, .5F, 1);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
