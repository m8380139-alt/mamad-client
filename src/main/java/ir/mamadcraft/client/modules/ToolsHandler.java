package ir.mamadcraft.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.text.SimpleDateFormat;
import java.util.Date;

/** ابزارهای تازه: Clock, Uptime, Memory, Server Address, Combo Counter, Zoom, Time/Weather Changer, Hitbox و نمایش/مخفی‌کردن Boss Bar, Hot Bar, Tab. */
public class ToolsHandler {
    public static KeyBinding zoomKey;

    private static final long START = System.currentTimeMillis();
    private static final int ORANGE = 0xFF8B5CF6;
    private final SimpleDateFormat clockFormat = new SimpleDateFormat("HH:mm");

    private int combo;
    private long lastHit;
    private long lastAttack;
    private EntityLivingBase target;
    private int targetHurt;
    // متن Clock/Uptime/Memory هر نیم ثانیه ساخته می‌شود، نه هر فریم
    private long textTime;
    private String clockText = "", uptimeText = "", memoryText = "";
    private int prevResist;
    private boolean hitboxSet;

    @SubscribeEvent
    public void onAttack(AttackEntityEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.entityPlayer != mc.thePlayer || !(e.target instanceof EntityLivingBase)) return;
        // ضربه فقط وقتی شمرده می‌شود که هدف واقعاً آسیب ببیند (در onTick)
        EntityLivingBase t = (EntityLivingBase) e.target;
        if (t != target) { target = t; targetHurt = t.hurtTime; }
        lastAttack = System.currentTimeMillis();
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) { target = null; combo = 0; return; }

        if (target != null) {
            long now = System.currentTimeMillis();
            if (target.hurtTime > targetHurt && now - lastAttack < 1000) {
                if (now - lastHit > 2500) combo = 0;
                combo++;
                lastHit = now;
            }
            targetHurt = target.hurtTime;
            // مرجع موجود مرده/قدیمی نگه داشته نشود (حافظه)
            if (now - lastAttack > 2500) target = null;
        }

        int resist = mc.thePlayer.hurtResistantTime;
        if (resist > prevResist + 5) combo = 0;   // ضربه خوردی؛ کامبو قطع می‌شود
        prevResist = resist;

        if (ModuleManager.TIME.enabled) mc.theWorld.setWorldTime(6000L);
        if (ModuleManager.WEATHER.enabled) {
            mc.theWorld.setRainStrength(0f);
            mc.theWorld.setThunderStrength(0f);
        }

        boolean hb = ModuleManager.HITBOX.enabled;
        if (hb != hitboxSet) {
            mc.getRenderManager().setDebugBoundingBox(hb);
            hitboxSet = hb;
        }
    }

    @SubscribeEvent
    public void onFov(FOVUpdateEvent e) {
        if (ModuleManager.ZOOM.enabled && zoomKey != null && zoomKey.isKeyDown()) e.newfov *= 0.25f;
    }

    @SubscribeEvent
    public void onPre(RenderGameOverlayEvent.Pre e) {
        switch (e.type) {
            case BOSSHEALTH:
                if (!ModuleManager.BOSSBAR.enabled) e.setCanceled(true);
                break;
            case HOTBAR:
                if (!ModuleManager.HOTBAR.enabled) e.setCanceled(true);
                break;
            case PLAYER_LIST:
                if (!ModuleManager.TABLIST.enabled) e.setCanceled(true);
                break;
            default:
                break;
        }
    }

    private void refreshText() {
        long now = System.currentTimeMillis();
        if (now - textTime < 500) return;
        textTime = now;
        clockText = clockFormat.format(new Date(now));
        long s = (now - START) / 1000L;
        uptimeText = String.format("%d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60);
        Runtime rt = Runtime.getRuntime();
        memoryText = ((rt.totalMemory() - rt.freeMemory()) >> 20) + "/" + (rt.maxMemory() >> 20) + " MB";
    }

    private int infoW;

    private int line(FontRenderer fr, int w, int y, String label, String value) {
        int pw = fr.getStringWidth(label + "  ") + fr.getStringWidth(value) + 14;
        ir.mamadcraft.client.gui.Ui.statPill(fr, w / 2 - pw / 2, y, label, value,
                ModuleManager.hud(ORANGE, y * 3), ModuleManager.hud(0xFFFFFFFF, y * 3 + 25));
        if (pw > infoW) infoW = pw;
        return y + 17;
    }

    @SubscribeEvent
    public void onHud(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo || mc.thePlayer == null) return;
        FontRenderer fr = mc.fontRendererObj;
        int w = e.resolution.getScaledWidth();
        int y = 22;
        ir.mamadcraft.client.gui.HudLayout.begin(ir.mamadcraft.client.gui.HudLayout.INFO);
        infoW = 0;

        refreshText();
        if (ModuleManager.CLOCK.enabled) y = line(fr, w, y, "Time", clockText);
        if (ModuleManager.UPTIME.enabled) y = line(fr, w, y, "Uptime", uptimeText);
        if (ModuleManager.MEMORY.enabled) y = line(fr, w, y, "Memory", memoryText);
        if (ModuleManager.SERVER.enabled) {
            ServerData sd = mc.getCurrentServerData();
            y = line(fr, w, y, "Server", sd == null ? "Singleplayer" : sd.serverIP);
        }
        if (ModuleManager.COMBO.enabled && combo > 0 && System.currentTimeMillis() - lastHit < 2500) {
            y = line(fr, w, y, "Combo", String.valueOf(combo));
        }
        ir.mamadcraft.client.gui.HudLayout.end(ir.mamadcraft.client.gui.HudLayout.INFO, w / 2 - infoW / 2, 22, infoW, y - 25);
    }
}
