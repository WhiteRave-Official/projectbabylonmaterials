package com.rave.projectbabylonmaterials.client.jei;

import com.rave.projectbabylonmaterials.block.entity.CobaltFurnaceBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public record CobaltFurnaceJeiRecipe(ResourceLocation id, List<ItemStack> inputs, ItemStack result, int ticks, float experience) {
    static List<CobaltFurnaceJeiRecipe> recipes(Level level) {
        var entries = new ArrayList<CobaltFurnaceJeiRecipe>();
        var claimed = new HashSet<Input>();
        var container = new SimpleContainer(1);
        for (var type : CobaltFurnaceBlockEntity.recipeTypes()) {
            for (var recipe : level.getRecipeManager().getAllRecipesFor(type)) {
                if (recipe.getIngredients().isEmpty()) continue;
                var result = recipe.getResultItem(level.registryAccess());
                if (result.isEmpty()) continue;

                var inputs = new ArrayList<ItemStack>();
                for (var input : recipe.getIngredients().get(0).getItems()) {
                    if (input.isEmpty()) continue;
                    var key = new Input(input.getItem(), input.getTag());
                    if (claimed.contains(key)) continue;
                    container.setItem(0, input);
                    if (recipe.matches(container, level)) {
                        claimed.add(key);
                        inputs.add(input);
                    }
                }
                if (!inputs.isEmpty()) {
                    entries.add(new CobaltFurnaceJeiRecipe(recipe.getId(), List.copyOf(inputs), result,
                            CobaltFurnaceBlockEntity.cookingTicks(recipe), recipe.getExperience()));
                }
            }
        }
        return entries;
    }

    private record Input(Item item, CompoundTag tag) {}
}
