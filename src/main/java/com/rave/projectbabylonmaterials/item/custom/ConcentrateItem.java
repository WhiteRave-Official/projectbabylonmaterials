package com.rave.projectbabylonmaterials.item.custom;

import com.rave.projectbabylonmaterials.alchemy.Concentrate;
import com.rave.projectbabylonmaterials.alchemy.ConcentrateActions;
import com.rave.projectbabylonmaterials.alchemy.ConcentrateWeaponEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class ConcentrateItem extends Item {
    private final Concentrate concentrate;

    public ConcentrateItem(Concentrate concentrate) {
        super(new Properties().stacksTo(1));
        this.concentrate = concentrate;
    }

    public Concentrate concentrate() {
        return concentrate;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }
        if (!ConcentrateActions.canStart(player)) {
            return InteractionResultHolder.fail(stack);
        }
        if (player.isShiftKeyDown()) {
            if (!ConcentrateWeaponEvents.canCoat(player.getOffhandItem())) {
                return InteractionResultHolder.fail(stack);
            }
            if (player instanceof ServerPlayer server) {
                ConcentrateActions.beginApplication(server, stack);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        player.startUsingItem(hand);
        if (player instanceof ServerPlayer server && server.isUsingItem()) {
            ConcentrateActions.beginAim(server, stack);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof ServerPlayer player) {
            ConcentrateActions.releaseAim(player, stack);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".coating"));
        tooltip.add(Component.translatable(getDescriptionId() + ".splash"));
        tooltip.add(Component.translatable("item.project_babylon_materials.concentrate.controls"));
    }
}
