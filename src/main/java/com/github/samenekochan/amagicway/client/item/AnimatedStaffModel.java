package com.github.samenekochan.amagicway.client.item;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

// #anchor Item Rendering : Two-Layer Staff Model
/**
 * Keeps inventory/item-frame icons vanilla; hand rendering uses separate base
 * and moving crystal passes.
 */
public final class AnimatedStaffModel extends BakedModelWrapper<BakedModel> {
    private final ItemOverrides overrides;

    public AnimatedStaffModel(BakedModel icon, BakedModel base, BakedModel crystal, float centerX, float centerY) {
        super(icon);
        overrides = new ItemOverrides() {
            @Override
            public BakedModel resolve(@Nonnull BakedModel model, @Nonnull ItemStack stack, @Nullable ClientLevel level,
                @Nullable LivingEntity holder, int seed) {
                BakedModel overridden = icon.getOverrides().resolve(icon, stack, level, holder, seed);
                // Explicit resource-pack item overrides retain their own rendering.
                if (overridden != null && overridden != icon)
                    return overridden;
                float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
                return new HandModel(icon, base, crystal, StaffAnimationClock.sample(holder, stack, partial), false,
                    centerX, centerY);
            }
        };
    }

    @Override
    public ItemOverrides getOverrides() {
        return overrides;
    }

    private static final class HandModel extends BakedModelWrapper<BakedModel> {
        private final BakedModel base;
        private final BakedModel crystal;
        private final StaffAnimationClock.Sample sample;
        private final boolean inHand;
        private final float centerX;
        private final float centerY;

        private HandModel(BakedModel icon, BakedModel base, BakedModel crystal, StaffAnimationClock.Sample sample,
            boolean inHand, float centerX, float centerY) {
            super(icon);
            this.base = base;
            this.crystal = crystal;
            this.sample = sample;
            this.inHand = inHand;
            this.centerX = centerX;
            this.centerY = centerY;
        }

        @Override
        public BakedModel applyTransform(@Nonnull ItemDisplayContext context, @Nonnull PoseStack pose,
            boolean leftHand) {
            BakedModel transformed = originalModel.applyTransform(context, pose, leftHand);
            if (transformed != originalModel)
                return transformed;
            boolean hand = context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
            return new HandModel(originalModel, base, crystal, sample, hand, centerX, centerY);
        }

        @Override
        public List<BakedModel> getRenderPasses(@Nonnull ItemStack stack, boolean fabulous) {
            if (!inHand)
                return originalModel.getRenderPasses(stack, fabulous);
            return List.of(base, new MovingCrystal(crystal,
                StaffCrystalMotion.transform(sample.idleSeconds(), sample.useSeconds(), centerX, centerY)));
        }
    }

    private static final class MovingCrystal extends BakedModelWrapper<BakedModel> {
        private final IQuadTransformer transform;
        private final Matrix3f normals;
        private final Map<Direction, List<BakedQuad>> quads = new HashMap<>();

        private MovingCrystal(BakedModel model, Matrix4f matrix) {
            super(model);
            transform = QuadTransformers.applying(new Transformation(matrix));
            normals = new Matrix3f(matrix).invert().transpose();
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
            @Nonnull RandomSource random) {
            return getQuads(state, side, random, java.util.Objects.requireNonNull(ModelData.EMPTY), null);
        }

        @Override
        @SuppressWarnings("null") // Native generated models accept null state and uncullable face groups.
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
            @Nonnull RandomSource random, @Nonnull ModelData data, @Nullable RenderType renderType) {
            return quads.computeIfAbsent(side,
                ignored -> originalModel.getQuads(state, side, random, data, renderType).stream().map(quad -> {
                    BakedQuad moved = transform.process(quad);
                    Vector3f normal = normals.transform(new Vector3f(quad.getDirection().step())).normalize();
                    return new BakedQuad(moved.getVertices(), moved.getTintIndex(),
                        Direction.getNearest(normal.x, normal.y, normal.z), moved.getSprite(), moved.isShade(),
                        moved.hasAmbientOcclusion());
                }).toList());
        }

    }
}
