package com.rave.projectbabylonmaterials.block.custom;

import com.rave.projectbabylonmaterials.block.entity.CobaltFurnaceBlockEntity;
import com.rave.projectbabylonmaterials.init.PBMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class CobaltFurnaceBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape BASE = box(0, 0, 0, 16, 13.8, 16);
    private static final VoxelShape[] SHAPES = {
            chimneyShape(2, 12, 5, 15, 11, 12, 14, 15),
            chimneyShape(1, 2, 4, 5, 1, 11, 4, 14),
            chimneyShape(11, 1, 14, 4, 2, 1, 5, 4),
            chimneyShape(12, 11, 15, 14, 12, 2, 15, 5)
    };

    public CobaltFurnaceBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[switch (state.getValue(FACING)) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        }];
    }

    private static VoxelShape chimneyShape(int x1, int z1, int x2, int z2, int x3, int z3, int x4, int z4) {
        return Shapes.or(BASE, box(x1, 12, z1, x2, 24.8, z2), box(x3, 12, z3, x4, 24.8, z4));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CobaltFurnaceBlockEntity furnace) player.openMenu(furnace);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CobaltFurnaceBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, PBMBlockEntities.COBALT_FURNACE.get(), CobaltFurnaceBlockEntity::tick);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newer, boolean moved) {
        if (!state.is(newer.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof CobaltFurnaceBlockEntity furnace) {
            Containers.dropContents(level, pos, furnace);
            furnace.popExperience(null);
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newer, moved);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        Direction front = state.getValue(FACING);
        Direction right = front.getClockWise();
        double x = pos.getX() + .5;
        double z = pos.getZ() + .5;
        double offset = (random.nextDouble() - .5) * .55;
        double frontX = x + front.getStepX() * .54 + right.getStepX() * offset;
        double frontZ = z + front.getStepZ() * .54 + right.getStepZ() * offset;
        double y = pos.getY() + .22 + random.nextDouble() * .36;
        level.addParticle(ParticleTypes.SMOKE, frontX, y, frontZ, 0, 0, 0);
        level.addParticle(ParticleTypes.FLAME, frontX, y, frontZ, 0, 0, 0);
        if (random.nextInt(10) == 0) {
            level.playLocalSound(x, pos.getY() + .5, z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1, 1, false);
        }
        if (random.nextInt(3) != 0) return;
        for (int pipe = -1; pipe <= 1; pipe += 2) {
            double side = pipe * .28125;
            double pipeX = x - front.getStepX() * .34375 + right.getStepX() * side;
            double pipeZ = z - front.getStepZ() * .34375 + right.getStepZ() * side;
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pipeX, pos.getY() + 1.56, pipeZ,
                    (random.nextDouble() - .5) * .024, .065 + random.nextDouble() * .025, (random.nextDouble() - .5) * .024);
        }
    }
}
