package com.github.samenekochan.amagicway.spell;

import static com.github.samenekochan.amagicway.spell.AdvancedSpell.*;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.entity.LightOrb;
import com.github.samenekochan.amagicway.entity.TimedSpellEntity;
import com.github.samenekochan.amagicway.registry.ModEntities;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Consumer;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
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
        Vec3 eye = player.getEyePosition();
        Vec3 end = player.pick(range, 1, false).getLocation();
        var hit = ProjectileUtil.getEntityHitResult(player, eye, end,
            player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1),
            entity -> entity instanceof LivingEntity living && entity.isPickable() && enemy(living),
            eye.distanceToSqr(end));
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    boolean enemy(LivingEntity target) {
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

    void fang(Vec3 pos, int delay) {
        var at = floor(pos);
        level.addFreshEntity(new EvokerFangs(level, at.x, at.y, at.z, player.getYRot() * .0174533F, delay, player));
    }

    void freeze(Vec3 pos, double radius, int duration) {
        var center = floor(pos);
        ElementalSpells.summon(level, ModEntities.ICE_SPIKE.get(), center, 60);
        for (var mob : near(center, radius)) {
            if (mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN))
                continue;
            buff(mob, MobEffects.MOVEMENT_SLOWDOWN, duration, 255);
            var ice = ElementalSpells.summon(level, ModEntities.FREEZE_EFFECT.get(), mob.position(), duration);
            if (ice != null)
                ice.freeze(mob, scaled(2, .5));
        }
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
            case LEVITATE -> ElementalSpells.levitate(this);
            case EXPLOSION, MAGIC_LASSO, MAGNETISM, BUBBLE_RUSH, THROWING_ANCOR, CHARGED_ANCOR,
                    ICE_BRANCH, ICE_SHARD, POSSESION, ATOMIC_DESTRUCTION, WIND_CHARGE, ICE_BOUNCE, ICICLE_BOMB,
                    FIREFLIES_SOUL, BUBBLE_TRAP, TOXIC_FLOOD, MULTIPLE_FIRE_BULLET, VOID_SWARM, ARROW_BURST,
                    WIND_PROJECTILE, CHAINING_TNT, EXPLODING_TNT, POLTERGEIST, GRAVITY_PULL_ARROW, EXPLOSIVE_ARROW,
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
            case DEVINE_HEALING -> repeat(200, 5, age -> heal(origin, 12 + power, .2 + .2 * power, true));
            case BOOK_OF_HEALING -> {
                return channel(scaled(400, 50), false, age -> {
                    if (age % 2 == 0)
                        heal(player.position(), 7 + power, .1 + .1 * power, false);
                    return true;
                });
            }
            case BLOOD_DRAIN, TELEKENESIS -> {
                boolean drain = spell == BLOOD_DRAIN;
                var victim = target(drain ? 13 : Math.min(128, 16 + 8 * power));
                if (victim == null)
                    return false;
                return channel(drain ? scaled(150, 30) : scaled(200, 20), false, age -> {
                    if (!enemy(victim) || victim.level() != level)
                        return false;
                    if (drain) {
                        float before = victim.getHealth();
                        damage(victim, .5);
                        player.heal(Math.max(0, before - victim.getHealth()) * .5F);
                        particles(ParticleTypes.DAMAGE_INDICATOR, victim.getEyePosition(), .15, 1);
                    } else {
                        var delta = player.position().subtract(victim.position());
                        if (delta.lengthSqr() < 2)
                            return false;
                        push(victim, delta.normalize().scale(.3));
                    }
                    return true;
                });
            }
            case SOUL_DETECTION -> PrivateMarkers.show(player, level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(64), e -> e != player && e.isAlive() && !e.isSpectator()
                    && !(e instanceof net.minecraft.world.entity.decoration.ArmorStand)
                    && !(e instanceof com.github.samenekochan.amagicway.entity.DecoyObelisk)
                    && !(e instanceof com.github.samenekochan.amagicway.entity.IceSculpture)
                    && e.distanceToSqr(origin) <= 64 * 64), 400);
            case ENCHANCE_VEGETATION -> {
                var center = BlockPos.containing(aim(16));
                SpellCircle.ENCHANCE_VEGETATION.spawn(this, center.getBottomCenter().add(0, 1, 0));
                for (var pos : BlockPos.betweenClosed(center.offset(-4, -2, -4), center.offset(4, 2, 4)))
                    if (level.isLoaded(pos) && player.mayUseItemAt(pos, Direction.UP, player.getItemInHand(hand))
                            && BoneMealItem.growCrop(Items.BONE_MEAL.getDefaultInstance(), level, pos.immutable()))
                        level.levelEvent(1505, pos, 0);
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
                return channel(scaled(60, 20), false, age -> {
                    if (age % 5 == 0) {
                        for (var entity : near(player.position(), 21))
                            if (entity instanceof Mob mob)
                                mob.setTarget(player);
                    }
                    return true;
                });
            }
            default -> throw new IllegalStateException(spell.name());
        }
        return true;
    }

    void beam(double range, double width, ParticleOptions particle, Consumer<LivingEntity> action) {
        var eye = player.getEyePosition();
        var end = player.pick(Math.min(128, range), 1, false).getLocation();
        var delta = end.subtract(eye);
        if (spell == LIGHT_BEAM)
            SpellEffect.LIGHT_BEAM_EFFECT.spawn(this, eye, delta);
        else {
            int steps = Math.max(1, (int) Math.ceil(delta.length()));
            for (int i = 1; i <= steps; i++)
                particles(particle, eye.add(delta.scale((double) i / steps)), .1, 1);
        }
        for (var entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(eye, end).inflate(width), this::enemy)) {
            var point = entity.getBoundingBox().getCenter();
            double fraction = Math.clamp(point.subtract(eye).dot(delta) / Math.max(.01, delta.lengthSqr()), 0, 1);
            if (point.distanceTo(eye.add(delta.scale(fraction))) <= width + entity.getBbWidth() * .5)
                action.accept(entity);
        }
    }

    // #anchor Spell : Frostbite
    private boolean frostbite() {
        var view = player.getLookAngle();
        var eye = player.getEyePosition();
        var first = eye.add(view.scale(.51));
        var last = first.add(view.scale(5));
        SpellEffect.FROSTBITE.spawn(this, eye.add(view.scale(.5)), view.scale(4));
        SpellEffect.SPREADING_PARTICLE.spawn(this, player.position().add(0, 1.5, 0), view);
        // One query for all eleven half-block samples. The source checks feet, not hitbox centers.
        for (var target : level.getEntitiesOfClass(LivingEntity.class, new AABB(first, last).inflate(3), this::enemy)) {
            if (target instanceof net.minecraft.world.entity.decoration.ArmorStand)
                continue;
            double along = target.position().subtract(first).dot(view);
            double nearest = Math.clamp(Math.round(along * 2), 0, 10) * .5;
            if (target.distanceToSqr(first.add(view.scale(nearest))) > 9)
                continue;
            TimedSpellEntity.frostbite(target, scaled(90, 90), scaled(1.1, .25));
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
            var struck = new java.util.HashSet<LivingEntity>();
            for (double i = 1; i < distance; i += slash ? 2 : 1) {
                var center = eye.add(view.scale(i + .01));
                for (var target : near(center, slash ? 3 : 2))
                    if (struck.add(target))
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
            case BLAST_FORCE -> {
                SpellEffect.BLAST_FORCE_EFFECT.spawn(this, player.getEyePosition(), look.scale(32));
                double amount = 15 + 2 * (power + BasicSpells.bonus(player, spell.definition, "void_magic"));
                var struck = new java.util.HashSet<LivingEntity>();
                for (double range = 3; range < 32; range += .5) {
                    var point = player.getEyePosition().add(look.scale(range + .01));
                    var block = BlockPos.containing(point);
                    if (!level.isLoaded(block) || !level.getWorldBorder().isWithinBounds(block))
                        break;
                    level.explode(player, point.x, point.y, point.z, 2, Level.ExplosionInteraction.MOB);
                    for (var e : near(point, 3))
                        if (struck.add(e))
                            damage(e, amount);
                }
            }
            case DRAGON_BREATH, FIRE_BREATH, LIGHT_BEAM -> {
                boolean light = spell == LIGHT_BEAM;
                boolean dragon = spell == DRAGON_BREATH;
                return channel(scaled(light ? 100 : 60, 20), true, age -> {
                    beam(light ? 32 + 16 * power : 10, light ? .6 : 1.6,
                        light ? ParticleTypes.END_ROD : dragon ? ParticleTypes.DRAGON_BREATH : ParticleTypes.FLAME, e -> {
                            if (light)
                                SpellEffect.LIGHT_EFFECT.spawn(this, e.getEyePosition());
                            else
                                e.igniteForSeconds(3);
                            if (light || dragon)
                                damage(e, 2 + power);
                        });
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
                    if (e.distanceToSqr(origin) > (radius - 1) * (radius - 1)) {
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
            case EVOKER_FANG -> {
                var forward = look.multiply(1, 0, 1).normalize();
                for (int i = 1; i <= Math.min(64, scaled(12, 2)); i++)
                    fang(origin.add(forward.scale(i)), i);
            }
            case GREATER_EVOKER_FANG -> {
                var point = aim(24);
                for (int r = 0; r <= 4; r++)
                    for (int i = 0; i < Math.max(1, 6 * r); i++)
                        fang(point.add(circle(i * Math.TAU / Math.max(1, 6 * r), r * 1.5)), r * 2);
            }
            case FROSTBITE -> {
                return SpellSequence.heldBurst(player, hand, scaled(120, 80), () -> true, this::frostbite);
            }
            case FANG_AURA, WIND_WHIRL -> {
                int duration = spell == FANG_AURA ? 720 : scaled(80, 40);
                return channel(duration, false, age -> {
                    if (spell == FANG_AURA && age % 36 == 0) {
                        for (int i = 0; i < 12; i++)
                            fang(player.position().add(circle(i * Math.TAU / 12, 3)), i);
                    } else if (spell == WIND_WHIRL && age % 4 == 0) {
                        particles(ParticleTypes.GUST, player.position(), 1, 5);
                        for (var e : near(player.position(), 2)) {
                            damage(e, 2 + 2 * power);
                            push(e, e.position().subtract(player.position()).normalize().scale(.8));
                        }
                    }
                    return true;
                });
            }
            default -> throw new IllegalStateException(spell.name());
        }
        return true;
    }

    private void lightBurst(int count, double range, double height) {
        var start = origin.add(0, height, 0);
        for (int i = 0; i < count; i++) {
            var end = start.add(circle(i * Math.TAU / count, range));
            var hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            SpellEffect.LIGHT_BEAM_EFFECT.spawn(this, start, hit.getLocation().subtract(start));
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
