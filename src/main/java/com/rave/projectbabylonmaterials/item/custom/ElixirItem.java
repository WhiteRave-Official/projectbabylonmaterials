package com.rave.projectbabylonmaterials.item.custom;

import com.rave.projectbabylonmaterials.handler.ElixirCombatEvents;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import yesman.epicfight.world.effect.EpicFightMobEffects;

import java.util.ArrayList;
import java.util.function.Supplier;

public final class ElixirItem extends DecoctionItem {
    public static final int DURATION_SECONDS = 8 * 60;
    private final Supplier<MobEffect> effect;

    public ElixirItem(Supplier<MobEffect> effect) {
        super(effect, DURATION_SECONDS);
        this.effect = effect;
    }

    @Override
    public boolean canMix() {
        return false;
    }

    @Override
    protected void applyContents(ItemStack stack, LivingEntity consumer) {
        super.applyContents(stack, consumer);
        MobEffect type = effect.get();
        if (type == PBMEffects.ELIXIR_UNSTOPPABLE.get() && ModList.get().isLoaded("epicfight")) {
            addHiddenEffect(consumer, EpicFightMobEffects.STUN_IMMUNITY.get());
        } else if (type == PBMEffects.ELIXIR_IMMUNITY.get()) {
            consumer.removeEffect(MobEffects.POISON);
            consumer.removeEffect(MobEffects.WITHER);
        } else if (type == PBMEffects.ELIXIR_PURIFICATION.get()) {
            for (var active : new ArrayList<>(consumer.getActiveEffects())) {
                if (active.getEffect().getCategory() == MobEffectCategory.HARMFUL) {
                    consumer.removeEffect(active.getEffect());
                }
            }
        } else if (type == PBMEffects.ELIXIR_BLACK_SEA.get()) {
            addHiddenEffect(consumer, MobEffects.DOLPHINS_GRACE);
            addHiddenEffect(consumer, MobEffects.WATER_BREATHING);
        } else if (type == PBMEffects.ELIXIR_NORTH.get()) {
            for (var active : new ArrayList<>(consumer.getActiveEffects())) {
                if (ElixirCombatEvents.isNorthernDebuff(active.getEffect())) {
                    consumer.removeEffect(active.getEffect());
                }
            }
        }
    }

    private static void addHiddenEffect(LivingEntity consumer, MobEffect effect) {
        consumer.addEffect(new MobEffectInstance(effect, DURATION_SECONDS * 20, 0, false, false, false));
    }
}
