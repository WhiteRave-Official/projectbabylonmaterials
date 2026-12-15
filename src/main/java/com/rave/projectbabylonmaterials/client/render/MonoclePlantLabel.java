package com.rave.projectbabylonmaterials.client.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.item.custom.AlchemistsMonocleItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID, value = Dist.CLIENT)
public final class MonoclePlantLabel {
    private static final TagKey<Block> IDENTIFIABLE_PLANTS = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "monocle_identifiable_plants"));
    private static final int ICON_SIZE = 11;
    private static final int GAP = 3;
    private static final MultiBufferSource.BufferSource BUFFERS = MultiBufferSource.immediate(new BufferBuilder(256));
    private static PlantTarget target;

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        var client = Minecraft.getInstance();
        var level = client.level;
        var player = client.player;
        if (level == null || player == null || client.options.hideGui
                || !(client.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
                || !AlchemistsMonocleItem.isEquipped(player)) {
            target = null;
            return;
        }

        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!isPlant(state)) {
            target = null;
            return;
        }
        if (target == null || target.level() != level || target.state() != state || !target.pos().equals(pos)) {
            var icon = state.getCloneItemStack(hit, level, pos, player);
            var model = icon.isEmpty() ? client.getBlockRenderer().getBlockModel(state)
                    : client.getItemRenderer().getModel(icon, level, null, 0);
            int tint = icon.isEmpty() ? client.getBlockColors().getColor(state, level, pos, 0)
                    : client.getItemColors().getColor(icon, 0);
            Block block = state.getBlock();
            Component label = !icon.isEmpty() && !Language.getInstance().has(block.getDescriptionId())
                    ? icon.getHoverName() : block.getName();
            target = new PlantTarget(level, pos, state, label, model.getParticleIcon(), tint);
        }

        BlockPos top = pos;
        BlockState topState = state;
        if (state.getBlock() instanceof DoublePlantBlock && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER) {
            BlockPos above = pos.above();
            BlockState upper = level.getBlockState(above);
            if (upper.is(state.getBlock()) && upper.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER) {
                top = above;
                topState = upper;
            }
        }
        var shape = topState.getShape(level, top);
        double surface = shape.isEmpty() ? 1.0D : shape.max(Direction.Axis.Y);
        var camera = event.getCamera();
        var pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(top.getX() + 0.5D - camera.getPosition().x,
                top.getY() + surface + 0.30D - camera.getPosition().y, top.getZ() + 0.5D - camera.getPosition().z);
        pose.mulPose(camera.rotation());
        pose.scale(-0.02F, -0.02F, 0.02F);
        var matrix = pose.last().pose();
        var font = client.font;
        float x = -(font.width(target.label()) + ICON_SIZE + GAP) * 0.5F;
        FlatItemIcon.render(BUFFERS, matrix, target.icon(), target.tint(), x, -ICON_SIZE * 0.5F, ICON_SIZE);
        font.drawInBatch(target.label(), x + ICON_SIZE + GAP, -font.lineHeight * 0.5F, 0xFFF4EFE4, false,
                matrix, BUFFERS, Font.DisplayMode.NORMAL, 0xB0131417, LightTexture.FULL_BRIGHT);
        BUFFERS.endBatch();
        pose.popPose();
    }

    private MonoclePlantLabel() {
    }

    private static boolean isPlant(BlockState state) {
        Block block = state.getBlock();
        return state.is(IDENTIFIABLE_PLANTS) || block instanceof BushBlock || block instanceof GrowingPlantBlock;
    }

    private record PlantTarget(ClientLevel level, BlockPos pos, BlockState state, Component label, TextureAtlasSprite icon, int tint) {
    }
}
