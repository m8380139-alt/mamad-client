package ir.mamadcraft.client.music;

import java.awt.Desktop;
import java.net.URI;

/** سایت‌های موزیک پلیر: کلیک روی کاشی همان سایت را در مرورگر سیستم باز می‌کند. لیست را راحت می‌شود عوض کرد. */
public final class Sites {
    public static final class Site {
        public final String name, domain, url;
        public final int color;
        Site(String name, String domain, String url, int color) {
            this.name = name; this.domain = domain; this.url = url; this.color = color;
        }
    }

    public static final Site[] ALL = {
            new Site("Spotify", "spotify.com", "https://open.spotify.com/", 0xFF1DB954),
            new Site("SoundCloud", "soundcloud.com", "https://soundcloud.com/", 0xFFFF5500),
            new Site("Radio Javan", "radiojavan.com", "https://www.radiojavan.com/", 0xFFE5262B),
            new Site("Melovaz", "melovaz.com", "https://melovaz.com/", 0xFF8B5CF6),
    };

    private Sites() {}

    public static boolean isKnownDomain(String d) {
        for (Site s : ALL) if (s.domain.equals(d)) return true;
        return false;
    }

    /** فقط آدرس‌های لیست ثابت باز می‌شوند، در ترد جدا. */
    public static void open(final Site s) {
        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(new URI(s.url));
                } catch (Throwable ignored) {}
            }
        }, "MamadClient-OpenSite");
        t.setDaemon(true);
        t.start();
    }
}
