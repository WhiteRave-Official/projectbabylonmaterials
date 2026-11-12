package com.rave.projectbabylonmaterials.effect;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.init.PBMEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ProjectBabylonMaterials.MODID)
public final class NatureCurseDebuff extends MobEffect {
    public static final TagKey<Item> CONSUMABLES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "curse_consumables"));
    public NatureCurseDebuff() { super(MobEffectCategory.HARMFUL, 0x695783); }
    public static boolean consumable(ItemStack stack) {
        Item item = stack.getItem();
        return stack.isEdible() || item instanceof PotionItem || item instanceof ThrowablePotionItem || item instanceof EnderpearlItem
                || item instanceof SnowballItem || item instanceof EggItem || item instanceof ExperienceBottleItem
                || item instanceof FireworkRocketItem || stack.is(CONSUMABLES) || stack.getUseAnimation() == UseAnim.DRINK;
    }
    @Override public void applyEffectTick(LivingEntity target, int amplifier) {
        if (!target.level().isClientSide() && target.isUsingItem() && consumable(target.getUseItem())) target.stopUsingItem();
    }
    @Override public boolean isDurationEffectTick(int ticks, int amplifier) { return true; }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void start(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity().hasEffect(PBMEffects.NATURE_CURSE.get()) && consumable(event.getItem())) event.setCanceled(true);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void interact(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity().hasEffect(PBMEffects.NATURE_CURSE.get()) && consumable(event.getItemStack())) event.setCanceled(true);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void block(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().hasEffect(PBMEffects.NATURE_CURSE.get()) && (consumable(event.getItemStack())
                || event.getLevel().getBlockState(event.getPos()).getBlock() instanceof net.minecraft.world.level.block.CakeBlock)) event.setCanceled(true);
    }
}
