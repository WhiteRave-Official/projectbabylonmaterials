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
            ProjectBabylonMaterials.MODID, "textures/gui/container/cobalt_furnace_ui.png");
    private static final ResourceLocation FUEL_BAR = ResourceLocation.fromNamespaceAndPath(
            ProjectBabylonMaterials.MODID, "textures/gui/container/cobalt_furnace_fuel_bar.png");
    private static final ResourceLocation PROGRESS_BAR = ResourceLocation.fromNamespaceAndPath(
            ProjectBabylonMaterials.MODID, "textures/gui/container/cobalt_furnace_progress_bar.png");
    private static final int BAR_X = 53;
    private static final int BAR_WIDTH = 107;
    private static final int BAR_HEIGHT = 5;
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
        RenderSystem.setShaderColor(1, 1, 1, 1);
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);

        for (int lane = 0; lane < 2; lane++) {
            int row = topPos + 39 + lane * 27;
            int progress = menu.progressBar(lane, BAR_WIDTH);
            if (progress > 0) {
                graphics.blit(PROGRESS_BAR, leftPos + BAR_X, row, 0, 0, progress, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT);
            }
            graphics.drawString(font, ">", leftPos + 165, row - 1, COBALT, false);
        }
        int fuel = menu.burnBar(BAR_WIDTH);
        if (fuel > 0) {
            graphics.blit(FUEL_BAR, leftPos + BAR_X, topPos + 93, 0, 0, fuel, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 23, 8, GOLD, false);
        graphics.drawString(font, playerInventoryTitle, 28, 112, MUTED, false);
        graphics.drawString(font, Component.translatable("gui.project_babylon_materials.cobalt_furnace.fuel"), 165, 92, MUTED, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
