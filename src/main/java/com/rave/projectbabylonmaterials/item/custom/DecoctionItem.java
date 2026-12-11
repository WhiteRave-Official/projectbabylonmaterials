package com.rave.projectbabylonmaterials.item.custom;

import com.rave.projectbabylonmaterials.effect.DecoctionEffect;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class DecoctionItem extends Item {
    private final Supplier<MobEffect> effect;
    private final Consumer<LivingEntity> action;
    private final int durationSeconds;
    private final int amplifier;
    private final Dilution dilution;

    public DecoctionItem(Supplier<MobEffect> effect, int durationSeconds) {
        this(effect, durationSeconds, Dilution.STRENGTH);
    }

    public DecoctionItem(Supplier<MobEffect> effect, int durationSeconds, Dilution dilution) {
        this(effect, durationSeconds, 0, dilution);
    }

    protected DecoctionItem(Supplier<MobEffect> effect, int durationSeconds, int amplifier, Dilution dilution) {
        super(new Properties().stacksTo(1));
        this.effect = effect;
        this.durationSeconds = durationSeconds;
        this.amplifier = amplifier;
        this.dilution = dilution;
        this.action = null;
    }

    public DecoctionItem(int durationSeconds, Consumer<LivingEntity> effect) {
        super(new Properties().stacksTo(1));
        this.effect = null;
        this.action = effect;
        this.durationSeconds = durationSeconds;
        this.amplifier = 0;
        this.dilution = Dilution.STRENGTH;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        if (level.isClientSide) {
            return stack;
        }
        if (consumer instanceof ServerPlayer player) {
            CriteriaTriggers.CONSUME_ITEM.trigger(player, stack);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        applyContents(stack, consumer);
        if (consumer instanceof Player player) {
            return player.getAbilities().instabuild ? stack
                    : ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE));
        }
        stack.shrink(1);
        return new ItemStack(Items.GLASS_BOTTLE);
    }

    public boolean canMix() {
        return effect != null;
    }

    protected void applyContents(ItemStack stack, LivingEntity consumer) {
        if (action != null) {
            action.accept(consumer);
        } else {
            applyDose(consumer, 100);
        }
    }

    protected void applyDose(LivingEntity consumer, int percentage) {
        MobEffect type = effect.get();
        int duration = durationSeconds * 20;
        if (dilution != Dilution.STRENGTH) {
            duration = Math.max(1, Math.round(duration * (percentage / 100.0F)));
        }
        int strength = dilution != Dilution.DURATION && percentage < 100
                ? DecoctionEffect.dilutedAmplifier(percentage) : amplifier;
        var dose = new MobEffectInstance(type, duration, strength);
        var previous = consumer.getEffect(type);
        if (previous != null) {
            if (DecoctionEffect.isDiluted(strength) && !DecoctionEffect.isDiluted(previous.getAmplifier())) {
                return;
            }
            if (!DecoctionEffect.isDiluted(strength) && DecoctionEffect.isDiluted(previous.getAmplifier())) {
                consumer.forceAddEffect(dose, null);
                return;
            }
        }
        consumer.addEffect(dose);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".description"));
        if (durationSeconds > 0) {
            tooltip.add(Component.translatable("item.project_babylon_materials.decoction.duration",
                    String.format(java.util.Locale.ROOT, "%d:%02d", durationSeconds / 60, durationSeconds % 60)));
        }
    }

    public enum Dilution {
        STRENGTH,
        DURATION,
        BOTH
    }
}
