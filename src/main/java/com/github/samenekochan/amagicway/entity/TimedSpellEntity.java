package com.github.samenekochan.amagicway.entity;

import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.spell.MagicDefense;
import com.github.samenekochan.amagicway.spell.MagicFreeze;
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
    private static final EntityDataAccessor<Integer> SUBJECT_ID = SynchedEntityData.defineId(TimedSpellEntity.class,
        EntityDataSerializers.INT);
    private float peak;
    private double freezeProgress;
    private static final int FULL_FREEZE_DAMAGE_TICKS = 10;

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

    // #anchor Magic freeze
    public static void freeze(LivingEntity target, MagicFreeze.Source source, double power, float damage) {
        if (!(target.level() instanceof ServerLevel level))
            return;
        var previous = target.hasData(ModAttachments.FREEZE) ? target.getData(ModAttachments.FREEZE) : MagicFreeze.NONE;
        var state = source.accumulate(target, power, previous);
        if (state == previous)
            return;
        if (source == MagicFreeze.Source.SNOWFLAKE) {
            // A control-only hit must not renew an active damage source.
            if (previous.shellId() == -1)
                target.setData(ModAttachments.FREEZE, state);
            return;
        }

        if (level.getEntity(previous.shellId()) instanceof TimedSpellEntity shell
                && shell.getType() == ModEntities.FREEZE_EFFECT.get() && target.getUUID().equals(shell.subject)) {
            shell.entityData.set(START, state.start());
            shell.lifetime = state.duration();
            shell.peak = state.peak();
            shell.damage = damage;
            target.setData(ModAttachments.FREEZE, shell.snapshot());
            return;
        }
        var shell = new TimedSpellEntity(ModEntities.FREEZE_EFFECT.get(), level, state.duration());
        shell.setPos(target.position());
        shell.follow(target);
        shell.entityData.set(SUBJECT_ID, target.getId());
        shell.damage = damage;
        shell.peak = state.peak();
        if (level.addFreshEntity(shell))
            target.setData(ModAttachments.FREEZE, shell.snapshot());
    }

    private MagicFreeze snapshot() {
        return new MagicFreeze(entityData.get(START), lifetime, peak, getId());
    }

    public LivingEntity frozenTarget() {
        return level().getEntity(entityData.get(SUBJECT_ID)) instanceof LivingEntity target ? target : null;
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
            if (entityData.get(SUBJECT_ID) != target.getId())
                entityData.set(SUBJECT_ID, target.getId());
            if (!target.hasData(ModAttachments.FREEZE))
                target.setData(ModAttachments.FREEZE, snapshot());
            if (target.getData(ModAttachments.FREEZE).shellId() != getId()) {
                discard();
                return;
            }
            setPos(target.position());
            // Each tick contributes in proportion to the current freeze intensity.
            if (damage > 0) {
                freezeProgress += MagicFreeze.amount(target, 0);
                if (freezeProgress >= FULL_FREEZE_DAMAGE_TICKS) {
                    freezeProgress -= FULL_FREEZE_DAMAGE_TICKS;
                    target.hurt(level.damageSources().source(MagicDefense.MAGIC_FREEZE), damage);
                }
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (peak > 0 && reason.shouldDestroy() && subject != null && level() instanceof ServerLevel server
                && server.getEntity(subject) instanceof LivingEntity target && target.hasData(ModAttachments.FREEZE)
                && target.getData(ModAttachments.FREEZE).shellId() == getId())
            target.removeData(ModAttachments.FREEZE);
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
        builder.define(SUBJECT_ID, -1);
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
        tag.putFloat("FreezePeak", peak);
        tag.putDouble("FreezeProgress", freezeProgress);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Subject"))
            subject = tag.getUUID("Subject");
        damage = tag.getFloat("Damage");
        freezeProgress = tag.getDouble("FreezeProgress");
        peak = tag.contains("FreezePeak") ? tag.getFloat("FreezePeak") : 1;
        if (tag.getInt("Lifetime") > 0)
            lifetime = tag.getInt("Lifetime");
        if (tag.contains("Start"))
            entityData.set(START, tag.getLong("Start"));
    }
}
