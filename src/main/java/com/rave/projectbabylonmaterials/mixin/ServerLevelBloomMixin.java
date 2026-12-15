package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.handler.DecoctionWorldEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerLevel.class)
public abstract class ServerLevelBloomMixin {
    @Redirect(method = "tickChunk", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private void pbm$tickBloom(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        state.randomTick(level, pos, random);
        DecoctionWorldEvents.tickBloom(state, level, pos, random);
    }
}
