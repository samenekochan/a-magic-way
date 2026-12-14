package com.github.samenekochan.amagicway.client.item;

import java.lang.ref.WeakReference;
import java.util.EnumMap;
import java.util.Map;
import java.util.WeakHashMap;
import com.github.samenekochan.amagicway.item.CastingWeaponUse;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

// #anchor Item Animation : Per-Holder Timing
/**
 * No world-wide "currently casting" flag: each holder and hand has an
 * independent equip clock.
 */
public final class StaffAnimationClock {
    public record Sample(double idleSeconds, double useSeconds) {
    }

    private record Equipped(WeakReference<ItemStack> stack, int startTick, int castStartTick) {
    }

    private static final Map<LivingEntity, EnumMap<InteractionHand, Equipped>> CLOCKS = new WeakHashMap<>();

    private StaffAnimationClock() {
    }

    public static Sample sample(@Nullable LivingEntity holder, ItemStack stack, float partialTick) {
        if (holder == null)
            return new Sample(0, 0);
        InteractionHand hand;
        if (holder.getMainHandItem() == stack)
            hand = InteractionHand.MAIN_HAND;
        else if (holder.getOffhandItem() == stack)
            hand = InteractionHand.OFF_HAND;
        else
            return new Sample(0, 0);
        var hands = CLOCKS.computeIfAbsent(holder, ignored -> new EnumMap<>(InteractionHand.class));
        Equipped equipped = hands.get(hand);
        if (equipped == null || equipped.stack().get() != stack || holder.tickCount < equipped.startTick()) {
            equipped = new Equipped(new WeakReference<>(stack), holder.tickCount, -1);
            hands.put(hand, equipped);
        }
        boolean casting = CastingWeaponUse.isCastable(holder) && holder.getUseItem() == stack;
        int castStart = casting ? (equipped.castStartTick() < 0 ? holder.tickCount : equipped.castStartTick()) : -1;
        if (castStart != equipped.castStartTick()) {
            equipped = new Equipped(equipped.stack(), equipped.startTick(), castStart);
            hands.put(hand, equipped);
        }
        double idle = Math.max(0, holder.tickCount - equipped.startTick() + partialTick) / 20.0;
        double use = casting ? Math.max(0, holder.tickCount - castStart + partialTick) / 20.0 : 0.0;
        return new Sample(idle, use);
    }

    public static void prune() {
        CLOCKS.entrySet().removeIf(entry -> {
            entry.getValue().entrySet().removeIf(hand -> entry.getKey()
                .getItemInHand(java.util.Objects.requireNonNull(hand.getKey())) != hand.getValue().stack().get());
            return entry.getValue().isEmpty();
        });
    }

    public static void clear() {
        CLOCKS.clear();
    }
}
