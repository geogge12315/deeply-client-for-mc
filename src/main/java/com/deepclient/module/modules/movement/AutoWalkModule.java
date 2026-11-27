package com.deepclient.module.modules.movement;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.ModeSetting;
import net.minecraft.client.Minecraft;

/** AutoWalk：持续按住移动键自动行走 */
public class AutoWalkModule extends Module {

    public final ModeSetting direction = new ModeSetting("Direction", "方向", "持续按住的方向键",
            new String[]{"前进", "后退", "左", "右"}, "前进");

    public AutoWalkModule() {
        super("AutoWalk", "自动行走", "持续向一个方向行走", Category.MOVEMENT);
        addSettings(direction);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null) return;
        if (mc.screen != null) return; // 有界面时不强行走路

        switch (direction.getMode()) {
            case "前进" -> mc.options.keyUp.setDown(true);
            case "后退" -> mc.options.keyDown.setDown(true);
            case "左" -> mc.options.keyLeft.setDown(true);
            case "右" -> mc.options.keyRight.setDown(true);
        }
    }

    @Override
    protected void onDisable() {
        // 恢复四个方向键，避免卡键
        Minecraft mc = mc();
        if (mc.player == null) return;
        mc.options.keyUp.setDown(false);
        mc.options.keyDown.setDown(false);
        mc.options.keyLeft.setDown(false);
        mc.options.keyRight.setDown(false);
    }
}
