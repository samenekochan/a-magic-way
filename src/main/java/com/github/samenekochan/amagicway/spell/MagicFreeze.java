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
public record MagicFreeze(long start, int duration, float peak) {
    public static final MagicFreeze NONE = new MagicFreeze(0, 0, 0);
    public static final StreamCodec<ByteBuf, MagicFreeze> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_LONG, MagicFreeze::start, ByteBufCodecs.VAR_INT, MagicFreeze::duration,
        ByteBufCodecs.FLOAT, MagicFreeze::peak, MagicFreeze::new);

    public enum Source {
        SNOWFLAKE(15, 3, 40), FROSTBITE(35, 5, 80), ICICLE(40, 8, 100);

        private final int base, growth, cap;

        Source(int base, int growth, int cap) {
            this.base = base;
            this.growth = growth;
            this.cap = cap;
        }

        public MagicFreeze create(LivingEntity target, int duration, double ice) {
            double resistance = target.getAttributeValue(ModAttributes.FREEZE_CONTROL);
            double percent = Math.clamp(base + growth * ice, 0, cap);
            return new MagicFreeze(target.level().getGameTime(), duration, (float) (percent * .01 * (1 - resistance * .01)));
        }
    }

    public float at(long now, float partial) {
        if (duration <= 0)
            return 0;
        return peak * Math.clamp(1 - ((now - start) + partial) / duration, 0F, 1F);
    }

    public static float amount(LivingEntity target, float partial) {
        return target.hasData(ModAttachments.FREEZE)
            ? target.getData(ModAttachments.FREEZE).at(target.level().getGameTime(), partial) : 0;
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
