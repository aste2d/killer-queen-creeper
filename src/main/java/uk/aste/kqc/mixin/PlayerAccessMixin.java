package uk.aste.kqc.mixin;

import net.minecraft.text.Text;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.aste.kqc.HearingAccess;
import uk.aste.kqc.KillerQueen;

@Mixin(ServerPlayerEntity.class)
abstract class PlayerAccessMixin {
    @Unique private static final int KQC_NEARBY_RADIUS = 16;
    @Unique private ServerBossBar kqc$nearbyBar;

    @Inject(method = "tick", at = @At("TAIL"))
    private void kqc$nearbyMarks(CallbackInfo ci) {
        var viewer = (ServerPlayerEntity)(Object)this;
        if (!viewer.isAlive() || !viewer.getCommandTags().contains(HearingAccess.TAG)) {
            kqc$clearNearbyBar();
            return;
        }
        if (viewer.age % 4 != 0) return;
        var nearby = viewer.getServerWorld().getEntitiesByClass(LivingEntity.class,
            viewer.getBoundingBox().expand(KQC_NEARBY_RADIUS), target -> target != viewer && target.isAlive()
                && target.squaredDistanceTo(viewer) <= KQC_NEARBY_RADIUS * KQC_NEARBY_RADIUS
                && ((KillerQueen)target).kqc$markProgress() > 0);
        if (nearby.isEmpty()) {
            kqc$clearNearbyBar();
            return;
        }
        KillerQueen earliest = (KillerQueen)nearby.getFirst();
        for (var target : nearby) {
            var mark = (KillerQueen)target;
            if (mark.kqc$remainingTicks() < earliest.kqc$remainingTicks()) earliest = mark;
        }
        if (kqc$nearbyBar == null) {
            kqc$nearbyBar = new ServerBossBar(Text.empty(), BossBar.Color.YELLOW, BossBar.Style.NOTCHED_10);
        }
        kqc$nearbyBar.setPercent(earliest.kqc$markProgress());
        kqc$nearbyBar.addPlayer(viewer);
    }

    @Unique private void kqc$clearNearbyBar() {
        if (kqc$nearbyBar == null) return;
        kqc$nearbyBar.clearPlayers();
        kqc$nearbyBar = null;
    }

    @Inject(method = "copyFrom", at = @At("TAIL"))
    private void kqc$copyPreference(ServerPlayerEntity old, boolean alive, CallbackInfo ci) {
        if (old.getCommandTags().contains(HearingAccess.TAG))
            ((ServerPlayerEntity)(Object)this).addCommandTag(HearingAccess.TAG);
        if (old.getCommandTags().contains(HearingAccess.DISMISSED))
            ((ServerPlayerEntity)(Object)this).addCommandTag(HearingAccess.DISMISSED);
        ((PlayerAccessMixin)(Object)old).kqc$clearNearbyBar();
        ((KillerQueen)old).kqc$disarm();
        ((KillerQueen)old).kqc$transferTo((ServerPlayerEntity)(Object)this);
    }
}
