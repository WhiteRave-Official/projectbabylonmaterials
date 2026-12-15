package com.rave.projectbabylonmaterials.compat;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class ElixirPartyCompat {
    public static final ResourceKey<DamageType> SHARED_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "unity_damage"));
    private static final double MAX_DISTANCE_SQUARED = 16.0D * 16.0D;

    private ElixirPartyCompat() {
    }

    public static float share(ServerPlayer player, float amount) {
        if (PartyApi.ONLINE_MEMBERS == null) {
            return amount;
        }
        var level = player.serverLevel();
        List<ServerPlayer> nearby = new ArrayList<>();
        try {
            if (PartyApi.ONLINE_MEMBERS.invoke(null, player) instanceof List<?> members) {
                for (Object member : members) {
                    if (member instanceof ServerPlayer ally && ally != player && ally.serverLevel() == level
                            && ally.isAlive() && !ally.isSpectator() && !ally.getAbilities().invulnerable
                            && player.distanceToSqr(ally) <= MAX_DISTANCE_SQUARED) {
                        nearby.add(ally);
                    }
                }
            }
        } catch (ReflectiveOperationException e) {
            ProjectBabylonMaterials.LOGGER.debug("Unable to read online party members for Unity", e);
            return amount;
        }
        if (nearby.isEmpty()) {
            return amount;
        }

        var type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SHARED_DAMAGE);
        var source = new DamageSource(type);
        float share = amount / (nearby.size() + 1);
        float remaining = amount;
        for (ServerPlayer ally : nearby) {
            if (ally.hurt(source, share)) {
                remaining -= share;
            }
        }
        return remaining;
    }

    private static final class PartyApi {
        private static final Method ONLINE_MEMBERS = resolve();

        private static Method resolve() {
            if (!ModList.get().isLoaded("project_babylon_rpg")) {
                return null;
            }
            try {
                return Class.forName("com.rave.projectbabylonrpg.rpg.party.PartyManager").getMethod("onlineMembers", ServerPlayer.class);
            } catch (ReflectiveOperationException e) {
                ProjectBabylonMaterials.LOGGER.warn("Unity could not connect to Project Babylon RPG parties", e);
                return null;
            }
        }
    }
}
