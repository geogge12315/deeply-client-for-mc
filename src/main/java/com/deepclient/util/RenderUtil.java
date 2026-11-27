package com.deepclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * 颜色与 2D 渲染小工具。
 * Deeply Client v1.5
 */
public final class RenderUtil {

    private RenderUtil() {}

    /** ARGB 打包 */
    public static int argb(int alpha, int red, int green, int blue) {
        return (clamp(alpha) << 24) | (clamp(red) << 16) | (clamp(green) << 8) | clamp(blue);
    }

    public static int clamp(int v) {
        return v & 0xFF;
    }

    /** 取符合索引的彩虹渐变色 */
    public static int rainbow(int index, float alpha, float offset, float speed) {
        long time = (long) (System.currentTimeMillis() / 16.0 * speed + offset);
        float h = (time % 360 + index * 20) % 360F / 360F;
        int rgb = java.awt.Color.HSBtoRGB(h, 1.0F, 1.0F);
        return (clamp((int) (alpha * 255F)) << 24) | (rgb & 0xFFFFFF);
    }

    public static int rainbow(int index) {
        return rainbow(index, 1.0F, 0F, 1.0F);
    }

    /** 填充矩形（自动排序坐标） */
    public static void fill(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        if (x1 == x2 || y1 == y2) return;
        if (x2 < x1) { int t = x1; x1 = x2; x2 = t; }
        if (y2 < y1) { int t = y1; y1 = y2; y2 = t; }
        g.fill(x1, y1, x2, y2, color);
    }

    /** 绘制描边矩形 */
    public static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        fill(g, x, y, x + w, y + 1, color);
        fill(g, x, y + h - 1, x + w, y + h, color);
        fill(g, x, y + 1, x + 1, y + h - 1, color);
        fill(g, x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    /** 文本 */
    public static void text(GuiGraphics g, String text, int x, int y, int color, boolean shadow) {
        Minecraft mc = Minecraft.getInstance();
        if (shadow) g.drawString(mc.font, text, x, y, color);
        else g.drawString(mc.font, text, x, y, color, false);
    }

    public static void text(GuiGraphics g, String text, int x, int y, int color) {
        text(g, text, x, y, color, true);
    }

    /** 居中文本 */
    public static void textCenter(GuiGraphics g, String text, int centerX, int y, int color, boolean shadow) {
        Minecraft mc = Minecraft.getInstance();
        int w = mc.font.width(text);
        g.drawString(mc.font, text, centerX - w / 2, y, color, shadow);
    }

    public static int textWidth(String text) {
        return Minecraft.getInstance().font.width(text);
    }

    /** 上下滚动 clamp（用于 GUI 面板） */
    public static int clampScroll(int offset, int contentHeight, int viewport) {
        if (viewport >= contentHeight) return 0;
        int max = contentHeight - viewport;
        return Math.max(0, Math.min(offset, max));
    }

    /** 截断过长文本，加省略号 */
    public static String shortText(String text, int maxChars) {
        if (text == null) return "";
        if (text.length() <= maxChars) return text;
        return text.substring(0, maxChars - 1) + "…";
    }

    /** 以左上角+宽高方式填充（-clickGUI 底条用） */
    public static void fillCenter(GuiGraphics g, int left, int top, int w, int h, int color) {
        fill(g, left, top, left + w, top + h, color);
    }

    /** 通用 hover 判断 */
    public static boolean hover(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }
}
