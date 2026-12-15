package com.github.samenekochan.amagicway.spell;

import static com.github.samenekochan.amagicway.spell.AdvancedSpell.*;
import com.github.samenekochan.amagicway.AMagicWay;
import java.util.Comparator;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
@SuppressWarnings("null")
final class Summons {
    private static final String OWNER = "amw:summoner";
    private static final String END = "amw:summon_end";
    private Summons() {}

    static boolean owned(ServerPlayer owner, Entity entity) {
        return entity instanceof Mob && entity.getPersistentData().hasUUID(OWNER)
            && entity.getPersistentData().getUUID(OWNER).equals(owner.getUUID());
    }

    @SubscribeEvent
    static void preventFriendlyFire(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || event.getNewAboutToBeSetTarget() == null
                || !mob.getPersistentData().hasUUID(OWNER))
            return;
        var owner = mob.getPersistentData().getUUID(OWNER);
        var target = event.getNewAboutToBeSetTarget();
        if (target.getUUID().equals(owner) || target instanceof Player
                || target.getPersistentData().hasUUID(OWNER) && owner.equals(target.getPersistentData().getUUID(OWNER)))
            event.setCanceled(true);
    }

    @SubscribeEvent
    static void drops(LivingDropsEvent event) {
        if (event.getEntity().getPersistentData().hasUUID(OWNER))
            event.setCanceled(true);
    }

    @SubscribeEvent
    static void experience(LivingExperienceDropEvent event) {
        if (event.getEntity().getPersistentData().hasUUID(OWNER))
            event.setCanceled(true);
    }

    @SubscribeEvent
    static void expiry(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Mob mob && !mob.level().isClientSide && mob.tickCount % 20 == 0
                && mob.getPersistentData().hasUUID(OWNER)
                && (mob.level().getGameTime() >= mob.getPersistentData().getLong(END)
                    || mob.level().getPlayerByUUID(mob.getPersistentData().getUUID(OWNER)) == null))
            mob.discard();
    }

    static boolean cast(SpellCast c) {
        EntityType<? extends Mob> type = switch (c.spell) {
            case UNDEAD_ARMY, ZOMBIE_SERVANT -> EntityType.ZOMBIE;
            case SKULL_ARMY, SKELETON_SERVANT -> EntityType.SKELETON;
            case BEES_ARMY -> EntityType.BEE;
            case VEX_ARMY -> EntityType.VEX;
            case IRON_GOLEM_GUARD -> EntityType.IRON_GOLEM;
            case ASTRAL_MOUNT -> EntityType.SKELETON_HORSE;
            case ICE_SCULPTURE -> EntityType.SNOW_GOLEM;
            case DECOY_OBELISK -> EntityType.IRON_GOLEM;
            default -> throw new IllegalStateException(c.spell.name());
        };
        int count = switch (c.spell) {
            case UNDEAD_ARMY, SKULL_ARMY, VEX_ARMY -> 3;
            case BEES_ARMY -> 5;
            default -> 1;
        };
        int lifetime = switch (c.spell) {
            case BEES_ARMY -> 450;
            case SKELETON_SERVANT, ZOMBIE_SERVANT -> 6000;
            case ICE_SCULPTURE -> 560;
            case DECOY_OBELISK, IRON_GOLEM_GUARD -> 600;
            default -> 1200;
        };
        boolean decoy = c.spell == ICE_SCULPTURE || c.spell == DECOY_OBELISK;
        boolean spawned = false;
        for (int i = 0; i < count; i++) {
            var mob = type.create(c.level);
            if (mob == null)
                continue;
            var pos = count > 1 ? c.origin.add(SpellCast.circle(i * Math.TAU / count, 2)) :
                c.spell == ASTRAL_MOUNT ? c.origin : c.floor(c.aim(c.spell == DECOY_OBELISK ? 18 : 16));
            mob.setPos(pos);
            if (!c.level.isLoaded(mob.blockPosition()) || !c.level.getWorldBorder().isWithinBounds(mob.blockPosition()))
                continue;
            mob.getPersistentData().putUUID(OWNER, c.player.getUUID());
            mob.getPersistentData().putLong(END, c.level.getGameTime() + lifetime);
            mob.setPersistenceRequired();
            mob.setCanPickUpLoot(false);
            if (mob instanceof AbstractSkeleton skeleton)
                skeleton.setItemSlot(EquipmentSlot.MAINHAND, Items.BOW.getDefaultInstance());
            if (decoy)
                mob.setNoAi(true);
            if (!c.level.addFreshEntity(mob))
                continue;
            spawned = true;
            if (mob instanceof AbstractHorse horse) {
                horse.setTamed(true);
                horse.setOwnerUUID(c.player.getUUID());
                horse.equipSaddle(Items.SADDLE.getDefaultInstance(), null);
                c.player.startRiding(horse, true);
            }
            SpellTimeline.run(c.player, lifetime, age -> {
                if (!mob.isAlive() || mob.level() != c.level)
                    return false;
                if (age % 10 != 1)
                    return true;
                c.particles(decoy ? ParticleTypes.SNOWFLAKE : ParticleTypes.ENCHANT, mob.position(), .4, 4);
                var enemies = c.near(mob.position(), 16).stream().filter(e -> e instanceof Monster).toList();
                if (decoy) {
                    for (var enemy : enemies) {
                        ((Mob) enemy).setTarget(mob);
                        if (enemy.distanceTo(mob) <= 3)
                            c.damage(enemy, 2);
                    }
                } else if (!(mob instanceof AbstractHorse)) {
                    var enemy = enemies.stream().min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
                    mob.setTarget(enemy);
                    if (enemy != null && c.spell == BEES_ARMY) {
                        mob.getNavigation().moveTo(enemy, 1.4);
                        if (mob.distanceTo(enemy) < 2)
                            c.damage(enemy, 2);
                    } else if (enemy == null && mob.distanceTo(c.player) > 5)
                        mob.getNavigation().moveTo(c.player, 1.2);
                }
                return true;
            }, mob::discard);
        }
        return spawned;
    }
}
