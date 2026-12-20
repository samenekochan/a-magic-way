package com.github.samenekochan.amagicway.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

// Ice Chunk and Atomic Hole use signed UV sizes on individual faces instead of a box atlas.
@SuppressWarnings("null")
final class FaceMesh {
    final ModelPart root = new ModelPart(List.of(), Map.of());
    private record Vertex(Vector3f point, float u, float v, Direction face) {}
    private final List<Vertex> vertices = new ArrayList<>();

    FaceMesh(JsonObject geometry, int index) {
        var bone = geometry.getAsJsonArray("bones").get(index).getAsJsonObject();
        var info = geometry.getAsJsonObject("description");
        float width = info.get("texture_width").getAsFloat();
        float height = info.get("texture_height").getAsFloat();
        for (var entry : bone.getAsJsonArray("cubes")) {
            var cube = entry.getAsJsonObject();
            var min = SpellModelRenderer.vector(cube, "origin").div(16);
            var max = SpellModelRenderer.vector(cube, "size").div(16).add(min);
            for (var face : Direction.values()) {
                var data = cube.getAsJsonObject("uv").getAsJsonObject(face.getName());
                if (data == null)
                    continue;
                var uv = data.getAsJsonArray("uv");
                var size = data.getAsJsonArray("uv_size");
                // Corner bits choose the high X, Y and Z coordinates respectively.
                int[] indices = switch (face) {
                    case NORTH -> new int[] {3, 2, 0, 1};
                    case SOUTH -> new int[] {6, 7, 5, 4};
                    case WEST -> new int[] {2, 6, 4, 0};
                    case EAST -> new int[] {7, 3, 1, 5};
                    case UP -> new int[] {2, 3, 7, 6};
                    case DOWN -> new int[] {4, 5, 1, 0};
                };
                for (int i = 0; i < 4; i++) {
                    int bits = indices[i];
                    var point = new Vector3f((bits & 1) == 0 ? min.x : max.x,
                        (bits & 2) == 0 ? min.y : max.y, (bits & 4) == 0 ? min.z : max.z);
                    float u = uv.get(0).getAsFloat() + (i == 1 || i == 2 ? size.get(0).getAsFloat() : 0);
                    float v = uv.get(1).getAsFloat() + (i >= 2 ? size.get(1).getAsFloat() : 0);
                    vertices.add(new Vertex(point, u / width, v / height, face));
                }
            }
        }
    }

    void draw(PoseStack pose, VertexConsumer buffer, int light) {
        for (var vertex : vertices) {
            var normal = vertex.face.getNormal();
            var p = vertex.point;
            buffer.addVertex(pose.last(), p.x, p.y, p.z).setColor(-1).setUv(vertex.u, vertex.v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose.last(), normal.getX(), normal.getY(), normal.getZ());
        }
    }
}
