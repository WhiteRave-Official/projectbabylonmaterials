package com.rave.projectbabylonmaterials.client.gui.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.block.entity.MagicalInfuserBlockEntity;
import com.rave.projectbabylonmaterials.client.gui.help.ContainerHelpButtonRenderer;
import com.rave.projectbabylonmaterials.client.gui.help.ContainerSlotHelpEntry;
import com.rave.projectbabylonmaterials.init.PBMItems;
import com.rave.projectbabylonmaterials.menu.MagicalInfuserMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;

public class MagicalInfuserScreen extends AbstractContainerScreen<MagicalInfuserMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "textures/gui/container/magical_infuser_hud.png");
    private static final ResourceLocation DUST_SLOT_ICON = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "textures/gui/container/slots/dust_slot_icon.png");
    private static final ResourceLocation INGOT_SLOT_ICON = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "textures/gui/container/slots/ingot_slot_icon.png");
    private static final int GOLD = 0xFFFFBD51;
    private static final int SLOT_ICON_SIZE = 16;
    private static final int UPPER_PANEL_WIDTH = 173;
    private static final int UPPER_PANEL_HEIGHT = 100;
    private static final int PROGRESS_X = 138;
    private static final int FUEL_X = 150;
    private static final int METER_Y = 27;
    private static final int METER_WIDTH = 8;
    private static final int METER_HEIGHT = 77;
    private static final int PROGRESS_TEXTURE_X = 179;
    private static final int FUEL_TEXTURE_X = 194;
    private static final int METER_TEXTURE_Y = 3;
    private static final Component ACCEPTS_LABEL = Component.translatable("tooltip.project_babylon_materials.container_help.accepts_label");

    private static final Map<Integer, ContainerSlotHelpEntry> HELP_ENTRIES = Map.of(
            0, new ContainerSlotHelpEntry(
                    0,
                    Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.fuel.title"),
                    ACCEPTS_LABEL,
                    new ItemStack(PBMItems.MAGIC_DUST.get()),
                    List.of(
                            Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.fuel.desc.1"),
                            Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.fuel.desc.2")
                    )
            ),
            1, new ContainerSlotHelpEntry(
                    1,
                    Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.top_input.title"),
                    ACCEPTS_LABEL,
                    new ItemStack(Items.IRON_INGOT),
                    List.of(
                            Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.top_input.desc.1"),
                            Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.top_input.desc.2")
                    )
            ),
            2, new ContainerSlotHelpEntry(
                    2,
                    Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.bottom_input.title"),
                    ACCEPTS_LABEL,
                    new ItemStack(PBMItems.DIAMOND_DUST.get()),
                    List.of(
                            Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.bottom_input.desc.1"),
                            Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.bottom_input.desc.2")
                    )
            ),
            3, new ContainerSlotHelpEntry(
                    3,
                    Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.output.title"),
                    ACCEPTS_LABEL,
                    new ItemStack(PBMItems.DIAMOND_INGOT.get()),
                    List.of(
                            Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.output.desc.1"),
                            Component.translatable("tooltip.project_babylon_materials.container.magical_infuser.slot.output.desc.2")
                    )
            )
    );

    private boolean helpModeEnabled;
    private ItemStack previewResult = ItemStack.EMPTY;

    public MagicalInfuserScreen(MagicalInfuserMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 204;
        imageHeight = 201;
    }

    @Override
    protected void init() {
        super.init();
        if (menu.isAlchemyMixer()) {
            addRenderableWidget(new AlchemyMixerTabButton(leftPos, topPos, menu, false, true));
            addRenderableWidget(new AlchemyMixerTabButton(leftPos, topPos, menu, true, false));
        }
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        if (menu.isAlchemyMixer() && mouseX >= left - 28 && mouseX < left && mouseY >= top + 16 && mouseY < top + 71) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (minecraft != null && minecraft.level != null) {
            previewResult = menu.getCurrentRecipe(minecraft.level).map(recipe -> recipe.getResult()).orElse(ItemStack.EMPTY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 23, 8, GOLD, false);
        graphics.drawString(font, playerInventoryTitle, 21, 110, GOLD, false);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int x = this.leftPos;
        int y = this.topPos;
        guiGraphics.blit(BACKGROUND, x, y, 0, 0, UPPER_PANEL_WIDTH, UPPER_PANEL_HEIGHT, imageWidth, imageHeight);
        guiGraphics.blit(BACKGROUND, x, y + UPPER_PANEL_HEIGHT, 0, UPPER_PANEL_HEIGHT,
                imageWidth, imageHeight - UPPER_PANEL_HEIGHT, imageWidth, imageHeight);
        renderSlotPlaceholder(guiGraphics, 0, DUST_SLOT_ICON);
        renderSlotPlaceholder(guiGraphics, 1, INGOT_SLOT_ICON);
        renderSlotPlaceholder(guiGraphics, 2, DUST_SLOT_ICON);
        renderMeter(guiGraphics, PROGRESS_X, PROGRESS_TEXTURE_X, menu.getScaledProgress(METER_HEIGHT));
        renderMeter(guiGraphics, FUEL_X, FUEL_TEXTURE_X,
                menu.getFuelOperations() * METER_HEIGHT / MagicalInfuserBlockEntity.FUEL_OPERATIONS_PER_DUST);

        ContainerHelpButtonRenderer.render(guiGraphics, getHelpButtonX(), getHelpButtonY(), helpModeEnabled,
                ContainerHelpButtonRenderer.isHovered(mouseX, mouseY, getHelpButtonX(), getHelpButtonY()));
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (renderHelpTooltip(guiGraphics, mouseX, mouseY)) return;
        if (isHovering(PROGRESS_X, METER_Y, METER_WIDTH, METER_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, label("progress", Mth.clamp(menu.getScaledProgress(100), 0, 100)), mouseX, mouseY);
        } else if (isHovering(FUEL_X, METER_Y, METER_WIDTH, METER_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, label("fuel_operations", menu.getFuelOperations()), mouseX, mouseY);
        } else if (!previewResult.isEmpty() && hoveredSlot == menu.getSlot(3) && !hoveredSlot.hasItem()) {
            guiGraphics.renderTooltip(font, previewResult, mouseX, mouseY);
        } else {
            renderTooltip(guiGraphics, mouseX, mouseY);
        }
    }

    private void renderMeter(GuiGraphics graphics, int x, int textureX, int pixels) {
        int filled = Mth.clamp(pixels, 0, METER_HEIGHT);
        if (filled == 0) return;
        int offset = METER_HEIGHT - filled;
        graphics.blit(BACKGROUND, leftPos + x, topPos + METER_Y + offset,
                textureX, METER_TEXTURE_Y + offset, METER_WIDTH, filled, imageWidth, imageHeight);
    }

    private static Component label(String key, Object... args) {
        return Component.translatable("gui.project_babylon_materials.magical_infuser." + key, args);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (ContainerHelpButtonRenderer.isHovered((int) mouseX, (int) mouseY, getHelpButtonX(), getHelpButtonY())) {
            if (button == 0) this.helpModeEnabled = !this.helpModeEnabled;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean renderHelpTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (ContainerHelpButtonRenderer.isHovered(mouseX, mouseY, getHelpButtonX(), getHelpButtonY())) {
            guiGraphics.renderTooltip(this.font, List.of(Component.translatable(helpModeEnabled
                    ? "tooltip.project_babylon_materials.container_help.disable"
                    : "tooltip.project_babylon_materials.container_help.enable")), java.util.Optional.empty(), mouseX, mouseY);
            return true;
        }

        if (!helpModeEnabled) {
            return false;
        }

        for (ContainerSlotHelpEntry entry : HELP_ENTRIES.values()) {
            Slot slot = this.menu.slots.get(entry.slotIndex());
            if (isHovering(slot.x, slot.y, SLOT_ICON_SIZE, SLOT_ICON_SIZE, mouseX, mouseY)) {
                guiGraphics.renderTooltip(this.font, List.of(entry.title()), java.util.Optional.of(entry.createTooltipData()), mouseX, mouseY);
                return true;
            }
        }

        return false;
    }

    private int getHelpButtonX() {
        return this.leftPos + UPPER_PANEL_WIDTH - ContainerHelpButtonRenderer.SIZE;
    }

    private int getHelpButtonY() {
        return Math.max(0, this.topPos - ContainerHelpButtonRenderer.SIZE - 3);
    }

    private void renderSlotPlaceholder(GuiGraphics guiGraphics, int slotIndex, ResourceLocation iconTexture) {
        Slot slot = this.menu.slots.get(slotIndex);
        if (slot.hasItem()) {
            return;
        }

        guiGraphics.blit(iconTexture, this.leftPos + slot.x, this.topPos + slot.y, 0, 0, SLOT_ICON_SIZE, SLOT_ICON_SIZE, SLOT_ICON_SIZE, SLOT_ICON_SIZE);
    }
}
