package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.registry.ModAttributes;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
public record MagicFreeze(long start, int duration, float peak, int shellId) {
    // Only the server needs the entity id to reuse a shell across hits.
    public MagicFreeze(long start, int duration, float peak) {
        this(start, duration, peak, -1);
    }

    public static final MagicFreeze NONE = new MagicFreeze(0, 0, 0);
    public static final StreamCodec<ByteBuf, MagicFreeze> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_LONG, MagicFreeze::start, ByteBufCodecs.VAR_INT, MagicFreeze::duration,
        ByteBufCodecs.FLOAT, MagicFreeze::peak, MagicFreeze::new);

    public enum Source {
        // Base ceiling, ceiling per ice point, gain per hit (percentage points), thaw ticks.
        SNOWFLAKE(15, 3, 10, 20), FROSTBITE(35, 5, 10, 60), ICICLE(40, 8, 35, 60);

        private final int base, growth, gain, thawTicks;

        Source(int base, int growth, int gain, int thawTicks) {
            this.base = base;
            this.growth = growth;
            this.gain = gain;
            this.thawTicks = thawTicks;
        }

        public MagicFreeze accumulate(LivingEntity target, double ice, MagicFreeze previous) {
            long now = target.level().getGameTime();
            float current = previous.at(now, 0);
            double factor = (1 - target.getAttributeValue(ModAttributes.FREEZE_CONTROL) * .01) * .01;
            double ceiling = (base + growth * ice) * factor;
            float next = (float) Math.min(ceiling, current + gain * factor);
            // A weaker hit cannot thaw a stronger freeze or prolong it beyond its own ceiling.
            return next > current ? new MagicFreeze(now, thawTicks, next) : previous;
        }
    }

    public float at(long now, float partial) {
        if (duration <= 0)
            return 0;
        return peak * Math.clamp(1 - ((now - start) + partial) / duration, 0F, 1F);
    }

    public static float amount(LivingEntity target, float partial) {
        return target.hasData(ModAttachments.FREEZE)
            ? Math.min(1F, target.getData(ModAttachments.FREEZE).at(target.level().getGameTime(), partial)) : 0;
    }

    @SubscribeEvent
    public static void expire(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity target && !target.level().isClientSide
                && target.hasData(ModAttachments.FREEZE) && amount(target, 0) <= 0)
            target.removeData(ModAttachments.FREEZE);
    }

    // Samples every 20 percentage points. Interpolate so thawing has no speed jumps.
    private static final float[] WALK = {1, .65F, .35F, .10F, 0, 0};
    private static final float[] JUMP = {1, .50F, .20F, .05F, 0, 0};
    private static final float[] TURN = {180, 15, 10, 6, 3, 1};

    private static float sample(float[] values, float amount) {
        float index = Math.clamp(amount, 0F, 1F) * 5;
        int i = Math.min(4, (int) index);
        return net.minecraft.util.Mth.lerp(index - i, values[i], values[i + 1]);
    }

    public static float walk(float amount) {
        return sample(WALK, amount);
    }

    public static float jump(float amount) {
        return sample(JUMP, amount);
    }

    public static float turn(float amount) {
        return sample(TURN, amount);
    }
}
