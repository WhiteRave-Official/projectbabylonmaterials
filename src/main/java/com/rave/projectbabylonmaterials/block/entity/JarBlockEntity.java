package com.rave.projectbabylonmaterials.block.entity;

import com.rave.projectbabylonmaterials.block.custom.JarBlock;
import com.rave.projectbabylonmaterials.init.PBMBlockEntities;
import com.rave.projectbabylonmaterials.item.custom.DecoctionItem;
import com.rave.projectbabylonmaterials.item.custom.MixedDecoctionItem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class JarBlockEntity extends BlockEntity {
    public static final int CAPACITY = 5;

    private ItemStack contents = ItemStack.EMPTY;
    private int portions;
    private int color = -1;

    public JarBlockEntity(BlockPos pos, BlockState state) {
        super(PBMBlockEntities.JAR.get(), pos, state);
    }

    public static boolean canStore(ItemStack stack) {
        return stack.is(Items.POTION) || stack.getItem() instanceof DecoctionItem;
    }

    public boolean canFill(ItemStack stack) {
        return portions < CAPACITY && canStore(stack)
                && (contents.isEmpty() || ItemStack.isSameItemSameTags(contents, stack));
    }

    public boolean isEmpty() {
        return portions == 0;
    }

    public int liquidColor() {
        return color;
    }

    public void fill(ItemStack stack) {
        if (!canFill(stack)) return;
        if (isEmpty()) {
            contents = stack.copyWithCount(1);
            color = colorOf(contents);
        }
        portions++;
        updateContents();
    }

    public ItemStack drain() {
        if (isEmpty()) return ItemStack.EMPTY;
        ItemStack bottle = contents.copy();
        if (--portions == 0) {
            contents = ItemStack.EMPTY;
            color = -1;
        }
        updateContents();
        return bottle;
    }

    public void copyContentsTo(ItemStack jar) {
        if (!isEmpty()) BlockItem.setBlockEntityData(jar, getType(), saveWithoutMetadata());
    }

    public static int modelLevel(int portions) {
        return portions >= CAPACITY ? 4 : Math.min(portions, 3);
    }

    public static int storedPortions(ItemStack jar) {
        CompoundTag tag = BlockItem.getBlockEntityData(jar);
        return tag == null || !tag.contains("Contents") ? 0 : Mth.clamp(tag.getInt("Portions"), 0, CAPACITY);
    }

    public static ItemStack storedContents(ItemStack jar) {
        CompoundTag tag = BlockItem.getBlockEntityData(jar);
        if (tag == null || tag.getInt("Portions") <= 0) return ItemStack.EMPTY;
        ItemStack bottle = ItemStack.of(tag.getCompound("Contents"));
        return canStore(bottle) ? bottle : ItemStack.EMPTY;
    }

    public static int colorOf(ItemStack bottle) {
        if (bottle.getItem() instanceof MixedDecoctionItem) return MixedDecoctionItem.color(bottle);
        if (bottle.getItem() instanceof DecoctionItem decoction) return decoction.liquidColor();
        return bottle.is(Items.POTION) ? PotionUtils.getColor(bottle) : -1;
    }

    private void updateContents() {
        setChanged();
        if (level == null || level.isClientSide) return;
        BlockState state = getBlockState();
        BlockState next = state.setValue(JarBlock.LEVEL, modelLevel(portions));
        if (state != next) level.setBlock(worldPosition, next, Block.UPDATE_CLIENTS);
        else level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ItemStack bottle = ItemStack.of(tag.getCompound("Contents"));
        portions = canStore(bottle) ? Mth.clamp(tag.getInt("Portions"), 0, CAPACITY) : 0;
        contents = isEmpty() ? ItemStack.EMPTY : bottle.copyWithCount(1);
        color = colorOf(contents);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!isEmpty()) {
            tag.put("Contents", contents.save(new CompoundTag()));
            tag.putInt("Portions", portions);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Color", color);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        int nextColor = tag.getInt("Color");
        if (color == nextColor) return;
        color = nextColor;
        if (level != null && level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) handleUpdateTag(tag);
    }
}
