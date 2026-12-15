package com.rave.projectbabylonmaterials.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

public final class FateOreLootModifier extends LootModifier {
    public static final Codec<FateOreLootModifier> CODEC =
            RecordCodecBuilder.create(instance -> codecStart(instance).apply(instance, FateOreLootModifier::new));
    private static final TagKey<Block> ORES = BlockTags.create(new ResourceLocation("project_babylon_materials:detectable_ores"));

    private FateOreLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        var state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (state == null || !state.is(ORES)
                || !(context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof ServerPlayer player)
                || !player.hasEffect(PBMEffects.ELIXIR_FATE.get())) {
            return loot;
        }
        var tool = context.getParamOrNull(LootContextParams.TOOL);
        if (tool != null && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0) {
            return loot;
        }
        int originalSize = loot.size();
        for (int i = 0; i < originalSize; i++) {
            ItemStack stack = loot.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            int count = stack.getCount();
            int remainder = count % 4;
            int extra = count / 4 + (remainder > 0 && context.getRandom().nextInt(4) < remainder ? 1 : 0);
            int added = Math.min(extra, Math.max(0, stack.getMaxStackSize() - count));
            stack.grow(added);
            for (int remaining = extra - added; remaining > 0; remaining -= stack.getMaxStackSize()) {
                loot.add(stack.copyWithCount(Math.min(remaining, stack.getMaxStackSize())));
            }
        }
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
