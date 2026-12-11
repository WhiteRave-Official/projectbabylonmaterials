package com.rave.projectbabylonmaterials.item.custom;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.rave.projectbabylonmaterials.init.PBMItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;
import java.util.UUID;

public class AlchemistsMonocleItem extends Item {
    public static final int PLANT_RANGE = 24;
    private static final String HEAD_SLOT = "head";

    private AlchemistsMonocleItem() {
        super(new Properties().stacksTo(1));
    }

    public static Item create() {
        return hasCurios() ? new Curio() : new AlchemistsMonocleItem();
    }

    public static boolean hasCurios() {
        return ModList.get().isLoaded("curios");
    }

    public static boolean isEquipped(LivingEntity entity) {
        return hasCurios() && Curio.hasInHeadSlot(entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".plants", PLANT_RANGE).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(getDescriptionId() + ".charovar").withStyle(ChatFormatting.GRAY));
    }

    private static final class Curio extends AlchemistsMonocleItem implements ICurioItem {
        private static boolean hasInHeadSlot(LivingEntity entity) {
            return CuriosApi.getCuriosInventory(entity).map(inventory -> inventory.getStacksHandler(HEAD_SLOT)
                    .map(handler -> {
                        var stacks = handler.getStacks();
                        for (int slot = 0; slot < stacks.getSlots(); slot++) {
                            if (stacks.getStackInSlot(slot).is(PBMItems.ALCHEMISTS_MONOCLE.get())) {
                                return true;
                            }
                        }
                        return false;
                    }).orElse(false)).orElse(false);
        }

        @Override
        public boolean canEquip(SlotContext slotContext, ItemStack stack) {
            return HEAD_SLOT.equals(slotContext.identifier());
        }

        @Override
        public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
            if (!HEAD_SLOT.equals(slotContext.identifier()) || slotContext.cosmetic()) {
                return ImmutableMultimap.of();
            }
            return ImmutableMultimap.of(Attributes.ARMOR,
                    new AttributeModifier(uuid, "Alchemist's Monocle", 1.0D, AttributeModifier.Operation.ADDITION));
        }
    }
}
