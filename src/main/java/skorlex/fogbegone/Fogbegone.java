package skorlex.fogbegone;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import skorlex.fogbegone.client.gui.FogBegoneOptionsScreen;
import skorlex.fogbegone.config.ConfigManager;

/**
 * Main client entrypoint for FogBeGone.
 * Handles config loading, keybinding registration, the {@code /fogbegone} client command,
 * and opening the FogBeGone settings screen.
 */
public class Fogbegone implements ClientModInitializer {
	public static final String MOD_ID = "fogbegone";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// Custom keybinding category shown in Minecraft's Controls menu
	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(MOD_ID, "settings_category")
	);

	// Default F9 keybinding to open the FogBeGone settings screen
	private static final KeyMapping openSettingsKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping(
					"key.fogbegone.open_settings",
					InputConstants.Type.KEYBOARD,
					InputConstants.KEY_F9,
					CATEGORY
			)
	);

	// Deferred flag so /fogbegone opens the GUI after ChatScreen finishes closing
	private static boolean openSettingsFromCommand = false;

	@Override
	public void onInitializeClient() {
		LOGGER.info("Initializing FogBeGone on the client...");

		// Load config/fogbegone.json as soon as the client starts
		ConfigManager.load();

		// Register the client-side /fogbegone command to open the settings menu
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
			dispatcher.register(
					ClientCommands.literal("fogbegone")
							.executes(context -> {
								openSettingsFromCommand = true;
								return 1;
							})
			);
		});

		// Check for keybind presses or deferred /fogbegone command requests each client tick
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openSettingsKey.consumeClick()) {
				client.gui.setScreen(new FogBegoneOptionsScreen(client.gui.screen(), client.options));
			}

			if (openSettingsFromCommand) {
				openSettingsFromCommand = false;
				client.gui.setScreen(new FogBegoneOptionsScreen(client.gui.screen(), client.options));
			}
		});
	}

	/**
	 * Helper method to construct namespaced {@link Identifier} instances under {@code fogbegone}.
	 *
	 * @param path the resource path
	 * @return the namespaced {@link Identifier}
	 */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}