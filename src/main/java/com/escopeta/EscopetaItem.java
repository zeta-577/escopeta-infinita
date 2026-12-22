package com.escopeta;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EscopetaItem extends Item {
    private static final int PERDIGONES = 8;
    private static final float DANO = 2.5f;       // por perdigón (2 = 1 corazón)
    private static final double ALCANCE = 20;     // en bloques
    private static final double DISPERSION = 0.08;
    private static final int ESPERA = 16;         // ticks (20 = 1 segundo)

    public EscopetaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(player, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.6f, 1.6f);

        if (level instanceof ServerLevel server) {
            disparar(server, player);
        }
        player.getCooldowns().addCooldown(this, ESPERA);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void disparar(ServerLevel level, Player player) {
        Vec3 inicio = player.getEyePosition();
        Vec3 mira = player.getLookAngle();
        Map<Entity, Float> golpes = new HashMap<>();

        for (int i = 0; i < PERDIGONES; i++) {
            Vec3 dir = mira.add(
                    level.random.nextGaussian() * DISPERSION / 2,
                    level.random.nextGaussian() * DISPERSION / 2,
                    level.random.nextGaussian() * DISPERSION / 2).normalize();
            Vec3 fin = inicio.add(dir.scale(ALCANCE));

            // Los bloques frenan el perdigón
            HitResult bloque = level.clip(new ClipContext(inicio, fin,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (bloque.getType() != HitResult.Type.MISS) {
                fin = bloque.getLocation();
            }

            EntityHitResult golpe = ProjectileUtil.getEntityHitResult(level, player, inicio, fin,
                    player.getBoundingBox().expandTowards(fin.subtract(inicio)).inflate(1),
                    e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator());
            if (golpe != null) {
                golpes.merge(golpe.getEntity(), DANO, Float::sum);
                fin = golpe.getLocation();
            }
            level.sendParticles(ParticleTypes.SMOKE, fin.x, fin.y, fin.z, 3, 0, 0, 0, 0.01);
        }

        // Se suma el daño para que cuenten todos los perdigones
        golpes.forEach((entidad, dano) ->
                entidad.hurt(level.damageSources().playerAttack(player), dano));
    }
}
