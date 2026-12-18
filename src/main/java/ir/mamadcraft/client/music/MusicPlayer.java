package ir.mamadcraft.client.music;

import javazoom.jl.player.JavaSoundAudioDevice;
import javazoom.jl.player.Player;
import net.minecraft.client.Minecraft;

import java.awt.Desktop;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * پلیر موزیک آفلاین: فایل‌های mp3 داخل پوشهٔ mamadclient/music را از سیستم می‌خواند و پخش می‌کند.
 * پخش در ترد جدا انجام می‌شود تا بازی هنگ نکند.
 */
public final class MusicPlayer {
    private static final List<File> tracks = Collections.synchronizedList(new ArrayList<File>());
    private static volatile int index = -1;
    private static volatile boolean playing;
    private static volatile boolean paused;
    private static volatile float volume = 0.7f;
    private static volatile String error = "";
    private static volatile long session;          // با هر پخش جدید زیاد می‌شود تا ترد قبلی خودش را ببندد
    private static volatile Player current;

    private MusicPlayer() {}

    // ---------------------------------------------------------------- وضعیت برای GUI

    public static boolean isPlaying() { return playing && !paused; }
    public static boolean isActive() { return playing; }
    public static float volume() { return volume; }
    public static String error() { return error; }
    public static int index() { return index; }
    public static List<File> tracks() { return tracks; }

    public static String currentName() {
        int i = index;
        if (i < 0 || i >= tracks.size()) return "";
        return nameOf(tracks.get(i));
    }

    public static String nameOf(File f) {
        String n = f.getName();
        int dot = n.lastIndexOf('.');
        return dot > 0 ? n.substring(0, dot) : n;
    }

    // ---------------------------------------------------------------- پوشه

    public static File folder() {
        File d = new File(Minecraft.getMinecraft().mcDataDir, "mamadclient/music");
        if (!d.isDirectory()) d.mkdirs();
        return d;
    }

    /** پوشهٔ موزیک را در فایل‌منیجر خود سیستم باز می‌کند. */
    public static void openFolder() {
        final File d = folder();
        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(d);
                    else error = "Cannot open the folder on this system";
                } catch (Throwable e) {
                    error = "Cannot open the folder";
                }
            }
        }, "MamadClient-OpenMusicDir");
        t.setDaemon(true);
        t.start();
    }

    /** لیست فایل‌های mp3 پوشه را دوباره می‌خواند. */
    public static void refresh() {
        File[] files = folder().listFiles();
        List<File> list = new ArrayList<File>();
        if (files != null) {
            Arrays.sort(files, new Comparator<File>() {
                public int compare(File a, File b) { return a.getName().compareToIgnoreCase(b.getName()); }
            });
            for (File f : files) {
                if (f.isFile() && f.getName().toLowerCase(Locale.ROOT).endsWith(".mp3")) list.add(f);
            }
        }
        File cur = index >= 0 && index < tracks.size() ? tracks.get(index) : null;
        synchronized (tracks) {
            tracks.clear();
            tracks.addAll(list);
        }
        index = cur != null ? list.indexOf(cur) : -1;
        if (index < 0 && playing) stop();
    }

    // ---------------------------------------------------------------- کنترل

    public static void play(int i) {
        if (i < 0 || i >= tracks.size()) return;
        final File f = tracks.get(i);
        final long my = ++session;
        killCurrent();
        index = i;
        playing = true;
        paused = false;
        error = "";
        Thread t = new Thread(new Runnable() {
            public void run() { run0(f, my); }
        }, "MamadClient-Music");
        t.setDaemon(true);
        t.start();
    }

    private static void run0(File f, long my) {
        boolean finished = false;
        try {
            BufferedInputStream in = new BufferedInputStream(new FileInputStream(f), 64 * 1024);
            Player p = new Player(in, new Device());
            current = p;
            try {
                p.play();
                finished = true;
            } finally {
                p.close();
                in.close();
            }
        } catch (Throwable e) {
            if (session == my) error = "Cannot play this file";
        } finally {
            if (session == my) {
                current = null;
                if (finished) next();      // آهنگ تمام شد: برو بعدی
                else playing = false;
            }
        }
    }

    private static void killCurrent() {
        Player p = current;
        current = null;
        if (p != null) {
            try { p.close(); } catch (Throwable ignored) {}
        }
    }

    public static void toggle() {
        if (!playing) {
            if (tracks.isEmpty()) return;
            play(index >= 0 ? index : 0);
        } else {
            paused = !paused;
        }
    }

    public static void next() {
        int n = tracks.size();
        if (n == 0) { stop(); return; }
        play((index + 1) % n);
    }

    public static void prev() {
        int n = tracks.size();
        if (n == 0) { stop(); return; }
        play((index - 1 + n) % n);
    }

    public static void stop() {
        session++;
        playing = false;
        paused = false;
        killCurrent();
    }

    public static void setVolume(float v) {
        volume = Math.max(0f, Math.min(1f, v));
    }

    /** خروجی صدا با قابلیت مکث و تغییر بلندی صدا. */
    private static final class Device extends JavaSoundAudioDevice {
        @Override
        protected void writeImpl(short[] samples, int offs, int len) throws javazoom.jl.decoder.JavaLayerException {
            while (paused && playing) {
                try { Thread.sleep(40); } catch (InterruptedException e) { return; }
            }
            // بلندی صدا: نمونه‌های صدا را در ضریب صدا ضرب می‌کنیم (مستقل از نسخهٔ کتابخانه)
            float v = volume;
            if (v >= 0.999f) {
                super.writeImpl(samples, offs, len);
            } else {
                short[] tmp = new short[len];
                for (int i = 0; i < len; i++) tmp[i] = (short) (samples[offs + i] * v);
                super.writeImpl(tmp, 0, len);
            }
        }
        }
    }
}
