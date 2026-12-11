package com.rave.projectbabylonmaterials.client.effect;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.item.custom.AlchemistsMonocleItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID, value = Dist.CLIENT)
public final class MonoclePlantOutline {
    private static final TagKey<Block> PLANTS = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "monocle_plants"));
    private static final int RANGE = AlchemistsMonocleItem.PLANT_RANGE;
    private static final List<BlockPos> NEARBY = new ArrayList<>();
    private static ClientLevel scannedLevel;
    private static BlockPos scannedOrigin;
    private static long nextScan;

    private MonoclePlantOutline() {
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        var client = Minecraft.getInstance();
        var player = client.player;
        var level = client.level;
        if (level == null || player == null || !AlchemistsMonocleItem.isEquipped(player)) {
            NEARBY.clear();
            scannedLevel = null;
            scannedOrigin = null;
            return;
        }

        BlockPos origin = player.blockPosition();
        long tick = level.getGameTime();
        if (level != scannedLevel || scannedOrigin == null || tick >= nextScan || scannedOrigin.distSqr(origin) >= 9.0D) {
            NearbyBlockSearch.collect(level, origin, RANGE + 3, state -> state.is(PLANTS), NEARBY);
            scannedLevel = level;
            scannedOrigin = origin;
            nextScan = tick + 20;
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || NEARBY.isEmpty()) {
            return;
        }
        var client = Minecraft.getInstance();
        var player = client.player;
        var level = client.level;
        if (level == null || level != scannedLevel || player == null) {
            return;
        }
        var camera = event.getCamera().getPosition();
        var buffers = client.renderBuffers().bufferSource();
        var outline = MiningDecoctionOutline.OUTLINE;
        var vertices = buffers.getBuffer(outline);
        for (BlockPos pos : NEARBY) {
            if (pos.distToCenterSqr(player.getX(), player.getY(), player.getZ()) > RANGE * RANGE) {
                continue;
            }
            var state = level.getBlockState(pos);
            if (!state.is(PLANTS)) {
                continue;
            }
            double x = pos.getX() - camera.x;
            double y = pos.getY() - camera.y;
            double z = pos.getZ() - camera.z;
            var shape = state.getShape(level, pos);
            if (!shape.isEmpty()) {
                LevelRenderer.renderLineBox(event.getPoseStack(), vertices, shape.bounds().move(x, y, z),
                        0.94F, 0.77F, 0.32F, 0.82F);
            }
        }
        buffers.endBatch(outline);
    }
}
