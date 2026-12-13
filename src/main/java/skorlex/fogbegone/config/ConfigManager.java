package skorlex.fogbegone.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import skorlex.fogbegone.util.ModOptions;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Handles loading, saving, and resetting FogBeGone settings in {@code config/fogbegone.json}.
 */
public class ConfigManager {
    // Pretty-printed Gson instance so players can manually inspect or edit fogbegone.json
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // Targets config/fogbegone.json inside the active Minecraft instance directory
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("fogbegone.json").toFile();

    // Master toggle that enables or disables all FogBeGone modifications
    public static boolean isModEnabled = true;

    /**
     * Reads saved option values from {@code config/fogbegone.json}, or creates
     * a new file with default values if none exists yet.
     */
    public static void load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);

                if (json == null) {
                    save();
                    return;
                }

                // Load the global toggle
                if (json.has("isModEnabled")) isModEnabled = json.get("isModEnabled").getAsBoolean();

                // Load individual fog sliders and toggles if present in the JSON file
                if (json.has("underwaterFogOpacity")) ModOptions.UNDERWATER_FOG_OPACITY.set(json.get("underwaterFogOpacity").getAsInt());
                if (json.has("lavaFogOpacity")) ModOptions.LAVA_FOG_OPACITY.set(json.get("lavaFogOpacity").getAsInt());
                if (json.has("powderSnowFogOpacity")) {
                    ModOptions.POWDER_SNOW_FOG_OPACITY.set(json.get("powderSnowFogOpacity").getAsInt());
                } else if (json.has("powderedSnowFogOpacity")) {
                    ModOptions.POWDER_SNOW_FOG_OPACITY.set(json.get("powderedSnowFogOpacity").getAsInt());
                }
                if (json.has("renderDarknessFog")) ModOptions.RENDER_DARKNESS_FOG.set(json.get("renderDarknessFog").getAsBoolean());
                if (json.has("renderBlindnessFog")) ModOptions.RENDER_BLINDNESS_FOG.set(json.get("renderBlindnessFog").getAsBoolean());
                if (json.has("renderOverworldFog")) ModOptions.RENDER_OVERWORLD_FOG.set(json.get("renderOverworldFog").getAsBoolean());
                if (json.has("renderNetherFog")) ModOptions.RENDER_NETHER_FOG.set(json.get("renderNetherFog").getAsBoolean());
                if (json.has("renderEndFog")) ModOptions.RENDER_END_FOG.set(json.get("renderEndFog").getAsBoolean());
                if (json.has("renderBorderFog")) ModOptions.RENDER_BORDER_FOG.set(json.get("renderBorderFog").getAsBoolean());

            } catch (Exception e) {
                System.err.println("Failed to load FogBeGone config! Reverting to defaults.");
                e.printStackTrace();
            }
        } else {
            // Generate the file with default values if it doesn't exist yet
            save();
        }
    }

    /**
     * Writes all current option values to {@code config/fogbegone.json}.
     */
    public static void save() {
        JsonObject json = new JsonObject();

        // Save global toggle
        json.addProperty("isModEnabled", isModEnabled);

        // Save current OptionInstance values
        json.addProperty("underwaterFogOpacity", ModOptions.UNDERWATER_FOG_OPACITY.get());
        json.addProperty("lavaFogOpacity", ModOptions.LAVA_FOG_OPACITY.get());
        json.addProperty("powderSnowFogOpacity", ModOptions.POWDER_SNOW_FOG_OPACITY.get());
        json.addProperty("renderDarknessFog", ModOptions.RENDER_DARKNESS_FOG.get());
        json.addProperty("renderBlindnessFog", ModOptions.RENDER_BLINDNESS_FOG.get());
        json.addProperty("renderOverworldFog", ModOptions.RENDER_OVERWORLD_FOG.get());
        json.addProperty("renderNetherFog", ModOptions.RENDER_NETHER_FOG.get());
        json.addProperty("renderEndFog", ModOptions.RENDER_END_FOG.get());
        json.addProperty("renderBorderFog", ModOptions.RENDER_BORDER_FOG.get());

        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(json, writer);
        } catch (IOException e) {
            System.err.println("Failed to save FogBeGone config!");
            e.printStackTrace();
        }
    }

    /**
     * Restores all FogBeGone options to their vanilla-matching defaults and saves immediately.
     */
    public static void resetToDefaults() {
        isModEnabled = true;
        ModOptions.UNDERWATER_FOG_OPACITY.set(100);
        ModOptions.LAVA_FOG_OPACITY.set(100);
        ModOptions.POWDER_SNOW_FOG_OPACITY.set(100);
        ModOptions.RENDER_DARKNESS_FOG.set(true);
        ModOptions.RENDER_BLINDNESS_FOG.set(true);
        ModOptions.RENDER_OVERWORLD_FOG.set(true);
        ModOptions.RENDER_NETHER_FOG.set(true);
        ModOptions.RENDER_END_FOG.set(true);
        ModOptions.RENDER_BORDER_FOG.set(true);

        // Ensure changes are immediately written to the file
        save();
    }
}