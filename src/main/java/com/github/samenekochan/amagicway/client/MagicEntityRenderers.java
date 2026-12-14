package com.github.samenekochan.amagicway.client;

import java.util.Objects;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

// #anchor Client : Magic Entity Renderers
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class MagicEntityRenderers {
    private MagicEntityRenderers() {
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        // The original uses the vanilla fireball texture, billboard and scale two.
        event.registerEntityRenderer(Objects.requireNonNull(ModEntities.MAGIC_FIREBALL.get()),
            context -> new ThrownItemRenderer<>(context, 2, true));
    }
}
