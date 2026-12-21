package com.foxzeringc;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entrypoint. FOXZERING CLIENT is a client-side mod, so all functionality lives in the
 * {@code com.foxzeringc.client} package; this class only provides the mod id, logger and identifiers.
 */
public class FoxzeringClient implements ModInitializer {
	public static final String MOD_ID = "foxzering-client";

	/** Logger named after the mod id. */
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("FOXZERING CLIENT common entrypoint loaded");
	}

	/** Creates an identifier in the mod's namespace. */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
