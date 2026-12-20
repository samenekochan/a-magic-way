package com.github.samenekochan.amagicway.spell;

import static com.github.samenekochan.amagicway.spell.AdvancedSpell.*;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModEntities;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
@SuppressWarnings("null")
final class TravelSpells {
    private record Snapshot(Vec3 position, float yaw, float pitch, float health) {}
    private static final Map<ServerPlayer, ArrayDeque<Snapshot>> HISTORY = new WeakHashMap<>();
    private static final Map<ServerPlayer, Object> FLYING = new WeakHashMap<>();

    private TravelSpells() {}

    @SubscribeEvent
    static void remember(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.isAlive()) {
            var history = HISTORY.computeIfAbsent(player, key -> new ArrayDeque<>());
            if (history.size() >= 200)
                history.removeFirst();
            history.addLast(new Snapshot(player.position(), player.getYRot(), player.getXRot(), player.getHealth()));
        }
    }

    @SubscribeEvent
    static void dimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event) {
        HISTORY.remove(event.getEntity());
    }

    static boolean safe(ServerLevel level, LivingEntity entity, Vec3 at) {
        var box = entity.getBoundingBox().move(at.subtract(entity.position()));
        return level.isLoaded(BlockPos.containing(at)) && level.getWorldBorder().isWithinBounds(box)
            && box.minY >= level.getMinBuildHeight() && box.maxY <= level.getMaxBuildHeight()
            && !level.getBlockCollisions(entity, box).iterator().hasNext();
    }

    static boolean move(ServerLevel level, LivingEntity entity, Vec3 at) {
        if (entity.level() != level || !safe(level, entity, at))
            return false;
        entity.stopRiding();
        entity.teleportTo(at.x, at.y, at.z);
        entity.fallDistance = 0;
        return true;
    }

    static boolean cast(SpellCast c) {
        var p = c.player;
        var world = c.level;
        switch (c.spell) {
            case RECALL -> {
                var location = p.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING);
                p.teleportTo(location.newLevel(), location.pos().x, location.pos().y, location.pos().z,
                    location.yRot(), location.xRot());
            }
            case TELEPORT, THUNDER_STEP -> {
                Vec3 point = c.aim(c.spell == TELEPORT ? 256 : 24 + 8 * c.power);
                if (!move(world, p, point.add(0, .1, 0)) && !move(world, p, point.add(0, 1, 0))
                        && !move(world, p, point.subtract(c.look)))
                    return false;
                if (c.spell == THUNDER_STEP)
                    c.lightning(c.origin);
                c.particles(ParticleTypes.PORTAL, p.position(), 1, 25);
            }
            case SWAP_TELEPORTATION -> {
                var target = c.target(Math.min(128, 10 + 8 * c.power));
                if (target == null || !safe(world, p, target.position()) || !safe(world, target, c.origin))
                    return false;
                var destination = target.position();
                move(world, target, c.origin);
                move(world, p, destination);
            }
            case PORTALS, WARP -> {
                var entry = c.origin;
                var exit = c.aim(c.spell == PORTALS ? 64 : 256).add(0, .1, 0);
                if (!safe(world, p, exit))
                    return false;
                var recent = new HashMap<UUID, Integer>();
                if (c.spell == WARP) {
                    SpellCircle.WARP.spawn(c, entry);
                    SpellCircle.WARP_EXIT.spawn(c, exit);
                }
                int life = c.spell == PORTALS ? 360 : 100;
                c.repeat(life, 2, age -> {
                    for (var gate : new Vec3[] {entry, exit}) {
                        c.particles(ParticleTypes.PORTAL, gate.add(0, 1, 0), .7, 10);
                        if (c.spell == WARP && (age < 94 || gate == exit))
                            continue;
                        var box = new AABB(gate, gate).inflate(c.spell == WARP ? 4 : 1);
                        for (var e : world.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive()
                                && !e.isSpectator() && (e == p || c.enemy(e)))) {
                            if (recent.getOrDefault(e.getUUID(), -1) <= age && move(world, e, gate == entry ? exit : entry))
                                recent.put(e.getUUID(), age + 20);
                        }
                    }
                });
            }
            case DIMENSIONAL_STASH -> {
                var root = p.getPersistentData();
                var data = root.getCompound(Player.PERSISTED_NBT_TAG);
                root.put(Player.PERSISTED_NBT_TAG, data);
                var stash = new SimpleContainer(27);
                ContainerHelper.loadAllItems(data.getCompound("amw:stash"), stash.getItems(), world.registryAccess());
                stash.addListener(container -> data.put("amw:stash",
                    ContainerHelper.saveAllItems(new CompoundTag(), stash.getItems(), world.registryAccess())));
                return p.openMenu(new SimpleMenuProvider((id, inv, owner) -> ChestMenu.threeRows(id, inv, stash),
                    Component.translatable("spell.amw.dimensional_stash"))).isPresent();
            }
            case SELF_REWIND -> {
                var history = HISTORY.remove(p);
                if (history == null || history.isEmpty())
                    return false;
                return c.channel(history.size(), false, age -> {
                    var state = history.removeLast();
                    if (!move(world, p, state.position))
                        return false;
                    p.connection.teleport(p.getX(), p.getY(), p.getZ(), state.yaw, state.pitch);
                    p.setHealth(state.health);
                    return !history.isEmpty();
                });
            }
            case FLIGHT, BLAZING_TRAIL, DEVINE_ASCENSION -> {
                if (FLYING.containsKey(p))
                    return false;
                var flight = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
                if (flight == null)
                    return false;
                var modifier = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "temporary_flight");
                boolean flying = p.getAbilities().flying;
                var token = new Object();
                FLYING.put(p, token);
                flight.addTransientModifier(new AttributeModifier(modifier, 1, AttributeModifier.Operation.ADD_VALUE));
                p.getAbilities().flying = true;
                p.onUpdateAbilities();
                int life = c.spell == DEVINE_ASCENSION ? c.scaled(100, 70) :
                    c.scaled(c.spell == FLIGHT ? 300 : 400, 40);
                SpellTimeline.run(p, life, age -> {
                    if (c.spell == BLAZING_TRAIL && age % 4 == 0) {
                        SpellEffect.BLAZING_TRAIL.spawn(c, p.position());
                        c.near(p.position(), 3).forEach(e -> e.igniteForSeconds(c.scaled(1, 1)));
                    }
                    if (c.spell == DEVINE_ASCENSION && p.isUsingItem()) {
                        var direction = p.getLookAngle();
                        for (int distance = 1; distance <= 5; distance++)
                            if (move(world, p, p.position().add(direction.scale(distance))))
                                break;
                    }
                    return !p.isShiftKeyDown();
                }, () -> {
                    if (FLYING.remove(p, token)) {
                        flight.removeModifier(modifier);
                        if (p.isCreative() || p.isSpectator())
                            return;
                        p.getAbilities().flying = flying && p.mayFly();
                        p.onUpdateAbilities();
                        SpellCast.buff(p, MobEffects.SLOW_FALLING, 60, 0);
                    }
                });
            }
            case AERO_WALK -> {
                return c.channel(800, false, age -> {
                    platform(c, p.position(), 3);
                    return true;
                });
            }
            case INVISIBLE_BRIDGE -> {
                var end = c.aim(32);
                int steps = Math.max(1, (int) Math.ceil(end.distanceTo(c.origin) * 1.5));
                for (int i = 0; i <= steps; i++)
                    platform(c, c.origin.lerp(end, (double) i / steps), c.scaled(880, 80));
            }
            case SPIDER_CLIMB, AQUA_SURFING, EVERLASTING_JUMP -> {
                int life = c.spell == SPIDER_CLIMB ? c.scaled(250, 20) :
                    c.spell == AQUA_SURFING ? c.scaled(600, 200) : c.scaled(100, 80);
                return c.channel(life, false, age -> {
                    if (c.spell == AQUA_SURFING) {
                        if (p.isInWater())
                            SpellCast.buff(p, MobEffects.DOLPHINS_GRACE, 10, 1);
                    } else if (c.spell == SPIDER_CLIMB && p.horizontalCollision
                            || c.spell == EVERLASTING_JUMP && age % 10 == 0 && p.isUsingItem()) {
                        p.setDeltaMovement(p.getDeltaMovement().x, c.spell == SPIDER_CLIMB ? .25 : .65, p.getDeltaMovement().z);
                        p.hurtMarked = true;
                        p.fallDistance = 0;
                    }
                    return true;
                });
            }
            default -> throw new IllegalStateException(c.spell.name());
        }
        return true;
    }

    private static void platform(SpellCast c, Vec3 at, int life) {
        var block = ModEntities.SOLID_ENTITY.get().create(c.level);
        if (block != null) {
            block.setPos(at.add(0, -block.getBbHeight(), 0));
            block.setLifetime(life);
            c.level.addFreshEntity(block);
        }
    }
}
