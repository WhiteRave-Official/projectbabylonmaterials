package com.rave.projectbabylonmaterials.combat;

import io.redspace.ironsspellbooks.api.config.SpellConfigManager;
import io.redspace.ironsspellbooks.api.config.SpellConfigParameter;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class IssSpellTooltip {
    private IssSpellTooltip() { }

    public static List<MutableComponent> info(AbstractSpell spell, int level, LivingEntity caster) {
        List<MutableComponent> original = spell.getUniqueInfo(level, caster);
        if (!IssSpellCombat.nativeSpell(spell) || caster == null) return original;
        double configured = SpellConfigManager.getSpellConfigValue(spell, SpellConfigParameter.POWER_MULTIPLIER);
        boolean summon = spell.getSpellName().equals("sacrifice") || spell.getSpellName().equals("summon_polar_bear");
        double multiplier = IssSpellCombat.power(null, caster, spell.getSchoolType(), summon)
                * (Double.isFinite(configured) ? Math.max(0, configured) : 0);
        List<MutableComponent> result = new ArrayList<>(original.size());
        for (MutableComponent line : original) {
            if (!(line.getContents() instanceof TranslatableContents text) || !damageKey(text.getKey()) || text.getArgs().length == 0) {
                result.add(line);
                continue;
            }
            Object[] args = text.getArgs().clone();
            try {
                double value = args[0] instanceof Number number ? number.doubleValue() : Double.parseDouble(args[0].toString());
                double scaled = value * multiplier;
                if (!Double.isFinite(scaled)) { result.add(line); continue; }
                args[0] = String.format(Locale.ROOT, "%.2f", scaled).replaceAll("0+$", "").replaceAll("\\.$", "");
                MutableComponent changed = Component.translatable(text.getKey(), args).withStyle(line.getStyle());
                for (Component sibling : line.getSiblings()) changed.append(sibling.copy());
                result.add(changed);
            } catch (NumberFormatException exception) {
                result.add(line);
            }
        }
        return result;
    }

    private static boolean damageKey(String key) {
        return key.equals("ui.irons_spellbooks.damage") || key.equals("ui.irons_spellbooks.aoe_damage")
                || key.equals("ui.irons_spellbooks.percent_damage");
    }
}
