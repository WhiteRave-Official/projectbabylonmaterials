package com.rave.projectbabylonmaterials.compat;

import com.rave.projectbabylonmaterials.combat.IssSpellCombat;
import com.rave.projectbabylonmaterials.effect.DecoctionEffect;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.LinkedHashSet;
import java.util.UUID;
import java.util.WeakHashMap;

public final class DecoctionSpellEvents {
    private static final String CAST_ID = "project_babylon_materials:decoction_spell_cast";
    private static final int MAX_PENDING_CASTS = 256;
    private static final ThreadLocal<Cast> CURRENT_CAST = new ThreadLocal<>();
    private static final WeakHashMap<ServerPlayer, PlayerCasts> CASTS = new WeakHashMap<>();

    private DecoctionSpellEvents() {
    }

    public static int manaCost(LivingEntity caster, int cost) {
        float potency = DecoctionEffect.potency(caster, PBMEffects.DECOCTION_MAGIC_POWER.get());
        return potency > 0.0F ? Math.round(cost * (1.0F - 0.08F * potency)) : cost;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCast(SpellOnCastEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getCastSource().consumesMana()) {
            int cost = manaCost(player, event.getManaCost());
            if (cost != event.getManaCost()) {
                event.setManaCost(cost);
            }
        }
    }

    @SubscribeEvent
    public static void onPreCast(SpellPreCastEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerCasts casts = CASTS.get(player);
            if (casts != null) {
                casts.channel = null;
                casts.channelSpell = null;
            }
        }
    }

    public static void duringCast(ServerPlayer player, AbstractSpell spell, Runnable action) {
        Cast previous = CURRENT_CAST.get();
        if (player.hasEffect(PBMEffects.DECOCTION_SORCERY.get())) {
            PlayerCasts casts = CASTS.computeIfAbsent(player, ignored -> new PlayerCasts());
            UUID token;
            if (spell.getCastType() == CastType.CONTINUOUS) {
                if (casts.channel == null || !spell.getSpellId().equals(casts.channelSpell)) {
                    casts.channel = casts.open();
                    casts.channelSpell = spell.getSpellId();
                }
                token = casts.channel;
            } else {
                token = casts.open();
            }
            CURRENT_CAST.set(new Cast(player, token));
        } else {
            CURRENT_CAST.remove();
        }
        try {
            action.run();
        } finally {
            if (previous == null) {
                CURRENT_CAST.remove();
            } else {
                CURRENT_CAST.set(previous);
            }
        }
    }

    @SubscribeEvent
    public static void onSpellEntitySpawn(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || event.loadedFromDisk()) {
            return;
        }
        Cast cast = CURRENT_CAST.get();
        Entity entity = event.getEntity();
        if (cast != null && entity != cast.player() && !(entity instanceof net.minecraft.world.entity.player.Player)
                && !entity.getPersistentData().hasUUID(CAST_ID)) {
            entity.getPersistentData().putUUID(CAST_ID, cast.token());
        }
    }

    public static void inheritCast(Entity parent, Entity child) {
        if (parent.getPersistentData().hasUUID(CAST_ID)) {
            child.getPersistentData().putUUID(CAST_ID, parent.getPersistentData().getUUID(CAST_ID));
        }
    }

    @SubscribeEvent
    public static void onFireSpellDamage(LivingHurtEvent event) {
        var source = event.getSource();
        if (event.getEntity().level().isClientSide || source.is(DamageTypeTags.IS_FIRE)
                || !(IssSpellCombat.caster(source.getEntity()) instanceof LivingEntity caster)
                || !caster.hasEffect(PBMEffects.DECOCTION_FIRE_HEART.get())) {
            return;
        }
        var school = source instanceof SpellDamageSource spell ? spell.spell().getSchoolType() : IssSpellCombat.school(source);
        if (school == SchoolRegistry.FIRE.get()) {
            event.setAmount(event.getAmount() * (1.0F + 0.10F * DecoctionEffect.potency(caster, PBMEffects.DECOCTION_FIRE_HEART.get())));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void refundMana(LivingDamageEvent event) {
        var source = event.getSource();
        if (event.getAmount() <= 0.0F || !(IssSpellCombat.caster(source.getEntity()) instanceof ServerPlayer player)
                || player == event.getEntity() || !player.hasEffect(PBMEffects.DECOCTION_SORCERY.get())
                || (!(source instanceof SpellDamageSource) && IssSpellCombat.school(source) == null)) {
            return;
        }
        PlayerCasts casts = CASTS.get(player);
        if (casts == null) {
            return;
        }

        UUID token = null;
        Entity direct = source.getDirectEntity();
        if (direct != null && direct != player && direct.getPersistentData().hasUUID(CAST_ID)) {
            token = direct.getPersistentData().getUUID(CAST_ID);
        } else {
            Cast cast = CURRENT_CAST.get();
            if (cast != null && cast.player() == player) {
                token = cast.token();
            } else if (source instanceof SpellDamageSource spell && spell.spell().getSpellId().equals(casts.channelSpell)) {
                MagicData magic = MagicData.getPlayerMagicData(player);
                if (magic.isCasting() && spell.spell().getSpellId().equals(magic.getCastingSpellId())) {
                    token = casts.channel;
                }
            }
        }
        if (token != null && casts.pending.remove(token)) {
            DecoctionMana.add(player, 5.0F * DecoctionEffect.potency(player, PBMEffects.DECOCTION_SORCERY.get()));
        }
    }

    private record Cast(ServerPlayer player, UUID token) {
    }

    private static final class PlayerCasts {
        private final LinkedHashSet<UUID> pending = new LinkedHashSet<>();
        private UUID channel;
        private String channelSpell;

        private UUID open() {
            if (pending.size() >= MAX_PENDING_CASTS) {
                var iterator = pending.iterator();
                iterator.next();
                iterator.remove();
            }
            UUID token = UUID.randomUUID();
            pending.add(token);
            return token;
        }
    }
}
