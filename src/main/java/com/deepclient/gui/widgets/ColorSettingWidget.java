package com.deepclient.gui.widgets;

import com.deepclient.module.settings.ColorSetting;
import net.minecraft.client.gui.GuiGraphics;

/** 颜色控件：点击条进行循环，右键 switched 彩虹 */
public class ColorSettingWidget extends SettingWidget<ColorSetting> {

    public ColorSettingWidget(ColorSetting setting, int x, int y, int width) {
        super(setting, x, y, width, 14);
    }

    @Override
    protected void renderValueControl(GuiGraphics g) {
        int sw = 10;
        int sx = x + width - sw - 4;
        fill(g, sx, y + 2, sx + sw, y + height - 2, setting.isRainbow() ? setting.getRainbow(0) : setting.getStatic());
        if (setting.isRainbow()) {
            g.drawString(mc().font, "彩", sx + 2, y + 3, 0xFF101010);
        }
    }

    @Override
    public boolean onMouseClick(int mouseX, int mouseY, int button) {
        if (!hovered) return false;
        if (button == 0) {
            setting.cyclePreset();
            return true;
        }
        if (button == 1) {
            setting.setRainbow(!setting.isRainbow());
            return true;
        }
        return false;
    }
}
