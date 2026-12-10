package com.rave.projectbabylonmaterials.menu;

import com.rave.projectbabylonmaterials.block.entity.MagicalInfuserBlockEntity;
import com.rave.projectbabylonmaterials.init.PBMMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

public final class AlchemyMixingMenu extends AbstractContainerMenu {
    private final MagicalInfuserBlockEntity mixer;

    public AlchemyMixingMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
        this(id, inventory, (MagicalInfuserBlockEntity) inventory.player.level().getBlockEntity(buffer.readBlockPos()));
    }

    public AlchemyMixingMenu(int id, Inventory inventory, MagicalInfuserBlockEntity mixer) {
        super(PBMMenus.ALCHEMY_MIXING.get(), id);
        this.mixer = mixer;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 60 + col * 18, 124 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 60 + col * 18, 182));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0 && player instanceof ServerPlayer server && getCarried().isEmpty() && stillValid(player)) {
            NetworkHooks.openScreen(server, mixer, mixer.getBlockPos());
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return mixer != null && mixer.isAlchemyMixer() && mixer.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (!(index < 27 ? moveItemStackTo(stack, 27, 36, false) : moveItemStackTo(stack, 0, 27, false))) {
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
}
