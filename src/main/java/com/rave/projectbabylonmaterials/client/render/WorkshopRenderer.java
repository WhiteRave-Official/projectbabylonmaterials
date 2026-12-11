package com.rave.projectbabylonmaterials.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rave.projectbabylonmaterials.block.entity.CharovarBlockEntity;
import com.rave.projectbabylonmaterials.block.entity.WorkshopBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public final class WorkshopRenderer implements BlockEntityRenderer<WorkshopBlockEntity> {
    private static final ResourceLocation WATER_TEXTURE = ResourceLocation.withDefaultNamespace("block/water_still");
    private static final float SURFACE_MIN = 3.56F / 16F;
    private static final float SURFACE_MAX = 1F - SURFACE_MIN;

    private final GeoBlockRenderer<WorkshopBlockEntity> modelRenderer = new GeoBlockRenderer<>(new WorkshopModel());

    @Override
    public void render(WorkshopBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        modelRenderer.render(blockEntity, partialTick, poseStack, buffers, packedLight, packedOverlay);
        if (!(blockEntity instanceof CharovarBlockEntity charovar) || charovar.getWater() == 0) {
            return;
        }
        Level level = charovar.getLevel();
        if (level == null) {
            return;
        }

        int color = charovar.getLiquidColor();
        if (color == CharovarBlockEntity.UNTINTED_WATER) {
            color = BiomeColors.getAverageWaterColor(level, charovar.getBlockPos());
        }
        TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager()
                .getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(WATER_TEXTURE);
        VertexConsumer vertices = buffers.getBuffer(Sheets.translucentCullBlockSheet());
        PoseStack.Pose pose = poseStack.last();
        float y = charovar.getLiquidSurfaceHeight();

        vertex(vertices, pose, SURFACE_MIN, y, SURFACE_MIN, sprite.getU0(), sprite.getV0(), color, packedLight);
        vertex(vertices, pose, SURFACE_MIN, y, SURFACE_MAX, sprite.getU0(), sprite.getV1(), color, packedLight);
        vertex(vertices, pose, SURFACE_MAX, y, SURFACE_MAX, sprite.getU1(), sprite.getV1(), color, packedLight);
        vertex(vertices, pose, SURFACE_MAX, y, SURFACE_MIN, sprite.getU1(), sprite.getV0(), color, packedLight);
    }

    private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, float x, float y, float z,
                               float u, float v, int color, int light) {
        vertices.vertex(pose.pose(), x, y, z)
                .color((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(pose.normal(), 0, 1, 0)
                .endVertex();
    }
}
