package com.rave.projectbabylonmaterials.mixin;

import com.rave.projectbabylonmaterials.compat.DecoctionSpellEvents;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.api.spells.AbstractSpell", remap = false)
public abstract class IssDecoctionCastMixin {
    @Redirect(method = "castSpell", at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;onCast(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V"))
    private void pbm$trackDecoctionCast(AbstractSpell spell, Level level, int spellLevel, LivingEntity caster,
                                       CastSource source, MagicData magic) {
        DecoctionSpellEvents.duringCast((ServerPlayer) caster, spell, () -> spell.onCast(level, spellLevel, caster, source, magic));
    }
}
