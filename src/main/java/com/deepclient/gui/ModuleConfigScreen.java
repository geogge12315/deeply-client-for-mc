package com.deepclient.gui;

import com.deepclient.DeepClient;
import com.deepclient.module.Module;
import com.deepclient.module.settings.BooleanSetting;
import com.deepclient.module.settings.ColorSetting;
import com.deepclient.module.settings.KeybindSetting;
import com.deepclient.module.settings.ModeSetting;
import com.deepclient.module.settings.Setting;
import com.deepclient.module.settings.SliderSetting;
import com.deepclient.module.settings.StringSetting;
import com.deepclient.gui.widgets.BooleanSettingWidget;import com.deepclient.gui.widgets.ColorSettingWidget;
import com.deepclient.gui.widgets.KeybindSettingWidget;
import com.deepclient.gui.widgets.ModeSettingWidget;
import com.deepclient.gui.widgets.SliderSettingWidget;
import com.deepclient.gui.widgets.StringSettingWidget;
import com.deepclient.gui.widgets.Widget;
import com.deepclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** 模块详情/设置界面（右键模块打开） */
public class ModuleConfigScreen extends Screen {

    private static final int PANEL_W = 160;
    /** 每行统一高度（滑条 18px） */
    private static final int ROW_H = 18;

    private final Module module;
    private final Screen parent;
    private final List<Widget> widgets = new ArrayList<>();
    private int scroll;
    private Widget focusedWidget;
    private int panelX, panelY;

    private int hoveredTooltipY = -1;
    private String tooltipText;

    public ModuleConfigScreen(Module module, Screen parent) {
        super(Component.literal(""));
        this.module = module;
        this.parent = parent;
    }

    @Override
    protected void init() {
        assert minecraft != null;
        panelX = width / 2 - PANEL_W / 2;
        panelY = Math.max(20, height / 2 - 70);
        widgets.clear();
        for (Setting s : module.getSettings()) {
            Widget w = makeWidget(s, panelX, 0);
            if (w == null) continue;
            widgets.add(w);
        }
        scroll = 0;
    }

    private Widget makeWidget(Setting setting, int x, int y) {
        if (setting instanceof BooleanSetting b) return new BooleanSettingWidget(b, x, y, PANEL_W - 8);
        if (setting instanceof SliderSetting sl) return new SliderSettingWidget(sl, x, y, PANEL_W - 8);
        if (setting instanceof ModeSetting mo) return new ModeSettingWidget(mo, x, y, PANEL_W - 8);
        if (setting instanceof ColorSetting c) return new ColorSettingWidget(c, x, y, PANEL_W - 8);
        if (setting instanceof KeybindSetting k) return new KeybindSettingWidget(k, x, y, PANEL_W - 8);
        if (setting instanceof StringSetting st) return new StringSettingWidget(st, x, y, PANEL_W - 8);
        return null;
    }

    private int contentHeight() {
        return widgets.size() * ROW_H;
    }

    private int viewportHeight() {
        return Math.min(contentHeight(), height - panelY - 70);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderPanels(g, mouseX, mouseY, delta);
        tooltipText = null;
        hoveredTooltipY = -1;

        // 标题区
        RenderUtil.fill(g, panelX, panelY, panelX + PANEL_W, panelY + 30, 0xF0161622);
        RenderUtil.fill(g, panelX, panelY, panelX + PANEL_W, panelY + 1, 0xFFDD4B39);
        g.drawString(minecraft.font, RenderUtil.shortText(module.getDisplayName(), 20), panelX + 6, panelY + 5, 0xFFFFFFFF);
        g.drawString(minecraft.font, RenderUtil.shortText(module.getDescription(), 28), panelX + 6, panelY + 17, 0xFF9A9AA6);
        RenderUtil.outline(g, panelX, panelY, PANEL_W, 30, 0xFF45454F);

        // 设置区
        int bodyY = panelY + 34;
        int viewH = viewportHeight();
        RenderUtil.fill(g, panelX, bodyY, panelX + PANEL_W, bodyY + viewH + 2, 0xF00E0E16);
        g.enableScissor(panelX, bodyY, panelX + PANEL_W, bodyY + viewH);

        int idx = 0;
        for (Widget w : widgets) {
            w.x = panelX + 4;
            w.y = bodyY + 1 + idx * ROW_H - scroll;
            if (w.y + w.height >= bodyY && w.y <= bodyY + viewH && w.visible) {
                w.render(g, mouseX, mouseY, delta);
                if (RenderUtil.hover(mouseX, mouseY, w.x, w.y, w.width, w.height)) {
                    hoveredTooltipY = w.y;
                    tooltipText = w.tooltip();
                }
            }
            idx++;
        }
        g.disableScissor();

        // 底部条：重置 & 返回提示
        int footY = panelY + 34 + viewH + 2;
        RenderUtil.fill(g, panelX, footY, panelX + PANEL_W, footY + 12, 0xF01C1C28);
        g.drawString(minecraft.font, "[重置设置]", panelX + 4, footY + 2, 0xFF9AA0A8);
        g.drawString(minecraft.font, "ESC 返回", panelX + PANEL_W - 46, footY + 2, 0xFF6E6E78);

        // 手绘 tooltip（避免 renderTooltip 签名差异）
        if (tooltipText != null && !tooltipText.isEmpty()) {
            int w = minecraft.font.width(tooltipText) + 8;
            int tx = mouseX + 8;
            int ty = hoveredTooltipY + 4;
            RenderUtil.fill(g, tx, ty, tx + w, ty + 12, 0xF01E1E28);
            g.drawString(minecraft.font, tooltipText, tx + 4, ty + 2, 0xFFD4D4DC);
        }

        if (viewH < contentHeight()) {
            // 滚动条
            int barH = Math.max(10, (viewH * viewH) / contentHeight());
            int barY = bodyY + (int) ((viewH - barH) * (scroll / (double) Math.max(1, contentHeight() - viewH)));
            RenderUtil.fill(g, panelX + PANEL_W - 3, barY, panelX + PANEL_W - 1, barY + barH, 0xFFDD4B39);
        }
    }

    private void renderPanels(GuiGraphics g, int mouseX, int mouseY, float delta) {
        RenderUtil.fill(g, 0, 0, width, height, 0x66101014);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (minecraft == null) return super.mouseClicked(event, doubleClick);
        int mx = (int) event.x(), my = (int) event.y(), button = event.buttonInfo().button();

        // 点击设置区外 → 失焦 & 不向下传
        Widget hit = null;
        for (Widget w : widgets) {
            if (RenderUtil.hover(mx, my, w.x, w.y, w.width, w.height)) { hit = w; break; }
        }
        if (hit == null) {
            if (focusedWidget instanceof StringSettingWidget s) s.unfocus();
            focusedWidget = null;

            int footY = panelY + 34 + viewportHeight() + 2;
            if (button == 0 && RenderUtil.hover(mx, my, panelX + 4, footY, 48, 12)) {
                module.resetSettings();
                return true;
            }
            return true; // 吃掉背景点击，避免误触
        }

        boolean consumed = hit.onMouseClick(mx, my, button);
        if (focusedWidget != null && focusedWidget != hit && focusedWidget instanceof StringSettingWidget s) {
            s.unfocus();
        }
        focusedWidget = hit;
        if (consumed) return true;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        int mx = (int) event.x(), my = (int) event.y(), button = event.buttonInfo().button();
        for (Widget w : widgets) w.onMouseDrag(mx, my, button, dragX, dragY);
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        int mx = (int) event.x(), my = (int) event.y(), button = event.buttonInfo().button();
        for (Widget w : widgets) w.onMouseRelease(mx, my, button);
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = RenderUtil.clampScroll((int) (scroll - scrollY * ROW_H), contentHeight(), viewportHeight());
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        // 先让聚焦的控件处理（快捷键绑定的 Esc=解绑，输入框的 Esc=取消聚焦），未被消费才关闭窗口
        if (focusedWidget != null && focusedWidget.onKeyPressed(key, event.scancode(), event.modifiers())) return true;
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (focusedWidget != null && focusedWidget.onCharTyped((char) event.codepoint(), event.modifiers())) return true;
        return super.charTyped(event);
    }

    @Override
    public void onClose() {
        DeepClient.INSTANCE.configManager.save();
        if (minecraft != null && parent != null) minecraft.setScreen(parent);
        else super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
