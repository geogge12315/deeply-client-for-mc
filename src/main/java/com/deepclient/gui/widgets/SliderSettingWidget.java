package com.deepclient.gui.widgets;

import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.gui.GuiGraphics;

/** 滑条控件：单击拖动调整 */
public class SliderSettingWidget extends SettingWidget<SliderSetting> {

    private boolean dragging;

    public SliderSettingWidget(SliderSetting setting, int x, int y, int width) {
        super(setting, x, y, width, 18);
    }

    @Override
    protected void renderValueControl(GuiGraphics g) {
        int barX = x + 4;
        int barY = y + height - 6;
        int barW = width - 8 - 30;
        if (barW < 20) return;

        double p = (setting.get() - setting.getMin()) / (setting.getMax() - setting.getMin());
        p = Math.max(0.0, Math.min(1.0, p));
        int fillW = (int) (barW * p);

        fill(g, barX, barY, barX + barW, barY + 3, 0xFF30303C);
        fill(g, barX, barY, barX + fillW, barY + 3, 0xFFDD4B39);

        String shown;
        if (setting.getDecimals() <= 0) shown = String.valueOf((int) Math.round(setting.get()));
        else shown = String.format("%." + setting.getDecimals() + "f", setting.get());
        g.drawString(mc().font, shown, barX + barW + 4, y + 1, hovered ? 0xFFFFFFFF : 0xFFC0C0C0);
    }

    @Override
    public boolean onMouseClick(int mouseX, int mouseY, int button) {
        if (button == 0 && hovered) {
            dragging = true;
            apply(mouseX);
            return true;
        }
        return false;
    }

    @Override
    public void onMouseDrag(int mouseX, int mouseY, int button, double dragX, double dragY) {
        if (dragging) apply(mouseX);
    }

    @Override
    public void onMouseRelease(int mouseX, int mouseY, int button) {
        dragging = false;
    }

    private void apply(int mouseX) {
        int barX = x + 4;
        int barW = width - 8 - 30;
        if (barW <= 0) return;
        double p = (mouseX - barX) / (double) barW;
        p = Math.max(0.0, Math.min(1.0, p));
        setting.set(setting.getMin() + p * (setting.getMax() - setting.getMin()));
    }
}
