package com.github.samenekochan.amagicway.block;

import com.github.samenekochan.amagicway.registry.ModBlocks;
import com.github.samenekochan.amagicway.table.LearningMenu;
import com.github.samenekochan.amagicway.table.WorkbenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

@SuppressWarnings("null")
public class MagicTableBlock extends Block {
    private final VoxelShape selection;
    private final VoxelShape collision;

    public MagicTableBlock(Properties properties, double height, double selectionHeight) {
        super(properties);
        collision = Block.box(0, 0, 0, 16, height, 16);
        selection = Block.box(0, 0, 0, 16, selectionHeight, 16);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return selection;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return collision;
    }

    @Override
    protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
        BlockHitResult hit) {
        if (player.isSpectator())
            return InteractionResult.PASS;
        if (player instanceof ServerPlayer server) {
            if (state.is(ModBlocks.LEARNING.get()))
                LearningMenu.open(server, pos);
            else
                WorkbenchMenu.open(server, pos, state.is(ModBlocks.BINDING.get()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
