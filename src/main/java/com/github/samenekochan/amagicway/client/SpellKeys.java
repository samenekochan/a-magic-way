package com.github.samenekochan.amagicway.client;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.spell.SelectionInput;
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

    private SpellKeys() {}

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
