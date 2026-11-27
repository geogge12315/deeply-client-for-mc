package com.deepclient.mixin;

import com.deepclient.module.modules.combat.VelocityModule;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Velocity：拦截作用于自身的动量包（getter 风格 packet.getId() / packet.getMovement()） */
@Mixin(ClientboundSetEntityMotionPacket.class)
public class ClientboundSetEntityMotionPacketMixin {

    @Inject(method = "handle(Lnet/minecraft/network/protocol/game/ClientGamePacketListener;)V", at = @At("HEAD"), cancellable = true)
    private void deepclient$onMotionPacket(ClientGamePacketListener listener, CallbackInfo ci) {
        VelocityModule.onMotionPacket((ClientboundSetEntityMotionPacket) (Object) this, ci);
    }
}
