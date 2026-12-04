package uk.aste.kqc.mixin;

import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AdvancementUpdateS2CPacket;
import net.minecraft.server.network.ServerCommonNetworkHandler;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import uk.aste.kqc.HearingAccess;

@Mixin(ServerCommonNetworkHandler.class)
abstract class AdvancementLanguageMixin {
    @ModifyVariable(method = "sendPacket", at = @At("HEAD"), argsOnly = true)
    private Packet<?> kqc$translate(Packet<?> packet) {
        if (!(packet instanceof AdvancementUpdateS2CPacket update) || update.getAdvancementsToEarn().isEmpty()
            || !((Object)this instanceof ServerPlayNetworkHandler play)) return packet;
        var lang = HearingAccess.of(play.player);
        return new AdvancementUpdateS2CPacket(update.shouldClearCurrent(),
            update.getAdvancementsToEarn().stream().map(lang::localize).toList(),
            update.getAdvancementIdsToRemove(), update.getAdvancementsToProgress());
    }
}
