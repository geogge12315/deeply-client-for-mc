package com.deepclient.module.modules.player;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;

/** AutoRespawn：死亡后自动点击重生 */
public class AutoRespawnModule extends Module {

    public final SliderSetting delay = new SliderSetting("Delay", "延迟", "死亡后多少秒自动重生（0 = 立即）", 1, 0, 5, 0.5, 1);

    private int timer = 0;

    public AutoRespawnModule() {
        super("AutoRespawn", "自动重生", "死亡后自动返回重生点", Category.PLAYER);
        addSettings(delay);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null) {
            timer = 0;
            return;
        }
        if (!(mc.screen instanceof DeathScreen)) {
            timer = 0;
            return;
        }

        int ticks = (int) Math.round(delay.get() * 20);
        if (ticks == 0 || ++timer >= ticks) {
            timer = 0;
            mc.player.respawn();
            mc.setScreen(null);
        }
    }
}
