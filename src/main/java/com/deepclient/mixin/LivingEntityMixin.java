package com.deepclient.mixin;

import com.deepclient.module.modules.render.FastSwingModule;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** FastSwing：取消自身摆臂动画（纯客户端外观优化） */
@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("HEAD"), cancellable = true)
    private void deepclient$onSwing(InteractionHand hand, boolean fromMousePlayer, CallbackInfo ci) {
        if (FastSwingModule.shouldBlock((LivingEntity) (Object) this)) {
            ci.cancel();
        }
    }
}
