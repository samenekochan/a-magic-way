package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.config.HudConfig;
import com.github.samenekochan.amagicway.item.CastingWeaponUse;
import com.zigythebird.playeranim.animation.PlayerAnimResources;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.RawAnimation;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.zigythebird.playeranimcore.enums.PlayState;
import com.zigythebird.playeranimcore.animation.layered.modifier.MirrorModifier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

// #anchor Client : Casting Animation Layer
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class CastingAnimations {
    private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "casting");
    private static final ResourceLocation CAST = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "casting");

    private CastingAnimations() {
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, 1500, player -> {
            // Cache per player, but refresh after a resource reload replaces the animation.
            Animation[] cached = new Animation[1];
            RawAnimation[] sequence = new RawAnimation[1];
            MirrorModifier mirror = new MirrorModifier();
            PlayerAnimationController controller = new PlayerAnimationController(player, (animation, state, setter) -> {
                // Read on updates so the client config can change without recreating the layer.
                animation.setFirstPersonFollowsCamera(HudConfig.FIRST_PERSON_ANIMATION.get());
                animation.setFirstPersonMode(HudConfig.FIRST_PERSON_ANIMATION.get()
                    ? FirstPersonMode.DISABLED : FirstPersonMode.THIRD_PERSON_MODEL);
                if (!CastingWeaponUse.isCastable(player)) {
                    // STOP preserves PAL's cached animation. Request a restart on the next use.
                    animation.forceAnimationReset();
                    return PlayState.STOP;
                }
                Animation current = PlayerAnimResources.getAnimation(CAST);
                if (current == null) {
                    animation.forceAnimationReset();
                    return PlayState.STOP;
                }
                mirror.enabled = (player.getMainArm() == HumanoidArm.LEFT) != (player
                    .getUsedItemHand() == InteractionHand.OFF_HAND);
                if (cached[0] != current) {
                    cached[0] = current;
                    sequence[0] = RawAnimation.begin().then(current, Animation.LoopType.HOLD_ON_LAST_FRAME);
                    // Resource reloads must restart playback even if PAL considers the data equal.
                    animation.forceAnimationReset();
                }
                return setter.setAnimation(sequence[0]);
            });
            controller.setFirstPersonMode(HudConfig.FIRST_PERSON_ANIMATION.get()
                ? FirstPersonMode.DISABLED : FirstPersonMode.THIRD_PERSON_MODEL);
            controller.setFirstPersonFollowsCamera(HudConfig.FIRST_PERSON_ANIMATION.get());
            controller.setFirstPersonConfiguration(new FirstPersonConfiguration(true, true, true, true));
            controller.setFirstPersonTransitionLength(3);
            // Read the mirrored body rotation when compensating the head direction.
            controller.addModifierLast(new CastingHeadLookModifier(player));
            controller.addModifierLast(mirror);
            return controller;
        }));
    }
}
