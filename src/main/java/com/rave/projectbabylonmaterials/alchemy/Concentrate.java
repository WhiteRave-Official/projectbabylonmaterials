package com.rave.projectbabylonmaterials.alchemy;

import com.rave.projectbabylonmaterials.init.PBMEffects;
import com.rave.projectbabylonmaterials.init.PBMItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

public enum Concentrate {
    POISON("poison", 0x6EAB36),
    FLAME("flame", 0xF47D24),
    BLIGHT("blight", 0x574666),
    ACID("acid", 0xC5D744),
    INFECTION("infection", 0xB34C69);

    public static final int COATING_TICKS = 8 * 60 * 20;
    private final String id;
    private final int color;

    Concentrate(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public String id() {
        return id;
    }

    public int color() {
        return color;
    }

    public Item item() {
        return switch (this) {
            case POISON -> PBMItems.ELIXIR_9.get();
            case FLAME -> PBMItems.ELIXIR_8.get();
            case BLIGHT -> PBMItems.ELIXIR_16.get();
            case ACID -> PBMItems.ELIXIR_13.get();
            case INFECTION -> PBMItems.ELIXIR_14.get();
        };
    }

    public static Concentrate byId(String id) {
        return switch (id) {
            case "poison" -> POISON;
            case "flame" -> FLAME;
            case "blight" -> BLIGHT;
            case "acid" -> ACID;
            case "infection" -> INFECTION;
            default -> null;
        };
    }

    public void onWeaponHit(LivingEntity target, LivingEntity attacker) {
        if ((this == POISON || this == FLAME || this == BLIGHT) && attacker.getRandom().nextFloat() >= 0.25F) {
            return;
        }
        switch (this) {
            case POISON -> apply(target, MobEffects.POISON, 6, 1, attacker);
            case FLAME -> ConcentrateWeaponEvents.ignite(target);
            case BLIGHT -> apply(target, MobEffects.WITHER, 8, 1, attacker);
            case ACID -> {
                if (!target.hasEffect(PBMEffects.CONCENTRATE_ACID_SPLASH.get())) {
                    var effect = PBMEffects.CONCENTRATE_CORROSION.get();
                    var current = target.getEffect(effect);
                    int amplifier = current == null ? 0 : Math.min(2, current.getAmplifier() + 1);
                    apply(target, effect, 10, amplifier, attacker);
                }
            }
            case INFECTION -> apply(target, PBMEffects.CONCENTRATE_DEEP_WOUNDS.get(), 10, 0, attacker);
        }
    }

    public void onSplash(LivingEntity target, Entity owner, DamageSource fireDamage) {
        switch (this) {
            case POISON -> apply(target, MobEffects.POISON, 8, 5, owner);
            case FLAME -> {
                target.hurt(fireDamage, 6.0F);
                target.setSecondsOnFire(10);
            }
            case BLIGHT -> apply(target, MobEffects.WITHER, 8, 5, owner);
            case ACID -> {
                if (apply(target, PBMEffects.CONCENTRATE_ACID_SPLASH.get(), 8, 0, owner)) {
                    target.removeEffect(PBMEffects.CONCENTRATE_CORROSION.get());
                }
            }
            case INFECTION -> apply(target, PBMEffects.CONCENTRATE_DEEP_WOUNDS.get(), 30, 1, owner);
        }
    }

    private static boolean apply(LivingEntity target, MobEffect effect, int seconds, int amplifier, Entity owner) {
        return target.addEffect(new MobEffectInstance(effect, seconds * 20, amplifier), owner);
    }
}
