package ir.mamadcraft.client.music;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * آیکون هر سایت موزیک را موقع اجرا از خود سایت می‌گیرد (مثل بوکمارک مرورگر)؛
 * فقط برای دامنه‌های لیست ثابت. اگر نشد، کاشی با حرف اول اسم نمایش داده می‌شود.
 */
public final class Favicons {
    private static final int MAX_BYTES = 256 * 1024;

    private static final Map<String, ResourceLocation> done = new HashMap<String, ResourceLocation>();   // فقط ترد اصلی
    private static final Map<String, BufferedImage> ready = new HashMap<String, BufferedImage>();
    private static final Set<String> loading = Collections.synchronizedSet(new HashSet<String>());
    private static final Set<String> failed = Collections.synchronizedSet(new HashSet<String>());

    private Favicons() {}

    /** از ترد اصلی صدا بزن؛ تا آماده نشده null. */
    public static ResourceLocation get(final String domain) {
        ResourceLocation r = done.get(domain);
        if (r != null) return r;
        synchronized (ready) {
            BufferedImage img = ready.remove(domain);
            if (img != null) {
                r = Minecraft.getMinecraft().getTextureManager()
                        .getDynamicTextureLocation("mamadfav_" + domain.replace('.', '_'), new DynamicTexture(img));
                done.put(domain, r);
                return r;
            }
        }
        if (!failed.contains(domain) && loading.add(domain)) {
            Thread t = new Thread(new Runnable() {
                public void run() { fetch(domain); }
            }, "MamadClient-Favicon");
            t.setDaemon(true);
            t.start();
        }
        return null;
    }

    public static void retryFailed() { failed.clear(); }

    private static void fetch(String domain) {
        try {
            if (!Sites.isKnownDomain(domain)) throw new IllegalArgumentException("unknown domain");
            HttpURLConnection c = (HttpURLConnection) new URL("https://www.google.com/s2/favicons?sz=64&domain=" + domain).openConnection();
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(6000);
            c.setReadTimeout(6000);
            c.setRequestProperty("User-Agent", "MamadClient/1.0");
            if (c.getResponseCode() != 200) throw new RuntimeException("http " + c.getResponseCode());
            InputStream in = c.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    if (out.size() > MAX_BYTES) throw new RuntimeException("too big");
                }
            } finally {
                in.close();
            }
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(out.toByteArray()));
            if (img == null || img.getWidth() > 256 || img.getHeight() > 256) throw new RuntimeException("bad image");
            synchronized (ready) { ready.put(domain, img); }
        } catch (Throwable e) {
            failed.add(domain);
        } finally {
            loading.remove(domain);
        }
    }
}
