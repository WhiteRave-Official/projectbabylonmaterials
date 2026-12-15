package com.rave.projectbabylonmaterials.block.entity;

import com.rave.projectbabylonmaterials.alchemy.AlchemyCollection;
import com.rave.projectbabylonmaterials.block.custom.CharovarBlock;
import com.rave.projectbabylonmaterials.init.PBMBlocks;
import com.rave.projectbabylonmaterials.recipe.CharovarBrewing;
import com.rave.projectbabylonmaterials.recipe.CharovarRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public final class CharovarBlockEntity extends WorkshopBlockEntity {
    public static final int WATER_CAPACITY = 2;
    public static final int UNTINTED_WATER = -1;
    private static final int BOIL_TIME = 200;

    private final NonNullList<ItemStack> ingredients =
            NonNullList.withSize(CharovarRecipe.MAX_INGREDIENTS, ItemStack.EMPTY);
    private int water;
    private int liquidColor = UNTINTED_WATER;
    private int heatTicks;
    private int stirs;
    private ItemStack finishedDecoction = ItemStack.EMPTY;
    private int remainingPortions;

    public CharovarBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, WorkshopBlockEntity workshop) {
        if (!(workshop instanceof CharovarBlockEntity charovar)) {
            return;
        }
        if (charovar.water < WATER_CAPACITY || !charovar.hasFire()) {
            if (charovar.heatTicks != 0) {
                charovar.heatTicks = 0;
                charovar.setChanged();
            }
            charovar.setBoiling(false);
            return;
        }
        if (charovar.heatTicks < BOIL_TIME) {
            charovar.heatTicks++;
            if (charovar.heatTicks % 20 == 0) {
                charovar.setChanged();
            }
        }
        charovar.setBoiling(charovar.heatTicks == BOIL_TIME);
    }

    public int getWater() {
        return water;
    }

    public int getLiquidColor() {
        return liquidColor;
    }

    public int getRemainingPortions() {
        return remainingPortions;
    }

    public float getLiquidSurfaceHeight() {
        float fullness = remainingPortions > 0 ? (float) remainingPortions / getPortionCapacity()
                : (float) water / WATER_CAPACITY;
        return Mth.lerp(fullness, 5.25F / 16F, 12.75F / 16F);
    }

    private int getPortionCapacity() {
        return ((CharovarBlock) getBlockState().getBlock()).getPortionCapacity();
    }

    public int getStirs() {
        return stirs;
    }

    public List<ItemStack> getIngredients() {
        return ingredients.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy).toList();
    }

    public ItemStack getFinishedDecoction() {
        return finishedDecoction.copy();
    }

    public boolean hasFire() {
        return level != null && CampfireBlock.isLitCampfire(level.getBlockState(worldPosition.below()));
    }

    public boolean canBrew() {
        return remainingPortions == 0 && water == WATER_CAPACITY && heatTicks == BOIL_TIME && hasFire();
    }

    public boolean addWater() {
        if (remainingPortions > 0 || water == WATER_CAPACITY) {
            return false;
        }
        water++;
        updateLiquid();
        return true;
    }

    public boolean addIngredient(ItemStack stack) {
        if (level == null || !canBrew() || stack.isEmpty()) {
            return false;
        }
        int emptySlot = -1;
        List<ItemStack> contents = new ArrayList<>(ingredients.size());
        for (int i = 0; i < ingredients.size(); i++) {
            ItemStack ingredient = ingredients.get(i);
            if (!ingredient.isEmpty()) {
                contents.add(ingredient);
            } else if (emptySlot < 0) {
                emptySlot = i;
            }
        }
        if (emptySlot < 0) {
            return false;
        }
        int color = CharovarBrewing.colorWith(CharovarBrewing.recipes(level, isUpgraded()), contents, stack);
        if (color == UNTINTED_WATER) {
            return false;
        }
        ingredients.set(emptySlot, stack.copyWithCount(1));
        liquidColor = color;
        stirs = 0;
        updateLiquid();
        return true;
    }

    public boolean stir() {
        if (!canBrew() || ingredients.stream().allMatch(ItemStack::isEmpty)) {
            return false;
        }
        if (stirs < Integer.MAX_VALUE) {
            stirs++;
        }
        playUseAnimation();
        updateLiquid();
        return true;
    }

    public ItemStack bottle(ServerPlayer brewer) {
        if (level == null || level.isClientSide || (remainingPortions == 0 && !finishBrewing(brewer))) {
            return ItemStack.EMPTY;
        }

        ItemStack portion = finishedDecoction.copyWithCount(1);
        if (--remainingPortions == 0) {
            resetBatch();
        } else {
            updateLiquid();
        }
        return portion;
    }

    private boolean finishBrewing(ServerPlayer brewer) {
        if (!canBrew()) {
            return false;
        }
        List<ItemStack> contents = ingredients.stream().filter(stack -> !stack.isEmpty()).toList();
        ItemStack result = CharovarBrewing.brew(level, CharovarBrewing.recipes(level, isUpgraded()), contents, stirs,
                liquidColor, stack -> AlchemyCollection.brewDecoction(brewer, stack));
        if (result.isEmpty()) {
            return false;
        }
        finishedDecoction = result.copyWithCount(1);
        remainingPortions = getPortionCapacity();
        ingredients.clear();
        stirs = 0;
        return true;
    }

    private boolean isUpgraded() {
        return getBlockState().is(PBMBlocks.UPGRADED_CHAROVAR.get());
    }

    public void discardBatch() {
        dropIngredients();
        resetBatch();
    }

    public void dropIngredients() {
        if (level != null) {
            Containers.dropContents(level, worldPosition, ingredients);
        }
    }

    private void resetBatch() {
        ingredients.clear();
        water = 0;
        liquidColor = UNTINTED_WATER;
        finishedDecoction = ItemStack.EMPTY;
        remainingPortions = 0;
        heatTicks = 0;
        stirs = 0;
        setBoiling(false);
        updateLiquid();
    }

    private void setBoiling(boolean boiling) {
        BlockState state = getBlockState();
        if (level != null && state.getValue(CharovarBlock.BOILING) != boiling) {
            level.setBlock(worldPosition, state.setValue(CharovarBlock.BOILING, boiling), Block.UPDATE_CLIENTS);
        }
    }

    private void updateLiquid() {
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveContents(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        readContents(tag);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) {
            handleUpdateTag(tag);
        }
    }

    private void saveLiquid(CompoundTag tag) {
        tag.putInt("Water", water);
        tag.putInt("LiquidColor", liquidColor);
        tag.putInt("Portions", remainingPortions);
    }

    private void readLiquid(CompoundTag tag) {
        water = Mth.clamp(tag.getInt("Water"), 0, WATER_CAPACITY);
        liquidColor = tag.contains("LiquidColor", Tag.TAG_INT) && water > 0
                ? Mth.clamp(tag.getInt("LiquidColor"), UNTINTED_WATER, 0xFFFFFF) : UNTINTED_WATER;
        remainingPortions = water == WATER_CAPACITY ? Mth.clamp(tag.getInt("Portions"), 0, getPortionCapacity()) : 0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        saveContents(tag);
        tag.putInt("Heat", heatTicks);
    }

    private void saveContents(CompoundTag tag) {
        ContainerHelper.saveAllItems(tag, ingredients);
        saveLiquid(tag);
        tag.putInt("Stirs", stirs);
        if (!finishedDecoction.isEmpty()) {
            tag.put("FinishedDecoction", finishedDecoction.save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        readContents(tag);
        heatTicks = Mth.clamp(tag.getInt("Heat"), 0, BOIL_TIME);
    }

    private void readContents(CompoundTag tag) {
        ingredients.clear();
        ContainerHelper.loadAllItems(tag, ingredients);
        readLiquid(tag);
        finishedDecoction = remainingPortions > 0 ? ItemStack.of(tag.getCompound("FinishedDecoction")) : ItemStack.EMPTY;
        if (finishedDecoction.isEmpty()) {
            remainingPortions = 0;
        }
        stirs = Math.max(0, tag.getInt("Stirs"));
    }
}
