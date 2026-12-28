package com.github.samenekochan.amagicway.entity;

import com.github.samenekochan.amagicway.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

// #anchor Entities : Dirt wall and solid_entity<h3>
@SuppressWarnings("null")
public final class WallEntity extends TimedSpellEntity {
    public static final int LIFETIME = 200;
    private static final EntityDataAccessor<Boolean> DIRT_SEGMENT =
        SynchedEntityData.defineId(WallEntity.class, EntityDataSerializers.BOOLEAN);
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
            if (segment != null) {
                segment.entityData.set(DIRT_SEGMENT, true);
                segment.setPos(center.add(step.scale(i)));
            }
            if (segment == null || !level.addFreshEntity(segment)) {
                placed.forEach(WallEntity::discard);
                return false;
            }
            placed.add(segment);
        }
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DIRT_SEGMENT, false);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (entityData.get(DIRT_SEGMENT))
            tag.putBoolean("DirtSegment", true);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(DIRT_SEGMENT, tag.getBoolean("DirtSegment"));
    }

    // MV crosshair targeting and projectiles check pickability separately from movement.
    @Override
    public boolean isPickable() {
        return canBeCollidedWith() && entityData.get(DIRT_SEGMENT);
    }

    // Level.clip only tests blocks. Treat the nearest dirt segment as a solid face for spell rays.
    @Nullable
    public static BlockHitResult clip(Level level, Vec3 start, Vec3 end) {
        BlockHitResult nearest = null;
        for (var wall : level.getEntitiesOfClass(WallEntity.class, new AABB(start, end).inflate(.001),
                WallEntity::isPickable)) {
            var box = wall.getBoundingBox();
            var pos = wall.blockPosition();
            if (box.contains(start)) {
                var ray = start.subtract(end);
                return new BlockHitResult(start, Direction.getNearest(ray.x, ray.y, ray.z), pos, true);
            }
            var hit = AABB.clip(List.of(box), start, end, BlockPos.ZERO);
            if (hit != null && (nearest == null || start.distanceToSqr(hit.getLocation())
                    < start.distanceToSqr(nearest.getLocation())))
                nearest = hit.withPosition(pos);
        }
        return nearest;
    }

    public static BlockHitResult clip(Level level, Vec3 start, BlockHitResult block) {
        var wall = clip(level, start, block.getLocation());
        return wall == null ? block : wall;
    }

    public static boolean blocksDirectHit(Entity attacker, Entity target) {
        return clip(target.level(), attacker.getEyePosition(), target.getBoundingBox().getCenter()) != null;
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
