package com.github.samenekochan.amagicway.registry;

import com.github.samenekochan.amagicway.AMagicWay;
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

    private ModAttachments() {
    }
}
