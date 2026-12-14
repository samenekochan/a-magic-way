package com.github.samenekochan.amagicway.client.item;

import javax.annotation.Nonnull;
import java.util.List;
import com.github.samenekochan.amagicway.AMagicWay;
import com.mojang.logging.LogUtils;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

// #anchor Client : Animated Staff Models
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class StaffItemModels {
    private static final List<String> ANIMATED = List.of("amethyst_staff", "satanic_staff");

    private StaffItemModels() {
    }

    @Nonnull
    @SuppressWarnings("null") // Minecraft factories always return an identifier.
    private static ModelResourceLocation part(String item, String layer) {
        return ModelResourceLocation
            .standalone(ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "item/" + item + "_" + layer));
    }

    @SubscribeEvent
    public static void register(ModelEvent.RegisterAdditional event) {
        for (String item : ANIMATED) {
            event.register(part(item, "base"));
            event.register(part(item, "crystal"));
        }
    }

    @SubscribeEvent
    @SuppressWarnings("null") // Registry identifiers and the fixed staff list are non-null.
    public static void bake(ModelEvent.ModifyBakingResult event) {
        for (String item : ANIMATED) {
            var id = ModelResourceLocation.inventory(ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, item));
            var icon = event.getModels().get(id);
            var base = event.getModels().get(part(item, "base"));
            var crystal = event.getModels().get(part(item, "crystal"));
            if (icon == null || base == null || crystal == null) {
                LogUtils.getLogger().warn("Animated staff model {} is incomplete; keeping its static model", item);
                continue;
            }
            event.getModels().put(id,
                new AnimatedStaffModel(icon, base, crystal, item.equals("amethyst_staff") ? 17F / 20 : 14.5F / 20,
                    item.equals("amethyst_staff") ? 1 - 3F / 20 : 1 - 5.5F / 20));
        }
    }

    @SubscribeEvent
    public static void modelsReloaded(ModelEvent.BakingCompleted event) {
        StaffAnimationClock.clear();
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        StaffAnimationClock.clear();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        StaffAnimationClock.prune();
    }
}
