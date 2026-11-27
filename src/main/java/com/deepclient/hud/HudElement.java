package com.deepclient.hud;

import com.deepclient.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * HUD 元素基类。位置存于 x/y（左上角锚点），由 HudEditorScreen 拖拽调整、ConfigManager 保存。
 */
public abstract class HudElement {

    public final String name;
    /** 中文名（HUD 编辑器显示用） */
    public final String display;
    public final String description;

    public boolean visible = true;
    public int x, y;

    protected HudElement(String name, String description, int defaultX, int defaultY) {
        this(name, null, description, defaultX, defaultY);
    }

    protected HudElement(String name, String display, String description, int defaultX, int defaultY) {
        this.name = name;
        this.display = display == null || display.isEmpty() ? name : display;
        this.description = description;
        this.x = defaultX;
        this.y = defaultY;
    }

    public Minecraft mc() {
        return Minecraft.getInstance();
    }

    public abstract void render(GuiGraphics g, float delta, int screenW, int screenH);

    public abstract int getWidth();

    public abstract int getHeight();

    /** HUD 编辑器里显示用 */
    public void renderPreviewBox(GuiGraphics g) {
        RenderUtil.outline(g, x - 1, y - 1, getWidth() + 2, getHeight() + 2, 0xFF00C0C0);
        RenderUtil.fill(g, x, y, x + getWidth(), y + getHeight(), 0x30303048);
    }

    public boolean hover(double mouseX, double mouseY) {
        return RenderUtil.hover(mouseX, mouseY, x, y, getWidth(), getHeight());
    }
}
