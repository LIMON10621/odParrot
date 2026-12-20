package com.parrot.originscommands;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(OriginsCommands.MOD_ID)
public final class OriginsCommands {
    public static final String MOD_ID = "originscommands";
    public static final Logger LOGGER = LogManager.getLogger();

    public OriginsCommands() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);
        ConfigManager.load();
        ForgeEvents.register();
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("OriginsCommands loaded.");
    }
}
