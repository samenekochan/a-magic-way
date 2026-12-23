package com.github.samenekochan.amagicway.entity;

import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.spell.ElementalSpells;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

// #anchor Entities : Basic spell projectiles
@SuppressWarnings("null")
public final class SpellProjectile extends ThrowableProjectile {
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(SpellProjectile.class,
        EntityDataSerializers.INT);
    private final double gravity;
    private boolean armed;
    private double power;
    private double radiusBonus;

    public void configure(double power, double radiusBonus, boolean linear) {
        armed = true;
        this.power = power;
        this.radiusBonus = radiusBonus;
        setNoGravity(linear);
    }

    public SpellProjectile(EntityType<? extends SpellProjectile> type, Level level, double gravity) {
        super(type, level);
        this.gravity = gravity;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(VARIANT, 0);
    }

    public void thunder(float damage) {
        entityData.set(VARIANT, 2);
        power = damage;
        setNoGravity(true);
    }

    public void wind(double power, boolean burst) {
        entityData.set(VARIANT, burst ? 4 : 3);
        configure(power, 0, true);
    }

    public boolean windOrb() {
        return entityData.get(VARIANT) == 3 || windBurst();
    }

    public boolean windBurst() {
        return entityData.get(VARIANT) == 4;
    }

    public void fireVolley() {
        entityData.set(VARIANT, 6);
        configure(0, 0, true);
    }

    public boolean isVolley() {
        return entityData.get(VARIANT) == 6;
    }

    public void explosive(double power) {
        entityData.set(VARIANT, 5);
        configure(power, 0, true);
    }

    public boolean explosive() {
        return entityData.get(VARIANT) == 5;
    }

    public boolean thunderOrb() {
        return entityData.get(VARIANT) == 2;
    }

    public boolean waterOrb() {
        return entityData.get(VARIANT) == 1;
    }

    public void setWaterOrb(boolean water) {
        entityData.set(VARIANT, water ? 1 : 0);
    }

    @Override
    protected double getDefaultGravity() {
        return gravity;
    }

    @Override
    public void tick() {
        var velocity = getDeltaMovement();
        super.tick();
        if (isNoGravity() && (!thunderOrb() || getDeltaMovement().lengthSqr() > 0))
            setDeltaMovement(velocity);
        if (isVolley() && !level().isClientSide && !isRemoved() && tickCount < 100)
            ElementalSpells.volley(this, position(), 1.6);
        if (thunderOrb() && !level().isClientSide && tickCount % 10 == 0)
            com.github.samenekochan.amagicway.spell.ThunderShots.pulse(this, (float) power);
        if (level().isClientSide && getType() == ModEntities.ORB_DUMMY.get())
            level().addParticle(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 0, 0, 0);
        if (!level().isClientSide && !isRemoved() && tickCount >= (windOrb() ? 40 : explosive() ? 80 : isVolley() ? 100 : 200)) {
            if (armed && isNoGravity())
                ElementalSpells.impact(this, position(), power, radiusBonus);
            discard();
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        if (thunderOrb()) {
            setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            return;
        }
        super.onHit(hit);
        if (!level().isClientSide && !isRemoved()) {
            if (armed) {
                if (getType() == ModEntities.MAGIC_ICICLE.get() && hit instanceof EntityHitResult direct)
                    ElementalSpells.pierce(this, direct.getEntity());
                ElementalSpells.impact(this, hit.getLocation(), power, radiusBonus);
            }
            discard();
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128 * 128;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", entityData.get(VARIANT));
        tag.putInt("Age", tickCount);
        tag.putBoolean("Armed", armed);
        tag.putDouble("Power", power);
        tag.putDouble("RadiusBonus", radiusBonus);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(VARIANT, tag.getInt("Variant"));
        tickCount = tag.getInt("Age");
        armed = tag.getBoolean("Armed");
        power = tag.getDouble("Power");
        radiusBonus = tag.getDouble("RadiusBonus");
    }
}
