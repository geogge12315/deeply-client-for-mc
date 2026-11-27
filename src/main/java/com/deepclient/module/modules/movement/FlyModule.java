package com.deepclient.module.modules.movement;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Fly：WASD + 空格/Shift 动量飞行（客户端侧） */
public class FlyModule extends Module {

    public final SliderSetting speed = new SliderSetting("Speed", "速度", "水平飞行速度（格/刻）", 0.9, 0.1, 3.0, 0.05, 2);
    public final SliderSetting verticalSpeed = new SliderSetting("VerticalSpeed", "垂直速度", "升降速度（格/刻）", 0.6, 0.1, 3.0, 0.05, 2);

    public FlyModule() {
        super("Fly", "飞行", "WASD + 空格/Shift 自由飞行", Category.MOVEMENT);
        addSettings(speed, verticalSpeed);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null) return;

        Vec3 forward = Vec3.directionFromRotation(0, mc.player.getYRot());
        Vec3 right = Vec3.directionFromRotation(0, mc.player.getYRot() + 90);

        Vec3 move = Vec3.ZERO;
        if (mc.options.keyUp.isDown()) move = move.add(forward);
        if (mc.options.keyDown.isDown()) move = move.subtract(forward);
        if (mc.options.keyLeft.isDown()) move = move.subtract(right);
        if (mc.options.keyRight.isDown()) move = move.add(right);

        if (move.lengthSqr() > 0) move = move.normalize().scale(speed.get());
        else move = Vec3.ZERO;

        double vy = 0;
        if (mc.options.keyJump.isDown()) vy = verticalSpeed.get();
        if (mc.options.keyShift.isDown()) vy = -verticalSpeed.get();

        mc.player.setDeltaMovement(new Vec3(move.x, vy, move.z));
        mc.player.fallDistance = 0;
    }
}
