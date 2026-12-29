package com.example.tiktoklive;

import net.neoforged.bus.api.Event;

public final class TikTokLiveEvents {
    private TikTokLiveEvents() {}

    public static class Base extends Event {
        public final String channel, uniqueId, nickname;
        public Base(String c, String u, String n) {
            this.channel = c; this.uniqueId = u; this.nickname = n;
        }
    }

    public static class Chat extends Base {
        public final String comment;
        public Chat(String c, String u, String n, String comment) {
            super(c, u, n); this.comment = comment;
        }
    }

    public static class Gift extends Base {
        public final String giftName;
        public final int count;
        public Gift(String c, String u, String n, String g, int k) {
            super(c, u, n); this.giftName = g; this.count = k;
        }
    }

    public static class Like extends Base {
        public final int count;
        public Like(String c, String u, String n, int k) {
            super(c, u, n); this.count = k;
        }
    }

    public static class Join extends Base {
        public Join(String c, String u, String n) { super(c, u, n); }
    }

    public static class Social extends Base {
        public Social(String c, String u, String n) { super(c, u, n); }
    }
}
