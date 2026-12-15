package com.github.samenekochan.amagicway.registry;

import java.util.function.Function;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.block.LearningStationBlock;
import com.github.samenekochan.amagicway.block.MagicTableBlock;
import com.github.samenekochan.amagicway.block.TemporaryLightBlock;
import com.github.samenekochan.amagicway.block.WorkbenchBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@SuppressWarnings("null")
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AMagicWay.MODID);

    // #anchor Blocks : Tables
    public static final DeferredBlock<MagicTableBlock> LEARNING = table("magic_learning_station", SoundType.WOOD,
        LearningStationBlock::new);
    public static final DeferredBlock<MagicTableBlock> REINFORCEMENT = table("magic_reinforcement_table", SoundType.WOOD, properties -> new WorkbenchBlock(properties, 16));
    public static final DeferredBlock<MagicTableBlock> BINDING = table("spell_binding_table", SoundType.STONE, properties -> new WorkbenchBlock(properties, 13));

    // #anchor Blocks : Temporary light
    public static final DeferredBlock<TemporaryLightBlock> LIGHT = BLOCKS.register("light_source_block",
        () -> new TemporaryLightBlock(BlockBehaviour.Properties.of().replaceable().noCollission().noOcclusion()
            .noLootTable().lightLevel(state -> 15)));

    // #anchor Block entities : Learning station
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AMagicWay.MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LearningStationBlock.Book>> FLOATING_BOOK =
        BLOCK_ENTITIES.register("floating_magic_book", () ->
            BlockEntityType.Builder.of(LearningStationBlock.Book::new, LEARNING.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorkbenchBlock.Storage>> WORKBENCH =
        BLOCK_ENTITIES.register("magic_workbench", () -> BlockEntityType.Builder.of(
            WorkbenchBlock.Storage::new, REINFORCEMENT.get(), BINDING.get()).build(null));
    private static DeferredBlock<MagicTableBlock> table(String name, SoundType sound,
        Function<BlockBehaviour.Properties, MagicTableBlock> factory) {
        var block = BLOCKS.register(name, () -> factory.apply(
            BlockBehaviour.Properties.of().sound(sound).strength(2).noOcclusion()));
        ModItems.ITEMS_REGISTRY.registerSimpleBlockItem(block);
        return block;
    }

    public static void addTables(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(LEARNING.get());
            event.accept(REINFORCEMENT.get());
            event.accept(BINDING.get());
        }
    }

    private ModBlocks() {
    }
}
