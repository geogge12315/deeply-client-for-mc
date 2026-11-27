package com.deepclient.module.modules.combat;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.BooleanSetting;
import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

/** TriggerBot：准星对着实体且冷却就绪时自动攻击 */
public class TriggerBotModule extends Module {

    public final SliderSetting range = new SliderSetting("Range", "范围", "最大触发距离（格）", 4.5, 1.0, 6.0, 0.1, 1);
    public final BooleanSetting respectCooldown = new BooleanSetting("RespectCooldown", "遵守冷却", "遵守攻击冷却", true);

    public TriggerBotModule() {
        super("TriggerBot", "自动扳机", "准星命中目标时自动点击攻击", Category.COMBAT);
        addSettings(range, respectCooldown);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null || mc.gameMode == null) return;

        if (!(mc.crosshairPickEntity instanceof LivingEntity target)) return;
        if (target == mc.player || !target.isAlive()) return;
        if (mc.player.getEyePosition().distanceTo(target.getEyePosition()) > range.get()) return;
        if (respectCooldown.get() && mc.player.getAttackStrengthScale(0.5F) < 0.9F) return;

        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND);
        mc.player.resetAttackStrengthTicker();
    }
}
