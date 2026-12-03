package ir.mamadcraft.client.modules;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Chat Tweaks (حذف اسپم و پیام‌های سیستمی) + رنگی کردن اسم دوست‌ها (سبز) و دشمن‌ها (قرمز). */
public class ChatHandler {
    private String lastText = "";
    private long lastTime;

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent e) {
        if (e.message == null) return;
        if (ModuleManager.CHAT.enabled) {
            if (ModuleManager.hideSystem && e.type == 1) { e.setCanceled(true); return; }
            if (ModuleManager.filterSpam && e.type == 0) {
                String t = e.message.getUnformattedText();
                long now = System.currentTimeMillis();
                if (t.equals(lastText) && now - lastTime < 5000) { e.setCanceled(true); return; }
                lastText = t;
                lastTime = now;
            }
        }
        if (ModuleManager.FRIENDS.enabled && e.type == 0) {
            String s = e.message.getFormattedText();
            String out = NameTint.tint(s, ModuleManager.friends, ModuleManager.enemies);
            // پیام‌های دارای کلیک/هاور (لینک، دکمه‌ی سرور) را دست نمی‌زنیم تا خراب نشوند
            if (!out.equals(s) && !hasEvents(e.message)) e.message = new ChatComponentText(out);
        }
    }

    private static boolean hasEvents(IChatComponent c) {
        if (c.getChatStyle().getChatClickEvent() != null || c.getChatStyle().getChatHoverEvent() != null) return true;
        for (Object o : c.getSiblings()) {
            if (hasEvents((IChatComponent) o)) return true;
        }
        return false;
    }
}
