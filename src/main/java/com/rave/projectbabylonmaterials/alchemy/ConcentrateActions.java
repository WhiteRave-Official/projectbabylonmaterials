package com.rave.projectbabylonmaterials.alchemy;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.entity.ConcentrateFlask;
import com.rave.projectbabylonmaterials.item.custom.ConcentrateItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.IdentityHashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID)
public final class ConcentrateActions {
    public enum Phase {
        AIM, AIM_READY, AIM_IDLE, APPLY, THROW
    }

    private static final Map<ServerPlayer, ActiveUse> ACTIVE = new IdentityHashMap<>();

    private ConcentrateActions() {
    }

    public static boolean canStart(Player player) {
        return !player.isUsingItem() && ConcentrateMotions.canStart(player)
                && (!(player instanceof ServerPlayer server) || !ACTIVE.containsKey(server));
    }

    public static void beginAim(ServerPlayer player, ItemStack bottle) {
        ACTIVE.put(player, new ActiveUse(Phase.AIM, bottle, ItemStack.EMPTY));
        if (!ConcentrateMotions.play(player, "aim")) {
            ACTIVE.put(player, new ActiveUse(Phase.AIM_IDLE, bottle, ItemStack.EMPTY));
        }
    }

    public static void beginApplication(ServerPlayer player, ItemStack bottle) {
        ACTIVE.put(player, new ActiveUse(Phase.APPLY, bottle, player.getOffhandItem()));
        if (!ConcentrateMotions.play(player, "apply")) {
            atActionFrame(player, Phase.APPLY);
        }
    }

    public static void releaseAim(ServerPlayer player, ItemStack bottle) {
        var aim = ACTIVE.get(player);
        if (aim == null || !aim.isAiming() || aim.bottle() != bottle || player.getMainHandItem() != bottle) {
            return;
        }
        ACTIVE.remove(player);
        ConcentrateMotions.stopAim(player);
        ACTIVE.put(player, new ActiveUse(Phase.THROW, bottle, ItemStack.EMPTY));
        if (!ConcentrateMotions.play(player, "throw")) {
            atActionFrame(player, Phase.THROW);
        }
    }

    public static void atActionFrame(LivingEntity entity, Phase phase) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        var use = ACTIVE.get(player);
        if (use == null || use.phase() != phase) {
            return;
        }
        ACTIVE.remove(player);
        var bottle = use.bottle();
        if (!player.isAlive() || player.getMainHandItem() != bottle || !(bottle.getItem() instanceof ConcentrateItem item)
                || bottle.isEmpty()) {
            return;
        }

        if (phase == Phase.APPLY) {
            if (player.getOffhandItem() != use.weapon() || !ConcentrateWeaponEvents.canCoat(use.weapon())) {
                return;
            }
            WeaponCoating.apply(use.weapon(), item.concentrate(), player.level());
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
            }
            player.level().playSound(null, player, SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.65F, 1.05F);
        } else if (phase == Phase.THROW) {
            var flask = new ConcentrateFlask(player.level(), player, bottle.copyWithCount(1));
            flask.shootFromRotation(player, player.getXRot(), player.getYRot(), -10.0F, 0.85F, 0.5F);
            if (!player.level().addFreshEntity(flask)) {
                return;
            }
            if (!player.getAbilities().instabuild) {
                bottle.shrink(1);
            }
            player.level().playSound(null, player, SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 0.65F, 1.0F);
        }
        player.awardStat(Stats.ITEM_USED.get(item));
        player.getInventory().setChanged();
    }

    public static void onAnimationEnd(LivingEntity entity, Phase phase, boolean finished) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        var use = ACTIVE.get(player);
        if (use == null || use.phase() != phase) {
            return;
        }
        if (phase == Phase.AIM && finished && player.isUsingItem() && player.getUseItem() == use.bottle()) {
            ACTIVE.put(player, new ActiveUse(Phase.AIM_READY, use.bottle(), ItemStack.EMPTY));
            return;
        }
        ACTIVE.remove(player);
        if (phase == Phase.AIM || phase == Phase.AIM_IDLE) {
            player.stopUsingItem();
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        var use = ACTIVE.get(player);
        if (use == null) {
            return;
        }
        if (!player.isAlive() || player.getMainHandItem() != use.bottle()
                || (use.isAiming() && !player.isUsingItem())) {
            ACTIVE.remove(player);
            if (use.isAiming()) {
                ConcentrateMotions.stopAim(player);
            }
        } else if (use.phase() == Phase.AIM_READY) {
            ACTIVE.put(player, new ActiveUse(Phase.AIM_IDLE, use.bottle(), ItemStack.EMPTY));
            ConcentrateMotions.play(player, "aim_idle");
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE.remove(event.getEntity());
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        ACTIVE.remove(event.getEntity());
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ACTIVE.remove(player);
        }
    }

    private record ActiveUse(Phase phase, ItemStack bottle, ItemStack weapon) {
        private boolean isAiming() {
            return phase == Phase.AIM || phase == Phase.AIM_READY || phase == Phase.AIM_IDLE;
        }
    }
}
