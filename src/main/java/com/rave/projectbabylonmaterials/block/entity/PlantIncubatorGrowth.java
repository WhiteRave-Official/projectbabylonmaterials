package com.rave.projectbabylonmaterials.block.entity;

import com.rave.projectbabylonmaterials.block.custom.PlantIncubatorBlock.Soil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.common.IPlantable;

import java.util.Map;

final class PlantIncubatorGrowth {
    private static final Map<Item, TreeHarvest> TREES = Map.of(
            Items.OAK_SAPLING, new TreeHarvest(Items.OAK_LOG, true),
            Items.SPRUCE_SAPLING, new TreeHarvest(Items.SPRUCE_LOG, false),
            Items.BIRCH_SAPLING, new TreeHarvest(Items.BIRCH_LOG, false),
            Items.JUNGLE_SAPLING, new TreeHarvest(Items.JUNGLE_LOG, false),
            Items.ACACIA_SAPLING, new TreeHarvest(Items.ACACIA_LOG, false),
            Items.DARK_OAK_SAPLING, new TreeHarvest(Items.DARK_OAK_LOG, true),
            Items.MANGROVE_PROPAGULE, new TreeHarvest(Items.MANGROVE_LOG, false),
            Items.CHERRY_SAPLING, new TreeHarvest(Items.CHERRY_LOG, false),
            Items.AZALEA, new TreeHarvest(Items.OAK_LOG, false),
            Items.FLOWERING_AZALEA, new TreeHarvest(Items.OAK_LOG, false));

    private PlantIncubatorGrowth() {
    }

    static boolean isPlant(ItemStack stack, boolean upgraded) {
        if (isTreeInput(stack)) return upgraded && treeHarvest(stack) != null;
        return waterPlant(stack) || stack.is(Items.CHORUS_FLOWER) || stack.is(Items.CHORUS_PLANT)
                || stack.is(Items.GLOW_BERRIES) || plantable(stack) != null;
    }

    static boolean isTreeInput(ItemStack stack) {
        return stack.is(ItemTags.SAPLINGS) || treeHarvest(stack) != null;
    }

    static TreeHarvest treeHarvest(ItemStack stack) {
        return TREES.get(stack.getItem());
    }

    static Soil soilAppearance(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) return Soil.EMPTY;
        BlockState state = item.getBlock().defaultBlockState();
        if (state.is(Blocks.SOUL_SAND) || state.is(Blocks.SOUL_SOIL)) return Soil.SOUL_SAND;
        return state.is(BlockTags.SAND) ? Soil.SAND : Soil.DIRT;
    }

    private static IPlantable plantable(ItemStack stack) {
        if (stack.getItem() instanceof IPlantable plant) return plant;
        if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof IPlantable plant) return plant;
        return null;
    }

    static boolean supports(BlockGetter level, BlockPos pos, ItemStack input, ItemStack substrate, boolean upgraded) {
        if (!(substrate.getItem() instanceof BlockItem soilItem)) return false;
        BlockState soil = soilItem.getBlock().defaultBlockState();
        if (isTreeInput(input)) {
            return upgraded && treeHarvest(input) != null
                    && (soil.is(BlockTags.DIRT) || soil.is(Blocks.MOSS_BLOCK) || input.is(Items.MANGROVE_PROPAGULE) && soil.is(Blocks.MUD));
        }
        if (input.is(Items.CHORUS_FLOWER) || input.is(Items.CHORUS_PLANT)) return soil.is(Blocks.END_STONE);
        if (input.is(Items.SUGAR_CANE) || waterPlant(input)) return soil.is(BlockTags.DIRT) || soil.is(BlockTags.SAND);
        if (input.is(Items.COCOA_BEANS)) return soil.is(BlockTags.JUNGLE_LOGS);
        if (input.is(Items.GLOW_BERRIES)) return soil.is(BlockTags.DIRT) || soil.is(Blocks.MOSS_BLOCK);
        IPlantable plant = plantable(input);
        if (plant == null) return false;

        var chamber = new Chamber(level, pos, soil);
        Block block = plant.getPlant(chamber, pos.above()).getBlock();
        if (block instanceof CropBlock || input.is(Items.PUMPKIN_SEEDS) || input.is(Items.MELON_SEEDS)) {
            return soil.is(BlockTags.DIRT) || soil.is(Blocks.FARMLAND);
        }
        return soil.canSustainPlant(chamber, pos, Direction.UP, plant);
    }

    private static boolean waterPlant(ItemStack stack) {
        return stack.is(Items.LILY_PAD) || stack.is(Items.KELP) || stack.is(Items.SEAGRASS);
    }

    static ItemStack harvest(ItemStack input) {
        if (input.is(Items.WHEAT_SEEDS)) return new ItemStack(Items.WHEAT);
        if (input.is(Items.BEETROOT_SEEDS)) return new ItemStack(Items.BEETROOT);
        if (input.is(Items.PUMPKIN_SEEDS)) return new ItemStack(Items.PUMPKIN);
        if (input.is(Items.MELON_SEEDS)) return new ItemStack(Items.MELON);
        if (input.is(Items.TORCHFLOWER_SEEDS)) return new ItemStack(Items.TORCHFLOWER);
        if (input.is(Items.PITCHER_POD)) return new ItemStack(Items.PITCHER_PLANT);
        if (input.is(Items.CHORUS_FLOWER) || input.is(Items.CHORUS_PLANT)) return new ItemStack(Items.CHORUS_FRUIT);
        return input.copyWithCount(1);
    }

    static BlockState displayState(BlockGetter level, BlockPos pos, ItemStack input, ItemStack substrate) {
        if (input.is(Items.PUMPKIN_SEEDS)) return Blocks.PUMPKIN.defaultBlockState();
        if (input.is(Items.MELON_SEEDS)) return Blocks.MELON.defaultBlockState();
        if (input.is(Items.TORCHFLOWER_SEEDS)) return Blocks.TORCHFLOWER.defaultBlockState();
        if (input.is(Items.GLOW_BERRIES)) return Blocks.CAVE_VINES.defaultBlockState().setValue(BlockStateProperties.BERRIES, true);
        if (input.is(Items.PITCHER_POD)) return Blocks.PITCHER_PLANT.defaultBlockState();
        if (treeHarvest(input) != null && input.getItem() instanceof BlockItem item) return item.getBlock().defaultBlockState();
        IPlantable plant = plantable(input);
        BlockState state;
        if (plant != null && substrate.getItem() instanceof BlockItem soil) {
            state = plant.getPlant(new Chamber(level, pos, soil.getBlock().defaultBlockState()), pos.above());
        } else if (input.getItem() instanceof BlockItem item) {
            state = item.getBlock().defaultBlockState();
        } else {
            return Blocks.AIR.defaultBlockState();
        }
        if (state.getBlock() instanceof CropBlock crop) return crop.getStateForAge(crop.getMaxAge());
        if (state.hasProperty(NetherWartBlock.AGE)) return state.setValue(NetherWartBlock.AGE, 3);
        if (state.hasProperty(SweetBerryBushBlock.AGE)) return state.setValue(SweetBerryBushBlock.AGE, 3);
        if (state.hasProperty(CocoaBlock.AGE)) return state.setValue(CocoaBlock.AGE, 2);
        return state;
    }

    record TreeHarvest(Item log, boolean apples) {
    }

    private record Chamber(BlockGetter level, BlockPos pos, BlockState soil) implements BlockGetter {
        @Override
        public BlockEntity getBlockEntity(BlockPos at) {
            return pos.equals(at) || pos.above().equals(at) ? null : level.getBlockEntity(at);
        }

        @Override
        public BlockState getBlockState(BlockPos at) {
            if (pos.equals(at)) return soil;
            return pos.above().equals(at) ? Blocks.AIR.defaultBlockState() : level.getBlockState(at);
        }

        @Override
        public FluidState getFluidState(BlockPos at) {
            return getBlockState(at).getFluidState();
        }

        @Override
        public int getHeight() {
            return level.getHeight();
        }

        @Override
        public int getMinBuildHeight() {
            return level.getMinBuildHeight();
        }
    }
}
