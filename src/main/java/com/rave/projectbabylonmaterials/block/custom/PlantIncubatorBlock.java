package com.rave.projectbabylonmaterials.block.custom;

import com.rave.projectbabylonmaterials.block.entity.PlantIncubatorBlockEntity;
import com.rave.projectbabylonmaterials.init.PBMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class PlantIncubatorBlock extends BaseEntityBlock {
    public static final EnumProperty<Soil> SOIL = EnumProperty.create("soil", Soil.class);
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 25, 16);
    private static final VoxelShape UPGRADED_SHAPE = box(1, 0, 1, 15, 26, 16);
    private final boolean upgraded;

    public PlantIncubatorBlock(Properties properties, boolean upgraded) {
        super(properties);
        this.upgraded = upgraded;
        registerDefaultState(stateDefinition.any().setValue(SOIL, Soil.EMPTY));
    }

    public boolean isUpgraded() {
        return upgraded;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SOIL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return upgraded ? UPGRADED_SHAPE : SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PlantIncubatorBlockEntity incubator) player.openMenu(incubator);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PlantIncubatorBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, PBMBlockEntities.PLANT_INCUBATOR.get(), PlantIncubatorBlockEntity::tick);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!state.is(replacement.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof PlantIncubatorBlockEntity incubator) {
            Containers.dropContents(level, pos, incubator);
        }
        super.onRemove(state, level, pos, replacement, moved);
    }

    public enum Soil implements StringRepresentable {
        EMPTY("empty"),
        DIRT("dirt"),
        SAND("sand"),
        SOUL_SAND("soul_sand");

        private final String name;

        Soil(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
