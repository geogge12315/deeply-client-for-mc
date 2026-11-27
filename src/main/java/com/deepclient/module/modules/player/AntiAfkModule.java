package com.deepclient.module.modules.player;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.ModeSetting;
import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.RandomSource;

/** AntiAfk：定时做小动作（跳跃/转头），防止因挂机被踢出 */
public class AntiAfkModule extends Module {

    public final SliderSetting interval = new SliderSetting("Interval", "间隔", "每多少秒做一次防挂机动作", 30, 5, 300, 1, 0);
    public final ModeSetting action = new ModeSetting("Action", "动作", "防挂机时做的小动作",
            new String[]{"跳跃", "环顾"}, "跳跃");

    private int timer = 0;
    private boolean flip = false;
    private final RandomSource random = RandomSource.create();

    public AntiAfkModule() {
        super("AntiAfk", "防挂机", "定时跳跃或转头防止被踢", Category.PLAYER);
        addSettings(interval, action);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null) return;
        if (mc.screen != null) return; // 界面打开时不动作

        int ticks = Math.max(1, (int) Math.round(interval.get() * 20));
        if (++timer < ticks) return;
        timer = 0;

        if (action.is("跳跃")) {
            if (mc.player.onGround()) {
                mc.player.jumpFromGround();
            }
        } else {
            // 环顾：随机小幅转头
            float yaw = mc.player.getYRot() + (flip ? 55 : -55) + random.nextInt(21) - 10;
            float pitch = random.nextInt(40) - 20;
            mc.player.setYRot(yaw);
            mc.player.setXRot(pitch);
            flip = !flip;
        }
    }
}
