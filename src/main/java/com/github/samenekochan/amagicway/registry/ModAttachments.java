package com.github.samenekochan.amagicway.registry;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.soul.CastingHudState;
import com.github.samenekochan.amagicway.spell.CastingParticles.Color;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    // #anchor Registry : Player Data
    @SuppressWarnings("null") // NeoForge's built-in registry is initialized before this registration.
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister
        .create(NeoForgeRegistries.ATTACHMENT_TYPES, AMagicWay.MODID);

    // #anchor Attachment : Current Soul
    // Persist across logout; reset on death, matching the original. Only sync to
    // its owner.
    @SuppressWarnings("null") // Codec and stream codec constants are initialized static values.
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Double>> SOUL = ATTACHMENTS.register("soul",
        () -> AttachmentType.builder(() -> 0.0).serialize(Codec.DOUBLE)
            .sync((holder, recipient) -> holder == recipient, ByteBufCodecs.DOUBLE).build());

    // #anchor Attachment : Server Casting Display State
    @SuppressWarnings("null") // The stream codec is an initialized constant.
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CastingHudState>> CASTING_HUD = ATTACHMENTS
        .register("casting_hud", () -> AttachmentType.builder(() -> CastingHudState.IDLE)
            .sync((holder, recipient) -> holder == recipient, CastingHudState.STREAM_CODEC).build());

    // Sync the accepted spell's color once, not a particle packet every tick.
    @SuppressWarnings("null")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Color>> CASTING_COLOR = ATTACHMENTS
        .register("casting_color", () -> AttachmentType.builder(() -> Color.WHITE).sync(Color.STREAM_CODEC).build());

    // Nearby clients also need the server-approved animation state.
    @SuppressWarnings("null")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> CASTABLE = ATTACHMENTS
        .register("castable", () -> AttachmentType.builder(() -> false).sync(ByteBufCodecs.BOOL).build());

    // Owner-only success sequence; bit zero records which hand cast the spell.
    @SuppressWarnings("null")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> CAST_RELEASE = ATTACHMENTS
        .register("cast_release", () -> AttachmentType.builder(() -> 0)
            .sync((holder, recipient) -> holder == recipient, ByteBufCodecs.VAR_INT).build());

    private ModAttachments() {
    }
}
