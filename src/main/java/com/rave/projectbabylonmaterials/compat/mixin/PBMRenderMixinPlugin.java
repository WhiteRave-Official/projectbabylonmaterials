package com.rave.projectbabylonmaterials.compat.mixin;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class PBMRenderMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) { }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        var mods = FMLLoader.getLoadingModList();
        if (mods != null && mods.getModFileById("project_babylon_rpg") != null
                && (mixinClassName.equals("com.rave.projectbabylonmaterials.mixin.IssDecoctionManaRequirementMixin")
                || mixinClassName.equals("com.rave.projectbabylonmaterials.mixin.IssDecoctionContinuousManaMixin"))) {
            return false;
        }
        String requiredMod = switch (mixinClassName) {
            case "com.rave.projectbabylonmaterials.mixin.IronsHttpProfileMixin" -> "irons_lib";
            case "com.rave.projectbabylonmaterials.fixes.mixin.ironslib.PatreonRequestsMixin" -> "irons_lib";
            case "com.rave.projectbabylonmaterials.mixin.EpicFightHttpProfileMixin",
                 "com.rave.projectbabylonmaterials.mixin.EpicFightElixirStunMixin" -> "epicfight";
            case "com.rave.projectbabylonmaterials.mixin.ResourcefulHttpProfileMixin" -> "resourcefulconfig";
            default -> null;
        };
        if (requiredMod != null) return mods != null && mods.getModFileById(requiredMod) != null;
        if (!"com.rave.projectbabylonmaterials.mixin.ShaderSamplerLocationsMixin".equals(mixinClassName)) return true;
        return mods == null || mods.getModFileById("embeddium") == null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) { }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) { }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) { }
}
