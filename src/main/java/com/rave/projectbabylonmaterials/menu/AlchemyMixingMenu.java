package com.rave.projectbabylonmaterials.menu;

import com.rave.projectbabylonmaterials.alchemy.AlchemyTransmutation;
import com.rave.projectbabylonmaterials.alchemy.AlchemyTransmutation.Mode;
import com.rave.projectbabylonmaterials.block.entity.AlchemyMixingInventory;
import com.rave.projectbabylonmaterials.block.entity.MagicalInfuserBlockEntity;
import com.rave.projectbabylonmaterials.init.PBMMenus;
import net.minecraft.network.FriendlyByteBuf;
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
import net.minecraftforge.network.NetworkHooks;

import java.util.Optional;

public final class AlchemyMixingMenu extends AbstractContainerMenu {
    public static final int DUPLICATE_BUTTON = 2;
    public static final int CONVERT_BUTTON = 3;
    private static final int INVENTORY_START = 4;
    private static final int HOTBAR_START = INVENTORY_START + 27;
    private static final int INVENTORY_END = HOTBAR_START + 9;
    private final MagicalInfuserBlockEntity mixer;
    private final AlchemyMixingInventory mixing;
    private final ContainerData data;

    public AlchemyMixingMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
        this(id, inventory, (MagicalInfuserBlockEntity) inventory.player.level().getBlockEntity(buffer.readBlockPos()));
    }

    public AlchemyMixingMenu(int id, Inventory inventory, MagicalInfuserBlockEntity mixer) {
        super(PBMMenus.ALCHEMY_MIXING.get(), id);
        this.mixer = mixer;
        mixing = mixer == null ? null : mixer.getMixing();
        Container storage = mixing == null ? new SimpleContainer(INVENTORY_START) : mixing;
        data = mixing == null ? new SimpleContainerData(2) : mixing.data();
        addDataSlots(data);
        addSlot(new MixingSlot(storage, AlchemyMixingInventory.FIRST, 45, 38));
        addSlot(new MixingSlot(storage, AlchemyMixingInventory.SECOND, 86, 38));
        addSlot(new MixingSlot(storage, AlchemyMixingInventory.REAGENT, 40, 73));
        addSlot(new MixingSlot(storage, AlchemyMixingInventory.OUTPUT, 162, 65));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 22 + col * 18, 119 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 22 + col * 18, 177));
        }
    }

    public int getProgressPixels(int width) {
        return AlchemyMixingInventory.progressPixels(data, width);
    }

    public boolean hasPhilosopherStone() {
        return mixing != null && mixing.hasPhilosopherStone();
    }

    public int stoneCharges() {
        return mixing == null ? 0 : mixing.stoneCharges();
    }

    public Optional<AlchemyTransmutation.Operation> preview(Mode mode) {
        return mixing == null ? Optional.empty() : mixing.preview(mode);
    }

    public boolean canTransmute(AlchemyTransmutation.Operation operation) {
        return mixing != null && getCarried().isEmpty() && mixing.canTransmute(operation);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer server) || !getCarried().isEmpty() || !stillValid(player)) {
            return false;
        }
        return switch (id) {
            case 0 -> {
                NetworkHooks.openScreen(server, mixer, mixer.getBlockPos());
                yield true;
            }
            case DUPLICATE_BUTTON -> mixing != null && mixing.transmute(Mode.DUPLICATE);
            case CONVERT_BUTTON -> mixing != null && mixing.transmute(Mode.CONVERT);
            default -> false;
        };
    }

    @Override
    public boolean stillValid(Player player) {
        return mixer != null && mixer.isAlchemyMixer() && mixer.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        boolean moved = index < INVENTORY_START
                ? moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, true)
                : moveItemStackTo(stack, 0, INVENTORY_START - 1, false)
                        || (index < HOTBAR_START ? moveItemStackTo(stack, HOTBAR_START, INVENTORY_END, false)
                                                 : moveItemStackTo(stack, INVENTORY_START, HOTBAR_START, false));
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return copy;
    }

    private static final class MixingSlot extends Slot {
        private MixingSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return container instanceof AlchemyMixingInventory mixing && mixing.accepts(getContainerSlot(), stack);
        }
    }
}
