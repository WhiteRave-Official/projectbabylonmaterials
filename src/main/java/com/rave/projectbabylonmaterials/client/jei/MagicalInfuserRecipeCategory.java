package com.rave.projectbabylonmaterials.client.jei;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.recipe.MagicalInfuserRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.constants.VanillaTypes;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class MagicalInfuserRecipeCategory implements IRecipeCategory<MagicalInfuserRecipe> {
    private static final ResourceLocation GUI_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "textures/gui/container/magical_infuser_hud.png");
    private static final int WIDTH = 122;
    private static final int HEIGHT = 79;

    private final IDrawable background;
    private final IDrawable icon;

    public MagicalInfuserRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.drawableBuilder(GUI_TEXTURE, 10, 25, WIDTH, HEIGHT)
                .setTextureSize(204, 201).build();
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(com.rave.projectbabylonmaterials.init.PBMBlocks.MAGICAL_INFUSER_BLOCK.get()));
    }

    @Override
    public mezz.jei.api.recipe.RecipeType<MagicalInfuserRecipe> getRecipeType() {
        return PBMJeiPlugin.MAGICAL_INFUSER_RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.project_babylon_materials.magical_infuser_block");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MagicalInfuserRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 52, 7)
                .addItemStacks(withCount(recipe.getTopIngredient().getItems(), recipe.getTopCount()));
        builder.addSlot(RecipeIngredientRole.INPUT, 95, 7)
                .addItemStacks(withCount(recipe.getBottomIngredient().getItems(), recipe.getBottomCount()));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 52, 43)
                .addItemStack(recipe.getResult());
    }

    @Override
    public void draw(MagicalInfuserRecipe recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        guiGraphics.drawString(font, Integer.toString(recipe.getCraftTime() / 20) + "s", 72, 61, 0xFFBAC0CA, false);
    }

    private static List<ItemStack> withCount(ItemStack[] stacks, int count) {
        List<ItemStack> result = new ArrayList<>(stacks.length);
        for (ItemStack stack : stacks) {
            ItemStack copy = stack.copy();
            copy.setCount(count);
            result.add(copy);
        }
        return result;
    }
}
