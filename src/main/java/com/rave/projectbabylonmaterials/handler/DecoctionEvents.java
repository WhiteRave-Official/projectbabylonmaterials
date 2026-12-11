package com.rave.projectbabylonmaterials.handler;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.combat.EnchantmentRebalanceHelper;
import com.rave.projectbabylonmaterials.effect.DecoctionEffect;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID)
public final class DecoctionEvents {
    private static final String XP_REMAINDER = "project_babylon_materials:clarity_xp_remainder";
    private static final String XP_FRACTION = "project_babylon_materials:clarity_xp_remainder_fraction";
    private static final double GRAVITY = 0.08D;
    private static final double DRAG = (double) 0.98F;
    private static final double TERMINAL_SPEED = GRAVITY * DRAG / (1.0D - DRAG);

    private DecoctionEvents() {
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        LivingEntity entity = event.getEntity();
        float potency = DecoctionEffect.potency(entity, PBMEffects.DECOCTION_BOUNCE.get());
        if (potency == 0.0F) {
            return;
        }
        Vec3 motion = entity.getDeltaMovement();
        if (motion.y <= 0.0D || !Double.isFinite(motion.y)) {
            return;
        }
        double targetHeight = jumpHeight(motion.y) + 2.0D * potency;
        double lower = motion.y;
        double upper = lower + 2.0D;
        for (int i = 0; i < 16; i++) {
            double mid = (lower + upper) * 0.5D;
            if (jumpHeight(mid) < targetHeight) {
                lower = mid;
            } else {
                upper = mid;
            }
        }
        entity.setDeltaMovement(motion.x, upper, motion.z);
    }

    private static double jumpHeight(double velocity) {
        double ticks = Math.ceil(Math.log(TERMINAL_SPEED / (velocity + TERMINAL_SPEED)) / Math.log(DRAG));
        return (velocity + TERMINAL_SPEED) * (1.0D - Math.pow(DRAG, ticks)) / (1.0D - DRAG) - TERMINAL_SPEED * ticks;
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        float potency = DecoctionEffect.potency(event.getEntity(), PBMEffects.DECOCTION_BOUNCE.get());
        if (potency > 0.0F) {
            event.setDamageMultiplier(event.getDamageMultiplier() * (1.0F - 0.50F * potency));
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!event.getEntity().level().isClientSide && event.getSource().getEntity() instanceof LivingEntity attacker
                && EnchantmentRebalanceHelper.isPhysicalDamage(event.getSource())) {
            float potency = DecoctionEffect.potency(attacker, PBMEffects.DECOCTION_STRENGTH.get());
            event.setAmount(event.getAmount() * (1.0F + 0.08F * potency));
        }
    }

    @SubscribeEvent
    public static void onKnockback(LivingKnockBackEvent event) {
        if (DecoctionEffect.potency(event.getEntity(), PBMEffects.DECOCTION_MIGHT.get()) == 1.0F) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onExperience(PlayerXpEvent.XpChange event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0) {
            return;
        }
        int potency = Math.round(100.0F * DecoctionEffect.potency(player, PBMEffects.DECOCTION_CLARITY.get()));
        if (potency == 0) {
            return;
        }
        var data = player.getPersistentData();
        int saved = data.contains(XP_FRACTION) ? data.getInt(XP_FRACTION) : 100 * (data.getInt(XP_REMAINDER) & 3);
        long credit = (long) event.getAmount() * potency + saved;
        data.putInt(XP_FRACTION, (int) (credit % 400));
        event.setAmount((int) Math.min(Integer.MAX_VALUE, event.getAmount() + credit / 400));
    }
}
