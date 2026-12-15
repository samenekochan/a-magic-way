package com.github.samenekochan.amagicway.soul;

import java.util.Objects;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

// #anchor Network Data : Server-Confirmed Casting Progress
/**
 * A server-authored snapshot, not a client timer. No new snapshot means no
 * progress. Like the original UI, progress is encoded in 99 integer steps.
 */
public record CastingHudState(Phase phase, int progressSteps, double soulCost) {
    public enum Phase {
        IDLE, CHARGING, READY, COOLDOWN, LOCKED, SPELL_DURATION
    }

    public static final int FULL_PROGRESS = 99;
    public static final CastingHudState IDLE = new CastingHudState(Phase.IDLE, 0, 0.0);

    @SuppressWarnings("null") // Codec constants and decoded arguments are non-null.
    public static final StreamCodec<RegistryFriendlyByteBuf, CastingHudState> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT.map(CastingHudState::phaseById, Phase::ordinal), CastingHudState::phase,
        ByteBufCodecs.VAR_INT, CastingHudState::progressSteps, ByteBufCodecs.DOUBLE, CastingHudState::soulCost,
        CastingHudState::new);

    public CastingHudState {
        Objects.requireNonNull(phase);
        if (progressSteps < 0 || progressSteps > FULL_PROGRESS || !Double.isFinite(soulCost) || soulCost < 0.0)
            throw new IllegalArgumentException("Invalid casting HUD progress or soul cost");
        if (phase == Phase.CHARGING && progressSteps == FULL_PROGRESS)
            throw new IllegalArgumentException("Only a server READY state may confirm a completed charge");
        if (phase == Phase.READY && progressSteps != FULL_PROGRESS)
            throw new IllegalArgumentException("READY requires completed progress");
        if ((phase == Phase.IDLE || phase == Phase.LOCKED) && progressSteps != 0)
            throw new IllegalArgumentException("Inactive casting states cannot carry progress");
    }

    // #anchor Network Data : Quantize The Server Timer
    /** Called with elapsed server ticks; the spell system decides the phase. */
    public static CastingHudState fromTicks(Phase phase, long elapsedTicks, int durationTicks, double soulCost) {
        if (durationTicks < 0 || durationTicks > 72000)
            throw new IllegalArgumentException("Invalid casting HUD duration");
        int steps = durationTicks == 0 ? 0
            : (int) Math.floor(Math.clamp((double) elapsedTicks / durationTicks, 0.0, 1.0) * FULL_PROGRESS);
        steps = switch (phase) {
        case READY -> FULL_PROGRESS;
        case CHARGING -> Math.min(steps, FULL_PROGRESS - 1);
        case COOLDOWN, SPELL_DURATION -> steps;
        case IDLE, LOCKED -> 0;
        };
        return new CastingHudState(phase, steps, soulCost);
    }

    private static Phase phaseById(int id) {
        if (id < 0 || id >= Phase.values().length)
            throw new IllegalArgumentException("Unknown casting HUD phase: " + id);
        return Phase.values()[id];
    }

    public double progress() {
        return (double) progressSteps / FULL_PROGRESS;
    }
}
