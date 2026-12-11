package com.rave.projectbabylonmaterials.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DecoctionEffect extends MobEffect {
    private static final int DILUTED_OFFSET = 20;
    private final Set<UUID> fixedModifiers = new HashSet<>();

    public DecoctionEffect(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }

    public DecoctionEffect modifier(Attribute attribute, String name, double amount, AttributeModifier.Operation operation) {
        addAttributeModifier(attribute, modifierId(name), amount, operation);
        return this;
    }

    public DecoctionEffect optionalMultiplier(String attribute, String name, double amount) {
        EffectAttributeCompat.addOptionalAttributeModifier(this, attribute, modifierId(name), amount,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
        return this;
    }

    public DecoctionEffect optionalAddition(String attribute, String name, double amount) {
        EffectAttributeCompat.addOptionalAttributeModifier(this, attribute, modifierId(name), amount,
                AttributeModifier.Operation.ADDITION);
        return this;
    }

    public DecoctionEffect optionalFixedAddition(String attribute, String name, double amount) {
        fixedModifiers.add(UUID.fromString(modifierId(name)));
        return optionalAddition(attribute, name, amount);
    }

    @Override
    public double getAttributeModifierValue(int amplifier, AttributeModifier modifier) {
        if (isDiluted(amplifier)) {
            return modifier.getAmount() * (fixedModifiers.contains(modifier.getId()) ? 1.0F : potency(amplifier));
        }
        return super.getAttributeModifierValue(amplifier, modifier);
    }

    public static int dilutedAmplifier(int percentage) {
        return DILUTED_OFFSET + percentage;
    }

    public static boolean isDiluted(int amplifier) {
        return amplifier > DILUTED_OFFSET && amplifier < DILUTED_OFFSET + 100;
    }

    public static float potency(int amplifier) {
        return isDiluted(amplifier) ? (amplifier - DILUTED_OFFSET) / 100.0F : 1.0F;
    }

    public static float potency(LivingEntity entity, MobEffect effect) {
        var active = effect == null ? null : entity.getEffect(effect);
        return active == null ? 0.0F : potency(active.getAmplifier());
    }

    private static String modifierId(String name) {
        return UUID.nameUUIDFromBytes(("project_babylon_materials:decoction/" + name).getBytes(StandardCharsets.UTF_8)).toString();
    }
}
