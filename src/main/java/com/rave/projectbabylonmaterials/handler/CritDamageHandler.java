package com.rave.projectbabylonmaterials.handler;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.init.PBAttributes;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import com.rave.projectbabylonmaterials.network.PBNetwork;
import com.rave.projectbabylonmaterials.network.client.ClientboundCritEffectPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;

public final class CritDamageHandler {
    private static final String LAST_CRIT_TICK_KEY = "project_babylon_materials.last_crit_tick";
    private static final String LAST_CRIT_TARGET_KEY = "project_babylon_materials.last_crit_target";
    private static final String LAST_CRIT_PENDING_KEY = "project_babylon_materials.last_crit_pending";
    private static final String LAST_CRIT_DAMAGE_KEY = "project_babylon_materials.last_crit_damage";
    private static final float CRIT_RESISTANCE_MULTIPLIER = 0.5F;

    private CritDamageHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(LivingDamageEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0.0F || event.getEntity().level().isClientSide) {
            return;
        }

        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }

        double critChance = getAttributeValueSafely(attacker, PBAttributes.CRIT_CHANCE.get());
        if (critChance <= 0.0D) {
            return;
        }

        if (attacker.getRandom().nextDouble() >= critChance) {
            return;
        }

        double critDamage = getAttributeValueSafely(attacker, PBAttributes.CRIT_DAMAGE.get());
        if (critDamage <= 0.0D) {
            return;
        }

        float originalDamage = event.getAmount();
        float finalDamage = (float) (originalDamage * (1.0D + critDamage));
        if (event.getEntity().hasEffect(PBMEffects.CRIT_RESISTANCE.get())) {
            finalDamage *= CRIT_RESISTANCE_MULTIPLIER;
        }

        event.setAmount(finalDamage);
        if (ProjectBabylonMaterials.LOGGER.isDebugEnabled()) {
            ProjectBabylonMaterials.LOGGER.debug("CRITICAL_DAMAGE tick={} source={} hit={} attacker={} target={} direct={} before={} chance={} bonus={} after={}",
                    attacker.level().getGameTime(), event.getSource().getMsgId(), System.identityHashCode(event.getSource()),
                    attacker.getId(), event.getEntity().getId(), event.getSource().getDirectEntity(),
                    originalDamage, critChance, critDamage, finalDamage);
        }
        markCriticalHit(attacker, event.getEntity(), finalDamage);
        spawnCritFeedback(event.getEntity(), attacker);
    }

    private static void markCriticalHit(LivingEntity attacker, LivingEntity target, float finalDamage) {
        attacker.getPersistentData().putLong(LAST_CRIT_TICK_KEY, attacker.level().getGameTime());
        attacker.getPersistentData().putUUID(LAST_CRIT_TARGET_KEY, target.getUUID());
        attacker.getPersistentData().putBoolean(LAST_CRIT_PENDING_KEY, true);
        attacker.getPersistentData().putFloat(LAST_CRIT_DAMAGE_KEY, finalDamage);
    }

    private static void spawnCritFeedback(LivingEntity target, LivingEntity attacker) {
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        double x = target.getX();
        double y = target.getY() + target.getBbHeight() * 0.65D;
        double z = target.getZ();
        serverLevel.sendParticles(ParticleTypes.CRIT, x, y, z, 14, 0.3D, 0.4D, 0.3D, 0.15D);

        double popupX = x + (target.getRandom().nextDouble() - 0.5D) * 0.6D;
        double popupY = target.getY() + target.getBbHeight() + 0.45D;
        double popupZ = z + (target.getRandom().nextDouble() - 0.5D) * 0.6D;
        ClientboundCritEffectPacket packet = new ClientboundCritEffectPacket(popupX, popupY, popupZ);
        PBNetwork.CHANNEL.send(PacketDistributor.NEAR.with(
                PacketDistributor.TargetPoint.p(popupX, popupY, popupZ, 32.0D, serverLevel.dimension())
        ), packet);
    }

    private static double getAttributeValueSafely(LivingEntity entity, net.minecraft.world.entity.ai.attributes.Attribute attribute) {
        try {
            return entity.getAttributeValue(attribute);
        } catch (IllegalArgumentException ignored) {
            return 0.0D;
        }
    }
}
