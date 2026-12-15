package com.rave.projectbabylonmaterials.client.gui.screen;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.block.entity.PlantIncubatorBlockEntity;
import com.rave.projectbabylonmaterials.menu.PlantIncubatorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class PlantIncubatorScreen extends AbstractContainerScreen<PlantIncubatorMenu> {
    private static final ResourceLocation BACKGROUND = texture("plant_incubator_ui.png");
    private static final ResourceLocation WATER = texture("plant_incubator_water_bar.png");
    private static final ResourceLocation PROGRESS = texture("plant_incubator_progress_bar.png");
    private static final ResourceLocation LIGHT = texture("plant_incubator_light.png");
    private static final String LABEL = "container.project_babylon_materials.plant_incubator.";
    private static final int WATER_HEIGHT = 42;
    private static final int PROGRESS_WIDTH = 44;
    private static final int GOLD = 0xFFFFBD51;

    public PlantIncubatorScreen(PlantIncubatorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 192;
        imageHeight = 192;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
        int remaining = Math.min(menu.water(), menu.waterCapacity()) * WATER_HEIGHT / menu.waterCapacity();
        if (remaining > 0) {
            int empty = WATER_HEIGHT - remaining;
            graphics.blit(WATER, leftPos + 15, topPos + 36 + empty, 0, empty, 6, remaining, 6, WATER_HEIGHT);
        }
        int grown = menu.progress() * PROGRESS_WIDTH / PlantIncubatorBlockEntity.PROGRESS_SCALE;
        if (grown > 0) graphics.blit(PROGRESS, leftPos + 68, topPos + 81, 0, 0, grown, 5, PROGRESS_WIDTH, 5);
        if (menu.light() >= PlantIncubatorBlockEntity.REQUIRED_LIGHT) {
            graphics.blit(LIGHT, leftPos + 55, topPos + 79, 0, 0, 9, 9, 9, 9);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 11, 11, GOLD, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(14, 35, 8, 44, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable(LABEL + "water", menu.water(), menu.waterCapacity()), mouseX, mouseY);
        } else if (isHovering(55, 79, 9, 9, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable(LABEL + "light", menu.light(), PlantIncubatorBlockEntity.REQUIRED_LIGHT), mouseX, mouseY);
        }
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "textures/gui/container/" + name);
    }
}
