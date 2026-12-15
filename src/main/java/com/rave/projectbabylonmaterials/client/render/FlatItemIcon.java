package com.rave.projectbabylonmaterials.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.joml.Matrix4f;

final class FlatItemIcon {
    private FlatItemIcon() {
    }

    static void render(MultiBufferSource buffers, Matrix4f matrix, TextureAtlasSprite sprite, int tint, float x, float y, int size) {
        VertexConsumer vertices = buffers.getBuffer(RenderType.text(sprite.atlasLocation()));
        vertex(vertices, matrix, x, y, sprite.getU0(), sprite.getV0(), tint);
        vertex(vertices, matrix, x, y + size, sprite.getU0(), sprite.getV1(), tint);
        vertex(vertices, matrix, x + size, y + size, sprite.getU1(), sprite.getV1(), tint);
        vertex(vertices, matrix, x + size, y, sprite.getU1(), sprite.getV0(), tint);
    }

    private static void vertex(VertexConsumer vertices, Matrix4f matrix, float x, float y, float u, float v, int tint) {
        vertices.vertex(matrix, x, y, 0.0F)
                .color(tint >> 16 & 255, tint >> 8 & 255, tint & 255, 255)
                .uv(u, v)
                .uv2(LightTexture.FULL_BRIGHT)
                .endVertex();
    }
}
