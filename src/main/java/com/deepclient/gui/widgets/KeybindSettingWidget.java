package com.deepclient.gui.widgets;

import com.deepclient.module.settings.KeybindSetting;
import net.minecraft.client.gui.GuiGraphics;

/** 按键绑定控件：点击后按监听键，Esc 解绑 */
public class KeybindSettingWidget extends SettingWidget<KeybindSetting> {

    private boolean waiting;

    public KeybindSettingWidget(KeybindSetting setting, int x, int y, int width) {
        super(setting, x, y, width, 14);
    }

    @Override
    protected void renderValueControl(GuiGraphics g) {
        String value = waiting ? "按任意键…" : "[ " + setting.getKeyName() + " ]";
        if (waiting) value = "… " + value + " …";
        int w = mc().font.width(value);
        g.drawString(mc().font, value, x + width - w - 4, y + 3, waiting ? 0xFFFFD54F : (hovered ? 0xFFDD4B39 : 0xFFB8B8C0));
    }

    @Override
    public boolean onMouseClick(int mouseX, int mouseY, int button) {
        if (!hovered) {
            if (waiting) cancelWaiting();
            return false;
        }
        if (waiting) {
            // 在"等待"状态下点击鼠标键即绑定鼠标键
            if (button >= 0) {
                setting.setKey(100 + button); // 约定： 100 + 鼠标按钮
                waiting = false;
                return true;
            }
            return true;
        }
        if (button == 0) {
            waiting = true;
            return true;
        }
        if (button == 1) {
            setting.setKey(KeybindSetting.KEY_NONE);
            return true;
        }
        return false;
    }

    @Override
    public boolean onKeyPressed(int keyCode, int scanCode, int modifiers) {
        if (!waiting) return false;
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) cancelWaiting();
        else setting.setKey(keyCode);
        waiting = false;
        return true;
    }

    private void cancelWaiting() {
        waiting = false;
    }
}
