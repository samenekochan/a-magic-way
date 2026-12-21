package com.github.samenekochan.amagicway.entity;

import javax.annotation.Nullable;
import com.github.samenekochan.amagicway.registry.ModBlocks;
import com.github.samenekochan.amagicway.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class LightOrb extends TimedSpellEntity {
    @Nullable
    private Vec3 destination;

    public LightOrb(EntityType<? extends LightOrb> type, Level level) {
        super(type, level, 1200);
    }

    @Nullable
    public static LightOrb summon(ServerPlayer caster, @Nullable Vec3 target) {
        var level = caster.serverLevel();
        if (target != null && !level.isLoaded(BlockPos.containing(target)))
            return null;
        var orb = new LightOrb(ModEntities.LIGHT_SOURCE.get(), level);
        orb.setPos(caster.position());
        if (target != null) {
            orb.destination = visibleTarget(caster, target);
            // A low wall may block the path from the feet but leave the sight line clear.
            if (orb.blocked(caster, orb.destination))
                orb.setPos(caster.getEyePosition());
        }
        return level.addFreshEntity(orb) ? orb : null;
    }

    private static Vec3 visibleTarget(ServerPlayer caster, Vec3 target) {
        var eye = caster.getEyePosition();
        // Extend just beyond a face hit so both sides of a wall get the same clearance.
        var end = target.add(target.subtract(eye).normalize().scale(.01));
        var hit = caster.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, caster));
        if (hit.getType() == HitResult.Type.MISS)
            return target;
        var normal = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
        return hit.getLocation().add(normal.scale(.35));
    }

    private boolean blocked(ServerPlayer caster, Vec3 target) {
        return level().clip(new ClipContext(position(), target, ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, caster)).getType() == HitResult.Type.BLOCK;
    }

    // Light Source uses the original formation offset rotated by yaw - 180 degrees.
    public void follow(ServerPlayer caster) {
        var forward = Vec3.directionFromRotation(0, caster.getYRot());
        var target = caster.position().add(forward).add(-1.5 * forward.z, 1.2, 1.5 * forward.x);
        var goal = visibleTarget(caster, target);
        // Recover when the player walks around a corner or teleports.
        if (distanceToSqr(caster) > 64 || blocked(caster, goal))
            setPos(caster.getEyePosition());
        steer(goal, .5, .2);
    }

    private void steer(Vec3 target, double strength, double deadzone) {
        var delta = target.subtract(position());
        double distance = delta.length();
        setDeltaMovement(distance < deadzone ? Vec3.ZERO : delta.scale(Math.min(1, strength / (distance + .1))));
    }

    @Override
    public void tick() {
        if (!level().isClientSide && destination != null) {
            if (age() <= 1100)
                steer(destination, .3, 0);
            else
                setDeltaMovement(Vec3.ZERO);
        }
        super.tick();
        if (level().isClientSide || !isAlive())
            return;
        var pos = blockPosition();
        if (level().isLoaded(pos) && level().isEmptyBlock(pos))
            level().setBlockAndUpdate(pos, ModBlocks.LIGHT.get().defaultBlockState());
    }

    // The follow channel is transient. Only Illuminate can outlive the caster.
    @Override
    public boolean shouldBeSaved() {
        return destination != null && super.shouldBeSaved();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (destination != null) {
            tag.putDouble("TargetX", destination.x);
            tag.putDouble("TargetY", destination.y);
            tag.putDouble("TargetZ", destination.z);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        destination = tag.contains("TargetX")
            ? new Vec3(tag.getDouble("TargetX"), tag.getDouble("TargetY"), tag.getDouble("TargetZ"))
            : position();
    }
}
