package com.rave.projectbabylonmaterials.combat;

public final class IssSpellBalance {
    public static final float PVP_MULTIPLIER = 0.65F;
    public static final int FIREBALL_RADIUS = 3;
    public static final int ACUPUNCTURE_COUNT = 10;
    public static final int VOLLEY_ROWS = 4;
    public static final int VOLLEY_ARROWS_PER_ROW = 6;
    public static final int STARFALL_TICKS = 120;
    public static final int STARFALL_INTERVAL = 10;
    public static final int THUNDERSTORM_TICKS = 240;
    public static final int THUNDERSTORM_RADIUS = 8;
    public static final int BALL_LIGHTNING_TICKS = 80;
    public static final int BALL_LIGHTNING_INTERVAL = 20;

    private IssSpellBalance() { }

    public static double powerMultiplier(double power) {
        if (!Double.isFinite(power)) return 0;
        power = Math.max(0, power);
        return power <= 1 ? power : 1 + 1.5 * (power - 1) / (power + 2);
    }

    public static int level(int level, int maximum) {
        return Math.max(1, Math.min(level, Math.max(1, maximum)));
    }

    public static float levelMultiplier(int level, int maximum) {
        if (maximum <= 1) return 1;
        return 0.625F + 0.375F * (level(level, maximum) - 1) / (maximum - 1);
    }

    public static float damage(String spell, int level, int maximum) {
        if (spell.equals("icicle")) return maximum <= 1 ? 4 : 4 + 4F * (level(level, maximum) - 1) / (maximum - 1);
        float value = switch (spell) {
            case "firebolt", "magic_missile" -> 4;
            case "fireball" -> 12;
            case "lightning_lance" -> 14;
            case "ray_of_frost" -> 8;
            case "acupuncture" -> 1;
            case "blood_needles" -> 1.5F;
            case "flaming_barrage", "ball_lightning" -> 2;
            case "arrow_volley" -> 0.5F;
            case "starfall" -> 1.5F;
            case "thunderstorm" -> 3;
            default -> throw new IllegalArgumentException(spell);
        };
        return value * levelMultiplier(level, maximum);
    }
}
