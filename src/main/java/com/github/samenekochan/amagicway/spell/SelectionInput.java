package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

// #anchor Input : Only the modifier state crosses the network. The menu still validates every choice.
@SuppressWarnings("null")
public record SelectionInput(boolean pressed) implements CustomPacketPayload {
    private static final Type<SelectionInput> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(
        AMagicWay.MODID, "selection_input"));

    @Override
    public Type<SelectionInput> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, ByteBufCodecs.BOOL.map(SelectionInput::new, SelectionInput::pressed),
            (message, context) -> context.player().setData(ModAttachments.SELECTING, message.pressed()));
    }

    public static boolean down(LivingEntity player) {
        var input = player.getExistingDataOrNull(ModAttachments.SELECTING.get());
        // Players without a keyboard input provider retain the original sneak-use gesture.
        return input == null ? player.isShiftKeyDown() : input;
    }
}
