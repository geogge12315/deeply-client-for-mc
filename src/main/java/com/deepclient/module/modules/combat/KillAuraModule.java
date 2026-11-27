package com.deepclient.module.modules.combat;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.BooleanSetting;
import com.deepclient.module.settings.ModeSetting;
import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** KillAura：攻击范围内的合格目标 */
public class KillAuraModule extends Module {

    public final SliderSetting range = new SliderSetting("Range", "范围", "攻击范围（格）", 4.5, 1.0, 6.0, 0.1, 1);
    public final ModeSetting targets = new ModeSetting("Targets", "目标", "攻击哪些目标",
            new String[]{"玩家", "敌对", "全部"}, "全部");
    public final BooleanSetting respectCooldown = new BooleanSetting("RespectCooldown", "遵守冷却", "遵守攻击冷却（1.9+ 攻速）", true);

    public KillAuraModule() {
        super("KillAura", "杀戮光环", "自动攻击范围内的目标", Category.COMBAT);
        addSettings(range, targets, respectCooldown);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        if (respectCooldown.get() && mc.player.getAttackStrengthScale(0.5F) < 0.9F) return;

        double r = range.get();
        AABB box = new AABB(mc.player.getX() - r, mc.player.getY() - r, mc.player.getZ() - r,
                mc.player.getX() + r, mc.player.getY() + r, mc.player.getZ() + r);
        List<LivingEntity> list = mc.level.getEntitiesOfClass(LivingEntity.class, box, this::isValidTarget);
        if (list.isEmpty()) return;

        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity e : list) {
            double d = mc.player.getEyePosition().distanceToSqr(e.getEyePosition());
            if (d < bestDist) {
                bestDist = d;
                best = e;
            }
        }
        if (best == null) return;

        mc.gameMode.attack(mc.player, best);
        mc.player.swing(InteractionHand.MAIN_HAND);
        mc.player.resetAttackStrengthTicker();
    }

    private boolean isValidTarget(LivingEntity e) {
        if (e == mc().player) return false;
        if (!e.isAlive()) return false;
        return switch (targets.getMode()) {
            case "玩家" -> e instanceof Player;
            case "敌对" -> e instanceof Monster;
            default -> true;
        };
    }
}
