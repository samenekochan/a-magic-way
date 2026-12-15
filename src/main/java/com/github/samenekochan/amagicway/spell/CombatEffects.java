package com.github.samenekochan.amagicway.spell;

import static com.github.samenekochan.amagicway.spell.AdvancedSpell.*;
import com.github.samenekochan.amagicway.AMagicWay;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
@SuppressWarnings("null")
final class CombatEffects {
    private static final Map<ServerPlayer, SpellCast> ATTACKS = new HashMap<>();
    private static final Map<ServerPlayer, SpellCast> SHIELDS = new HashMap<>();
    private static final Map<ServerPlayer, LivingEntity> LINKS = new HashMap<>();
    private static final Map<ServerPlayer, LivingEntity> MARKS = new HashMap<>();

    private CombatEffects() {}

    static LivingEntity marked(ServerPlayer player) {
        var target = MARKS.get(player);
        return target != null && target.isAlive() && target.level() == player.level() ? target : null;
    }

    static boolean cast(SpellCast c) {
        var player = c.player;
        if (c.spell == TARGETING_SHOOT || c.spell == ALTERNATE_DAMAGE) {
            var target = c.target(64);
            if (target == null)
                return false;
            boolean mark = c.spell == TARGETING_SHOOT;
            var map = mark ? MARKS : LINKS;
            if (map.putIfAbsent(player, target) != null)
                return false;
            int duration = mark ? c.scaled(150, 80) : 300;
            if (mark)
                SpellCast.buff(target, MobEffects.GLOWING, duration, 0);
            SpellTimeline.run(player, duration, age -> {
                if (age % 4 == 0)
                    c.particles(mark ? ParticleTypes.CRIT : ParticleTypes.SOUL, target.getEyePosition(), .2, 2);
                return target.isAlive() && target.level() == c.level;
            }, () -> map.remove(player, target));
        } else if (c.spell == AEGIS) {
            SHIELDS.put(player, c);
            SpellTimeline.run(player, 400, age -> {
                c.particles(ParticleTypes.ENCHANTED_HIT, player.getEyePosition().add(SpellCast.circle(age * .2, 1.4)), .3, 4);
                return SHIELDS.get(player) == c;
            }, () -> SHIELDS.remove(player, c));
        } else {
            ATTACKS.put(player, c);
            int duration = switch (c.spell) {
                case POISONUS_ATTACK -> c.scaled(250, 60);
                case CHAIN_DAMAGE -> c.scaled(205, 40);
                default -> 200;
            };
            SpellTimeline.run(player, duration, age -> ATTACKS.get(player) == c, () -> ATTACKS.remove(player, c));
        }
        return true;
    }

    @SubscribeEvent
    static void guard(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().getEntity() == null
                || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;
        if (SHIELDS.containsKey(player)) {
            event.setCanceled(true);
            return;
        }
        var other = LINKS.get(player);
        if (other != null && other.isAlive() && other.level() == player.level()) {
            // Unattributed magic cannot trigger a second link.
            if (other.hurt(player.damageSources().magic(), event.getAmount()))
                event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void attack(LivingDamageEvent.Post event) {
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer player)
                || !event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
                || event.getNewDamage() <= 0)
            return;
        var c = ATTACKS.get(player);
        var target = event.getEntity();
        if (c == null || !c.enemy(target))
            return;
        if (c.spell != CHAIN_DAMAGE)
            ATTACKS.remove(player);
        switch (c.spell) {
            case ELECTROCUTE -> {
                c.lightning(target.position());
                c.chain(target);
            }
            case GRAVITY_PULL_ATTACK -> pull(c, target.position());
            case BURNING_SLASH -> {
                target.igniteForSeconds(c.scaled(2, 1));
                c.near(target.position(), 6).forEach(e -> e.igniteForSeconds(c.scaled(2, 1)));
            }
            case POISONUS_ATTACK -> SpellCast.buff(target, MobEffects.POISON, c.scaled(30, 10), 1);
            case CHAIN_DAMAGE -> c.chain(target);
            default -> throw new IllegalStateException(c.spell.name());
        }
    }

    static void pull(SpellCast c, Vec3 center) {
        c.repeat(20, 2, age -> {
            c.particles(ParticleTypes.REVERSE_PORTAL, center, 1, 12);
            for (var entity : c.near(center, 4))
                SpellCast.push(entity, center.subtract(entity.position()).normalize().scale(1.25));
        });
    }
}
