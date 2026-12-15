package com.rave.projectbabylonmaterials.client.gui.screen;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.alchemy.AlchemyTransmutation.Mode;
import com.rave.projectbabylonmaterials.alchemy.AlchemyTransmutation.Operation;
import com.rave.projectbabylonmaterials.block.entity.AlchemyMixingInventory;
import com.rave.projectbabylonmaterials.item.custom.PhilosopherStoneItem;
import com.rave.projectbabylonmaterials.menu.AlchemyMixingMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class AlchemyMixingScreen extends AbstractContainerScreen<AlchemyMixingMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID,
            "textures/gui/container/alchemy_mixer_hud.png");
    private static final ResourceLocation PROGRESS = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID,
            "textures/gui/container/alchemy_mixer_progress_bar.png");
    private static final int PROGRESS_WIDTH = 36;
    private static final int PROGRESS_HEIGHT = 4;
    private static final int GOLD = 0xFFFFBD51;
    private static final String TRANSMUTE = "gui.project_babylon_materials.alchemy_mixing.transmute.";
    private Button duplicate;
    private Button convert;
    private ItemStack previewedInput = ItemStack.EMPTY;
    private Operation duplication;
    private Operation conversion;
    private int previewRefresh;

    public AlchemyMixingScreen(AlchemyMixingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 204;
        imageHeight = 201;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new AlchemyMixerTabButton(leftPos, topPos, menu, false, false));
        addRenderableWidget(new AlchemyMixerTabButton(leftPos, topPos, menu, true, true));
        duplicate = addRenderableWidget(action("duplicate", 66, AlchemyMixingMenu.DUPLICATE_BUTTON));
        convert = addRenderableWidget(action("convert", 130, AlchemyMixingMenu.CONVERT_BUTTON));
        updateActions();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateActions();
    }

    private Button action(String name, int x, int id) {
        return Button.builder(Component.translatable(TRANSMUTE + name), button -> {
            if (minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
            }
        }).bounds(leftPos + x, topPos + 86, 62, 15).build();
    }

    private void updateActions() {
        boolean visible = menu.hasPhilosopherStone();
        duplicate.visible = visible;
        convert.visible = visible;
        if (!visible) {
            previewRefresh = 0;
            return;
        }
        ItemStack input = menu.getSlot(AlchemyMixingInventory.SECOND).getItem();
        if (previewRefresh <= 0 || !ItemStack.matches(input, previewedInput)) {
            previewRefresh = 20;
            previewedInput = input.copy();
            duplication = menu.preview(Mode.DUPLICATE).orElse(null);
            conversion = menu.preview(Mode.CONVERT).orElse(null);
            updateTooltip(duplicate, duplication, "duplicate_hint");
            updateTooltip(convert, conversion, "convert_hint");
        }
        previewRefresh--;
        duplicate.active = duplication != null && menu.canTransmute(duplication);
        convert.active = conversion != null && menu.canTransmute(conversion);
    }

    private void updateTooltip(Button button, Operation operation, String hint) {
        Component text = operation == null ? Component.translatable(TRANSMUTE + hint)
                : Component.translatable(TRANSMUTE + "preview", operation.inputCount(), operation.result().getCount(),
                        operation.result().getHoverName(), operation.dustCost(), operation.chargeCost());
        button.setTooltip(Tooltip.create(text));
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
        int filled = menu.getProgressPixels(PROGRESS_WIDTH);
        if (filled > 0 && !menu.hasPhilosopherStone()) {
            graphics.blit(PROGRESS, leftPos + 113, topPos + 71, 0, 0, filled, PROGRESS_HEIGHT, PROGRESS_WIDTH, PROGRESS_HEIGHT);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 23, 12, GOLD, false);
        graphics.drawString(font, playerInventoryTitle, 21, 110, GOLD, false);
        if (menu.hasPhilosopherStone()) {
            graphics.drawCenteredString(font, Component.translatable(TRANSMUTE + "charges",
                    menu.stoneCharges(), PhilosopherStoneItem.MAX_CHARGES), 156, 39, GOLD);
        }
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
