package com.deepclient.notification;

import com.deepclient.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** 右上角通知管理器 */
public class NotificationManager {

    private static final int WIDTH = 140;
    private static final int ITEM_HEIGHT = 26;

    private final List<Notification> notifications = new ArrayList<>();

    public void add(Notification notification) {
        notifications.add(notification);
        if (notifications.size() > 6) notifications.remove(0);
    }

    public void add(String title, String message, int color, long durationMs) {
        add(new Notification(title, message, color, durationMs));
    }

    public void update() {
        Iterator<Notification> it = notifications.iterator();
        while (it.hasNext()) if (it.next().expired()) it.remove();
    }

    public void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (notifications.isEmpty()) return;

        int screenW = g.guiWidth();
        int x = screenW - WIDTH - 4;
        int y = 4;

        for (Notification n : notifications) {
            float slide = n.slideIn();
            float life = n.lifeRatio();
            int alpha = (int) (Math.min(slide, life < 0.2F ? life / 0.2F : 1.0F) * 220);
            if (alpha <= 2) { y += ITEM_HEIGHT; continue; }

            int bg = (alpha << 24) | 0x0A0A12;
            int aColor = (alpha << 24) | (n.getColor() & 0xFFFFFF);

            int drawX = x + (int) ((1 - slide) * WIDTH);
            RenderUtil.fill(g, drawX, y, drawX + WIDTH, y + ITEM_HEIGHT - 2, bg);
            RenderUtil.fill(g, drawX, y, drawX + 3, y + ITEM_HEIGHT - 2, aColor);
            RenderUtil.outline(g, drawX, y, WIDTH, ITEM_HEIGHT - 2, (alpha << 24) | 0x404050);
            g.drawString(mc.font, RenderUtil.shortText(n.getTitle(), 18), drawX + 7, y + 4, aColor);
            g.drawString(mc.font, RenderUtil.shortText(n.getMessage(), 30), drawX + 7, y + 14, (alpha << 24) | 0xB0B0C0);
            y += ITEM_HEIGHT;
        }
    }

    public void clear() {
        notifications.clear();
    }
}
