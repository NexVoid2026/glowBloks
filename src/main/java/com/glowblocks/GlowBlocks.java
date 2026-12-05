package com.glowblocks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GlowBlocks implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("glowblocks");

	@Override
	public void onInitializeClient() {
		GlowConfig.load();
		ClientTickEvents.END_CLIENT_TICK.register(GlowScanner::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> GlowScanner.forget());
	}
}
