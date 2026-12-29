package com.example.tiktoklive;

import com.google.gson.*;
import net.neoforged.neoforge.common.NeoForge;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;

public class EulerWebSocketClient {
    private final String username;
    private final String apiKey;
    private WebSocket webSocket;

    public EulerWebSocketClient(String username, String apiKey) {
        this.username = username;
        this.apiKey = apiKey;
    }

    public void connect() {
        try {
            HttpClient http = HttpClient.newHttpClient();
            URI uri = URI.create(String.format(
                "wss://ws.eulerstream.com?uniqueId=%s&apiKey=%s",
                username, apiKey
            ));
            http.newWebSocketBuilder()
                .buildAsync(uri, new Listener())
                .whenComplete((ws, err) -> {
                    if (err != null) {
                        TikTokLiveMod.LOGGER.error("Falha ao conectar em {}", username, err);
                    } else {
                        this.webSocket = ws;
                        TikTokLiveMod.LOGGER.info("Conectado ao WS da Euler Stream: {}", username);
                    }
                });
        } catch (Exception e) {
            TikTokLiveMod.LOGGER.error("Exceção ao conectar", e);
        }
    }

    public void disconnect() {
        if (webSocket != null) {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "bye");
        }
    }

    private class Listener implements WebSocket.Listener {
        private final StringBuilder buffer = new StringBuilder();

        @Override public void onOpen(WebSocket ws) { ws.request(1); }

        @Override
        public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                String msg = buffer.toString();
                buffer.setLength(0);
                handle(msg);
            }
            ws.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket ws, int code, String reason) {
            TikTokLiveMod.LOGGER.info("WS fechado ({}): {} {}", username, code, reason);
            return null;
        }

        @Override
        public void onError(WebSocket ws, Throwable t) {
            TikTokLiveMod.LOGGER.error("Erro no WS de {}", username, t);
        }
    }

    private void handle(String message) {
        try {
            JsonObject root = JsonParser.parseString(message).getAsJsonObject();
            String type = root.has("type") ? root.get("type").getAsString() : "";
            JsonObject data = root.has("data") && root.get("data").isJsonObject()
                ? root.getAsJsonObject("data") : new JsonObject();

            String uniqueId = "", nickname = "";
            if (data.has("user") && data.get("user").isJsonObject()) {
                JsonObject user = data.getAsJsonObject("user");
                uniqueId = str(user, "uniqueId");
                nickname = str(user, "nickname");
                if (nickname.isEmpty()) nickname = uniqueId;
            }

            switch (type) {
                case "WebcastChatMessage" -> NeoForge.EVENT_BUS.post(
                    new TikTokLiveEvents.Chat(username, uniqueId, nickname, str(data, "comment")));

                case "WebcastGiftMessage" -> {
                    String giftName = "";
                    if (data.has("giftDetails") && data.get("giftDetails").isJsonObject()) {
                        giftName = str(data.getAsJsonObject("giftDetails"), "giftName");
                    }
                    int count = data.has("repeatCount") ? data.get("repeatCount").getAsInt() : 1;
                    NeoForge.EVENT_BUS.post(
                        new TikTokLiveEvents.Gift(username, uniqueId, nickname, giftName, count));
                }

                case "WebcastLikeMessage" -> {
                    int count = data.has("count") ? data.get("count").getAsInt() : 0;
                    NeoForge.EVENT_BUS.post(
                        new TikTokLiveEvents.Like(username, uniqueId, nickname, count));
                }

                case "WebcastMemberMessage" -> NeoForge.EVENT_BUS.post(
                    new TikTokLiveEvents.Join(username, uniqueId, nickname));

                case "WebcastSocialMessage" -> NeoForge.EVENT_BUS.post(
                    new TikTokLiveEvents.Social(username, uniqueId, nickname));

                default -> { }
            }
        } catch (Exception e) {
            TikTokLiveMod.LOGGER.warn("Mensagem malformada: {}", message, e);
        }
    }

    private static String str(JsonObject o, String k) {
        return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : "";
    }
}
