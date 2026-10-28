package com.rave.projectbabylonmaterials.handler;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.combat.IssSpellCombat;
import io.redspace.ironsspellbooks.entity.spells.blood_needle.BloodNeedle;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import io.redspace.ironsspellbooks.entity.spells.firefly_swarm.FireflySwarmProjectile;
import io.redspace.ironsspellbooks.entity.spells.wall_of_fire.WallOfFireEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

public final class IssSpellBalanceEvents {
    private IssSpellBalanceEvents() { }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide || event.isCanceled()) return;
        float original = event.getAmount();
        event.setAmount(IssSpellCombat.adjust(event.getEntity(), event.getSource(), original));
        if (event.getSource().getDirectEntity() instanceof BloodNeedle needle && ProjectBabylonMaterials.LOGGER.isDebugEnabled()) {
            ProjectBabylonMaterials.LOGGER.debug("NEEDLE_HURT tick={} hit={} needle={} target={} projectile={} input={} balanced={} health={}",
                    event.getEntity().level().getGameTime(), System.identityHashCode(event.getSource()), needle.getId(),
                    event.getEntity().getId(), needle.getDamage(), original, event.getAmount(), event.getEntity().getHealth());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent event) {
        if (!event.getEntity().level().isClientSide && !event.isCanceled()
                && event.getSource().getDirectEntity() instanceof BloodNeedle needle && ProjectBabylonMaterials.LOGGER.isDebugEnabled()) {
            ProjectBabylonMaterials.LOGGER.debug("NEEDLE_DAMAGE tick={} hit={} needle={} target={} amount={} health={}",
                    event.getEntity().level().getGameTime(), System.identityHashCode(event.getSource()), needle.getId(),
                    event.getEntity().getId(), event.getAmount(), event.getEntity().getHealth());
        }
    }

    @SubscribeEvent
    public static void spawn(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide) return;
        Entity entity = event.getEntity();
        var type = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (type == null || !"irons_spellbooks".equals(type.getNamespace())) return;
        Entity owner = entity instanceof Projectile projectile ? projectile.getOwner()
                : entity instanceof IMagicSummon summon ? summon.getSummoner()
                : entity instanceof FireflySwarmProjectile swarm ? swarm.getOwner()
                : entity instanceof WallOfFireEntity wall ? wall.getOwner() : null;
        if (owner != null) IssSpellCombat.snapshot(entity, owner);
    }
}
