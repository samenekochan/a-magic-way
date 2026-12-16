package com.github.samenekochan.amagicway.entity;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.compat.CuriosRings;
import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
@SuppressWarnings("null")
public final class WorldMagic {
    private WorldMagic() {}

    @SubscribeEvent
    public static void charge(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractSkeleton mob) || mob.level().isClientSide
                || !event.getSource().is(DamageTypeTags.IS_LIGHTNING) || event.getNewDamage() <= 0)
            return;
        var type = mob.getType();
        if ((type == EntityType.SKELETON || type == EntityType.STRAY || type == EntityType.BOGGED)
                && mob.getRandom().nextFloat() < .4F) {
            var charged = mob.convertTo(ModEntities.CHARGED_SKELETON.get(), false);
            if (charged != null)
                charged.setItemSlot(EquipmentSlot.MAINHAND, Items.BOW.getDefaultInstance());
        }
    }

    @SubscribeEvent
    public static void collect(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || !(event.getEntity().level() instanceof ServerLevel level)
                || event.getEntity().getType().is(EntityTypeTags.UNDEAD)
                || !hasSoulCatcher(player))
            return;
        var soul = ModEntities.SOUL_FRAGMENT.get().create(level);
        if (soul != null) {
            soul.setPos(event.getEntity().position());
            level.addFreshEntity(soul);
        }
    }

    private static boolean hasSoulCatcher(ServerPlayer player) {
        return AMagicWay.HAS_CURIOS ? CuriosRings.hasSoulCatcher(player)
            : player.isHolding(ModItems.SOUL_CATCHER_RING.get());
    }

    @SubscribeEvent
    public static void bottle(PlayerInteractEvent.RightClickItem event) {
        if (!event.getItemStack().is(Items.GLASS_BOTTLE))
            return;
        var player = event.getEntity();
        var eye = player.getEyePosition();
        var end = player.pick(6, 1, false).getLocation();
        var hit = ProjectileUtil.getEntityHitResult(player, eye, end,
            player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1),
            entity -> entity instanceof Monster && entity.isPickable(), eye.distanceToSqr(end));
        if (hit == null || !(hit.getEntity() instanceof ChargedSkeleton
                || hit.getEntity() instanceof Creeper creeper && creeper.isPowered()))
            return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (player instanceof ServerPlayer && player.getRandom().nextFloat() < .2F)
            player.setItemInHand(event.getHand(), ItemUtils.createFilledResult(event.getItemStack(), player,
                ModItems.INFUSED_ELECTRO_BOTTLE.toStack()));
    }
}
