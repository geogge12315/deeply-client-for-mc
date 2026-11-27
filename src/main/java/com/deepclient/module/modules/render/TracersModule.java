package com.deepclient.module.modules.render;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.ColorSetting;
import com.deepclient.module.settings.ModeSetting;
import com.deepclient.module.settings.SliderSetting;

/** Tracers：从画面中心向范围内的实体画连线（绘制在 WorldRenderHandler） */
public class TracersModule extends Module {

    public final SliderSetting range = new SliderSetting("Range", "范围", "连线最大距离（格）", 64, 8, 128, 1, 0);
    public final ModeSetting targets = new ModeSetting("Targets", "目标", "给哪些实体画线",
            new String[]{"玩家", "敌对", "全部"}, "全部");
    public final ColorSetting color = new ColorSetting("Color", "颜色", "连线的颜色", 0xFFDD4B39);

    public TracersModule() {
        super("Tracers", "实体连线", "从准星中心向目标画线", Category.RENDER);
        addSettings(range, targets, color);
    }
}
