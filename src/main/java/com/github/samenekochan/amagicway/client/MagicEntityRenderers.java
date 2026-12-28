package com.github.samenekochan.amagicway.client;

import java.util.Objects;
import com.github.samenekochan.amagicway.entity.ChargedSkeleton;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.NoopRenderer;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.registry.ModBlocks;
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
    public static void models(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional event) {
        event.register(MagicalSwordRenderer.MODEL);
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GUSTING_ARROW.get(), net.minecraft.client.renderer.entity.TippableArrowRenderer::new);
        event.registerEntityRenderer(ModEntities.MAGICAL_SWORD.get(), MagicalSwordRenderer::new);
        event.registerEntityRenderer(ModEntities.ICE_SCULPTURE.get(), IceSculptureRenderer::new);
        event.registerEntityRenderer(ModEntities.DECOY_OBELISK.get(), DecoyRenderer::new);
        event.registerEntityRenderer(ModEntities.SOUL_FRAGMENT.get(), SoulRenderer::new);
        event.registerEntityRenderer(ModEntities.TRAPPED_SOUL.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.CHARGED_SKELETON.get(), context -> new SkeletonRenderer<ChargedSkeleton>(context) {
            @Override
            public ResourceLocation getTextureLocation(ChargedSkeleton entity) {
                return ResourceLocation.fromNamespaceAndPath("amagicway", "textures/entity/magic/charged_skeleton.png");
            }
        });
        event.registerBlockEntityRenderer(Objects.requireNonNull(ModBlocks.FLOATING_BOOK.get()), FloatingBookRenderer::new);
        event.registerEntityRenderer(ModEntities.DIRT_WALL.get(), DirtWallRenderer::new);
        event.registerEntityRenderer(ModEntities.SOLID_ENTITY.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.BRIDGE_TILE.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.STEP_PLATFORM.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.LIGHT_SOURCE.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.ORB_DUMMY.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.MAGIC_ORB.get(), OrbRenderer::new);
        event.registerEntityRenderer(ModEntities.MAGIC_ICICLE.get(), IcicleRenderer::new);
        event.registerEntityRenderer(ModEntities.ICE_SPIKE.get(), IceSpikeRenderer::new);
        event.registerEntityRenderer(ModEntities.MUTATION_VINES.get(),
            context -> new SpellModelRenderer(context, "mutation_vines"));
        event.registerEntityRenderer(ModEntities.LEVIATHAN_AURA.get(),
            context -> new SpellModelRenderer(context, "leviathan_aura"));
        event.registerEntityRenderer(ModEntities.ANCOR.get(),
            context -> new SpellModelRenderer(context, "ancor"));
        event.registerEntityRenderer(ModEntities.CHARGED_ANCOR.get(),
            context -> new SpellModelRenderer(context, "charged_ancor"));
        event.registerEntityRenderer(ModEntities.ATOMIC_HOLE.get(),
            context -> new SpellModelRenderer(context, "atomic_hole"));
        event.registerEntityRenderer(ModEntities.MJOLNIR.get(),
            context -> new SpellModelRenderer(context, "mjolnir"));
        event.registerEntityRenderer(ModEntities.FIREFLIES_SOUL.get(),
            context -> new SpellModelRenderer(context, "fireflies_soul"));
        event.registerEntityRenderer(ModEntities.FIRE_OBELISK.get(),
            context -> new SpellModelRenderer(context, "fire_obelisk"));
        event.registerEntityRenderer(ModEntities.BUBBLE_TRAP.get(),
            context -> new SpellModelRenderer(context, "bubble_trap"));
        event.registerEntityRenderer(ModEntities.SMALL_BUBBLE.get(),
            context -> new SpellModelRenderer(context, "bubble_trap"));
        event.registerEntityRenderer(ModEntities.AEGIS_AURA.get(),
            context -> new SpellModelRenderer(context, "aegis_aura"));
        event.registerEntityRenderer(ModEntities.HEALING_TOTEM.get(),
            context -> new SpellModelRenderer(context, "healing_totem"));
        event.registerEntityRenderer(ModEntities.TENTACLE.get(),
            context -> new SpellModelRenderer(context, "tentacle"));
        event.registerEntityRenderer(ModEntities.ICE_CHUNK.get(),
            context -> new SpellModelRenderer(context, "ice_chunk"));
        event.registerEntityRenderer(ModEntities.TORNADO.get(), TornadoRenderer::new);
        event.registerEntityRenderer(ModEntities.THUNDER_EFFECT.get(), ThunderRenderer::new);
        event.registerEntityRenderer(ModEntities.FREEZE_EFFECT.get(), FreezeRenderer::new);
        // The original uses the vanilla fireball texture, billboard and scale two.
        event.registerEntityRenderer(Objects.requireNonNull(ModEntities.MAGIC_FIREBALL.get()),
            context -> new ThrownItemRenderer<>(context, 2, true));
    }
}
