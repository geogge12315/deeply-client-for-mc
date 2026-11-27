package com.deepclient.module.modules.misc;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.BooleanSetting;
import com.deepclient.module.settings.SliderSetting;
import com.deepclient.waypoints.WaypointStore;

/**
 * Waypoints：路径点管理。
 * 数据保存在 WaypointStore（.dc wp add/del/list 命令管理），世界渲染由 WorldRenderHandler 完成。
 */
public class WaypointsModule extends Module {

    public final BooleanSetting showBoxes = new BooleanSetting("Boxes", "显示盒子", "在路径点位置画一个方框", true);
    public final BooleanSetting showLines = new BooleanSetting("Lines", "连线", "从玩家位置向路径点画一条线", true);
    public final SliderSetting renderRange = new SliderSetting("Range", "渲染距离", "超过此距离（格）的路径点不绘制", 512, 64, 4096, 64, 0);

    public WaypointsModule() {
        super("Waypoints", "路径点", "在保存的坐标处渲染标记", Category.MISC);
        addSettings(showBoxes, showLines, renderRange);
    }

    @Override
    protected void onEnable() {
        // 首次启用时若无数据则保持空列表（数据由命令写入）
        WaypointStore.all(); // 触发懒加载
    }
}
