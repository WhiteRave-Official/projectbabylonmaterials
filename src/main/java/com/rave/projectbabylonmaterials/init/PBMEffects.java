package com.rave.projectbabylonmaterials.init;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.effect.AshMemoryEffect;
import com.rave.projectbabylonmaterials.effect.BleedDebuff;
import com.rave.projectbabylonmaterials.effect.BrimstoneFireDebuff;
import com.rave.projectbabylonmaterials.effect.BrimstoneFlamesDebuff;
import com.rave.projectbabylonmaterials.effect.BrokenArmorDebuff;
import com.rave.projectbabylonmaterials.effect.ChainedDebuff;
import com.rave.projectbabylonmaterials.effect.ConcussedDebuff;
import com.rave.projectbabylonmaterials.effect.CritResistanceEffect;
import com.rave.projectbabylonmaterials.effect.DecoctionEffect;
import com.rave.projectbabylonmaterials.effect.ExhaustedDebuff;
import com.rave.projectbabylonmaterials.effect.FearDebuff;
import com.rave.projectbabylonmaterials.effect.FrozenDebuff;
import com.rave.projectbabylonmaterials.effect.HealingDecoctionEffect;
import com.rave.projectbabylonmaterials.effect.HolySigilEffect;
import com.rave.projectbabylonmaterials.effect.InShadowsEffect;
import com.rave.projectbabylonmaterials.effect.MagicalResistanceEffect;
import com.rave.projectbabylonmaterials.effect.MarkedDebuff;
import com.rave.projectbabylonmaterials.effect.PhysicalResistanceEffect;
import com.rave.projectbabylonmaterials.effect.ProvokeDebuff;
import com.rave.projectbabylonmaterials.effect.ShadowFormEffect;
import com.rave.projectbabylonmaterials.effect.UnstableDebuff;
import com.rave.projectbabylonmaterials.effect.WeaponChipDebuff;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class PBMEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ProjectBabylonMaterials.MODID);

    public static final RegistryObject<MobEffect> UNSTABLE = EFFECTS.register("unstable_debuff", UnstableDebuff::new);
    public static final RegistryObject<MobEffect> BLEED_DEBUFF = EFFECTS.register("bleed_debuff", BleedDebuff::new);
    public static final RegistryObject<MobEffect> BROKEN_ARMOR_DEBUFF = EFFECTS.register("broken_armor_debuff", BrokenArmorDebuff::new);
    public static final RegistryObject<MobEffect> WEAPON_CHIP = EFFECTS.register("weapon_chip_debuff", WeaponChipDebuff::new);
    public static final RegistryObject<MobEffect> FEAR_DEBUFF = EFFECTS.register("fear_debuff", FearDebuff::new);
    public static final RegistryObject<MobEffect> MARKED = EFFECTS.register("marked_debuff", MarkedDebuff::new);
    public static final RegistryObject<MobEffect> CHAINED = EFFECTS.register("chained_debuff", ChainedDebuff::new);
    public static final RegistryObject<MobEffect> FROZEN = EFFECTS.register("frozen_debuff", FrozenDebuff::new);
    public static final RegistryObject<MobEffect> FRAGILITY = EFFECTS.register("fragility_debuff", com.rave.projectbabylonmaterials.effect.FragilityDebuff::new);
    public static final RegistryObject<MobEffect> ABYSS_CHAINS = EFFECTS.register("abyss_chains_debuff", com.rave.projectbabylonmaterials.effect.AbyssChainsDebuff::new);
    public static final RegistryObject<MobEffect> ABYSS_SUSPENSION = EFFECTS.register("abyss_suspension_debuff", com.rave.projectbabylonmaterials.effect.AbyssSuspensionDebuff::new);
    public static final RegistryObject<MobEffect> FROST_SHOCK = EFFECTS.register("frost_shock_debuff", com.rave.projectbabylonmaterials.effect.FrostShockDebuff::new);
    public static final RegistryObject<MobEffect> NATURE_CURSE = EFFECTS.register("nature_curse_debuff", com.rave.projectbabylonmaterials.effect.NatureCurseDebuff::new);
    public static final RegistryObject<MobEffect> SPORES = EFFECTS.register("spores_debuff", com.rave.projectbabylonmaterials.effect.SporesDebuff::new);
    public static final RegistryObject<MobEffect> BRIMSTONE_FLAMES = EFFECTS.register("brimstone_flames_debuff", BrimstoneFlamesDebuff::new);
    public static final RegistryObject<MobEffect> BRIMSTONE_FIRE = EFFECTS.register("brimstone_fire_debuff", BrimstoneFireDebuff::new);
    public static final RegistryObject<MobEffect> CONCUSSED = EFFECTS.register("concussed_debuff", ConcussedDebuff::new);
    public static final RegistryObject<MobEffect> MAGIC_BRAND = EFFECTS.register("magic_brand_debuff", com.rave.projectbabylonmaterials.effect.MagicBrandDebuff::new);
    public static final RegistryObject<MobEffect> MAGICAL_EXHAUSTION = EFFECTS.register("magical_exhaustion_debuff", com.rave.projectbabylonmaterials.effect.MagicalExhaustionDebuff::new);
    public static final RegistryObject<MobEffect> EXHAUSTED = EFFECTS.register("exhausted_debuff", ExhaustedDebuff::new);
    public static final RegistryObject<MobEffect> PHYSICAL_RESISTANCE = EFFECTS.register("physical_resistance_buff", PhysicalResistanceEffect::new);
    public static final RegistryObject<MobEffect> MAGICAL_RESISTANCE = EFFECTS.register("magical_resistance_buff", MagicalResistanceEffect::new);
    public static final RegistryObject<MobEffect> ASH_MEMORY = EFFECTS.register("ash_memory_buff", AshMemoryEffect::new);
    public static final RegistryObject<MobEffect> HOLY_SIGIL = EFFECTS.register("holy_sigil_buff", HolySigilEffect::new);
    public static final RegistryObject<MobEffect> CRIT_RESISTANCE = EFFECTS.register("crit_resistance_buff", CritResistanceEffect::new);
    public static final RegistryObject<MobEffect> PROVOKE_DEBUFF = EFFECTS.register("provoke_debuff", ProvokeDebuff::new);
    public static final RegistryObject<MobEffect> SHADOW_FORM = EFFECTS.register("shadow_form_buff", ShadowFormEffect::new);
    public static final RegistryObject<MobEffect> IN_SHADOWS = EFFECTS.register("in_shadows_buff", InShadowsEffect::new);

    public static final RegistryObject<MobEffect> DECOCTION_HEALING = EFFECTS.register("decoction_healing", HealingDecoctionEffect::new);
    public static final RegistryObject<MobEffect> DECOCTION_BOUNCE = EFFECTS.register("decoction_bounce",
            () -> new DecoctionEffect(0x87C853));
    public static final RegistryObject<MobEffect> DECOCTION_MANA = EFFECTS.register("decoction_mana",
            () -> new DecoctionEffect(0x6587E5)
                    .optionalMultiplier("irons_spellbooks:mana_regen", "mana_regen", 0.50D));
    public static final RegistryObject<MobEffect> DECOCTION_PERSISTENCE = EFFECTS.register("decoction_persistence",
            () -> new DecoctionEffect(0x78B798)
                    .modifier(Attributes.MOVEMENT_SPEED, "movement_speed", 0.08D, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> DECOCTION_STRENGTH = EFFECTS.register("decoction_strength",
            () -> new DecoctionEffect(0xD26D56));
    public static final RegistryObject<MobEffect> DECOCTION_MIGHT = EFFECTS.register("decoction_might",
            () -> new DecoctionEffect(0xC08653)
                    .optionalMultiplier("epicfight:impact", "impact", 0.12D)
                    .optionalMultiplier("epicfight:offhand_impact", "offhand_impact", 0.12D)
                    .modifier(Attributes.KNOCKBACK_RESISTANCE, "knockback", 1.0D, AttributeModifier.Operation.ADDITION));
    public static final RegistryObject<MobEffect> DECOCTION_AGILITY = EFFECTS.register("decoction_agility",
            () -> new DecoctionEffect(0xDAB86F)
                    .modifier(Attributes.ATTACK_SPEED, "attack_speed", 0.08D, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> DECOCTION_PROTECTION = EFFECTS.register("decoction_protection",
            () -> new DecoctionEffect(0x879AA9)
                    .modifier(Attributes.ARMOR, "armor", 0.08D, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> DECOCTION_CLARITY = EFFECTS.register("decoction_clarity",
            () -> new DecoctionEffect(0xE8CB6A));
    public static final RegistryObject<MobEffect> DECOCTION_INTUITION = EFFECTS.register("decoction_intuition",
            () -> new DecoctionEffect(0x9B82CC));

    public static final RegistryObject<MobEffect> DECOCTION_ENDURANCE = EFFECTS.register("decoction_endurance",
            () -> new DecoctionEffect(0x79AE72)
                    .optionalMultiplier("epicfight:staminar", "endurance_capacity", 0.15D)
                    .optionalMultiplier("epicfight:stamina_regen", "endurance_regen", 0.25D));
    public static final RegistryObject<MobEffect> DECOCTION_RESOLVE = EFFECTS.register("decoction_resolve",
            () -> new DecoctionEffect(0xAEB4C2)
                    .modifier(Attributes.ARMOR_TOUGHNESS, "resolve_toughness", 0.05D, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> DECOCTION_CRUELTY = EFFECTS.register("decoction_cruelty",
            () -> new DecoctionEffect(0xCE5159)
                    .modifier(PBAttributes.CRIT_DAMAGE.get(), "cruelty_damage", 0.15D, AttributeModifier.Operation.ADDITION)
                    .modifier(PBAttributes.CRIT_CHANCE.get(), "cruelty_chance", 0.10D, AttributeModifier.Operation.ADDITION));
    public static final RegistryObject<MobEffect> DECOCTION_FIRE_HEART = EFFECTS.register("decoction_fire_heart",
            () -> new DecoctionEffect(0xED7832));
    public static final RegistryObject<MobEffect> DECOCTION_RAGE = EFFECTS.register("decoction_rage",
            () -> new DecoctionEffect(0xBC4648)
                    .optionalAddition("epicfight:armor_negation", "rage_negation", 15.0D)
                    .optionalAddition("epicfight:offhand_armor_negation", "rage_offhand_negation", 15.0D)
                    .optionalFixedAddition("epicfight:max_strikes", "rage_strikes", 1.0D)
                    .optionalFixedAddition("epicfight:offhand_max_strikes", "rage_offhand_strikes", 1.0D));
    public static final RegistryObject<MobEffect> DECOCTION_INVISIBILITY = EFFECTS.register("decoction_invisibility",
            ShadowFormEffect::new);
    public static final RegistryObject<MobEffect> DECOCTION_VITALITY = EFFECTS.register("decoction_vitality",
            () -> new DecoctionEffect(0xD36C6D)
                    .modifier(Attributes.MAX_HEALTH, "vitality_health", 0.15D, AttributeModifier.Operation.MULTIPLY_TOTAL)
                    .modifier(PBAttributes.HEALING_STRENGTH.get(), "vitality_healing", 0.15D, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> DECOCTION_MINER = EFFECTS.register("decoction_miner",
            () -> new DecoctionEffect(0x76D4B5));
    public static final RegistryObject<MobEffect> DECOCTION_SORCERY = EFFECTS.register("decoction_sorcery",
            () -> new DecoctionEffect(0x9D78DC));
    public static final RegistryObject<MobEffect> DECOCTION_KNOWLEDGE = EFFECTS.register("decoction_knowledge",
            () -> new DecoctionEffect(0xE1B66B)
                    .optionalMultiplier("irons_spellbooks:cast_time_reduction", "knowledge_cast_speed", 0.10D)
                    .optionalMultiplier("irons_spellbooks:cooldown_reduction", "knowledge_cooldowns", 0.10D));
    public static final RegistryObject<MobEffect> DECOCTION_BATTLE_RHYTHM = EFFECTS.register("decoction_battle_rhythm",
            () -> new DecoctionEffect(0xDE945C));
    public static final RegistryObject<MobEffect> DECOCTION_MAGIC_POWER = EFFECTS.register("decoction_magic_power",
            () -> new DecoctionEffect(0x675DC2)
                    .optionalMultiplier("irons_spellbooks:max_mana", "magic_power_capacity", 0.25D));

    public static final RegistryObject<MobEffect> DECOCTION_LIGHT = EFFECTS.register("decoction_light",
            () -> new DecoctionEffect(0xF5CF62));
    public static final RegistryObject<MobEffect> DECOCTION_BLOOM = EFFECTS.register("decoction_bloom",
            () -> new DecoctionEffect(0x81C96C));
    public static final RegistryObject<MobEffect> DECOCTION_DIGGER = EFFECTS.register("decoction_digger",
            () -> new DecoctionEffect(0xB8895A));

    public static final RegistryObject<MobEffect> ELIXIR_FATE = EFFECTS.register("elixir_fate",
            () -> new DecoctionEffect(0xE2B857));
    public static final RegistryObject<MobEffect> ELIXIR_SHADOWS = EFFECTS.register("elixir_shadows",
            () -> new DecoctionEffect(0x725FB2));
    public static final RegistryObject<MobEffect> ELIXIR_NORTH = EFFECTS.register("elixir_north",
            () -> new DecoctionEffect(0x8FCDEC));
    public static final RegistryObject<MobEffect> ELIXIR_UNSTOPPABLE = EFFECTS.register("elixir_unstoppable",
            () -> new DecoctionEffect(0xCE934D));
    public static final RegistryObject<MobEffect> ELIXIR_IMMUNITY = EFFECTS.register("elixir_immunity",
            () -> new DecoctionEffect(0x6CB779));
    public static final RegistryObject<MobEffect> ELIXIR_PHOENIX = EFFECTS.register("elixir_phoenix",
            () -> new DecoctionEffect(0xF08539));
    public static final RegistryObject<MobEffect> ELIXIR_BLOOD = EFFECTS.register("elixir_blood",
            () -> new DecoctionEffect(0xB42F54)
                    .optionalMultiplier("irons_spellbooks:blood_spell_power", "elixir_blood_power", 0.15D)
                    .modifier(PBAttributes.LIFESTEAL.get(), "elixir_blood_lifesteal", 0.08D, AttributeModifier.Operation.ADDITION));
    public static final RegistryObject<MobEffect> ELIXIR_PURIFICATION = EFFECTS.register("elixir_purification",
            () -> new DecoctionEffect(0xB6DAC1));
    public static final RegistryObject<MobEffect> ELIXIR_SANCTITY = EFFECTS.register("elixir_sanctity",
            () -> new DecoctionEffect(0xEED17E));
    public static final RegistryObject<MobEffect> ELIXIR_UNITY = EFFECTS.register("elixir_unity",
            () -> new DecoctionEffect(0xC692E5));
    public static final RegistryObject<MobEffect> ELIXIR_BLACK_SEA = EFFECTS.register("elixir_black_sea",
            () -> new DecoctionEffect(0x436BA8));
    public static final RegistryObject<MobEffect> ELIXIR_GRAVITY = EFFECTS.register("elixir_gravity",
            () -> new DecoctionEffect(0x8877AB));
    public static final RegistryObject<MobEffect> ELIXIR_TITAN = EFFECTS.register("elixir_titan",
            () -> new DecoctionEffect(0x6E8292));

    public static final RegistryObject<MobEffect> CONCENTRATE_CORROSION = EFFECTS.register("concentrate_corrosion",
            () -> new com.rave.projectbabylonmaterials.effect.ConcentrateDebuff(0x9BAB43)
                    .addAttributeModifier(Attributes.ARMOR, "c8805024-adc2-42fa-8a35-23d598a78c74", -0.05D,
                            AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> CONCENTRATE_ACID_SPLASH = EFFECTS.register("concentrate_acid_splash",
            () -> new com.rave.projectbabylonmaterials.effect.ConcentrateDebuff(0xC5D744)
                    .addAttributeModifier(Attributes.ARMOR, "a3687ac6-5f13-4694-9ec0-0ca5334b4ece", -0.20D,
                            AttributeModifier.Operation.MULTIPLY_TOTAL)
                    .addAttributeModifier(Attributes.ARMOR_TOUGHNESS, "901bae06-c4cb-4ea6-9be0-398292882899", -0.20D,
                            AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> CONCENTRATE_DEEP_WOUNDS = EFFECTS.register("concentrate_deep_wounds",
            () -> new com.rave.projectbabylonmaterials.effect.ConcentrateDebuff(0xB34C69)
                    .addAttributeModifier(PBAttributes.HEALING_STRENGTH.get(), "24480e56-258b-4664-8e78-a79312da1c42", -0.25D,
                            AttributeModifier.Operation.MULTIPLY_TOTAL));

    private PBMEffects() {
    }

    public static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }
}
