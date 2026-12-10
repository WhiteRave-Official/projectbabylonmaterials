package com.rave.projectbabylonmaterials.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rave.projectbabylonmaterials.block.custom.WorkshopBlock;
import com.rave.projectbabylonmaterials.block.entity.WorkshopBlockEntity;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public final class WorkshopItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final double VALVE_MOUNT_OFFSET = 7.0 / 16.0;
    private final WorkshopBlockEntity modelEntity;
    private final GeoBlockRenderer<WorkshopBlockEntity> renderer = new GeoBlockRenderer<>(new WorkshopModel());

    private WorkshopItemRenderer(Block block) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        BlockState state = block.defaultBlockState();
        if (block instanceof WorkshopBlock.Valve) {
            state = state.setValue(WorkshopBlock.FACING, Direction.NORTH);
        }
        modelEntity = new WorkshopBlockEntity(BlockPos.ZERO, state);
    }

    public static IClientItemExtensions extension(Supplier<Block> block) {
        return new IClientItemExtensions() {
            private WorkshopItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new WorkshopItemRenderer(block.get());
                }
                return renderer;
            }
        };
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource buffers, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        if (modelEntity.getBlockState().hasProperty(WorkshopBlock.Valve.ACTIVE)) {
            poseStack.translate(0, 0, -VALVE_MOUNT_OFFSET);
        }
        renderer.render(modelEntity, Minecraft.getInstance().getFrameTime(), poseStack, buffers, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
