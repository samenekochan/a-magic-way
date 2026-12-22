package com.github.samenekochan.amagicway.registry;

import java.util.Optional;
import com.github.samenekochan.amagicway.spell.MagicFreeze;
import net.minecraft.resources.ResourceLocation;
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

    // Local input and its server-side copy. Never persist a pressed key.
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> SELECTING = ATTACHMENTS
        .register("selecting", () -> AttachmentType.builder(() -> false).build());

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

    // Only the owner previews the accepted spell. Its ID changes at session boundaries.
    @SuppressWarnings("null")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<ResourceLocation>>> ACTIVE_SPELL =
        ATTACHMENTS.register("active_spell", () -> AttachmentType.builder(Optional::<ResourceLocation>empty)
            .sync((holder, recipient) -> holder == recipient, ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC)).build());

    // Sync the accepted spell's color once, not a particle packet every tick.
    @SuppressWarnings("null")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Color>> CASTING_COLOR = ATTACHMENTS
        .register("casting_color", () -> AttachmentType.builder(() -> Color.WHITE).sync(Color.STREAM_CODEC).build());

    // Nearby clients also need the server-approved animation state.
    @SuppressWarnings("null")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> CASTABLE = ATTACHMENTS
        .register("castable", () -> AttachmentType.builder(() -> false).sync(ByteBufCodecs.BOOL).build());

    // Request input changes only while a movement spell is running.
    @SuppressWarnings("null")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MOVEMENT_SPELL = ATTACHMENTS
        .register("movement_spell", () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());

    // One snapshot per application. Both sides derive the remaining severity from game time.
    @SuppressWarnings("null")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<MagicFreeze>> FREEZE = ATTACHMENTS
        .register("freeze", () -> AttachmentType.builder(() -> MagicFreeze.NONE).sync(MagicFreeze.STREAM_CODEC).build());

    // Observers also need the pose for third-person casting animations.
    @SuppressWarnings("null")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> SPELL_POSE = ATTACHMENTS
        .register("spell_pose", () -> AttachmentType.builder(() -> 0)
            .sync(ByteBufCodecs.VAR_INT).build());

    // 0 idle, 1 main hand, 2 off hand. Holding continues after the use key is released.
    @SuppressWarnings("null")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> HOLDING_CAST = ATTACHMENTS
        .register("holding_cast", () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());

    // Success sequence for the caster and tracking players; bit zero records which hand cast the spell.
    @SuppressWarnings("null")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> CAST_RELEASE = ATTACHMENTS
        .register("cast_release", () -> AttachmentType.builder(() -> 0)
            .sync(ByteBufCodecs.VAR_INT).build());

    private ModAttachments() {
    }
}
