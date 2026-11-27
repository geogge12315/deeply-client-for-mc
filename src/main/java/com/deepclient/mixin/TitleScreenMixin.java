package com.deepclient.mixin;

import com.deepclient.DeepClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 主菜单注入：底部品牌信息 + 按键提示 */
@Mixin(TitleScreen.class)
public class TitleScreenMixin {

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("TAIL"))
    private void deepclient$renderTitleBranding(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        String brand = "Deeply Client v" + DeepClient.VERSION;
        g.drawString(mc.font, brand, g.guiWidth() - mc.font.width(brand) - 4, g.guiHeight() - 12, 0xFFDD6B55);
        g.drawString(mc.font, "RShift 打开面板 · .dc help 查看命令", 4, g.guiHeight() - 12, 0xFFD0D0D0);
    }
}
