package com.deepclient.module.modules.render;

import com.deepclient.mixin.OptionInstanceAccessor;
import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * Fullbright：全亮度。
 * 夜视模式（默认）：给本地玩家挂 NIGHT_VISION，纯客户端视觉，最稳。
 * Gamma 模式：1.21.2+ 亮度选项被钳制在 0~1（set(16) 会被钳回 1），
 * 因此用 accessor 直接写 OptionInstance 的原始 value 字段绕过钳制。
 */
public class FullbrightModule extends Module {

    public final ModeSetting mode = new ModeSetting("Mode", "模式", "夜视：药水效果 / Gamma：原始亮度值拉满",
            new String[]{"夜视", "Gamma"}, "夜视");

    private double savedGamma = -1;
    private int refreshTimer = 0;

    public FullbrightModule() {
        super("Fullbright", "全亮度", "客户端侧提升画面亮度", Category.RENDER);
        addSettings(mode);
    }

    @Override
    protected void onEnable() {
        Minecraft mc = mc();
        if (mc.player != null && mc.options != null && mode.is("Gamma")) {
            OptionInstanceAccessor acc = (OptionInstanceAccessor) (Object) mc.options.gamma();
            savedGamma = (Double) acc.getValue();
            acc.setValue(16.0);
        }
        refreshTimer = 0;
    }

    @Override
    protected void onDisable() {
        Minecraft mc = mc();
        if (mc.player == null || mc.options == null) return;
        if (savedGamma >= 0) {
            ((OptionInstanceAccessor) (Object) mc.options.gamma()).setValue(savedGamma);
            savedGamma = -1;
        }
        if (mode.is("夜视")) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null) return;

        if (mode.is("Gamma")) {
            // 视频设置或别的逻辑可能把值拉回 0~1，定时重新拉满
            if (++refreshTimer >= 20) {
                refreshTimer = 0;
                ((OptionInstanceAccessor) (Object) mc.options.gamma()).setValue(16.0);
            }
        } else {
            // 每 5 秒补一次夜视效果（600 刻 = 30 秒）
            if (++refreshTimer >= 100) {
                refreshTimer = 0;
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, true, false, false));
            }
        }
    }
}
