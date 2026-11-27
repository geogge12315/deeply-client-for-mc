package com.deepclient.module.modules.combat;

import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.BooleanSetting;
import com.deepclient.module.settings.ModeSetting;
import com.deepclient.module.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * CrystalAura：水晶光环。
 * 自动在目标附近的黑曜石/基岩支点上放置末影水晶，然后立刻引爆（攻击水晶实体）。
 * 简化实现：不做旋转模拟；放置与引爆分别有间隔设置；自伤保护按距离判定。
 */
public class CrystalAuraModule extends Module {

    public final ModeSetting targets = new ModeSetting("Targets", "目标", "攻击哪些目标",
            new String[]{"玩家", "敌对", "全部"}, "玩家");
    public final SliderSetting reach = new SliderSetting("Reach", "操作距离", "放置/引爆的最远交互距离（格）", 4.5, 3.0, 6.0, 0.1, 1);
    public final SliderSetting damageRadius = new SliderSetting("DamageRadius", "伤害半径", "目标离水晶多远内才会出手（格）", 9.0, 6.0, 12.0, 0.5, 1);
    public final SliderSetting minSelfDist = new SliderSetting("MinSelfDist", "自伤保护", "水晶离自己太近就不引爆/不放置（格）", 3.0, 1.0, 5.0, 0.5, 1);
    public final SliderSetting placeDelay = new SliderSetting("PlaceDelay", "放置间隔", "两次放置之间的间隔（刻）", 5, 1, 20, 1, 0);
    public final SliderSetting breakDelay = new SliderSetting("BreakDelay", "引爆间隔", "两次引爆之间的间隔（刻）", 5, 1, 20, 1, 0);
    public final BooleanSetting autoSwitch = new BooleanSetting("AutoSwitch", "自动切换", "没拿水晶时自动切到快捷栏里的末影水晶", true);

    private int placeTimer = 0;
    private int breakTimer = 0;

    public CrystalAuraModule() {
        super("CrystalAura", "水晶光环", "自动放置并引爆末影水晶攻击目标", Category.COMBAT);
        addSettings(targets, reach, damageRadius, minSelfDist, placeDelay, breakDelay, autoSwitch);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        if (mc.player.isDeadOrDying()) return;

        if (placeTimer > 0) placeTimer--;
        if (breakTimer > 0) breakTimer--;

        Entity target = findTarget(mc);
        if (target == null) return;

        // 1) 引爆现有水晶优先
        if (breakTimer <= 0) {
            EndCrystal crystal = findCrystal(mc);
            if (crystal != null) {
                mc.gameMode.attack(mc.player, crystal);
                mc.player.swing(InteractionHand.MAIN_HAND);
                breakTimer = (int) breakDelay.get();
                placeTimer = Math.max(placeTimer, 2);
                return;
            }
        }

        // 2) 放置新水晶
        if (placeTimer > 0) return;
        if (!ensureCrystalInHand(mc)) return;
        BlockPos support = findSupport(mc, target);
        if (support == null) return;

        BlockHitResult hit = new BlockHitResult(
                new Vec3(support.getX() + 0.5, support.getY() + 1.0, support.getZ() + 0.5),
                Direction.UP, support, false);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        mc.player.swing(InteractionHand.MAIN_HAND);
        placeTimer = (int) placeDelay.get();
    }

    // ---------------- 目标 ----------------

    private Entity findTarget(Minecraft mc) {
        double maxSq = damageRadius.get() * damageRadius.get();
        Entity best = null;
        double bestSq = Double.MAX_VALUE;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!isTarget(e, mc)) continue;
            double d = mc.player.getEyePosition().distanceToSqr(e.getEyePosition());
            if (d <= maxSq && d < bestSq) {
                bestSq = d;
                best = e;
            }
        }
        return best;
    }

    private boolean isTarget(Entity e, Minecraft mc) {
        if (e == mc.player || !e.isAlive()) return false;
        return switch (targets.getMode()) {
            case "玩家" -> e instanceof Player;
            case "敌对" -> e instanceof Monster;
            default -> true;
        };
    }

    // ---------------- 引爆 ----------------

    private EndCrystal findCrystal(Minecraft mc) {
        double reachSq = (reach.get() + 1.0) * (reach.get() + 1.0);
        double minSelfSq = minSelfDist.get() * minSelfDist.get();
        EndCrystal best = null;
        double bestSq = Double.MAX_VALUE;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof EndCrystal c)) continue;
            double d = mc.player.getEyePosition().distanceToSqr(e.getEyePosition());
            if (d > reachSq) continue;
            // 自伤保护：离自己太近的水晶不炸
            if (mc.player.position().distanceToSqr(e.position()) < minSelfSq) continue;
            if (d < bestSq) {
                bestSq = d;
                best = c;
            }
        }
        return best;
    }

    // ---------------- 放置 ----------------

    private boolean ensureCrystalInHand(Minecraft mc) {
        if (mc.player.getMainHandItem().is(Items.END_CRYSTAL)) return true;
        if (!autoSwitch.get()) return false;
        var inv = mc.player.getInventory();
        for (int i = 0; i < 9; i++) {
            if (inv.getItem(i).is(Items.END_CRYSTAL)) {
                inv.setSelectedSlot(i);
                return true;
            }
        }
        return false;
    }

    /** 在目标周围找可放水晶的位置：上方为空气、脚下为黑曜石/基岩，且够得着 */
    private BlockPos findSupport(Minecraft mc, Entity target) {
        double reachSq = reach.get() * reach.get();
        double minSelfSq = minSelfDist.get() * minSelfDist.get();
        Vec3 eye = mc.player.getEyePosition();
        BlockPos selfPos = mc.player.blockPosition();
        BlockPos targetPos = target.blockPosition();

        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = -1; dy <= 2; dy++) {
                    BlockPos p = targetPos.offset(dx, dy, dz);
                    // 不在自己脚下正上方/头顶正上放（必炸自己）
                    if (p.equals(selfPos) || p.equals(selfPos.above())) continue;
                    BlockState state = mc.level.getBlockState(p);
                    if (!state.isAir()) continue;
                    BlockState below = mc.level.getBlockState(p.below());
                    if (!below.is(Blocks.OBSIDIAN) && !below.is(Blocks.BEDROCK)) continue;

                    Vec3 center = new Vec3(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5);
                    double toTarget = center.distanceTo(target.position());
                    if (toTarget > damageRadius.get() - 1.0) continue;
                    // 自伤保护
                    if (center.distanceToSqr(mc.player.position()) < minSelfSq) continue;
                    // 支点（脚下的那块）必须够得着
                    Vec3 supCenter = new Vec3(p.getX() + 0.5, p.getY() - 0.5, p.getZ() + 0.5);
                    if (eye.distanceToSqr(supCenter) > reachSq) continue;

                    // 越靠近目标伤害越高
                    if (toTarget < bestScore) {
                        bestScore = toTarget;
                        best = p;
                    }
                }
            }
        }
        return best;
    }
}
