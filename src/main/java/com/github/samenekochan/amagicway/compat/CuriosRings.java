package com.github.samenekochan.amagicway.compat;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModItems;
import com.github.samenekochan.amagicway.table.AttributeUpgrade;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

// #anchor Curios : Loaded only when Curios is present
public final class CuriosRings {
    private CuriosRings() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CuriosRings::modifiers);
    }

    public static boolean hasSoulCatcher(ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player)
            .map(inventory -> inventory.isEquipped(ModItems.SOUL_CATCHER_RING.get())).orElse(false);
    }

    private static void modifiers(CurioAttributeModifierEvent event) {
        var stack = event.getItemStack();
        var slot = event.getSlotContext();
        if (!stack.is(ModItems.RINGS) || slot == null || slot.cosmetic())
            return;
        // The same slot must yield the same ID when Curios removes the modifiers.
        var key = event.getId();
        for (var upgrade : AttributeUpgrade.ALL) {
            int amount = upgrade.allocated(stack);
            if (amount <= 0)
                continue;
            var id = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID,
                "upgrade/curios/" + key.getNamespace() + "/" + key.getPath() + "/" + upgrade.name());
            event.addModifier(upgrade.attribute(), new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }
}
