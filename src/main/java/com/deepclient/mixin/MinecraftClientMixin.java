package com.deepclient.mixin;

import com.deepclient.DeepClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftClientMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void deepclient$onTickHead(CallbackInfo ci) {}

    @Inject(method = "updateTitle", at = @At("HEAD"), cancellable = true)
    private void deepclient$onUpdateTitle(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.getWindow() != null) {
            mc.getWindow().setTitle(
                    "Deeply Client v" + DeepClient.VERSION);
            ci.cancel();
        }
    }
}