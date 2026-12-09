package com.darkages.client;

import com.darkages.DarkAges;
import net.fabricmc.api.ClientModInitializer;

/**
 * Client entrypoint. Rendering, screens and input registration go here.
 * This class lives in the client source set, so the dedicated server never loads it.
 */
public class DarkAgesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DarkAges.LOGGER.info("Dark Ages client is loading.");
    }
}
