package com.github.samenekochan.amagicway.client.item;

import org.joml.Matrix4f;

// #anchor Item Animation : Floating Staff Crystal
/**
 * Original animation timing, applied around the crystal in Java item-model
 * space.
 */
public final class StaffCrystalMotion {
    private static final float DEG = (float) (Math.PI / 180.0);
    private static final float AXIS = (float) Math.sqrt(0.5);

    private StaffCrystalMotion() {
    }

    public static double hoverOffset(double seconds) {
        return Math.sin(Math.toRadians(seconds * 45)) * 0.5 - 1;
    }

    public static double rotationDegrees(double idleSeconds, double useSeconds) {
        double castingTime = Math.clamp(useSeconds, 0.0, 60.0);
        // Add the source's interpolated casting rotation to its idle rotation.
        return (idleSeconds * 15 + castingTime * 3600 * (castingTime / 60.0)) % 360;
    }

    public static Matrix4f transform(double idleSeconds, double useSeconds, float centerX, float centerY) {
        // Generated Java models normalize the entire 20 x 20 sprite to one unit.
        // Rotate around the visible crystal, not Bedrock's entity-space bone pivot.
        // The staff runs diagonally from the sprite's bottom left to its top right.
        float hover = (float) -hoverOffset(idleSeconds) / 20;
        return new Matrix4f().translation(AXIS * hover, AXIS * hover, 0).translate(centerX, centerY, 0.5F)
            .rotate((float) rotationDegrees(idleSeconds, useSeconds) * DEG, AXIS, AXIS, 0)
            .translate(-centerX, -centerY, -0.5F);
    }
}
