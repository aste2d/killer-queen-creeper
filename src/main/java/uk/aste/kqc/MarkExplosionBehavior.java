package uk.aste.kqc;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.explosion.ExplosionBehavior;

public final class MarkExplosionBehavior extends ExplosionBehavior {
    private final Entity carrier;
    private final float originalDamage;

    private final boolean inWater;
    private final boolean electrified;
    private final List<LivingEntity> struck = new ArrayList<>();

    public MarkExplosionBehavior(Entity carrier, float originalDamage, boolean inWater, boolean electrified) {
        this.carrier = carrier;
        this.inWater = inWater;
        this.electrified = electrified;
        this.originalDamage = originalDamage;
    }

    @Override
    public boolean shouldDamage(Explosion explosion, Entity target) {
        return (target != carrier || originalDamage != 0) && super.shouldDamage(explosion, target);
    }

    @Override
    public float calculateDamage(Explosion explosion, Entity target, float exposure) {
        if (electrified && target != carrier && exposure > 0 && target instanceof LivingEntity living && living.isAlive() && !living.isSpectator()
                && !(living instanceof ServerPlayerEntity player && player.isCreative())) {
            struck.add(living);
        }
        if (target != carrier) return super.calculateDamage(explosion, target, exposure);
        float base = originalDamage >= 0 ? originalDamage : super.calculateDamage(explosion, target, exposure);
        return inWater ? base * 0.5F : base;
    }

    public void strikeTargets(ServerWorld world) {
        for (LivingEntity target : struck) ChargedMark.strike(world, target);
    }
}
