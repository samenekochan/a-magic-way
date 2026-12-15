package com.github.samenekochan.amagicway.block;

import com.github.samenekochan.amagicway.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@SuppressWarnings("null")
public final class WorkbenchBlock extends MagicTableBlock implements EntityBlock {
    public WorkbenchBlock(Properties properties, int height) {
        super(properties, height, height);
    }

    @Override
    public Storage newBlockEntity(BlockPos pos, BlockState state) {
        return new Storage(pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof Storage storage)
            Containers.dropContents(level, pos, storage.slots);
        super.onRemove(state, level, pos, next, moving);
    }

    // #anchor Tables : Keep old slot indices for migration. Only reinforcement lapis persists.
    public static final class Storage extends BlockEntity {
        public final SimpleContainer slots = new SimpleContainer(2);

        public Storage(BlockPos pos, BlockState state) {
            super(ModBlocks.WORKBENCH.get(), pos, state);
            slots.addListener(container -> setChanged());
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            ContainerHelper.saveAllItems(tag, slots.getItems(), registries);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            slots.getItems().clear();
            ContainerHelper.loadAllItems(tag, slots.getItems(), registries);
        }
    }
}
