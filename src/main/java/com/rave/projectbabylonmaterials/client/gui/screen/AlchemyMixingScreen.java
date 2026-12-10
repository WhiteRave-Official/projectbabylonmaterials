package com.rave.projectbabylonmaterials.client.gui.screen;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.menu.AlchemyMixingMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class AlchemyMixingScreen extends AbstractContainerScreen<AlchemyMixingMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID,
            "textures/gui/container/alchemy_mixer_ui.png");
    private static final int GOLD = 0xFFFFBD51;

    public AlchemyMixingScreen(AlchemyMixingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 280;
        imageHeight = 206;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new AlchemyMixerTabButton(leftPos, topPos, menu, false, false));
        addRenderableWidget(new AlchemyMixerTabButton(leftPos, topPos, menu, true, true));
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 23, 12, GOLD, false);
        graphics.drawString(font, playerInventoryTitle, 59, 113, GOLD, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        if (mouseX >= left - 28 && mouseX < left && mouseY >= top + 16 && mouseY < top + 71) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }
}
