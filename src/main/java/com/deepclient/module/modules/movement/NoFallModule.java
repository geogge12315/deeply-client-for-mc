package com.deepclient.module.modules.movement;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

/** NoFall：下坠时向服务器发送"落地"位置包来消除摔落伤害 */
public class NoFallModule extends Module {

    public final SliderSetting minHeight = new SliderSetting("MinHeight", "最小高度", "坠落到该高度（格）后开始发包", 0.5, 0.1, 8.0, 0.1, 1);

    public NoFallModule() {
        super("NoFall", "无摔落", "消除摔落伤害", Category.MOVEMENT);
        addSettings(minHeight);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null || mc.player.fallDistance <= 0) return;
        if (mc.player.fallDistance < minHeight.get()) return;

        // 发一个与当前坐标一致、onGround=true 的位置包
        mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(
                mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                true, mc.player.horizontalCollision));
        mc.player.fallDistance = 0;
    }
}
