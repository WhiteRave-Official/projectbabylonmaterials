package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithLootingCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LootItemRandomChanceWithLootingCondition.class)
public abstract class LootingChanceFateMixin {
    @Redirect(method = "test(Lnet/minecraft/world/level/storage/loot/LootContext;)Z", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/RandomSource;nextFloat()F"))
    private float pbm$boostRareLoot(RandomSource random, LootContext context) {
        float roll = random.nextFloat();
        if (context.getParamOrNull(LootContextParams.KILLER_ENTITY) instanceof ServerPlayer player
                && player.hasEffect(PBMEffects.ELIXIR_FATE.get())) {
            return roll / 1.5F;
        }
        return roll;
    }
}
