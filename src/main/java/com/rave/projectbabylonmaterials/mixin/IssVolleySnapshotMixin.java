package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.combat.IssSpellCombat;
import io.redspace.ironsspellbooks.entity.spells.small_magic_arrow.SmallMagicArrow;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.entity.spells.ArrowVolleyEntity", remap = false)
public abstract class IssVolleySnapshotMixin {
    @Redirect(method = {"tick", "m_8119_"}, at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/entity/spells/small_magic_arrow/SmallMagicArrow;setDamage(F)V", remap = false), remap = false)
    private void pbm$snapshot(SmallMagicArrow arrow, float damage) {
        arrow.setDamage(damage);
        IssSpellCombat.inheritSnapshot((Entity)(Object)this, arrow);
    }
}
