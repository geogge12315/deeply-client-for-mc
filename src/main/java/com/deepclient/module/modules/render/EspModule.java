package com.deepclient.module.modules.render;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.ColorSetting;
import com.deepclient.module.settings.ModeSetting;
import com.deepclient.module.settings.SliderSetting;

/** ESP：给范围内的实体描画方框（隔墙可见），绘制在 WorldRenderHandler */
public class EspModule extends Module {

    public final SliderSetting range = new SliderSetting("Range", "范围", "透视最大距离（格）", 64, 8, 128, 1, 0);
    public final ModeSetting targets = new ModeSetting("Targets", "目标", "给哪些实体画框",
            new String[]{"玩家", "敌对", "全部"}, "全部");
    public final ColorSetting boxColor = new ColorSetting("BoxColor", "方框颜色", "方框描绘颜色", 0xFF00E5CC);

    public EspModule() {
        super("Esp", "实体透视", "给目标实体描画方框轮廓", Category.RENDER);
        addSettings(range, targets, boxColor);
    }
}
