package com.deepclient.gui.widgets;

import com.deepclient.module.settings.StringSetting;
import net.minecraft.client.gui.GuiGraphics;

/** 文本输入控件：点击聚焦 + 键入 + 退格 + Enter 确认 */
public class StringSettingWidget extends SettingWidget<StringSetting> {

    private boolean focused;

    public StringSettingWidget(StringSetting setting, int x, int y, int width) {
        super(setting, x, y, width, 14);
    }

    @Override
    protected void renderValueControl(GuiGraphics g) {
        String text = setting.get();
        int maxW = width - 40;
        while (mc().font.width(text) > maxW && text.length() > 1) {
            text = text.substring(1);
        }
        String display = focused ? text + "_" : "\"" + text + "\"";
        int w = mc().font.width(display);
        g.drawString(mc().font, display, x + width - w - 4, y + 3, focused ? 0xFF6DB3F2 : 0xFFB8B8C0);
    }

    @Override
    public boolean onMouseClick(int mouseX, int mouseY, int button) {
        if (button != 0) return false;
        if (hovered) {
            focused = true;
            return true;
        }
        focused = false;
        return false;
    }

    @Override
    public boolean onKeyPressed(int keyCode, int scanCode, int modifiers) {
        if (!focused) return false;
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            focused = false;
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE) {
            String v = setting.get();
            if (!v.isEmpty()) setting.set(v.length() > 0 ? v.substring(0, v.length() - 1) : "");
            return true;
        }
        return focused;
    }

    @Override
    public boolean onCharTyped(char chr, int modifiers) {
        if (!focused) return false;
        if (chr >= 32 && chr != 127) {
            setting.set(setting.get() + chr);
            return true;
        }
        return false;
    }

    public boolean isFocused() {
        return focused;
    }

    public void unfocus() {
        focused = false;
    }
}
