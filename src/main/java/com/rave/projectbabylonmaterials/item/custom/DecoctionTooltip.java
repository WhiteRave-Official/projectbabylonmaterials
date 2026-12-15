package com.rave.projectbabylonmaterials.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.regex.Pattern;

final class DecoctionTooltip {
    private static final String PREFIX = "item.project_babylon_materials.decoction.";
    private static final String DURATION_MARKER = "{duration}";
    private static final Pattern EMPHASIS = Pattern.compile("\\{(?:(duration)|([a-z]+):([^{}]+))}");

    private DecoctionTooltip() {
    }

    static void append(List<Component> tooltip, String itemKey, int seconds) {
        tooltip.add(heading("effect"));
        String key = itemKey + ".effects";
        Language language = Language.getInstance();
        String effects = language.has(key) ? language.getOrDefault(key) : "";
        if (effects.isBlank()) {
            tooltip.add(Component.translatable(itemKey + ".description"));
        } else {
            for (String line : effects.split("\\n")) {
                if (!line.isBlank()) tooltip.add(formatLine(line, seconds));
            }
        }
        if (seconds > 0 && !effects.contains(DURATION_MARKER)) {
            tooltip.add(Component.translatable(PREFIX + "duration", duration(seconds)).withStyle(ChatFormatting.GRAY));
        }
    }

    static Component heading(String key) {
        return Component.translatable(PREFIX + key).withStyle(ChatFormatting.GOLD);
    }

    static Component duration(int seconds) {
        int minutes = seconds / 60;
        int remainder = seconds % 60;
        if (minutes == 0) return Component.translatable(PREFIX + "seconds", remainder);
        if (remainder == 0) return Component.translatable(PREFIX + "minutes", minutes);
        return Component.translatable(PREFIX + "minutes_seconds", minutes, remainder);
    }

    private static Component formatLine(String line, int seconds) {
        var text = Component.empty();
        var matcher = EMPHASIS.matcher(line);
        int start = 0;
        while (matcher.find()) {
            text.append(line.substring(start, matcher.start()));
            if (matcher.group(1) != null) {
                text.append(duration(seconds).copy().withStyle(ChatFormatting.GRAY));
            } else {
                int color = color(matcher.group(2));
                text.append(Component.literal(matcher.group(3)).withStyle(style -> style.withColor(color)));
            }
            start = matcher.end();
        }
        return text.append(line.substring(start));
    }

    private static int color(String role) {
        return switch (role) {
            case "health" -> 0x91CE82;
            case "mana" -> 0x82C9F0;
            case "stamina" -> 0xBFCC7A;
            case "defense" -> 0xA2BBD2;
            case "damage" -> 0xFFAA66;
            case "danger" -> 0xFF7878;
            case "light", "loot" -> 0xF5CF74;
            case "growth" -> 0xA8DC75;
            case "mining" -> 0xDFB887;
            case "frost" -> 0x94D9FF;
            case "evasion" -> 0xC5ACF0;
            default -> 0xFFFFFF;
        };
    }
}
