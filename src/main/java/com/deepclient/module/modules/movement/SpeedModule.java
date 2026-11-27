package com.deepclient.module.modules.movement;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.BooleanSetting;
import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Speed：调整地面移动速度倍率 */
public class SpeedModule extends Module {

    public final SliderSetting multiplier = new SliderSetting("Multiplier", "倍率", "速度倍率", 1.3, 1.0, 3.0, 0.05, 2);
    public final BooleanSetting onGroundOnly = new BooleanSetting("GroundOnly", "仅地面", "仅在地面生效", true);

    public SpeedModule() {
        super("Speed", "速度", "提高移动速度（客户端动量调整）", Category.MOVEMENT);
        addSettings(multiplier, onGroundOnly);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null) return;
        if (onGroundOnly.get() && !mc.player.onGround()) return;
        if (mc.player.isFallFlying() || mc.player.isInWater()) return;

        if (!mc.options.keyUp.isDown()) return;

        double mul = multiplier.get();
        if (mul <= 1.0) return;

        float yaw = mc.player.getYRot();
        double fx = -Math.sin(Math.toRadians(yaw));
        double fz = Math.cos(Math.toRadians(yaw));
        double speed = 0.28 * (mul - 1.0);

        mc.player.setDeltaMovement(mc.player.getDeltaMovement().add(new Vec3(fx * speed, 0, fz * speed)));
    }
}
