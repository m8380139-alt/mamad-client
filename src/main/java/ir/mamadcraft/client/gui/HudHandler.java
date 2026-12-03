package ir.mamadcraft.client.gui;

import ir.mamadcraft.client.modules.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayDeque;
import java.util.Deque;

/** نمایش ماژول‌های FPS / CPS / Ping / مختصات روی صفحه. */
public class HudHandler {
    private final Deque<Long> clicks = new ArrayDeque<Long>();

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (e.button == 0 && e.buttonstate) clicks.addLast(System.currentTimeMillis());
    }

    private int cps() {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.removeFirst();
        return clicks.size();
    }

    private void line(Minecraft mc, int y, String label, String value) {
        int pw = Ui.statPill(mc.fontRendererObj, 4, y, label, value,
                ModuleManager.hud(BrandingHandler.ORANGE, y * 3), ModuleManager.hud(0xFFFFFFFF, y * 3 + 25));
        if (pw > maxW) maxW = pw;
    }

    private int maxW;

    private static final String[] DIRECTIONS = {"S +Z", "SW", "W -X", "NW", "N -Z", "NE", "E +X", "SE"};

    @SubscribeEvent
    public void onHud(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo || mc.thePlayer == null) return;
        HudLayout.begin(HudLayout.STATS);
        maxW = 0;
        int y = 24;
        if (ModuleManager.FPS.enabled) { line(mc, y, "FPS", String.valueOf(Minecraft.getDebugFPS())); y += 17; }
        if (ModuleManager.CPS.enabled) { line(mc, y, "CPS", String.valueOf(cps())); y += 17; }
        if (ModuleManager.PING.enabled) {
            int ping = 0;
            if (mc.getNetHandler() != null) {
                NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
                if (info != null) ping = info.getResponseTime();
            }
            line(mc, y, "Ping", ping + " ms"); y += 17;
        }
        if (ModuleManager.COORDS.enabled) {
            line(mc, y, "XYZ", MathHelper.floor_double(mc.thePlayer.posX) + " " + MathHelper.floor_double(mc.thePlayer.posY)
                    + " " + MathHelper.floor_double(mc.thePlayer.posZ));
            y += 17;
        }
        if (ModuleManager.DIRECTION.enabled) {
            // yaw صفر یعنی جنوب (+Z)
            int d = MathHelper.floor_double(mc.thePlayer.rotationYaw * 8.0 / 360.0 + 0.5) & 7;
            line(mc, y, "Facing", DIRECTIONS[d]); y += 17;
        }
        if (ModuleManager.SPEED.enabled) {
            double mx = mc.thePlayer.posX - mc.thePlayer.prevPosX, mz = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
            line(mc, y, "Speed", String.format("%.1f b/s", Math.sqrt(mx * mx + mz * mz) * 20.0)); y += 17;
        }
        HudLayout.end(HudLayout.STATS, 4, 24, maxW, y - 27);
    }
}
