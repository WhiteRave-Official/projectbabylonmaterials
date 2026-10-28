package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.IssSpellBalance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.entity.spells.ball_lightning.BallLightning", remap = false)
public abstract class IssBallLightningMixin {
    @ModifyConstant(method = {"tick", "m_8119_"}, constant = @Constant(intValue = 100), remap = false)
    private int pbm$lifetime(int original) {
        return IssSpellBalance.BALL_LIGHTNING_TICKS;
    }

    @ModifyConstant(method = "canHitVictim", constant = @Constant(intValue = 10), remap = false)
    private int pbm$interval(int original) {
        return IssSpellBalance.BALL_LIGHTNING_INTERVAL;
    }
}
