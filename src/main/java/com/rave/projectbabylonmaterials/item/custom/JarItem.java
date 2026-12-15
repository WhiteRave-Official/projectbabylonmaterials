package com.rave.projectbabylonmaterials.item.custom;

import com.rave.projectbabylonmaterials.block.entity.JarBlockEntity;
import com.rave.projectbabylonmaterials.tooltip.JarContentsTooltipData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.Optional;

public final class JarItem extends BlockItem {
    public JarItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return JarBlockEntity.storedPortions(stack) > 0 ? 1 : super.getMaxStackSize(stack);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ItemStack contents = JarBlockEntity.storedContents(stack);
        if (contents.isEmpty()) return Optional.empty();
        Component label = Component.translatable("block.project_babylon_materials.jar.contents",
                contents.getHoverName(), JarBlockEntity.storedPortions(stack), JarBlockEntity.CAPACITY)
                .withStyle(ChatFormatting.GRAY);
        return Optional.of(new JarContentsTooltipData(contents, label));
    }
}
