package uk.aste.kqc;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.network.packet.s2c.play.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.type.FireworkExplosionComponent;
import net.minecraft.component.type.FireworksComponent;
import net.minecraft.util.math.Vec3d;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;

/** A visual-only vanilla firework at a creeper that successfully applies a mark. */
public final class MarkBurst {
    public static void show(ServerWorld world, Vec3d origin) {
        var stack = new ItemStack(Items.FIREWORK_ROCKET);
        var explosion = new FireworkExplosionComponent(FireworkExplosionComponent.Type.SMALL_BALL,
            IntList.of(0x10FF24), IntList.of(0x08AA18), false, false);
        stack.set(DataComponentTypes.FIREWORKS, new FireworksComponent(0, List.of(explosion)));
        // Viewer-only entity: no server-side ticking, collision, or firework damage.
        var effect = new FireworkRocketEntity(world, origin.x, origin.y, origin.z, stack);
        effect.setVelocity(Vec3d.ZERO);
        effect.setSilent(true);
        var spawn = new EntitySpawnS2CPacket(effect.getId(), effect.getUuid(),
            origin.x, origin.y, origin.z, 0, 0, effect.getType(), 0, Vec3d.ZERO, 0);
        var data = new EntityTrackerUpdateS2CPacket(effect.getId(), effect.getDataTracker().getChangedEntries());
        var burst = new EntityStatusS2CPacket(effect, (byte)17);
        var remove = new EntitiesDestroyS2CPacket(effect.getId());
        for (var viewer : world.getPlayers(player -> player.getPos().squaredDistanceTo(origin) <= 48 * 48)) {
            viewer.networkHandler.sendPacket(new BundleS2CPacket(List.of(spawn, data, burst, remove)));
        }
    }
}
