package com.deepclient.hud.elements;

import com.deepclient.DeepClient;
import com.deepclient.hud.HudElement;
import com.deepclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;

import java.util.Locale;

/** FPS / 延迟 / 服务器信息 */
public class ServerInfoHud extends HudElement {

    private int frames = 0;
    private int fps = 0;
    private long lastSecond = System.currentTimeMillis();

    public ServerInfoHud() {
        super("ServerInfo", "服务器", "FPS / 延迟 / 服务器地址", 4, 120);
    }

    @Override
    public void render(GuiGraphics g, float delta, int screenW, int screenH) {
        long now = System.currentTimeMillis();
        frames++;
        if (now - lastSecond >= 1000) {
            fps = frames;
            frames = 0;
            lastSecond = now;
        }

        drawRow(g, 0, "FPS: " + fps);
        drawRow(g, 1, "延迟: " + getPing() + " ms");
        drawRow(g, 2, DeepClient.INSTANCE.serverAddress());
    }

    private int getPing() {
        try {
            if (mc().player == null || mc().getConnection() == null) return 0;
            PlayerInfo info = mc().getConnection().getPlayerInfo(mc().player.getUUID());
            return info == null ? 0 : info.getLatency();
        } catch (Exception e) {
            return 0;
        }
    }

    private void drawRow(GuiGraphics g, int row, String s) {
        int yy = y + row * 11;
        int w = RenderUtil.textWidth(s) + 8;
        RenderUtil.fill(g, x, yy, x + w, yy + 11, 0x840A0A12);
        g.drawString(mc().font, s, x + 4, yy + 2, 0xFFE8E8FF);
    }

    @Override
    public int getWidth() {
        return 140;
    }

    @Override
    public int getHeight() {
        return 33;
    }
}
