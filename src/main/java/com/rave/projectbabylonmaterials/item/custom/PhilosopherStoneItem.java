package com.rave.projectbabylonmaterials.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class PhilosopherStoneItem extends Item {
    public static final int MAX_CHARGES = 100;
    public static final int RECHARGE_MINUTES = 2;
    private static final int LEGACY_CAPACITY = 3;
    private static final long RECHARGE_TICKS = RECHARGE_MINUTES * 60 * 20L;
    private static final long LEGACY_RECHARGE_TICKS = 20 * 60 * 20L;
    private static final String CHARGES = "AlchemyCharges";
    private static final String CAPACITY = "AlchemyChargeCapacity";
    private static final String NEXT_CHARGE = "AlchemyNextCharge";
    private static final String RECHARGE_INTERVAL = "AlchemyRechargeInterval";
    private static final String TOOLTIP = "item.project_babylon_materials.philosopher_stone.";

    public PhilosopherStoneItem() {
        super(new Properties().stacksTo(1));
    }

    public static boolean spendCharges(ItemStack stack, long gameTime, int cost) {
        if (!(stack.getItem() instanceof PhilosopherStoneItem) || cost <= 0) {
            return false;
        }
        ChargeState state = chargeState(stack, gameTime);
        if (state.charges() < cost) {
            return false;
        }
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(CAPACITY, MAX_CHARGES);
        tag.putInt(CHARGES, state.charges() - cost);
        tag.putLong(RECHARGE_INTERVAL, RECHARGE_TICKS);
        tag.putLong(NEXT_CHARGE, state.charges() == MAX_CHARGES ? gameTime + RECHARGE_TICKS : state.nextCharge());
        return true;
    }

    private static ChargeState chargeState(ItemStack stack, long gameTime) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(CHARGES)) {
            return new ChargeState(MAX_CHARGES, 0);
        }
        int capacity = tag.contains(CAPACITY) ? Mth.clamp(tag.getInt(CAPACITY), 1, MAX_CHARGES) : LEGACY_CAPACITY;
        int spent = capacity - Mth.clamp(tag.getInt(CHARGES), 0, capacity);
        int charges = MAX_CHARGES - spent;
        if (charges == MAX_CHARGES) {
            return new ChargeState(MAX_CHARGES, 0);
        }
        long storedInterval = tag.contains(RECHARGE_INTERVAL)
                ? Math.max(1L, Math.min(tag.getLong(RECHARGE_INTERVAL), LEGACY_RECHARGE_TICKS)) : LEGACY_RECHARGE_TICKS;
        long storedNext = tag.getLong(NEXT_CHARGE);
        if (storedNext <= 0 || storedNext > gameTime + storedInterval) {
            return new ChargeState(charges, gameTime + RECHARGE_TICKS);
        }
        long next = storedNext - storedInterval + RECHARGE_TICKS;
        if (gameTime < next) {
            return new ChargeState(charges, next);
        }
        long restored = 1 + (gameTime - next) / RECHARGE_TICKS;
        return restored >= MAX_CHARGES - charges
                ? new ChargeState(MAX_CHARGES, 0)
                : new ChargeState(charges + (int) restored, next + restored * RECHARGE_TICKS);
    }

    public static int charges(ItemStack stack, long gameTime) {
        return chargeState(stack, gameTime).charges();
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        long now = level == null ? 0 : level.getGameTime();
        ChargeState state = chargeState(stack, now);
        tooltip.add(Component.translatable(TOOLTIP + "description").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.translatable(TOOLTIP + "charges", state.charges(), MAX_CHARGES).withStyle(ChatFormatting.GOLD));
        if (level != null && state.charges() < MAX_CHARGES) {
            long seconds = (state.nextCharge() - now + 19) / 20;
            tooltip.add(Component.translatable(TOOLTIP + "recharge", seconds / 60, seconds % 60).withStyle(ChatFormatting.GRAY));
        }
    }

    private record ChargeState(int charges, long nextCharge) {
    }
}
