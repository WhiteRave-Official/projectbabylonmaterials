package com.rave.projectbabylonmaterials.compat;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.network.SyncManaPacket;
import io.redspace.ironsspellbooks.setup.PacketDistributor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public final class DecoctionMana {
    private DecoctionMana() {
    }

    public static void restore(LivingEntity entity, float potency) {
        var maxMana = entity.getAttribute(AttributeRegistry.MAX_MANA.get());
        if (maxMana != null) {
            add(entity, (float) maxMana.getValue() * 0.30F * potency);
        }
    }

    public static void add(LivingEntity entity, float amount) {
        var maxMana = entity.getAttribute(AttributeRegistry.MAX_MANA.get());
        if (maxMana == null) {
            return;
        }
        float maximum = (float) maxMana.getValue();
        MagicData data = MagicData.getPlayerMagicData(entity);
        data.setMana(Math.min(maximum, data.getMana() + amount));
        if (entity instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new SyncManaPacket(data));
        }
    }
}
