package com.example.tiktoklive;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TikTokLiveManager {
    private final Map<String, EulerWebSocketClient> clients = new ConcurrentHashMap<>();

    public void connectAllFromConfig() {
        if (TikTokConfig.apiKey.isBlank()) {
            TikTokLiveMod.LOGGER.warn("Sem apiKey — pulando conexões. Edite config/tiktoklive.json");
            return;
        }
        TikTokConfig.channels.forEach(this::connect);
    }

    public void connect(String username) {
        if (clients.containsKey(username)) {
            TikTokLiveMod.LOGGER.info("Já conectado em {}", username);
            return;
        }
        EulerWebSocketClient c = new EulerWebSocketClient(username, TikTokConfig.apiKey);
        clients.put(username, c);
        c.connect();
    }

    public void disconnect(String username) {
        EulerWebSocketClient c = clients.remove(username);
        if (c != null) c.disconnect();
    }
}
