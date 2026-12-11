package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.compat.DecoctionSpellEvents;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.capabilities.magic.MagicManager", remap = false)
public abstract class IssDecoctionContinuousManaMixin {
    @Redirect(method = "lambda$tick$0", at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I"))
    private int pbm$discountContinuousRequirement(AbstractSpell spell, int level, boolean doManaRegen, Player player) {
        return DecoctionSpellEvents.manaCost(player, spell.getManaCost(level));
    }
}
