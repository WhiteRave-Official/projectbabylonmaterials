package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.IssSpellTooltip;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.util.TooltipsUtils", remap = false)
public abstract class IssSpellTooltipMixin {
    @Redirect(method = {"formatActiveSpellTooltip", "formatScrollTooltip"}, at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getUniqueInfo(ILnet/minecraft/world/entity/LivingEntity;)Ljava/util/List;", remap = false), remap = false)
    private static List<MutableComponent> pbm$damage(AbstractSpell spell, int level, LivingEntity caster) {
        return IssSpellTooltip.info(spell, level, caster);
    }
}
