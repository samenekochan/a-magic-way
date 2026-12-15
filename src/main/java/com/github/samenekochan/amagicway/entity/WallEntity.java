package com.github.samenekochan.amagicway.entity;

import com.github.samenekochan.amagicway.registry.ModEntities;
import java.util.ArrayList;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

// #anchor Entities : Dirt wall and solid_entity<h3>
@SuppressWarnings("null")
public final class WallEntity extends TimedSpellEntity {
    public static final int LIFETIME = 200;
    private final boolean solid;

    public WallEntity(EntityType<? extends WallEntity> type, Level level, boolean solid) {
        super(type, level, LIFETIME);
        this.solid = solid;
    }

    // Five overlapping axis-aligned boxes follow the rotated formation.
    public static boolean place(ServerLevel level, Vec3 center, float yaw) {
        var step = new Vec3(.6, 0, 0).yRot((float) Math.toRadians(-yaw));
        var edge = step.scale(2);
        var bounds = new AABB(center.subtract(edge), center.add(edge)).inflate(.5, 0, .5).expandTowards(0, 3, 0);
        if (bounds.minY < level.getMinBuildHeight() || bounds.maxY > level.getMaxBuildHeight()
            || !level.getWorldBorder().isWithinBounds(bounds))
            return false;
        for (int x = SectionPos.blockToSectionCoord(bounds.minX); x <= SectionPos.blockToSectionCoord(bounds.maxX); x++)
            for (int z = SectionPos.blockToSectionCoord(bounds.minZ); z <= SectionPos.blockToSectionCoord(bounds.maxZ); z++)
                if (level.getChunkSource().getChunkNow(x, z) == null)
                    return false;
        var wall = ModEntities.DIRT_WALL.get().create(level);
        if (wall == null)
            return false;
        wall.moveTo(center, yaw, 0);
        if (!level.addFreshEntity(wall))
            return false;

        var placed = new ArrayList<WallEntity>(6);
        placed.add(wall);

        for (int i = -2; i <= 2; i++) {
            var segment = ModEntities.SOLID_ENTITY.get().create(level);
            if (segment != null)
                segment.setPos(center.add(step.scale(i)));
            if (segment == null || !level.addFreshEntity(segment)) {
                placed.forEach(WallEntity::discard);
                return false;
            }
            placed.add(segment);
        }
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return solid && !isRemoved();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return !solid && distance < 128 * 128;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(2.2, 3.5, 2.2);
    }
}
