package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.AMagicWay;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

// #anchor Input : Movement intent only. The server owns collision, timing and velocity.
@SuppressWarnings("null")
public record MovementSpellInput(byte keys) implements CustomPacketPayload {
    public static final int CLIMB = 1, JUMP = 2, STEP = 3, TRAIL = 4;
    public static final byte FORWARD = 1, BACK = 2, LEFT = 4, RIGHT = 8, JUMP_DOWN = 16;
    private static final Type<MovementSpellInput> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "movement_spell_input"));

    @Override
    public Type<MovementSpellInput> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, ByteBufCodecs.BYTE.map(MovementSpellInput::new, MovementSpellInput::keys),
            (message, context) -> {
                if (context.player() instanceof ServerPlayer player)
                    SpellSequence.movementInput(player, message.keys());
            });
    }
}
