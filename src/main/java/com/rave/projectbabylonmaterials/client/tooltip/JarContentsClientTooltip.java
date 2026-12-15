package com.rave.projectbabylonmaterials.client.tooltip;

import com.rave.projectbabylonmaterials.tooltip.JarContentsTooltipData;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;

public final class JarContentsClientTooltip implements ClientTooltipComponent {
    private static final int ICON_SIZE = 16;
    private static final int ICON_TEXT_GAP = 3;
    private final JarContentsTooltipData data;

    public JarContentsClientTooltip(JarContentsTooltipData data) {
        this.data = data;
    }

    @Override
    public int getHeight() {
        return ICON_SIZE;
    }

    @Override
    public int getWidth(Font font) {
        return ICON_SIZE + ICON_TEXT_GAP + font.width(data.label());
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffers) {
        font.drawInBatch(data.label().getVisualOrderText(), x + ICON_SIZE + ICON_TEXT_GAP,
                y + (ICON_SIZE - font.lineHeight) / 2, 0xFFFFFF, false, matrix, buffers,
                Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        graphics.renderItem(data.bottle(), x, y);
    }
}
