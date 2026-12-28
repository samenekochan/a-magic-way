package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.spell.SelectionInput;
import com.github.samenekochan.amagicway.spell.MovementSpellInput;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
@SuppressWarnings("null")
public final class SpellKeys {
    public static final KeyMapping SELECT = new KeyMapping("key.amw.select_spell", KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_SHIFT, "key.categories.amw");

    private static byte lastKeys;
    private static boolean jumpHeld;

    private SpellKeys() {}

    @SubscribeEvent
    public static void movement(MovementInputUpdateEvent event) {
        var client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || event.getEntity() != player)
            return;
        int mode = player.getData(ModAttachments.MOVEMENT_SPELL);
        var input = event.getInput();
        byte keys = 0;
        if (mode == MovementSpellInput.CLIMB) {
            if (input.forwardImpulse > 0) keys |= MovementSpellInput.FORWARD;
            if (input.forwardImpulse < 0) keys |= MovementSpellInput.BACK;
            if (input.leftImpulse > 0) keys |= MovementSpellInput.LEFT;
            if (input.leftImpulse < 0) keys |= MovementSpellInput.RIGHT;
        }
        boolean jumping = input.jumping && client.options.keyJump.isDown();
        // Vanilla handles the first jump. Holding it into the air must not trigger a second one.
        if (mode == MovementSpellInput.JUMP && jumping
                && (lastKeys == MovementSpellInput.JUMP_DOWN || (!jumpHeld && !player.onGround())))
            keys = MovementSpellInput.JUMP_DOWN;
        if ((mode == MovementSpellInput.STEP || mode == MovementSpellInput.TRAIL) && jumping)
            keys = MovementSpellInput.JUMP_DOWN;
        jumpHeld = jumping;
        if (mode != 0 && keys != lastKeys)
            PacketDistributor.sendToServer(new MovementSpellInput(keys));
        lastKeys = keys;
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(SELECT);
    }

    @SubscribeEvent
    public static void beforeUse(ClientTickEvent.Pre event) {
        var client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || client.getConnection() == null)
            return;
        boolean pressed = client.isWindowActive() && SELECT.isDown();
        var previous = player.getExistingDataOrNull(ModAttachments.SELECTING.get());
        if (previous == null || previous != pressed) {
            player.setData(ModAttachments.SELECTING, pressed);
            PacketDistributor.sendToServer(new SelectionInput(pressed));
        }
    }
}
