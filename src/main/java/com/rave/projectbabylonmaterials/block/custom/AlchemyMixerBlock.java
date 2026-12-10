package com.rave.projectbabylonmaterials.block.custom;

import com.rave.projectbabylonmaterials.block.entity.MagicalInfuserBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class AlchemyMixerBlock extends MagicalInfuserBlock {
    public static final BooleanProperty SECONDARY = BooleanProperty.create("secondary");
    private static final VoxelShape BASE = box(0, 0, 0, 16, 14, 16);

    public AlchemyMixerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SECONDARY, false));
    }

    private static Direction towardSecondary(BlockState state) {
        return state.getValue(FACING).getClockWise();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        BlockPos second = context.getClickedPos().relative(towardSecondary(state));
        Level level = context.getLevel();
        return level.isInWorldBounds(second) && level.getWorldBorder().isWithinBounds(second)
                && level.getBlockState(second).canBeReplaced(context) ? state : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            level.setBlock(pos.relative(towardSecondary(state)), state.setValue(SECONDARY, true), UPDATE_ALL);
        }
    }

    private BlockPos partnerPos(BlockState state, BlockPos pos) {
        Direction direction = towardSecondary(state);
        return pos.relative(state.getValue(SECONDARY) ? direction.getOpposite() : direction);
    }

    private boolean isPartner(BlockState state, BlockState other) {
        return other.is(this) && state.getValue(FACING) == other.getValue(FACING)
                && state.getValue(SECONDARY) != other.getValue(SECONDARY);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && !newState.is(this)) {
            BlockPos otherPos = partnerPos(state, pos);
            if (isPartner(state, level.getBlockState(otherPos))) {
                level.removeBlock(otherPos, false);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(SECONDARY) ? null : super.newBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return state.getValue(SECONDARY) ? null : super.getTicker(level, state, type);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(SECONDARY)) {
            return super.use(state, level, pos, player, hand, hit);
        }
        BlockPos anchor = partnerPos(state, pos);
        if (isPartner(state, level.getBlockState(anchor))
                && level.getBlockEntity(anchor) instanceof MagicalInfuserBlockEntity infuser) {
            if (player instanceof ServerPlayer serverPlayer) {
                infuser.openMixing(serverPlayer);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return !state.getValue(SECONDARY);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SECONDARY);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BASE;
    }
}
