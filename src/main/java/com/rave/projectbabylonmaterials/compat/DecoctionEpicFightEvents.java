package com.rave.projectbabylonmaterials.compat;

import com.rave.projectbabylonmaterials.effect.DecoctionEffect;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.entity.eventlistener.PlayerEventListener.EventType;
import yesman.epicfight.world.entity.eventlistener.SkillConsumeEvent;

import java.util.UUID;

public final class DecoctionEpicFightEvents {
    private static final UUID COST_LISTENER = UUID.fromString("6d314f7d-ff84-480b-b037-d0c5c6cf0fa1");

    private DecoctionEpicFightEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        var patch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
        if (patch != null) {
            var listener = patch.getEventListener();
            listener.removeListener(EventType.SKILL_CONSUME_EVENT, COST_LISTENER);
            listener.addEventListener(EventType.SKILL_CONSUME_EVENT, COST_LISTENER, DecoctionEpicFightEvents::adjustCost);
        }
    }

    private static void adjustCost(SkillConsumeEvent event) {
        if (event.getResourceType() != Skill.Resource.STAMINA || event.getAmount() <= 0.0F) {
            return;
        }
        var user = event.getPlayerPatch().getOriginal();
        var category = event.getSkill().getCategory();
        float potency = category == SkillCategories.DODGE ? DecoctionEffect.potency(user, PBMEffects.DECOCTION_PERSISTENCE.get())
                : category == SkillCategories.GUARD ? DecoctionEffect.potency(user, PBMEffects.DECOCTION_PROTECTION.get())
                : category == SkillCategories.BASIC_ATTACK ? DecoctionEffect.potency(user, PBMEffects.DECOCTION_AGILITY.get()) : 0.0F;
        if (potency > 0.0F) {
            event.setAmount(event.getAmount() * (1.0F - 0.10F * potency));
        }
    }
}
