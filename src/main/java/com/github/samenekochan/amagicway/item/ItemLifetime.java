package com.github.samenekochan.amagicway.item;

import com.github.samenekochan.amagicway.AMagicWay;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
@SuppressWarnings("null")
public final class ItemLifetime {
    public static final TagKey<Item> DOES_NOT_DESPAWN = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "does_not_despawn"));

    @SubscribeEvent
    public static void onExpire(ItemExpireEvent event) {
        var entity = event.getEntity();
        // ItemEntity.makeFakeItem() uses an infinite pickup delay and expires on its first tick.
        if (entity.pickupDelay != Short.MAX_VALUE && entity.getItem().is(DOES_NOT_DESPAWN))
            entity.setUnlimitedLifetime();
    }

    private ItemLifetime() {
    }
}
