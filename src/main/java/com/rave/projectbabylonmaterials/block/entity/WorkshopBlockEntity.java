package com.rave.projectbabylonmaterials.block.entity;

import com.rave.projectbabylonmaterials.block.custom.CharovarBlock;
import com.rave.projectbabylonmaterials.init.PBMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class WorkshopBlockEntity extends BlockEntity implements GeoBlockEntity {
    private static final String CONTROLLER = "charovar";
    private static final String USE_TRIGGER = "use";
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation USE = RawAnimation.begin().thenPlay("use");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public WorkshopBlockEntity(BlockPos pos, BlockState state) {
        super(PBMBlockEntities.WORKSHOP.get(), pos, state);
    }

    public static WorkshopBlockEntity create(BlockPos pos, BlockState state) {
        return state.getBlock() instanceof CharovarBlock ? new CharovarBlockEntity(pos, state) : new WorkshopBlockEntity(pos, state);
    }

    public void playUseAnimation() {
        triggerAnim(CONTROLLER, USE_TRIGGER);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        if (getBlockState().getBlock() instanceof CharovarBlock) {
            controllers.add(new AnimationController<>(this, CONTROLLER, 0, state -> state.setAndContinue(IDLE))
                    .triggerableAnim(USE_TRIGGER, USE));
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
