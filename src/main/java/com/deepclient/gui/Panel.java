package com.deepclient.gui;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.util.RenderUtil;
import com.deepclient.gui.widgets.ModuleButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** 分类面板：拖动、折叠、模块列表、控制条 */
public class Panel {

    public static final int PANEL_WIDTH = 112;
    public static final int HEADER_HEIGHT = 15;
    public final Category category;
    public int x, y;
    public boolean collapsed;

    private final List<ModuleButton> buttons = new ArrayList<>();
    private int contentScroll;
    private boolean dragging;
    private int dragOffsetX, dragOffsetY;
    private final ModuleButton.SettingPanel configOpener;

    public Panel(Category category, int x, int y, ModuleButton.SettingPanel configOpener) {
        this.category = category;
        this.x = x;
        this.y = y;
        this.configOpener = configOpener;
        rebuild();
        GuiState.PanelData saved = GuiState.get(category.name());
        if (saved != null) {
            this.x = saved.x;
            this.y = saved.y;
            this.collapsed = saved.collapsed;
        }
    }

    public void rebuild() {
        buttons.clear();
        com.deepclient.DeepClient dc = DeepClient_holder();
        if (dc == null) return;
        int idx = 0;
        for (Module m : dc.moduleManager.getByCategory(category)) {
            buttons.add(new ModuleButton(m, x, -999, PANEL_WIDTH, configOpener));
            idx++;
        }
        contentScroll = RenderUtil.clampScroll(contentScroll, contentHeight(), viewportHeight());
    }

    /** 静态寻址避免循环依赖 */
    private static com.deepclient.DeepClient DeepClient_holder() {
        return com.deepclient.DeepClient.INSTANCE;
    }

    public static int featureHeight() {
        return ModuleButton.HEIGHT();
    }

    public int headerHeightTotal() {
        return HEADER_HEIGHT;
    }

    public int contentHeight() {
        return buttons.size() * (ModuleButton.HEIGHT() + 1);
    }

    public int viewportHeight() {
        return collapsed ? 0 : Math.min(contentHeight(), 220);
    }

    public int getTotalHeight() {
        return HEADER_HEIGHT + (collapsed ? 0 : viewportHeight() + 2);
    }

    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // 标题栏
        fill(g, x, y, x + PANEL_WIDTH, y + HEADER_HEIGHT, 0xE5141420);
        if (RenderUtil.hover(mouseX, mouseY, x, y, PANEL_WIDTH, HEADER_HEIGHT)) {
            fill(g, x, y, x + PANEL_WIDTH, y + 1, 0xFFDD4B39);
        }
        g.drawString(Minecraft.getInstance().font, category.displayNameZh + " " + (collapsed ? "▸" : "▾"),
                x + 5, y + 4, 0xFFFFFFFF);

        if (collapsed) {
            RenderUtil.outline(g, x, y, PANEL_WIDTH, HEADER_HEIGHT, 0xFF34343F);
            return;
        }

        int viewH = viewportHeight();
        int bodyY = y + HEADER_HEIGHT;
        fill(g, x, bodyY, x + PANEL_WIDTH, bodyY + viewH + 2, 0xC80E0E16);
        RenderUtil.outline(g, x, bodyY, PANEL_WIDTH, viewH + 2, 0xFF34343F);

        g.enableScissor(x, bodyY, x + PANEL_WIDTH, bodyY + viewH);

        int idx = 0;
        for (ModuleButton b : buttons) {
            b.x = x;
            b.y = bodyY + 1 + idx * (ModuleButton.HEIGHT() + 1) - contentScroll;
            if (b.y + ModuleButton.HEIGHT() >= bodyY && b.y <= bodyY + viewH) {
                b.render(g, mouseX, mouseY, delta);
            }
            idx++;
        }
        g.disableScissor();

        // 底部按钮条
        int footY = bodyY + viewH + 2;
        fill(g, x, footY, x + PANEL_WIDTH, footY + 10, 0xE51C1C28);
        g.drawString(Minecraft.getInstance().font, "[全关]", x + 4, footY + 1, 0xFF9AA0A8);
        g.drawString(Minecraft.getInstance().font, "[全开]", x + PANEL_WIDTH - 26, footY + 1, 0xFF9AA0A8);
    }

    /** 鼠标交互：标题拖动 / 折叠 / 行点击 / 底部按钮 */
    public boolean onClick(int mouseX, int mouseY, int button) {
        if (collapsed) {
            if (RenderUtil.hover(mouseX, mouseY, x, y, PANEL_WIDTH, HEADER_HEIGHT)) {
                if (button == 0) {
                    dragging = true;
                    dragOffsetX = mouseX - x;
                    dragOffsetY = mouseY - y;
                } else if (button == 1 || button == 2) {
                    collapsed = false;
                    saveState();
                }
                return true;
            }
            return false;
        }

        int footY = y + HEADER_HEIGHT + viewportHeight() + 2;

        if (RenderUtil.hover(mouseX, mouseY, x, y, PANEL_WIDTH, HEADER_HEIGHT)) {
            if (button == 0) {
                dragging = true;
                dragOffsetX = mouseX - x;
                dragOffsetY = mouseY - y;
            } else if (button == 2) {
                collapsed = true;
                saveState();
            }
            return true;
        }

        if (button == 0 && RenderUtil.hover(mouseX, mouseY, x, footY, PANEL_WIDTH, 10)) {
            if (mouseX < x + 34) disableAll();
            else enableAll();
            return true;
        }

        for (ModuleButton b : buttons) {
            if (b.onMouseClick(mouseX, mouseY, button)) return true;
        }
        return false;
    }

    private void disableAll() {
        for (ModuleButton b : buttons) if (b.getModule().isEnabled()) b.getModule().toggle();
    }

    private void enableAll() {
        for (ModuleButton b : buttons) if (!b.getModule().isEnabled()) b.getModule().toggle();
    }

    public void onDrag(int mouseX, int mouseY) {
        if (dragging) {
            x = mouseX - dragOffsetX;
            y = mouseY - dragOffsetY;
            saveState();
        }
    }

    public void onRelease() {
        dragging = false;
    }

    public void onMouseWheel(double deltaY) {
        contentScroll = RenderUtil.clampScroll((int) (contentScroll - deltaY * 14), contentHeight(), viewportHeight());
    }

    private void saveState() {
        GuiState.put(category.name(), x, y, collapsed);
    }

    protected static void fill(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        if (y2 < y1) { int t = y1; y1 = y2; y2 = t; }
        if (x2 < x1) { int t = x1; x1 = x2; x2 = t; }
        g.fill(x1, y1, x2, y2, color);
    }
}
