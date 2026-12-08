package com.rave.projectbabylonmaterials.client.gui.screen;

import com.rave.projectbabylonmaterials.menu.CobaltFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class CobaltFurnaceScreen extends AbstractContainerScreen<CobaltFurnaceMenu> {
    private static final int BACKGROUND = 0xFF131619;
    private static final int PANEL = 0xFF191D22;
    private static final int BORDER = 0xFF464D55;
    private static final int GOLD = 0xFFFFBC54;
    private static final int MUTED = 0xFFBAC0CA;
    private static final int COBALT = 0xFF659BD4;

    public CobaltFurnaceScreen(CobaltFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 218;
        imageHeight = 207;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, BACKGROUND);
        graphics.renderOutline(x, y, imageWidth, imageHeight, BORDER);
        graphics.fill(x + 10, y + 11, x + 19, y + 12, GOLD);
        graphics.fill(x + 10, y + 22, x + 208, y + 109, PANEL);
        graphics.renderOutline(x + 10, y + 22, 198, 87, BORDER);

        for (var slot : menu.slots) {
            graphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, BACKGROUND);
            graphics.renderOutline(x + slot.x - 1, y + slot.y - 1, 18, 18, BORDER);
        }

        for (int lane = 0; lane < 2; lane++) {
            int row = y + 38 + lane * 27;
            bar(graphics, x + 52, row, 109, menu.progressBar(lane, 107), COBALT);
            graphics.drawString(font, ">", x + 163, row, COBALT, false);
        }
        bar(graphics, x + 52, y + 92, 109, menu.burnBar(107), GOLD);
    }

    private static void bar(GuiGraphics graphics, int x, int y, int width, int fill, int color) {
        graphics.fill(x, y, x + width, y + 7, BACKGROUND);
        graphics.renderOutline(x, y, width, 7, BORDER);
        if (fill > 0) graphics.fill(x + 1, y + 1, x + 1 + fill, y + 6, color);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 23, 8, GOLD, false);
        graphics.drawString(font, playerInventoryTitle, 28, 112, MUTED, false);
        graphics.drawString(font, Component.translatable("gui.project_babylon_materials.cobalt_furnace.fuel"), 168, 92, MUTED, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
