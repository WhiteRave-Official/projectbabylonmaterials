package com.rave.projectbabylonmaterials.client.gui.screen;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class AlchemyMixerTabButton extends Button {
    private static final ResourceLocation TABS = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID,
            "textures/gui/container/alchemy_mixer_tabs.png");
    private static final int WIDTH = 28;
    private static final int HEIGHT = 26;

    AlchemyMixerTabButton(int left, int top, AbstractContainerMenu menu, boolean mixing, boolean selected) {
        super(left - WIDTH, top + (mixing ? 45 : 16), WIDTH, HEIGHT,
                Component.translatable(mixing ? "container.project_babylon_materials.alchemy_mixing"
                        : "gui.project_babylon_materials.alchemy_mixer.infusing"),
                button -> {
                    var gameMode = Minecraft.getInstance().gameMode;
                    if (gameMode != null && menu.getCarried().isEmpty()) {
                        gameMode.handleInventoryButtonClick(menu.containerId, mixing ? 1 : 0);
                    }
                }, DEFAULT_NARRATION);
        this.active = !selected;
        setTooltip(Tooltip.create(getMessage()));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(TABS, getX(), getY(), active ? 0 : 32, 0, WIDTH, HEIGHT, 64, 26);
    }
}
