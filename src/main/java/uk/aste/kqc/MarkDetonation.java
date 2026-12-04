package uk.aste.kqc;

import java.util.Comparator;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.explosion.ExplosionBehavior;
import net.minecraft.world.explosion.ExplosionImpl;

public final class MarkDetonation {
    private MarkDetonation() {}

    private static boolean eligible(LivingEntity entity, LivingEntity carrier) {
        return entity != carrier && entity.isAlive() && !entity.isSpectator()
            && !(entity instanceof ServerPlayerEntity player && player.isCreative());
    }

    public static void run(ServerWorld world, LivingEntity carrier, boolean charged, boolean electrified, float damage) {
        var settings = AnnouncementSettings.get(world.getServer());
        var mode = settings.lightning(AnnouncementSettings.Stage.VICTIM);
        var blast = settings.chain(AnnouncementSettings.Channel.EXPLOSION);
        var bolt = settings.chain(AnnouncementSettings.Channel.LIGHTNING);
        boolean victimBolts = electrified && mode.victim();
        boolean boltTransfer = victimBolts && bolt.enabled();
        float power = charged ? 6F : 3F;
        boolean skip = false;
        if (blast.enabled() || boltTransfer) {
            var origin = carrier.getPos();
            var vanilla = new ExplosionBehavior();
            var preview = new ExplosionImpl(world, null, null, vanilla, origin, power, false, Explosion.DestructionType.KEEP);
            var targets = world.getEntitiesByClass(LivingEntity.class, carrier.getBoundingBox().expand(power * 2),
                e -> eligible(e, carrier) && e.squaredDistanceTo(origin) <= 4 * power * power
                    && ExplosionImpl.calculateReceivedDamage(origin, e) > 0);
            if (blast.enabled() && transfer(targets, origin, origin, blast, charged, electrified, preview, vanilla) && blast.skip()) return;
            if (boltTransfer) {
                for (var target : targets) {
                    Vec3d p = target.getPos();
                    var area = new Box(p.x - 3, p.y - 3, p.z - 3, p.x + 3, p.y + 9, p.z + 3);
                    var hit = world.getEntitiesByClass(LivingEntity.class, area, e -> eligible(e, carrier));
                    if (transfer(hit, p, origin, bolt, charged, electrified, preview, vanilla) && bolt.skip()) skip = true;
                    ChargedMark.strike(world, target);
                }
            }
        }
        if (electrified && mode.source()) ChargedMark.strike(world, carrier);
        if (skip) return;
        boolean wet = carrier.isTouchingWater();
        if (wet && carrier instanceof ServerPlayerEntity player) HearingAccess.award(player, HearingAccess.WATER);
        var behavior = new MarkExplosionBehavior(carrier, damage, wet, victimBolts && !boltTransfer);
        world.createExplosion(null, null, behavior, carrier.getPos(), power, false,
            !wet && settings.griefing() ? World.ExplosionSourceType.MOB : World.ExplosionSourceType.NONE);
        behavior.strikeTargets(world);
    }

    private static boolean transfer(List<LivingEntity> candidates, Vec3d origin, Vec3d carrierPosition, AnnouncementSettings.ChainRule rule,
            boolean charged, boolean electrified, ExplosionImpl preview, ExplosionBehavior vanilla) {
        candidates.sort(Comparator.<LivingEntity>comparingDouble(e -> e.squaredDistanceTo(origin)).thenComparing(LivingEntity::getUuid));
        int count = 0;
        for (var target : candidates) {
            float exposure = ExplosionImpl.calculateReceivedDamage(preview.getPosition(), target);
            float damage = target.blockedByShield(preview.getDamageSource()) ? 0 : Math.max(0, vanilla.calculateDamage(preview, target, exposure));
            var receipt = ((KillerQueen)target).kqc$tryMark(charged, electrified, damage);
            if (receipt == KillerQueen.Receipt.REJECTED) continue;
            if (receipt == KillerQueen.Receipt.NEW) {
                var pushFrom = target.getX() == origin.x && target.getZ() == origin.z ? carrierPosition : origin;
                double radius = charged ? 8 : 5;
                double distance = Math.min(radius, Math.sqrt(target.squaredDistanceTo(origin)));
                target.takeKnockback(0.25 + 0.65 * (1 - distance / radius),
                    pushFrom.x - target.getX(), pushFrom.z - target.getZ());
                target.velocityModified = true;
            }
            if (++count == rule.limit()) break;
        }
        return count > 0;
    }
}
