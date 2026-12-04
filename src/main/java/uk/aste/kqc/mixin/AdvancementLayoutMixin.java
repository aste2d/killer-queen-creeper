package uk.aste.kqc.mixin;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.advancement.Advancement;
import net.minecraft.resource.ResourceManager;
import net.minecraft.server.ServerAdvancementLoader;
import net.minecraft.util.Identifier;
import net.minecraft.util.profiler.Profiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(ServerAdvancementLoader.class)
abstract class AdvancementLayoutMixin {
    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)V", at = @At("TAIL"))
    private void kqc$appendProject(Map<Identifier, Advancement> entries, ResourceManager resources,
                                   Profiler profiler, CallbackInfo ci) {
        if (!FabricLoader.getInstance().isModLoaded("mooshroom_energy")) return;
        var hub = (ServerAdvancementLoader)(Object)this;
        var project = hub.get(Identifier.of("aste", "loaded/killer_queen_creeper"));
        if (project == null) return;
        // Mooshroom Energy 2.0 places each detected sibling in consecutive rows.
        int row = 0;
        for (String sibling : new String[]{"apple_enchant", "food_balance", "mooshroom_energy", "millers_planet"}) {
            if (hub.get(Identifier.of("aste", "loaded/" + sibling)) != null) row++;
        }
        int projectRow = row;
        project.value().display().ifPresent(display -> display.setPos(1, projectRow));
    }
}
