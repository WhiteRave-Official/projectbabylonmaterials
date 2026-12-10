package com.rave.projectbabylonmaterials.block.entity;

import com.rave.projectbabylonmaterials.init.PBMBlockEntities;
import com.rave.projectbabylonmaterials.init.PBMBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class WorkshopBlockEntity extends BlockEntity implements GeoBlockEntity {
    private static final String CONTROLLER = "charovar";
    private static final String USE_TRIGGER = "use";
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation USE = RawAnimation.begin().thenPlay("use");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public WorkshopBlockEntity(BlockPos pos, BlockState state) {
        super(PBMBlockEntities.WORKSHOP.get(), pos, state);
    }

    public void playUseAnimation() {
        triggerAnim(CONTROLLER, USE_TRIGGER);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        if (getBlockState().is(PBMBlocks.CHAROVAR.get()) || getBlockState().is(PBMBlocks.UPGRADED_CHAROVAR.get())) {
            controllers.add(new AnimationController<>(this, CONTROLLER, 0, state -> state.setAndContinue(IDLE))
                    .triggerableAnim(USE_TRIGGER, USE));
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
