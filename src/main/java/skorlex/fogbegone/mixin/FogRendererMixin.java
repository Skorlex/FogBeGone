package skorlex.fogbegone.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import skorlex.fogbegone.config.ConfigManager;
import skorlex.fogbegone.util.ModOptions;

/**
 * Mixin targeting Minecraft's {@link FogRenderer} to override fog types,
 * status-effect fog visibility, and fog start/end distances based on FogBeGone settings.
 */
@Mixin(FogRenderer.class)
public class FogRendererMixin {

    /**
     * Overrides the detected {@link FogType} when underwater, lava, or powder snow fog opacity
     * is set to 0%, switching it to {@link FogType#ATMOSPHERIC} so close-range tinting and
     * dense fog walls are completely removed.
     *
     * @param camera the active game camera
     * @param cir    callback info holding the resolved {@link FogType}
     */
    @Inject(method = "getFogType", at = @At("RETURN"), cancellable = true)
    private void onGetFogType(Camera camera, CallbackInfoReturnable<FogType> cir) {
        // If the mod is disabled globally, do not alter the fog type
        if (!ConfigManager.isModEnabled) return;

        FogType current = cir.getReturnValue();
        if (current == FogType.WATER && ModOptions.UNDERWATER_FOG_OPACITY.get() == 0) {
            cir.setReturnValue(FogType.ATMOSPHERIC);
        } else if (current == FogType.LAVA && ModOptions.LAVA_FOG_OPACITY.get() == 0) {
            cir.setReturnValue(FogType.ATMOSPHERIC);
        } else if (current == FogType.POWDER_SNOW && ModOptions.POWDER_SNOW_FOG_OPACITY.get() == 0) {
            cir.setReturnValue(FogType.ATMOSPHERIC);
        }
    }

    /**
     * Intercepts {@link FogEnvironment#isApplicable(FogType, Entity)} inside {@code setupFog} and
     * {@code computeFogColor} to disable Blindness or Darkness fog environments when toggled off.
     *
     * @param instance the fog environment being evaluated
     * @param fogType  the current fog type
     * @param entity   the camera entity
     * @return {@code false} if the effect's fog is disabled by user config; otherwise vanilla behavior
     */
    @Redirect(
            method = {"setupFog", "computeFogColor"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;isApplicable(Lnet/minecraft/world/level/material/FogType;Lnet/minecraft/world/entity/Entity;)Z")
    )
    private boolean redirectIsApplicable(FogEnvironment instance, FogType fogType, Entity entity) {
        // If the mod is disabled, instantly return the default vanilla behavior
        if (!ConfigManager.isModEnabled) {
            return instance.isApplicable(fogType, entity);
        }

        String className = instance.getClass().getSimpleName();

        if (className.contains("Blindness") && !ModOptions.RENDER_BLINDNESS_FOG.get()) {
            return false;
        }
        if (className.contains("Darkness") && !ModOptions.RENDER_DARKNESS_FOG.get()) {
            return false;
        }

        return instance.isApplicable(fogType, entity);
    }

    /**
     * Adjusts render-distance border fog, fluid/powder-snow fog opacity multipliers, and
     * per-dimension atmospheric fog distances after {@link FogRenderer#setupFog} computes vanilla {@link FogData}.
     *
     * @param camera                 the active game camera
     * @param renderDistanceInChunks current client render distance in chunks
     * @param deltaTracker           frame delta tracker
     * @param darkenWorldAmount      world darkening factor (e.g., boss fights)
     * @param level                  the active client level
     * @param shouldCreateBossFog    whether boss fog is active (added in Minecraft 26.4)
     * @param cir                    callback info holding the resulting {@link FogData}
     */
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void onSetupFogReturn(
            Camera camera,
            int renderDistanceInChunks,
            DeltaTracker deltaTracker,
            float darkenWorldAmount,
            ClientLevel level,
            boolean shouldCreateBossFog,
            CallbackInfoReturnable<FogData> cir
    ) {
        // If the mod is disabled globally, do not apply any custom fog distances
        if (!ConfigManager.isModEnabled) return;

        FogData fog = cir.getReturnValue();
        if (fog == null) return;

        // Disable render-distance border fog when toggled off
        if (!ModOptions.RENDER_BORDER_FOG.get()) {
            fog.renderDistanceStart = Float.MAX_VALUE;
            fog.renderDistanceEnd = Float.MAX_VALUE;
        }

        // Minecraft 26.4 uses camera.getFogType() for raw fluid/powder-snow detection
        FogType baseFogType = camera.getFogType();
        Entity entity = camera.entity();

        // Scale lava fog distances when opacity is between 1% and 99%
        if (baseFogType == FogType.LAVA) {
            int opacity = ModOptions.LAVA_FOG_OPACITY.get();
            if (opacity > 0 && opacity < 100) {
                float multiplier = 100.0f / opacity;
                fog.environmentalStart *= multiplier;
                fog.environmentalEnd *= multiplier;
            }
            return;
        }

        // Scale powder snow fog distances (including skyEnd and cloudEnd) when opacity is between 1% and 99%
        if (baseFogType == FogType.POWDER_SNOW) {
            int opacity = ModOptions.POWDER_SNOW_FOG_OPACITY.get();
            if (opacity > 0 && opacity < 100) {
                float multiplier = 100.0f / opacity;
                fog.environmentalStart *= multiplier;
                fog.environmentalEnd *= multiplier;
                fog.skyEnd *= multiplier;
                fog.cloudEnd *= multiplier;
            }
            return;
        }

        // Preserve vanilla status-effect fog distances when those effects are enabled
        if (entity instanceof LivingEntity living) {
            if (living.hasEffect(MobEffects.BLINDNESS) && ModOptions.RENDER_BLINDNESS_FOG.get()) return;
            if (living.hasEffect(MobEffects.DARKNESS) && ModOptions.RENDER_DARKNESS_FOG.get()) return;
        }

        // Scale underwater fog distances when opacity is between 1% and 99%
        if (baseFogType == FogType.WATER) {
            int opacity = ModOptions.UNDERWATER_FOG_OPACITY.get();
            if (opacity > 0 && opacity < 100) {
                float multiplier = 100.0f / opacity;
                fog.environmentalStart *= multiplier;
                fog.environmentalEnd *= multiplier;
            }
            return;
        }

        // Check dimension-specific atmospheric fog toggles
        boolean shouldDisableAtmospheric = false;

        if (level.dimension() == Level.OVERWORLD && !ModOptions.RENDER_OVERWORLD_FOG.get()) {
            shouldDisableAtmospheric = true;
        } else if (level.dimension() == Level.NETHER && !ModOptions.RENDER_NETHER_FOG.get()) {
            shouldDisableAtmospheric = true;
        } else if (level.dimension() == Level.END && !ModOptions.RENDER_END_FOG.get()) {
            shouldDisableAtmospheric = true;
        }

        if (shouldDisableAtmospheric) {
            fog.environmentalStart = Float.MAX_VALUE;
            fog.environmentalEnd = Float.MAX_VALUE;
        }
    }
}