package com.rave.projectbabylonmaterials.client.effect;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID, value = Dist.CLIENT)
public final class MiningDecoctionOutline {
    private static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "detectable_ores"));
    private static final int RANGE = 16;
    private static final double MAX_DISTANCE_SQUARED = RANGE * RANGE;
    static final RenderType OUTLINE = OreLines.noDepth();
    private static final List<BlockPos> NEARBY = new ArrayList<>();
    private static ClientLevel scannedLevel;
    private static BlockPos scannedOrigin;
    private static long nextScan;

    private MiningDecoctionOutline() {
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        ClientLevel level = client.level;
        var player = client.player;
        if (level == null || player == null || !player.hasEffect(PBMEffects.DECOCTION_MINER.get())) {
            NEARBY.clear();
            scannedLevel = null;
            scannedOrigin = null;
            return;
        }

        BlockPos origin = player.blockPosition();
        long tick = level.getGameTime();
        if (level != scannedLevel || scannedOrigin == null || tick >= nextScan || scannedOrigin.distSqr(origin) >= 9.0D) {
            NearbyBlockSearch.collect(level, origin, RANGE, MiningDecoctionOutline::isOre, NEARBY);
            scannedLevel = level;
            scannedOrigin = origin;
            nextScan = tick + 20;
        }
    }

    private static boolean isOre(BlockState state) {
        return state.is(ORES);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || NEARBY.isEmpty()) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || client.level != scannedLevel || !player.hasEffect(PBMEffects.DECOCTION_MINER.get())) {
            return;
        }
        var camera = event.getCamera().getPosition();
        var buffer = client.renderBuffers().bufferSource();
        var vertices = buffer.getBuffer(OUTLINE);
        for (BlockPos pos : NEARBY) {
            if (pos.distToCenterSqr(player.getX(), player.getY(), player.getZ()) > MAX_DISTANCE_SQUARED) {
                continue;
            }
            double x = pos.getX() - camera.x;
            double y = pos.getY() - camera.y;
            double z = pos.getZ() - camera.z;
            LevelRenderer.renderLineBox(event.getPoseStack(), vertices, x, y, z, x + 1.0D, y + 1.0D, z + 1.0D,
                    0.30F, 0.90F, 0.72F, 0.72F);
        }
        buffer.endBatch(OUTLINE);
    }

    private abstract static class OreLines extends RenderType {
        private OreLines(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean affectsCrumbling,
                         boolean sortOnUpload, Runnable setup, Runnable clear) {
            super(name, format, mode, size, affectsCrumbling, sortOnUpload, setup, clear);
        }

        private static RenderType noDepth() {
            return create("pbm_ore_outline", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 256, false, false,
                    CompositeState.builder()
                            .setShaderState(RENDERTYPE_LINES_SHADER)
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .setDepthTestState(NO_DEPTH_TEST)
                            .setWriteMaskState(COLOR_WRITE)
                            .setCullState(NO_CULL)
                            .setOutputState(ITEM_ENTITY_TARGET)
                            .createCompositeState(false));
        }
    }
}
