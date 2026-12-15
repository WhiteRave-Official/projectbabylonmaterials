package com.rave.projectbabylonmaterials.handler;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import io.redspace.ironsspellbooks.api.events.SpellHealEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID)
public final class ElixirHealing {
    private static final Map<LivingEntity, LivingEntity> PENDING = new IdentityHashMap<>();
    private static final Deque<Healing> ACTIVE = new ArrayDeque<>();

    private ElixirHealing() {
    }

    public static void credit(LivingEntity caster, LivingEntity target) {
        if (!target.level().isClientSide() && caster.isAlive() && caster.hasEffect(PBMEffects.ELIXIR_SANCTITY.get())) {
            PENDING.put(target, caster);
        }
    }

    public static void begin(LivingEntity target) {
        LivingEntity caster = PENDING.remove(target);
        if (caster != null || !ACTIVE.isEmpty()) {
            ACTIVE.push(new Healing(target, caster, target.getHealth()));
        }
    }

    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        Healing healing = ACTIVE.peek();
        if (healing != null && healing.target() == event.getEntity() && healing.caster() != null) {
            event.setAmount(event.getAmount() * 1.30F);
        }
    }

    public static void finish(LivingEntity target) {
        Healing healing = ACTIVE.peek();
        if (healing == null || healing.target() != target) {
            return;
        }
        ACTIVE.pop();
        float restored = target.getHealth() - healing.healthBefore();
        if (restored > 0.0F && healing.caster() != null && healing.caster() != target && healing.caster().isAlive()) {
            healing.caster().heal(restored * 0.30F);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            PENDING.clear();
            ACTIVE.clear();
        }
    }

    private record Healing(LivingEntity target, LivingEntity caster, float healthBefore) {
    }

    public static final class Spellbooks {
        private Spellbooks() {
        }

        @SubscribeEvent
        public static void onSpellHeal(SpellHealEvent event) {
            credit(event.getEntity(), event.getTargetEntity());
        }
    }
}
