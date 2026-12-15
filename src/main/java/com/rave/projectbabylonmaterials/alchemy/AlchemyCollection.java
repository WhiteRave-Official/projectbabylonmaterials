package com.rave.projectbabylonmaterials.alchemy;

import com.rave.projectbabylonmaterials.init.PBMItems;
import com.rave.projectbabylonmaterials.item.custom.DecoctionItem;
import com.rave.projectbabylonmaterials.item.custom.ElixirItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Objects;

public final class AlchemyCollection {
    private static final String COLLECTION_TAG = "project_babylon_materials:alchemy_collection";

    private AlchemyCollection() {
    }

    public static void acquirePlant(ServerPlayer player, ItemStack stack) {
        if (!stack.isEmpty() && AlchemyPlants.contains(stack.getItem())) {
            unlock(player, stack);
        }
    }

    public static void brewDecoction(ServerPlayer player, ItemStack stack) {
        if (stack.getItem() instanceof DecoctionItem && !(stack.getItem() instanceof ElixirItem)
                && !stack.is(PBMItems.MIXED_DECOCTION.get())) {
            unlock(player, stack);
        }
    }

    public static List<ResourceLocation> snapshot(ServerPlayer player) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            acquirePlant(player, inventory.getItem(i));
        }
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(COLLECTION_TAG)
                .getAllKeys().stream().map(ResourceLocation::tryParse).filter(Objects::nonNull).toList();
    }

    private static void unlock(ServerPlayer player, ItemStack stack) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) {
            return;
        }
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = compound(root, Player.PERSISTED_NBT_TAG);
        CompoundTag collection = compound(persisted, COLLECTION_TAG);
        String key = id.toString();
        if (!collection.contains(key)) {
            collection.putBoolean(key, true);
        }
    }

    private static CompoundTag compound(CompoundTag parent, String key) {
        if (!parent.contains(key, Tag.TAG_COMPOUND)) {
            parent.put(key, new CompoundTag());
        }
        return parent.getCompound(key);
    }
}
