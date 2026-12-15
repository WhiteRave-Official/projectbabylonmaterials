package com.rave.projectbabylonmaterials.menu;

import com.rave.projectbabylonmaterials.block.entity.PlantIncubatorBlockEntity;
import com.rave.projectbabylonmaterials.init.PBMMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import static com.rave.projectbabylonmaterials.block.entity.PlantIncubatorBlockEntity.*;

public final class PlantIncubatorMenu extends AbstractContainerMenu {
    private static final int MAIN_END = SIZE + 27;
    private static final int INVENTORY_END = MAIN_END + 9;
    private final Container container;
    private final ContainerData data;

    public PlantIncubatorMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(SIZE), new SimpleContainerData(DATA_SIZE));
    }

    public PlantIncubatorMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(PBMMenus.PLANT_INCUBATOR.get(), id);
        checkContainerSize(container, SIZE);
        checkContainerDataCount(data, DATA_SIZE);
        this.container = container;
        this.data = data;

        addSlot(new IncubatorSlot(WATER, 29, 35, 1));
        addSlot(new IncubatorSlot(FERTILIZER, 29, 59, 64));
        addSlot(new IncubatorSlot(PLANT, 77, 34, 1));
        addSlot(new IncubatorSlot(SOIL, 77, 56, 1));
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new IncubatorSlot(FIRST_OUTPUT + row * 3 + col, 126 + col * 18, 40 + row * 18, 64));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 16 + col * 18, 103 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 16 + col * 18, 164));
        addDataSlots(data);
    }

    public int water() {
        return data.get(DATA_WATER);
    }

    public int waterCapacity() {
        return PlantIncubatorBlockEntity.waterCapacity(isUpgraded());
    }

    private boolean isUpgraded() {
        return data.get(DATA_UPGRADED) != 0;
    }

    public int progress() {
        return data.get(DATA_PROGRESS);
    }

    public int light() {
        return data.get(DATA_LIGHT);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < SIZE) {
            if (!moveItemStackTo(stack, SIZE, INVENTORY_END, true)) return ItemStack.EMPTY;
        } else {
            int target = inputSlot(stack);
            if (target >= 0 && moveItemStackTo(stack, target, target + 1, false)) {
                slot.setChanged();
            } else if (index < MAIN_END) {
                if (!moveItemStackTo(stack, MAIN_END, INVENTORY_END, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, SIZE, MAIN_END, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }

    private boolean accepts(int slot, ItemStack stack) {
        return PlantIncubatorBlockEntity.accepts(slot, stack, isUpgraded());
    }

    private int inputSlot(ItemStack stack) {
        for (int slot = WATER; slot <= SOIL; slot++) {
            if (accepts(slot, stack)) return slot;
        }
        return -1;
    }

    private final class IncubatorSlot extends Slot {
        private final int index;
        private final int limit;

        private IncubatorSlot(int index, int x, int y, int limit) {
            super(PlantIncubatorMenu.this.container, index, x, y);
            this.index = index;
            this.limit = limit;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return accepts(index, stack);
        }

        @Override
        public int getMaxStackSize() {
            return limit;
        }
    }
}
