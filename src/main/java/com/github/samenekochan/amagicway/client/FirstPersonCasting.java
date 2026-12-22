package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.spell.SelectionInput;
import com.github.samenekochan.amagicway.spell.SpellPose;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.config.HudConfig;
import com.github.samenekochan.amagicway.item.CastingWeaponUse;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

// #anchor Client : Independent First-Person Casting
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class FirstPersonCasting {
    private static LocalPlayer owner;
    private static int lastRelease;
    private static int aimTicks;
    private static int previousAimTicks;
    private static InteractionHand aimHand = InteractionHand.MAIN_HAND;
    private static int holdStart = -1;
    private static int chargeStart = -1;
    private static int releaseStart = -1;
    private static InteractionHand hand = InteractionHand.MAIN_HAND;
    private static ItemStack weapon = ItemStack.EMPTY;

    private FirstPersonCasting() {
    }

    @SubscribeEvent
    public static void resources(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(FirstPersonRigResources.INSTANCE);
    }

    @SubscribeEvent
    @SuppressWarnings("null") // Attachment defaults are non-null; hand is always initialized.
    public static void tick(ClientTickEvent.Post event) {
        var player = Minecraft.getInstance().player;
        if (player != owner) {
            owner = player;
            aimTicks = previousAimTicks = 0;
            holdStart = -1;
            lastRelease = player == null ? 0 : player.getData(ModAttachments.CAST_RELEASE);
            chargeStart = releaseStart = -1;
            weapon = ItemStack.EMPTY;
        }
        if (player == null)
            return;
        int released = player.getData(ModAttachments.CAST_RELEASE);
        boolean enabled = HudConfig.FIRST_PERSON_ANIMATION.get();
        if (released != lastRelease && enabled && player.isAlive() && !player.isSpectator()) {
            hand = (released & 1) == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            // Durability sync may replace the client stack object after a successful cast.
            // A broken weapon or a different item must not inherit the recoil.
            var held = player.getItemInHand(hand);
            if (!held.isEmpty() && ItemStack.isSameItem(held, weapon)) {
                weapon = held;
                releaseStart = player.tickCount;
            }
        }
        lastRelease = released;
        if (!enabled || !player.isAlive() || player.isSpectator()) {
            holdStart = chargeStart = releaseStart = -1;
            weapon = ItemStack.EMPTY;
            return;
        }
        // Ease queued shots into a steady aim without restarting the charge or release clips.
        int poseValue = player.getData(ModAttachments.SPELL_POSE);
        var poseHand = poseValue < 0 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        previousAimTicks = aimTicks;
        if (SpellPose.read(poseValue, poseHand) == SpellPose.INTERACT && player.isUsingItem()
                && player.getUsedItemHand() == poseHand && !SelectionInput.down(player)) {
            aimHand = poseHand;
            aimTicks = Math.min(3, aimTicks + 1);
            releaseStart = -1;
        } else {
            aimTicks = Math.max(0, aimTicks - 1);
        }
        int holding = player.getData(ModAttachments.HOLDING_CAST);
        if (holding != 0) {
            if (holdStart < 0)
                holdStart = player.tickCount;
            hand = holding == 1 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            weapon = player.getItemInHand(hand);
            chargeStart = releaseStart = -1;
            return;
        }
        holdStart = -1;
        if (CastingWeaponUse.isCastable(player)) {
            if (chargeStart < 0 || player.getUseItem() != weapon || player.getUsedItemHand() != hand) {
                chargeStart = player.tickCount;
                hand = player.getUsedItemHand();
                weapon = player.getUseItem();
            }
            releaseStart = -1;
        } else {
            chargeStart = -1;
        }
        if (player.getItemInHand(hand) != weapon || SelectionInput.down(player))
            chargeStart = releaseStart = -1;
    }

    @SubscribeEvent
    @SuppressWarnings("null") // Vanilla event and player factories supply non-null render arguments.
    public static void render(RenderHandEvent event) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (!HudConfig.FIRST_PERSON_ANIMATION.get() || player == null || player != owner)
            return;
        var held = player.getItemInHand(event.getHand());
        if (!CastingWeaponUse.canUse(held))
            return;
        // Idle, charge and release use the same source rig. Returning to Java's
        // different held pose at either endpoint would cause a visible jump.
        String clip = null;
        double seconds = 0;
        boolean activeHand = event.getHand() == hand && held == weapon;
        var pose = SpellPose.read(player.getData(ModAttachments.SPELL_POSE), event.getHand());
        if (event.getHand() == aimHand && (aimTicks > 0 || previousAimTicks > 0)
                && (pose == SpellPose.INTERACT || pose == SpellPose.NONE && releaseStart < 0 && chargeStart < 0 && holdStart < 0)) {
            float amount = (previousAimTicks + (aimTicks - previousAimTicks) * event.getPartialTick()) / 3f;
            int side = (player.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT)
                != (aimHand == InteractionHand.OFF_HAND) ? -1 : 1;
            var matrices = event.getPoseStack();
            matrices.pushPose();
            try {
                matrices.translate(-side * .075f * amount, .035f * amount, -.06f * amount);
                FirstPersonRigResources.INSTANCE.draw(event, player, held, null, 0);
            } finally {
                matrices.popPose();
            }
            return;
        }
        if (pose != SpellPose.NONE && pose != SpellPose.INTERACT && !SelectionInput.down(player)) {
            clip = pose == SpellPose.RISE ? BedrockItemAnimation.RISE : BedrockItemAnimation.PULL;
        } else if (activeHand && holdStart >= 0) {
            clip = BedrockItemAnimation.HOLD;
            seconds = (player.tickCount - holdStart + event.getPartialTick()) / 20.0;
        } else if (activeHand && chargeStart >= 0 && CastingWeaponUse.isCastable(player)) {
            clip = BedrockItemAnimation.CAST;
            seconds = (player.tickCount - chargeStart + event.getPartialTick()) / 20.0;
        } else if (activeHand && releaseStart >= 0) {
            seconds = (player.tickCount - releaseStart + event.getPartialTick()) / 20.0;
            if (seconds < FirstPersonRigResources.INSTANCE.releaseDuration())
                clip = BedrockItemAnimation.RELEASE;
        }
        FirstPersonRigResources.INSTANCE.draw(event, player, held, clip, seconds);
    }
}
