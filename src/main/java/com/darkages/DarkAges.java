package com.darkages;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entrypoint. Runs on both the client and the dedicated server.
 * Client-only code belongs in {@code com.darkages.client}, never here.
 */
public class DarkAges implements ModInitializer {
    public static final String MOD_ID = "darkages";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Dark Ages is loading.");
    }
}
