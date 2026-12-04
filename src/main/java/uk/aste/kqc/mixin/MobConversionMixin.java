package uk.aste.kqc.mixin;

import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import uk.aste.kqc.KillerQueen;

@Mixin(MobEntity.class)
abstract class MobConversionMixin {
    @Inject(method = "convertTo(Lnet/minecraft/entity/EntityType;Lnet/minecraft/entity/conversion/EntityConversionContext;Lnet/minecraft/entity/SpawnReason;Lnet/minecraft/entity/conversion/EntityConversionContext$Finalizer;)Lnet/minecraft/entity/mob/MobEntity;", at = @At("RETURN"))
    private void kqc$transferMark(CallbackInfoReturnable<MobEntity> result) {
        if (result.getReturnValue() != null) ((KillerQueen)this).kqc$transferTo(result.getReturnValue());
    }
}
