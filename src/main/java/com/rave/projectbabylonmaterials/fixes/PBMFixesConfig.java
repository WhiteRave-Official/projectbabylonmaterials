package com.rave.projectbabylonmaterials.fixes;

import net.minecraftforge.common.ForgeConfigSpec;

public final class PBMFixesConfig {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue DISABLE_IRONSLIB_PATREON_REQUESTS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("ironslib");
        DISABLE_IRONSLIB_PATREON_REQUESTS = builder.worldRestart()
                .define("disablePatreonRequests", true);
        builder.pop();
        SPEC = builder.build();
    }

    private PBMFixesConfig() {
    }

    public static boolean disableIronsLibPatreonRequests() {
        return DISABLE_IRONSLIB_PATREON_REQUESTS.get();
    }
}
