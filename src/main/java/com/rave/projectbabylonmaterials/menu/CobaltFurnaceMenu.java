package com.rave.projectbabylonmaterials.menu;

import com.rave.projectbabylonmaterials.block.entity.CobaltFurnaceBlockEntity;
import com.rave.projectbabylonmaterials.init.PBMMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class CobaltFurnaceMenu extends AbstractContainerMenu {
    private static final int SIZE = CobaltFurnaceBlockEntity.SIZE;
    private static final int FUEL = CobaltFurnaceBlockEntity.FUEL;
    private static final int FIRST_OUTPUT = CobaltFurnaceBlockEntity.FIRST_OUTPUT;
    private static final int MAIN_END = SIZE + 27;
    private static final int INVENTORY_END = MAIN_END + 9;
    private final Container container;
    private final ContainerData data;
    private final Level level;

    public CobaltFurnaceMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(SIZE), new SimpleContainerData(CobaltFurnaceBlockEntity.DATA_SIZE));
    }

    public CobaltFurnaceMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(PBMMenus.COBALT_FURNACE.get(), id);
        checkContainerSize(container, SIZE);
        checkContainerDataCount(data, CobaltFurnaceBlockEntity.DATA_SIZE);
        this.container = container;
        this.data = data;
        level = inventory.player.level();

        addSlot(input(0, 53));
        addSlot(input(1, 126));
        addSlot(new Slot(container, FUEL, 90, 86) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return CobaltFurnaceBlockEntity.fuelTime(stack) > 0;
            }
        });
        addSlot(output(FIRST_OUTPUT, 54));
        addSlot(output(FIRST_OUTPUT + 1, 127));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 18 + col * 18, 113 + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 18 + col * 18, 170));
        addDataSlots(data);
    }

    private Slot input(int index, int x) {
        return new Slot(container, index, x, 30) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return CobaltFurnaceBlockEntity.canCook(level, stack);
            }
        };
    }

    private Slot output(int index, int x) {
        return new Slot(container, index, x, 59) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                if (player instanceof ServerPlayer server && container instanceof CobaltFurnaceBlockEntity furnace) furnace.popExperience(server);
                super.onTake(player, stack);
            }
        };
    }

    public int burnBar(int width) {
        return scaled(0, width);
    }

    public int progressBar(int lane, int width) {
        return scaled(lane + 1, width);
    }

    private int scaled(int index, int width) {
        int fraction = data.get(index);
        return fraction == 0 ? 0 : (fraction * width + 999) / 1000;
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
        } else if (!(getSlot(0).mayPlace(stack) && moveItemStackTo(stack, 0, FUEL, false))
                && !(getSlot(FUEL).mayPlace(stack) && moveItemStackTo(stack, FUEL, FUEL + 1, false))) {
            if (index < MAIN_END) {
                if (!moveItemStackTo(stack, MAIN_END, INVENTORY_END, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, SIZE, MAIN_END, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }
}
