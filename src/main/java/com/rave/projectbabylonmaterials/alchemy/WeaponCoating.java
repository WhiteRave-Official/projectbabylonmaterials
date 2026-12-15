package com.rave.projectbabylonmaterials.alchemy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public record WeaponCoating(Concentrate concentrate, long expiresAt) {
    private static final String TAG = "PBMConcentrate";

    public static void apply(ItemStack weapon, Concentrate concentrate, Level level) {
        CompoundTag tag = weapon.getOrCreateTagElement(TAG);
        tag.putString("Type", concentrate.id());
        tag.putLong("ExpiresAt", gameTime(level) + Concentrate.COATING_TICKS);
    }

    public static WeaponCoating read(ItemStack weapon, Level level) {
        CompoundTag tag = weapon.getTagElement(TAG);
        if (tag == null || level == null) {
            return null;
        }
        long expiry = tag.getLong("ExpiresAt");
        Concentrate concentrate = Concentrate.byId(tag.getString("Type"));
        return expiry > gameTime(level) && concentrate != null ? new WeaponCoating(concentrate, expiry) : null;
    }

    public int remainingSeconds(Level level) {
        return (int) Math.min(Concentrate.COATING_TICKS / 20, Math.max(0, (expiresAt - gameTime(level) + 19) / 20));
    }

    private static long gameTime(Level level) {
        return level.getGameTime();
    }
}
