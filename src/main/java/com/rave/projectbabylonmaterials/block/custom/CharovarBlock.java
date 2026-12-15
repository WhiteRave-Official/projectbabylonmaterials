package com.rave.projectbabylonmaterials.block.custom;

import com.rave.projectbabylonmaterials.block.entity.CharovarBlockEntity;
import com.rave.projectbabylonmaterials.init.PBMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class CharovarBlock extends WorkshopBlock {
    public static final BooleanProperty BOILING = BooleanProperty.create("boiling");
    private static final String MESSAGE = "block.project_babylon_materials.charovar.";

    private final int portionCapacity;

    public CharovarBlock(Properties properties, int portionCapacity) {
        super(properties);
        this.portionCapacity = portionCapacity;
        registerDefaultState(defaultBlockState().setValue(BOILING, false));
    }

    public int getPortionCapacity() {
        return portionCapacity;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BOILING);
    }

    @Override
    public CharovarBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CharovarBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, PBMBlockEntities.WORKSHOP.get(), CharovarBlockEntity::tick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean waterBucket = held.is(Items.WATER_BUCKET);
        boolean bottle = held.is(Items.GLASS_BOTTLE);
        boolean emptyHand = hand == InteractionHand.MAIN_HAND && held.isEmpty()
                && !player.getOffhandItem().is(Items.WATER_BUCKET) && !player.getOffhandItem().is(Items.GLASS_BOTTLE);
        if (!waterBucket && !bottle && !emptyHand) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof CharovarBlockEntity charovar) {
            if (waterBucket) {
                if (charovar.addWater()) {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.BUCKET)));
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.75F, 1.0F);
                    showStatus(player, charovar);
                } else if (charovar.getRemainingPortions() > 0) {
                    showStatus(player, charovar);
                } else {
                    message(player, "full");
                }
            } else if (bottle) {
                if (charovar.getRemainingPortions() == 0 && !charovar.canBrew()) {
                    showStatus(player, charovar);
                } else {
                    ItemStack result = charovar.bottle(serverPlayer);
                    if (result.isEmpty()) {
                        message(player, "no_result", charovar.getStirs());
                    } else {
                        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, result, false));
                        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.75F, 1.0F);
                        message(player, "portions", charovar.getRemainingPortions());
                    }
                }
            } else if (player.isShiftKeyDown()) {
                charovar.discardBatch();
                message(player, "cleared");
            } else if (charovar.stir()) {
                level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.3F, 1.3F);
                message(player, "stirs", charovar.getStirs());
            } else {
                showStatus(player, charovar);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !state.getValue(BOILING) || !(entity instanceof ItemEntity item) || !item.isAlive()) {
            return;
        }
        double x = item.getX() - pos.getX();
        double y = item.getY() - pos.getY();
        double z = item.getZ() - pos.getZ();
        if (x < 0.2 || x > 0.8 || z < 0.2 || z > 0.8 || y < 0.7
                || !(level.getBlockEntity(pos) instanceof CharovarBlockEntity charovar)) {
            return;
        }
        ItemStack stack = item.getItem();
        if (charovar.addIngredient(stack)) {
            if (stack.getCount() == 1) {
                item.discard();
            } else {
                item.setItem(stack.copyWithCount(stack.getCount() - 1));
            }
            level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.35F, 1.15F);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof CharovarBlockEntity charovar) {
            charovar.dropIngredients();
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(BOILING) && random.nextInt(3) == 0
                && level.getBlockEntity(pos) instanceof CharovarBlockEntity charovar && charovar.getWater() > 0) {
            double x = pos.getX() + 0.3 + random.nextDouble() * 0.4;
            double z = pos.getZ() + 0.3 + random.nextDouble() * 0.4;
            double y = pos.getY() + charovar.getLiquidSurfaceHeight();
            level.addParticle(ParticleTypes.BUBBLE_POP, x, y + 0.02, z, 0, 0.04, 0);
            level.addParticle(ParticleTypes.CLOUD, x, y + 0.2, z, 0, 0.025, 0);
        }
    }

    private static void showStatus(Player player, CharovarBlockEntity charovar) {
        if (charovar.getRemainingPortions() > 0) {
            message(player, "portions", charovar.getRemainingPortions());
        } else if (charovar.getWater() < CharovarBlockEntity.WATER_CAPACITY) {
            message(player, "water", charovar.getWater(), CharovarBlockEntity.WATER_CAPACITY);
        } else if (!charovar.hasFire()) {
            message(player, "fire");
        } else {
            message(player, charovar.canBrew() ? "ingredients" : "heating");
        }
    }

    private static void message(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(MESSAGE + key, args), true);
    }
}
