package com.github.samenekochan.amagicway.client;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.entity.TimedSpellEntity;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import team.unnamed.mocha.runtime.value.MutableObjectBinding;
import team.unnamed.mocha.runtime.value.NumberValue;

// #anchor Spell visuals : Source geometry and independent per-bone animation channels
@SuppressWarnings("null")
final class SpellModelRenderer extends EntityRenderer<TimedSpellEntity> {
    private static final ResourceLocation CHARGE = ResourceLocation.withDefaultNamespace(
        "textures/entity/creeper/creeper_armor.png");
    private final ResourceLocation texture;
    private final ModelPart model;
    private final ModelPart charged;
    private final FaceMesh[] faces;
    private final ModelPart faceRoot = new ModelPart(java.util.List.of(), Map.of());
    private final Motion motion;
    private final String name;

    SpellModelRenderer(EntityRendererProvider.Context context, String name) {
        super(context);
        this.name = name;
        String asset = name.equals("charged_ancor") ? "ancor" : name;
        texture = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "textures/entity/" + asset + ".png");
        var geometry = geometry(context, asset);
        if (name.equals("ice_chunk")) {
            faces = new FaceMesh[] { new FaceMesh(geometry, 0) };
        } else if (name.equals("atomic_hole")) {
            faces = new FaceMesh[4];
            for (int i = 0; i < faces.length; i++)
                faces[i] = new FaceMesh(geometry, i + 1);
        } else {
            faces = new FaceMesh[0];
        }
        model = faces.length == 0 ? bake(geometry) : null;
        charged = switch (name) {
            case "aegis_aura", "charged_ancor" -> bake(geometry(context, asset + "_charged"));
            default -> null;
        };
        motion = switch (name) {
            case "ancor", "charged_ancor", "mjolnir", "fireflies_soul" -> null;
            default -> new Motion(read(context, "animations/" + name + ".animation.json"));
        };
    }

    private static JsonObject read(EntityRendererProvider.Context context, String file) {
        var id = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "bedrock/" + file);
        try (var reader = context.getResourceManager().openAsReader(id)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private static JsonObject geometry(EntityRendererProvider.Context context, String name) {
        return read(context, "models/" + name + ".geo.json").getAsJsonArray("minecraft:geometry")
            .get(0).getAsJsonObject();
    }

    static Vector3f vector(JsonObject object, String key) {
        var v = object.getAsJsonArray(key);
        return new Vector3f(v.get(0).getAsFloat(), v.get(1).getAsFloat(), v.get(2).getAsFloat());
    }

    private static PartPose transform(JsonObject bone, Vector3f offset) {
        var rot = bone.has("rotation") ? vector(bone, "rotation").mul(Mth.DEG_TO_RAD) : new Vector3f();
        return PartPose.offsetAndRotation(-offset.x, -offset.y, offset.z, -rot.x, -rot.y, rot.z);
    }

    private static ModelPart bake(JsonObject geometry) {
        var mesh = new MeshDefinition();
        var pivots = new HashMap<String, Vector3f>();
        var parts = new HashMap<String, net.minecraft.client.model.geom.builders.PartDefinition>();
        for (var entry : geometry.getAsJsonArray("bones")) {
            var bone = entry.getAsJsonObject();
            var pivot = vector(bone, "pivot");
            String key = bone.get("name").getAsString();
            String parent = bone.has("parent") ? bone.get("parent").getAsString() : "";
            pivots.put(key, pivot);
            var offset = new Vector3f(pivot).sub(pivots.getOrDefault(parent, new Vector3f()));
            var parentPart = parts.getOrDefault(parent, mesh.getRoot());
            var boxes = CubeListBuilder.create();
            var rotated = new java.util.ArrayList<JsonObject>();
            if (bone.has("cubes")) {
                for (var element : bone.getAsJsonArray("cubes")) {
                    var cube = element.getAsJsonObject();
                    if (cube.has("rotation")) {
                        rotated.add(cube);
                        continue;
                    }
                    var origin = vector(cube, "origin").sub(pivot);
                    var size = vector(cube, "size");
                    var uv = cube.getAsJsonArray("uv");
                    float inflate = cube.has("inflate") ? cube.get("inflate").getAsFloat() : 0;
                    boxes.texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt())
                        .addBox(-origin.x - size.x, -origin.y - size.y, origin.z, size.x, size.y, size.z,
                            new CubeDeformation(inflate));
                }
            }
            var part = parentPart.addOrReplaceChild(key, boxes, transform(bone, offset));
            parts.put(key, part);
            for (int i = 0; i < rotated.size(); i++) {
                var cube = rotated.get(i);
                var center = vector(cube, "pivot");
                var origin = vector(cube, "origin").sub(center);
                var size = vector(cube, "size");
                var uv = cube.getAsJsonArray("uv");
                var box = CubeListBuilder.create().texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt())
                    .addBox(-origin.x - size.x, -origin.y - size.y, origin.z, size.x, size.y, size.z);
                part.addOrReplaceChild("cube_" + i, box, transform(cube, center.sub(pivot)));
            }
        }
        var info = geometry.getAsJsonObject("description");
        return LayerDefinition.create(mesh, info.get("texture_width").getAsInt(),
            info.get("texture_height").getAsInt()).bakeRoot().getChild("root");
    }

    @Override
    public ResourceLocation getTextureLocation(TimedSpellEntity entity) {
        return texture;
    }

    @Override
    public void render(TimedSpellEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
            int light) {
        float ticks = entity.age() + partial;
        float seconds = ticks / 20;
        float angle = Math.floorMod(entity.getUUID().hashCode(), 360);
        pose.pushPose();
        if (name.equals("atomic_hole")) {
            faceRoot.resetPose();
            motion.apply(faceRoot, "cycle", "root", seconds);
            faceRoot.translateAndRotate(pose);
            for (int i = 0; i < faces.length; i++) {
                pose.pushPose();
                var face = faces[i];
                face.root.resetPose();
                motion.apply(face.root, "cycle", "body_" + i, seconds);
                face.root.translateAndRotate(pose);
                face.draw(pose, buffers.getBuffer(RenderType.entityTranslucent(texture)), light);
                pose.popPose();
            }
        } else if (name.equals("ice_chunk")) {
            var ice = faces[0];
            // The Java hit occurs at tick 19. Align the falling phase with that impact.
            float fall = Mth.clamp((ticks - 14) / 5, 0, 1);
            pose.translate(0, 3 * (1 - fall * fall), 0);
            pose.mulPose(Axis.YP.rotationDegrees(angle));
            var root = ice.root;
            root.resetPose();
            motion.apply(root, "start", "root", seconds);
            motion.apply(root, "slam", "root", Math.max(0, seconds - .45F));
            root.translateAndRotate(pose);
            ice.draw(pose, buffers.getBuffer(RenderType.entityTranslucent(texture)), light);
        } else {
            pose.scale(-1, -1, 1);
            model.getAllParts().forEach(ModelPart::resetPose);
            if (name.equals("leviathan_aura")) {
                pose.mulPose(Axis.YP.rotationDegrees(yaw));
                var part = model;
                for (String bone : new String[] {"root", "body", "neck", "head", "mouth"}) {
                    if (!bone.equals("root"))
                        part = part.getChild(bone);
                    motion.apply(part, "move", bone, seconds);
                }
            } else if (name.equals("mutation_vines")) {
                pose.mulPose(Axis.YP.rotationDegrees(angle));
                for (int base = 0; base < 12; base += 4) {
                    var part = model;
                    for (int i = base; i < base + 4; i++) {
                        String bone = "vines_" + i;
                        part = part.getChild(bone);
                        motion.apply(part, "start", bone, seconds);
                    }
                }
            } else if (name.equals("ancor") || name.equals("charged_ancor") || name.equals("fireflies_soul")) {
                pose.mulPose(Axis.YP.rotationDegrees(yaw));
                pose.mulPose(Axis.XP.rotationDegrees(-entity.getXRot()));
                if (name.equals("fireflies_soul")) {
                    float swing = Mth.sin(ticks * .5F) * .5F;
                    model.getChild("body").getChild("left_arm").xRot += swing;
                    model.getChild("body").getChild("right_arm").xRot -= swing;
                }
            } else if (name.equals("aegis_aura")) {
                pose.mulPose(Axis.YP.rotationDegrees(angle));
                motion.apply(model, "cycle", "root", seconds);
                motion.apply(model.getChild("body"), "cycle", "body", seconds);
            } else if (name.equals("bubble_trap")) {
                motion.apply(model, "loop", "root", seconds);
                if (entity.getType() == ModEntities.SMALL_BUBBLE.get())
                    pose.scale(.65F, .65F, .65F);
            } else if (name.equals("fire_obelisk")) {
                var body = model.getChild("body");
                motion.apply(body, "start", "body", seconds);
                if (seconds >= 1)
                    motion.apply(body.getChild("head"), "loop", "head", seconds % 1);
            } else if (name.equals("healing_totem")) {
                pose.mulPose(Axis.YP.rotationDegrees(angle));
                motion.apply(model, "summoned", "root", seconds);
            } else if (motion != null) {
                motion.variables.set("random_rot", NumberValue.of(angle));
                var part = model;
                for (int i = -1; i < 3; i++) {
                    String key = i < 0 ? "root" : "tentacle_" + i;
                    if (i >= 0)
                        part = part.getChild(key);
                    motion.apply(part, "stand_up", key, seconds);
                    motion.apply(part, "loop", key, seconds);
                }
            } else {
                pose.mulPose(Axis.YP.rotationDegrees(angle));
            }
            var layer = name.equals("bubble_trap") ? RenderType.entityTranslucent(texture)
                : RenderType.entityCutoutNoCull(texture);
            model.render(pose, buffers.getBuffer(layer), light, OverlayTexture.NO_OVERLAY);
            if (charged != null) {
                charged.copyFrom(model);
                charged.getChild("body").copyFrom(model.getChild("body"));
                float scroll = ticks * .01F % 1;
                charged.render(pose, buffers.getBuffer(RenderType.energySwirl(CHARGE, scroll, scroll)),
                    light, OverlayTexture.NO_OVERLAY, 0xFF808080);
            }
        }
        pose.popPose();
    }

    private static final class Motion extends BedrockChannels {
        final MutableObjectBinding variables = new MutableObjectBinding();
        final Map<String, Clip> clips = new HashMap<>();

        Motion(JsonObject data) {
            engine.scope().set("variable", variables);
            // All model expressions use degrees. Bind these directly on the render path.
            var math = new MutableObjectBinding();
            math.set("sin", (team.unnamed.mocha.runtime.value.Function<Object>) (context, args) ->
                NumberValue.of(Mth.sin(args.next().eval().getAsNumber() * Mth.DEG_TO_RAD)));
            math.set("cos", (team.unnamed.mocha.runtime.value.Function<Object>) (context, args) ->
                NumberValue.of(Mth.cos(args.next().eval().getAsNumber() * Mth.DEG_TO_RAD)));
            math.set("min", (team.unnamed.mocha.runtime.value.Function<Object>) (context, args) ->
                NumberValue.of(Math.min(args.next().eval().getAsNumber(), args.next().eval().getAsNumber())));
            engine.scope().set("math", math);
            data.getAsJsonObject("animations").entrySet().forEach(entry -> {
                var animation = entry.getValue().getAsJsonObject();
                String action = entry.getKey().substring(entry.getKey().lastIndexOf('.') + 1);
                double length = animation.has("animation_length") ? animation.get("animation_length").getAsDouble()
                    : Double.POSITIVE_INFINITY;
                animation.getAsJsonObject("bones").entrySet().forEach(b -> {
                    var bone = b.getValue().getAsJsonObject();
                    clips.put(action + "/" + b.getKey(), new Clip(length, channel(bone.get("position"), 0),
                        channel(bone.get("rotation"), 0), channel(bone.get("scale"), 1)));
                });
            });
        }

        void apply(ModelPart part, String action, String bone, float seconds) {
            var clip = clips.get(action + "/" + bone);
            if (clip == null)
                return;
            double t = Math.min(seconds, clip.duration());
            query.set("anim_time", NumberValue.of(t));
            float weight = action.equals("move") ? .4F : 1;
            part.offsetPos(evaluate(clip.position(), t).mul(-weight, -weight, weight));
            part.offsetRotation(evaluate(clip.rotation(), t).mul(weight).mul(-Mth.DEG_TO_RAD, -Mth.DEG_TO_RAD, Mth.DEG_TO_RAD));
            var scale = evaluate(clip.scale(), t);
            part.xScale *= scale.x;
            part.yScale *= scale.y;
            part.zScale *= scale.z;
        }
    }
}
