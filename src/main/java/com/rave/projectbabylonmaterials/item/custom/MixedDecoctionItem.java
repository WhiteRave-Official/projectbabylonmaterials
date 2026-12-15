package com.rave.projectbabylonmaterials.item.custom;

import com.rave.projectbabylonmaterials.init.PBMItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public final class MixedDecoctionItem extends DecoctionItem {
    private static final String MIXTURE = "DecoctionMixture";
    private static final String MUTANT_NAME = "MutantName";
    private static final String COMPONENT_LINE = "item.project_babylon_materials.mixed_decoction.component";
    private static final String MUTATION_LINE = "item.project_babylon_materials.mixed_decoction.mutation_effect";
    private static final int DEFAULT_COLOR = 0x9B758B;

    public MixedDecoctionItem() {
        super(0, null);
    }

    public static ItemStack create(ItemStack first, int firstPotency, ItemStack second, int secondPotency,
                                   int color, Mutation mutation, RandomSource random) {
        ItemStack bottle = createBottle(color, mutation, random);
        CompoundTag contents = bottle.getOrCreateTagElement(MIXTURE);
        contents.put("First", writeDose(first, firstPotency));
        contents.put("Second", writeDose(second, secondPotency));
        return bottle;
    }

    public static ItemStack createNegativeMutant(int color, RandomSource random) {
        return createBottle(color, Mutation.rollNegativeAccident(random), random);
    }

    private static ItemStack createBottle(int color, Mutation mutation, RandomSource random) {
        ItemStack bottle = new ItemStack(PBMItems.MIXED_DECOCTION.get());
        CompoundTag contents = bottle.getOrCreateTagElement(MIXTURE);
        contents.putInt("Color", color == -1 ? DEFAULT_COLOR : color & 0xFFFFFF);
        if (mutation != null) {
            contents.putString("Mutation", mutation.id);
            contents.put(MUTANT_NAME, MutantDecoctionName.roll(random));
        }
        return bottle;
    }

    public static int color(ItemStack stack) {
        CompoundTag data = stack.getTagElement(MIXTURE);
        return data != null && data.contains("Color", Tag.TAG_INT) ? data.getInt("Color") & 0xFFFFFF : DEFAULT_COLOR;
    }

    @Override
    public Component getName(ItemStack stack) {
        CompoundTag data = stack.getTagElement(MIXTURE);
        if (data != null && Mutation.byId(data.getString("Mutation")) != null) {
            return MutantDecoctionName.displayName(data.getCompound(MUTANT_NAME));
        }
        return super.getName(stack);
    }

    @Override
    protected void applyContents(ItemStack stack, LivingEntity consumer) {
        Contents contents = readContents(stack);
        if (contents == null) {
            return;
        }
        for (var dose : contents.doses()) {
            dose.item().applyDose(consumer, dose.potency());
        }
        var mutation = contents.mutation();
        if (mutation != null) {
            for (var effect : mutation.effects) {
                consumer.addEffect(new MobEffectInstance(effect.type(), effect.seconds() * 20, effect.amplifier()));
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        Contents contents = readContents(stack);
        if (contents != null) {
            if (!contents.doses().isEmpty()) tooltip.add(DecoctionTooltip.heading("mixture"));
            for (var dose : contents.doses()) {
                addDoseLine(tooltip, dose);
            }
            var mutation = contents.mutation();
            if (mutation != null) {
                tooltip.add(DecoctionTooltip.heading("mutation"));
                for (var effect : mutation.effects) {
                    ChatFormatting color = switch (effect.type().getCategory()) {
                        case BENEFICIAL -> ChatFormatting.GREEN;
                        case HARMFUL -> ChatFormatting.RED;
                        case NEUTRAL -> ChatFormatting.AQUA;
                    };
                    var name = effect.displayName().copy().withStyle(color);
                    tooltip.add(Component.translatable(MUTATION_LINE, name, DecoctionTooltip.duration(effect.seconds()))
                            .withStyle(ChatFormatting.GRAY));
                }
            }
        }
    }

    private static void addDoseLine(List<Component> tooltip, Dose dose) {
        tooltip.add(Component.translatable(COMPONENT_LINE, dose.potency(),
                Component.translatable(dose.item().getDescriptionId()).withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.GRAY));
    }

    private static CompoundTag writeDose(ItemStack stack, int potency) {
        CompoundTag data = new CompoundTag();
        data.putString("Item", ForgeRegistries.ITEMS.getKey(stack.getItem()).toString());
        data.putInt("Potency", potency);
        return data;
    }

    private static Dose readDose(CompoundTag data) {
        ResourceLocation id = ResourceLocation.tryParse(data.getString("Item"));
        int potency = data.getInt("Potency");
        if (id != null && potency > 0 && potency < 100
                && ForgeRegistries.ITEMS.getValue(id) instanceof DecoctionItem item && item.canMix()) {
            return new Dose(item, potency);
        }
        return null;
    }

    private static Contents readContents(ItemStack stack) {
        CompoundTag data = stack.getTagElement(MIXTURE);
        if (data == null) {
            return null;
        }
        Mutation mutation = Mutation.byId(data.getString("Mutation"));
        if (mutation != null && Mutation.NEGATIVE_ACCIDENTS.contains(mutation)) {
            return new Contents(List.of(), mutation);
        }
        Dose first = readDose(data.getCompound("First"));
        Dose second = readDose(data.getCompound("Second"));
        if (first == null || second == null || first.item() == second.item() || first.potency() + second.potency() > 100) {
            return null;
        }
        return new Contents(List.of(first, second), mutation);
    }

    public enum Mutation {
        SPEED("speed", MobEffects.MOVEMENT_SPEED, 25),
        RESISTANCE("resistance", MobEffects.DAMAGE_RESISTANCE, 20),
        SLOWNESS("slowness", MobEffects.MOVEMENT_SLOWDOWN, 25),
        WEAKNESS("weakness", MobEffects.WEAKNESS, 20),
        BALLOON("balloon", new MutationEffect(MobEffects.LEVITATION, 3, 0),
                new MutationEffect(MobEffects.SLOW_FALLING, 12, 0)),
        SCARED_RABBIT("scared_rabbit", new MutationEffect(MobEffects.JUMP, 15, 2),
                new MutationEffect(MobEffects.MOVEMENT_SPEED, 15, 0)),
        BAD_DISGUISE("bad_disguise", new MutationEffect(MobEffects.INVISIBILITY, 15, 0),
                new MutationEffect(MobEffects.GLOWING, 15, 0)),
        CAT_EYES("cat_eyes", new MutationEffect(MobEffects.NIGHT_VISION, 30, 0),
                new MutationEffect(MobEffects.DIG_SPEED, 20, 0)),
        JELLY_LEGS("jelly_legs", new MutationEffect(MobEffects.MOVEMENT_SLOWDOWN, 18, 1),
                new MutationEffect(MobEffects.WEAKNESS, 20, 0)),
        SOUR_STOMACH("sour_stomach", new MutationEffect(MobEffects.CONFUSION, 8, 0),
                new MutationEffect(MobEffects.POISON, 10, 0)),
        LIGHTS_OUT("lights_out", new MutationEffect(MobEffects.DARKNESS, 8, 0),
                new MutationEffect(MobEffects.DIG_SLOWDOWN, 15, 1));

        private static final List<Mutation> STANDARD = List.of(SPEED, RESISTANCE, SLOWNESS, WEAKNESS);
        private static final List<Mutation> POSITIVE_ACCIDENTS = List.of(BALLOON, SCARED_RABBIT, CAT_EYES);
        private static final List<Mutation> NEGATIVE_ACCIDENTS = List.of(JELLY_LEGS, SOUR_STOMACH, LIGHTS_OUT);

        private final String id;
        private final List<MutationEffect> effects;

        Mutation(String id, MobEffect effect, int seconds) {
            this(id, new MutationEffect(effect, seconds, 0));
        }

        Mutation(String id, MutationEffect... effects) {
            this.id = id;
            this.effects = List.of(effects);
        }

        public static Mutation roll(RandomSource random, int chance) {
            if (random.nextInt(100) >= chance) {
                return null;
            }
            return STANDARD.get(random.nextInt(STANDARD.size()));
        }

        public static Mutation rollPositiveAccident(RandomSource random) {
            return POSITIVE_ACCIDENTS.get(random.nextInt(POSITIVE_ACCIDENTS.size()));
        }

        private static Mutation rollNegativeAccident(RandomSource random) {
            return NEGATIVE_ACCIDENTS.get(random.nextInt(NEGATIVE_ACCIDENTS.size()));
        }

        private static Mutation byId(String id) {
            for (var mutation : values()) {
                if (mutation.id.equals(id)) {
                    return mutation;
                }
            }
            return null;
        }
    }

    private record MutationEffect(MobEffect type, int seconds, int amplifier) {
        Component displayName() {
            return amplifier == 0 ? type.getDisplayName() : Component.translatable("potion.withAmplifier",
                    type.getDisplayName(), Component.translatable("potion.potency." + amplifier));
        }
    }

    private record Dose(DecoctionItem item, int potency) {
    }

    private record Contents(List<Dose> doses, Mutation mutation) {
    }
}
