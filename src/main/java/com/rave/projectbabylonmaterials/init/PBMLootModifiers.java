package com.rave.projectbabylonmaterials.init;

import com.mojang.serialization.Codec;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.loot.FateOreLootModifier;
import com.rave.projectbabylonmaterials.loot.PhilosopherStoneLootModifier;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class PBMLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ProjectBabylonMaterials.MODID);

    public static final RegistryObject<Codec<FateOreLootModifier>> FATE_ORES =
            MODIFIERS.register("fate_ores", () -> FateOreLootModifier.CODEC);
    public static final RegistryObject<Codec<PhilosopherStoneLootModifier>> PHILOSOPHER_STONE =
            MODIFIERS.register("philosopher_stone", () -> PhilosopherStoneLootModifier.CODEC);

    private PBMLootModifiers() {
    }
}
