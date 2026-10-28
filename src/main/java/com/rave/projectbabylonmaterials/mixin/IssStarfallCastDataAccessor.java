package com.rave.projectbabylonmaterials.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.spells.ender.StarfallSpell$StarfallCastData", remap = false)
public interface IssStarfallCastDataAccessor {
    @Accessor("trackedEntities")
    List<Entity> pbm$targets();
}
