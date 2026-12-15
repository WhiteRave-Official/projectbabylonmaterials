package com.rave.projectbabylonmaterials.init;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.block.custom.AlchemyMixerBlock;
import com.rave.projectbabylonmaterials.block.custom.CharovarBlock;
import com.rave.projectbabylonmaterials.block.custom.CobaltFurnaceBlock;
import com.rave.projectbabylonmaterials.block.custom.DecoctionLightBlock;
import com.rave.projectbabylonmaterials.block.custom.JarBlock;
import com.rave.projectbabylonmaterials.block.custom.MagicalInfuserBlock;
import com.rave.projectbabylonmaterials.block.custom.PlantIncubatorBlock;
import com.rave.projectbabylonmaterials.block.custom.WorkshopBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class PBMBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ProjectBabylonMaterials.MODID);

    public static final RegistryObject<Block> DECOCTION_LIGHT = BLOCKS.register("decoction_light",
            () -> new DecoctionLightBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion()
                    .replaceable().noLootTable().lightLevel(state -> 12).pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<Block> DRAGONSTEEL_BLOCK = BLOCKS.register("dragonsteel_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> ETHEREAL_BLOCK = BLOCKS.register("ethereal_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(4.0F, 5.0F)
                    .sound(SoundType.AMETHYST)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> EVERFROST_BLOCK = BLOCKS.register("everfrost_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(4.0F, 5.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> INFUSED_GOLD_BLOCK = BLOCKS.register("infused_gold_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> STEEL_BLOCK = BLOCKS.register("steel_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(1.0F, 3.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> MAGICAL_ICE_DEEPSLATE_ORE = BLOCKS.register("magical_ice_deepslate_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIAMOND)
                    .strength(1.0F, 3.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> DIAMOND_INGOT_BLOCK = BLOCKS.register("diamond_ingot_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIAMOND)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> RUBY_BLOCK = BLOCKS.register("ruby_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> RUBY_ORE = BLOCKS.register("ruby_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 3.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> RUBY_DEEPSLATE_ORE = BLOCKS.register("ruby_deepslate_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .sound(SoundType.DEEPSLATE)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> COBALT_BLOCK = BLOCKS.register("cobalt_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> COBALT_ORE = BLOCKS.register("cobalt_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 3.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> DEEPSLATE_COBALT_ORE = BLOCKS.register("deepslate_cobalt_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .sound(SoundType.DEEPSLATE)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> MAGICAL_INFUSER_BLOCK = BLOCKS.register("magical_infuser_block",
            () -> new MagicalInfuserBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(3.0F, 6.0F)
                    .noOcclusion()
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> COBALT_FURNACE = BLOCKS.register("cobalt_furnace",
            () -> new CobaltFurnaceBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(CobaltFurnaceBlock.LIT) ? 13 : 0)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> CHAROVAR = BLOCKS.register("charovar",
            () -> new CharovarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(2.0F).sound(SoundType.METAL).noOcclusion(), 5));

    public static final RegistryObject<Block> UPGRADED_CHAROVAR = BLOCKS.register("upgraded_charovar",
            () -> new CharovarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(2.0F).sound(SoundType.METAL).noOcclusion(), 8));

    public static final RegistryObject<Block> VALVE = BLOCKS.register("valve",
            () -> new WorkshopBlock.Valve(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(1.0F).sound(SoundType.METAL).noOcclusion()));

    public static final RegistryObject<Block> JAR = BLOCKS.register("jar",
            () -> new JarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE)
                    .strength(0.3F).sound(SoundType.GLASS).noOcclusion()));

    public static final RegistryObject<Block> ALCHEMY_MIXER = BLOCKS.register("alchemy_mixer",
            () -> new AlchemyMixerBlock(BlockBehaviour.Properties.copy(MAGICAL_INFUSER_BLOCK.get())
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> state.getValue(MagicalInfuserBlock.LIT) ? 10 : 0)));

    public static final RegistryObject<Block> PLANT_INCUBATOR = BLOCKS.register("plant_incubator",
            () -> new PlantIncubatorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(2.0F).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.BLOCK), false));

    public static final RegistryObject<Block> UPGRADED_PLANT_INCUBATOR = BLOCKS.register("upgraded_plant_incubator",
            () -> new PlantIncubatorBlock(BlockBehaviour.Properties.copy(PLANT_INCUBATOR.get()), true));

    public static final RegistryObject<Block> CRIMSON_ORCHID = registerFlower("crimson_orchid");
    public static final RegistryObject<Block> COPPER_STARFLOWER = registerFlower("copper_starflower");
    public static final RegistryObject<Block> SUNBLOOM = registerFlower("sunbloom");
    public static final RegistryObject<Block> AZURE_PRIMROSE = registerFlower("azure_primrose");
    public static final RegistryObject<Block> CORAL_ROSE = registerFlower("coral_rose");
    public static final RegistryObject<Block> SNOWBELL = registerFlower("snowbell");
    public static final RegistryObject<Block> AMBER_CHAMOMILE = registerFlower("amber_chamomile");
    public static final RegistryObject<Block> MINT_LAMIUM = registerFlower("mint_lamium");
    public static final RegistryObject<Block> DAWN_LILYPAD = BLOCKS.register("dawn_lilypad",
            () -> new WaterlilyBlock(BlockBehaviour.Properties.copy(Blocks.LILY_PAD)));
    public static final RegistryObject<Block> AMETHYST_THISTLE = registerFlower("amethyst_thistle");
    public static final RegistryObject<Block> FROSTBLOOM = registerFlower("frostbloom");
    public static final RegistryObject<Block> FIRE_LILY = registerFlower("fire_lily");
    public static final RegistryObject<Block> CREAM_PRIMROSE = registerFlower("cream_primrose");
    public static final RegistryObject<Block> MOON_VIOLET = registerFlower("moon_violet");
    public static final RegistryObject<Block> DUSK_CORNFLOWER = registerFlower("dusk_cornflower");
    public static final RegistryObject<Block> SCARLET_POPPY = registerFlower("scarlet_poppy");

    public static final RegistryObject<Block> STAR_GRASS = registerFlower("star_grass");
    public static final RegistryObject<Block> CLOVER = registerFlower("clover");
    public static final RegistryObject<Block> GOLDLEAF = registerFlower("goldleaf");

    public static final RegistryObject<Block> MEADOWCURL = registerFlower("meadowcurl");
    public static final RegistryObject<Block> SICKLELEAF = registerFlower("sickleleaf");
    public static final RegistryObject<Block> COMB_FERN = registerFlower("comb_fern");
    public static final RegistryObject<Block> RAYLEAF = registerFlower("rayleaf");

    private static RegistryObject<Block> registerFlower(String id) {
        return BLOCKS.register(id, () -> new BushBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT)
                .noCollission().instabreak().sound(SoundType.GRASS).noOcclusion()) {
            private static final VoxelShape OUTLINE = box(3, 0, 3, 13, 14, 13);

            @Override
            public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
                return OUTLINE;
            }
        });
    }

    private PBMBlocks() {
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
