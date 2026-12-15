package com.rave.projectbabylonmaterials.client.gui.screen;

import com.rave.projectbabylonmaterials.alchemy.AlchemyPlants;
import com.rave.projectbabylonmaterials.init.PBMItems;
import com.rave.projectbabylonmaterials.init.PBMRecipes;
import com.rave.projectbabylonmaterials.item.custom.ConcentrateItem;
import com.rave.projectbabylonmaterials.item.custom.DecoctionItem;
import com.rave.projectbabylonmaterials.item.custom.ElixirItem;
import com.rave.projectbabylonmaterials.item.custom.PhilosopherStoneItem;
import com.rave.projectbabylonmaterials.recipe.CharovarRecipe;
import com.rave.projectbabylonmaterials.recipe.AlchemyMixingRecipe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class AlchemyBookContent {
    private static final String PREFIX = "gui.project_babylon_materials.alchemy_book.";

    private final ClientLevel level;
    private final List<CharovarRecipe> recipes;
    private final List<AlchemyMixingRecipe> mixingRecipes;

    private final Set<ResourceLocation> discoveries;

    AlchemyBookContent(ClientLevel level, Set<ResourceLocation> discoveries) {
        this.level = level;
        this.discoveries = discoveries;
        this.recipes = level.getRecipeManager().getAllRecipesFor(PBMRecipes.CHAROVAR_TYPE.get());
        this.mixingRecipes = level.getRecipeManager().getAllRecipesFor(PBMRecipes.ALCHEMY_MIXING_TYPE.get());
    }

    List<ItemStack> items(Section section) {
        return switch (section) {
            case BASIC, ADVANCED, ELIXIRS, CONCENTRATES -> PBMItems.ITEMS.getEntries().stream()
                    .map(RegistryObject::get)
                    .filter(item -> belongsTo(item, section))
                    .map(ItemStack::new)
                    .toList();
            case FLOWERS -> AlchemyPlants.FLOWERS.stream().map(ItemStack::new).toList();
            case HERBS -> AlchemyPlants.HERBS.stream().map(ItemStack::new).toList();
            case COLLECTION -> List.of();
            case PHILOSOPHER_STONE -> List.of(PBMItems.PHILOSOPHER_STONE.get().getDefaultInstance());
        };
    }

    List<CollectionPage> collectionPages() {
        return Arrays.stream(CollectionGroup.values()).map(group -> {
            var catalog = group.sections.stream().flatMap(section -> items(section).stream()).toList();
            return new CollectionPage(group, catalog.stream().filter(this::isUnlocked).toList(), catalog.size());
        }).toList();
    }

    boolean isUnlocked(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof ElixirItem || item instanceof ConcentrateItem || item instanceof PhilosopherStoneItem
                || discoveries.contains(ForgeRegistries.ITEMS.getKey(item));
    }

    private boolean belongsTo(Item item, Section section) {
        if (section == Section.ELIXIRS) {
            return item instanceof ElixirItem;
        }
        if (section == Section.CONCENTRATES) {
            return item instanceof ConcentrateItem;
        }
        if (!(item instanceof DecoctionItem) || item instanceof ElixirItem || item == PBMItems.MIXED_DECOCTION.get()) {
            return false;
        }
        var matches = recipesFor(item);
        boolean advanced = !matches.isEmpty() && matches.stream().noneMatch(recipe -> recipe.isAvailable(false));
        return (section == Section.ADVANCED) == advanced;
    }

    private List<CharovarRecipe> recipesFor(Item item) {
        return recipes.stream()
                .filter(recipe -> recipe.getResultItem(level.registryAccess()).is(item))
                .toList();
    }

    List<Paragraph> describe(Section section, ItemStack stack) {
        if (section == Section.PHILOSOPHER_STONE) {
            return describePhilosopherStone(stack);
        }
        if (!isUnlocked(stack)) {
            return List.of(new Paragraph(text("locked"), true), new Paragraph(text(
                    section == Section.FLOWERS || section == Section.HERBS ? "discover_plant" : "discover_decoction"), false));
        }
        if (section == Section.FLOWERS || section == Section.HERBS) {
            return describePlant(stack);
        }
        var tooltip = new ArrayList<Component>();
        stack.getItem().appendHoverText(stack, level, tooltip, TooltipFlag.Default.NORMAL);
        var details = new ArrayList<Paragraph>();
        if (!tooltip.isEmpty()) {
            boolean concentrate = section == Section.CONCENTRATES;
            details.add(new Paragraph(concentrate ? text("effects") : tooltip.get(0), true));
            for (int i = concentrate ? 0 : 1; i < tooltip.size(); i++) {
                details.add(new Paragraph(Component.literal(tooltip.get(i).getString()), false));
            }
        }
        if (section == Section.ELIXIRS || section == Section.CONCENTRATES) {
            var matches = mixingRecipes.stream()
                    .filter(recipe -> recipe.getResultItem(level.registryAccess()).is(stack.getItem()))
                    .toList();
            for (AlchemyMixingRecipe recipe : matches) {
                details.add(new Paragraph(text("recipe"), true));
                details.add(new Paragraph(text("mixer"), false));
                describeIngredients(details, recipe.getIngredients());
            }
            if (matches.isEmpty()) {
                details.add(new Paragraph(text("no_recipe"), false));
            }
            return details;
        }
        var matches = recipesFor(stack.getItem());
        for (CharovarRecipe recipe : matches) {
            details.add(new Paragraph(text("recipe"), true));
            details.add(new Paragraph(text(recipe.isAvailable(false) ? "charovar" : "upgraded_charovar"), false));
            describeIngredients(details, recipe.getIngredients());
            details.add(new Paragraph(text("stirs", recipe.getStirs()), false));
        }
        if (matches.isEmpty()) {
            details.add(new Paragraph(text("no_recipe"), false));
        }
        return details;
    }

    private List<Paragraph> describePhilosopherStone(ItemStack stack) {
        return List.of(
                new Paragraph(text("description"), true),
                new Paragraph(Component.translatable(stack.getDescriptionId() + ".description"), false),
                new Paragraph(text("philosopher_stone.usage"), true),
                new Paragraph(text("philosopher_stone.slots"), false),
                new Paragraph(text("philosopher_stone.operations"), false),
                new Paragraph(text("philosopher_stone.dust"), false, PBMItems.ALCHEMY_DUST.get().getDefaultInstance()),
                new Paragraph(text("philosopher_stone.recharge"), true),
                new Paragraph(text("philosopher_stone.recharge_info", PhilosopherStoneItem.MAX_CHARGES,
                        PhilosopherStoneItem.RECHARGE_MINUTES), false),
                new Paragraph(text("philosopher_stone.obtain"), true),
                new Paragraph(text("philosopher_stone.obtain_info"), false));
    }

    private List<Paragraph> describePlant(ItemStack stack) {
        return List.of(new Paragraph(text("description"), true),
                new Paragraph(text("plant." + ForgeRegistries.ITEMS.getKey(stack.getItem()).getPath()), false));
    }

    List<RecipeIcon> plantUses(ItemStack stack) {
        if (!AlchemyPlants.contains(stack.getItem()) || !isUnlocked(stack)) {
            return List.of();
        }
        Map<Item, ItemStack> results = new LinkedHashMap<>();
        for (CharovarRecipe recipe : recipes) {
            if (recipe.getIngredients().stream().anyMatch(ingredient -> ingredient.test(stack))) {
                ItemStack result = recipe.getResultItem(level.registryAccess());
                if (!result.isEmpty()) {
                    results.putIfAbsent(result.getItem(), result);
                }
            }
        }
        return results.values().stream()
                .sorted(Comparator.comparing(result -> ForgeRegistries.ITEMS.getKey(result.getItem())))
                .map(result -> new RecipeIcon(result, isUnlocked(result)))
                .toList();
    }

    private void describeIngredients(List<Paragraph> details, List<Ingredient> ingredients) {
        Map<List<CompoundTag>, RecipeIngredient> groups = new LinkedHashMap<>();
        for (Ingredient ingredient : ingredients) {
            List<ItemStack> options = Arrays.stream(ingredient.getItems()).filter(stack -> !stack.isEmpty()).toList();
            if (options.isEmpty()) {
                continue;
            }
            var key = options.stream().map(stack -> stack.copyWithCount(1).save(new CompoundTag())).toList();
            groups.compute(key, (stacks, previous) ->
                    new RecipeIngredient(options, previous == null ? 1 : previous.count() + 1));
        }
        for (RecipeIngredient ingredient : groups.values()) {
            for (int i = 0; i < ingredient.options().size(); i++) {
                ItemStack stack = ingredient.options().get(i);
                details.add(new Paragraph(text(i == 0 ? "ingredient_count" : "ingredient_alternative",
                        ingredient.count(), stack.getHoverName()), false, stack));
            }
        }
    }

    static Component text(String key, Object... args) {
        return Component.translatable(PREFIX + key, args);
    }

    enum Section {
        BASIC("basic", PBMItems.DECOCTION_1),
        ADVANCED("advanced", PBMItems.DECOCTION_8),
        ELIXIRS("elixirs", PBMItems.ELIXIR_3),
        CONCENTRATES("concentrates", PBMItems.ELIXIR_9),
        FLOWERS("flowers", PBMItems.CRIMSON_ORCHID),
        HERBS("herbs", PBMItems.STAR_GRASS),
        COLLECTION("collection", PBMItems.ALCHEMY_BOOK),
        PHILOSOPHER_STONE("philosopher_stone", PBMItems.PHILOSOPHER_STONE);

        private final String key;
        private final RegistryObject<Item> icon;

        Section(String key, RegistryObject<Item> icon) {
            this.key = key;
            this.icon = icon;
        }

        Component title() {
            return text(key);
        }

        Component label() {
            return this == BASIC || this == ADVANCED || this == PHILOSOPHER_STONE ? text(key + "_short") : title();
        }

        ItemStack icon() {
            return icon.get().getDefaultInstance();
        }
    }

    record Paragraph(Component text, boolean heading, ItemStack icon) {
        Paragraph(Component text, boolean heading) {
            this(text, heading, ItemStack.EMPTY);
        }
    }

    private record RecipeIngredient(List<ItemStack> options, int count) {
    }

    record RecipeIcon(ItemStack stack, boolean unlocked) {
    }

    enum CollectionGroup {
        FLOWERS("flowers", Section.FLOWERS),
        HERBS("herbs", Section.HERBS),
        DECOCTIONS("decoctions", Section.BASIC, Section.ADVANCED),
        ELIXIRS("elixirs", Section.ELIXIRS),
        CONCENTRATES("concentrates", Section.CONCENTRATES);

        private final String key;
        private final List<Section> sections;

        CollectionGroup(String key, Section... sections) {
            this.key = key;
            this.sections = List.of(sections);
        }

        Component title() {
            return text(key);
        }

        Section detailSection() {
            return sections.get(0);
        }
    }

    record CollectionPage(CollectionGroup group, List<ItemStack> entries, int total) {
        Component progress() {
            return text("collection_progress", entries.size(), total);
        }
    }
}
