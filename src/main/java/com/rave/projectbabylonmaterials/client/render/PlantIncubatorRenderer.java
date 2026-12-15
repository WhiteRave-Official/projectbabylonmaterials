package com.rave.projectbabylonmaterials.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rave.projectbabylonmaterials.block.entity.PlantIncubatorBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public final class PlantIncubatorRenderer implements BlockEntityRenderer<PlantIncubatorBlockEntity> {
    private static final float CENTER_X = 8.04916F / 16F;
    private static final float CENTER_Z = 8.73666F / 16F;
    private static final float SOIL_TOP = 16.8F / 16F;
    private static final float PLANT_SCALE = 0.44F;

    private final BlockRenderDispatcher blocks;
    private final ItemRenderer items;

    public PlantIncubatorRenderer(BlockEntityRendererProvider.Context context) {
        blocks = context.getBlockRenderDispatcher();
        items = context.getItemRenderer();
    }

    @Override
    public void render(PlantIncubatorBlockEntity incubator, float partialTick, PoseStack poses,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        var level = incubator.getLevel();
        if (level == null) return;
        var state = incubator.getDisplayPlant();
        var stack = incubator.getDisplayItem();
        if (state.isAir() && stack.isEmpty()) return;

        int light = LevelRenderer.getLightColor(level, incubator.getBlockPos().above());
        poses.pushPose();
        poses.translate(CENTER_X, SOIL_TOP, CENTER_Z);
        if (!state.isAir()) {
            renderPlant(state, poses, buffers, light, packedOverlay);
        } else {
            BakedModel model = items.getModel(stack, level, null, 0);
            poses.translate(0, 0.23F, 0);
            poses.scale(PLANT_SCALE, PLANT_SCALE, PLANT_SCALE);
            items.render(stack, ItemDisplayContext.FIXED, false, poses, buffers, light, packedOverlay, model);
        }
        poses.popPose();
    }

    private void renderPlant(BlockState state, PoseStack poses, MultiBufferSource buffers, int light, int overlay) {
        boolean tall = state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF);
        float scale = tall ? PLANT_SCALE / 2F : PLANT_SCALE;
        poses.scale(PLANT_SCALE, scale, PLANT_SCALE);
        poses.translate(-0.5F, 0, -0.5F);
        if (tall) {
            blocks.renderSingleBlock(state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER), poses, buffers, light, overlay);
            poses.translate(0, 1, 0);
            state = state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
        }
        blocks.renderSingleBlock(state, poses, buffers, light, overlay);
    }
}
