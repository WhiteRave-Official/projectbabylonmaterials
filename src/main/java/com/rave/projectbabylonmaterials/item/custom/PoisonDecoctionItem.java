package com.rave.projectbabylonmaterials.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class PoisonDecoctionItem extends DecoctionItem {
    public PoisonDecoctionItem() {
        super(0, LivingEntity::kill);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("item.project_babylon_materials.decoction_20.warning")
                .withStyle(ChatFormatting.RED));
    }
}
