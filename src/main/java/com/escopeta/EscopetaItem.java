package com.escopeta;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EscopetaItem extends Item {
    public EscopetaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(player, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.6f, 1.6f);

        if (level instanceof ServerLevel server) {
            for (int i = 0; i < 8; i++) {
                BalaEntity bala = new BalaEntity(EscopetaMod.BALA_DISPARADA, player, server);
                bala.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, 3.2f, 5f);
                server.addFreshEntity(bala);
            }
            Vec3 boca = player.getEyePosition().add(player.getLookAngle().scale(1.4));
            server.sendParticles(ParticleTypes.FLAME, boca.x, boca.y - 0.2, boca.z, 8, 0.05, 0.05, 0.05, 0.04);
            server.sendParticles(ParticleTypes.LARGE_SMOKE, boca.x, boca.y - 0.2, boca.z, 5, 0.05, 0.05, 0.05, 0.02);
        }
        player.getCooldowns().addCooldown(this, 16);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
