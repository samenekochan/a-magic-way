package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.entity.DecoyObelisk;
import com.github.samenekochan.amagicway.entity.IceSculpture;
import com.github.samenekochan.amagicway.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("null")
final class HealingSpells {
    private HealingSpells() {}

    // #anchor Devine Healing : Capture players once and follow them for the channel.
    static boolean devine(SpellCast cast) {
        var bounds = new AABB(cast.origin, cast.origin).inflate(4, 2, 4);
        var targets = cast.level.getEntitiesOfClass(ServerPlayer.class, bounds, HealingSpells::eligible);
        if (!targets.contains(cast.player))
            targets.add(cast.player);
        float amount = (float) (.2 * (1 + cast.power));
        boolean started = SpellSequence.heldBurst(cast.player, cast.hand, 200, 5,
            () -> cast.player.level() == cast.level, () -> {
                targets.removeIf(target -> !eligible(target) || target.level() != cast.level);
                targets.forEach(target -> heal(target, amount));
                return !targets.isEmpty();
            });
        if (started)
            SpellEffect.MAGIC_SWIRL.spawn(cast, cast.origin.add(0, 1, 0), new Vec3(4, .5, 0));
        return started;
    }

    // #anchor Area Heals : Rescan the stationary volume on every pulse.
    static boolean area(SpellCast cast) {
        return area(cast, cast.origin);
    }

    static boolean area(SpellCast cast, Vec3 center) {
        boolean arrow = cast.spell == AdvancedSpell.HEALING_ARROW;
        var bounds = new AABB(center, center).inflate(arrow ? 2 : 4);
        var floor = center.add(0, .01, 0);
        SpellEffect.AREA_BOX.spawn(cast, floor, new Vec3(arrow ? 4 : 8, 1, .25));
        SpellEffect.AREA_BOX.spawn(cast, floor, new Vec3(arrow ? .3 : .6, .5, .25));
        SpellEffect.AREA_BOX.spawn(cast, floor, new Vec3(arrow ? .2 : .35, 2.5, .5));
        float amount = (float) ((arrow ? .2 : .3) * (1 + cast.power));
        // burstCast waits four ticks before its first pulse and includes countdown zero.
        SpellTimeline.run(cast.player, 204, age -> {
            if (age % 4 == 0) {
                SpellEffect.POTION_EFFECT.spawn(cast, center, arrow ? new Vec3(2, 20, 1) : new Vec3(5, 40, 1));
                for (var target : cast.level.getEntitiesOfClass(LivingEntity.class, bounds, HealingSpells::friendly))
                    heal(target, amount);
            }
            return true;
        }, () -> {});
        return true;
    }

    // #anchor Book Of Healing : Mobile aura, no forced slot or self-healing
    static boolean book(SpellCast cast) {
        var caster = cast.player;
        double radius = Math.min(64, 7 + cast.power);
        float amount = (float) (.1 * (1 + cast.power));
        var targets = new java.util.ArrayList<LivingEntity>();
        boolean started = cast.channel(cast.scaled(400, 50) + 2, false, age -> {
            if (caster.level() != cast.level)
                return false;
            if (age % 2 != 0) {
                var center = caster.position();
                var box = new AABB(center, center).inflate(radius);
                targets.clear();
                for (var target : cast.level.getEntitiesOfClass(LivingEntity.class, box, HealingSpells::friendly)) {
                    if (target == caster || target.distanceToSqr(center) > radius * radius)
                        continue;
                    heal(target, amount);
                    targets.add(target);
                }
            }
            // Each two-tick pulse keeps drawing the link between the moving endpoints.
            for (var target : targets)
                if (eligible(target) && target.level() == cast.level)
                    link(cast, target);
            return true;
        });
        if (started)
            caster.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.amw.cancel_storm"), true);
        return started;
    }

    private static void link(SpellCast cast, LivingEntity target) {
        var delta = cast.player.position().subtract(target.position());
        if (delta.lengthSqr() <= 64 * 64)
            SpellEffect.HEALING_LINK.spawn(cast, target.position().add(0, 1, 0), delta);
    }

    // #anchor Burning Heals : The visual stays at impact, the pulses follow a hit entity.
    static boolean burning(SpellCast cast) {
        var hit = BasicSpells.atView(cast.player, 72);
        var origin = hit.position();
        if (!cast.level.isLoaded(BlockPos.containing(origin)))
            return false;
        var spirit = ElementalSpells.summon(cast.level, ModEntities.FIREFLIES_SOUL.get(), origin.add(0, 1.2, 0), 300);
        if (spirit == null)
            return false;
        SpellEffect.BURNING_ZONE.spawn(cast, origin.add(0, .01, 0));
        float amount = (float) (.6 + .2 * cast.power);
        float seconds = (float) (1 + cast.power);
        var anchor = hit.entity();
        SpellTimeline.run(cast.player, 304, age -> {
            if (anchor != null && (!anchor.isAlive() || anchor.level() != cast.level))
                return false;
            var point = anchor == null ? origin : anchor.position();
            if (age <= 203 && age % 7 == 0 && spirit.isAlive() && spirit.getY() < point.y + 2)
                spirit.setDeltaMovement(0, .01, 0);
            if (spirit.isAlive() && spirit.getY() >= point.y + 2)
                spirit.setDeltaMovement(Vec3.ZERO);
            if (age % 4 != 0)
                return true;
            var bounds = new AABB(point.add(-4, 0, -4), point.add(4, 4, 4));
            for (var target : cast.level.getEntitiesOfClass(LivingEntity.class, bounds, HealingSpells::eligible)) {
                if (target instanceof ArmorStand || target instanceof DecoyObelisk || target instanceof IceSculpture)
                    continue;
                if (friendly(target))
                    heal(target, amount);
                // The source applies fire in a separate scan without a monster filter.
                if (target instanceof Player other && (other.isCreative() || !cast.player.canHarmPlayer(other)))
                    continue;
                ElementalSpells.setFire(target, seconds);
            }
            return true;
        }, () -> {});
        return true;
    }

    private static boolean eligible(LivingEntity entity) {
        return entity.isAlive() && !entity.isSpectator() && !entity.isRemoved();
    }

    private static boolean friendly(LivingEntity entity) {
        return eligible(entity) && !(entity instanceof Enemy) && entity.getType().getCategory() != MobCategory.MONSTER
            && !(entity instanceof ArmorStand || entity instanceof DecoyObelisk || entity instanceof IceSculpture);
    }

    private static void heal(LivingEntity target, float amount) {
        target.heal(amount);
        if (target instanceof Player && target.getServer().getTickCount() % 4 == 0)
            target.addEffect(new MobEffectInstance(MobEffects.SATURATION, 1, 1, false, false));
    }
}
