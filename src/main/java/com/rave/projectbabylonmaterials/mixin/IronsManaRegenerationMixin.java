package com.rave.projectbabylonmaterials.mixin;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.capabilities.magic.MagicManager", remap = false)
public abstract class IronsManaRegenerationMixin {
    @ModifyVariable(method = "regenPlayerMana", at = @At("STORE"), ordinal = 2, remap = false)
    private float projectBabylonMaterials$manaIncrement(float original, ServerPlayer player, MagicData magicData) {
        return (float)player.getAttributeValue(AttributeRegistry.MANA_REGEN.get()) * ServerConfigs.MANA_REGEN_MULTIPLIER.get().floatValue();
    }
}
