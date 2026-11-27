package com.deepclient.gui.widgets;

import com.deepclient.module.Module;
import com.deepclient.module.settings.KeybindSetting;
import com.deepclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;

/** 面板中的模块行：左键=开关，右键=打开详情 */
public class ModuleButton extends Widget {

    private final Module module;
    public final SettingPanel panel;

    /** 详情面板接口：右键点击时由所属面板打开配置 */
    public interface SettingPanel {
        void openConfig(Module module);
    }

    public ModuleButton(Module module, int x, int y, int width, SettingPanel panel) {
        super(x, y, width, 14);
        this.module = module;
        this.panel = panel;
    }

    public Module getModule() {
        return module;
    }

    /** 统一行高 */
    public static int HEIGHT() {
        return 14;
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY, float delta) {
        updateHover(mouseX, mouseY);
        int bg = module.isEnabled() ? 0xFF2D6B39 : (hovered ? 0xFF26262F : 0xFF1C1C25);
        fill(g, x, y, x + width, y + height, bg);
        if (module.isEnabled()) {
            fill(g, x, y, x + 2, y + height, 0xFF4CAF50);
        }
        boolean bound = module.keybind.getKey() != KeybindSetting.KEY_NONE;
        String nameLimit = RenderUtil.shortText(module.getDisplayName(), bound ? 12 : 15);
        g.drawString(mc().font, nameLimit, x + 5, y + 3, 0xFFE4E4EC);
        if (bound) {
            String kb = "[" + module.keybind.getKeyName() + "]";
            int w = mc().font.width(kb);
            g.drawString(mc().font, kb, x + width - w - 3, y + 3, 0xFF8B8B96);
        }
    }

    @Override
    public boolean onMouseClick(int mouseX, int mouseY, int button) {
        if (!hovered) return false;
        if (button == 0) {
            module.toggle();
            return true;
        }
        if (button == 1) {
            panel.openConfig(module);
            return true;
        }
        return false;
    }

    protected static void fill(net.minecraft.client.gui.GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        if (y2 < y1) { int t = y1; y1 = y2; y2 = t; }
        if (x2 < x1) { int t = x1; x1 = x2; x2 = t; }
        g.fill(x1, y1, x2, y2, color);
    }

    protected net.minecraft.client.Minecraft mc() {
        return net.minecraft.client.Minecraft.getInstance();
    }
}
