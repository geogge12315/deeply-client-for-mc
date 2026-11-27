package com.deepclient.gui.widgets;

import net.minecraft.client.gui.GuiGraphics;

/** 所有 GUI 控件基类 */
public abstract class Widget implements Comparable<Widget> {

    public int x, y, width, height;
    public boolean visible = true;
    protected boolean hovered;

    public Widget(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public abstract void render(GuiGraphics g, int mouseX, int mouseY, float delta);

    public void updateHover(int mouseX, int mouseY) {
        hovered = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    /** 返回 true 表示鼠标事件被消费 */
    public boolean onMouseClick(int mouseX, int mouseY, int button) {
        return false;
    }

    public void onMouseDrag(int mouseX, int mouseY, int button, double dragX, double dragY) {
    }

    public void onMouseRelease(int mouseX, int mouseY, int button) {
    }

    public boolean onKeyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    public boolean onCharTyped(char chr, int modifiers) {
        return false;

    }

    public boolean isHovered() {
        return hovered;
    }

    /** 悬停提示文本（默认无） */
    public String tooltip() {
        return "";
    }

    @Override
    public int compareTo(Widget o) {
        return 0;
    }
}
