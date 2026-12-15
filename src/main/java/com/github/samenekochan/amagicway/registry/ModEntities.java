package com.github.samenekochan.amagicway.registry;

import java.util.Objects;
import com.github.samenekochan.amagicway.entity.SpellProjectile;
import com.github.samenekochan.amagicway.entity.TimedSpellEntity;
import com.github.samenekochan.amagicway.entity.WallEntity;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.entity.MagicFireball;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// #anchor Registry : Magic Entities
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(
        Objects.requireNonNull(Registries.ENTITY_TYPE), AMagicWay.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<MagicFireball>> MAGIC_FIREBALL = ENTITIES.register(
        "magic_fireball", () -> EntityType.Builder.<MagicFireball>of(MagicFireball::new, MobCategory.MISC).sized(1, 1)
            .fireImmune().clientTrackingRange(8).updateInterval(1).build(AMagicWay.MODID + ":magic_fireball"));

    // #anchor Entities : Dirt wall and its invisible collision segments
    public static final DeferredHolder<EntityType<?>, EntityType<WallEntity>> DIRT_WALL = wall("dirt_wall", false);
    public static final DeferredHolder<EntityType<?>, EntityType<WallEntity>> SOLID_ENTITY = wall("solid_entity", true);

    private static DeferredHolder<EntityType<?>, EntityType<WallEntity>> wall(String id, boolean solid) {
        return ENTITIES.register(id, () -> EntityType.Builder.<WallEntity>of(
            (type, level) -> new WallEntity(type, level, solid), MobCategory.MISC)
            .sized(solid ? 1 : 0.01F, solid ? 3 : 0.01F).fireImmune().clientTrackingRange(8)
            .build(AMagicWay.MODID + ":" + id));
    }

    // #anchor Entities : Basic magic
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> THUNDER_EFFECT =
        timed("thunder_effect", .01F, .01F, 5);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> FREEZE_EFFECT =
        timed("freeze_effect", .01F, .01F, 60);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> ICE_SPIKE =
        timed("ice_spike", .01F, .01F, 60);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> LIGHT_SOURCE =
        timed("magic_light_source", .01F, .01F, 1200);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> TORNADO =
        timed("tornado", .1F, .6F, 70);
    public static final DeferredHolder<EntityType<?>, EntityType<SpellProjectile>> MAGIC_ORB =
        projectile("magic_orb", .01F, .03);
    public static final DeferredHolder<EntityType<?>, EntityType<SpellProjectile>> ORB_DUMMY =
        projectile("magic_orb_dummy", .01F, .03);
    public static final DeferredHolder<EntityType<?>, EntityType<SpellProjectile>> MAGIC_ICICLE =
        projectile("magic_icicle", .25F, .05);

    private static DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> timed(String id, float width,
        float height, int lifetime) {
        return ENTITIES.register(id, () -> EntityType.Builder.<TimedSpellEntity>of(
            (type, level) -> new TimedSpellEntity(type, level, lifetime), MobCategory.MISC)
            .sized(width, height).fireImmune().clientTrackingRange(8).updateInterval(1)
            .build(AMagicWay.MODID + ":" + id));
    }

    private static DeferredHolder<EntityType<?>, EntityType<SpellProjectile>> projectile(String id, float size,
        double gravity) {
        return ENTITIES.register(id, () -> EntityType.Builder.<SpellProjectile>of(
            (type, level) -> new SpellProjectile(type, level, gravity), MobCategory.MISC)
            .sized(size, size).clientTrackingRange(8).updateInterval(1).build(AMagicWay.MODID + ":" + id));
    }

    private ModEntities() {
    }
}
