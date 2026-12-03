package ir.mamadcraft.client.modules;

import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/** لیست ماژول‌های HUD و ذخیره/خواندن روشن‌وخاموش بودنشان. */
public final class ModuleManager {
    public static final class Module {
        public final String name;
        public boolean enabled;
        Module(String name, boolean enabled) { this.name = name; this.enabled = enabled; }
    }

    public static final List<Module> MODULES = new ArrayList<Module>();
    public static final Module GAMING = add("Gaming Mode", false);
    public static final Module FPS = add("FPS", true);
    public static final Module CPS = add("CPS", true);
    public static final Module PING = add("Ping", true);
    public static final Module COORDS = add("Coordinates", false);
    public static final Module KEYSTROKES = add("Keystrokes", false);
    public static final Module ARMOR = add("Armor Status", false);
    public static final Module POTIONS = add("Potion Effects", false);
    public static final Module REACH = add("Reach Display", false);
    public static final Module SPRINT = add("Toggle Sprint", false);
    public static final Module SNEAK = add("Toggle Sneak", false);
    public static final Module FULLBRIGHT = add("Fullbright", false);
    public static final Module NOHURT = add("No Hurt Cam", false);
    public static final Module CROSSHAIR = add("Custom Crosshair", false);
    public static final Module CHAT = add("Chat Tweaks", false);
    public static final Module FRIENDS = add("Friend/Enemy Colors", false);
    public static final Module CLOCK = add("Clock", false);
    public static final Module UPTIME = add("Uptime", false);
    public static final Module MEMORY = add("Memory", false);
    public static final Module SERVER = add("Server Address", false);
    public static final Module COMBO = add("Combo Counter", false);
    public static final Module ZOOM = add("Zoom", false);
    public static final Module TIME = add("Time Changer", false);
    public static final Module WEATHER = add("Weather Changer", false);
    public static final Module HITBOX = add("Hitbox", false);
    public static final Module BOSSBAR = add("Boss Bar", true);
    public static final Module HOTBAR = add("Hot Bar", true);
    public static final Module TABLIST = add("Tab", true);
    public static final Module WATERMARK = add("Watermark", true);
    public static final Module BOOST = add("FPS Boost", false);
    public static final Module CULLING = add("Entity Culling", false);
    public static final Module DIRECTION = add("Direction", false);
    public static final Module SPEED = add("Speed", false);
    public static final Module ITEMS = add("Item Counter", false);

    /** تنظیمات اصلی بازی قبل از FPS Boost، تا با خاموش‌کردن (حتی بعد از ری‌استارت) برگردند. */
    public static final java.util.Map<String, String> perfOrig = new java.util.LinkedHashMap<String, String>();

    /** حالت قبلی ماژول‌ها قبل از Gaming Mode، تا با خاموش‌کردنش (حتی بعد از ری‌استارت) برگردند. */
    public static final java.util.Map<String, Boolean> gamingPrev = new java.util.LinkedHashMap<String, Boolean>();

    /** ماژول‌هایی که Gaming Mode روشن می‌کند: بخش FPS (Performance) + کیبورد. */
    private static Module[] gamingSet() {
        return new Module[]{FPS, MEMORY, BOOST, CULLING, KEYSTROKES};
    }

    /** روشن/خاموش‌کردن یک ماژول؛ برای Gaming Mode ماژول‌های بالا هم روشن می‌شوند یا برمی‌گردند. */
    public static void toggle(Module m) {
        m.enabled = !m.enabled;
        if (m != GAMING) return;
        if (m.enabled) {
            gamingPrev.clear();
            for (Module g : gamingSet()) { gamingPrev.put(g.name, g.enabled); g.enabled = true; }
        } else {
            for (Module g : gamingSet()) {
                Boolean was = gamingPrev.get(g.name);
                if (was != null) g.enabled = was;
            }
            gamingPrev.clear();
        }
    }

    /** رنگ RGB متحرک (offset برای فاصله‌انداختن رنگ خطوط). */
    public static int rgb(int offset) {
        float hue = ((System.currentTimeMillis() % 4000L) / 4000f + Math.abs(offset) / 360f) % 1f;
        return java.awt.Color.HSBtoRGB(hue, 0.85f, 1f);
    }

    /** با Gaming Mode رنگ RGB متحرک، وگرنه رنگ عادی. */
    public static int hud(int base, int offset) {
        return GAMING.enabled ? rgb(offset) : base;
    }

    public static int crossColor = 0x8B5CF6;
    public static String crossShape = "cross";
    public static boolean hideSystem = false, filterSpam = true;
    public static final java.util.Set<String> friends = new java.util.LinkedHashSet<String>();
    public static final java.util.Set<String> enemies = new java.util.LinkedHashSet<String>();

    private static void loadSet(String v, java.util.Set<String> set) {
        set.clear();
        if (v == null) return;
        for (String x : v.split(",")) {
            String name = x.trim();
            if (!name.isEmpty()) set.add(name.toLowerCase(Locale.ROOT));
        }
    }

    private static String join(java.util.Set<String> set) {
        StringBuilder b = new StringBuilder();
        for (String x : set) { if (b.length() > 0) b.append(','); b.append(x); }
        return b.toString();
    }

    private ModuleManager() {}

    private static Module add(String name, boolean def) {
        Module m = new Module(name, def);
        MODULES.add(m);
        return m;
    }

    private static File file() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        dir.mkdirs();
        return new File(dir, "mamadclient.properties");
    }

    public static void load() {
        File f = file();
        if (!f.exists()) return;
        try (FileInputStream in = new FileInputStream(f)) {
            Properties p = new Properties();
            p.load(in);
            for (Module m : MODULES) {
                String v = p.getProperty(m.name);
                if (v != null) m.enabled = Boolean.parseBoolean(v);
            }
            try {
                String c = p.getProperty("crosshair.color");
                if (c != null) crossColor = Integer.parseInt(c, 16) & 0xFFFFFF;
            } catch (Exception ignored) { }
            String sh = p.getProperty("crosshair.shape");
            if (sh != null) {
                String shape = sh.toLowerCase(Locale.ROOT);
                if (shape.equals("cross") || shape.equals("dot") || shape.equals("circle")) crossShape = shape;
            }
            hideSystem = Boolean.parseBoolean(p.getProperty("chat.hidesystem", "false"));
            filterSpam = Boolean.parseBoolean(p.getProperty("chat.spam", "true"));
            perfOrig.clear();
            for (String k : p.stringPropertyNames()) {
                if (k.startsWith("perf.orig.")) perfOrig.put(k.substring("perf.orig.".length()), p.getProperty(k));
            }
            gamingPrev.clear();
            for (String k : p.stringPropertyNames()) {
                if (k.startsWith("gaming.prev.")) gamingPrev.put(k.substring("gaming.prev.".length()), Boolean.parseBoolean(p.getProperty(k)));
            }
            loadSet(p.getProperty("friends"), friends);
            loadSet(p.getProperty("enemies"), enemies);
            // Keep each name in only one list, even if an old or edited config overlaps them.
            enemies.removeAll(friends);
            ir.mamadcraft.client.gui.HudLayout.load(p);
        } catch (Exception e) {
            System.out.println("[MamadClient] config load failed: " + e);
        }
    }

    public static void save() {
        try (FileOutputStream out = new FileOutputStream(file())) {
            Properties p = new Properties();
            for (Module m : MODULES) p.setProperty(m.name, String.valueOf(m.enabled));
            p.setProperty("crosshair.color", Integer.toHexString(crossColor));
            p.setProperty("crosshair.shape", crossShape);
            p.setProperty("chat.hidesystem", String.valueOf(hideSystem));
            p.setProperty("chat.spam", String.valueOf(filterSpam));
            for (java.util.Map.Entry<String, String> en : perfOrig.entrySet()) p.setProperty("perf.orig." + en.getKey(), en.getValue());
            for (java.util.Map.Entry<String, Boolean> en : gamingPrev.entrySet()) p.setProperty("gaming.prev." + en.getKey(), String.valueOf(en.getValue()));
            p.setProperty("friends", join(friends));
            p.setProperty("enemies", join(enemies));
            ir.mamadcraft.client.gui.HudLayout.save(p);
            p.store(out, "Mamad Client");
        } catch (Exception e) {
            System.out.println("[MamadClient] config save failed: " + e);
        }
    }
}
