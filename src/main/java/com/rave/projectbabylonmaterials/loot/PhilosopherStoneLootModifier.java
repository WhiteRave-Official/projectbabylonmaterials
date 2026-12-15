package com.rave.projectbabylonmaterials.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rave.projectbabylonmaterials.init.PBMItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

public final class PhilosopherStoneLootModifier extends LootModifier {
    public static final Codec<PhilosopherStoneLootModifier> CODEC =
            RecordCodecBuilder.create(instance -> codecStart(instance).apply(instance, PhilosopherStoneLootModifier::new));

    private PhilosopherStoneLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        var id = context.getQueriedLootTableId();
        if (context.getLevel().getServer().getLootData().getLootTable(id).getParamSet() == LootContextParamSets.CHEST
                && context.getRandom().nextInt(400) == 0) {
            loot.add(new ItemStack(PBMItems.PHILOSOPHER_STONE.get()));
        }
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
