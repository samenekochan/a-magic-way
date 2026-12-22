package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.registry.ModAttributes;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.registry.ModSpells;
import com.github.samenekochan.amagicway.entity.WallEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("null")
public final class BasicSpells {
    private BasicSpells() {
    }

    static double bonus(ServerPlayer player, SpellDefinition spell, String attribute) {
        var book = CastingService.book(player).get(ModDataComponents.SPELL_BOOK);
        double ratio = book == null ? 1 : spell.bookEfficiency(book) / 4;
        return player.getAttributeValue(ModAttributes.MAGIC_ATTRIBUTES.get(attribute)) * ratio;
    }

    // #anchor Spell : Self Healing
    public static boolean heal(ServerPlayer player) {
        player.heal((float) (2 + bonus(player, ModSpells.SELF_HEALING, "light_magic")));
        if (player.getServer().getTickCount() % 4 == 0)
            player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 1, 1, false, false));
        return true;
    }

    // #anchor Targeting : castSpellAtView
    record Target(Vec3 position, float yaw, @org.jetbrains.annotations.Nullable net.minecraft.world.entity.Entity entity) {
    }

    static Target atView(ServerPlayer player, double range) {
        var origin = player.getEyePosition();
        var ray = player.getLookAngle().scale(range);
        var block = player.pick(range, 1, false);
        double limit = origin.distanceToSqr(block.getLocation());
        var hit = ProjectileUtil.getEntityHitResult(player, origin, origin.add(ray),
            player.getBoundingBox().expandTowards(ray).inflate(1), e -> !e.isSpectator() && e.isPickable(), limit);
        if (hit != null)
            return new Target(hit.getEntity().position(), hit.getEntity().getYRot(), hit.getEntity());
        var point = block.getType() == HitResult.Type.MISS ? origin.add(ray.scale(.5)) : block.getLocation();
        return new Target(point, player.getYRot(), null);
    }

    // #anchor Spell : Dirt Wall
    public static boolean dirtWall(ServerPlayer player) {
        var target = atView(player, 16);
        var level = player.serverLevel();
        var start = target.position().add(0, 1, 0);
        if (!level.isLoaded(BlockPos.containing(start)))
            return false;
        var end = new Vec3(start.x, level.getMinBuildHeight() - 1, start.z);
        var floor = level.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (floor.getType() == HitResult.Type.MISS)
            return false;
        return WallEntity.place(level, floor.getLocation(), target.yaw());
    }

    public static boolean thundering(ServerPlayer player, InteractionHand hand) {
        return Thundering.start(player, hand);
    }

    // #anchor Spell : Blink
    public static boolean blink(ServerPlayer player) {
        double range = 12 + bonus(player, ModSpells.BLINK, "void_magic");
        var target = atView(player, range).position();
        var destination = target.add(0.5, 1, 0.5);
        var level = player.serverLevel();
        var box = player.getBoundingBox().move(destination.subtract(player.position()));
        if (!level.isLoaded(BlockPos.containing(destination)) || !level.getWorldBorder().isWithinBounds(box)
            || box.minY < level.getMinBuildHeight() || box.maxY > level.getMaxBuildHeight()
            || !level.noCollision(player, box))
            return false;
        player.stopRiding();
        player.teleportTo(destination.x, destination.y, destination.z);
        level.sendParticles(CastingParticles.VOID_IMPACT.get(), destination.x, destination.y, destination.z,
            1, 0, 0, 0, 0);
        return true;
    }
}
