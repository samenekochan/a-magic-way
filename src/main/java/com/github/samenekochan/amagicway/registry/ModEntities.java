package com.github.samenekochan.amagicway.registry;

import java.util.Objects;
import com.github.samenekochan.amagicway.entity.GustingArrow;
import com.github.samenekochan.amagicway.entity.MagicalSword;
import com.github.samenekochan.amagicway.entity.IceSculpture;
import com.github.samenekochan.amagicway.entity.DecoyObelisk;
import com.github.samenekochan.amagicway.entity.ChargedSkeleton;
import com.github.samenekochan.amagicway.entity.SoulFragment;
import com.github.samenekochan.amagicway.entity.TrappedSoul;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import com.github.samenekochan.amagicway.entity.SpellProjectile;
import com.github.samenekochan.amagicway.entity.LightOrb;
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

    // #anchor Entities : World mobs
    public static final DeferredHolder<EntityType<?>, EntityType<ChargedSkeleton>> CHARGED_SKELETON =
        ENTITIES.register("charged_skeleton", () -> EntityType.Builder.of(ChargedSkeleton::new, MobCategory.MONSTER)
            .sized(.6F, 1.9F).build("amw:charged_skeleton"));
    public static final DeferredHolder<EntityType<?>, EntityType<SoulFragment>> SOUL_FRAGMENT =
        ENTITIES.register("soul_fragment", () -> EntityType.Builder.of(SoulFragment::new, MobCategory.MONSTER)
            .sized(.1F, .6F).fireImmune().build("amw:soul_fragment"));
    public static final DeferredHolder<EntityType<?>, EntityType<TrappedSoul>> TRAPPED_SOUL =
        ENTITIES.register("trapped_soul_fragment", () -> EntityType.Builder.of(TrappedSoul::new, MobCategory.MISC)
            .sized(.25F, .25F).updateInterval(1).build("amw:trapped_soul_fragment"));

    public static final DeferredHolder<EntityType<?>, EntityType<GustingArrow>> GUSTING_ARROW =
        ENTITIES.register("gusting_arrow", () -> EntityType.Builder.of(GustingArrow::new, MobCategory.MISC)
            .sized(.5F, .5F).noSave().clientTrackingRange(8).updateInterval(3).build("amw:gusting_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<MagicalSword>> MAGICAL_SWORD =
        ENTITIES.register("thrown_item_projectile", () -> EntityType.Builder.of(MagicalSword::new, MobCategory.MISC)
            .sized(.25F, .25F).noSave().updateInterval(1).build("amw:thrown_item_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<IceSculpture>> ICE_SCULPTURE =
        ENTITIES.register("ice_sculpture", () -> EntityType.Builder.of(IceSculpture::new, MobCategory.MISC)
            .sized(.6F, 1.9F).noSave().build("amw:ice_sculpture"));
    public static final DeferredHolder<EntityType<?>, EntityType<DecoyObelisk>> DECOY_OBELISK =
        ENTITIES.register("decoy_obelisk", () -> EntityType.Builder.of(DecoyObelisk::new, MobCategory.MISC)
            .sized(.01F, 1).fireImmune().noSave().build("amw:decoy_obelisk"));

    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(ICE_SCULPTURE.get(), IceSculpture.createMobAttributes().add(Attributes.MAX_HEALTH, 20)
            .add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.MOVEMENT_SPEED, .25).build());
        event.put(DECOY_OBELISK.get(), DecoyObelisk.createMobAttributes().add(Attributes.MAX_HEALTH, 1)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1).build());
        event.put(CHARGED_SKELETON.get(), ChargedSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 16)
            .add(Attributes.ATTACK_DAMAGE, 2).build());
        event.put(SOUL_FRAGMENT.get(), SoulFragment.createMobAttributes().add(Attributes.MAX_HEALTH, 1)
            .add(Attributes.MOVEMENT_SPEED, .3).add(Attributes.FLYING_SPEED, .15).build());
    }

    public static void placements(RegisterSpawnPlacementsEvent event) {
        event.register(SOUL_FRAGMENT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            SoulFragment::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    // #anchor Entities : Dirt wall and its invisible collision segments
    public static final DeferredHolder<EntityType<?>, EntityType<WallEntity>> DIRT_WALL = wall("dirt_wall", false);
    public static final DeferredHolder<EntityType<?>, EntityType<WallEntity>> SOLID_ENTITY = wall("solid_entity", true);

    public static final DeferredHolder<EntityType<?>, EntityType<WallEntity>> STEP_PLATFORM =
        wall("step_platform", true, 1);

    public static final DeferredHolder<EntityType<?>, EntityType<WallEntity>> BRIDGE_TILE =
        ENTITIES.register("bridge_tile", () -> EntityType.Builder.<WallEntity>of(
            (type, level) -> new WallEntity(type, level, true), MobCategory.MISC)
            .sized(3, .5F).fireImmune().clientTrackingRange(8)
            .build(AMagicWay.MODID + ":bridge_tile"));

    private static DeferredHolder<EntityType<?>, EntityType<WallEntity>> wall(String id, boolean solid) {
        return wall(id, solid, solid ? 3 : .01F);
    }

    private static DeferredHolder<EntityType<?>, EntityType<WallEntity>> wall(String id, boolean solid, float height) {
        return ENTITIES.register(id, () -> EntityType.Builder.<WallEntity>of(
            (type, level) -> new WallEntity(type, level, solid), MobCategory.MISC)
            .sized(solid ? 1 : 0.01F, height).fireImmune().clientTrackingRange(8)
            .build(AMagicWay.MODID + ":" + id));
    }

    // #anchor Entities : Basic magic
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> THUNDER_EFFECT =
        timed("thunder_effect", .01F, .01F, 5);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> FREEZE_EFFECT =
        timed("freeze_effect", .01F, .01F, 60);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> ICE_SPIKE =
        timed("ice_spike", .01F, .01F, 60);
    public static final DeferredHolder<EntityType<?>, EntityType<LightOrb>> LIGHT_SOURCE =
        ENTITIES.register("magic_light_source", () -> EntityType.Builder.<LightOrb>of(LightOrb::new, MobCategory.MISC)
            .sized(.01F, .01F).fireImmune().clientTrackingRange(8).updateInterval(1)
            .build(AMagicWay.MODID + ":magic_light_source"));
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> AEGIS_AURA =
        timed("aegis_aura", .1F, .1F, 400);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> HEALING_TOTEM =
        timed("healing_totem", .1F, .1F, 200);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> TENTACLE =
        timed("tentacle", .1F, .1F, 120);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> ICE_CHUNK =
        timed("ice_chunk", .1F, .1F, 20);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> FIRE_OBELISK =
        timed("fire_obelisk", .1F, .1F, 200);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> BUBBLE_TRAP =
        timed("bubble_trap", .1F, .1F, 200);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> SMALL_BUBBLE =
        timed("small_bubble", .1F, .1F, 270);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> MUTATION_VINES =
        timed("mutation_vines", .1F, .1F, 100);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> LEVIATHAN_AURA =
        timed("leviathan_aura", .1F, .1F, 40);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> ANCOR =
        timed("ancor", .1F, .1F, 60);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> CHARGED_ANCOR =
        timed("charged_ancor", .1F, .1F, 60);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> ATOMIC_HOLE =
        timed("atomic_hole", .1F, .1F, 200);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> MJOLNIR =
        timed("mjolnir", .1F, .1F, 600);
    public static final DeferredHolder<EntityType<?>, EntityType<TimedSpellEntity>> FIREFLIES_SOUL =
        timed("fireflies_soul", .1F, .1F, 100);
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
