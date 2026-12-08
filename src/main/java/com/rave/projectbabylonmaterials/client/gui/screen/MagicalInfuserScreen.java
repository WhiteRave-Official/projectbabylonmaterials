package com.rave.projectbabylonmaterials.client.gui.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.client.gui.help.ContainerHelpButtonRenderer;
import com.rave.projectbabylonmaterials.client.gui.help.ContainerSlotHelpEntry;
import com.rave.projectbabylonmaterials.init.PBMItems;
import com.rave.projectbabylonmaterials.menu.MagicalInfuserMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;

public class MagicalInfuserScreen extends AbstractContainerScreen<MagicalInfuserMenu> {
    private static final ResourceLocation DUST_SLOT_ICON = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "textures/gui/container/slots/dust_slot_icon.png");
    private static final ResourceLocation INGOT_SLOT_ICON = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "textures/gui/container/slots/ingot_slot_icon.png");
    private static final int GOLD = 0xFFFFBD51;
    private static final int FRAME = 0xFF464D55;
    private static final int TEXT = 0xFFF0EAE0;
    private static final int MUTED = 0xFFADB3BB;
    private static final int SLOT_ICON_SIZE = 16;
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
        imageWidth = 280;
        imageHeight = 206;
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
        graphics.drawString(font, playerInventoryTitle, 59, 113, GOLD, false);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int x = this.leftPos;
        int y = this.topPos;
        panel(guiGraphics, x, y, imageWidth, imageHeight, 0xFF121416);
        guiGraphics.fill(x + 7, y + 12, x + 19, y + 13, GOLD);
        panel(guiGraphics, x + 7, y + 22, 266, 88, 0xFF191C20);
        guiGraphics.fill(x + 137, y + 22, x + 138, y + 110, FRAME);
        guiGraphics.fill(x + 15, y + 63, x + 130, y + 64, FRAME);
        for (Slot slot : menu.slots) {
            panel(guiGraphics, x + slot.x - 1, y + slot.y - 1, 18, 18, 0xFF101215);
        }
        renderSlotPlaceholder(guiGraphics, 0, DUST_SLOT_ICON);
        renderSlotPlaceholder(guiGraphics, 1, INGOT_SLOT_ICON);
        renderSlotPlaceholder(guiGraphics, 2, DUST_SLOT_ICON);
        caption(guiGraphics, 0, "fuel");
        caption(guiGraphics, 1, "base");
        caption(guiGraphics, 2, "catalyst");
        caption(guiGraphics, 3, "result");
        renderProcess(guiGraphics, mouseX, mouseY);

        ContainerHelpButtonRenderer.render(guiGraphics, getHelpButtonX(), getHelpButtonY(), helpModeEnabled,
                ContainerHelpButtonRenderer.isHovered(mouseX, mouseY, getHelpButtonX(), getHelpButtonY()));
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (!renderHelpTooltip(guiGraphics, mouseX, mouseY)) {
            if (!previewResult.isEmpty() && isHovering(144, 39, 16, 16, mouseX, mouseY)) {
                guiGraphics.renderTooltip(font, previewResult, mouseX, mouseY);
                return;
            }
            this.renderTooltip(guiGraphics, mouseX, mouseY);
        }
    }

    private void renderProcess(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = leftPos + 144;
        int y = topPos;
        graphics.drawString(font, label("preview"), x, y + 27, GOLD, false);
        int fuel = menu.getFuelOperations();
        if (previewResult.isEmpty()) {
            drawStatus(graphics, label("waiting_ingredients"), x, y + 43, MUTED);
        } else {
            panel(graphics, x - 1, y + 38, 18, 18, isHovering(144, 39, 16, 16, mouseX, mouseY) ? 0xFF252A30 : 0xFF191C20);
            graphics.renderItem(previewResult, x, y + 39);
            graphics.renderItemDecorations(font, previewResult, x, y + 39);
            drawStatus(graphics, previewResult.getHoverName(), x + 21, y + 43, TEXT);
        }
        int progress = Mth.clamp(menu.getScaledProgress(100), 0, 100);
        graphics.drawString(font, label("progress", progress), x, y + 61, TEXT, false);
        panel(graphics, x, y + 73, 122, 7, 0xFF101215);
        int filled = Mth.clamp(menu.getScaledProgress(120), 0, 120);
        if (filled > 0) graphics.fill(x + 1, y + 74, x + 1 + filled, y + 79, GOLD);
        var storedFuel = label("fuel_operations", fuel);
        drawStatus(graphics, storedFuel, x, y + 90, MUTED);
        if (!previewResult.isEmpty() && fuel <= 0 && !menu.getSlot(0).hasItem()) {
            drawStatus(graphics, label("add_fuel"), x, y + 100, MUTED);
        }
    }

    private void drawStatus(GuiGraphics graphics, Component text, int x, int y, int color) {
        int width = leftPos + 266 - x;
        int textWidth = font.width(text);
        if (textWidth <= width) {
            graphics.drawString(font, text, x, y, color, false);
            return;
        }
        float scale = Math.max(0.75F, (float) width / textWidth);
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1);
        var line = Language.getInstance().getVisualOrder(font.substrByWidth(text, (int) (width / scale)));
        graphics.drawString(font, line, 0, 0, color, false);
        graphics.pose().popPose();
    }

    private void caption(GuiGraphics graphics, int index, String key) {
        Slot slot = menu.getSlot(index);
        Component text = label(key);
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos + slot.x + 8 - font.width(text) * 0.375F, topPos + slot.y + 19, 0);
        graphics.pose().scale(0.75F, 0.75F, 1);
        graphics.drawString(font, text, 0, 0, TEXT, false);
        graphics.pose().popPose();
    }

    private static Component label(String key, Object... args) {
        return Component.translatable("gui.project_babylon_materials.magical_infuser." + key, args);
    }

    private static void panel(GuiGraphics graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, color);
        graphics.renderOutline(x, y, width, height, FRAME);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && ContainerHelpButtonRenderer.isHovered((int) mouseX, (int) mouseY, getHelpButtonX(), getHelpButtonY())) {
            this.helpModeEnabled = !this.helpModeEnabled;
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
        return this.leftPos + this.imageWidth - 20;
    }

    private int getHelpButtonY() {
        return this.topPos + 5;
    }

    private void renderSlotPlaceholder(GuiGraphics guiGraphics, int slotIndex, ResourceLocation iconTexture) {
        Slot slot = this.menu.slots.get(slotIndex);
        if (slot.hasItem()) {
            return;
        }

        guiGraphics.blit(iconTexture, this.leftPos + slot.x, this.topPos + slot.y, 0, 0, SLOT_ICON_SIZE, SLOT_ICON_SIZE, SLOT_ICON_SIZE, SLOT_ICON_SIZE);
    }
}
