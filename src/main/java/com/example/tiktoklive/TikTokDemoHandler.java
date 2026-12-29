package com.example.tiktoklive;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;

public class TikTokDemoHandler {
    public static void init() {
        NeoForge.EVENT_BUS.register(TikTokDemoHandler.class);
    }

    @SubscribeEvent
    public static void onChat(TikTokLiveEvents.Chat e) {
        TikTokLiveMod.LOGGER.info("[{}] {}: {}", e.channel, e.nickname, e.comment);
    }

    @SubscribeEvent
    public static void onGift(TikTokLiveEvents.Gift e) {
        TikTokLiveMod.LOGGER.info("[{}] {} mandou {} x{}", e.channel, e.nickname, e.giftName, e.count);
    }

    @SubscribeEvent
    public static void onLike(TikTokLiveEvents.Like e) {
        TikTokLiveMod.LOGGER.info("[{}] {} curtiu x{}", e.channel, e.nickname, e.count);
    }

    @SubscribeEvent
    public static void onJoin(TikTokLiveEvents.Join e) {
        TikTokLiveMod.LOGGER.info("[{}] {} entrou", e.channel, e.nickname);
    }
}
