package com.deepclient.module.modules.render;

import com.deepclient.DeepClient;
import com.deepclient.module.Category;
import com.deepclient.module.Module;
import net.minecraft.world.entity.LivingEntity;

/**
 * FastSwing：取消本地玩家自己的第三/第一人称摆臂动画（纯客户端外观）。
 * 由 LivingEntityMixin 在 swing(hand, fromMousePlayer) 头部调用 shouldBlock 判断。
 */
public class FastSwingModule extends Module {

    public FastSwingModule() {
        super("FastSwing", "快速挥手", "取消自身挥动的摆臂动画", Category.RENDER);
    }

    /** Mixin 调用入口：仅当模块启用且实体为本地玩家时取消摆臂 */
    public static boolean shouldBlock(LivingEntity entity) {
        DeepClient dc = DeepClient.INSTANCE;
        if (dc == null) return false;
        FastSwingModule m = dc.moduleManager.getByClass(FastSwingModule.class);
        if (m == null || !m.isEnabled()) return false;
        return entity == dc.mc().player;
    }
}
