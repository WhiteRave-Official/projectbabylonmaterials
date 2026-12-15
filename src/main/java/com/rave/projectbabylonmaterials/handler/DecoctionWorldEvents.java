package com.rave.projectbabylonmaterials.handler;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.block.custom.DecoctionLightBlock;
import com.rave.projectbabylonmaterials.effect.DecoctionEffect;
import com.rave.projectbabylonmaterials.init.PBMBlocks;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID)
public final class DecoctionWorldEvents {
    private static final double BLOOM_RADIUS_SQUARED = 5.0D * 5.0D;

    private DecoctionWorldEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || player.isSpectator()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (player.tickCount % 4 == 0 && player.hasEffect(PBMEffects.DECOCTION_LIGHT.get())) {
            placeLight(player, level);
        }
        if (player.tickCount % 20 == 0 && player.onGround()) {
            float potency = DecoctionEffect.potency(player, PBMEffects.DECOCTION_BLOOM.get());
            if (potency > 0.0F && player.getRandom().nextFloat() < 0.05F * potency) {
                BlockPos pos = player.blockPosition();
                if (!(level.getBlockState(pos).getBlock() instanceof BonemealableBlock)) {
                    pos = pos.below();
                }
                if (level.getBlockState(pos).getBlock() instanceof BonemealableBlock
                        && BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, pos)) {
                    level.levelEvent(1505, pos, 0);
                }
            }
        }
    }

    public static BlockPos lightPosition(ServerPlayer player) {
        return BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
    }

    private static void placeLight(ServerPlayer player, ServerLevel level) {
        BlockPos pos = lightPosition(player);
        if (level.isOutsideBuildHeight(pos) || !level.hasChunkAt(pos)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.AIR) && !state.is(Blocks.CAVE_AIR)) {
            return;
        }
        Block light = PBMBlocks.DECOCTION_LIGHT.get();
        BlockState glowing = light.defaultBlockState().setValue(DecoctionLightBlock.CAVE_AIR, state.is(Blocks.CAVE_AIR));
        if (level.setBlock(pos, glowing, Block.UPDATE_CLIENTS)) {
            level.scheduleTick(pos, light, DecoctionLightBlock.CHECK_INTERVAL);
        }
    }

    public static void tickBloom(BlockState original, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(original.getBlock() instanceof BonemealableBlock) && !(original.getBlock() instanceof IPlantable)) {
            return;
        }
        float potency = 0.0F;
        for (var player : level.players()) {
            if (player.isAlive() && !player.isSpectator()
                    && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= BLOOM_RADIUS_SQUARED) {
                potency = Math.max(potency, DecoctionEffect.potency(player, PBMEffects.DECOCTION_BLOOM.get()));
                if (potency >= 1.0F) {
                    break;
                }
            }
        }
        if (potency > 0.0F && random.nextFloat() < 0.25F * potency) {
            BlockState current = level.getBlockState(pos);
            if (current.is(original.getBlock()) && current.isRandomlyTicking()) {
                current.randomTick(level, pos, random);
            }
        }
    }
}
