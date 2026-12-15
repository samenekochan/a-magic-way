package com.github.samenekochan.amagicway.block;

import com.github.samenekochan.amagicway.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@SuppressWarnings("null")
public final class LearningStationBlock extends MagicTableBlock implements EntityBlock {
    public LearningStationBlock(Properties properties) {
        super(properties, 14, 14.1);
    }

    @Override
    public Book newBlockEntity(BlockPos pos, BlockState state) {
        return new Book(pos, state);
    }

    // Render anchor only. No tickers, inventory or animation packets.
    public static final class Book extends BlockEntity {
        public Book(BlockPos pos, BlockState state) {
            super(ModBlocks.FLOATING_BOOK.get(), pos, state);
        }
    }
}
