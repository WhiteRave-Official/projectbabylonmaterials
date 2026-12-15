package com.rave.projectbabylonmaterials.init;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.alchemy.Concentrate;
import com.rave.projectbabylonmaterials.item.BowlAndMortarItem;
import com.rave.projectbabylonmaterials.item.custom.AlchemistsMonocleItem;
import com.rave.projectbabylonmaterials.item.custom.AlchemyBookItem;
import com.rave.projectbabylonmaterials.item.custom.DecoctionItem;
import com.rave.projectbabylonmaterials.item.custom.ConcentrateItem;
import com.rave.projectbabylonmaterials.item.custom.ElixirItem;
import com.rave.projectbabylonmaterials.item.custom.HealingDecoctionItem;
import com.rave.projectbabylonmaterials.item.custom.JarItem;
import com.rave.projectbabylonmaterials.item.custom.ManaDecoctionItem;
import com.rave.projectbabylonmaterials.item.custom.MixedDecoctionItem;
import com.rave.projectbabylonmaterials.item.custom.PoisonDecoctionItem;
import com.rave.projectbabylonmaterials.item.custom.PhilosopherStoneItem;
import com.rave.projectbabylonmaterials.item.custom.WorkshopBlockItem;
import com.rave.projectbabylonmaterials.item.smithhammer.DiamondSmithHammerItem;
import com.rave.projectbabylonmaterials.item.smithhammer.GoldenSmithHammerItem;
import com.rave.projectbabylonmaterials.item.smithhammer.IronSmithHammerItem;
import com.rave.projectbabylonmaterials.item.smithhammer.NetheriteSmithHammerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PBMItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ProjectBabylonMaterials.MODID);

    public static final RegistryObject<Item> DRAGONSTEEL_INGOT = registerSimpleItem("dragonsteel_ingot");
    public static final RegistryObject<Item> DRAGONSTEEL_PLATE = registerSimpleItem("dragonsteel_plate");
    public static final RegistryObject<Item> DRAGONSTEEL_NUGGET = registerSimpleItem("dragonsteel_nugget");

    public static final RegistryObject<Item> ETHEREAL_INGOT = registerSimpleItem("ethereal_ingot");
    public static final RegistryObject<Item> ETHEREAL_PLATE = registerSimpleItem("ethereal_plate");
    public static final RegistryObject<Item> ETHEREAL_NUGGET = registerSimpleItem("ethereal_nugget");

    public static final RegistryObject<Item> EVERFROST_INGOT = registerSimpleItem("everfrost_ingot");
    public static final RegistryObject<Item> EVERFROST_PLATE = registerSimpleItem("everfrost_plate");
    public static final RegistryObject<Item> EVERFROST_NUGGET = registerSimpleItem("everfrost_nugget");

    public static final RegistryObject<Item> INFUSED_GOLDEN_INGOT = registerSimpleItem("infused_golden_ingot");
    public static final RegistryObject<Item> INFUSED_GOLDEN_PLATE = registerSimpleItem("infused_golden_plate");
    public static final RegistryObject<Item> INFUSED_GOLDEN_NUGGET = registerSimpleItem("infused_golden_nugget");

    public static final RegistryObject<Item> DIAMOND_INGOT = registerSimpleItem("diamond_ingot");
    public static final RegistryObject<Item> DIAMOND_PLATE = registerSimpleItem("diamond_plate");
    public static final RegistryObject<Item> DIAMOND_INGOT_NUGGET = registerSimpleItem("diamond_ingot_nugget");

    public static final RegistryObject<Item> STEEL_INGOT = registerSimpleItem("steel_ingot");
    public static final RegistryObject<Item> STEEL_PLATE = registerSimpleItem("steel_plate");
    public static final RegistryObject<Item> STEEL_NUGGET = registerSimpleItem("steel_nugget");

    public static final RegistryObject<Item> IRON_PLATE = registerSimpleItem("iron_plate");
    public static final RegistryObject<Item> NETHERITE_PLATE = registerSimpleItem("netherite_plate");
    public static final RegistryObject<Item> NETHERITE_NUGGET = registerSimpleItem("netherite_nugget");

    public static final RegistryObject<Item> RAW_COBALT_ORE = registerSimpleItem("raw_cobalt_ore");
    public static final RegistryObject<Item> COBALT_INGOT = registerSimpleItem("cobalt_ingot");
    public static final RegistryObject<Item> COBALT_NUGGET = registerSimpleItem("cobalt_nugget");

    public static final RegistryObject<Item> CLOTH = registerSimpleItem("cloth");
    public static final RegistryObject<Item> DIAMOND_CLOTH = registerSimpleItem("diamond_cloth");
    public static final RegistryObject<Item> GOLDEN_CLOTH = registerSimpleItem("golden_cloth");
    public static final RegistryObject<Item> ICE_CLOTH = registerSimpleItem("ice_cloth");
    public static final RegistryObject<Item> NETHERITE_CLOTH = registerSimpleItem("netherite_cloth");
    public static final RegistryObject<Item> ETHEREAL_CLOTH = registerSimpleItem("ethereal_cloth");
    public static final RegistryObject<Item> DRAGONSTEEL_CLOTH = registerSimpleItem("dragonsteel_cloth");

    public static final RegistryObject<Item> MAGICAL_ICE_SHARD = registerSimpleItem("magical_ice_shard");
    public static final RegistryObject<Item> MAGIC_DUST = registerSimpleItem("magic_dust");
    public static final RegistryObject<Item> GEM_DUST = registerSimpleItem("gem_dust");
    public static final RegistryObject<Item> AMETHYST_DUST = registerSimpleItem("amethyst_dust");
    public static final RegistryObject<Item> QUARTZ_DUST = registerSimpleItem("quartz_dust");
    public static final RegistryObject<Item> DIAMOND_DUST = registerSimpleItem("diamond_dust");
    public static final RegistryObject<Item> RUBY = registerSimpleItem("ruby");
    public static final RegistryObject<Item> RUBY_DUST = registerSimpleItem("ruby_dust");

    public static final RegistryObject<Item> HANDLE = registerSimpleItem("handle");
    public static final RegistryObject<Item> SHAFT = registerSimpleItem("shaft");
    public static final RegistryObject<Item> REINFORCED_HANDLE = registerSimpleItem("reinforced_handle");
    public static final RegistryObject<Item> REINFORCED_SHAFT = registerSimpleItem("reinforced_shaft");
    public static final RegistryObject<Item> BOWL_AND_MORTAR = ITEMS.register("bowl_and_mortar", BowlAndMortarItem::new);

    public static final RegistryObject<Item> DIAMOND_SMITHHAMMER = ITEMS.register("diamond_smithhammer", DiamondSmithHammerItem::new);
    public static final RegistryObject<Item> GOLDEN_SMITHHAMMER = ITEMS.register("golden_smithhammer", GoldenSmithHammerItem::new);
    public static final RegistryObject<Item> IRON_SMITHHAMMER = ITEMS.register("iron_smithhammer", IronSmithHammerItem::new);
    public static final RegistryObject<Item> NETHERITE_SMITHHAMMER = ITEMS.register("netherite_smithhammer", NetheriteSmithHammerItem::new);

    public static final RegistryObject<Item> DRAGONSTEEL_BLOCK_ITEM = registerBlockItem("dragonsteel_block", PBMBlocks.DRAGONSTEEL_BLOCK);
    public static final RegistryObject<Item> ETHEREAL_BLOCK_ITEM = registerBlockItem("ethereal_block", PBMBlocks.ETHEREAL_BLOCK);
    public static final RegistryObject<Item> EVERFROST_BLOCK_ITEM = registerBlockItem("everfrost_block", PBMBlocks.EVERFROST_BLOCK);
    public static final RegistryObject<Item> MAGICAL_ICE_DEEPSLATE_ORE_ITEM = registerBlockItem("magical_ice_deepslate_ore", PBMBlocks.MAGICAL_ICE_DEEPSLATE_ORE);
    public static final RegistryObject<Item> DIAMOND_INGOT_BLOCK_ITEM = registerBlockItem("diamond_ingot_block", PBMBlocks.DIAMOND_INGOT_BLOCK);
    public static final RegistryObject<Item> STEEL_BLOCK_ITEM = registerBlockItem("steel_block", PBMBlocks.STEEL_BLOCK);
    public static final RegistryObject<Item> INFUSED_GOLD_BLOCK_ITEM = registerBlockItem("infused_gold_block", PBMBlocks.INFUSED_GOLD_BLOCK);
    public static final RegistryObject<Item> RUBY_BLOCK_ITEM = registerBlockItem("ruby_block", PBMBlocks.RUBY_BLOCK);
    public static final RegistryObject<Item> RUBY_ORE_ITEM = registerBlockItem("ruby_ore", PBMBlocks.RUBY_ORE);
    public static final RegistryObject<Item> RUBY_DEEPSLATE_ORE_ITEM = registerBlockItem("ruby_deepslate_ore", PBMBlocks.RUBY_DEEPSLATE_ORE);
    public static final RegistryObject<Item> COBALT_BLOCK_ITEM = registerBlockItem("cobalt_block", PBMBlocks.COBALT_BLOCK);
    public static final RegistryObject<Item> COBALT_ORE_ITEM = registerBlockItem("cobalt_ore", PBMBlocks.COBALT_ORE);
    public static final RegistryObject<Item> DEEPSLATE_COBALT_ORE_ITEM = registerBlockItem("deepslate_cobalt_ore", PBMBlocks.DEEPSLATE_COBALT_ORE);

    public static final RegistryObject<Item> MAGICAL_INFUSER_BLOCK_ITEM = registerBlockItem("magical_infuser_block", PBMBlocks.MAGICAL_INFUSER_BLOCK);

    public static final RegistryObject<Item> COBALT_FURNACE = registerBlockItem("cobalt_furnace", PBMBlocks.COBALT_FURNACE);

    public static final RegistryObject<Item> CHAROVAR = ITEMS.register("charovar",
            () -> new WorkshopBlockItem(PBMBlocks.CHAROVAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> UPGRADED_CHAROVAR = ITEMS.register("upgraded_charovar",
            () -> new WorkshopBlockItem(PBMBlocks.UPGRADED_CHAROVAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> VALVE = ITEMS.register("valve",
            () -> new WorkshopBlockItem(PBMBlocks.VALVE.get(), new Item.Properties()));

    public static final RegistryObject<Item> JAR = ITEMS.register("jar", () -> new JarItem(PBMBlocks.JAR.get(), new Item.Properties()));

    public static final RegistryObject<Item> DECOCTION_1 = ITEMS.register("decoction_1", HealingDecoctionItem::new);
    public static final RegistryObject<Item> DECOCTION_2 = ITEMS.register("decoction_2",
            () -> new DecoctionItem(PBMEffects.DECOCTION_BOUNCE, 240));
    public static final RegistryObject<Item> DECOCTION_3 = ITEMS.register("decoction_3",
            ManaDecoctionItem::new);
    public static final RegistryObject<Item> DECOCTION_4 = ITEMS.register("decoction_4",
            () -> new DecoctionItem(PBMEffects.DECOCTION_PERSISTENCE, 240));
    public static final RegistryObject<Item> DECOCTION_5 = ITEMS.register("decoction_5",
            () -> new DecoctionItem(PBMEffects.DECOCTION_STRENGTH, 240));
    public static final RegistryObject<Item> DECOCTION_9 = ITEMS.register("decoction_9",
            () -> new DecoctionItem(PBMEffects.DECOCTION_MIGHT, 240));
    public static final RegistryObject<Item> DECOCTION_15 = ITEMS.register("decoction_15",
            () -> new DecoctionItem(PBMEffects.DECOCTION_AGILITY, 240));
    public static final RegistryObject<Item> DECOCTION_21 = ITEMS.register("decoction_21",
            () -> new DecoctionItem(PBMEffects.DECOCTION_PROTECTION, 360));
    public static final RegistryObject<Item> DECOCTION_22 = ITEMS.register("decoction_22",
            () -> new DecoctionItem(PBMEffects.DECOCTION_CLARITY, 480));
    public static final RegistryObject<Item> DECOCTION_23 = ITEMS.register("decoction_23",
            () -> new DecoctionItem(PBMEffects.DECOCTION_INTUITION, 600, DecoctionItem.Dilution.DURATION));
    public static final RegistryObject<Item> DECOCTION_24 = ITEMS.register("decoction_24",
            () -> new DecoctionItem(PBMEffects.DECOCTION_LIGHT, 240, DecoctionItem.Dilution.DURATION));
    public static final RegistryObject<Item> DECOCTION_25 = ITEMS.register("decoction_25",
            () -> new DecoctionItem(PBMEffects.DECOCTION_BLOOM, 240));
    public static final RegistryObject<Item> DECOCTION_26 = ITEMS.register("decoction_26",
            () -> new DecoctionItem(PBMEffects.DECOCTION_DIGGER, 240));

    public static final RegistryObject<Item> DECOCTION_6 = ITEMS.register("decoction_6",
            () -> new DecoctionItem(PBMEffects.DECOCTION_ENDURANCE, 240));
    public static final RegistryObject<Item> DECOCTION_7 = ITEMS.register("decoction_7",
            () -> new DecoctionItem(PBMEffects.DECOCTION_RESOLVE, 240));
    public static final RegistryObject<Item> DECOCTION_8 = ITEMS.register("decoction_8",
            () -> new DecoctionItem(PBMEffects.DECOCTION_CRUELTY, 240));
    public static final RegistryObject<Item> DECOCTION_10 = ITEMS.register("decoction_10",
            () -> new DecoctionItem(PBMEffects.DECOCTION_FIRE_HEART, 240, DecoctionItem.Dilution.BOTH));
    public static final RegistryObject<Item> DECOCTION_11 = ITEMS.register("decoction_11",
            () -> new DecoctionItem(PBMEffects.DECOCTION_RAGE, 240, DecoctionItem.Dilution.BOTH));
    public static final RegistryObject<Item> DECOCTION_12 = ITEMS.register("decoction_12",
            () -> new DecoctionItem(PBMEffects.DECOCTION_INVISIBILITY, 240, DecoctionItem.Dilution.DURATION));
    public static final RegistryObject<Item> DECOCTION_13 = ITEMS.register("decoction_13",
            () -> new DecoctionItem(PBMEffects.DECOCTION_VITALITY, 240));
    public static final RegistryObject<Item> DECOCTION_14 = ITEMS.register("decoction_14",
            () -> new DecoctionItem(PBMEffects.DECOCTION_MINER, 240, DecoctionItem.Dilution.DURATION));
    public static final RegistryObject<Item> DECOCTION_16 = ITEMS.register("decoction_16",
            () -> new DecoctionItem(PBMEffects.DECOCTION_SORCERY, 240));
    public static final RegistryObject<Item> DECOCTION_17 = ITEMS.register("decoction_17",
            () -> new DecoctionItem(PBMEffects.DECOCTION_KNOWLEDGE, 240));
    public static final RegistryObject<Item> DECOCTION_18 = ITEMS.register("decoction_18",
            () -> new DecoctionItem(PBMEffects.DECOCTION_BATTLE_RHYTHM, 240));
    public static final RegistryObject<Item> DECOCTION_19 = ITEMS.register("decoction_19",
            () -> new DecoctionItem(PBMEffects.DECOCTION_MAGIC_POWER, 240));
    public static final RegistryObject<Item> DECOCTION_20 = ITEMS.register("decoction_20", PoisonDecoctionItem::new);
    public static final RegistryObject<Item> MIXED_DECOCTION = ITEMS.register("mixed_decoction", MixedDecoctionItem::new);

    public static final RegistryObject<Item> ELIXIR_1 = ITEMS.register("elixir_1", () -> new ElixirItem(PBMEffects.ELIXIR_UNSTOPPABLE));
    public static final RegistryObject<Item> ELIXIR_2 = ITEMS.register("elixir_2", () -> new ElixirItem(PBMEffects.ELIXIR_IMMUNITY));
    public static final RegistryObject<Item> ELIXIR_3 = ITEMS.register("elixir_3", () -> new ElixirItem(PBMEffects.ELIXIR_PHOENIX));
    public static final RegistryObject<Item> ELIXIR_4 = ITEMS.register("elixir_4", () -> new ElixirItem(PBMEffects.ELIXIR_BLOOD));
    public static final RegistryObject<Item> ELIXIR_5 = ITEMS.register("elixir_5", () -> new ElixirItem(PBMEffects.ELIXIR_PURIFICATION));
    public static final RegistryObject<Item> ELIXIR_6 = ITEMS.register("elixir_6", () -> new ElixirItem(PBMEffects.ELIXIR_SANCTITY));
    public static final RegistryObject<Item> ELIXIR_7 = ITEMS.register("elixir_7", () -> new ElixirItem(PBMEffects.ELIXIR_UNITY));
    public static final RegistryObject<Item> ELIXIR_8 = ITEMS.register("elixir_8", () -> new ConcentrateItem(Concentrate.FLAME));
    public static final RegistryObject<Item> ELIXIR_9 = ITEMS.register("elixir_9", () -> new ConcentrateItem(Concentrate.POISON));
    public static final RegistryObject<Item> ELIXIR_10 = ITEMS.register("elixir_10", () -> new ElixirItem(PBMEffects.ELIXIR_FATE));
    public static final RegistryObject<Item> ELIXIR_11 = ITEMS.register("elixir_11", () -> new ElixirItem(PBMEffects.ELIXIR_BLACK_SEA));
    public static final RegistryObject<Item> ELIXIR_12 = ITEMS.register("elixir_12", () -> new ElixirItem(PBMEffects.ELIXIR_GRAVITY));
    public static final RegistryObject<Item> ELIXIR_13 = ITEMS.register("elixir_13", () -> new ConcentrateItem(Concentrate.ACID));
    public static final RegistryObject<Item> ELIXIR_14 = ITEMS.register("elixir_14", () -> new ConcentrateItem(Concentrate.INFECTION));
    public static final RegistryObject<Item> ELIXIR_15 = ITEMS.register("elixir_15", () -> new ElixirItem(PBMEffects.ELIXIR_TITAN));
    public static final RegistryObject<Item> ELIXIR_16 = ITEMS.register("elixir_16", () -> new ConcentrateItem(Concentrate.BLIGHT));
    public static final RegistryObject<Item> ELIXIR_17 = ITEMS.register("elixir_17", () -> new ElixirItem(PBMEffects.ELIXIR_SHADOWS));
    public static final RegistryObject<Item> ELIXIR_18 = ITEMS.register("elixir_18", () -> new ElixirItem(PBMEffects.ELIXIR_NORTH));

    public static final RegistryObject<Item> ALCHEMY_MIXER = registerBlockItem("alchemy_mixer", PBMBlocks.ALCHEMY_MIXER);
    public static final RegistryObject<Item> PLANT_INCUBATOR = registerBlockItem("plant_incubator", PBMBlocks.PLANT_INCUBATOR);
    public static final RegistryObject<Item> UPGRADED_PLANT_INCUBATOR = registerBlockItem("upgraded_plant_incubator", PBMBlocks.UPGRADED_PLANT_INCUBATOR);
    public static final RegistryObject<Item> ALCHEMISTS_MONOCLE = ITEMS.register("alchemists_monocle", AlchemistsMonocleItem::create);
    public static final RegistryObject<Item> ALCHEMY_BOOK = ITEMS.register("alchemy_book", AlchemyBookItem::new);
    public static final RegistryObject<Item> ALCHEMY_DUST = registerSimpleItem("alchemy_dust");
    public static final RegistryObject<Item> PHILOSOPHER_STONE = ITEMS.register("philosopher_stone", PhilosopherStoneItem::new);

    public static final RegistryObject<Item> CRIMSON_ORCHID = registerBlockItem("crimson_orchid", PBMBlocks.CRIMSON_ORCHID);
    public static final RegistryObject<Item> COPPER_STARFLOWER = registerBlockItem("copper_starflower", PBMBlocks.COPPER_STARFLOWER);
    public static final RegistryObject<Item> DUSK_CORNFLOWER = registerBlockItem("dusk_cornflower", PBMBlocks.DUSK_CORNFLOWER);
    public static final RegistryObject<Item> SUNBLOOM = registerBlockItem("sunbloom", PBMBlocks.SUNBLOOM);
    public static final RegistryObject<Item> PINK_HEATHER = registerSimpleItem("pink_heather");
    public static final RegistryObject<Item> CREAM_PRIMROSE = registerBlockItem("cream_primrose", PBMBlocks.CREAM_PRIMROSE);
    public static final RegistryObject<Item> FROSTBLOOM = registerBlockItem("frostbloom", PBMBlocks.FROSTBLOOM);
    public static final RegistryObject<Item> AZURE_PRIMROSE = registerBlockItem("azure_primrose", PBMBlocks.AZURE_PRIMROSE);
    public static final RegistryObject<Item> SCARLET_POPPY = registerBlockItem("scarlet_poppy", PBMBlocks.SCARLET_POPPY);
    public static final RegistryObject<Item> CORAL_ROSE = registerBlockItem("coral_rose", PBMBlocks.CORAL_ROSE);
    public static final RegistryObject<Item> SNOWBELL = registerBlockItem("snowbell", PBMBlocks.SNOWBELL);
    public static final RegistryObject<Item> MOON_VIOLET = registerBlockItem("moon_violet", PBMBlocks.MOON_VIOLET);
    public static final RegistryObject<Item> AMBER_CHAMOMILE = registerBlockItem("amber_chamomile", PBMBlocks.AMBER_CHAMOMILE);
    public static final RegistryObject<Item> MINT_LAMIUM = registerBlockItem("mint_lamium", PBMBlocks.MINT_LAMIUM);
    public static final RegistryObject<Item> DAWN_LILYPAD = ITEMS.register("dawn_lilypad",
            () -> new PlaceOnWaterBlockItem(PBMBlocks.DAWN_LILYPAD.get(), new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST_THISTLE = registerBlockItem("amethyst_thistle", PBMBlocks.AMETHYST_THISTLE);
    public static final RegistryObject<Item> FIRE_LILY = registerBlockItem("fire_lily", PBMBlocks.FIRE_LILY);

    public static final RegistryObject<Item> LEAF_01 = registerSimpleItem("leaf_01");
    public static final RegistryObject<Item> STAR_GRASS = registerBlockItem("star_grass", PBMBlocks.STAR_GRASS);
    public static final RegistryObject<Item> LEAF_03 = registerBlockItem("leaf_03", PBMBlocks.CLOVER);
    public static final RegistryObject<Item> MEADOWCURL = registerBlockItem("meadowcurl", PBMBlocks.MEADOWCURL);
    public static final RegistryObject<Item> GOLDLEAF = registerBlockItem("goldleaf", PBMBlocks.GOLDLEAF);
    public static final RegistryObject<Item> SICKLELEAF = registerBlockItem("sickleleaf", PBMBlocks.SICKLELEAF);
    public static final RegistryObject<Item> COMB_FERN = registerBlockItem("comb_fern", PBMBlocks.COMB_FERN);
    public static final RegistryObject<Item> RAYLEAF = registerBlockItem("rayleaf", PBMBlocks.RAYLEAF);

    private PBMItems() {
    }

    private static RegistryObject<Item> registerSimpleItem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> registerBlockItem(String id, RegistryObject<Block> block) {
        return ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    @SubscribeEvent
    public static void remapHerbItems(MissingMappingsEvent event) {
        for (MissingMappingsEvent.Mapping<Item> mapping : event.getMappings(ForgeRegistries.Keys.ITEMS, ProjectBabylonMaterials.MODID)) {
            switch (mapping.getKey().getPath()) {
                case "leaf_04" -> mapping.remap(MEADOWCURL.get());
                case "leaf_06" -> mapping.remap(SICKLELEAF.get());
                case "leaf_07" -> mapping.remap(COMB_FERN.get());
                case "leaf_08" -> mapping.remap(RAYLEAF.get());
            }
        }
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
