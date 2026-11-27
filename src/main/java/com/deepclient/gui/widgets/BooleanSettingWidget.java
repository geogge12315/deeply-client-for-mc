package com.deepclient.gui.widgets;

import com.deepclient.module.settings.BooleanSetting;
import net.minecraft.client.gui.GuiGraphics;

/** 布尔开关控件 */
public class BooleanSettingWidget extends SettingWidget<BooleanSetting> {

    public BooleanSettingWidget(BooleanSetting setting, int x, int y, int width) {
        super(setting, x, y, width, 14);
    }

    @Override
    protected void renderValueControl(GuiGraphics g) {
        int boxSize = 8;
        int bx = x + width - boxSize - 4;
        int by = y + (height - boxSize) / 2;
        fill(g, bx, by, bx + boxSize, by + boxSize, 0xFF30303C);
        if (setting.get()) {
            fill(g, bx + 2, by + 2, bx + boxSize - 2, by + boxSize - 2, 0xFFDD4B39);
        }
    }

    @Override
    public boolean onMouseClick(int mouseX, int mouseY, int button) {
        if (button == 0 && hovered) {
            setting.toggle();
            return true;
        }
        return false;
    }
}
