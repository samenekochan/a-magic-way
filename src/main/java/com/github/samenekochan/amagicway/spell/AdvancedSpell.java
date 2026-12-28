package com.github.samenekochan.amagicway.spell;

import com.github.samenekochan.amagicway.AMagicWay;
import java.util.List;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

// #anchor Spells : Bedrock magic_list metadata, including original identifier spellings
@SuppressWarnings("null")
public enum AdvancedSpell {
    SOUL_DEVOUR(3, 37, 72, "curse", "transmutation destruction dark", "dark_magic"),
    THUNDER_STEP(1, 13, 32, "action", "transmutation thunder", "thunder_magic"),
    BLAZING_TRAIL(1, 20, 22, "action", "transmutation fire", "fire_magic"),
    ABSOLUTE_AREA(2, 28, 34, "action", "transmutation light", "light_magic", 350, 40, 0),
    FIRE_OBELISK(1, 10, 16, "create", "creation fire", "fire_magic"),
    FIRE_OBELISK_AREA(2, 20, 22, "create", "creation fire", "fire_magic"),
    DECOY_OBELISK(1, 10, 18, "create", "creation dark", "dark_magic"),
    LEVITATE(1, 20, 12, "action", "conjuration wind", "wind_magic"),
    WATER_FOUNTAIN(1, 25, 17, "create", "transmutation water", "water_magic"),
    AERO_WALK(2, 8, 24, "action", "conjuration wind", "wind_magic"),
    EXPLOSION(1, 20, 13, "create", "destruction fire", "fire_magic"),
    DEVINE_JUDGEMENT(2, 28, 24, "create", "transmutation light", "light_magic", 2400, -60, 0),
    SONIC_BOOM(2, 48, 34, "create", "transmutation void dark", "void_magic"),
    MUTATION_VINES(1, 25, 21, "curse", "transmutation nature", "nature_magic"),
    RECALL(2, 60, 75, "action", "conjuration void", "void_magic", 2400, -100, 600),
    DEVINE_HEALING(2, 25, 25, "enchance", "restoration light", "light_magic"),
    AEGIS(2, 10, 35, "enchance", "restoration light", "light_magic", 400, -10, 0),
    MAGIC_LASSO(2, 30, 23, "action", "conjuration nature", "nature_magic"),
    MAGNETISM(2, 30, 23, "action", "conjuration thunder", "thunder_magic"),
    SOUL_DETECTION(2, 30, 23, "enchance", "conjuration nature", "nature_magic"),
    BOOK_OF_HEALING(2, 33, 21, "enchance", "restoration light", "light_magic"),
    BLOOD_DRAIN(2, 23, 21, "enchance", "restoration dark", "dark_magic"),
    CUMULONIMBUS(3, 43, 55, "create", "transmutation thunder", "thunder_magic"),
    TURN_UNDEAD(2, 33, 21, "curse", "destruction light", "thunder_magic"),
    MAGIC_SHIELD(1, 31, 28, "create", "creation light", "light_magic"),
    AREA_HEALS(1, 27, 18, "enchance", "restoration light", "light_magic"),
    HEALING_TOTEM(1, 47, 28, "create", "restoration light nature creation", "nature_magic"),
    LAVA_LAND(1, 55, 35, "create", "transmutation fire", "fire_magic"),
    PURIFY(1, 45, 20, "enchance", "restoration light", "light_magic"),
    SELF_REWIND(3, 7, 50, "action", "restoration dark void", "void_magic"),
    FLIGHT(3, 75, 45, "action", "conjuration wind", "wind_magic"),
    ASTRAL_MOUNT(2, 28, 27, "summon", "conjuration light", "light_magic"),
    BLESSING(1, 40, 15, "enchance", "restoration light", "light_magic", 1200, -60, 0),
    BURNING_WALL(1, 22, 30, "action", "transmutation fire", "fire_magic"),
    DEVINE_ASCENSION(4, 56, 80, "action", "destruction transmutation light", "light_magic", 2400, -180, 0),
    DRAGON_BREATH(2, 15, 30, "action", "transmutation nature void", "void_magic"),
    FIRE_BREATH(1, 20, 20, "action", "transmutation fire", "fire_magic"),
    MACHINE_GUN_ARROW(1, 26, 40, "combat", "creation manipulation nature", "nature_magic"),
    AIR_VORTEX(1, 10, 20, "action", "transmutation wind", "wind_magic"),
    WIND_BARRIER(1, 20, 40, "action", "transmutation wind", "wind_magic", 200, 10, 0),
    INVISIBLE_BRIDGE(1, 60, 60, "create", "transmutation void", "void_magic", 800, 80, 0),
    SPIDER_CLIMB(1, 8, 13, "action", "transmutation dark", "dark_magic"),
    ENCHANCE_VEGETATION(1, 18, 13, "action", "transmutation nature", "nature_magic"),
    ILLUMINATE(1, 18, 13, "create", "transmutation light nature", "nature_magic"),
    BUBBLE_RUSH(1, 18, 29, "create", "transmutation conjuration water", "water_magic"),
    THROWING_ANCOR(1, 18, 19, "create", "transmutation creation nature", "nature_magic"),
    CHARGED_ANCOR(2, 31, 37, "create", "transmutation creation nature thunder", "thunder_magic", 350, -10, 0),
    ICE_BRANCH(1, 18, 35, "create", "transmutation ice", "ice_magic"),
    ICE_SHARD(1, 33, 13, "create", "transmutation ice", "ice_magic"),
    SHEPHERD(2, 33, 23, "action", "conjuration nature dark", "dark_magic"),
    UNDEAD_ARMY(2, 39, 100, "summon", "creation dark", "dark_magic", 900, -30, 0),
    SKULL_ARMY(2, 39, 100, "summon", "creation dark", "dark_magic", 900, -30, 0),
    VEX_ARMY(2, 39, 70, "summon", "creation dark", "dark_magic", 600, -20, 0),
    DIMENSIONAL_STASH(4, 16, 33, "summon", "creation void", "void_magic", 1000, 0, 0),
    BEES_ARMY(1, 36, 33, "summon", "creation nature", "nature_magic", 350, -10, 0),
    ZOMBIE_SERVANT(2, 39, 70, "summon", "creation dark", "dark_magic", 300, -10, 0),
    IRON_GOLEM_GUARD(2, 49, 90, "summon", "creation nature", "nature_magic", 300, -10, 0),
    SKELETON_SERVANT(2, 39, 70, "summon", "creation dark", "dark_magic", 300, -10, 0),
    ICE_SCULPTURE(2, 16, 43, "summon", "creation nature", "nature_magic", 500, -10, 0),
    LIGHT_JUDGEMENT(2, 32, 44, "create", "transmutation light", "light_magic"),
    ENTANGLED(1, 32, 14, "action", "transmutation nature", "nature_magic"),
    POSSESION(3, 10, 8, "curse", "conjuration dark", "dark_magic"),
    TELEKENESIS(1, 25, 17, "action", "conjuration void", "void_magic"),
    ATOMIC_HOLE(4, 55, 77, "create", "creation void", "void_magic", 1200, -60, 0),
    ATOMIC_DESTRUCTION(4, 65, 86, "create", "creation void destruction", "void_magic", 600, -10, 0),
    WIND_CHARGE(1, 25, 24, "create", "transmutation wind", "wind_magic"),
    ICE_BOUNCE(1, 25, 17, "create", "transmutation ice", "ice_magic"),
    ICICLE_BOMB(1, 25, 17, "create", "transmutation ice", "ice_magic"),
    BURNING_HEALS(2, 35, 24, "create", "transmutation restoration fire", "fire_magic"),
    FIREFLIES_SOUL(2, 55, 37, "summon", "creation fire", "fire_magic"),
    BUBBLE_TRAP(1, 10, 13, "action", "transmutation water", "water_magic"),
    WATER_PUDDING(1, 8, 16, "create", "transmutation water", "water_magic"),
    TOXIC_FLOOD(2, 18, 26, "curse", "transmutation destruction dark water", "water_magic"),
    TOXIC_STEP(1, 15, 30, "curse", "transmutation destruction dark water", "water_magic"),
    BLOOD_POOL(2, 28, 48, "create", "transmutation dark water", "dark_magic", 1000, -50, 500),
    TENTACLE_AREA(2, 28, 36, "curse", "transmutation dark", "dark_magic"),
    TENTACLE(1, 13, 26, "curse", "transmutation dark", "dark_magic"),
    LEVIATHAN_AURA(1, 40, 20, "create", "transmutation water", "water_magic"),
    MULTIPLE_FIRE_BULLET(1, 10, 30, "create", "transmutation fire", "fire_magic"),
    VOID_SWARM(2, 40, 23, "create", "creation void", "void_magic"),
    ARROW_BURST(1, 25, 13, "combat", "creation nature", "nature_magic"),
    BURST_OF_LIGHT(1, 20, 24, "create", "transmutation light", "light_magic"),
    METEOR_RAIN(2, 20, 50, "create", "transmutation fire", "fire_magic"),
    SCORCH(1, 20, 15, "create", "transmutation fire", "fire_magic"),
    SACRED_HAMMER(2, 35, 31, "summon", "conjuration creation thunder", "thunder_magic"),
    THUNDER_STREAK(1, 25, 21, "create", "transmutation thunder", "thunder_magic"),
    EVOKER_FANG(1, 10, 24, "summon", "creation conjuration dark", "dark_magic"),
    FANG_AURA(2, 10, 64, "summon", "creation conjuration dark nature", "nature_magic"),
    GREATER_EVOKER_FANG(3, 30, 26, "summon", "creation conjuration dark fire", "fire_magic"),
    FANG_BUFFER(2, 30, 14, "summon", "creation conjuration dark", "dark_magic", 300, -10, 0),
    WIND_PROJECTILE(1, 15, 28, "create", "transmutation wind", "wind_magic"),
    ORB_OF_THUNDER(1, 15, 28, "create", "transmutation thunder", "thunder_magic"),
    BLAST_FORCE(3, 44, 53, "create", "transmutation destruction light void", "light_magic"),
    FROSTBITE(1, 22, 43, "action", "conjuration ice", "ice_magic"),
    SWAP_TELEPORTATION(2, 26, 31, "action", "conjuration void", "void_magic"),
    ALTERNATE_DAMAGE(2, 34, 41, "curse", "conjuration dark", "dark_magic", 300, -10, 0),
    TELEPORT(2, 66, 20, "action", "conjuration void", "void_magic"),
    WARP(3, 76, 66, "action", "conjuration void", "void_magic"),
    CHAINING_TNT(1, 16, 31, "create", "transmutation nature fire", "fire_magic"),
    EXPLODING_TNT(1, 20, 18, "create", "transmutation nature fire", "fire_magic"),
    CONVERT_SOUL(2, 10, 0, "action", "restoration light", "light_magic"),
    LIGHT_BEAM(1, 10, 20, "create", "transmutation light", "light_magic"),
    POLTERGEIST(2, 25, 40, "action", "conjuration void", "void_magic"),
    THUNDERING_ARROW(1, 10, 17, "create", "conjuration thunder", "thunder_magic"),
    ICE_GLACE(2, 10, 17, "create", "conjuration ice", "ice_magic", 150, -10, 0),
    GRAVITY_PULL_ARROW(1, 10, 17, "create", "manipulation void", "void_magic"),
    EXPLOSIVE_ARROW(1, 10, 17, "create", "destruction fire", "fire_magic"),
    HEALING_ARROW(1, 10, 17, "enchance", "restoration light", "light_magic"),
    GUSTING_ARROW(1, 10, 17, "create", "conjuration wind", "wind_magic"),
    SCORCHING_SHOOT(2, 10, 17, "create", "conjuration fire", "fire_magic"),
    ARMADILLO_SPINNER(2, 10, 17, "summon", "creation nature", "nature_magic"),
    TARGETING_SHOOT(2, 10, 17, "curse", "manipulation void", "void_magic", 200, 80, 0),
    AQUA_SURFING(2, 20, 27, "action", "manipulation water", "water_magic"),
    PORTALS(2, 50, 46, "action", "creation void", "void_magic", 900, 50, 0),
    WIND_WHIRL(1, 13, 20, "combat", "manipulation wind", "wind_magic"),
    ELECTROCUTE(1, 13, 30, "combat", "manipulation thunder", "thunder_magic", 200, -15, 0),
    GRAVITY_PULL_ATTACK(1, 18, 20, "combat", "manipulation void", "void_magic", 300, -15, 0),
    MAGICAL_SWORD(1, 5, 15, "combat", "creation void", "void_magic"),
    BURNING_SLASH(1, 5, 15, "combat", "manipulation fire", "fire_magic", 100, -5, 20),
    CHAIN_DAMAGE(1, 18, 33, "combat", "manipulation void", "thunder_magic", 100, 0, 0),
    POISONUS_ATTACK(1, 18, 43, "combat", "manipulation water dark", "water_magic", 250, 60, 0),
    PROVOKE(1, 13, 42, "combat", "manipulation light", "light_magic", 100, -5, 0),
    BLOOD_SURGE(1, 9, 12, "combat", "manipulation dark water", "dark_magic"),
    BLOOD_SLASH(1, 24, 28, "create", "manipulation dark water", "dark_magic"),
    SCORCHING_ASH(1, 24, 36, "action", "manipulation fire wind", "fire_magic"),
    RICOCHET_TRIDENT(1, 25, 17, "action", "transmutation nature", "nature_magic"),
    EVERLASTING_JUMP(1, 35, 19, "action", "manipulation wind", "wind_magic", 200, -18, 0),
    ARROW_RAIN(1, 10, 12, "action", "creation dark nature", "dark_magic");

    final SpellDefinition definition;
    final String element;
    private final int cooldown;
    private final int perPoint;
    private final int minimum;

    AdvancedSpell(int grade, int ticks, int cost, String type, String tags, String element) {
        this(grade, ticks, cost, type, tags, element, 0, 0, 0);
    }

    AdvancedSpell(int grade, int ticks, int cost, String type, String tags, String element,
            int cooldown, int perPoint, int minimum) {
        this.element = element;
        this.cooldown = cooldown;
        this.perPoint = perPoint;
        this.minimum = minimum;
        var id = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, name().toLowerCase(Locale.ROOT));
        definition = new SpellDefinition(id, List.of(tags.split(" ")), type, grade, ticks, cost, 1, .8, this::cast);
    }

    public static void register() {
        for (var spell : values())
            SpellRegistry.INSTANCE.register(spell.definition);
    }

    private boolean cast(ServerPlayer player, InteractionHand hand) {
        var cast = new SpellCast(this, player, hand);
        if (SpellTimeline.remaining(player, definition) > 0)
            return false;
        if (this == BLOOD_SURGE || this == MAGICAL_SWORD || this == BURNING_SLASH)
            return SpellTimeline.castStack(cast);
        if (!cast.execute())
            return false;
        if (this != ELECTROCUTE && this != GRAVITY_PULL_ATTACK && this != CHAIN_DAMAGE && this != EVERLASTING_JUMP
                && this != PROVOKE && this != INVISIBLE_BRIDGE)
            startCooldown(cast);
        return true;
    }

    void startCooldown(SpellCast cast) {
        int duration = Math.max(minimum, (int) (cooldown + perPoint * cast.power));
        if (this == POISONUS_ATTACK)
            duration += Math.max(0, (int) (120 - 10 * cast.power));
        if (this == TARGETING_SHOOT)
            duration += Math.max(0, (int) (200 - 16 * cast.power));
        if (duration > 0)
            SpellTimeline.cooldown(cast.player, definition, duration);
    }
}
