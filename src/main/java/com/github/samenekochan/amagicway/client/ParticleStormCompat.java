package com.github.samenekochan.amagicway.client;

import java.util.Arrays;
import java.util.Objects;
import java.util.List;
import javax.annotation.Nonnull;
import com.mojang.serialization.Codec;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.spell.CastingParticles.Effect;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.mesdag.particlestorm.api.MolangInstance;
import org.mesdag.particlestorm.api.ParticlePresetLoadedEvent;
import org.mesdag.particlestorm.api.IComponent;
import org.mesdag.particlestorm.api.IParticleComponent;
import org.mesdag.particlestorm.api.IMolangParticleInstance;
import org.mesdag.particlestorm.data.component.ParticleAppearanceBillboard;
import org.mesdag.particlestorm.data.component.ParticleMotionParametric;
import org.mesdag.particlestorm.data.molang.MolangExp;
import org.mesdag.particlestorm.data.molang.FloatMolangExp;
import org.mesdag.particlestorm.data.curve.CurveType;
import org.mesdag.particlestorm.data.curve.ParticleCurve;
import org.mesdag.particlestorm.data.molang.compiler.MolangQueries;

// #anchor Compatibility : Original Casting Particle Semantics
/**
 * Adapt Particle Storm's curve, atlas and rotation behavior for the source
 * effects.
 */
@EventBusSubscriber(modid = AMagicWay.MODID, value = Dist.CLIENT)
public final class ParticleStormCompat {
    private ParticleStormCompat() {
    }

    @SubscribeEvent
    public static void loaded(ParticlePresetLoadedEvent event) {
        var id = event.getEffect().description.identifier();
        if (!SpellEntityParticles.uses(id) && Arrays.stream(Effect.values()).noneMatch(effect -> Objects.requireNonNull(effect).id().equals(id)))
            return;
        for (var entry : event.getEffect().curves.entrySet()) {
            var curve = entry.getValue();
            if (curve.type != CurveType.LINEAR || curve.nodes.either.right().isEmpty())
                continue;
            String name = MolangQueries.applyPrefixAliases(Objects.requireNonNull(entry.getKey()), "variable.", "v.");
            var variable = event.getPreset().vars.table.get(name);
            if (variable != null)
                variable.set(instance -> linear(curve, instance));
        }
        if (event.getEffect().components
            .get(ParticleAppearanceBillboard.ID) instanceof ParticleAppearanceBillboard billboard) {
            var bounds = new AtlasBounds(billboard);
            event.getEffect().orderedParticleComponents.add(bounds);
            event.getEffect().orderedParticleComponentsWhichRequireUpdate.add(bounds);
        }
        if (event.getEffect().components.get(ParticleMotionParametric.ID) instanceof ParticleMotionParametric motion
            && motion.rotation() != FloatMolangExp.ZERO) {
            var rotation = new ParametricRotation(motion.rotation());
            event.getEffect().orderedParticleComponents.add(rotation);
            event.getEffect().orderedParticleComponentsWhichRequireUpdate.add(rotation);
        }
    }

    private static float linear(ParticleCurve curve, @Nonnull MolangInstance instance) {
        var nodes = curve.nodes.either.right().orElseThrow();
        if (nodes.isEmpty())
            throw new IllegalArgumentException("Empty original particle curve");
        float range = curve.horizontalRange.calculate(instance);
        float normalized = range == 0 ? 0 : curve.input.calculate(instance) / range;
        float index = Math.clamp(normalized, 0, 1) * (nodes.size() - 1);
        int before = Math.min((int) index, nodes.size() - 1);
        int after = Math.min(before + 1, nodes.size() - 1);
        float a = nodes.get(before).calculate(instance);
        float b = nodes.get(after).calculate(instance);
        return a + (b - a) * (index - before);
    }

    // #anchor Compatibility : Original Degrees To Java Billboard Radians
    /**
     * Particle Storm converts initial spin, but not parametric rotation, in 1.6.5.
     */
    private record ParametricRotation(FloatMolangExp source) implements IParticleComponent {
        @Override
        public Codec<? extends IComponent> codec() {
            return Codec.unit(this);
        }

        @Override
        public List<MolangExp> getAllMolangExp() {
            return List.of(); // The original component already compiled this expression.
        }

        @Override
        public boolean requireUpdate() {
            return true;
        }

        @Override
        public void apply(@Nonnull IMolangParticleInstance instance) {
            instance.setZRot((float) Math.toRadians(source.calculate(instance)), true);
        }

        @Override
        public void update(@Nonnull IMolangParticleInstance instance) {
            instance.setZRot((float) Math.toRadians(source.calculate(instance)));
        }
    }

    // #anchor Compatibility : Standalone Bedrock Textures To Java's Shared Atlas
    /**
     * Source UVs can exceed their image; never sample a neighbouring atlas sprite.
     */
    private record AtlasBounds(ParticleAppearanceBillboard billboard) implements IParticleComponent {
        @Override
        public Codec<? extends IComponent> codec() {
            return Codec.unit(this);
        }

        @Override
        public List<MolangExp> getAllMolangExp() {
            return List.of();
        }

        @Override
        public boolean requireUpdate() {
            return true;
        }

        @Override
        public void apply(@Nonnull IMolangParticleInstance instance) {
            update(instance);
        }

        @Override
        public void update(@Nonnull IMolangParticleInstance instance) {
            var sprite = instance.getSprite();
            if (sprite == null)
                return;
            var uv = billboard.uv();
            float[] start;
            float[] size;
            if (uv.flipbook() == ParticleAppearanceBillboard.UV.Flipbook.EMPTY) {
                start = uv.uv().calculate(instance);
                size = uv.uvSize().calculate(instance);
            } else {
                start = uv.flipbook().baseUV().calculate(instance);
                var step = uv.flipbook().stepUV().calculate(instance);
                start[0] += step[0] * instance.getCurrentFrame();
                start[1] += step[1] * instance.getCurrentFrame();
                size = uv.flipbook().sizeUV().calculate(instance);
            }
            float minU = sprite.getX() + 0.001F;
            float minV = sprite.getY() + 0.001F;
            float maxU = sprite.getX() + sprite.contents().width() - 0.001F;
            float maxV = sprite.getY() + sprite.contents().height() - 0.001F;
            float u = Math.clamp(sprite.getX() + start[0] * instance.getScaleU(), minU, maxU);
            float v = Math.clamp(sprite.getY() + start[1] * instance.getScaleV(), minV, maxV);
            float endU = Math.clamp(sprite.getX() + (start[0] + size[0]) * instance.getScaleU(), minU, maxU);
            float endV = Math.clamp(sprite.getY() + (start[1] + size[1]) * instance.getScaleV(), minV, maxV);
            instance.setUV(u, v, endU - u, endV - v);
        }
    }
}
