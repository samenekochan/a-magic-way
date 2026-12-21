package com.github.samenekochan.amagicway.entity;

import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import com.github.samenekochan.amagicway.spell.ElementalSpells;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

@SuppressWarnings("null")
public class TimedSpellEntity extends Entity {
    private static final EntityDataAccessor<Long> START = SynchedEntityData.defineId(TimedSpellEntity.class,
        EntityDataSerializers.LONG);
    private int lifetime;
    private java.util.UUID subject;
    private float damage;
    private boolean frostbite;

    public void follow(LivingEntity entity) {
        subject = entity.getUUID();
        setRot(entity.getYRot(), entity.getXRot());
    }

    // Repeated hits refresh the existing bubble instead of stacking translucent shells.
    public static void enclose(ServerLevel level, LivingEntity target, int duration, boolean small) {
        var type = small ? ModEntities.SMALL_BUBBLE.get() : ModEntities.BUBBLE_TRAP.get();
        for (var bubble : level.getEntities(type, target.getBoundingBox().inflate(2),
                entity -> target.getUUID().equals(entity.subject))) {
            bubble.lifetime = Math.max(bubble.lifetime, (int) bubble.age() + duration);
            return;
        }
        var bubble = new TimedSpellEntity(type, level, duration);
        bubble.follow(target);
        bubble.setPos(target.getBoundingBox().getCenter());
        level.addFreshEntity(bubble);
    }

    public static void frostbite(LivingEntity target, int duration, int strength) {
        if (!(target.level() instanceof ServerLevel level))
            return;
        var type = ModEntities.FREEZE_EFFECT.get();
        if (!level.getEntities(type, target.getBoundingBox().inflate(2),
                shell -> shell.isAlive() && target.getUUID().equals(shell.subject)).isEmpty())
            return;
        var shell = new TimedSpellEntity(type, level, duration);
        shell.setPos(target.position());
        shell.freeze(target, strength);
        shell.frostbite = true;
        if (!level.addFreshEntity(shell))
            return;
        if (target instanceof ServerPlayer player)
            player.setData(ModAttachments.FROZEN_BY, shell.getId());
        else
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 255, false, false));
    }

    public void freeze(LivingEntity target, float damage) {
        follow(target);
        this.damage = damage;
    }

    private void updateEffect(ServerLevel level) {
        if (!(level.getEntity(subject) instanceof LivingEntity target) || !target.isAlive()) {
            discard();
        } else if (getType() == ModEntities.TORNADO.get() && target instanceof ServerPlayer caster) {
            ElementalSpells.swirl(caster, position());
        } else if (getType() == ModEntities.BUBBLE_TRAP.get() || getType() == ModEntities.SMALL_BUBBLE.get()) {
            if (!target.hasEffect(net.minecraft.world.effect.MobEffects.LEVITATION))
                discard();
            else
                setPos(target.getBoundingBox().getCenter());
        } else if (getType() == ModEntities.FREEZE_EFFECT.get()) {
            if (frostbite && target instanceof ServerPlayer player && player.getData(ModAttachments.FROZEN_BY) != getId())
                player.setData(ModAttachments.FROZEN_BY, getId());
            if (target.onGround()) {
                target.setDeltaMovement(0, 0, 0);
                target.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
            } else {
                target.setDeltaMovement(0, -.5, 0);
                setPos(target.position());
            }
            if (level.getGameTime() % 40 != 0)
                target.hurt(level.damageSources().magic(), damage);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (frostbite && subject != null && level() instanceof ServerLevel server
                && server.getEntity(subject) instanceof ServerPlayer player
                && player.getData(ModAttachments.FROZEN_BY) == getId())
            player.setData(ModAttachments.FROZEN_BY, 0);
        super.remove(reason);
    }

    public TimedSpellEntity(EntityType<? extends TimedSpellEntity> type, Level level, int lifetime) {
        super(type, level);
        this.lifetime = lifetime;
        setNoGravity(true);
        if (!level.isClientSide)
            entityData.set(START, level.getGameTime());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(START, -1L);
    }

    public void setLifetime(int ticks) {
        if (ticks < 1)
            throw new IllegalArgumentException("Lifetime must be positive");
        lifetime = ticks;
    }

    // Late viewers and reloaded chunks must not replay the rise.
    public long age() {
        long start = entityData.get(START);
        return start < 0 ? 0 : Math.max(0, level().getGameTime() - start);
    }

    @Override
    public void tick() {
        super.tick();
        if (getDeltaMovement().lengthSqr() > 0)
            move(MoverType.SELF, getDeltaMovement());
        if (!level().isClientSide && age() >= lifetime)
            discard();
        else if (subject != null && level() instanceof ServerLevel server)
            updateEffect(server);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128 * 128;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putLong("Start", entityData.get(START));
        tag.putInt("Lifetime", lifetime);
        if (subject != null)
            tag.putUUID("Subject", subject);
        tag.putFloat("Damage", damage);
        if (frostbite)
            tag.putBoolean("Frostbite", true);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Subject"))
            subject = tag.getUUID("Subject");
        damage = tag.getFloat("Damage");
        frostbite = tag.getBoolean("Frostbite");
        if (tag.getInt("Lifetime") > 0)
            lifetime = tag.getInt("Lifetime");
        if (tag.contains("Start"))
            entityData.set(START, tag.getLong("Start"));
    }
}
