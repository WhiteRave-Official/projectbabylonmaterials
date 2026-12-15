package com.rave.projectbabylonmaterials.entity;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.alchemy.Concentrate;
import com.rave.projectbabylonmaterials.init.PBMEntities;
import com.rave.projectbabylonmaterials.init.PBMItems;
import com.rave.projectbabylonmaterials.item.custom.ConcentrateItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;

public final class ConcentrateFlask extends ThrowableItemProjectile {
    public static final ResourceKey<DamageType> FLAME = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(ProjectBabylonMaterials.MODID, "concentrate_flame"));
    private static final double RADIUS = 3.0D;

    public ConcentrateFlask(EntityType<? extends ConcentrateFlask> type, Level level) {
        super(type, level);
    }

    public ConcentrateFlask(Level level, LivingEntity owner, ItemStack item) {
        super(PBMEntities.CONCENTRATE_FLASK.get(), owner, level);
        setItem(item);
    }

    @Override
    protected Item getDefaultItem() {
        return PBMItems.ELIXIR_9.get();
    }

    @Override
    protected float getGravity() {
        return 0.05F;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount >= 160) {
            discard();
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(level() instanceof ServerLevel level) || isRemoved()) {
            return;
        }
        if (getItem().getItem() instanceof ConcentrateItem item) {
            var type = item.concentrate();
            var center = hit.getLocation();
            var owner = getOwner();
            DamageSource flame = type == Concentrate.FLAME
                    ? new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(FLAME), this, owner)
                    : null;
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(RADIUS),
                    candidate -> candidate.isAlive() && !candidate.isSpectator() && canAffect(owner, candidate)
                            && candidate.getBoundingBox().distanceToSqr(center) <= RADIUS * RADIUS)) {
                type.onSplash(target, owner, flame);
            }
            level.levelEvent(2002, BlockPos.containing(center), type.color());
            if (type == Concentrate.FLAME) {
                level.sendParticles(ParticleTypes.FLAME, center.x, center.y + 0.25D, center.z, 42, 0.9D, 0.45D, 0.9D, 0.04D);
            }
        }
        discard();
    }

    private static boolean canAffect(Entity owner, LivingEntity target) {
        if (target == owner || owner != null && owner.isAlliedTo(target)) {
            return false;
        }
        return !(owner instanceof Player player && target instanceof Player other) || player.canHarmPlayer(other);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
