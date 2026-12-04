package uk.aste.kqc;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;

public final class ChargedMark {
    private static final DustParticleEffect BLUE = new DustParticleEffect(0x68ACFF, 0.9F);

    private ChargedMark() {}

    public static void strike(ServerWorld world, LivingEntity target) {
        var bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, world);
        bolt.refreshPositionAfterTeleport(target.getPos());
        world.spawnEntity(bolt);
    }

    public static void showAura(ServerWorld world, LivingEntity carrier, int ticks) {
        double radius = carrier.getWidth() * 0.58 + 0.09;
        for (int i = 0; i < 6; i++) {
            double phase = ticks * 0.25 + i * Math.PI / 3;
            double x = carrier.getX() + radius * Math.cos(phase);
            double z = carrier.getZ() + radius * Math.sin(phase);
            double y = carrier.getBodyY(0.12 + 0.76 * ((i + ticks / 4) % 6) / 5);
            world.spawnParticles(BLUE, x, y, z, 1, 0.02, 0.06, 0.02, 0);
        }
        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, carrier.getX(), carrier.getBodyY(0.5),
            carrier.getZ(), 3, radius, carrier.getHeight() * 0.35, radius, 0.025);
    }
}
