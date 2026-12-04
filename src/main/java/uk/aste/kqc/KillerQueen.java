package uk.aste.kqc;

import net.minecraft.entity.LivingEntity;

public interface KillerQueen {
    void kqc$mark(boolean charged, float originalDamage);
    enum Receipt { REJECTED, NEW, SHARED }
    Receipt kqc$tryMark(boolean charged, boolean electrified, float damage);
    int kqc$remainingTicks();
    float kqc$markProgress();
    boolean kqc$disarm();
    void kqc$transferTo(LivingEntity replacement);
    void kqc$restore(int ticks, int duration, boolean charged, boolean electrified, float damage, long chainBlockedUntil, long receivedTick);
}
