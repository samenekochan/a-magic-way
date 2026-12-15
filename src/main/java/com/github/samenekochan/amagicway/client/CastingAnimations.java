package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.config.HudConfig;
import com.github.samenekochan.amagicway.registry.ModAttachments;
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

    private static final ResourceLocation HOLD = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "holding_cast");

    private static final ResourceLocation RELEASE = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "casting_done");

    private static final class Release {
        int sequence = -1;
        int endTick;
        InteractionHand hand = InteractionHand.MAIN_HAND;
    }

    private CastingAnimations() {
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, 1500, player -> {
            // Cache per player, but refresh after a resource reload replaces the animation.
            Animation[] cached = new Animation[1];
            RawAnimation[] sequence = new RawAnimation[1];
            Release release = new Release();
            MirrorModifier mirror = new MirrorModifier();
            PlayerAnimationController controller = new PlayerAnimationController(player, (animation, state, setter) -> {
                // Read on updates so the client config can change without recreating the layer.
                animation.setFirstPersonFollowsCamera(HudConfig.FIRST_PERSON_ANIMATION.get());
                animation.setFirstPersonMode(HudConfig.FIRST_PERSON_ANIMATION.get()
                    ? FirstPersonMode.DISABLED : FirstPersonMode.THIRD_PERSON_MODEL);
                int holding = player.getData(ModAttachments.HOLDING_CAST);
                int sequenceId = player.getData(ModAttachments.CAST_RELEASE);
                if (sequenceId != release.sequence) {
                    // Initial tracking may include an old success. Only animate subsequent changes.
                    if (release.sequence != -1 && sequenceId != 0) {
                        release.hand = (sequenceId & 1) == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                        release.endTick = player.tickCount + 10;
                        animation.forceAnimationReset();
                    }
                    release.sequence = sequenceId;
                }
                boolean charging = CastingWeaponUse.isCastable(player);
                if (charging || holding != 0 || !player.isAlive() || player.isSpectator()
                        || !CastingWeaponUse.canUse(player.getItemInHand(release.hand)))
                    release.endTick = 0;
                boolean releasing = player.tickCount < release.endTick;
                if (holding == 0 && !charging && !releasing) {
                    // STOP preserves PAL's cached animation. Request a restart on the next use.
                    animation.forceAnimationReset();
                    return PlayState.STOP;
                }
                Animation current = PlayerAnimResources.getAnimation(releasing ? RELEASE : holding == 0 ? CAST : HOLD);
                if (current == null) {
                    animation.forceAnimationReset();
                    return PlayState.STOP;
                }
                mirror.enabled = (player.getMainArm() == HumanoidArm.LEFT) != (holding == 0
                    ? (releasing ? release.hand : player.getUsedItemHand()) == InteractionHand.OFF_HAND : holding == 2);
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
