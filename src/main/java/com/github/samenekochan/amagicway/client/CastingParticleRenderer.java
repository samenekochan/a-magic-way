package com.github.samenekochan.amagicway.client;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.CastingWeaponUse;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.spell.CastingParticles;
import com.github.samenekochan.amagicway.spell.CastingParticles.Color;
import com.github.samenekochan.amagicway.spell.SpellEffect;
import com.github.samenekochan.amagicway.spell.CastingParticles.Effect;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.ParticleStatus;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import org.mesdag.particlestorm.data.molang.compiler.value.Variable;
import org.mesdag.particlestorm.particle.MolangParticleEngine;
import org.mesdag.particlestorm.particle.ParticleEmitter;
import org.mesdag.particlestorm.particle.attach.PresetVarsParticleEmitter;

// #anchor Client : Server-Approved Casting Particles
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class CastingParticleRenderer {
    // The source emitters declare one-second active_time. A script trigger
    // gets one cycle; do not leave a new infinite emitter behind on every tick.
    private static final int EMITTER_TICKS = 20;
    private static final int MAX_EMITTERS = 2048;
    private static final double RANGE_SQUARED = 64 * 64;
    private static final Map<UUID, Integer> CHARGES = new HashMap<>();
    private static final Set<ResourceLocation> REPORTED = new HashSet<>();
    private static final ArrayDeque<Emission> EMISSIONS = new ArrayDeque<>();
    @Nullable
    private static ClientLevel level;
    private static long lastWorldTick = Long.MIN_VALUE;

    private record Emission(ParticleEmitter emitter, long expiresAt) {
    }

    private CastingParticleRenderer() {
    }

    @SubscribeEvent
    @SuppressWarnings("null")
    public static void registerImpacts(RegisterParticleProvidersEvent event) {
        SlashParticle.register(event);
        CircleParticle.register(event);
        CastingParticles.EFFECTS.forEach((effect, type) -> event.registerSpecial(type.get(),
            (particle, world, x, y, z, dx, dy, dz) -> {
                if (effect == SpellEffect.DRAGON_BREATH_TRAIL) {
                    breathParticle(x, y, z, .005, 6, .45F);
                    return null;
                }
                if (effect == SpellEffect.DRAGON_BREATH_CLOUD)
                    return new DragonBreathCloud(world, x, y, z);
                var location = new Vec3(x, y, z);
                var ray = new Vec3(dx, dy, dz);
                if (effect == SpellEffect.BRIDGE_BOX || effect == SpellEffect.LAVA_BOX
                        || effect == SpellEffect.WALL_BOX || effect == SpellEffect.UNDEAD_BOX) {
                    spellBoxes(world, effect, location.add(0, .01, 0), dy);
                    return null;
                }
                if (effect == SpellEffect.BURNING_ZONE) {
                    var face = CastingParticles.EFFECTS.get(SpellEffect.AREA_BOX).getId();
                    spawnBox(world, face, location, new Vec3(4, 2, 15), new Color(.51F, .08F, .26F, .85F));
                    spawnBox(world, face, location, new Vec3(3.95, 1.5, 15), new Color(.95F, .8F, .38F, .6F));
                    spawnBox(world, face, location, new Vec3(3.85, 1, 15), new Color(.95F, .86F, .72F, .3F));
                    return null;
                }
                if (effect == SpellEffect.AREA_BOX) {
                    spawnBox(world, type.getId(), location, ray);
                    return null;
                }
                var tint = switch (effect) {
                    case CAST_INLINE_GUIDE -> new Color(.05F, .51F, 1, 1);
                    case FLOOR_SMOKE -> dy >= 0 ? new Color(.4F, .84F, .45F, 1) : new Color(.7F, .083F, .05F, 1);
                    case MAGIC_SWIRL -> dx == 5 && dy == .4F ? new Color(.71F, .29F, .05F, 1)
                        : ray.y == .4F ? new Color(.65F, 1, .75F, 1) : ray.lengthSqr() > 0
                        ? new Color(.93F, .86F, .12F, .5F) : new Color(.49F, .91F, .4F, 1);
                    case AREA_CIRCLE_BLAST -> dz > 0 ? new Color(.9F, .86F, 1, .5F)
                        : dz < 0 ? new Color(.71F, .29F, .05F, .5F) : new Color(1, 1, 1, .5F);
                    case WIND_CIRCLE_EFFECT -> {
                        // Looking down the shaft stacks many circles over the crosshair.
                        var camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                        double side = camera.subtract(location).cross(ray.normalize()).length();
                        float alpha = (float) (.095 + .35 * Math.min(1, side / 4));
                        yield new Color(.76F, .93F, 1, alpha);
                    }
                    case HEALING_LINK -> new Color(.08F, .72F, .55F, 1);
                    case POTION_EFFECT -> new Color(.43F, 1, .73F, 1);
                    default -> Color.WHITE;
                };
                var variables = switch (effect) {
                    case CAST_INLINE_GUIDE -> vector("ray", ray);
                    case FLOOR_SMOKE -> vector("modifier", new Vec3(dx, Math.abs(dy), dz));
                    case AREA_CIRCLE_BLAST -> vector("data", new Vec3(dz != 0 ? dx : 3, dy > 0 ? dy : .9, 0));
                    case WIND_CIRCLE_EFFECT -> java.util.stream.Stream.of(
                            new Variable[] { new Variable("variable.size", 5), new Variable("variable.time", 1) },
                            vector("direction", ray))
                        .flatMap(java.util.Arrays::stream).toArray(Variable[]::new);
                    case TENTACLE_SHADOW -> new Variable[] { new Variable("variable.duration", 5) };
                    case FIRE_LAND_CIRCLE -> new Variable[] { new Variable("variable.scale", 4) };
                    case WATER_FOUNTAIN -> vector("modifier", new Vec3(10, 2, 10));
                    case MAGIC_SWIRL -> vector("modifier", ray.lengthSqr() > 0 ? ray : new Vec3(4, .4, 0));
                    case HEALING_LINK -> vector("ray", ray);
                    case SPREADING_PARTICLE -> java.util.stream.Stream.of(
                            new Variable[] { new Variable("variable.spread_curve", 1) },
                            vector("duration_speed_density", new Vec3(3, 2, 3)),
                            vector("direction", ray), vector("offset_and_size", new Vec3(0, 0, .1)),
                            vector("gap_and_frame", new Vec3(8, 0, 7)))
                        .flatMap(java.util.Arrays::stream).toArray(Variable[]::new);
                    case ENTANGLED -> vector("range_and_density", ray);
                    case POTION_EFFECT -> vector("size_density_and_duration", ray);
                    case FIRE_BREATH_EFFECT, FROSTBITE, BLAST_FORCE_EFFECT, LIGHT_BEAM_EFFECT -> direction(ray);
                    default -> new Variable[0];
                };
                spawn(world, type.getId(), location, tint, world.getGameTime(), variables);
                return null;
            }));
        event.registerSpriteSet(CastingParticles.EARTH_SMOKE.get(), sprites ->
            (type, world, x, y, z, dx, dy, dz) -> new EarthSmokeParticle(world, sprites, x, y, z, dx));
        for (var particle : java.util.List.of(CastingParticles.WATER_BOMB, CastingParticles.FIRE_IMPACT,
                CastingParticles.WIND_MAGIC_EFFECT)) {
            event.registerSpecial(particle.get(), (type, world, x, y, z, dx, dy, dz) -> {
                spawn(world, particle.getId(), new Vec3(x, y, z), Color.WHITE, world.getGameTime());
                return null;
            });
        }
        event.registerSpecial(CastingParticles.BLOOD_LINK.get(), (type, world, x, y, z, dx, dy, dz) -> {
            spawn(world, CastingParticles.EFFECTS.get(SpellEffect.HEALING_LINK).getId(),
                new Vec3(x, y, z), new Color(.58F, .08F, 0, 1), world.getGameTime(),
                vector("ray", new Vec3(dx, dy, dz)));
            return null;
        });
        event.registerSpecial(CastingParticles.TNT_RING.get(), (type, world, x, y, z, dx, dy, dz) -> {
            spawn(world, CastingParticles.EFFECTS.get(SpellEffect.AREA_CIRCLE_BLAST).getId(),
                new Vec3(x, y, z), new Color(1, .4F, .2F, .7F), world.getGameTime(),
                vector("data", new Vec3(dx > 0 ? dx : 6, .3, 0)));
            return null;
        });
        event.registerSpecial(CastingParticles.LIGHTNING_SHAKE.get(), (type, world, x, y, z, dx, dy, dz) -> {
            DirtWallRenderer.pulse(world, new Vec3(x, y, z), 16, 10, .1F);
            return null;
        });
        event.registerSpecial(CastingParticles.METEOR_WAVE.get(), (type, world, x, y, z, dx, dy, dz) -> {
            DirtWallRenderer.pulse(world, new Vec3(x, y, z), 32, 10, .01F);
            return null;
        });
        event.registerSpecial(CastingParticles.METEOR_END.get(), (type, world, x, y, z, dx, dy, dz) -> {
            DirtWallRenderer.pulse(world, new Vec3(x, y, z), 32, 40, .1F);
            return null;
        });
        event.registerSpecial(CastingParticles.THUNDER_IMPACT.get(), (type, world, x, y, z, dx, dy, dz) -> {
            spawn(world, CastingParticles.THUNDER_IMPACT.getId(), new Vec3(x, y, z), Color.WHITE, world.getGameTime());
            return null;
        });
        event.registerSpecial(CastingParticles.VOID_IMPACT.get(), (type, world, x, y, z, dx, dy, dz) -> {
            spawn(world, CastingParticles.VOID_IMPACT.getId(), new Vec3(x, y, z), Color.WHITE, world.getGameTime());
            return null; // Particle Storm owns the emitter and its particles.
        });
    }

    @SubscribeEvent
    public static void resources(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resources -> reset());
    }

    private static void reset() {
        for (var emission : EMISSIONS)
            emission.emitter().remove();
        EMISSIONS.clear();
        CHARGES.clear();
        REPORTED.clear();
        lastWorldTick = Long.MIN_VALUE;
    }

    @SubscribeEvent
    @SuppressWarnings("null") // Registered color attachment and Minecraft vector factories are non-null.
    public static void tick(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.level != level) {
            reset();
            level = minecraft.level;
        }
        var currentLevel = level;
        var viewer = minecraft.player;
        if (currentLevel == null || viewer == null)
            return;
        // ClientTick also runs while the integrated world is paused. Particle
        // Storm stops simulating then, so queuing emitters here would cause a burst
        // on resume. A repeated world timestamp must not count as another trigger.
        if (minecraft.isPaused() || !currentLevel.tickRateManager().runsNormally())
            return;
        long now = currentLevel.getGameTime();
        if (now == lastWorldTick)
            return;
        lastWorldTick = now;
        while (!EMISSIONS.isEmpty() && EMISSIONS.getFirst().expiresAt() <= now)
            EMISSIONS.removeFirst().emitter().remove();
        Set<UUID> active = new HashSet<>();
        for (var player : currentLevel.players()) {
            if (!player.isAlive() || player.isSpectator() || !CastingWeaponUse.isCastable(player))
                continue;
            var id = player.getUUID();
            active.add(id);
            int ticks = CHARGES.compute(id, (key, previous) -> previous == null ? 0 : Math.min(previous + 1, 72000));
            if (player.distanceToSqr(viewer) > RANGE_SQUARED)
                continue;
            Vec3 origin = player.getEyePosition().add(player.getLookAngle().scale(2));
            Color color = player.getData(ModAttachments.CASTING_COLOR);
            for (Effect effect : Effect.values()) {
                if (!effect.emits(ticks, now))
                    continue;
                if (minecraft.options.particles().get() == ParticleStatus.MINIMAL
                    || (minecraft.options.particles().get() == ParticleStatus.DECREASED
                        && currentLevel.random.nextBoolean()))
                    continue;
                spawn(currentLevel, effect.id(), origin, color, now);
            }
        }
        CHARGES.keySet().retainAll(active);
    }

    // #anchor Area box : A floor and four vertical faces from one server cue
    private static void spellBoxes(ClientLevel world, SpellEffect effect, Vec3 at, double seconds) {
        var face = CastingParticles.EFFECTS.get(SpellEffect.AREA_BOX).getId();
        switch (effect) {
            case BRIDGE_BOX -> spawnBox(world, face, at, new Vec3(1.5, .75, seconds), new Color(.5F, .6F, .8F, .065F));
            case WALL_BOX -> {
                var fire = new Color(.76F, .31F, .08F, .4F);
                spawnBox(world, face, at, new Vec3(.525, 1.5, seconds), fire);
                spawnBox(world, face, at, new Vec3(.5, 3, seconds), fire);
                spawnBox(world, face, at, new Vec3(.45, .5, seconds), new Color(1, .9F, .8F, .4F));
            }
            case LAVA_BOX -> {
                var fire = new Color(.97F, .68F, .19F, .3F);
                spawnBox(world, face, at, new Vec3(.25, 4, seconds), new Color(.97F, .98F, .89F, .55F));
                spawnBox(world, face, at, new Vec3(.5, 2.5, seconds), fire);
                spawnBox(world, face, at, new Vec3(1, 2, seconds), new Color(.97F, .88F, .19F, .3F));
                spawnBox(world, face, at, new Vec3(2, 1.5, seconds), fire);
                spawnBox(world, face, at, new Vec3(3, 1, seconds), new Color(.97F, .38F, .01F, .3F));
            }
            case UNDEAD_BOX -> {
                float[] alpha = {.5F, .4F, .2F, .1F};
                for (int i = 0; i < alpha.length; i++)
                    spawnBox(world, face, at, new Vec3(.5 - .05 * i, 2 - .5 * i, .5 + .1 * i),
                        new Color(.8F, .96F, 1, alpha[i]));
            }
            default -> throw new IllegalArgumentException(effect.name());
        }
    }

    private static void spawnBox(ClientLevel world, ResourceLocation face, Vec3 location, Vec3 data) {
        boolean healing = data.x > 0;
        double half = healing ? data.x / 2 : .375;
        var dimensions = new Vec3(half, healing ? data.y / 2 : .75, healing ? 10 : .25);
        var tint = healing ? new Color(.43F, 1, .73F, (float) data.z) : new Color(1, .91F, .38F, .4F);
        spawnBox(world, face, location, dimensions, tint);
    }

    private static void spawnBox(ClientLevel world, ResourceLocation face, Vec3 location, Vec3 dimensions, Color tint) {
        double half = dimensions.x;
        long now = world.getGameTime();
        for (double side : new double[] { -half, half }) {
            spawn(world, face.withSuffix("_x"), location.add(0, 0, side), tint, now, vector("box", dimensions));
            spawn(world, face.withSuffix("_z"), location.add(side, 0, 0), tint, now, vector("box", dimensions));
        }
        spawn(world, face, location, tint, now, vector("box", dimensions));
    }

    private static Variable[] vector(String name, Vec3 value) {
        String key = "variable." + name + ".";
        return new Variable[] { new Variable(key + "x", (float) value.x), new Variable(key + "y", (float) value.y),
            new Variable(key + "z", (float) value.z) };
    }

    private static void breathParticle(double x, double y, double z, double rise, int lifetime, float size) {
        var particle = Minecraft.getInstance().particleEngine.createParticle(
            net.minecraft.core.particles.ParticleTypes.DRAGON_BREATH, x, y, z, 0, rise, 0);
        if (particle != null) {
            particle.setLifetime(lifetime);
            particle.scale(size);
        }
    }

    // One local emitter per impact. The server handles damage separately.
    private static final class DragonBreathCloud extends net.minecraft.client.particle.NoRenderParticle {
        DragonBreathCloud(ClientLevel world, double x, double y, double z) {
            super(world, x, y, z);
            lifetime = 20;
        }

        @Override
        public void tick() {
            if (age >= lifetime) {
                remove();
                return;
            }
            double radius = 5 * Math.sqrt(++age / (double) lifetime);
            // Stochastic rounding keeps overlapping clouds from pulsing together.
            int count = (int) (5 * .45 + random.nextDouble());
            for (int i = 0; i < count; i++) {
                double angle = random.nextDouble() * Math.TAU;
                double distance = radius * Math.sqrt(random.nextDouble());
                breathParticle(x + Math.cos(angle) * distance, y, z + Math.sin(angle) * distance,
                    .01 + random.nextDouble() * .025, 12 + random.nextInt(8), .85F);
            }
        }
    }

    private static Variable[] direction(Vec3 ray) {
        var normal = ray.normalize();
        return new Variable[] { new Variable("variable.direction_script.speed", (float) ray.length()),
            new Variable("variable.direction_script.direction_x", (float) normal.x),
            new Variable("variable.direction_script.direction_y", (float) normal.y),
            new Variable("variable.direction_script.direction_z", (float) normal.z) };
    }

    // #anchor Client : Particle Storm Boundary And Bounded Emitters
    static void spawn(@Nonnull ClientLevel currentLevel, @Nonnull ResourceLocation id, @Nonnull Vec3 origin, Color color,
        long now, Variable... variables) {
        var engine = MolangParticleEngine.INSTANCE;
        if (!engine.id2Emitter().containsKey(id) || !engine.id2Particle().containsKey(id)) {
            if (REPORTED.add(id))
                LogUtils.getLogger().error("Missing casting particle definition {}. Check resource reload errors.",
                    id);
            return;
        }
        if (EMISSIONS.size() >= MAX_EMITTERS)
            return;
        try {
            var preset = java.util.Arrays.copyOf(variables, variables.length + 4);
            preset[variables.length] = new Variable("variable.color.r", color.red());
            preset[variables.length + 1] = new Variable("variable.color.g", color.green());
            preset[variables.length + 2] = new Variable("variable.color.b", color.blue());
            preset[variables.length + 3] = new Variable("variable.color.a", color.alpha());
            var emitter = new PresetVarsParticleEmitter(currentLevel, origin, id, false, preset);
            engine.addEmitter(emitter);
            EMISSIONS.addLast(new Emission(emitter, now + EMITTER_TICKS));
        } catch (RuntimeException exception) {
            if (REPORTED.add(id))
                LogUtils.getLogger().error("Cannot create casting particle {}", id, exception);
        }
    }
}
