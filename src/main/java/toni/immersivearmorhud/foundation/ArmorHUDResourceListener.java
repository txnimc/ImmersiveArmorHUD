package toni.immersivearmorhud.foundation;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import toni.immersivearmorhud.ImmersiveArmorHUD;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Which icon sheet an armor item gets. Read from the resource packs: every assets/&lt;namespace&gt;/armor_hud/*.json
 * is {"textures": {"&lt;part of an item id&gt;": "&lt;sprite&gt;"}}; an item takes the sprite of the longest key its
 * id contains ("minecraft:diamond" matches minecraft:diamond_helmet), and {@link #DEFAULT_SPRITE} when none does. A
 * sprite "ns:name" is the 33x9 image assets/ns/textures/gui/sprites/name.png: four 8x8 icons (head, chest, legs,
 * feet) side by side. Runs after every resource reload (mixin/client/LanguageManagerMixin).
 */
public class ArmorHUDResourceListener {
    public static final String FOLDER = "armor_hud";
    public static final String DEFAULT_SPRITE = ImmersiveArmorHUD.MOD_ID + ":iron";

    /** Part of an item id to sprite, longest key first. */
    private static List<Map.Entry<String, String>> entries = List.of();
    private static final Map<Item, Identifier> CACHE = new IdentityHashMap<>();

    public static void onResourceManagerReload(ResourceManager manager) {
        // sorted by file id, so that with the same key in two files the result does not depend on the pack order
        var files = new TreeMap<String, JsonObject>();
        for (var entry : manager.listResources(FOLDER, path -> path.getPath().endsWith(".json")).entrySet()) {
            try (var reader = new InputStreamReader(entry.getValue().open(), StandardCharsets.UTF_8)) {
                files.put(entry.getKey().toString(), JsonParser.parseReader(reader).getAsJsonObject());
            } catch (Exception e) {
                ImmersiveArmorHUD.LOG.error("Could not read armor HUD textures from {}", entry.getKey(), e);
            }
        }

        var merged = new HashMap<String, String>();
        for (var file : files.entrySet()) {
            var textures = file.getValue().get("textures");
            if (textures == null || !textures.isJsonObject()) {
                ImmersiveArmorHUD.LOG.error("{} has no \"textures\" object", file.getKey());
                continue;
            }
            for (var texture : textures.getAsJsonObject().entrySet()) {
                if (!texture.getValue().isJsonPrimitive()) continue;
                String sprite = texture.getValue().getAsString();
                merged.put(texture.getKey(), sprite.contains(":") ? sprite : ImmersiveArmorHUD.MOD_ID + ":" + sprite);
            }
        }

        var sorted = new ArrayList<>(merged.entrySet());
        sorted.sort(Comparator.<Map.Entry<String, String>>comparingInt(e -> -e.getKey().length()).thenComparing(Map.Entry::getKey));
        entries = List.copyOf(sorted);
        CACHE.clear();
        ImmersiveArmorHUD.LOG.info("Loaded {} armor HUD textures from {} files", entries.size(), files.size());
    }

    public static int size() {
        return entries.size();
    }

    /** The sprite id ("immersivearmorhud:diamond") for an item. */
    public static String spriteFor(Item item) {
        String itemId = BuiltInRegistries.ITEM.getKey(item).toString();
        for (var entry : entries) {
            if (itemId.contains(entry.getKey())) return entry.getValue();
        }
        return DEFAULT_SPRITE;
    }

    /** What the game draws for an item: the sprite on 1.21 and later, the texture file on 1.20.1. */
    public static Identifier textureFor(Item item) {
        return CACHE.computeIfAbsent(item, i -> {
            Identifier sprite = Identifier.tryParse(spriteFor(i));
            if (sprite == null) sprite = Identifier.tryParse(DEFAULT_SPRITE);
            //? if >=1.21 {
            return sprite;
            //?} else {
            /*return Identifier.tryParse(sprite.getNamespace() + ":textures/gui/sprites/" + sprite.getPath() + ".png");
            *///?}
        });
    }
}
