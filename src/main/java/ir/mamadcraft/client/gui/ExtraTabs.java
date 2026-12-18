package ir.mamadcraft.client.gui;

import ir.mamadcraft.client.music.Favicons;
import ir.mamadcraft.client.music.MusicPlayer;
import ir.mamadcraft.client.music.Sites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.awt.Desktop;
import java.io.File;
import java.util.List;

/** تب‌های Music و Packs منوی کلاینت (رسم و کلیک). مختصات از MamadMenu می‌آید. */
final class ExtraTabs {
    static final int ROW_H = 22;
    private static final int TILE_H = 62;

    private ExtraTabs() {}

    // ---------------------------------------------------------------- ابزار

    private static FontRenderer fr() { return Minecraft.getMinecraft().fontRendererObj; }

    private static void clip(int x, int y, int w, int h) {
        Minecraft mc = Minecraft.getMinecraft();
        int f = new ScaledResolution(mc).getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x * f, mc.displayHeight - (y + h) * f, w * f, h * f);
    }

    private static void unclip() { GL11.glDisable(GL11.GL_SCISSOR_TEST); }

    private static void centered(String s, int midX, int y, int color) {
        fr().drawString(s, midX - fr().getStringWidth(s) / 2, y, color);
    }

    private static void pill(String label, int x, int y, int w, int h, boolean accent, int mx, int my) {
        boolean hov = Ui.inside(mx, my, x, y, w, h);
        int base = accent ? (hov ? Ui.ACCENT_HOVER : Ui.ACCENT) : (hov ? Ui.BTN_HOVER : Ui.BTN);
        Ui.roundRect(x, y, w, h, h / 2, base);
        centered(label, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    private static void drawIconTex(ResourceLocation r, int x, int y, int size) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(r);
        GlStateManager.enableBlend();
        GlStateManager.color(1f, 1f, 1f, 1f);
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, size, size, size, size);
    }

    // ---------------------------------------------------------------- Music

    private static int tileW(int cw) { return (cw - 3 * 8) / 4; }
    private static int tileX(int cx, int cw, int i) { return cx + i * (tileW(cw) + 8); }

    /** بخش پلیر آفلاین از این y شروع می‌شود. */
    private static int offTop(int cy) { return cy + 22 + TILE_H + 14; }

    static void drawMusic(int cx, int cy, int cw, int ch, float scroll, int mx, int my) {
        FontRenderer f = fr();
        f.drawString("LISTEN ONLINE", cx + 2, cy + 4, 0xFF8A8A92);

        int tw = tileW(cw);
        for (int i = 0; i < Sites.ALL.length; i++) {
            Sites.Site s = Sites.ALL[i];
            int x = tileX(cx, cw, i), y = cy + 18;
            boolean hov = Ui.inside(mx, my, x, y, tw, TILE_H);
            int yy = hov ? y - 2 : y;
            Ui.roundRect(x, yy, tw, TILE_H, 12, 0x30FFFFFF);
            Ui.roundRectV(x, yy, tw, TILE_H, 12, Ui.lerp(0x00000000, s.color & 0x00FFFFFF | 0x66000000, hov ? 1f : 0.7f), 0x10000000);
            // آیکون سایت (از خود سایت گرفته می‌شود)؛ تا نیامده حرف اول
            Ui.roundRect(x + 10, yy + 10, 28, 28, 8, 0xFF1A1B20);
            ResourceLocation fav = Favicons.get(s.domain);
            if (fav != null) drawIconTex(fav, x + 14, yy + 14, 20);
            else centered(s.name.substring(0, 1), x + 24, yy + 20, s.color);
            f.drawStringWithShadow(f.trimStringToWidth(s.name, tw - 20), x + 10, yy + 42, 0xFFFFFFFF);
            f.drawString(">", x + tw - 12, yy + 14, hov ? 0xFFFFFFFF : 0xFF8A8A92);
        }

        // پلیر آفلاین
        int top = offTop(cy);
        int h = ch - (top - cy);
        Ui.roundRect(cx, top, cw, h, 12, 0x28FFFFFF);
        f.drawStringWithShadow("Offline music", cx + 14, top + 12, 0xFFFFFFFF);
        f.drawString("mp3 files from your music folder", cx + 14, top + 24, 0xFF8A8A92);

        int bw = 78;
        pill("Open folder", cx + cw - 14 - bw, top + 10, bw, 18, true, mx, my);
        pill("Refresh", cx + cw - 14 - bw - 6 - 56, top + 10, 56, 18, false, mx, my);

        // نوار پخش
        int by = top + 40;
        Ui.roundRect(cx + 10, by, cw - 20, 30, 10, 0x40000000);
        int px = cx + 18;
        boolean playing = MusicPlayer.isPlaying();
        boolean h1 = Ui.inside(mx, my, px, by + 5, 20, 20);
        Ui.roundRect(px, by + 5, 20, 20, 10, h1 ? 0x44FFFFFF : 0x28FFFFFF);
        centered("<", px + 10, by + 11, 0xFFFFFFFF);
        px += 26;
        boolean h2 = Ui.inside(mx, my, px, by + 3, 24, 24);
        Ui.roundRect(px, by + 3, 24, 24, 12, h2 ? Ui.ACCENT_HOVER : Ui.ACCENT);
        if (playing) {
            Ui.roundRect(px + 8, by + 9, 3, 12, 1, 0xFFFFFFFF);
            Ui.roundRect(px + 14, by + 9, 3, 12, 1, 0xFFFFFFFF);
        } else {
            centered(">", px + 12 + 1, by + 11, 0xFFFFFFFF);
        }
        px += 30;
        boolean h3 = Ui.inside(mx, my, px, by + 5, 20, 20);
        Ui.roundRect(px, by + 5, 20, 20, 10, h3 ? 0x44FFFFFF : 0x28FFFFFF);
        centered(">", px + 10, by + 11, 0xFFFFFFFF);
        px += 28;

        int volW = 70;
        int infoW = cx + cw - 18 - volW - 10 - px;
        String now = MusicPlayer.currentName();
        String err = MusicPlayer.error();
        String line = !err.isEmpty() ? err : now.isEmpty() ? "Nothing playing" : now;
        f.drawString(f.trimStringToWidth(line, infoW), px, by + 11, !err.isEmpty() ? 0xFFFF6B6B : now.isEmpty() ? 0xFF8A8A92 : 0xFFFFFFFF);

        // بلندی صدا
        int vx = cx + cw - 18 - volW, vy = by + 13;
        Ui.roundRect(vx, vy, volW, 4, 2, 0xFF3C4048);
        Ui.roundRect(vx, vy, Math.max(4, (int) (volW * MusicPlayer.volume())), 4, 2, Ui.ACCENT);
        Ui.roundRect(vx + (int) ((volW - 6) * MusicPlayer.volume()), vy - 3, 6, 10, 3, 0xFFFFFFFF);

        // لیست آهنگ‌ها
        int ly = by + 38;
        int lh = top + h - ly - 8;
        List<File> tracks = MusicPlayer.tracks();
        if (tracks.isEmpty()) {
            centered("Put .mp3 files in the music folder", cx + cw / 2, ly + lh / 2 - 8, 0xFF8A8A92);
            centered("then press Refresh", cx + cw / 2, ly + lh / 2 + 4, 0xFF6A6A72);
            return;
        }
        clip(cx + 10, ly, cw - 20, lh);
        int cur = MusicPlayer.index();
        synchronized (tracks) {
            for (int i = 0; i < tracks.size(); i++) {
                int ry = ly + i * ROW_H - (int) scroll;
                if (ry + ROW_H < ly || ry > ly + lh) continue;
                boolean hov = Ui.inside(mx, my, cx + 10, ry, cw - 20, ROW_H - 2) && Ui.inside(mx, my, cx + 10, ly, cw - 20, lh);
                boolean isCur = i == cur && MusicPlayer.isActive();
                if (isCur) Ui.roundRect(cx + 10, ry, cw - 20, ROW_H - 2, 8, 0x558B5CF6);
                else if (hov) Ui.roundRect(cx + 10, ry, cw - 20, ROW_H - 2, 8, 0x22FFFFFF);
                f.drawString(String.valueOf(i + 1), cx + 18, ry + 7, 0xFF8A8A92);
                f.drawString(f.trimStringToWidth(MusicPlayer.nameOf(tracks.get(i)), cw - 70), cx + 40, ry + 7, isCur ? 0xFFFFFFFF : 0xFFD0D0D6);
            }
        }
        unclip();
    }

    /** بیشترین اسکرول لیست آهنگ‌ها. */
    static float musicMaxScroll(int cy, int ch) {
        int top = offTop(cy);
        int h = ch - (top - cy);
        int lh = h - 40 - 38 - 8;
        return Math.max(0, MusicPlayer.tracks().size() * ROW_H - lh);
    }

    static void clickMusic(int cx, int cy, int cw, int ch, float scroll, int mx, int my) {
        int tw = tileW(cw);
        for (int i = 0; i < Sites.ALL.length; i++) {
            if (Ui.inside(mx, my, tileX(cx, cw, i), cy + 18, tw, TILE_H)) { Sites.open(Sites.ALL[i]); return; }
        }
        int top = offTop(cy);
        int h = ch - (top - cy);
        int bw = 78;
        if (Ui.inside(mx, my, cx + cw - 14 - bw, top + 10, bw, 18)) { MusicPlayer.openFolder(); return; }
        if (Ui.inside(mx, my, cx + cw - 14 - bw - 6 - 56, top + 10, 56, 18)) { MusicPlayer.refresh(); return; }

        int by = top + 40;
        int px = cx + 18;
        if (Ui.inside(mx, my, px, by + 5, 20, 20)) { MusicPlayer.prev(); return; }
        px += 26;
        if (Ui.inside(mx, my, px, by + 3, 24, 24)) { MusicPlayer.toggle(); return; }
        px += 30;
        if (Ui.inside(mx, my, px, by + 5, 20, 20)) { MusicPlayer.next(); return; }

        int volW = 70;
        int vx = cx + cw - 18 - volW;
        if (Ui.inside(mx, my, vx - 4, by + 6, volW + 8, 18)) {
            MusicPlayer.setVolume((mx - vx) / (float) volW);
            return;
        }

        int ly = by + 38;
        int lh = top + h - ly - 8;
        if (Ui.inside(mx, my, cx + 10, ly, cw - 20, lh)) {
            int i = (int) ((my - ly + scroll) / ROW_H);
            if (i >= 0 && i < MusicPlayer.tracks().size()) MusicPlayer.play(i);
        }
    }

    // ---------------------------------------------------------------- Packs

    static void openPacksFolder() {
        final File d = Minecraft.getMinecraft().getResourcePackRepository().getDirResourcepacks();
        Thread t = new Thread(new Runnable() {
            public void run() {
                try { if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(d); } catch (Throwable ignored) {}
            }
        }, "MamadClient-OpenPacksDir");
        t.setDaemon(true);
        t.start();
    }

    static void refreshPacks() {
        Minecraft.getMinecraft().getResourcePackRepository().updateRepositoryEntriesAll();
    }

    private static int packsListTop(int cy) { return cy + 36; }

    static float packsMaxScroll(int cy, int ch) {
        int n = Minecraft.getMinecraft().getResourcePackRepository().getRepositoryEntriesAll().size()
                + Minecraft.getMinecraft().getResourcePackRepository().getRepositoryEntries().size();
        return Math.max(0, n * 40 - (ch - 36));
    }

    @SuppressWarnings("unchecked")
    static void drawPacks(int cx, int cy, int cw, int ch, float scroll, int mx, int my) {
        FontRenderer f = fr();
        Minecraft mc = Minecraft.getMinecraft();
        ResourcePackRepository repo = mc.getResourcePackRepository();

        int bw = 86;
        pill("Open folder", cx + cw - bw, cy + 2, bw, 20, false, mx, my);
        pill("Manage packs", cx + cw - bw * 2 - 6 - 10, cy + 2, bw + 10, 20, true, mx, my);
        f.drawString("Your resource packs", cx + 2, cy + 8, 0xFF8A8A92);

        List<ResourcePackRepository.Entry> active = repo.getRepositoryEntries();
        List<ResourcePackRepository.Entry> all = repo.getRepositoryEntriesAll();

        int top = packsListTop(cy);
        int lh = ch - 36;
        clip(cx, top, cw, lh);
        int row = 0;
        // اول پک‌های فعال، بعد بقیه
        for (int pass = 0; pass < 2; pass++) {
            List<ResourcePackRepository.Entry> src = pass == 0 ? active : all;
            for (ResourcePackRepository.Entry e : src) {
                if (pass == 1 && active.contains(e)) continue;
                int y = top + row * 40 - (int) scroll;
                row++;
                if (y + 38 < top || y > top + lh) continue;
                boolean hov = Ui.inside(mx, my, cx, y, cw, 36) && Ui.inside(mx, my, cx, top, cw, lh);
                Ui.roundRect(cx, y, cw, 36, 10, hov ? 0x36FFFFFF : 0x28FFFFFF);
                e.bindTexturePackIcon(mc.getTextureManager());
                GlStateManager.color(1f, 1f, 1f, 1f);
                Gui.drawModalRectWithCustomSizedTexture(cx + 6, y + 4, 0, 0, 28, 28, 28, 28);
                f.drawStringWithShadow(f.trimStringToWidth(e.getResourcePackName(), cw - 120), cx + 42, y + 8, 0xFFFFFFFF);
                String desc = e.getTexturePackDescription();
                if (desc != null) f.drawString(f.trimStringToWidth(desc.replaceAll("\u00a7.", ""), cw - 120), cx + 42, y + 21, 0xFF8A8A92);
                if (pass == 0) {
                    Ui.roundRect(cx + cw - 52, y + 11, 42, 14, 7, 0x554CD964);
                    centered("ACTIVE", cx + cw - 31, y + 14, 0xFF6BE675);
                }
            }
        }
        unclip();
        if (row == 0) {
            centered("No resource packs yet", cx + cw / 2, top + lh / 2 - 10, 0xFF8A8A92);
            centered("Press Open folder and drop your packs in", cx + cw / 2, top + lh / 2 + 3, 0xFF6A6A72);
        }
    }

    static void clickPacks(GuiScreen menu, int cx, int cy, int cw, int mx, int my) {
        int bw = 86;
        if (Ui.inside(mx, my, cx + cw - bw, cy + 2, bw, 20)) { openPacksFolder(); return; }
        if (Ui.inside(mx, my, cx + cw - bw * 2 - 6 - 10, cy + 2, bw + 10, 20)) {
            Minecraft.getMinecraft().displayGuiScreen(new GuiScreenResourcePacks(menu));
        }
    }
}
