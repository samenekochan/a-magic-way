package com.github.samenekochan.amagicway.spell;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// #anchor Blood Pool : One scan per cast, even where the pools overlap.
final class BloodPool {
    private final SpellCast cast;
    private final List<Vec3> pools = new ArrayList<>();
    private final Map<LivingEntity, Integer> marked = new HashMap<>();
    private final Map<BlockPos, Trail> trails = new HashMap<>();

    private record Trail(Vec3 point, int start) {}

    private BloodPool(SpellCast cast) {
        this.cast = cast;
    }

    static void start(SpellCast cast, Vec3 center) {
        var pool = new BloodPool(cast);
        var random = cast.player.getRandom();
        for (int i = 0; i < 12; i++) {
            var point = cast.floor(center.add(random.nextDouble() * 12 - 6, 6, random.nextDouble() * 12 - 6));
            pool.pools.add(point);
            AreaSpells.floorSmoke(cast, point, 4, true);
        }
        SpellTimeline.run(cast.player, 351, pool::tick, () -> {});
    }

    private void scan(Vec3 point, int radius, int age) {
        for (var victim : cast.near(point.add(0, 1, 0), radius))
            marked.put(victim, age + 50);
    }

    private boolean tick(int age) {
        if (age % 4 == 0)
            for (var point : pools)
                scan(point, 4, age);
        trails.values().removeIf(trail -> age - trail.start >= 104);
        for (var trail : trails.values())
            if ((age - trail.start) % 8 == 0)
                scan(trail.point, 2, age);
        if (age % 3 == 0) {
            marked.entrySet().removeIf(entry -> age >= entry.getValue() || !cast.enemy(entry.getKey())
                || entry.getKey().level() != cast.level);
            for (var victim : marked.keySet()) {
                cast.damage(victim, 1);
                var point = cast.floor(victim.position());
                if (trails.putIfAbsent(BlockPos.containing(point), new Trail(point, age)) == null)
                    AreaSpells.floorSmoke(cast, point, 2, true);
            }
        }
        return true;
    }
}
