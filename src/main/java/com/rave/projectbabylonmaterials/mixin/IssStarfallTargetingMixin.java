package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.IssSpellBalance;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.spells.ender.StarfallSpell", remap = false)
public abstract class IssStarfallTargetingMixin {
    @ModifyConstant(method = "onServerCastTick", constant = @Constant(intValue = 20), remap = false)
    private int pbm$refreshInterval(int original) {
        return IssSpellBalance.STARFALL_INTERVAL;
    }

    @Redirect(method = "onServerCastTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;", remap = true), remap = false)
    private List<Entity> pbm$nearestTargets(Level level, Entity caster, AABB area, Predicate<Entity> filter) {
        List<Entity> targets = level.getEntities(caster, area,
                target -> target instanceof LivingEntity living && living.isAlive() && !living.isSpectator() && filter.test(target));
        targets.sort(Comparator.comparingDouble((Entity target) -> caster.distanceToSqr(target)).thenComparingInt(Entity::getId));
        return targets.size() > 2 ? targets.subList(0, 2) : targets;
    }

    @Redirect(method = "onServerCastTick", at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/api/util/Utils;raycastForBlock(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/ClipContext$Fluid;)Lnet/minecraft/world/phys/BlockHitResult;", remap = false), remap = false)
    private BlockHitResult pbm$targetPosition(Level level, Vec3 from, Vec3 to, ClipContext.Fluid fluid,
                                             Level castLevel, int spellLevel, LivingEntity caster, MagicData data) {
        if (data != null && data.getAdditionalCastData() instanceof IssStarfallCastDataAccessor access) {
            List<Entity> targets = access.pbm$targets();
            if (!targets.isEmpty()) {
                Entity target = targets.get(0);
                Collections.rotate(targets, -1);
                Vec3 offset = target.getBoundingBox().getCenter().add(1, 0, 0).subtract(from);
                from = from.add(offset);
                to = to.add(offset);
            }
        }
        return Utils.raycastForBlock(level, from, to, fluid);
    }
}
