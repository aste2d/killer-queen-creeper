package uk.aste.kqc;

import net.minecraft.particle.TrailParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** One green dotted ring at the feet, synchronized with the countdown beep. */
public final class MarkPulse {
    public static void show(ServerWorld world, LivingEntity entity) {
        double radius = entity.getWidth() * 0.55 + 0.16;
        for (var viewer : world.getPlayers(p -> p.squaredDistanceTo(entity) <= 32 * 32)) {
            for (int i = 0; i < 12; i++) {
                double angle = i * Math.PI * 2 / 12;
                Vec3d p = entity.getPos().add(radius * Math.cos(angle), 0.06, radius * Math.sin(angle));
                world.spawnParticles(viewer, new TrailParticleEffect(p, 0x10FF24, 2),
                    true, false, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
        }
    }
}
