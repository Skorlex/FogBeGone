package skorlex.fogbegone.util;

import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.Component;
import skorlex.fogbegone.config.ConfigManager;

/**
 * Defines all client configuration {@link OptionInstance} sliders and toggles
 * used by FogBeGone's settings screen and rendering mixins.
 */
public class ModOptions {

    /**
     * Controls underwater fog density from 0% (OFF) to 100% (Default).
     */
    public static final OptionInstance<Integer> UNDERWATER_FOG_OPACITY = new OptionInstance<>(
            "fogbegone.option.underwater",
            OptionInstance.cachedConstantTooltip(Component.translatable("fogbegone.tooltip.underwater")),
            (caption, value) -> {
                if (value == 0) return Component.empty().append(caption).append(": ").append(Component.translatable("options.off"));
                if (value == 100) return Component.empty().append(caption).append(": Default");
                return Component.empty().append(caption).append(": ").append(value.toString()).append("%");
            },
            new OptionInstance.IntRange(0, 100),
            100,
            (val) -> ConfigManager.save()
    );

    /**
     * Controls lava fog density from 0% (OFF) to 100% (Default).
     */
    public static final OptionInstance<Integer> LAVA_FOG_OPACITY = new OptionInstance<>(
            "fogbegone.option.lava",
            OptionInstance.cachedConstantTooltip(Component.translatable("fogbegone.tooltip.lava")),
            (caption, value) -> {
                if (value == 0) return Component.empty().append(caption).append(": ").append(Component.translatable("options.off"));
                if (value == 100) return Component.empty().append(caption).append(": Default");
                return Component.empty().append(caption).append(": ").append(value.toString()).append("%");
            },
            new OptionInstance.IntRange(0, 100),
            100,
            (val) -> ConfigManager.save()
    );

    /**
     * Controls powder snow fog density from 0% (OFF) to 100% (Default).
     */
    public static final OptionInstance<Integer> POWDER_SNOW_FOG_OPACITY = new OptionInstance<>(
            "fogbegone.option.powder_snow",
            OptionInstance.cachedConstantTooltip(Component.translatable("fogbegone.tooltip.powder_snow")),
            (caption, value) -> {
                if (value == 0) return Component.empty().append(caption).append(": ").append(Component.translatable("options.off"));
                if (value == 100) return Component.empty().append(caption).append(": Default");
                return Component.empty().append(caption).append(": ").append(value.toString()).append("%");
            },
            new OptionInstance.IntRange(0, 100),
            100,
            (val) -> ConfigManager.save()
    );

    /**
     * Toggles both the Darkness status-effect fog wall and pulsing lightmap dimming.
     */
    public static final OptionInstance<Boolean> RENDER_DARKNESS_FOG = OptionInstance.createBoolean(
            "fogbegone.option.darkness",
            OptionInstance.cachedConstantTooltip(Component.translatable("fogbegone.tooltip.darkness")),
            (caption, value) -> value ? Component.literal("Default") : Component.translatable("options.off"),
            true,
            (val) -> ConfigManager.save()
    );

    /**
     * Toggles the Blindness status-effect fog wall.
     */
    public static final OptionInstance<Boolean> RENDER_BLINDNESS_FOG = OptionInstance.createBoolean(
            "fogbegone.option.blindness",
            OptionInstance.cachedConstantTooltip(Component.translatable("fogbegone.tooltip.blindness")),
            (caption, value) -> value ? Component.literal("Default") : Component.translatable("options.off"),
            true,
            (val) -> ConfigManager.save()
    );

    /**
     * Toggles distant atmospheric fog in the Overworld.
     */
    public static final OptionInstance<Boolean> RENDER_OVERWORLD_FOG = OptionInstance.createBoolean(
            "fogbegone.option.overworld",
            OptionInstance.cachedConstantTooltip(Component.translatable("fogbegone.tooltip.overworld")),
            (caption, value) -> value ? Component.literal("Default") : Component.translatable("options.off"),
            true,
            (val) -> ConfigManager.save()
    );

    /**
     * Toggles biome atmospheric fog in the Nether.
     */
    public static final OptionInstance<Boolean> RENDER_NETHER_FOG = OptionInstance.createBoolean(
            "fogbegone.option.nether",
            OptionInstance.cachedConstantTooltip(Component.translatable("fogbegone.tooltip.nether")),
            (caption, value) -> value ? Component.literal("Default") : Component.translatable("options.off"),
            true,
            (val) -> ConfigManager.save()
    );

    /**
     * Toggles atmospheric fog in The End.
     */
    public static final OptionInstance<Boolean> RENDER_END_FOG = OptionInstance.createBoolean(
            "fogbegone.option.end",
            OptionInstance.cachedConstantTooltip(Component.translatable("fogbegone.tooltip.end")),
            (caption, value) -> value ? Component.literal("Default") : Component.translatable("options.off"),
            true,
            (val) -> ConfigManager.save()
    );

    /**
     * Toggles render-distance border fog at the edge of loaded chunks.
     */
    public static final OptionInstance<Boolean> RENDER_BORDER_FOG = OptionInstance.createBoolean(
            "fogbegone.option.border",
            OptionInstance.cachedConstantTooltip(Component.translatable("fogbegone.tooltip.border")),
            (caption, value) -> value ? Component.literal("Default") : Component.translatable("options.off"),
            true,
            (val) -> ConfigManager.save()
    );
}