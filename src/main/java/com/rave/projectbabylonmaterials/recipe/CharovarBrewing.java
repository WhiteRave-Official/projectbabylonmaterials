package com.rave.projectbabylonmaterials.recipe;

import com.rave.projectbabylonmaterials.block.entity.CharovarBlockEntity;
import com.rave.projectbabylonmaterials.init.PBMItems;
import com.rave.projectbabylonmaterials.init.PBMRecipes;
import com.rave.projectbabylonmaterials.item.custom.DecoctionItem;
import com.rave.projectbabylonmaterials.item.custom.MixedDecoctionItem;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;

public final class CharovarBrewing {
    private static final int MIN_BATCH_SIZE = 5;
    private static final int MIN_COMPONENT_INGREDIENTS = 2;
    private static final float MIN_RECIPE_COVERAGE = 0.75F;
    private static final int POISON_MUTATION_CHANCE = 25;
    private static final int ACCIDENTAL_COMPONENT_POTENCY = 30;
    private static final int POSITIVE_MUTATION_BASE = 5;
    private static final int RECIPE_PROXIMITY_WEIGHT = 65;
    private static final int INGREDIENT_DIVERSITY_WEIGHT = 20;

    private CharovarBrewing() {
    }

    public static List<CharovarRecipe> recipes(Level level, boolean upgraded) {
        return level.getRecipeManager().getAllRecipesFor(PBMRecipes.CHAROVAR_TYPE.get()).stream()
                .filter(recipe -> recipe.isAvailable(upgraded))
                .sorted(Comparator.comparing(CharovarRecipe::getId))
                .toList();
    }

    public static int colorWith(List<CharovarRecipe> recipes, List<ItemStack> contents, ItemStack candidate) {
        for (CharovarRecipe recipe : recipes) {
            int color = recipe.getLiquidColorWith(contents, candidate);
            if (color != CharovarBlockEntity.UNTINTED_WATER) {
                return color;
            }
        }

        int color = ingredientColor(recipes, candidate);
        if (color == CharovarBlockEntity.UNTINTED_WATER) {
            return color;
        }
        int red = color >> 16 & 255;
        int green = color >> 8 & 255;
        int blue = color & 255;
        int count = 1;
        for (ItemStack ingredient : contents) {
            int other = ingredientColor(recipes, ingredient);
            if (other != CharovarBlockEntity.UNTINTED_WATER) {
                red += other >> 16 & 255;
                green += other >> 8 & 255;
                blue += other & 255;
                count++;
            }
        }
        return (red / count << 16) | (green / count << 8) | blue / count;
    }

    public static ItemStack brew(Level level, List<CharovarRecipe> recipes, List<ItemStack> contents, int stirs, int color,
                                 Consumer<ItemStack> onRecipeBrewed) {
        if (contents.isEmpty() || stirs == 0) {
            return ItemStack.EMPTY;
        }
        var inputs = new SimpleContainer(contents.toArray(ItemStack[]::new));
        int lastExactStirs = 0;
        for (CharovarRecipe recipe : recipes) {
            if (recipe.matches(inputs, level)) {
                if (recipe.getStirs() == stirs) {
                    var result = recipe.assemble(inputs, level.registryAccess());
                    if (result.is(PBMItems.DECOCTION_20.get())) {
                        result = poisonOrMutant(level, recipes, contents, null, color);
                    }
                    onRecipeBrewed.accept(result);
                    return result;
                }
                lastExactStirs = Math.max(lastExactStirs, recipe.getStirs());
            }
        }
        if (lastExactStirs > 0) {
            return stirs >= lastExactStirs + 3 ? poisonOrMutant(level, recipes, contents, null, color) : ItemStack.EMPTY;
        }
        if (contents.size() < MIN_BATCH_SIZE) {
            return ItemStack.EMPTY;
        }

        int all = (1 << contents.size()) - 1;
        var fits = new ArrayList<RecipeFit>();
        boolean canFinishPure = false;
        for (CharovarRecipe recipe : recipes) {
            var result = recipe.getResultItem(level.registryAccess());
            var fit = fit(recipe, result, contents);
            canFinishPure |= fit.masks()[all];
            if (Integer.bitCount(fit.compatibleIngredients()) >= MIN_COMPONENT_INGREDIENTS
                    && result.getItem() instanceof DecoctionItem item && item.canMix()) {
                fits.add(fit);
            }
        }
        var blend = bestBlend(fits, all);
        if (blend == null) {
            return !canFinishPure && stirs >= 3 ? poisonOrMutant(level, recipes, contents, null, color) : ItemStack.EMPTY;
        }

        float ratio = blend.firstCoverage() / (blend.firstCoverage() + blend.secondCoverage());
        int targetStirs = Math.round(ratio * blend.first().getStirs() + (1.0F - ratio) * blend.second().getStirs());
        if (stirs < targetStirs - 1) {
            return ItemStack.EMPTY;
        }
        if (stirs >= targetStirs + 3) {
            return poisonOrMutant(level, recipes, contents, blend, color);
        }

        float total = Math.min(1.0F, blend.firstCoverage() + blend.secondCoverage());
        int totalPotency = Math.round(total * 100);
        int firstPotency = Math.round(ratio * totalPotency);
        int mutationChance = Math.min(65, 10 + Math.round(20.0F * Math.min(ratio, 1.0F - ratio))
                + 4 * Math.abs(blend.first().getStirs() - blend.second().getStirs())
                + 12 * Math.abs(stirs - targetStirs) + 15 * (contents.size() - blend.matchedCount()));
        return MixedDecoctionItem.create(blend.first().getResultItem(level.registryAccess()), firstPotency,
                blend.second().getResultItem(level.registryAccess()), totalPotency - firstPotency, color,
                MixedDecoctionItem.Mutation.roll(level.random, mutationChance), level.random);
    }

    private static int ingredientColor(List<CharovarRecipe> recipes, ItemStack stack) {
        for (CharovarRecipe recipe : recipes) {
            for (int slot = 0; slot < recipe.getIngredients().size(); slot++) {
                if (recipe.getIngredients().get(slot).test(stack)) {
                    return recipe.getIngredientColor(slot);
                }
            }
        }
        return CharovarBlockEntity.UNTINTED_WATER;
    }

    private static RecipeFit fit(CharovarRecipe recipe, ItemStack result, List<ItemStack> contents) {
        boolean[] masks = new boolean[1 << contents.size()];
        masks[0] = true;
        int compatible = 0;
        for (var ingredient : recipe.getIngredients()) {
            int choices = 0;
            for (int index = 0; index < contents.size(); index++) {
                if (ingredient.test(contents.get(index))) {
                    choices |= 1 << index;
                }
            }
            compatible |= choices;
            for (int used = masks.length - 1; choices != 0 && used >= 0; used--) {
                if (masks[used]) {
                    for (int remaining = choices & ~used; remaining != 0; remaining &= remaining - 1) {
                        masks[used | Integer.lowestOneBit(remaining)] = true;
                    }
                }
            }
        }
        return new RecipeFit(recipe, result, masks, compatible);
    }

    private static Blend bestBlend(List<RecipeFit> fits, int all) {
        Blend best = null;
        int minimumCount = Integer.bitCount(all) - 1;
        for (int i = 0; i < fits.size(); i++) {
            RecipeFit first = fits.get(i);
            for (int j = i + 1; j < fits.size(); j++) {
                RecipeFit second = fits.get(j);
                int firstDistinct = first.compatibleIngredients() & ~second.compatibleIngredients();
                int secondDistinct = second.compatibleIngredients() & ~first.compatibleIngredients();
                if (firstDistinct == 0 || secondDistinct == 0 || first.result().is(second.result().getItem())) {
                    continue;
                }
                for (int a = 1; a < all; a++) {
                    int countA = Integer.bitCount(a);
                    if (!first.masks()[a] || (a & firstDistinct) == 0 || countA < MIN_COMPONENT_INGREDIENTS) {
                        continue;
                    }
                    int remaining = all ^ a;
                    for (int b = remaining; b != 0; b = (b - 1) & remaining) {
                        int countB = Integer.bitCount(b);
                        if (!second.masks()[b] || (b & secondDistinct) == 0 || countB < MIN_COMPONENT_INGREDIENTS
                                || countA + countB < minimumCount) {
                            continue;
                        }
                        float coverageA = (float) countA / first.recipe().getIngredients().size();
                        float coverageB = (float) countB / second.recipe().getIngredients().size();
                        if (coverageA + coverageB < MIN_RECIPE_COVERAGE) {
                            continue;
                        }
                        int matched = countA + countB;
                        if (best == null || matched > best.matchedCount()
                                || (matched == best.matchedCount() && coverageA + coverageB > best.firstCoverage() + best.secondCoverage())) {
                            best = new Blend(first.recipe(), coverageA, second.recipe(), coverageB, matched);
                        }
                    }
                }
            }
        }
        return best;
    }

    private static ItemStack poisonOrMutant(Level level, List<CharovarRecipe> recipes, List<ItemStack> contents,
                                           Blend blend, int color) {
        var random = level.random;
        if (random.nextInt(100) >= POISON_MUTATION_CHANCE) {
            return new ItemStack(PBMItems.DECOCTION_20.get());
        }

        var candidates = new LinkedHashSet<Item>();
        int ingredientCount = contents.size();
        float proximity = blend == null ? 0.0F : (float) blend.matchedCount() / ingredientCount
                * Math.min(1.0F, blend.firstCoverage() + blend.secondCoverage());
        for (CharovarRecipe recipe : recipes) {
            ItemStack result = recipe.getResultItem(level.registryAccess());
            if (result.getItem() instanceof DecoctionItem decoction && decoction.canMix()) {
                candidates.add(decoction);
                int matched = fit(recipe, result, contents).maxMatchedIngredients();
                float recipeProximity = 2.0F * matched / (ingredientCount + recipe.getIngredients().size());
                proximity = Math.max(proximity, recipeProximity);
            }
        }

        float diversity = ingredientDiversity(contents);
        int positiveChance = POSITIVE_MUTATION_BASE + Math.round(RECIPE_PROXIMITY_WEIGHT * proximity * proximity
                + INGREDIENT_DIVERSITY_WEIGHT * diversity);
        if (random.nextInt(100) >= positiveChance || candidates.size() < 2) {
            return MixedDecoctionItem.createNegativeMutant(color, random);
        }

        var available = new ArrayList<>(candidates);
        Item first = available.remove(random.nextInt(available.size()));
        Item second = available.get(random.nextInt(available.size()));
        return MixedDecoctionItem.create(new ItemStack(first), ACCIDENTAL_COMPONENT_POTENCY,
                new ItemStack(second), ACCIDENTAL_COMPONENT_POTENCY, color,
                MixedDecoctionItem.Mutation.rollPositiveAccident(random), random);
    }

    private static float ingredientDiversity(List<ItemStack> contents) {
        if (contents.size() <= 1) {
            return 0.0F;
        }
        long distinct = contents.stream().map(ItemStack::getItem).distinct().count();
        return (float) (distinct - 1) / (contents.size() - 1);
    }

    private record RecipeFit(CharovarRecipe recipe, ItemStack result, boolean[] masks, int compatibleIngredients) {
        int maxMatchedIngredients() {
            int matched = 0;
            for (int mask = 1; mask < masks.length; mask++) {
                if (masks[mask]) {
                    matched = Math.max(matched, Integer.bitCount(mask));
                }
            }
            return matched;
        }
    }

    private record Blend(CharovarRecipe first, float firstCoverage, CharovarRecipe second, float secondCoverage, int matchedCount) {
    }
}
