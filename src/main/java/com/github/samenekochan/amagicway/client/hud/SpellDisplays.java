package com.github.samenekochan.amagicway.client.hud;

import java.util.HashMap;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;
import javax.annotation.Nonnull;
import com.github.samenekochan.amagicway.AMagicWay;

// #anchor HUD : Resource-Pack Spell Presentation
/**
 * Presentation metadata only. An icon/name does not register a spell or grant
 * casting permission.
 */
public final class SpellDisplays extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    @Nonnull
    public static final SpellDisplays INSTANCE = new SpellDisplays();
    public static final ResourceLocation NONE = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "none");
    private static final ResourceLocation FALLBACK_ICON = ResourceLocation.fromNamespaceAndPath("amagicway",
        "textures/ui/magic_list/none.png");
    private Map<ResourceLocation, Display> displays = Map.of();

    public record Display(ResourceLocation icon, Component name) {
    }

    private SpellDisplays() {
        super(new Gson(), "magic_hud");
    }

    @Override
    @SuppressWarnings("null") // Resource maps and JSON objects supply the checked values below.
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
        Map<ResourceLocation, Display> loaded = new HashMap<>();
        files.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(file -> {
            try {
                for (var entry : file.getValue().getAsJsonObject().entrySet()) {
                    try {
                        ResourceLocation id = ResourceLocation.parse(entry.getKey());
                        var json = entry.getValue().getAsJsonObject();
                        ResourceLocation icon = ResourceLocation.parse(json.get("icon").getAsString());
                        if (resources.getResource(icon).isEmpty()) {
                            throw new IllegalArgumentException("Missing icon " + icon);
                        }
                        String fallback = json.has("name") ? json.get("name").getAsString() : id.toString();
                        String key = "spell." + id.getNamespace() + "." + id.getPath().replace('/', '.');
                        loaded.put(id, new Display(icon, Component.translatableWithFallback(key, fallback)));
                    } catch (RuntimeException exception) {
                        LOGGER.warn("Ignoring invalid spell display {} in {}: {}", entry.getKey(), file.getKey(),
                            exception.getMessage());
                    }
                }
            } catch (RuntimeException exception) {
                LOGGER.warn("Ignoring invalid HUD resource {}: {}", file.getKey(), exception.getMessage());
            }
        });
        displays = Map.copyOf(loaded);
    }

    @SuppressWarnings("null") // ResourceLocation.toString always returns a string.
    public Display get(ResourceLocation id) {
        Display display = displays.get(id);
        return display != null ? display : new Display(FALLBACK_ICON, Component.literal(id.toString()));
    }
}
