package com.rave.projectbabylonmaterials.block.custom;

import com.rave.projectbabylonmaterials.handler.DecoctionWorldEvents;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class DecoctionLightBlock extends Block {
    public static final int CHECK_INTERVAL = 8;
    public static final BooleanProperty CAVE_AIR = BooleanProperty.create("cave_air");

    public DecoctionLightBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CAVE_AIR, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CAVE_AIR);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        for (var player : level.players()) {
            if (player.isAlive() && !player.isSpectator() && player.hasEffect(PBMEffects.DECOCTION_LIGHT.get())
                    && DecoctionWorldEvents.lightPosition(player).equals(pos)) {
                level.scheduleTick(pos, this, CHECK_INTERVAL);
                return;
            }
        }
        level.setBlock(pos, (state.getValue(CAVE_AIR) ? Blocks.CAVE_AIR : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
    }
}
