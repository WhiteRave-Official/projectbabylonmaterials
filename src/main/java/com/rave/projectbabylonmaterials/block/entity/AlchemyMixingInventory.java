package com.rave.projectbabylonmaterials.block.entity;

import com.rave.projectbabylonmaterials.alchemy.AlchemyTransmutation;
import com.rave.projectbabylonmaterials.alchemy.AlchemyTransmutation.Mode;
import com.rave.projectbabylonmaterials.init.PBMItems;
import com.rave.projectbabylonmaterials.init.PBMRecipes;
import com.rave.projectbabylonmaterials.item.custom.PhilosopherStoneItem;
import com.rave.projectbabylonmaterials.recipe.AlchemyMixingRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Optional;

public final class AlchemyMixingInventory extends SimpleContainer {
    public static final int FIRST = 0;
    public static final int SECOND = 1;
    public static final int REAGENT = 2;
    public static final int OUTPUT = 3;
    private static final int PROGRESS = 0;
    private static final int DURATION = 1;

    private final MagicalInfuserBlockEntity mixer;
    private final ContainerData data = new SimpleContainerData(2);
    private ResourceLocation activeRecipe;

    AlchemyMixingInventory(MagicalInfuserBlockEntity mixer) {
        super(4);
        this.mixer = mixer;
        addListener(container -> mixer.setChanged());
    }

    public ContainerData data() {
        return data;
    }

    public static int progressPixels(ContainerData data, int width) {
        return data.get(DURATION) > 0 ? width * data.get(PROGRESS) / data.get(DURATION) : 0;
    }

    public boolean accepts(int slot, ItemStack stack) {
        Level level = mixer.getLevel();
        if (level == null || slot == OUTPUT) {
            return false;
        }
        if (stack.is(PBMItems.PHILOSOPHER_STONE.get())) {
            return slot == FIRST;
        }
        if (hasPhilosopherStone()) {
            return slot == SECOND && AlchemyTransmutation.accepts(level, stack)
                    || slot == REAGENT && stack.is(PBMItems.ALCHEMY_DUST.get());
        }
        for (AlchemyMixingRecipe recipe : level.getRecipeManager().getAllRecipesFor(PBMRecipes.ALCHEMY_MIXING_TYPE.get())) {
            if (slot == REAGENT ? recipe.reagent().test(stack) : recipe.first().test(stack) || recipe.second().test(stack)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasPhilosopherStone() {
        return getItem(FIRST).is(PBMItems.PHILOSOPHER_STONE.get());
    }

    public int stoneCharges() {
        Level level = mixer.getLevel();
        return level == null || !hasPhilosopherStone() ? 0
                : PhilosopherStoneItem.charges(getItem(FIRST), level.getGameTime());
    }

    public Optional<AlchemyTransmutation.Operation> preview(Mode mode) {
        Level level = mixer.getLevel();
        return level == null || !hasPhilosopherStone() ? Optional.empty()
                : AlchemyTransmutation.preview(level, getItem(SECOND), mode);
    }

    public boolean canTransmute(AlchemyTransmutation.Operation operation) {
        ItemStack dust = getItem(REAGENT);
        return getItem(OUTPUT).isEmpty() && dust.is(PBMItems.ALCHEMY_DUST.get())
                && dust.getCount() >= operation.dustCost() && stoneCharges() >= operation.chargeCost();
    }

    public boolean transmute(Mode mode) {
        Level level = mixer.getLevel();
        if (level == null || level.isClientSide()) {
            return false;
        }
        var operation = preview(mode).orElse(null);
        if (operation == null || !canTransmute(operation)
                || !PhilosopherStoneItem.spendCharges(getItem(FIRST), level.getGameTime(), operation.chargeCost())) {
            return false;
        }
        removeItem(SECOND, operation.inputCount());
        removeItem(REAGENT, operation.dustCost());
        setItem(OUTPUT, operation.result());
        resetProgress();
        return true;
    }

    boolean tick(Level level) {
        if (hasPhilosopherStone() || getItem(FIRST).isEmpty() || getItem(SECOND).isEmpty()
                || getItem(REAGENT).isEmpty() || !getItem(OUTPUT).isEmpty()) {
            resetProgress();
            return false;
        }
        var recipe = level.getRecipeManager().getRecipeFor(PBMRecipes.ALCHEMY_MIXING_TYPE.get(), this, level).orElse(null);
        if (recipe == null) {
            resetProgress();
            return false;
        }
        if (!recipe.getId().equals(activeRecipe)) {
            activeRecipe = recipe.getId();
            data.set(PROGRESS, 0);
        }
        data.set(DURATION, recipe.ticks());
        int elapsed = data.get(PROGRESS) + 1;
        if (elapsed < recipe.ticks()) {
            data.set(PROGRESS, elapsed);
            mixer.setChanged();
            return true;
        }

        ItemStack result = recipe.assemble(this, level.registryAccess());
        ItemStack reagent = getItem(REAGENT);
        ItemStack remainder = reagent.getCraftingRemainingItem();
        removeItem(FIRST, 1);
        removeItem(SECOND, 1);
        removeItem(REAGENT, 1);
        if (!remainder.isEmpty()) {
            if (getItem(REAGENT).isEmpty()) {
                setItem(REAGENT, remainder);
            } else {
                var pos = mixer.getBlockPos();
                Containers.dropItemStack(level, pos.getX(), pos.getY() + 1, pos.getZ(), remainder);
            }
        }
        setItem(OUTPUT, result);
        resetProgress();
        return false;
    }

    private void resetProgress() {
        if (activeRecipe != null || data.get(PROGRESS) != 0) {
            activeRecipe = null;
            data.set(PROGRESS, 0);
            data.set(DURATION, 0);
            mixer.setChanged();
        }
    }

    void save(CompoundTag tag) {
        var stacks = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        for (int slot = 0; slot < getContainerSize(); slot++) {
            stacks.set(slot, getItem(slot));
        }
        ContainerHelper.saveAllItems(tag, stacks);
        if (activeRecipe != null) {
            tag.putString("Recipe", activeRecipe.toString());
            tag.putInt("Progress", data.get(PROGRESS));
        }
    }

    void load(CompoundTag tag) {
        var stacks = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, stacks);
        for (int slot = 0; slot < getContainerSize(); slot++) {
            setItem(slot, stacks.get(slot));
        }
        activeRecipe = tag.contains("Recipe") ? ResourceLocation.tryParse(tag.getString("Recipe")) : null;
        data.set(PROGRESS, activeRecipe == null ? 0 : Math.max(0, Math.min(Short.MAX_VALUE, tag.getInt("Progress"))));
        data.set(DURATION, 0);
    }
}
