package com.deepclient.module.modules.combat;

import com.deepclient.DeepClient;
import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.ModeSetting;
import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Velocity：取消/减弱受到的击退动量包 */
public class VelocityModule extends Module {

    public final ModeSetting mode = new ModeSetting("Mode", "模式", "取消：完全无视击退 / 部分：按百分比保留",
            new String[]{"取消", "部分"}, "取消");
    public final SliderSetting horizontal = new SliderSetting("Horizontal", "水平", "水平击退保留百分比", 0, 0, 100, 5, 0);
    public final SliderSetting vertical = new SliderSetting("Vertical", "垂直", "垂直击退保留百分比", 0, 0, 100, 5, 0);

    public VelocityModule() {
        super("Velocity", "反退速", "控制受到的击退（客户端侧）", Category.COMBAT);
        addSettings(mode, horizontal, vertical);
    }

    /** 由 ClientboundSetEntityMotionPacketMixin 在包处理前调用 */
    public static void onMotionPacket(ClientboundSetEntityMotionPacket packet, CallbackInfo ci) {
        DeepClient dc = DeepClient.INSTANCE;
        if (dc == null) return;
        Minecraft mc = dc.mc();
        if (mc.player == null) return;

        VelocityModule m = dc.moduleManager.getByClass(VelocityModule.class);
        if (m == null || !m.isEnabled()) return;
        if (packet.getId() != mc.player.getId()) return;

        if (m.mode.is("取消")) {
            ci.cancel();
            return;
        }

        // 部分：取消网络包，改为本地按百分比重放动量
        if (m.mode.is("部分")) {
            double h = m.horizontal.get() / 100.0;
            double v = m.vertical.get() / 100.0;
            Vec3 target = packet.getMovement();
            Vec3 current = mc.player.getDeltaMovement();
            Vec3 mixed = new Vec3(
                    current.x + (target.x - current.x) * h,
                    current.y + (target.y - current.y) * v,
                    current.z + (target.z - current.z) * h);
            mc.player.setDeltaMovement(mixed);
            ci.cancel();
        }
    }
}
