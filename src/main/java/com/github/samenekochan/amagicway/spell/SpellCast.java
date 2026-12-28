package com.github.samenekochan.amagicway.spell;

import static com.github.samenekochan.amagicway.spell.AdvancedSpell.*;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.entity.LightOrb;
import com.github.samenekochan.amagicway.entity.TimedSpellEntity;
import com.github.samenekochan.amagicway.entity.WallEntity;
import com.github.samenekochan.amagicway.registry.ModEntities;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("null")
final class SpellCast {
    private static final TagKey<MobEffect> PURIFIABLE = TagKey.create(Registries.MOB_EFFECT,
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "purifiable"));
    private static final TagKey<MobEffect> UNPURIFIABLE = TagKey.create(Registries.MOB_EFFECT,
        ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "unpurifiable"));

    private static boolean canPurify(Holder<MobEffect> effect) {
        return !effect.is(UNPURIFIABLE)
            && (effect.is(PURIFIABLE) || effect.value().getCategory() == MobEffectCategory.HARMFUL);
    }

    final AdvancedSpell spell;
    final ServerPlayer player;
    final ServerLevel level;
    final InteractionHand hand;
    final double power;
    final Vec3 origin;
    final Vec3 look;

    SpellCast(AdvancedSpell spell, ServerPlayer player, InteractionHand hand) {
        this.spell = spell;
        this.player = player;
        this.hand = hand;
        level = player.serverLevel();
        power = BasicSpells.bonus(player, spell.definition, spell.element);
        origin = player.position();
        look = player.getLookAngle();
    }

    int scaled(double base, double multiplier) {
        return Math.clamp((int) (base + multiplier * power), 1, 72000);
    }

    Vec3 aim(double range) {
        return BasicSpells.atView(player, Math.min(range, 256)).position();
    }

    LivingEntity target(double range) {
        var hit = BasicSpells.trace(player, range, e -> e instanceof LivingEntity living && enemy(living));
        return hit instanceof EntityHitResult entity ? (LivingEntity) entity.getEntity() : null;
    }

    static boolean drainable(LivingEntity target) {
        return !target.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD)
            && !(target instanceof net.minecraft.world.entity.decoration.ArmorStand)
            && !target.isInvulnerable();
    }

    boolean enemy(LivingEntity target) {
        return enemy(player, target);
    }

    static boolean enemy(ServerPlayer player, LivingEntity target) {
        return target != player && target.isAlive() && !target.isSpectator() && !player.isAlliedTo(target)
            && (!(target instanceof Player other) || !other.isCreative() && player.canHarmPlayer(other))
            && !Summons.owned(player, target);
    }

    List<LivingEntity> near(Vec3 center, double radius) {
        double r = Math.min(64, radius);
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(r),
            target -> target.distanceToSqr(center) <= r * r && enemy(target));
    }

    static void attract(LivingEntity entity, Vec3 point, double deadzone, double strength) {
        var delta = point.subtract(entity.position());
        double distance = delta.length();
        if (distance < deadzone)
            return;
        var direction = delta.scale(strength / (distance + .1));
        double horizontal = direction.horizontalDistance();
        push(entity, direction.multiply(horizontal, 1, horizontal));
    }

    void line(ParticleOptions particle, Vec3 from, Vec3 to) {
        int steps = Math.clamp((int) Math.ceil(from.distanceTo(to)), 1, 24);
        for (int i = 1; i <= steps; i++)
            particles(particle, from.lerp(to, (double) i / steps), 0, 1);
    }

    void damage(LivingEntity target, double amount) {
        if (enemy(target) && target.level() == level && amount > 0)
            target.hurt(level.damageSources().indirectMagic(player, player), (float) amount);
    }

    static void push(Entity target, Vec3 velocity) {
        var delta = velocity.length() > 4 ? velocity.normalize().scale(4) : velocity;
        target.push(delta.x, delta.y, delta.z);
        target.hurtMarked = true;
    }

    static void buff(LivingEntity target, Holder<MobEffect> effect, int duration, int strength) {
        target.addEffect(new MobEffectInstance(effect, duration, Math.clamp(strength, 0, 255), false, false));
    }

    void particles(ParticleOptions particle, Vec3 center, double width, int count) {
        level.sendParticles(particle, center.x, center.y, center.z, count, width, width * .3, width, .02);
    }

    Vec3 floor(Vec3 point) {
        var start = point.add(0, 1, 0);
        var hit = level.clip(new ClipContext(start, point.add(0, -24, 0), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.MISS ? point : hit.getLocation();
    }

    static Vec3 circle(double angle, double radius) {
        return new Vec3(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
    }

    Vec3 scatter(Vec3 center, double radius) {
        return center.add(circle(player.getRandom().nextDouble() * Math.TAU,
            Math.sqrt(player.getRandom().nextDouble()) * radius));
    }

    void repeat(int duration, int interval, IntConsumer action) {
        action.accept(0);
        if (duration > interval)
            SpellTimeline.run(player, duration - 1, age -> {
                if (age % interval == 0)
                    action.accept(age);
                return true;
            }, () -> {});
    }

    boolean channel(int duration, boolean interact, IntPredicate action) {
        return SpellSequence.channel(player, hand, spell, duration, interact, action, null);
    }

    void lightning(Vec3 at) {
        var bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.setCause(player);
            bolt.setPos(at);
            level.addFreshEntity(bolt);
        }
    }

    void freeze(Vec3 pos, double radius) {
        var center = floor(pos);
        ElementalSpells.summon(level, ModEntities.ICE_SPIKE.get(), center, 60);
        for (var mob : near(center, radius))
            TimedSpellEntity.freeze(mob, MagicFreeze.Source.ICICLE, power, scaled(2, .5));
    }

    boolean execute() {
        return switch (spell) {
            case THUNDERING_ARROW -> ThunderShots.arrow(player, look);
            case ORB_OF_THUNDER -> ThunderShots.orb(player, look, (float) (1 + power * .5));
            case UNDEAD_ARMY, SKULL_ARMY, VEX_ARMY, BEES_ARMY, SKELETON_SERVANT, ZOMBIE_SERVANT,
                    IRON_GOLEM_GUARD, ASTRAL_MOUNT, ICE_SCULPTURE, DECOY_OBELISK -> Summons.cast(this);
            case RECALL, TELEPORT, THUNDER_STEP, SWAP_TELEPORTATION, WARP, PORTALS, BLAZING_TRAIL, FLIGHT,
                    DEVINE_ASCENSION, AERO_WALK, INVISIBLE_BRIDGE, SPIDER_CLIMB, AQUA_SURFING, EVERLASTING_JUMP,
                    SELF_REWIND, DIMENSIONAL_STASH -> TravelSpells.cast(this);
            case ELECTROCUTE, GRAVITY_PULL_ATTACK, BURNING_SLASH, CHAIN_DAMAGE, POISONUS_ATTACK, AEGIS,
                    ALTERNATE_DAMAGE, TARGETING_SHOOT -> CombatEffects.cast(this);
            case LEVITATE, WIND_PROJECTILE, EXPLOSION -> ElementalSpells.castOrb(this);
            case MAGIC_LASSO, MAGNETISM, BUBBLE_RUSH, THROWING_ANCOR, CHARGED_ANCOR,
                    ICE_BRANCH, ICE_SHARD, POSSESION, ATOMIC_DESTRUCTION, WIND_CHARGE, ICE_BOUNCE, ICICLE_BOMB,
                    FIREFLIES_SOUL, BUBBLE_TRAP, TOXIC_FLOOD, MULTIPLE_FIRE_BULLET, VOID_SWARM, ARROW_BURST,
                    CHAINING_TNT, EXPLODING_TNT, POLTERGEIST, GRAVITY_PULL_ARROW, EXPLOSIVE_ARROW,
                    HEALING_ARROW, GUSTING_ARROW, SCORCHING_SHOOT, ARMADILLO_SPINNER, MAGICAL_SWORD,
                    RICOCHET_TRIDENT, ARROW_RAIN, METEOR_RAIN, MACHINE_GUN_ARROW -> RangedSpells.cast(this);
            case SOUL_DEVOUR, ABSOLUTE_AREA, FIRE_OBELISK, FIRE_OBELISK_AREA, WATER_FOUNTAIN, DEVINE_JUDGEMENT,
                    MUTATION_VINES, CUMULONIMBUS, TURN_UNDEAD, MAGIC_SHIELD, AREA_HEALS, HEALING_TOTEM, LAVA_LAND,
                    BURNING_WALL, WIND_BARRIER, SHEPHERD, LIGHT_JUDGEMENT, ENTANGLED, ATOMIC_HOLE, BURNING_HEALS,
                    WATER_PUDDING, TOXIC_STEP, BLOOD_POOL, TENTACLE_AREA, TENTACLE, FANG_BUFFER, ICE_GLACE,
                    SCORCH, SCORCHING_ASH -> AreaSpells.cast(this);
            case ILLUMINATE -> LightOrb.summon(player, aim(32)) != null;
            case PURIFY, BLESSING, CONVERT_SOUL, BOOK_OF_HEALING, DEVINE_HEALING, BLOOD_DRAIN, SOUL_DETECTION,
                    ENCHANCE_VEGETATION, LEVIATHAN_AURA, SACRED_HAMMER, PROVOKE, TELEKENESIS -> support();
            case SONIC_BOOM, DRAGON_BREATH, FIRE_BREATH, AIR_VORTEX, BURST_OF_LIGHT, THUNDER_STREAK, EVOKER_FANG,
                    FANG_AURA, GREATER_EVOKER_FANG, BLAST_FORCE, FROSTBITE, LIGHT_BEAM, WIND_WHIRL, BLOOD_SURGE,
                    BLOOD_SLASH -> attack();
        };
    }

    private boolean drainBlood() {
        if (player.getHealth() >= player.getMaxHealth() * .99)
            return false;
        boolean drained = false;
        for (var victim : near(aim(13), 4)) {
            if (!drainable(victim))
                continue;
            float before = victim.getHealth();
            if (before <= .05F)
                damage(victim, .05);
            else
                victim.setHealth(before - .05F);
            if (victim.getHealth() >= before)
                continue;
            drained = true;
            player.heal(.025F);
            var delta = player.position().subtract(victim.position());
            level.sendParticles(CastingParticles.BLOOD_LINK.get(), victim.getX(), victim.getY() + 1,
                victim.getZ(), 0, delta.x, delta.y, delta.z, 1);
        }
        return drained;
    }

    // #anchor Spells : Support and sustained effects
    void heal(Vec3 center, double radius, double amount, boolean playersOnly) {
        var box = new AABB(center, center).inflate(Math.min(64, radius));
        for (var entity : level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e.isAlive() && !e.isSpectator() && e.distanceToSqr(center) <= radius * radius
                    && (e instanceof Player || !playersOnly && (e instanceof Animal || e.isAlliedTo(player))))) {
            entity.heal((float) amount);
            particles(ParticleTypes.HEART, entity.getEyePosition(), .3, 1);
        }
    }

    private boolean support() {
        switch (spell) {
            case PURIFY -> {
                for (var active : List.copyOf(player.getActiveEffects())) {
                    var effect = active.getEffect();
                    if (canPurify(effect) && player.removeEffect(effect))
                        SpellEffect.LIGHT_MAGIC_CAST_IMPACT.spawn(this, origin);
                }
            }
            case BLESSING -> {
                var options = List.of(MobEffects.ABSORPTION, MobEffects.CONDUIT_POWER, MobEffects.FIRE_RESISTANCE,
                    MobEffects.DIG_SPEED, MobEffects.JUMP, MobEffects.NIGHT_VISION, MobEffects.DAMAGE_RESISTANCE,
                    MobEffects.MOVEMENT_SPEED, MobEffects.DAMAGE_BOOST, MobEffects.WATER_BREATHING);
                buff(player, options.get(player.getRandom().nextInt(options.size())), 1200, scaled(1, 1));
                SpellTimeline.run(player, 1200, age -> {
                    SpellEffect.LIGHT_MAGIC_CAST_IMPACT.spawn(this, player.position());
                    return true;
                }, () -> {});
            }
            case CONVERT_SOUL -> {
                return SpellSequence.convertSoul(player, hand, scaled(100, 10));
            }
            case DEVINE_HEALING -> {
                return HealingSpells.devine(this);
            }
            case BOOK_OF_HEALING -> {
                return HealingSpells.book(this);
            }
            case BLOOD_DRAIN -> {
                return channel(scaled(150, 30), false, age -> {
                    (drainBlood() ? SpellPose.RISE : SpellPose.NONE).sync(player, hand);
                    return true;
                });
            }
            case TELEKENESIS -> {
                var victim = target(Math.min(128, 16 + 8 * power));
                if (victim == null)
                    return false;
                return channel(scaled(200, 20), false, age -> {
                    if (!enemy(victim) || victim.level() != level)
                        return false;
                    var delta = player.position().subtract(victim.position());
                    if (delta.lengthSqr() < 2)
                        return false;
                    push(victim, delta.normalize().scale(.3));
                    return true;
                });
            }
            case SOUL_DETECTION -> PrivateMarkers.show(player, level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(64), e -> e != player && e.isAlive() && !e.isSpectator()
                    && !(e instanceof net.minecraft.world.entity.decoration.ArmorStand)
                    && !(e instanceof com.github.samenekochan.amagicway.entity.DecoyObelisk)
                    && !(e instanceof com.github.samenekochan.amagicway.entity.IceSculpture)
                    && e.distanceToSqr(origin) <= 64 * 64), 400, true);
            case ENCHANCE_VEGETATION -> {
                SpellCircle.ENCHANCE_VEGETATION.spawn(this, origin.add(0, .065, 0));
                var visited = new java.util.HashSet<BlockPos>();
                for (int x = -2; x <= 2; x++) {
                    for (int z = -2; z <= 2; z++) {
                        if (Math.abs(x) + Math.abs(z) == 4)
                            continue;
                        var at = origin.add(new Vec3(x, 3, z).yRot((float) Math.toRadians(-player.getYRot())));
                        var hit = level.clip(new ClipContext(at, at.subtract(0, 8, 0), ClipContext.Block.OUTLINE,
                            ClipContext.Fluid.NONE, player));
                        var pos = hit.getBlockPos();
                        if (hit.getType() == HitResult.Type.BLOCK && visited.add(pos) && level.isLoaded(pos)
                                && player.mayUseItemAt(pos, Direction.UP, player.getItemInHand(hand))
                                && BoneMealItem.growCrop(Items.BONE_MEAL.getDefaultInstance(), level, pos))
                            level.levelEvent(1505, pos, 0);
                    }
                }
            }
            case LEVIATHAN_AURA -> {
                int ticks = scaled(20, 10);
                var aura = ElementalSpells.summon(level, ModEntities.LEVIATHAN_AURA.get(), player.getEyePosition(), ticks);
                if (aura != null)
                    SpellTimeline.run(player, ticks, age -> {
                        var offset = circle(age * .25, 3);
                        aura.setPos(player.getEyePosition().add(offset));
                        aura.setYRot((float) Math.toDegrees(age * .25));
                        return true;
                    }, aura::discard);
                buff(player, MobEffects.DAMAGE_RESISTANCE, ticks, 1);
                repeat(ticks, 10, age -> {
                    for (var entity : near(player.position(), 6)) {
                        damage(entity, 3);
                        push(entity, entity.position().subtract(player.position()).normalize());
                    }
                    particles(ParticleTypes.BUBBLE, player.position(), 2, 30);
                });
            }
            case SACRED_HAMMER -> {
                if (SpellSequence.active(player))
                    return false;
                var hammer = ElementalSpells.summon(level, ModEntities.MJOLNIR.get(), player.getEyePosition(), 600);
                var sequence = channel(600, false, age -> {
                    if (hammer != null)
                        hammer.setPos(player.getEyePosition().add(circle(age * .1, 1)));
                    if (age % 20 == 0) {
                        if (player.isUsingItem())
                            lightning(aim(64));
                        else
                            near(player.position(), 6).stream().findFirst().ifPresent(e -> lightning(e.position()));
                    }
                    particles(ParticleTypes.ELECTRIC_SPARK, player.getEyePosition().add(circle(age * .1, 1)), .2, 3);
                    return true;
                });
                if (hammer != null)
                    SpellTimeline.run(player, 600, age -> SpellSequence.active(player), hammer::discard);
                return sequence;
            }
            case PROVOKE -> {
                return SpellSequence.provoke(this);
            }
            default -> throw new IllegalStateException(spell.name());
        }
        return true;
    }

    private void lightBeam() {
        var hit = BasicSpells.trace(player, Math.min(256, 32 + 16 * power), e -> true);
        var eye = player.getEyePosition();
        var end = hit.getType() == HitResult.Type.MISS ? eye.lerp(hit.getLocation(), .5) : hit.getLocation();
        beamParticles(eye, end);
        if (hit instanceof EntityHitResult entity && entity.getEntity() instanceof LivingEntity target) {
            damage(target, 2 + power);
            SpellEffect.LIGHT_EFFECT.spawn(this, target.getEyePosition());
        }
    }

    private void beamParticles(Vec3 start, Vec3 end) {
        // The particle definition adds one block along the ray before sampling.
        var ray = end.subtract(start);
        if (ray.lengthSqr() > 1)
            SpellEffect.LIGHT_BEAM_EFFECT.spawn(this, start, ray.subtract(ray.normalize()));
    }

    private void fireBreath() {
        var direction = player.getLookAngle();
        for (var target : near(player.position().add(direction.scale(4)), 4)) {
            if (WallEntity.blocksDirectHit(player, target))
                continue;
            target.igniteForSeconds(3);
            damage(target, 1);
        }
        SpellEffect.FIRE_BREATH_EFFECT.spawn(this, player.getEyePosition(), direction.scale(2));
    }

    void ignite(LivingEntity target, int seconds) {
        if (!target.isOnFire())
            target.hurt(level.damageSources().onFire(), seconds / 3F);
        target.igniteForSeconds(seconds);
    }

    // #anchor Spell : Frostbite
    private HitResult frostbitePath(Vec3 eye, Vec3 end) {
        var block = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return WallEntity.clip(level, eye, block);
    }

    private boolean frostbite() {
        var view = player.getLookAngle();
        var eye = player.getEyePosition();
        var first = eye.add(view.scale(.51));
        var last = first.add(view.scale(5));
        var path = frostbitePath(eye, eye.add(view.scale(7)));
        // The cloud starts half a block ahead and gains up to one extra block of random travel.
        double speed = Math.min(4, eye.distanceTo(path.getLocation()) - 1.5);
        if (speed > 0)
            SpellEffect.FROSTBITE.spawn(this, eye.add(view.scale(.5)), view.scale(speed));
        if (path.getType() == HitResult.Type.MISS)
            SpellEffect.SPREADING_PARTICLE.spawn(this, player.position().add(0, 1.5, 0), view);
        // One query for all eleven half-block samples. The source checks feet, not hitbox centers.
        for (var target : level.getEntitiesOfClass(LivingEntity.class, new AABB(first, last).inflate(3), this::enemy)) {
            if (target instanceof net.minecraft.world.entity.decoration.ArmorStand)
                continue;
            double along = target.position().subtract(first).dot(view);
            double nearest = Math.clamp(Math.round(along * 2), 0, 10) * .5;
            // Check each target independently so a clear path beside a wall stays usable.
            if (target.distanceToSqr(first.add(view.scale(nearest))) > 9
                    || frostbitePath(eye, target.getBoundingBox().getCenter()).getType() != HitResult.Type.MISS)
                continue;
            TimedSpellEntity.freeze(target, MagicFreeze.Source.FROSTBITE, power, scaled(1.1, .25));
        }
        return true;
    }

    private void bloodAttack() {
        boolean slash = spell == BLOOD_SLASH;
        double water = BasicSpells.bonus(player, spell.definition, "water_magic");
        double range = slash ? 16 : 4 + power + water * 1.5;
        int amount = slash ? (int) (.2 + .4 * power + .2 + .4 * water) : (int) (1 + .2 * power + .2 * water);
        int delay = slash ? 3 : 4;
        var start = player.position().add(0, slash ? 1.25 : 1.5, 0);
        // A count of zero sends the exact direction to the client particle provider.
        var effect = slash ? CastingParticles.BLOOD_SLASH : CastingParticles.BLOOD_SURGE;
        level.sendParticles(effect.get(), start.x, start.y, start.z, 0, look.x, look.y, look.z, 1);
        SpellTimeline.run(player, delay, age -> {
            var eye = player.getEyePosition();
            var view = player.getLookAngle();
            if (age < delay)
                return true;
            var hit = player.pick(Math.min(range + 4, 128), 1, false);
            double distance = hit.getType() == HitResult.Type.MISS ? Math.min(range, 128)
                : eye.distanceTo(hit.getLocation());
            for (double i = 1; i < distance; i += slash ? 2 : 1) {
                var center = eye.add(view.scale(i + .01));
                for (var target : near(center, slash ? 3 : 2))
                    damage(target, amount);
            }
            return false;
        }, () -> {});
    }

    // #anchor Spells : Directed and close attacks
    private boolean attack() {
        switch (spell) {
            case BLOOD_SLASH, BLOOD_SURGE -> bloodAttack();
            case SONIC_BOOM -> {
                double amount = 8 + 3 * (power + BasicSpells.bonus(player, spell.definition, "dark_magic"));
                var struck = new java.util.HashSet<LivingEntity>();
                var point = player.getEyePosition();
                player.playNotifySound(net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
                // The original updates the same position at each step (1, 3, 6, ... 36).
                for (int i = 1; i <= 8; i++) {
                    point = point.add(look.scale(i));
                    particles(ParticleTypes.SONIC_BOOM, point, 0, 1);
                    for (var e : near(point, 4))
                        if (struck.add(e))
                            damage(e, amount);
                }
            }
            case BLAST_FORCE -> BlastForce.cast(this);
            case DRAGON_BREATH, FIRE_BREATH, LIGHT_BEAM -> {
                return channel(scaled(spell == LIGHT_BEAM ? 100 : 60, 20), true, age -> {
                    if (spell == LIGHT_BEAM)
                        lightBeam();
                    else if (spell == FIRE_BREATH)
                        fireBreath();
                    else
                        RangedSpells.dragonBreath(this);
                    return true;
                });
            }
            case AIR_VORTEX -> {
                return SpellSequence.channel(player, hand, spell, 100, true, age -> {
                    var point = player.getEyePosition().add(player.getLookAngle().scale(6));
                    for (var e : near(point, 6))
                        push(e, point.subtract(e.position()).normalize().scale(.5));
                    particles(ParticleTypes.CLOUD, point, .8, 6);
                    return true;
                }, () -> {
                    if (player.isAlive() && player.level() == level)
                        for (var e : near(player.getEyePosition().add(player.getLookAngle().scale(6)), 6))
                            push(e, player.getLookAngle().scale(.75 + .4 * power));
                });
            }
            case BURST_OF_LIGHT -> repeat(16, 1, age -> {
                double radius = age + 1;
                if (age == 0) {
                    lightBurst(10, 16, 1);
                    lightBurst(24, 6, 1.4);
                    lightBurst(16, 8, .8);
                }
                for (var e : near(origin, radius))
                    if (e.distanceToSqr(origin) > (radius - 1) * (radius - 1)
                            && WallEntity.clip(level, origin.add(0, 1, 0), e.getBoundingBox().getCenter()) == null) {
                        if (e.getType().is(EntityTypeTags.UNDEAD))
                            damage(e, 9);
                        push(e, e.position().subtract(origin).normalize().scale(1.5));
                    }
            });
            case THUNDER_STREAK -> {
                var first = target(32);
                if (first == null)
                    return false;
                chain(first);
            }
            case EVOKER_FANG -> FangSpells.line(this);
            case GREATER_EVOKER_FANG -> FangSpells.greater(this);
            case FROSTBITE -> {
                return SpellSequence.heldBurst(player, hand, scaled(120, 80), () -> true, this::frostbite);
            }
            case WIND_WHIRL -> {
                return channel(scaled(80, 40), false, this::windWhirl);
            }
            case FANG_AURA -> {
                return channel(756, false, age -> {
                    if ((age + 1) % 36 == 0)
                        FangSpells.aura(this);
                    return true;
                });
            }
            default -> throw new IllegalStateException(spell.name());
        }
        return true;
    }

    // #anchor Wind Whirl
    private boolean windWhirl(int age) {
        // Bedrock scales horizontal knockback by the length of its horizontal component.
        // Set a bounded velocity each tick so steering never accumulates impulses.
        var view = player.getLookAngle();
        boolean grounded = player.onGround();
        double strength = grounded ? .7 : .8;
        double speed = strength * strength * view.horizontalDistance();
        double vertical = grounded ? player.getDeltaMovement().y : Math.max(-.8, (view.y - 1) * strength);
        player.setDeltaMovement(view.x * speed, vertical, view.z * speed);
        player.hurtMarked = true;

        if (age % 4 == 0) {
            var center = player.position();
            particles(ParticleTypes.GUST, center, 1, 5);
            for (var target : near(center, 2)) {
                damage(target, 2 + 2 * power);
                var away = target.position().subtract(center).add(0, 1, 0).normalize();
                push(target, away.multiply(4, .5, 4));
            }
        }
        return true;
    }

    private void lightBurst(int count, double range, double height) {
        var start = origin.add(0, height, 0);
        for (int i = 0; i < count; i++) {
            var end = start.add(circle(i * Math.TAU / count, range));
            var hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            beamParticles(start, WallEntity.clip(level, start, hit).getLocation());
        }
    }

    void chain(LivingEntity first) {
        var visited = new java.util.HashSet<LivingEntity>();
        LivingEntity source = player;
        LivingEntity current = first;
        for (int i = 0; i < 4 && current != null; i++) {
            Thundering.arc(source, current.getEyePosition());
            source = current;
            visited.add(current);
            damage(current, 4 - i + (i < 2 ? 2 : 1) * power);
            particles(CastingParticles.THUNDER_IMPACT.get(), current.getEyePosition(), 0, 1);
            current = near(current.position(), 6).stream().filter(e -> !visited.contains(e)).findFirst().orElse(null);
        }
    }
}
