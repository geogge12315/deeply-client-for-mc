package com.deepclient.hud.elements;

import com.deepclient.hud.HudElement;
import com.deepclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;

/** 坐标 / 朝向 / 移动速度 */
public class InfoHud extends HudElement {

    private static final String[] DIRS = {"南", "西南", "西", "西北", "北", "东北", "东", "东南"};

    public InfoHud() {
        super("Info", "信息", "坐标 / 朝向 / 速度", 4, 80);
    }

    @Override
    public void render(GuiGraphics g, float delta, int screenW, int screenH) {
        LocalPlayer p = mc().player;
        if (p == null) return;

        String coords = String.format("XYZ: %.1f / %.1f / %.1f", p.getX(), p.getY(), p.getZ());
        String dir = "朝向: " + direction(p.getYRot());
        double speed = Math.sqrt(p.getDeltaMovement().x * p.getDeltaMovement().x + p.getDeltaMovement().z * p.getDeltaMovement().z) * 20.0;
        String speedText = String.format("速度: %.1f m/s", speed);

        drawRow(g, 0, coords);
        drawRow(g, 1, dir);
        drawRow(g, 2, speedText);
    }

    private void drawRow(GuiGraphics g, int row, String s) {
        int yy = y + row * 11;
        int w = RenderUtil.textWidth(s) + 8;
        RenderUtil.fill(g, x, yy, x + w, yy + 11, 0x840A0A12);
        g.drawString(mc().font, s, x + 4, yy + 2, 0xFFE8E8FF);
    }

    public static String direction(float yaw) {
        int index = (int) Math.floor((yaw + 22.5D) / 45.0D) & 7;
        return DIRS[(index + 8) % 8];
    }

    @Override
    public int getWidth() {
        return 150;
    }

    @Override
    public int getHeight() {
        return 33;
    }
}
