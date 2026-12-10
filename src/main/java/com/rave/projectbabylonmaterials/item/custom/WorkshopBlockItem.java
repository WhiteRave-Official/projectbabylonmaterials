package com.rave.projectbabylonmaterials.item.custom;

import com.rave.projectbabylonmaterials.client.render.WorkshopItemRenderer;
import java.util.function.Consumer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public final class WorkshopBlockItem extends BlockItem {
    public WorkshopBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(WorkshopItemRenderer.extension(this::getBlock));
    }
}
