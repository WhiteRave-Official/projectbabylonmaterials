package com.rave.projectbabylonmaterials.client.gui.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.menu.CobaltFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CobaltFurnaceScreen extends AbstractContainerScreen<CobaltFurnaceMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            ProjectBabylonMaterials.MODID, "textures/gui/container/cobalt_furnace_hud.png");
    private static final ResourceLocation FUEL_BAR = ResourceLocation.fromNamespaceAndPath(
            ProjectBabylonMaterials.MODID, "textures/gui/container/cobalt_furnace_fuel_bar.png");
    private static final ResourceLocation PROGRESS_BAR = ResourceLocation.fromNamespaceAndPath(
            ProjectBabylonMaterials.MODID, "textures/gui/container/cobalt_furnace_progress_bar.png");
    public static final int PROGRESS_X = 57;
    public static final int PROGRESS_Y = 48;
    public static final int PROGRESS_WIDTH = 9;
    public static final int PROGRESS_HEIGHT = 8;
    public static final int LANE_SPACING = 73;
    private static final int LEFT_FUEL_X = 57;
    private static final int RIGHT_FUEL_X = 113;
    private static final int FUEL_Y = 92;
    private static final int FUEL_WIDTH = 26;
    private static final int FUEL_HEIGHT = 3;
    private static final int GOLD = 0xFFFFBC54;

    public CobaltFurnaceScreen(CobaltFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 196;
        imageHeight = 192;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);

        for (int lane = 0; lane < 2; lane++) {
            int x = leftPos + PROGRESS_X + lane * LANE_SPACING;
            int progress = menu.progressBar(lane, PROGRESS_HEIGHT);
            if (progress > 0) {
                graphics.blit(PROGRESS_BAR, x, topPos + PROGRESS_Y, 0, 0,
                        PROGRESS_WIDTH, progress, PROGRESS_WIDTH, PROGRESS_HEIGHT);
            }
        }
        int fuel = menu.burnBar(FUEL_WIDTH);
        if (fuel > 0) {
            int offset = FUEL_WIDTH - fuel;
            graphics.blit(FUEL_BAR, leftPos + LEFT_FUEL_X + offset, topPos + FUEL_Y, offset, 0,
                    fuel, FUEL_HEIGHT, FUEL_WIDTH, FUEL_HEIGHT);
            graphics.blit(FUEL_BAR, leftPos + RIGHT_FUEL_X, topPos + FUEL_Y, 0, 0,
                    fuel, FUEL_HEIGHT, FUEL_WIDTH, FUEL_HEIGHT);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 13, GOLD, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
