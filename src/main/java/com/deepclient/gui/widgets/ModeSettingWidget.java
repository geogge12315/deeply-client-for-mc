package com.deepclient.gui.widgets;

import com.deepclient.module.settings.ModeSetting;
import net.minecraft.client.gui.GuiGraphics;

/** 模式切换控件：左键下一个 / 右键上一个 */
public class ModeSettingWidget extends SettingWidget<ModeSetting> {

    public ModeSettingWidget(ModeSetting setting, int x, int y, int width) {
        super(setting, x, y, width, 14);
    }

    @Override
    protected void renderValueControl(GuiGraphics g) {
        String value = "< " + setting.getMode() + " >";
        int w = mc().font.width(value);
        g.drawString(mc().font, value, x + width - w - 4, y + 3, hovered ? 0xFFDD4B39 : 0xFFB8B8C0);
    }

    @Override
    public boolean onMouseClick(int mouseX, int mouseY, int button) {
        if (!hovered) return false;
        if (button == 0) {
            setting.next();
            return true;
        } else if (button == 1) {
            setting.prev();
            return true;
        }
        return false;
    }
}
