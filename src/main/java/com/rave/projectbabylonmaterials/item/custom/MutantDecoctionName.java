package com.rave.projectbabylonmaterials.item.custom;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

final class MutantDecoctionName {
    private static final String KEY = "item.project_babylon_materials.mixed_decoction.mutant";
    private static final int PREFIX_COUNT = 16;
    private static final int SUFFIX_COUNT = 16;
    private static final int NEUTRAL_SUFFIX_COUNT = 12;
    private static final int SPECIAL_COUNT = 16;

    private MutantDecoctionName() {
    }

    static CompoundTag roll(RandomSource random) {
        var name = new CompoundTag();
        int roll = random.nextInt(10);
        if (roll < 2) {
            name.putInt("Special", random.nextInt(SPECIAL_COUNT));
        } else {
            boolean neutral = roll < 6;
            if (neutral) {
                name.putBoolean("Neutral", true);
            }
            name.putInt("Prefix", random.nextInt(PREFIX_COUNT));
            name.putInt("Suffix", random.nextInt(neutral ? NEUTRAL_SUFFIX_COUNT : SUFFIX_COUNT));
        }
        return name;
    }

    static Component displayName(CompoundTag name) {
        int special = variant(name, "Special", SPECIAL_COUNT);
        if (special >= 0) {
            return Component.translatable(KEY + ".special." + special);
        }
        boolean neutral = name.getBoolean("Neutral");
        String pool = neutral ? KEY + ".neutral" : KEY;
        int prefix = variant(name, "Prefix", PREFIX_COUNT);
        int suffix = variant(name, "Suffix", neutral ? NEUTRAL_SUFFIX_COUNT : SUFFIX_COUNT);
        if (prefix >= 0 && suffix >= 0) {
            return Component.translatable(KEY + ".name", Component.translatable(pool + ".prefix." + prefix),
                    Component.translatable(pool + ".suffix." + suffix));
        }
        return Component.translatable(KEY);
    }

    private static int variant(CompoundTag name, String key, int count) {
        if (!name.contains(key, Tag.TAG_INT)) {
            return -1;
        }
        int value = name.getInt(key);
        return value >= 0 && value < count ? value : -1;
    }
}
