package com.github.samenekochan.amagicway.client.hud;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.config.HudConfig;
import com.github.samenekochan.amagicway.item.CastingWeaponUse;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

// #anchor Client : Magic HUD Registration
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class MagicHud {
    private MagicHud() {
    }

    @SubscribeEvent
    @SuppressWarnings("null") // Factory IDs and registered layer constants are non-null.
    public static void layers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.AIR_LEVEL,
            ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "magic_hud"), (graphics, delta) -> {
                Minecraft minecraft = Minecraft.getInstance();
                var player = minecraft.player;
                if (!HudConfig.ENABLED.get() || player == null || minecraft.level == null || minecraft.options.hideGui
                    || player.isSpectator())
                    return;
                MagicHudModel model = MagicHudModel.read(player);
                boolean magicEquipment = model.hasBook() || CastingWeaponUse.canUse(player.getMainHandItem())
                    || CastingWeaponUse.canUse(player.getOffhandItem());
                double time = minecraft.level.getGameTime() + delta.getGameTimeDeltaPartialTick(false);
                MagicHudRenderer.render(graphics, minecraft.font, model, time,
                    !player.isPassenger() && (HudConfig.SOUL_WHEN_INACTIVE.get() || magicEquipment));
            });
    }

    @SubscribeEvent
    public static void resources(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(SpellDisplays.INSTANCE);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ModList.get().getModContainerById(AMagicWay.MODID).orElseThrow()
            .registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new));
    }
}
