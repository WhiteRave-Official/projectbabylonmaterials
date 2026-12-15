package com.rave.projectbabylonmaterials.block.entity;

import com.rave.projectbabylonmaterials.block.custom.PlantIncubatorBlock;
import com.rave.projectbabylonmaterials.init.PBMBlockEntities;
import com.rave.projectbabylonmaterials.menu.PlantIncubatorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class PlantIncubatorBlockEntity extends BaseContainerBlockEntity {
    public static final int WATER = 0;
    public static final int FERTILIZER = 1;
    public static final int PLANT = 2;
    public static final int SOIL = 3;
    public static final int FIRST_OUTPUT = 4;
    public static final int SIZE = 10;

    public static final int DATA_WATER = 0;
    public static final int DATA_PROGRESS = 1;
    public static final int DATA_LIGHT = 2;
    public static final int DATA_UPGRADED = 3;
    public static final int DATA_SIZE = 4;
    public static final int REQUIRED_LIGHT = 9;
    public static final int PROGRESS_SCALE = 1000;

    private static final int WATER_PER_BUCKET = 4;
    private static final int STEP = 10;
    private static final int GROW_TICKS = 3600;
    private static final int APPLE_CHANCE = 5;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_WATER -> water;
                case DATA_PROGRESS -> duration == 0 ? 0 : progress * PROGRESS_SCALE / duration;
                case DATA_LIGHT -> light;
                case DATA_UPGRADED -> isUpgraded() ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_SIZE;
        }
    };

    private int water;
    private int progress;
    private int duration;
    private int light;
    private boolean appleRolled;
    private boolean hasApple;
    private BlockState displayPlant = Blocks.AIR.defaultBlockState();
    private ItemStack displayItem = ItemStack.EMPTY;
    private final AABB renderBounds;

    public PlantIncubatorBlockEntity(BlockPos pos, BlockState state) {
        super(PBMBlockEntities.PLANT_INCUBATOR.get(), pos, state);
        renderBounds = new AABB(pos, pos.offset(1, 2, 1));
    }

    @Override
    public AABB getRenderBoundingBox() {
        return renderBounds;
    }

    public BlockState getDisplayPlant() {
        return displayPlant;
    }

    public ItemStack getDisplayItem() {
        return displayItem;
    }

    private boolean isUpgraded() {
        return getBlockState().getBlock() instanceof PlantIncubatorBlock block && block.isUpgraded();
    }

    public static int waterCapacity(boolean upgraded) {
        return (upgraded ? 8 : 4) * WATER_PER_BUCKET;
    }

    private void updateDisplay() {
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        ItemStack plant = getItem(PLANT);
        ItemStack soil = getItem(SOIL);
        if (level != null && !plant.isEmpty() && PlantIncubatorGrowth.supports(level, worldPosition, plant, soil, isUpgraded())) {
            BlockState display = PlantIncubatorGrowth.displayState(level, worldPosition, plant, soil);
            if (display.getRenderShape() == RenderShape.MODEL) tag.putInt("DisplayPlant", Block.getId(display));
            else tag.put("DisplayItem", plant.copyWithCount(1).save(new CompoundTag()));
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        displayPlant = Block.stateById(tag.getInt("DisplayPlant"));
        displayItem = ItemStack.of(tag.getCompound("DisplayItem"));
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) handleUpdateTag(tag);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PlantIncubatorBlockEntity incubator) {
        if ((level.getGameTime() + pos.asLong()) % STEP != 0) return;
        PlantIncubatorBlock.Soil soil = PlantIncubatorGrowth.soilAppearance(incubator.getItem(SOIL));
        if (state.getValue(PlantIncubatorBlock.SOIL) != soil) {
            level.setBlock(pos, state.setValue(PlantIncubatorBlock.SOIL, soil), Block.UPDATE_CLIENTS);
        }
        incubator.light = level.getMaxLocalRawBrightness(pos.above());
        incubator.fillWater();
        if (soil != PlantIncubatorBlock.Soil.EMPTY) incubator.grow(level, pos);
    }

    private void fillWater() {
        if (water <= waterCapacity(isUpgraded()) - WATER_PER_BUCKET && getItem(WATER).is(Items.WATER_BUCKET)) {
            water += WATER_PER_BUCKET;
            setItem(WATER, new ItemStack(Items.BUCKET));
        }
    }

    private void grow(Level level, BlockPos pos) {
        ItemStack plant = getItem(PLANT);
        boolean upgraded = isUpgraded();
        if (water == 0 || light < REQUIRED_LIGHT || plant.isEmpty()
                || !PlantIncubatorGrowth.supports(level, pos, plant, getItem(SOIL), upgraded)) return;
        var tree = PlantIncubatorGrowth.treeHarvest(plant);
        ItemStack harvest = tree == null ? PlantIncubatorGrowth.harvest(plant).copyWithCount(upgraded ? 2 : 1)
                : new ItemStack(tree.log());
        ItemStack sticks = tree == null ? ItemStack.EMPTY : new ItemStack(Items.STICK);
        if (!canFit(harvest, sticks, ItemStack.EMPTY)) return;

        if (duration == 0) {
            duration = upgraded ? GROW_TICKS / 2 : GROW_TICKS;
            if (getItem(FERTILIZER).is(Items.BONE_MEAL)) {
                removeItem(FERTILIZER, 1);
                duration /= 2;
            }
        }
        if (progress < duration) {
            progress = Math.min(progress + STEP, duration);
            setChanged();
        }
        if (progress < duration) return;

        if (!appleRolled && tree != null && tree.apples()) {
            appleRolled = true;
            hasApple = level.random.nextInt(APPLE_CHANCE) == 0;
            setChanged();
        }
        ItemStack apple = hasApple ? new ItemStack(Items.APPLE) : ItemStack.EMPTY;
        if (!apple.isEmpty() && !canFit(harvest, sticks, apple)) return;

        insertOutput(harvest);
        insertOutput(sticks);
        insertOutput(apple);
        water--;
        resetGrowth();
        setChanged();
    }

    private boolean canFit(ItemStack harvest, ItemStack sticks, ItemStack apple) {
        int empty = 0;
        for (int slot = FIRST_OUTPUT; slot < SIZE; slot++) {
            if (getItem(slot).isEmpty()) empty++;
        }
        return empty >= emptySlotsNeeded(harvest) + emptySlotsNeeded(sticks) + emptySlotsNeeded(apple);
    }

    private int emptySlotsNeeded(ItemStack harvest) {
        if (harvest.isEmpty()) return 0;
        int limit = Math.min(getMaxStackSize(), harvest.getMaxStackSize());
        int remaining = harvest.getCount();
        for (int slot = FIRST_OUTPUT; slot < SIZE && remaining > 0; slot++) {
            ItemStack stack = getItem(slot);
            if (ItemStack.isSameItemSameTags(stack, harvest)) {
                remaining -= Math.max(0, limit - stack.getCount());
            }
        }
        return remaining <= 0 ? 0 : (remaining + limit - 1) / limit;
    }

    private void insertOutput(ItemStack harvest) {
        if (harvest.isEmpty()) return;
        int limit = Math.min(getMaxStackSize(), harvest.getMaxStackSize());
        for (int slot = FIRST_OUTPUT; slot < SIZE && !harvest.isEmpty(); slot++) {
            ItemStack stack = getItem(slot);
            if (ItemStack.isSameItemSameTags(stack, harvest)) {
                int moved = Math.min(harvest.getCount(), Math.max(0, limit - stack.getCount()));
                stack.grow(moved);
                harvest.shrink(moved);
            }
        }
        for (int slot = FIRST_OUTPUT; slot < SIZE && !harvest.isEmpty(); slot++) {
            if (getItem(slot).isEmpty()) items.set(slot, harvest.split(limit));
        }
    }

    private void resetGrowth() {
        progress = duration = 0;
        appleRolled = hasApple = false;
    }

    public static boolean accepts(int slot, ItemStack stack, boolean upgraded) {
        return switch (slot) {
            case WATER -> stack.is(Items.WATER_BUCKET);
            case FERTILIZER -> stack.is(Items.BONE_MEAL);
            case PLANT -> PlantIncubatorGrowth.isPlant(stack, upgraded);
            case SOIL -> stack.getItem() instanceof BlockItem && !PlantIncubatorGrowth.isTreeInput(stack);
            default -> false;
        };
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        water = Mth.clamp(tag.getInt("Water"), 0, waterCapacity(isUpgraded()));
        duration = Mth.clamp(tag.getInt("Duration"), 0, GROW_TICKS);
        progress = Mth.clamp(tag.getInt("Progress"), 0, duration);
        appleRolled = tag.getBoolean("AppleRolled");
        hasApple = tag.getBoolean("HasApple");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        tag.putInt("Water", water);
        tag.putInt("Duration", duration);
        tag.putInt("Progress", progress);
        tag.putBoolean("AppleRolled", appleRolled);
        tag.putBoolean("HasApple", hasApple);
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new PlantIncubatorMenu(id, inventory, this, data);
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack item : items) if (!item.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack stack = ContainerHelper.removeItem(items, slot, count);
        if (!stack.isEmpty()) {
            if (growthInput(slot) && getItem(slot).isEmpty()) {
                resetGrowth();
                updateDisplay();
            }
            setChanged();
        }
        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = ContainerHelper.takeItem(items, slot);
        if (growthInput(slot) && !stack.isEmpty()) {
            resetGrowth();
            updateDisplay();
        }
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        boolean inputChanged = growthInput(slot) && (stack.isEmpty() || !ItemStack.isSameItemSameTags(getItem(slot), stack));
        items.set(slot, stack);
        int limit = growthInput(slot) || slot == WATER ? 1 : getMaxStackSize();
        if (stack.getCount() > limit) stack.setCount(limit);
        if (inputChanged) {
            resetGrowth();
            updateDisplay();
        }
        setChanged();
    }

    private static boolean growthInput(int slot) {
        return slot == PLANT || slot == SOIL;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        resetGrowth();
        updateDisplay();
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return accepts(slot, stack, isUpgraded());
    }
}
