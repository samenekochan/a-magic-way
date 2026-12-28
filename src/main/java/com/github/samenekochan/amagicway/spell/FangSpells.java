package com.github.samenekochan.amagicway.spell;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class FangSpells {
    private FangSpells() {}

    // The original 7x7 grids repeat by quarter turns. Store only the first quadrant.
    private static final int[][] AURA = {{0, -3}, {-1, -3}, {-2, -2}, {-3, -1}};

    static void aura(SpellCast cast) {
        auraStep(cast, 0);
        SpellTimeline.run(cast.player, 30, age -> {
            if (age % 2 == 0)
                auraStep(cast, age / 2);
            return true;
        }, () -> {});
    }

    private static void auraStep(SpellCast cast, int step) {
        var cell = AURA[step % 4];
        var delta = new Vec3(cell[0], 3, cell[1]).yRot((float) (step / 4 * Math.PI / 2));
        spawn(cast, cast.player.position().add(rotate(delta, cast.player.getYRot())), false);
    }

    static void line(SpellCast cast) {
        double distance = Math.min(64, 12 + 2 * cast.power);
        for (int i = 2; i < distance; i++)
            spawn(cast, cast.player.getEyePosition().add(cast.look.scale(i + .01)), false);
    }

    static void buffer(SpellCast cast, Vec3 point) {
        SpellEffect.AREA_CIRCLE_BLAST.spawn(cast, point.add(0, .2, 0), new Vec3(1, 1, 1));
        SpellTimeline.run(cast.player, 9, age -> {
            if (age == 9)
                spawn(cast, point, false);
            return true;
        }, () -> {});
    }

    static void greater(SpellCast cast) {
        wave(cast, null, 0);
        SpellTimeline.run(cast.player, 14, age -> {
            if (age % 2 != 0)
                return true;
            if (age < 14) {
                wave(cast, null, age / 2);
            } else {
                for (int x : new int[]{-6, 6})
                    for (int z : new int[]{-6, 6}) {
                        var center = cast.player.position().add(rotate(new Vec3(x, 3, z), cast.player.getYRot()));
                        spawn(cast, center, true);
                        SpellTimeline.run(cast.player, 28, tick -> {
                            if (tick % 4 == 0)
                                wave(cast, center, tick / 4 - 1);
                            return true;
                        }, () -> {});
                    }
            }
            return true;
        }, () -> {});
    }

    private static Vec3 rotate(Vec3 offset, float yaw) {
        return offset.yRot((float) Math.toRadians(180 - yaw));
    }

    private static void wave(SpellCast cast, @javax.annotation.Nullable Vec3 corner, int stage) {
        var center = corner == null ? cast.player.position() : corner;
        float yaw = corner == null ? cast.player.getYRot()
            : (float) Math.toDegrees(Math.atan2(center.x - cast.origin.x, cast.origin.z - center.z));
        if (stage == 6) {
            rays(cast, center, yaw, corner == null);
            return;
        }
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                int sum = Math.abs(x) + Math.abs(z);
                int edge = Math.max(Math.abs(x), Math.abs(z));
                boolean active = switch (stage) {
                    case 0 -> sum == 1;
                    case 1 -> edge == 1;
                    case 2 -> sum == 2;
                    case 3 -> edge == 2 && sum <= 3;
                    case 4 -> sum == 3;
                    default -> sum == 4 || edge == 3 && sum == 3;
                };
                if (active)
                    spawn(cast, center.add(rotate(new Vec3(x * 1.5, 3, z * 1.5), yaw)), true);
            }
        }
    }

    private static void rays(SpellCast cast, Vec3 center, float yaw, boolean primary) {
        for (int i = 0; i < 8; i++) {
            var direction = rotate(new Vec3(0, 0, 1), yaw + i * 45);
            var start = center.add(0, primary ? cast.player.getEyeHeight() : 0, 0).add(direction.scale(2));
            SpellTimeline.run(cast.player, 10, age -> {
                double speed = primary ? .75 : .5;
                var point = start.add(direction.scale(age * speed));
                var hit = cast.level.clip(new ClipContext(point.subtract(direction.scale(speed)), point,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, cast.player));
                if (hit.getType() != HitResult.Type.MISS)
                    return false;
                if (primary || age % 2 == 0)
                    spawn(cast, point, true);
                return true;
            }, () -> {});
        }
    }

    private static void spawn(SpellCast cast, Vec3 point, boolean fire) {
        if (!cast.level.isLoaded(BlockPos.containing(point)) || !cast.level.getWorldBorder().isWithinBounds(BlockPos.containing(point)))
            return;
        var hit = cast.level.clip(new ClipContext(point.add(0, 1, 0), point.subtract(0, 64, 0),
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, cast.player));
        if (hit.getType() == HitResult.Type.MISS)
            return;
        var at = hit.getLocation();
        if (fire && at.distanceToSqr(cast.player.position()) < 2.25)
            return;
        var fang = new EvokerFangs(cast.level, at.x, at.y, at.z, cast.player.getYRot() * .0174533F, 0, cast.player);
        if (cast.level.addFreshEntity(fang) && fire)
            cast.near(at, 1.5).forEach(e -> cast.ignite(e, 5));
    }
}
