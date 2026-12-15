package com.rave.projectbabylonmaterials.alchemy;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.init.PBMRecipes;
import com.rave.projectbabylonmaterials.recipe.AlchemyTransmutationRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Comparator;
import java.util.Optional;

public final class AlchemyTransmutation {
    private static final TagKey<Item> DUPLICABLE = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "alchemy_duplicable"));
    private static final int FALLBACK_DUST = 4;
    private static final int FALLBACK_CHARGES = 2;

    private AlchemyTransmutation() {
    }

    public static boolean accepts(Level level, ItemStack input) {
        return plainMaterial(input) && (canDuplicate(input)
                || level.getRecipeManager().getAllRecipesFor(PBMRecipes.ALCHEMY_TRANSMUTATION_TYPE.get()).stream()
                .anyMatch(recipe -> recipe.input().test(input)));
    }

    public static Optional<Operation> preview(Level level, ItemStack input, Mode mode) {
        if (!plainMaterial(input)) {
            return Optional.empty();
        }
        var inputs = new SimpleContainer(input);
        var recipe = level.getRecipeManager().getAllRecipesFor(PBMRecipes.ALCHEMY_TRANSMUTATION_TYPE.get()).stream()
                .filter(candidate -> candidate.mode() == mode && candidate.matches(inputs, level))
                .min(Comparator.comparing(AlchemyTransmutationRecipe::getId));
        if (recipe.isPresent()) {
            var match = recipe.get();
            return Optional.of(new Operation(match.inputCount(), match.dustCost(), match.chargeCost(),
                    match.assemble(inputs, level.registryAccess())));
        }
        return mode == Mode.DUPLICATE && canDuplicate(input)
                ? Optional.of(new Operation(1, FALLBACK_DUST, FALLBACK_CHARGES, new ItemStack(input.getItem(), 2)))
                : Optional.empty();
    }

    private static boolean plainMaterial(ItemStack input) {
        return !input.isEmpty() && !input.hasTag() && input.getMaxStackSize() >= 2 && !input.isDamageableItem();
    }

    private static boolean canDuplicate(ItemStack input) {
        return input.is(DUPLICABLE);
    }

    public enum Mode {
        DUPLICATE,
        CONVERT
    }

    public record Operation(int inputCount, int dustCost, int chargeCost, ItemStack result) {
    }
}
