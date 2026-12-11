package com.rave.projectbabylonmaterials.combat;

import com.rave.projectbabylonmaterials.compat.DecoctionSpellEvents;
import io.redspace.ironsspellbooks.api.config.SpellConfigManager;
import io.redspace.ironsspellbooks.api.config.SpellConfigParameter;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import io.redspace.ironsspellbooks.entity.spells.fiery_dagger.FieryDaggerEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class IssSpellCombat {
    public static final String SNAPSHOT_KEY = "project_babylon_materials.iss_power";

    private IssSpellCombat() { }

    public static boolean nativeSpell(AbstractSpell spell) {
        return "irons_spellbooks".equals(spell.getSpellResource().getNamespace())
                || spell.getSpellResource().toString().equals("project_babylon_rpg:ice_spear")
                || spell.getSpellResource().toString().equals("project_babylon_rpg:fire_storm")
                || spell.getSpellResource().toString().equals("project_babylon_rpg:living_tree")
                || spell.getSpellResource().toString().equals("project_babylon_rpg:ender_teleport")
                || spell.getSpellResource().toString().equals("project_babylon_rpg:reality_rift")
                || spell.getSpellResource().toString().equals("project_babylon_rpg:thunder_circuit")
                || spell.getSpellResource().toString().equals("project_babylon_rpg:bengal_fire");
    }

    public static SchoolType school(DamageSource source) {
        if (source instanceof SpellDamageSource spellSource)
            return nativeSpell(spellSource.spell()) ? spellSource.spell().getSchoolType() : null;
        ResourceLocation id = source.typeHolder().unwrapKey().map(key -> key.location()).orElse(null);
        if (id == null || !"irons_spellbooks".equals(id.getNamespace())) return null;
        return switch (id.getPath()) {
            case "fire_field" -> SchoolRegistry.FIRE.get();
            case "poison_cloud" -> SchoolRegistry.NATURE.get();
            case "dragon_breath_pool" -> SchoolRegistry.ENDER.get();
            case "fire_magic" -> source.getDirectEntity() instanceof FieryDaggerEntity ? SchoolRegistry.FIRE.get() : null;
            default -> null;
        };
    }

    public static Entity caster(Entity entity) {
        for (int i = 0; i < 8 && entity instanceof IMagicSummon summon; i++) {
            Entity next = summon.getSummoner();
            if (next == null || next == entity) break;
            entity = next;
        }
        return entity;
    }

    public static void snapshot(Entity projectile, Entity owner) {
        Entity resolved = caster(owner);
        if (!(resolved instanceof LivingEntity living) || projectile.getPersistentData().contains(SNAPSHOT_KEY)) return;
        CompoundTag snapshot = new CompoundTag();
        snapshot.putUUID("owner", living.getUUID());
        snapshot.putDouble("power", Math.max(0, living.getAttributeValue(AttributeRegistry.SPELL_POWER.get())));
        snapshot.putDouble("summon", Math.max(0, living.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE.get())));
        for (SchoolType school : SchoolRegistry.REGISTRY.get())
            snapshot.putDouble(school.getId().toString(), Math.max(0, school.getPowerFor(living)));
        projectile.getPersistentData().put(SNAPSHOT_KEY, snapshot);
    }

    public static void inheritSnapshot(Entity parent, Entity child) {
        DecoctionSpellEvents.inheritCast(parent, child);
        if (parent.getPersistentData().contains(SNAPSHOT_KEY))
            child.getPersistentData().put(SNAPSHOT_KEY, parent.getPersistentData().getCompound(SNAPSHOT_KEY).copy());
    }

    public static double power(Entity direct, LivingEntity owner, SchoolType school, boolean summon) {
        CompoundTag snapshot = direct == null ? null : direct.getPersistentData().getCompound(SNAPSHOT_KEY);
        if (snapshot != null && snapshot.hasUUID("owner") && snapshot.getUUID("owner").equals(owner.getUUID())
                && snapshot.contains(school.getId().toString())) {
            double raw = snapshot.getDouble("power") * snapshot.getDouble(school.getId().toString());
            return IssSpellBalance.powerMultiplier(raw * (summon ? snapshot.getDouble("summon") : 1));
        }
        double raw = Math.max(0, owner.getAttributeValue(AttributeRegistry.SPELL_POWER.get())) * Math.max(0, school.getPowerFor(owner));
        return IssSpellBalance.powerMultiplier(raw * (summon ? Math.max(0, owner.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE.get())) : 1));
    }

    public static float adjust(LivingEntity target, DamageSource source, float amount) {
        SchoolType school = school(source);
        if (school == null || !(amount > 0) || !Float.isFinite(amount)) return amount;
        Entity direct = source.getDirectEntity();
        Entity resolved = caster(source.getEntity());
        if (resolved == null && direct instanceof IMagicSummon) resolved = caster(direct);
        boolean summoned = direct instanceof IMagicSummon || source.getEntity() instanceof IMagicSummon;
        if (resolved instanceof LivingEntity owner) amount *= (float)power(direct, owner, school, summoned);
        if (source instanceof SpellDamageSource spellSource) {
            double configured = SpellConfigManager.getSpellConfigValue(spellSource.spell(), SpellConfigParameter.POWER_MULTIPLIER);
            amount *= Double.isFinite(configured) ? (float)Math.max(0, configured) : 0;
        }
        amount *= MagicArmorCalculationHelper.applyAdjustedSpellResist(
                (float)target.getAttributeValue(AttributeRegistry.SPELL_RESIST.get()), (float)school.getResistanceFor(target));
        if (target instanceof Player && resolved instanceof Player && target != resolved) amount *= IssSpellBalance.PVP_MULTIPLIER;
        return Float.isFinite(amount) ? Math.max(0, amount) : 0;
    }
}
