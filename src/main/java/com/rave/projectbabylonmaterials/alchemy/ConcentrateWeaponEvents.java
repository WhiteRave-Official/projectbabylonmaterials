package com.rave.projectbabylonmaterials.alchemy;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID)
public final class ConcentrateWeaponEvents {
    private static final String FLAME_UNTIL = "PBMConcentrateFlameUntil";

    private ConcentrateWeaponEvents() {
    }

    public static boolean canCoat(ItemStack stack) {
        var item = stack.getItem();
        if (stack.isEmpty() || item instanceof ShieldItem || item instanceof ProjectileWeaponItem) {
            return false;
        }
        return item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem
                || ModList.get().isLoaded("epicfight") && EpicFight.weapon(stack);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        var target = event.getEntity();
        var source = event.getSource();
        if (target.level().isClientSide() || event.getAmount() <= 0.0F
                || !(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) {
            return;
        }
        var coating = WeaponCoating.read(weaponUsed(source, attacker), attacker.level());
        if (coating != null) {
            coating.concentrate().onWeaponHit(target, attacker);
        }
    }

    static void ignite(LivingEntity target) {
        target.setSecondsOnFire(10);
        if (target.isOnFire()) {
            target.getPersistentData().putLong(FLAME_UNTIL, target.level().getGameTime() + 200);
        }
    }

    @SubscribeEvent
    public static void onFireDamage(LivingHurtEvent event) {
        var source = event.getSource();
        var target = event.getEntity();
        if (target.level().isClientSide() || !source.is(DamageTypeTags.IS_FIRE)) {
            return;
        }
        if (source.getEntity() instanceof LivingEntity attacker) {
            var actual = weaponUsed(source, attacker);
            var coating = WeaponCoating.read(actual.isEmpty() ? attacker.getMainHandItem() : actual, attacker.level());
            if (coating != null && coating.concentrate() == Concentrate.FLAME) {
                event.setAmount(event.getAmount() * 1.20F);
            }
        } else if (source.is(DamageTypes.ON_FIRE)) {
            long until = target.getPersistentData().getLong(FLAME_UNTIL);
            if (until > target.level().getGameTime() && target.isOnFire()) {
                event.setAmount(event.getAmount() * 1.20F);
            } else if (until != 0) {
                target.getPersistentData().remove(FLAME_UNTIL);
            }
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        var player = event.getEntity();
        if (player == null) {
            return;
        }
        var coating = WeaponCoating.read(event.getItemStack(), player.level());
        if (coating != null) {
            int seconds = coating.remainingSeconds(player.level());
            String duration = String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            event.getToolTip().add(Component.translatable("item.project_babylon_materials.concentrate.coating",
                    coating.concentrate().item().getDescription(), duration).withStyle(ChatFormatting.GOLD));
        }
    }

    private static ItemStack weaponUsed(DamageSource source, LivingEntity attacker) {
        if (ModList.get().isLoaded("epicfight") && EpicFight.isEpicFight(source)) {
            return EpicFight.usedItem(source);
        }
        return source.getDirectEntity() == attacker && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK))
                ? attacker.getMainHandItem() : ItemStack.EMPTY;
    }

    private static final class EpicFight {
        private static boolean weapon(ItemStack stack) {
            var capability = EpicFightCapabilities.getItemStackCapability(stack);
            if (capability.isEmpty()) {
                return false;
            }
            var category = capability.getWeaponCategory();
            return category != CapabilityItem.WeaponCategories.NOT_WEAPON && category != CapabilityItem.WeaponCategories.RANGED
                    && category != CapabilityItem.WeaponCategories.SHIELD;
        }

        private static boolean isEpicFight(DamageSource source) {
            return source instanceof EpicFightDamageSource;
        }

        private static ItemStack usedItem(DamageSource source) {
            var stack = ((EpicFightDamageSource) source).getUsedItem();
            return stack == null ? ItemStack.EMPTY : stack;
        }
    }
}
