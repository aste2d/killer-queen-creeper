package uk.aste.kqc.mixin;

import uk.aste.kqc.AnnouncementSettings;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.nbt.NbtCompound;
import java.util.Optional;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ConnectedClientData;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.aste.kqc.HearingAccess;

@Mixin(PlayerManager.class)
abstract class PlayerManagerMixin {
    @Inject(method = "onPlayerConnect", at = @At("TAIL"))
    private void kqc$welcome(ClientConnection connection, ServerPlayerEntity player, ConnectedClientData data, CallbackInfo ci,
            @Local(index = 7) Optional<NbtCompound> savedPlayer) {
        var mode = AnnouncementSettings.get(player.getServerWorld().getServer()).mode(AnnouncementSettings.isOp(player));
        if ((mode == AnnouncementSettings.Mode.ALWAYS || mode == AnnouncementSettings.Mode.FIRST_JOIN && savedPlayer.isEmpty())
                && !player.getCommandTags().contains(HearingAccess.DISMISSED)) {
            HearingAccess.of(player).welcome(player);
        }
    }
}
