package com.deepclient.module.modules.movement;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.BooleanSetting;
import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** ElytraFly：鞘翅飞行时按视线方向加速（WASD + 空格/Shift） */
public class ElytraFlyModule extends Module {

    public final SliderSetting speed = new SliderSetting("Speed", "水平速度", "沿视线方向的水平加速强度", 1.0, 0.1, 3.0, 0.05, 2);
    public final SliderSetting verticalSpeed = new SliderSetting("VerticalSpeed", "垂直速度", "空格/Shift 抬升与下降强度", 0.8, 0.1, 3.0, 0.05, 2);
    public final BooleanSetting antiStall = new BooleanSetting("AntiStall", "防失速", "速度过低时沿看向自动补速", true);

    public ElytraFlyModule() {
        super("ElytraFly", "鞘翅飞行", "飞行中 WASD 加速 / 空格 Shift 升降", Category.MOVEMENT);
        addSettings(speed, verticalSpeed, antiStall);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null || !mc.player.isFallFlying()) return;

        Vec3 vel = mc.player.getDeltaMovement();
        Vec3 look = Vec3.directionFromRotation(mc.player.getXRot(), mc.player.getYRot());

        if (mc.options.keyUp.isDown()) {
            Vec3 boost = look.scale(speed.get() * 0.25);
            vel = vel.add(boost.x, boost.y, boost.z);
        } else if (mc.options.keyDown.isDown()) {
            Vec3 brake = look.scale(speed.get() * 0.15);
            vel = vel.subtract(brake.x, brake.y, brake.z);
        }

        if (mc.options.keyJump.isDown()) {
            vel = vel.add(0, verticalSpeed.get() * 0.4, 0);
        } else if (mc.options.keyShift.isDown()) {
            vel = vel.add(0, -verticalSpeed.get() * 0.4, 0);
        }

        // 防失速：没有前后输入且水平速度过小时，朝看向方向缓慢补速
        if (antiStall.get() && !mc.options.keyUp.isDown() && !mc.options.keyDown.isDown()) {
            double horizontal = Math.sqrt(vel.x * vel.x + vel.z * vel.z);
            if (horizontal < 0.3) {
                Vec3 flat = Vec3.directionFromRotation(0, mc.player.getYRot()).scale(0.05);
                vel = vel.add(flat.x, 0, flat.z);
            }
        }

        mc.player.setDeltaMovement(vel);
        mc.player.fallDistance = 0;
    }
}
