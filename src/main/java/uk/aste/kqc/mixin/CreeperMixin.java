package uk.aste.kqc.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.event.GameEvent;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.explosion.ExplosionBehavior;
import net.minecraft.world.explosion.ExplosionImpl;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.aste.kqc.KillerQueen;
import uk.aste.kqc.ChargedMark;
import uk.aste.kqc.AnnouncementSettings;

@Mixin(CreeperEntity.class)
abstract class CreeperMixin {
    @Shadow private int explosionRadius;

    @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method = "explode", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/World$ExplosionSourceType;MOB:Lnet/minecraft/world/World$ExplosionSourceType;"))
    private net.minecraft.world.World.ExplosionSourceType kqc$terrain(net.minecraft.world.World.ExplosionSourceType interaction) {
        var level = ((CreeperEntity)(Object)this).getWorld();
        if (level instanceof ServerWorld world && !AnnouncementSettings.get(world.getServer()).griefing())
            return net.minecraft.world.World.ExplosionSourceType.NONE;
        return interaction;
    }

    @Inject(method = "explode", at = @At("HEAD"), cancellable = true)
    private void kqc$pulse(CallbackInfo callback) {
        CreeperEntity creeper = (CreeperEntity)(Object)this;
        if (!(creeper.getWorld() instanceof ServerWorld world)) return;
        var settings = AnnouncementSettings.get(world.getServer());
        if (settings.creeperMode() == AnnouncementSettings.CreeperMode.VANILLA) return;
        callback.cancel();
        double radius = creeper.isCharged() ? 8 : 5;
        Vec3d origin = new Vec3d(creeper.getX(), creeper.getBodyY(0.5), creeper.getZ());
        if (!settings.creeperExplosion()) {
            world.playSound(null, creeper.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                SoundCategory.HOSTILE, 1.0F, 1.35F);
            world.spawnParticles(ParticleTypes.POOF, origin.x, origin.y, origin.z, 8, 0.35, 0.25, 0.35, 0.06);
            creeper.emitGameEvent(GameEvent.EXPLODE);
        }
        float power = Math.max(0, explosionRadius) * (creeper.isCharged() ? 2F : 1F);
        ExplosionBehavior behavior = new ExplosionBehavior();
        // Geometry and damage source only. This explosion is never executed.
        ExplosionImpl original = new ExplosionImpl(world, creeper, null, behavior, creeper.getPos(),
            power, false, Explosion.DestructionType.KEEP);
        var lightning = settings.lightning(AnnouncementSettings.Stage.CREEPER);
        if (creeper.isCharged() && lightning.source()) ChargedMark.strike(world, creeper);
        var targets = world.getEntitiesByClass(LivingEntity.class,
                creeper.getBoundingBox().expand(radius), e -> e != creeper && e.isAlive() && !e.isSpectator());
        targets.sort(java.util.Comparator.<LivingEntity>comparingDouble(creeper::distanceTo).thenComparing(LivingEntity::getUuid));
        int marked = 0;
        for (LivingEntity target : targets) {
            if (target instanceof ServerPlayerEntity player && player.isCreative()) continue;
            double distance = creeper.distanceTo(target);
            if (distance >= radius) continue;
            if (world.raycast(new RaycastContext(origin, target.getEyePos(), RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE, creeper)).getType() != HitResult.Type.MISS) continue;
            target.takeKnockback(0.25 + 0.65 * (1 - distance / radius),
                creeper.getX() - target.getX(), creeper.getZ() - target.getZ());
            target.velocityModified = true;
            float damage = 0;
            if (power > 0 && distance <= 2 * power && !target.blockedByShield(original.getDamageSource())) {
                float exposure = ExplosionImpl.calculateReceivedDamage(creeper.getPos(), target);
                damage = behavior.calculateDamage(original, target, exposure);
            }
            var mark = (KillerQueen) target;
            if (mark.kqc$remainingTicks() > 0) {
                mark.kqc$mark(creeper.isCharged(), damage);
            } else if (settings.initialLimit() == 0 || marked < settings.initialLimit()) {
                mark.kqc$mark(creeper.isCharged(), damage);
                if (mark.kqc$remainingTicks() > 0) marked++;
            }
            if (creeper.isCharged() && lightning.victim()) ChargedMark.strike(world, target);
        }
        if (settings.creeperExplosion() && power > 0) {
            world.createExplosion(creeper, null, uk.aste.kqc.InitialExplosionBehavior.INSTANCE, creeper.getPos(), power, false,
                settings.griefing() ? net.minecraft.world.World.ExplosionSourceType.MOB : net.minecraft.world.World.ExplosionSourceType.NONE);
        }
        if (marked > 0) uk.aste.kqc.MarkBurst.show(world, origin);
        creeper.discard();
    }
}
