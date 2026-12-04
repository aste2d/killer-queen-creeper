package uk.aste.kqc.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.server.world.ServerWorld;
import uk.aste.kqc.ChargedMark;
import uk.aste.kqc.AnnouncementSettings;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.text.Text;
import net.minecraft.particle.DustParticleEffect;
import uk.aste.kqc.HearingAccess;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.*;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.aste.kqc.KillerQueen;
import uk.aste.kqc.MarkExplosionBehavior;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin implements KillerQueen {
    @Unique private long kqc$receivedTick = Long.MIN_VALUE;
    @Unique private long kqc$chainBlockedUntil;
    @Unique private long kqc$now() { return kqc$entity().getWorld().getTime(); }
    @Unique private int kqc$ticks;
    @Unique private int kqc$duration = 200;
    @Unique private boolean kqc$charged;
    @Unique private boolean kqc$electrified;
    @Unique private float kqc$originalDamage = -1;

    @Unique private LivingEntity kqc$entity() { return (LivingEntity)(Object)this; }

    @Unique private boolean kqc$isImmune() {
        return kqc$entity() instanceof CatEntity || kqc$entity() instanceof OcelotEntity;
    }

    @Override public void kqc$mark(boolean charged, float originalDamage) {
        if (kqc$isImmune()) return;
        if (kqc$ticks > 0) {
            kqc$electrified |= charged;
            return;
        }
        kqc$applyMark(charged, charged, originalDamage);
    }

    @Override public Receipt kqc$tryMark(boolean charged, boolean electrified, float originalDamage) {
        long now = kqc$now();
        if (kqc$ticks > 0 && kqc$receivedTick == now) return Receipt.SHARED;
        if (now < kqc$chainBlockedUntil || !kqc$applyMark(charged, electrified, originalDamage)) return Receipt.REJECTED;
        kqc$receivedTick = now;
        return Receipt.NEW;
    }

    @Unique private boolean kqc$applyMark(boolean charged, boolean electrified, float originalDamage) {
        if (kqc$ticks > 0 || kqc$isImmune()) return false;
        kqc$duration = AnnouncementSettings.get(((ServerWorld)kqc$entity().getWorld()).getServer()).markSeconds() * 20;
        kqc$receivedTick = Long.MIN_VALUE;
        kqc$ticks = kqc$duration;
        kqc$charged = charged;
        kqc$electrified = electrified;
        kqc$originalDamage = originalDamage;
        kqc$updateBar();
        kqc$beep((ServerWorld) kqc$entity().getWorld());
        return true;
    }

    @Unique private ServerBossBar kqc$bar;
    @Unique private static final DustParticleEffect KQC_GREEN = new DustParticleEffect(0x75D946, 0.78F);
    @Unique private static final DustParticleEffect KQC_LIME = new DustParticleEffect(0xB6F46C, 0.63F);

    @Unique private void kqc$updateBar() {
        if (!(kqc$entity() instanceof ServerPlayerEntity player)) return;
        if (!player.getCommandTags().contains(HearingAccess.TAG)) {
            kqc$hideBar();
            return;
        }
        if (kqc$bar == null) {
            kqc$bar = new ServerBossBar(Text.empty(), BossBar.Color.GREEN, BossBar.Style.NOTCHED_10);
            kqc$bar.setPercent(kqc$markProgress());
            kqc$bar.addPlayer(player);
        } else {
            kqc$bar.setPercent(kqc$markProgress());
        }
    }

    @Unique private void kqc$hideBar() {
        if (kqc$bar != null) {
            kqc$bar.clearPlayers();
            kqc$bar = null;
        }
    }

    @Unique private void kqc$flakes(ServerWorld world, int count) {
        LivingEntity e = kqc$entity();
        // Force only this gameplay cue and keep its audience within the vanilla particle radius.
        var viewers = world.getPlayers(viewer -> viewer.squaredDistanceTo(e) <= 32 * 32);
        if (viewers.isEmpty()) return;
        for (int i = 0; i < count; i++) {
            double angle = world.random.nextDouble() * Math.PI * 2;
            double radius = e.getWidth() * 0.55;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            double y = e.getBodyY(0.3 + world.random.nextDouble() * 0.4);
            for (var viewer : viewers) {
                world.spawnParticles(viewer, i % 2 == 0 ? KQC_GREEN : KQC_LIME, true, false,
                    e.getX() + radius * dx, y, e.getZ() + radius * dz, 0, 0.12 * dx, -1, 0.12 * dz, 0.16);
            }
        }
        if (e instanceof ServerPlayerEntity player) {
            // Body-level flakes are usually below the first-person camera.
            Vec3d front = player.getRotationVec(1.0F);
            Vec3d side = Vec3d.fromPolar(0, player.getYaw() + 90);
            Vec3d down = front.crossProduct(side);
            double offset = world.random.nextBoolean() ? 0.34 : -0.34;
            Vec3d cue = player.getEyePos().add(front.multiply(0.95)).add(side.multiply(offset)).add(down.multiply(0.18));
            world.spawnParticles(player, KQC_GREEN, true, false, cue.x, cue.y, cue.z, 0, 0, -1, 0, 0.12);
        }
    }

    @Override public int kqc$remainingTicks() { return kqc$ticks; }

    @Override public float kqc$markProgress() {
        return kqc$ticks / (float) kqc$duration;
    }

    @WrapOperation(method = "consumeItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;finishUsing(Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;)Lnet/minecraft/item/ItemStack;"))
    private ItemStack kqc$finishDrink(ItemStack stack, World world, LivingEntity user, Operation<ItemStack> original) {
        boolean markedMilk = kqc$ticks > 0 && stack.isOf(Items.MILK_BUCKET);
        ItemStack result = original.call(stack, world, user);
        if (markedMilk && kqc$ticks == 0 && user instanceof ServerPlayerEntity player) {
            HearingAccess.award(player, HearingAccess.MILK);
        }
        return result;
    }

    @Override public boolean kqc$disarm() {
        if (kqc$ticks == 0) return false;
        kqc$chainBlockedUntil = kqc$now() + 10;
        kqc$ticks = 0;
        kqc$hideBar();
        return true;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void kqc$tick(CallbackInfo ci) {
        if (kqc$ticks == 0) return;
        LivingEntity carrier = kqc$entity();
        if (!(carrier.getWorld() instanceof ServerWorld world)) return;
        if (kqc$isImmune() || !carrier.isAlive() || carrier.isSpectator()
                || carrier instanceof ServerPlayerEntity player && player.isCreative()) {
            kqc$disarm();
            return;
        }
        if (--kqc$ticks == 0) {
            kqc$chainBlockedUntil = kqc$now() + 10;
            kqc$hideBar();
            uk.aste.kqc.MarkDetonation.run(world, carrier, kqc$charged, kqc$electrified, kqc$originalDamage);
            return;
        }
        kqc$updateBar();
        if (kqc$ticks % 8 == 0) kqc$flakes(world, 2);
        if (kqc$electrified && kqc$ticks % 4 == 0) ChargedMark.showAura(world, carrier, kqc$ticks);
        int interval = kqc$ticks > 120 ? 40 : kqc$ticks > 80 ? 20 : kqc$ticks > 40 ? 10 : kqc$ticks > 12 ? 5 : 3;
        if (kqc$ticks % interval == 0) kqc$beep(world);
    }

    @Unique private void kqc$beep(ServerWorld world) {
        kqc$flakes(world, 6);
        world.playSound(null, kqc$entity().getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(),
            SoundCategory.HOSTILE, 0.8F, 1F + (1F - kqc$markProgress()) * (5F / 6F));
    }

    @Inject(method = "clearStatusEffects", at = @At("RETURN"), cancellable = true)
    private void kqc$clear(CallbackInfoReturnable<Boolean> result) {
        if (kqc$disarm()) result.setReturnValue(true);
    }

    @Override public void kqc$transferTo(LivingEntity replacement) {
        if (kqc$ticks == 0 && kqc$now() >= kqc$chainBlockedUntil) return;
        var mark = (KillerQueen)replacement;
        mark.kqc$restore(kqc$ticks, kqc$duration, kqc$charged, kqc$electrified, kqc$originalDamage, kqc$chainBlockedUntil, kqc$receivedTick);
    }

    @Override public void kqc$restore(int ticks, int duration, boolean charged, boolean electrified, float damage, long chainBlockedUntil, long receivedTick) {
        kqc$receivedTick = receivedTick;
        kqc$chainBlockedUntil = chainBlockedUntil;
        kqc$duration = duration;
        kqc$ticks = ticks;
        kqc$charged = charged;
        kqc$electrified = electrified;
        kqc$originalDamage = damage;
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void kqc$save(NbtCompound nbt, CallbackInfo ci) {
        if (kqc$chainBlockedUntil > kqc$now()) nbt.putLong("KqcChainBlockedUntil", kqc$chainBlockedUntil);
        if (kqc$ticks > 0) {
            nbt.putInt("KqcDuration", kqc$duration);
            nbt.putInt("KqcFuse", kqc$ticks);
            nbt.putBoolean("KqcCharged", kqc$charged);
            nbt.putBoolean("KqcElectrified", kqc$electrified);
            nbt.putFloat("KqcOriginalDamage", kqc$originalDamage);
        }
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("HEAD"))
    private void kqc$load(NbtCompound nbt, CallbackInfo ci) {
        kqc$chainBlockedUntil = nbt.getLong("KqcChainBlockedUntil");
        kqc$duration = nbt.getInt("KqcDuration");
        if (kqc$duration <= 0) kqc$duration = 200;
        kqc$ticks = Math.clamp(nbt.getInt("KqcFuse"), 0, kqc$duration);
        kqc$charged = nbt.getBoolean("KqcCharged");
        kqc$electrified = kqc$charged || nbt.getBoolean("KqcElectrified");
        kqc$originalDamage = nbt.contains("KqcOriginalDamage", NbtElement.NUMBER_TYPE) ? nbt.getFloat("KqcOriginalDamage") : -1;
        // Import an active mark saved by version 1.0 before vanilla reads effects.
        var effects = nbt.getList("active_effects", NbtElement.COMPOUND_TYPE);
        for (int i = effects.size() - 1; i >= 0; i--) {
            var effect = effects.getCompound(i);
            if ("kqc:killer_queen".equals(effect.getString("id"))) {
                kqc$ticks = Math.clamp(effect.getInt("duration"), 1, 200);
                kqc$duration = 200;
                kqc$charged = effect.getByte("amplifier") > 0;
                kqc$electrified = kqc$charged;
                effects.remove(i);
            }
        }
    }
}
