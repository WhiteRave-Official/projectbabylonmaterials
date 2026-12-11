package com.rave.projectbabylonmaterials.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.init.PBMItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.client.render.CuriosLayer;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.compat.CuriosCompat.EpicFightCurioRenderer;
import yesman.epicfight.model.armature.HumanoidArmature;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

public class AlchemistsMonocleRenderer implements ICurioRenderer {
    public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID,
            "item/alchemists_monocle_worn");

    public static void register() {
        CuriosRendererRegistry.register(PBMItems.ALCHEMISTS_MONOCLE.get(), ModList.get().isLoaded("epicfight")
                ? Animated::new : AlchemistsMonocleRenderer::new);
    }

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(
            ItemStack stack, SlotContext slotContext, PoseStack pose, RenderLayerParent<T, M> parent,
            MultiBufferSource buffers, int light, float limbSwing, float limbSwingAmount, float partialTicks,
            float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(parent.getModel() instanceof HeadedModel model) || slotContext.entity().isInvisible()) {
            return;
        }
        pose.pushPose();
        model.getHead().translateAndRotate(pose);
        renderOnHead(stack, pose, buffers, light);
        pose.popPose();
    }

    private static void renderOnHead(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light) {
        var client = Minecraft.getInstance();
        var bakedModel = client.getModelManager().getModel(MODEL);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.0F, 0.0F);
        client.getItemRenderer().render(stack, ItemDisplayContext.NONE, false, pose, buffers, light,
                OverlayTexture.NO_OVERLAY, bakedModel);
    }

    private static final class Animated extends AlchemistsMonocleRenderer implements EpicFightCurioRenderer {
        @Override
        public void draw(ItemStack stack, SlotContext slotContext, LivingEntityPatch<LivingEntity> patch, LivingEntity entity,
                         CuriosLayer<LivingEntity, EntityModel<LivingEntity>> layer, PoseStack pose, MultiBufferSource buffers,
                         int light, OpenMatrix4f[] poses, float limbSwing, float limbSwingAmount, float partialTicks,
                         float ageInTicks) {
            if (entity.isInvisible() || !(patch.getArmature() instanceof HumanoidArmature armature)) {
                return;
            }
            var head = new OpenMatrix4f().scale(new Vec3f(-1.0F, -1.0F, 1.0F))
                    .mulFront(poses[armature.headJoint().getId()]).translate(0.0F, 0.02F, 0.0F);
            pose.pushPose();
            MathUtils.mulStack(pose, head);
            renderOnHead(stack, pose, buffers, light);
            pose.popPose();
        }
    }
}
