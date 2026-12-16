package com.github.samenekochan.amagicway.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import team.unnamed.mocha.MochaEngine;
import team.unnamed.mocha.parser.ast.Expression;
import team.unnamed.mocha.runtime.value.MutableObjectBinding;
import team.unnamed.mocha.runtime.value.NumberValue;
import team.unnamed.mocha.runtime.value.Function;

// #anchor Animation : Read Original Bedrock Channels
/** Reads source data without baking or replacing its animation expressions. */
public final class BedrockItemAnimation {
    public static final String PULL = "animation.item_hand.center_pull";
    public static final String RISE = "animation.item_hand.rising";
    public static final String WIELD = "animation.item_hand.first_person";
    public static final String HOLD = "animation.item_hand.holding_cast";
    public static final String CAST = "animation.item_hand.casting";
    public static final String RELEASE = "animation.item_hand.casting_done";
    public static final String STAFF_SIZE = "animation.item_hand.staff_size";

    private record Frame(double time, List<Expression>[] before, List<Expression>[] after) {
    }

    private record Channel(List<Frame> frames) {
    }

    private record Clip(double duration, Channel position, Channel rotation, Channel scale) {
    }

    public record Sample(Vector3f position, Vector3f rotation, Vector3f scale) {
    }

    private final MochaEngine<?> engine = MochaEngine.createStandard();
    private final MutableObjectBinding query = new MutableObjectBinding();
    private final Map<String, Clip> clips = new HashMap<>();
    private final Vector3f bonePivot;
    private final Vector3f boneRotation;
    private final Matrix4f textureMesh;
    private Matrix4f playerSlot = new Matrix4f();
    private float playerScale = 1;

    public BedrockItemAnimation(JsonObject animations, JsonObject geometry, JsonObject playerAnimations,
        JsonObject playerGeometry, JsonObject playerEntity) {
        this(animations, geometry, playerAnimations, playerGeometry);
        String expression = playerEntity.getAsJsonObject("minecraft:client_entity").getAsJsonObject("description")
            .getAsJsonObject("scripts").get("scale").getAsString();
        try {
            playerScale = engine.eval(engine.parse(Objects.requireNonNull(expression)));
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid source player scale: " + expression, exception);
        }
        if (!Float.isFinite(playerScale) || playerScale <= 0)
            throw new IllegalArgumentException("Invalid source player scale: " + playerScale);
    }

    public BedrockItemAnimation(JsonObject animations, JsonObject geometry, JsonObject playerAnimations,
        JsonObject playerGeometry) {
        this(animations, geometry);
        Map<String, Vector3f> pivots = new HashMap<>();
        for (var element : playerGeometry.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject()
            .getAsJsonArray("bones")) {
            var bone = element.getAsJsonObject();
            pivots.put(bone.get("name").getAsString().toLowerCase(java.util.Locale.ROOT), vector(bone.get("pivot"), 0));
        }
        query.set("get_default_bone_pivot", (Function<Object>) (context, arguments) -> {
            var name = Objects.requireNonNull(arguments.next().eval()).getAsString();
            int axis = (int) Objects.requireNonNull(arguments.next().eval()).getAsNumber();
            if (axis < 0 || axis > 2 || !pivots.containsKey(name))
                throw new IllegalArgumentException("Unknown player bone pivot: " + name + "/" + axis);
            return NumberValue.of(Objects.requireNonNull(pivots.get(name)).get(axis));
        });
        var bones = playerAnimations.getAsJsonObject("animations")
            .getAsJsonObject("animation.player.first_person.empty_hand").getAsJsonObject("bones");
        var arm = bones.getAsJsonObject("rightarm");
        var item = bones.getAsJsonObject("rightitem");
        Vector3f armPivot = Objects.requireNonNull(pivots.get("rightarm"));
        Vector3f itemPivot = Objects.requireNonNull(pivots.get("rightitem"));
        playerSlot = new Matrix4f().translate(
            convertPosition(new Vector3f(armPivot).add(evaluate(channel(arm.get("position"), 0), 0))).div(16));
        rotate(playerSlot, evaluate(channel(arm.get("rotation"), 0), 0));
        playerSlot.translate(
            convertPosition(new Vector3f(itemPivot).sub(armPivot).add(evaluate(channel(item.get("position"), 0), 0)))
                .div(16));
    }

    public boolean supports(String clip) {
        return clips.containsKey(clip);
    }

    public BedrockItemAnimation(JsonObject animations, JsonObject geometry) {
        engine.scope().set("query", query);
        engine.scope().set("q", query);
        var variables = new MutableObjectBinding();
        variables.set("is_first_person", NumberValue.of(1));
        engine.scope().set("variable", variables);
        JsonObject sourceClips = animations.getAsJsonObject("animations");
        for (String name : List.of(WIELD, CAST, HOLD, RELEASE, STAFF_SIZE, PULL, RISE)) {
            JsonObject animation = sourceClips.getAsJsonObject(name);
            if (animation == null && (name.equals(PULL) || name.equals(RISE)))
                continue;
            if (animation == null)
                throw new IllegalArgumentException("Missing original animation: " + name);
            JsonObject bone = animation.getAsJsonObject("bones").getAsJsonObject("rightitem");
            if (bone == null)
                bone = animation.getAsJsonObject("bones").getAsJsonObject("rightItem");
            clips.put(name,
                new Clip(animation.has("animation_length") ? animation.get("animation_length").getAsDouble() : 0,
                    channel(bone.get("position"), 0), channel(bone.get("rotation"), 0), channel(bone.get("scale"), 1)));
        }
        JsonObject model = geometry.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        JsonObject bone = model.getAsJsonArray("bones").get(0).getAsJsonObject();
        if (!bone.get("name").getAsString().equals("rightitem") || bone.has("parent"))
            throw new IllegalArgumentException("Expected original root rightitem geometry");
        bonePivot = convertPosition(vector(bone.get("pivot"), 0));
        boneRotation = vector(bone.get("rotation"), 0);
        JsonObject mesh = bone.getAsJsonArray("texture_meshes").get(0).getAsJsonObject();
        Vector3f position = vector(mesh.get("position"), 0);
        Vector3f pivot = vector(mesh.get("local_pivot"), 0);
        Vector3f rotation = vector(mesh.get("rotation"), 0);
        Vector3f scale = vector(mesh.get("scale"), 1);
        JsonObject description = model.getAsJsonObject("description");
        // Bedrock texture meshes have their own coordinate convention. Match the
        // import mapping used by Blockbench: mesh origin flips X/Y, local pivot
        // flips Z and is ADDED to texels; it is not a bone-style pivot subtraction.
        textureMesh = new Matrix4f().translate(-position.x / 16, -position.y / 16 + bonePivot.y / 16, position.z / 16);
        rotate(textureMesh, rotation);
        textureMesh.translate(pivot.x / 16, pivot.y / 16, -pivot.z / 16).scale(scale)
            .translate(-description.get("texture_width").getAsFloat() / 32, -1F / 32,
                description.get("texture_height").getAsFloat() / 32)
            .mul(new Matrix4f().m00(-1).m11(0).m12(-1).m21(-1).m22(0));
    }

    public double duration(String name) {
        return clip(name).duration();
    }

    public synchronized Sample sample(String name, double seconds) {
        Clip clip = clip(name);
        double time = Math.clamp(seconds, 0, clip.duration());
        query.set("anim_time", NumberValue.of(time));
        return new Sample(evaluate(clip.position(), time), evaluate(clip.rotation(), time),
            evaluate(clip.scale(), time));
    }

    /**
     * Full source model transform, including wield, scale and texture-space pivot.
     */
    public synchronized Matrix4f sourceMatrix(String name, double seconds, boolean staff) {
        Sample wield = sample(WIELD, 0);
        Vector3f position = new Vector3f(wield.position());
        Vector3f rotation = new Vector3f(boneRotation).add(wield.rotation());
        Vector3f scale = new Vector3f(wield.scale());
        if (staff)
            scale.mul(sample(STAFF_SIZE, 0).scale());
        // playAnimation targets the PLAYER's rightitem. The attachable's rightitem
        // is a child, despite sharing its name. Never add these Euler channels:
        // rotating the player slot must also rotate the attachable's offset.
        Matrix4f matrix = new Matrix4f(playerSlot);
        if (name != null) {
            Sample action = sample(name, seconds);
            matrix.translate(convertPosition(new Vector3f(action.position())).div(16));
            rotate(matrix, action.rotation());
            matrix.scale(action.scale());
        }
        matrix.translate(convertPosition(position).div(16)).translate(new Vector3f(bonePivot).div(16));
        rotate(matrix, rotation);
        return matrix.scale(scale).translate(new Vector3f(bonePivot).div(-16)).mul(textureMesh);
    }

    /**
     * Change from the original held pose; no aim, orbit flattening or amplitude
     * correction.
     */
    public synchronized Matrix4f localChange(String name, double seconds, boolean staff, int side) {
        Matrix4f change = sourceMatrix(null, 0, staff).invert().mul(sourceMatrix(name, seconds, staff));
        if (side < 0)
            change = new Matrix4f().scaling(-1, 1, 1).mul(change).scale(-1, 1, 1);
        if (!change.isFinite())
            throw new IllegalArgumentException("Non-finite original animation transform");
        return change;
    }

    public synchronized Matrix4f cameraMatrix(String name, double seconds, boolean staff, int side, float eyeHeight) {
        // The first-person player animation already places the hand to camera-right.
        // Convert forward +Z to Java's -Z, then move the eye to the origin. Aligning
        // to Java's idle sprite center would introduce a second, incorrect offset.
        return new Matrix4f().rotationY((float) Math.PI).scale(side, 1, 1).translate(0, -eyeHeight, 0)
            .scale(playerScale).mul(sourceMatrix(name, seconds, staff));
    }

    private Clip clip(String name) {
        Clip clip = clips.get(name);
        if (clip == null)
            throw new IllegalArgumentException("Unknown source animation: " + name);
        return clip;
    }

    private Channel channel(JsonElement json, double fallback) {
        List<Frame> frames = new ArrayList<>();
        if (json == null || !json.isJsonObject()) {
            var values = expressions(json, fallback);
            return new Channel(List.of(new Frame(0, values, values)));
        }
        for (var entry : json.getAsJsonObject().entrySet()) {
            double time = Double.parseDouble(entry.getKey());
            if (!Double.isFinite(time) || time < 0)
                throw new IllegalArgumentException("Invalid keyframe time");
            JsonElement value = entry.getValue();
            if (value.isJsonObject()) {
                var frame = value.getAsJsonObject();
                if (frame.has("lerp_mode") && !frame.get("lerp_mode").getAsString().equals("linear"))
                    throw new IllegalArgumentException("Unsupported source interpolation: " + frame);
                var before = expressions(frame.has("pre") ? frame.get("pre") : frame.get("post"), fallback);
                var after = expressions(frame.has("post") ? frame.get("post") : frame.get("pre"), fallback);
                frames.add(new Frame(time, before, after));
            } else {
                var values = expressions(value, fallback);
                frames.add(new Frame(time, values, values));
            }
        }
        if (frames.isEmpty())
            throw new IllegalArgumentException("Empty animation channel");
        frames.sort(Comparator.comparingDouble(frame -> Objects.requireNonNull(frame).time()));
        return new Channel(List.copyOf(frames));
    }

    @SuppressWarnings("unchecked")
    private List<Expression>[] expressions(JsonElement value, double fallback) {
        var result = (List<Expression>[]) new List<?>[3];
        if (value != null && value.isJsonArray() && value.getAsJsonArray().size() != 3)
            throw new IllegalArgumentException("Expected a three-axis channel");
        for (int axis = 0; axis < 3; axis++) {
            String source = value == null ? Double.toString(fallback)
                : value.isJsonArray() ? value.getAsJsonArray().get(axis).getAsString() : value.getAsString();
            try {
                result[axis] = engine.parse(Objects.requireNonNull(source));
            } catch (Exception exception) {
                throw new IllegalArgumentException("Invalid Molang: " + source, exception);
            }
        }
        return result;
    }

    private Vector3f evaluate(Channel channel, double time) {
        Frame previous = channel.frames().getFirst();
        if (time < previous.time())
            return evaluate(previous.before());
        for (int i = 1; i < channel.frames().size(); i++) {
            Frame next = channel.frames().get(i);
            if (time < next.time()) {
                float alpha = (float) ((time - previous.time()) / (next.time() - previous.time()));
                return evaluate(previous.after()).lerp(evaluate(next.before()), alpha);
            }
            previous = next;
        }
        return evaluate(previous.after());
    }

    private Vector3f evaluate(List<Expression>[] values) {
        Vector3f result = new Vector3f(engine.eval(Objects.requireNonNull(values[0])),
            engine.eval(Objects.requireNonNull(values[1])), engine.eval(Objects.requireNonNull(values[2])));
        if (!result.isFinite())
            throw new IllegalArgumentException("Non-finite source expression");
        return result;
    }

    private static Vector3f vector(JsonElement element, float fallback) {
        if (element == null)
            return new Vector3f(fallback);
        var array = element.getAsJsonArray();
        if (array.size() != 3)
            throw new IllegalArgumentException("Expected geometry vector");
        return new Vector3f(array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat());
    }

    private static void rotate(Matrix4f matrix, Vector3f degrees) {
        matrix.rotateZYX((float) Math.toRadians(degrees.z), (float) Math.toRadians(-degrees.y),
            (float) Math.toRadians(-degrees.x));
    }

    private static Vector3f convertPosition(Vector3f value) {
        return value.mul(-1, 1, 1);
    }
}
