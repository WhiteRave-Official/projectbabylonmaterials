package com.rave.projectbabylonmaterials.handler;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.compat.ElixirPartyCompat;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID)
public final class ElixirCombatEvents {
    private ElixirCombatEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffect(MobEffectEvent.Applicable event) {
        var type = event.getEffectInstance().getEffect();
        if (((type == MobEffects.POISON || type == MobEffects.WITHER) && event.getEntity().hasEffect(PBMEffects.ELIXIR_IMMUNITY.get()))
                || (event.getEntity().hasEffect(PBMEffects.ELIXIR_NORTH.get()) && isNorthernDebuff(type))) {
            event.setResult(Event.Result.DENY);
        }
    }

    public static boolean isNorthernDebuff(MobEffect effect) {
        return effect == PBMEffects.FROZEN.get()
                || (ModList.get().isLoaded("irons_spellbooks") && Spellbooks.isChilled(effect));
    }

    private static final class Spellbooks {
        private static boolean isChilled(MobEffect effect) {
            return effect == MobEffectRegistry.CHILLED.get();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(LivingAttackEvent event) {
        var target = event.getEntity();
        var source = event.getSource();
        if ((source.is(DamageTypes.WITHER) && target.hasEffect(PBMEffects.ELIXIR_IMMUNITY.get()))
                || (source.is(DamageTypeTags.IS_FALL) && target.hasEffect(PBMEffects.ELIXIR_GRAVITY.get()))
                || (!target.level().isClientSide() && target.hasEffect(PBMEffects.ELIXIR_SHADOWS.get())
                && event.getAmount() > 0.0F && source.getEntity() != target
                && (source.getEntity() instanceof LivingEntity || source.is(DamageTypeTags.IS_PROJECTILE))
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && target.getRandom().nextFloat() < 0.20F)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity().hasEffect(PBMEffects.ELIXIR_GRAVITY.get())) {
            event.setDamageMultiplier(0.0F);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        var source = event.getSource();
        if (event.getEntity().level().isClientSide() || source.is(ElixirPartyCompat.SHARED_DAMAGE)
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        float amount = event.getAmount();
        if (source.getEntity() instanceof LivingEntity attacker) {
            amount *= waterDamageMultiplier(attacker);
            if (attacker.hasEffect(PBMEffects.ELIXIR_GRAVITY.get()) && isJumpAttack(attacker, event)) {
                amount *= 1.15F;
            }
        }
        if (event.getEntity().hasEffect(PBMEffects.ELIXIR_TITAN.get())) {
            amount *= 0.70F;
        }
        event.setAmount(amount);
    }

    public static float waterDamageMultiplier(LivingEntity attacker) {
        return attacker != null && attacker.isInWater() && attacker.hasEffect(PBMEffects.ELIXIR_BLACK_SEA.get()) ? 1.15F : 1.0F;
    }

    private static boolean isJumpAttack(LivingEntity attacker, LivingHurtEvent event) {
        var source = event.getSource();
        if (!(attacker instanceof Player player) || source.getDirectEntity() != attacker) {
            return false;
        }
        if (ModList.get().isLoaded("epicfight") && EpicFightJumpAttack.isEpicFight(source)) {
            return EpicFightJumpAttack.matches(player, source);
        }
        return source.is(DamageTypes.PLAYER_ATTACK) && !player.onGround() && !player.isInWater() && !player.onClimbable()
                && !player.isPassenger() && !player.getAbilities().flying && !player.isFallFlying();
    }

    private static final class EpicFightJumpAttack {
        private static boolean isEpicFight(DamageSource source) {
            return source instanceof EpicFightDamageSource;
        }

        private static boolean matches(Player player, DamageSource source) {
            if (!(source instanceof EpicFightDamageSource epicFight) || epicFight.getAnimation() == null) {
                return false;
            }
            var patch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
            if (patch == null) {
                return false;
            }
            var animations = patch.getHoldingItemCapability(InteractionHand.MAIN_HAND).getAutoAttackMotion(patch);
            return animations != null && !animations.isEmpty()
                    && epicFight.getAnimation().equals(animations.get(animations.size() - 1));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDamage(LivingDamageEvent event) {
        var source = event.getSource();
        if (event.getAmount() > 0.0F && Float.isFinite(event.getAmount()) && event.getEntity() instanceof ServerPlayer player
                && player.hasEffect(PBMEffects.ELIXIR_UNITY.get()) && !source.is(ElixirPartyCompat.SHARED_DAMAGE)
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setAmount(ElixirPartyCompat.share(player, event.getAmount()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        var entity = event.getEntity();
        if (!entity.level().isClientSide() && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && entity.removeEffect(PBMEffects.ELIXIR_PHOENIX.get())) {
            entity.setHealth(entity.getMaxHealth() * 0.30F);
            event.setCanceled(true);
        }
    }
}
