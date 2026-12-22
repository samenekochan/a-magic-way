package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.client.SpellMarkers;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record PrivateMarkers(List<UUID> targets, int ticks, boolean souls) implements CustomPacketPayload {
    private static final Type<PrivateMarkers> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "private_markers"));

    @Override
    public Type<PrivateMarkers> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToClient(TYPE, StreamCodec.composite(
            UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list(256)), PrivateMarkers::targets,
            ByteBufCodecs.VAR_INT, PrivateMarkers::ticks, ByteBufCodecs.BOOL, PrivateMarkers::souls, PrivateMarkers::new),
            (packet, context) -> SpellMarkers.show(context.player(), packet));
    }

    static void show(ServerPlayer player, List<LivingEntity> targets, int ticks) {
        show(player, targets, ticks, false);
    }

    static void show(ServerPlayer player, List<LivingEntity> targets, int ticks, boolean souls) {
        for (int i = 0; i < targets.size(); i += 256) {
            var batch = targets.subList(i, Math.min(i + 256, targets.size()));
            PacketDistributor.sendToPlayer(player, new PrivateMarkers(batch.stream()
                .map(LivingEntity::getUUID).toList(), ticks, souls));
        }
    }
}
