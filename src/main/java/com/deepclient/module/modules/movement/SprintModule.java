package com.deepclient.module.modules.movement;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.BooleanSetting;
import net.minecraft.client.Minecraft;

/** Sprint：持续疾跑 */
public class SprintModule extends Module {

    public final BooleanSetting inWater = new BooleanSetting("SprintInWater", "水中疾跑", "在水中也保持疾跑", false);

    public SprintModule() {
        super("Sprint", "自动疾跑", "移动时自动疾跑", Category.MOVEMENT);
        addSettings(inWater);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null) return;
        if (!mc.options.keyUp.isDown()) return;
        if (!inWater.get() && mc.player.isInWater()) return;
        mc.player.setSprinting(true);
    }
}
