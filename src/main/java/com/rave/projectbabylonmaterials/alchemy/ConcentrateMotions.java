package com.rave.projectbabylonmaterials.alchemy;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

final class ConcentrateMotions {
    private ConcentrateMotions() {
    }

    static boolean canStart(Player player) {
        return !hasEpicFight() || EpicFight.canStart(player);
    }

    static boolean play(Player player, String motion) {
        return hasEpicFight() && EpicFight.play(player, motion);
    }

    static void stopAim(Player player) {
        if (hasEpicFight()) {
            EpicFight.stop(player, "aim");
            EpicFight.stop(player, "aim_idle");
        }
    }

    private static boolean hasEpicFight() {
        return ModList.get().isLoaded("epicfight");
    }

    private static final class EpicFight {
        private static PlayerPatch<?> patch(Player player) {
            return EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
        }

        private static boolean canStart(Player player) {
            var patch = patch(player);
            return patch == null || patch.getEntityState().canUseItem();
        }

        private static boolean play(Player player, String motion) {
            var patch = patch(player);
            var animation = animation(motion);
            if (patch == null || animation == null || AnimationManager.checkNull(animation)) {
                return false;
            }
            patch.playAnimationSynchronized(animation, 0.0F);
            return true;
        }

        private static void stop(Player player, String motion) {
            var patch = patch(player);
            var animation = animation(motion);
            if (patch != null && animation != null && !AnimationManager.checkNull(animation)
                    && patch.getAnimator().getPlayer(animation).isPresent()) {
                patch.stopPlaying(animation);
            }
        }

        private static AnimationManager.AnimationAccessor<? extends StaticAnimation> animation(String motion) {
            return ModList.get().isLoaded("project_babylon_weapons")
                    ? AnimationManager.byKey(ResourceLocation.fromNamespaceAndPath("project_babylon_weapons",
                            "biped/living/concentrat_" + motion))
                    : null;
        }
    }
}
