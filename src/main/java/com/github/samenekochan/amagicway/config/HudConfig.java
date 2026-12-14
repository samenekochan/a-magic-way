package com.github.samenekochan.amagicway.config;

import net.neoforged.neoforge.common.ModConfigSpec;

// #anchor Config : Client HUD
public final class HudConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.BooleanValue SOUL_WHEN_INACTIVE;
    public static final ModConfigSpec.BooleanValue SOUL_NUMBERS;
    public static final ModConfigSpec.BooleanValue EVEN_FAST_SWAP_SPACING;
    public static final ModConfigSpec.DoubleValue SCALE;
    public static final ModConfigSpec.IntValue SPELL_X;
    public static final ModConfigSpec.IntValue SPELL_Y;
    public static final ModConfigSpec.IntValue SOUL_X;
    public static final ModConfigSpec.IntValue SOUL_Y;
    public static final ModConfigSpec.BooleanValue FIRST_PERSON_ANIMATION;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.translation("amw.config.hud").push("hud");
        ENABLED = builder.translation("amw.config.hud.enabled").define("enabled", true);
        SOUL_WHEN_INACTIVE = builder.comment("Show soul even when not holding a casting weapon or spell book.")
            .translation("amw.config.hud.soul_when_inactive").define("soul_when_inactive", true);
        SOUL_NUMBERS = builder.translation("amw.config.hud.soul_numbers").define("soul_numbers", true);
        EVEN_FAST_SWAP_SPACING = builder
            .comment(
                "Space visible spells evenly around the wheel. Disable to fill the original nine positions in order.")
            .translation("amw.config.hud.even_fast_swap_spacing").define("even_fast_swap_spacing", true);
        SCALE = builder.comment("Additional HUD scale, independent of Minecraft's GUI scale.")
            .translation("amw.config.hud.scale").defineInRange("scale", 1.0, 0.5, 3.0);
        SPELL_X = builder.comment("Spell panel horizontal offset from screen center, in GUI pixels.")
            .translation("amw.config.hud.spell_x").defineInRange("spell_x", -165, -4096, 4096);
        SPELL_Y = builder.comment("Spell panel bottom offset from screen bottom, in GUI pixels.")
            .translation("amw.config.hud.spell_y").defineInRange("spell_y", 0, -4096, 4096);
        SOUL_X = builder.comment("Soul icon horizontal offset from screen center, in GUI pixels.")
            .translation("amw.config.hud.soul_x").defineInRange("soul_x", 98, -4096, 4096);
        SOUL_Y = builder.comment("Soul icon bottom offset from screen bottom, in GUI pixels.")
            .translation("amw.config.hud.soul_y").defineInRange("soul_y", -28, -4096, 4096);
        builder.pop();
        // #anchor Config : Casting Animation View
        builder.translation("amw.config.animations").push("animations");
        FIRST_PERSON_ANIMATION = builder
            .comment(
                "True: use dedicated first-person casting motions. False: use the third-person pose in first person.")
            .translation("amw.config.animations.first_person_animation").define("first_person_animation", true);
        builder.pop();
        SPEC = builder.build();
    }

    private HudConfig() {
    }
}
