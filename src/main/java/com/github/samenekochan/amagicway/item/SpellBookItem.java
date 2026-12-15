package com.github.samenekochan.amagicway.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

// #anchor Spell Books : Offhand equipment
@SuppressWarnings("null")
public final class SpellBookItem extends Item implements Equipable {
    public SpellBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.OFFHAND;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (hand == InteractionHand.OFF_HAND)
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        return swapWithEquipmentSlot(this, level, player, hand);
    }
}
