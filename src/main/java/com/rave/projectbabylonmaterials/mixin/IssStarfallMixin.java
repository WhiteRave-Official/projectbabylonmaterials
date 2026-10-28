package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.IssSpellBalance;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.spells.ender.StarfallSpell", remap = false)
public abstract class IssStarfallMixin {
    @Redirect(method = "onServerCastTick", at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/api/magic/MagicData;getCastDurationRemaining()I", remap = false), remap = false)
    private int pbm$firstPulse(MagicData data) {
        int remaining = data.getCastDurationRemaining();
        return remaining == data.getCastDuration() - 1 ? remaining + 2 : remaining;
    }

    @ModifyConstant(method = "onServerCastTick", constant = @Constant(intValue = 4), remap = false)
    private int pbm$interval(int original) {
        return IssSpellBalance.STARFALL_INTERVAL;
    }
}
