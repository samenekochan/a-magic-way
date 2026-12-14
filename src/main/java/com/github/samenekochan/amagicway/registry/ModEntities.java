package com.github.samenekochan.amagicway.registry;

import java.util.Objects;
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

    private ModEntities() {
    }
}
