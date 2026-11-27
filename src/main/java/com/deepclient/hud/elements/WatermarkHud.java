package com.deepclient.hud.elements;

import com.deepclient.DeepClient;
import com.deepclient.hud.HudElement;
import com.deepclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;

/** 左上角水印 */
public class WatermarkHud extends HudElement {

    public WatermarkHud() {
        super("Watermark", "水印", "Deeply Client 水印", 4, 4);
    }

    @Override
    public void render(GuiGraphics g, float delta, int screenW, int screenH) {
        String s = "Deeply Client v" + DeepClient.VERSION;
        int w = RenderUtil.textWidth(s) + 6;
        RenderUtil.fill(g, x, y, x + w, y + 13, 0xC0101020);
        RenderUtil.fill(g, x, y, x + w, y + 1, 0xFFDD4B39);
        g.drawString(mc().font, s, x + 3, y + 3, 0xFFE8E8FF);
    }

    @Override
    public int getWidth() {
        return RenderUtil.textWidth("Deeply Client v" + DeepClient.VERSION) + 6;
    }

    @Override
    public int getHeight() {
        return 13;
    }
}
