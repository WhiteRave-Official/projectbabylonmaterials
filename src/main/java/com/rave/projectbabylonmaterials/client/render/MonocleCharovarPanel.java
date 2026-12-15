package com.rave.projectbabylonmaterials.client.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.block.custom.CharovarBlock;
import com.rave.projectbabylonmaterials.block.entity.CharovarBlockEntity;
import com.rave.projectbabylonmaterials.item.custom.AlchemistsMonocleItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID, value = Dist.CLIENT)
public final class MonocleCharovarPanel {
    private static final String LABEL = "gui.project_babylon_materials.monocle.";
    private static final int RANGE = 5;
    private static final int ROW_HEIGHT = 10;
    private static final int ICON_SIZE = 9;
    private static final int ICON_GAP = 3;
    private static final MultiBufferSource.BufferSource BUFFERS = MultiBufferSource.immediate(new BufferBuilder(256));
    private static final MultiBufferSource.BufferSource ICONS = MultiBufferSource.immediate(new BufferBuilder(256));
    private static ClientLevel scannedLevel;
    private static BlockPos scannedOrigin;
    private static CharovarBlockEntity nearby;
    private static List<Row> details = List.of();

    private MonocleCharovarPanel() {
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        var client = Minecraft.getInstance();
        var level = client.level;
        var player = client.player;
        if (level == null || player == null || !AlchemistsMonocleItem.isEquipped(player)) {
            scannedLevel = null;
            scannedOrigin = null;
            nearby = null;
            details = List.of();
            return;
        }
        BlockPos origin = player.blockPosition();
        if (level != scannedLevel || !origin.equals(scannedOrigin) || (nearby != null && nearby.isRemoved())
                || level.getGameTime() % 5 == 0) {
            nearby = findNearby(level, player);
            scannedLevel = level;
            scannedOrigin = origin;
        }
        details = nearby == null ? List.of() : describe(client, nearby);
    }

    private static CharovarBlockEntity findNearby(ClientLevel level, Player player) {
        BlockPos origin = player.blockPosition();
        double closest = RANGE * RANGE;
        CharovarBlockEntity result = null;
        for (int x = (origin.getX() - RANGE) >> 4; x <= (origin.getX() + RANGE) >> 4; x++) {
            for (int z = (origin.getZ() - RANGE) >> 4; z <= (origin.getZ() + RANGE) >> 4; z++) {
                var chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) {
                    continue;
                }
                for (var entry : chunk.getBlockEntities().entrySet()) {
                    if (entry.getValue() instanceof CharovarBlockEntity charovar && !charovar.isRemoved()) {
                        double distance = entry.getKey().distToCenterSqr(player.getX(), player.getY(), player.getZ());
                        if (distance <= closest) {
                            closest = distance;
                            result = charovar;
                        }
                    }
                }
            }
        }
        return result;
    }

    private static List<Row> describe(Minecraft client, CharovarBlockEntity charovar) {
        List<Row> lines = new ArrayList<>();
        ItemStack finished = charovar.getFinishedDecoction();
        if (!finished.isEmpty()) {
            lines.add(new Row(finished.getHoverName()));
            lines.add(new Row(Component.translatable(LABEL + "portions", charovar.getRemainingPortions())));
            return lines;
        }
        lines.add(new Row(charovar.getBlockState().getBlock().getName()));
        lines.add(new Row(Component.translatable(LABEL + "water", charovar.getWater(), CharovarBlockEntity.WATER_CAPACITY)));
        if (charovar.getBlockState().getValue(CharovarBlock.BOILING)) {
            lines.add(new Row(Component.translatable(LABEL + "boiling")));
        }
        List<ItemStack> grouped = new ArrayList<>();
        for (ItemStack ingredient : charovar.getIngredients()) {
            boolean matched = false;
            for (ItemStack stack : grouped) {
                if (ItemStack.isSameItemSameTags(stack, ingredient)) {
                    stack.grow(ingredient.getCount());
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                grouped.add(ingredient);
            }
        }
        if (!grouped.isEmpty()) {
            lines.add(new Row(Component.translatable(LABEL + "stirs", charovar.getStirs())));
            for (ItemStack ingredient : grouped) {
                Component label = Component.translatable(LABEL + "ingredient", ingredient.getCount(), ingredient.getHoverName());
                var model = client.getItemRenderer().getModel(ingredient, client.level, null, 0);
                var sprite = model.getParticleIcon();
                int tint = client.getItemColors().getColor(ingredient, 0);
                lines.add(new Row(label, sprite, tint));
            }
        }
        return lines;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || nearby == null || details.isEmpty()) {
            return;
        }
        var client = Minecraft.getInstance();
        var player = client.player;
        BlockPos pos = nearby.getBlockPos();
        if (player == null || nearby.isRemoved() || nearby.getLevel() != client.level || client.options.hideGui
                || pos.distToCenterSqr(player.getX(), player.getY(), player.getZ()) > RANGE * RANGE) {
            return;
        }

        var camera = event.getCamera();
        var pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(pos.getX() + 0.5D - camera.getPosition().x,
                pos.getY() + 1.45D - camera.getPosition().y, pos.getZ() + 0.5D - camera.getPosition().z);
        pose.mulPose(camera.rotation());
        pose.scale(-0.02F, -0.02F, 0.02F);
        var matrix = pose.last().pose();
        Font font = client.font;
        for (int i = 0; i < details.size(); i++) {
            Row row = details.get(i);
            int iconWidth = row.icon() == null ? 0 : ICON_SIZE + ICON_GAP;
            float x = -(font.width(row.label()) + iconWidth) * 0.5F;
            int y = (i - details.size() + 1) * ROW_HEIGHT;
            if (iconWidth > 0) {
                FlatItemIcon.render(ICONS, matrix, row.icon(), row.tint(), x, y + (font.lineHeight - ICON_SIZE) * 0.5F, ICON_SIZE);
            }
            font.drawInBatch(row.label(), x + iconWidth, y, i == 0 ? 0xFFFFCF78 : 0xFFF4EFE4, false, matrix, BUFFERS,
                    Font.DisplayMode.NORMAL, 0xB0131417, LightTexture.FULL_BRIGHT);
        }
        BUFFERS.endBatch();
        ICONS.endBatch();
        pose.popPose();
    }

    private record Row(Component label, TextureAtlasSprite icon, int tint) {
        private Row(Component label) {
            this(label, null, -1);
        }
    }
}
