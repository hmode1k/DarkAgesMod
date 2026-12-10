package com.darkages;

import com.darkages.core.age.Ages;
import com.darkages.core.command.DarkAgesCommands;
import com.darkages.core.tech.TechLoader;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.server.packs.PackType;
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
        Ages.bootstrap();
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new TechLoader());
        DarkAgesCommands.register();
    }
}
