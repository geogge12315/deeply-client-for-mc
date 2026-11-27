package com.deepclient.module.modules.misc;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.BooleanSetting;
import com.deepclient.module.settings.ModeSetting;
import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

/** AutoClicker：按设定频率自动点击/攻击准星目标 */
public class AutoClickerModule extends Module {

    public final SliderSetting cps = new SliderSetting("CPS", "每秒点数", "每秒自动点击次数", 8, 1, 20, 1, 0);
    public final ModeSetting trigger = new ModeSetting("Trigger", "触发", "按住鼠标时连点 / 开启即自动连点",
            new String[]{"按住鼠标", "自动"}, "按住鼠标");
    public final BooleanSetting entitiesOnly = new BooleanSetting("EntitiesOnly", "仅攻击实体", "准星没有实体时不点击", true);
    public final BooleanSetting swingAlways = new BooleanSetting("SwingAlways", "始终摆臂", "没有目标时也挥动手臂", false);

    private int cooldown = 0;

    public AutoClickerModule() {
        super("AutoClicker", "自动连点", "按住设定频率自动点击", Category.MISC);
        addSettings(cps, trigger, entitiesOnly, swingAlways);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null || mc.gameMode == null) return;
        if (mc.screen != null) {
            cooldown = 0;
            return;
        }

        boolean holding = mc.mouseHandler.isLeftPressed();
        if (trigger.is("按住鼠标") && !holding) {
            cooldown = 0;
            return;
        }
        if (trigger.is("自动") && holding) {
            // 玩家自己按住时交给原版逻辑，避免双重点击
            cooldown = 1;
            return;
        }

        if (--cooldown > 0) return;
        cooldown = Math.max(1, (int) Math.round(20.0 / Math.max(1, cps.get())));

        if (mc.crosshairPickEntity != null) {
            mc.gameMode.attack(mc.player, mc.crosshairPickEntity);
            mc.player.swing(InteractionHand.MAIN_HAND);
        } else if (!entitiesOnly.get() && swingAlways.get()) {
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
    }
}
