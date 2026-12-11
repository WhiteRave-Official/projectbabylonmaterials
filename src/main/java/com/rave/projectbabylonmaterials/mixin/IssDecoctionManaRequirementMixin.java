package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.compat.DecoctionSpellEvents;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.api.spells.AbstractSpell", remap = false)
public abstract class IssDecoctionManaRequirementMixin {
    @Redirect(method = "canBeCastedBy", at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I"))
    private int pbm$discountManaRequirement(AbstractSpell spell, int level, int requestedLevel, CastSource source,
                                            MagicData magic, Player player) {
        return source.consumesMana() ? DecoctionSpellEvents.manaCost(player, spell.getManaCost(level)) : spell.getManaCost(level);
    }
}
