package com.rave.projectbabylonmaterials.block.entity;

import com.rave.projectbabylonmaterials.block.custom.CobaltFurnaceBlock;
import com.rave.projectbabylonmaterials.init.PBMBlockEntities;
import com.rave.projectbabylonmaterials.init.PBMRecipes;
import com.rave.projectbabylonmaterials.menu.CobaltFurnaceMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import java.util.List;

public final class CobaltFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int FUEL = 2;
    public static final int FIRST_OUTPUT = 3;
    public static final int SIZE = 5;
    public static final int DATA_SIZE = 3;
    private static final int[] INPUTS = {0, 1};
    private static final int[] FUEL_ONLY = {FUEL};
    private static final int[] OUTPUTS = {FIRST_OUTPUT, FIRST_OUTPUT + 1, FUEL};
    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final Lane[] lanes = {new Lane(), new Lane()};
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> fraction(burn, maxBurn);
                case 1 -> fraction(lanes[0].progress, lanes[0].duration);
                case 2 -> fraction(lanes[1].progress, lanes[1].duration);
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
    private int burn;
    private int maxBurn;
    private float experience;
    private LazyOptional<IItemHandlerModifiable>[] handlers = SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);

    public CobaltFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(PBMBlockEntities.COBALT_FURNACE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CobaltFurnaceBlockEntity furnace) {
        boolean wasLit = furnace.burn > 0;
        if (wasLit) furnace.burn--;
        boolean canCookFirst = furnace.prepare(0);
        boolean canCookSecond = furnace.prepare(1);
        boolean changed = false;
        if (furnace.burn == 0 && (canCookFirst || canCookSecond)) {
            var fuel = furnace.getItem(FUEL);
            int duration = fuelTime(fuel);
            if (duration > 0) {
                furnace.burn = furnace.maxBurn = duration / 2 + duration % 2;
                var remainder = fuel.getCraftingRemainingItem();
                fuel.shrink(1);
                if (fuel.isEmpty()) furnace.items.set(FUEL, remainder);
                changed = true;
            }
        }
        if (furnace.burn > 0) {
            if (canCookFirst) changed |= furnace.cook(0);
            if (canCookSecond) changed |= furnace.cook(1);
        } else {
            for (Lane lane : furnace.lanes) {
                if (lane.progress > 0) lane.progress = Math.max(0, lane.progress - 2);
            }
        }
        boolean lit = furnace.burn > 0;
        if (state.getValue(CobaltFurnaceBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(CobaltFurnaceBlock.LIT, lit), Block.UPDATE_ALL);
            changed = true;
        }
        if (changed || (wasLit || lit || furnace.lanes[0].progress > 0 || furnace.lanes[1].progress > 0)
                && level.getGameTime() % 20 == 0) furnace.setChanged();
    }

    private boolean prepare(int index) {
        var lane = lanes[index];
        var input = getItem(index);
        var manager = level.getRecipeManager();
        if (lane.manager != manager || !ItemStack.isSameItemSameTags(lane.input, input)) {
            lane.manager = manager;
            lane.input = input.copyWithCount(1);
            lane.recipe = input.isEmpty() ? null : findRecipe(level, lane.input);
            lane.result = lane.recipe == null ? ItemStack.EMPTY
                    : lane.recipe.assemble(new SimpleContainer(lane.input), level.registryAccess());
        }
        var recipe = lane.recipe;
        if (recipe == null) {
            lane.progress = lane.duration = 0;
            lane.recipeId = null;
            return false;
        }
        if (!recipe.getId().equals(lane.recipeId)) {
            lane.recipeId = recipe.getId();
            lane.progress = 0;
        }
        lane.duration = cookingTicks(recipe);
        var result = lane.result;
        if (result.isEmpty()) {
            lane.progress = 0;
            return false;
        }
        var output = getItem(FIRST_OUTPUT + index);
        int limit = Math.min(getMaxStackSize(), result.getMaxStackSize());
        return output.isEmpty() ? result.getCount() <= limit
                : ItemStack.isSameItemSameTags(output, result) && output.getCount() + result.getCount() <= limit;
    }

    private boolean cook(int index) {
        var lane = lanes[index];
        if (++lane.progress < lane.duration) return false;
        lane.progress = 0;
        var output = getItem(FIRST_OUTPUT + index);
        if (output.isEmpty()) items.set(FIRST_OUTPUT + index, lane.result.copy());
        else output.grow(lane.result.getCount());
        if (getItem(index).is(Items.WET_SPONGE) && getItem(FUEL).is(Items.BUCKET)) items.set(FUEL, new ItemStack(Items.WATER_BUCKET));
        getItem(index).shrink(1);
        experience += lane.recipe.getExperience();
        return true;
    }

    private static AbstractCookingRecipe findRecipe(Level level, ItemStack input) {
        var manager = level.getRecipeManager();
        Container single = new SimpleContainer(input);
        for (var type : recipeTypes()) {
            var recipe = manager.getRecipeFor(type, single, level).orElse(null);
            if (recipe != null) return recipe;
        }
        return null;
    }

    public static List<RecipeType<? extends AbstractCookingRecipe>> recipeTypes() {
        return CookingTypes.ORDER;
    }

    public static int cookingTicks(AbstractCookingRecipe recipe) {
        int speedTenths = recipe.getType() == RecipeType.SMELTING ? 26 : 13;
        return (int) Math.max(1, (recipe.getCookingTime() * 10L + speedTenths - 1) / speedTenths);
    }

    private static final class CookingTypes {
        private static final List<RecipeType<? extends AbstractCookingRecipe>> ORDER =
                List.of(PBMRecipes.COBALT_SMELTING_TYPE.get(), RecipeType.BLASTING, RecipeType.SMOKING, RecipeType.SMELTING);
    }

    public static boolean canCook(Level level, ItemStack stack) {
        return !stack.isEmpty() && findRecipe(level, stack) != null;
    }

    public static int fuelTime(ItemStack stack) {
        return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING);
    }

    private static int fraction(int current, int total) {
        return total <= 0 || current <= 0 ? 0 : (int) Math.min(1000, (current * 1000L + total - 1) / total);
    }

    public void popExperience(ServerPlayer player) {
        if (!(level instanceof ServerLevel serverLevel) || experience <= 0) return;
        int points = (int) experience;
        if (serverLevel.random.nextFloat() < experience - points) points++;
        if (points > 0) ExperienceOrb.award(serverLevel, player == null ? Vec3.atCenterOf(worldPosition) : player.position(), points);
        experience = 0;
        setChanged();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        burn = tag.getInt("Burn");
        maxBurn = Math.max(burn, tag.getInt("MaxBurn"));
        experience = tag.getFloat("Experience");
        for (int i = 0; i < lanes.length; i++) {
            lanes[i].progress = Math.max(0, tag.getInt("Progress" + i));
            lanes[i].recipeId = ResourceLocation.tryParse(tag.getString("Recipe" + i));
            lanes[i].manager = null;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        tag.putInt("Burn", burn);
        tag.putInt("MaxBurn", maxBurn);
        tag.putFloat("Experience", experience);
        for (int i = 0; i < lanes.length; i++) {
            tag.putInt("Progress" + i, lanes[i].progress);
            if (lanes[i].recipeId != null) tag.putString("Recipe" + i, lanes[i].recipeId.toString());
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.project_babylon_materials.cobalt_furnace");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new CobaltFurnaceMenu(id, inventory, this, data);
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (var item : items) if (!item.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        var removed = ContainerHelper.removeItem(items, slot, count);
        if (!removed.isEmpty()) {
            if (slot < FUEL && getItem(slot).isEmpty()) lanes[slot].progress = 0;
            setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        var removed = ContainerHelper.takeItem(items, slot);
        if (slot < FUEL && !removed.isEmpty()) lanes[slot].progress = 0;
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < FUEL && !ItemStack.isSameItemSameTags(getItem(slot), stack)) lanes[slot].progress = 0;
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        for (var lane : lanes) lane.progress = 0;
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == FUEL) return fuelTime(stack) > 0;
        return slot < FUEL && level != null && canCook(level, stack);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.UP ? INPUTS : side == Direction.DOWN ? OUTPUTS : FUEL_ONLY;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= FIRST_OUTPUT || (slot == FUEL && side == Direction.DOWN && (stack.is(Items.BUCKET) || stack.is(Items.WATER_BUCKET)));
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (!isRemoved() && cap == ForgeCapabilities.ITEM_HANDLER && side != null) {
            return handlers[side == Direction.UP ? 0 : side == Direction.DOWN ? 1 : 2].cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        for (var handler : handlers) handler.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        handlers = SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);
    }

    private static final class Lane {
        RecipeManager manager;
        ItemStack input = ItemStack.EMPTY;
        ItemStack result = ItemStack.EMPTY;
        AbstractCookingRecipe recipe;
        ResourceLocation recipeId;
        int progress;
        int duration;
    }
}
