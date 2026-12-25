package com.escopeta;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class BalaEntity extends ThrowableItemProjectile {
    public BalaEntity(EntityType<? extends BalaEntity> type, Level level) {
        super(type, level);
    }

    public BalaEntity(EntityType<? extends BalaEntity> type, LivingEntity owner, Level level) {
        super(type, owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return EscopetaMod.BALA;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            level().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0, 0);
        } else if (tickCount > 10) {
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult golpe) {
        super.onHitEntity(golpe);
        if (!level().isClientSide() && golpe.getEntity() != getOwner()) {
            golpe.getEntity().invulnerableTime = 0; // para que cuenten todas las balas
            golpe.getEntity().hurt(damageSources().thrown(this, getOwner()), 2.5f);
        }
    }

    @Override
    protected void onHit(HitResult resultado) {
        super.onHit(resultado);
        if (!level().isClientSide()) discard();
    }
}
