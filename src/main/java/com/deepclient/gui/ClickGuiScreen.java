package com.deepclient.gui;

import com.deepclient.DeepClient;
import com.deepclient.gui.widgets.ModuleButton;
import com.deepclient.gui.widgets.Widget;
import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** 主配置界面 (RShift 打开) */
public class ClickGuiScreen extends Screen implements ModuleButton.SettingPanel {

    private final List<Panel> panels = new ArrayList<>();
    private SearchBox search;

    /** 右下角 HUD 编辑按钮（渲染时更新位置） */
    private int hudBtnX, hudBtnY, hudBtnW, hudBtnH;

    /** 简易搜索框 */
    private class SearchBox extends Widget {
        private final StringBuilder query = new StringBuilder();
        private boolean focused;

        public SearchBox() {
            super(0, 0, 150, 14);
        }

        public void position(int screenW) {
            x = screenW / 2 - width / 2;
            y = 4;
        }

        public String query() {
            return query.toString().toLowerCase();
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            String shown = query.isEmpty() && !focused ? "搜索模块… (Enter)" : query + "_";
            RenderUtil.fill(g, x, y, x + width, y + height, focused ? 0xE5242430 : 0xE5161620);
            RenderUtil.outline(g, x, y, width, height, focused ? 0xFFDD4B39 : 0xFF3C3C46);
            g.drawString(minecraft.font, shown, x + 4, y + 3, query.isEmpty() && !focused ? 0xFF6A6A74 : 0xFFEDEDEE);
        }

        @Override
        public boolean onMouseClick(int mouseX, int mouseY, int button) {
            focused = RenderUtil.hover(mouseX, mouseY, x, y, width, height);
            return focused;
        }

        @Override
        public boolean onKeyPressed(int keyCode, int scanCode, int modifiers) {
            if (!focused) return false;
            if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER) {
                focused = false;
                return true;
            }
            if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
                query.deleteCharAt(query.length() - 1);
                return true;
            }
            return false;
        }

        @Override
        public boolean onCharTyped(char chr, int modifiers) {
            if (!focused) return false;
            if (chr >= 32 && chr != 127) {
                query.append(chr);
                return true;
            }
            return false;
        }
    }

    public ClickGuiScreen() {
        super(Component.literal(""));
    }

    @Override
    protected void init() {
        assert minecraft != null;
        panels.clear();
        int cascade = 8;
        for (Category category : Category.values()) {
            int px = GuiState.has(category.name()) ? GuiState.get(category.name()).x : cascade;
            int py = GuiState.has(category.name()) ? GuiState.get(category.name()).y : 20;
            panels.add(new Panel(category, px, py, this));
            cascade += Panel.PANEL_WIDTH + 6;
        }
        search = new SearchBox();
        search.position(width);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        RenderUtil.fill(g, 0, 0, width, height, 0x66101014);
        search.position(width);
        search.render(g, mouseX, mouseY, delta);

        boolean anyHoveredTitle = false;
        for (Panel p : panels) {
            if (matchesSearch(p)) p.render(g, mouseX, mouseY, delta);
        }

        // 底部提示条
        String hint = "左键 开/关 · 右键 设置 · 中键 折叠 · 拖动标题栏移动 · 右下角调 HUD · ESC 关闭";
        RenderUtil.fillCenter(g, width / 2 - minecraft.font.width(hint) / 2 - 4, height - 14, minecraft.font.width(hint) + 8, 12, 0x940C0C14);
        g.drawString(minecraft.font, hint, width / 2 - minecraft.font.width(hint) / 2, height - 12, 0xFF8B8B96);

        // HUD 编辑按钮
        String hudText = "[ HUD 编辑 ]";
        hudBtnW = minecraft.font.width(hudText) + 10;
        hudBtnX = width - hudBtnW - 6;
        hudBtnY = height - 16;
        hudBtnH = 14;
        boolean hov = RenderUtil.hover(mouseX, mouseY, hudBtnX, hudBtnY, hudBtnW, hudBtnH);
        RenderUtil.fill(g, hudBtnX, hudBtnY, hudBtnX + hudBtnW, hudBtnY + hudBtnH, 0x940C0C14);
        RenderUtil.outline(g, hudBtnX, hudBtnY, hudBtnW, hudBtnH, hov ? 0xFFDD4B39 : 0xFF3C3C46);
        g.drawString(minecraft.font, hudText, hudBtnX + 5, hudBtnY + 3, hov ? 0xFFDD4B39 : 0xFF6DB3F2);
    }

    private boolean matchesSearch(Panel panel) {
        String q = search.query();
        if (q.isEmpty()) return true;
        // 中英文名 / 中文分类名都可搜索
        if (panel.category.displayNameZh.toLowerCase().contains(q)) return true;
        if (panel.category.displayName.toLowerCase().contains(q)) return true;
        for (Module m : DeepClient.INSTANCE.moduleManager.getByCategory(panel.category)) {
            if (m.getName().toLowerCase().contains(q)) return true;
            if (m.getDisplayName() != null && m.getDisplayName().toLowerCase().contains(q)) return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int mx = (int) event.x(), my = (int) event.y(), button = event.buttonInfo().button();
        // HUD 编辑按钮
        if (hudBtnW > 0 && RenderUtil.hover(mx, my, hudBtnX, hudBtnY, hudBtnW, hudBtnH)) {
            saveAll();
            if (minecraft != null) minecraft.setScreen(new HudEditorScreen());
            return true;
        }
        if (search.onMouseClick(mx, my, button)) return true;
        for (int i = panels.size() - 1; i >= 0; i--) {
            if (panels.get(i).onClick(mx, my, button)) return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        int mx = (int) event.x(), my = (int) event.y(), button = event.buttonInfo().button();
        for (Panel p : panels) if (matchesSearch(p)) p.onDrag(mx, my);
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        for (Panel p : panels) p.onRelease();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for (Panel p : panels) {
            if (matchesSearch(p) && RenderUtil.hover(mouseX, mouseY, p.x, p.y, Panel.PANEL_WIDTH, p.getTotalHeight())) {
                p.onMouseWheel(scrollY);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        if (search.onKeyPressed(event.key(), event.scancode(), event.modifiers())) return true;
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (search.onCharTyped((char) event.codepoint(), event.modifiers())) return true;
        return super.charTyped(event);
    }

    @Override
    public void onClose() {
        saveAll();
        super.onClose();
    }

    private void saveAll() {
        DeepClient.INSTANCE.configManager.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---------- ModuleButton.SettingPanel ----------

    @Override
    public void openConfig(Module module) {
        if (minecraft != null) {
            minecraft.setScreen(new ModuleConfigScreen(module, this));
        }
    }
}
