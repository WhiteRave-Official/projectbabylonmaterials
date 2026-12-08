package com.rave.projectbabylonmaterials.client.jei;

import com.rave.projectbabylonmaterials.init.PBMBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.text.NumberFormat;

final class CobaltFurnaceRecipeCategory implements IRecipeCategory<CobaltFurnaceJeiRecipe> {
    private final IDrawable icon;
    private final IDrawable arrow;
    private final NumberFormat numbers = NumberFormat.getNumberInstance();

    CobaltFurnaceRecipeCategory(IGuiHelper guiHelper) {
        icon = guiHelper.createDrawableItemLike(PBMBlocks.COBALT_FURNACE.get());
        arrow = guiHelper.getRecipeArrow();
        numbers.setMaximumFractionDigits(2);
    }

    @Override
    public RecipeType<CobaltFurnaceJeiRecipe> getRecipeType() {
        return PBMJeiPlugin.COBALT_FURNACE_RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.project_babylon_materials.cobalt_furnace");
    }

    @Override
    public int getWidth() {
        return 132;
    }

    @Override
    public int getHeight() {
        return 39;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public ResourceLocation getRegistryName(CobaltFurnaceJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CobaltFurnaceJeiRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 22, 16).setStandardSlotBackground().addItemStacks(recipe.inputs());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 92, 16).setOutputSlotBackground().addItemStack(recipe.result());
    }

    @Override
    public void draw(CobaltFurnaceJeiRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        arrow.draw(graphics, 55, 17);
        var time = Component.translatable("gui.jei.category.smelting.time.seconds", numbers.format(recipe.ticks() / 20.0));
        graphics.drawString(font, time, 2, 1, 0xFF606060, false);
        if (recipe.experience() > 0) {
            var xp = Component.translatable("gui.jei.category.smelting.experience", numbers.format(recipe.experience()));
            graphics.drawString(font, xp, getWidth() - 2 - font.width(xp), 1, 0xFF606060, false);
        }
    }
}
