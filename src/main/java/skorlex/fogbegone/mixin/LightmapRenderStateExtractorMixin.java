package skorlex.fogbegone.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import skorlex.fogbegone.config.ConfigManager;
import skorlex.fogbegone.util.ModOptions;

/**
 * Mixin targeting Minecraft's {@link LightmapRenderStateExtractor} to remove the
 * pulsing lightmap wave and gamma dimming caused by the Darkness status effect
 * whenever Darkness fog is disabled in FogBeGone's settings.
 */
@Mixin(LightmapRenderStateExtractor.class)
public class LightmapRenderStateExtractorMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    /**
     * Restores normal world brightness (gamma) and zeroes out the Darkness pulsing
     * intensity after {@link LightmapRenderStateExtractor#extract} finishes computing
     * the frame's lightmap render state.
     *
     * @param renderState  the extracted lightmap state passed to the renderer
     * @param partialTicks current frame partial tick delta
     * @param ci           mixin callback info
     */
    @Inject(method = "extract", at = @At("RETURN"))
    private void onExtractReturn(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
        // Do nothing if the mod is globally disabled or if Darkness rendering is enabled
        if (!ConfigManager.isModEnabled || ModOptions.RENDER_DARKNESS_FOG.get()) {
            return;
        }

        // Restore the player's normal gamma brightness and eliminate the Darkness pulsing wave
        if (this.minecraft.options != null) {
            renderState.brightness = Math.max(0.0F, this.minecraft.options.gamma().get().floatValue());
            renderState.darknessEffectScale = 0.0F;
        }
    }
}