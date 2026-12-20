package com.github.samenekochan.amagicway.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import com.google.gson.JsonElement;
import org.joml.Vector3f;
import team.unnamed.mocha.MochaEngine;
import team.unnamed.mocha.parser.ast.Expression;
import team.unnamed.mocha.runtime.value.MutableObjectBinding;

// #anchor Animation : Shared Molang channels for held items and spell models
class BedrockChannels {
    private record Frame(double time, List<Expression>[] before, List<Expression>[] after, boolean smooth) {
    }

    record Channel(List<Frame> frames) {
    }

    record Clip(double duration, Channel position, Channel rotation, Channel scale) {
    }

    final MochaEngine<?> engine = MochaEngine.createStandard();
    final MutableObjectBinding query = new MutableObjectBinding();

    BedrockChannels() {
        engine.scope().set("query", query);
        engine.scope().set("q", query);
    }

    final Channel channel(JsonElement json, double fallback) {
        List<Frame> frames = new ArrayList<>();
        if (json == null || !json.isJsonObject()) {
            var values = expressions(json, fallback);
            return new Channel(List.of(new Frame(0, values, values, false)));
        }
        for (var entry : json.getAsJsonObject().entrySet()) {
            double time = Double.parseDouble(entry.getKey());
            if (!Double.isFinite(time) || time < 0)
                throw new IllegalArgumentException("Invalid keyframe time");
            JsonElement value = entry.getValue();
            if (value.isJsonObject()) {
                var frame = value.getAsJsonObject();
                String mode = frame.has("lerp_mode") ? frame.get("lerp_mode").getAsString() : "linear";
                if (!mode.equals("linear") && !mode.equals("catmullrom"))
                    throw new IllegalArgumentException("Unsupported source interpolation: " + frame);
                var before = expressions(frame.has("pre") ? frame.get("pre") : frame.get("post"), fallback);
                var after = expressions(frame.has("post") ? frame.get("post") : frame.get("pre"), fallback);
                frames.add(new Frame(time, before, after, mode.equals("catmullrom")));
            } else {
                var values = expressions(value, fallback);
                frames.add(new Frame(time, values, values, false));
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

    final Vector3f evaluate(Channel channel, double time) {
        Frame previous = channel.frames().getFirst();
        if (time < previous.time())
            return evaluate(previous.before());
        for (int i = 1; i < channel.frames().size(); i++) {
            Frame next = channel.frames().get(i);
            if (time < next.time()) {
                float alpha = (float) ((time - previous.time()) / (next.time() - previous.time()));
                var b = evaluate(previous.after());
                var c = evaluate(next.before());
                if (!previous.smooth() && !next.smooth())
                    return b.lerp(c, alpha);
                var a = i > 1 ? evaluate(channel.frames().get(i - 2).after()) : b;
                var d = i + 1 < channel.frames().size() ? evaluate(channel.frames().get(i + 1).before()) : c;
                float t2 = alpha * alpha;
                float t3 = t2 * alpha;
                return new Vector3f(b).mul(1 - 2.5F * t2 + 1.5F * t3)
                    .fma(-.5F * alpha + t2 - .5F * t3, a)
                    .fma(.5F * alpha + 2 * t2 - 1.5F * t3, c)
                    .fma(-.5F * t2 + .5F * t3, d);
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
}
