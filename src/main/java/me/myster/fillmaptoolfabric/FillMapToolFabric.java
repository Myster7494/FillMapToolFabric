package me.myster.fillmaptoolfabric;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FillMapToolFabric implements ModInitializer {
	public static final String MOD_ID = "fillmaptoolfabric";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final String FILLED_MAP_ID = "filled_map_id";

	@Override
	public void onInitialize() {
		UseEntityCallback.EVENT.register(FillMapToolItem::useEntityCallback);
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			FillMapToolCommand.register(dispatcher);
		});
	}
}