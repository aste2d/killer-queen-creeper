package uk.aste.kqc;

import net.minecraft.entity.Entity;
import net.minecraft.world.explosion.ExplosionBehavior;

public final class InitialExplosionBehavior extends ExplosionBehavior {
    public static final InitialExplosionBehavior INSTANCE = new InitialExplosionBehavior();

    private InitialExplosionBehavior() {}

    // The initial pulse already applies knockback before assigning marks.
    @Override public float getKnockbackModifier(Entity target) { return 0; }
}
