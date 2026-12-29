package com.example.tiktoklive;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(TikTokLiveMod.MOD_ID)
public class TikTokLiveMod {
    public static final String MOD_ID = "tiktoklive";
    public static final Logger LOGGER = LoggerFactory.getLogger("tiktoklive");
    public static final TikTokLiveManager MANAGER = new TikTokLiveManager();

    public TikTokLiveMod(IEventBus modBus, ModContainer container) {
        modBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.addListener(TikTokCommand::register);
        TikTokDemoHandler.init();
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        TikTokConfig.load();
        LOGGER.info("TikTok Live mod pronto. Canais configurados: {}", TikTokConfig.channels);
        MANAGER.connectAllFromConfig();
    }
}
