package com.deepclient.gui.widgets;

import com.deepclient.module.settings.Setting;
import net.minecraft.client.gui.GuiGraphics;

/** 设置项控件基类 */
public abstract class SettingWidget<T extends Setting> extends Widget {

    protected final T setting;

    protected SettingWidget(T setting, int x, int y, int width, int height) {
        super(x, y, width, height);
        this.setting = setting;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        updateHover(mouseX, mouseY);
        renderBackground(g);
        renderLabel(g);
        renderValueControl(g);
    }

    protected void renderBackground(GuiGraphics g) {
        int bg = hovered ? 0xFF23232F : 0xFF1A1A24;
        fill(g, x, y, x + width, y + height, bg);
    }

    protected void renderLabel(GuiGraphics g) {
        g.drawString(mc().font, label(), x + 4, y + (height - 8) / 2, 0xFFDCDCDC);
    }

    protected void renderValueControl(GuiGraphics g) {
        // 由子类实现右侧控件
    }

    protected String label() {
        return setting.getDisplayName();
    }

    @Override
    public String tooltip() {
        return setting.getDescription();
    }

    /** 由 Screen 提供 Minecraft 实例（避免初始化期引用） */
    protected net.minecraft.client.Minecraft mc() {
        return net.minecraft.client.Minecraft.getInstance();
    }

    protected static void fill(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        if (y2 < y1) { int t = y1; y1 = y2; y2 = t; }
        if (x2 < x1) { int t = x1; x1 = x2; x2 = t; }
        g.fill(x1, y1, x2, y2, color);
    }
}
