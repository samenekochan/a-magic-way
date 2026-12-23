package com.github.samenekochan.amagicway.spell;

import java.util.Map;
import javax.annotation.Nonnull;
import com.github.samenekochan.amagicway.AMagicWay;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

// #anchor Casting : Original Particle Schedule And Colors
/**
 * Common presentation data only; rendering and Particle Storm stay client-side.
 */
public final class CastingParticles {
    @SuppressWarnings("null")
    public static final DeferredRegister<ParticleType<?>> TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE,
        AMagicWay.MODID);
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> VOID_IMPACT =
        TYPES.register("void_magic_cast_impact", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> EARTH_SMOKE =
        TYPES.register("earth_magic_effect", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> THUNDER_IMPACT =
        TYPES.register("thunder_effect", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WATER_BOMB =
        TYPES.register("water_bomb", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FIRE_IMPACT =
        TYPES.register("fire_impact", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WIND_MAGIC_EFFECT =
        TYPES.register("wind_magic_effect", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLOOD_SLASH =
        TYPES.register("blood_slash", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BURNING_SLASH =
        TYPES.register("burning_slash", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLOOD_SURGE =
        TYPES.register("blood_surge", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLOOD_TRAIL =
        TYPES.register("blood_trail", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LIGHTNING_SHAKE =
        TYPES.register("lightning_shake", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> METEOR_WAVE =
        TYPES.register("meteor_wave", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> METEOR_END =
        TYPES.register("meteor_end", () -> new SimpleParticleType(true));

    public record Color(float red, float green, float blue, float alpha) {
        public static final Color WHITE = new Color(1, 1, 1, 0.3F);

        @SuppressWarnings("null") // Built-in codecs and decoded arguments are non-null.
        public static final StreamCodec<RegistryFriendlyByteBuf, Color> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, Color::red, ByteBufCodecs.FLOAT, Color::green, ByteBufCodecs.FLOAT, Color::blue,
            ByteBufCodecs.FLOAT, Color::alpha, Color::new);

        public Color {
            if (!channel(red) || !channel(green) || !channel(blue) || !channel(alpha))
                throw new IllegalArgumentException("Invalid casting particle color");
        }

        private static boolean channel(float value) {
            return Float.isFinite(value) && value >= 0 && value <= 1;
        }
    }

    public enum Effect {
        SPELL_PARTICLE("spell_particle", 2), SPELL_CIRCLE("spell_circle", 4),
        CASTING_EFFECT_PARTICLE("casting_effect_particle", 4), SPELL_TRAIL("spell_trail", 10),
        SPELL_LIGHT("spell_light", 1);

        private final ResourceLocation id;
        private final int interval;

        Effect(@Nonnull String path, int interval) {
            id = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, path);
            this.interval = interval;
        }

        @Nonnull
        @SuppressWarnings("null")
        public ResourceLocation id() {
            return id;
        }

        public boolean emits(int chargeTicks, long worldTick) {
            return chargeTicks > 3 && worldTick % interval == 0;
        }
    }

    private static final Map<String, Color> COLORS = Map.of(
        "nature", new Color(0.5F, 0.6F, 0.44F, 0.3F),
        "fire", new Color(1, 0.4F, 0.04F, 0.3F),
        "void", new Color(0.5F, 0.25F, 0.8F, 0.3F),
        "dark", new Color(0.35F, 0.25F, 0.35F, 0.3F),
        "water", new Color(0.15F, 0.75F, 1, 0.3F),
        "thunder", new Color(0.15F, 1, 0.8F, 0.3F),
        "wind", new Color(0.45F, 1, 0.52F, 0.3F),
        "light", new Color(1, 0.85F, 0.53F, 0.3F),
        "ice", new Color(0.7F, 0.92F, 1, 0.3F));

    public static final Map<SpellCircle, DeferredHolder<ParticleType<?>, SimpleParticleType>> CIRCLES =
        java.util.Arrays.stream(SpellCircle.values()).collect(java.util.stream.Collectors.toUnmodifiableMap(
            circle -> circle, circle -> TYPES.register(circle.id(), () -> new SimpleParticleType(false))));

    public static final Map<SpellEffect, DeferredHolder<ParticleType<?>, SimpleParticleType>> EFFECTS =
        java.util.Arrays.stream(SpellEffect.values()).collect(java.util.stream.Collectors.toUnmodifiableMap(
            effect -> effect, effect -> TYPES.register(effect.id(), () -> new SimpleParticleType(false))));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> TNT_RING =
        TYPES.register("tnt_ring", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLOOD_LINK =
        TYPES.register("blood_link", () -> new SimpleParticleType(false));

    private CastingParticles() {
    }

    /**
     * Original priority: the first recognized element in the spell's attributes.
     */
    public static Color color(SpellDefinition spell) {
        for (String attribute : spell.attributes()) {
            var color = COLORS.get(attribute);
            if (color != null)
                return color;
        }
        return Color.WHITE;
    }
}
