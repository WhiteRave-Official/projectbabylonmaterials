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
    private static final ResourceLocation INFUSING_ICON = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID,
            "textures/gui/container/infusing_icon.png");
    private static final ResourceLocation MIXING_ICON = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID,
            "textures/gui/container/mixing_icon.png");
    private static final int WIDTH = 28;
    private static final int HEIGHT = 26;
    private static final int ICON_SIZE = 16;
    private static final int ICON_INSET = 2;
    private static final int INACTIVE_ICON_INSET = 2;
    private static final float INACTIVE_ICON_BRIGHTNESS = 0.65F;
    private final ResourceLocation icon;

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
        this.icon = mixing ? MIXING_ICON : INFUSING_ICON;
        this.active = !selected;
        setTooltip(Tooltip.create(getMessage()));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(TABS, getX(), getY(), active ? 0 : 32, 0, WIDTH, HEIGHT, 64, 26);
        int iconX = getX() + (WIDTH - ICON_SIZE) / 2 + ICON_INSET;
        if (active) {
            iconX += INACTIVE_ICON_INSET;
            graphics.setColor(INACTIVE_ICON_BRIGHTNESS, INACTIVE_ICON_BRIGHTNESS, INACTIVE_ICON_BRIGHTNESS, 1.0F);
        }
        graphics.blit(icon, iconX, getY() + (HEIGHT - ICON_SIZE) / 2,
                0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
        if (active) graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
