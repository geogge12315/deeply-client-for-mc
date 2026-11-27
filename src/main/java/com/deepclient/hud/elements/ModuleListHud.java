package com.deepclient.hud.elements;

import com.deepclient.DeepClient;
import com.deepclient.hud.HudElement;
import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** 开启功能列表（ArrayList 风格） */
public class ModuleListHud extends HudElement {

    public ModuleListHud() {
        super("ModuleList", "功能列表", "显示当前开启的功能", 4, 20);
    }

    @Override
    public void render(GuiGraphics g, float delta, int screenW, int screenH) {
        List<Module> enabled = new ArrayList<>();
        for (Module m : DeepClient.INSTANCE.moduleManager.getModules()) {
            if (m.isEnabled()) enabled.add(m);
        }
        if (enabled.isEmpty()) return;
        // 按显示宽度排序（宽在上）
        enabled.sort((a, b) -> RenderUtil.textWidth(labelOf(b)) - RenderUtil.textWidth(labelOf(a)));

        int y = this.y;
        int index = 0;
        for (Module m : enabled) {
            String s = labelOf(m);
            int w = RenderUtil.textWidth(s) + 6;
            int color = 0xFF2E2E3E + (index * 2);
            RenderUtil.fill(g, x, y, x + w, y + 11, 0x900A0A12);
            RenderUtil.fill(g, x + w, y, x + w + 2, y + 11, 0xFFDD4B39);
            g.drawString(mc().font, s, x + 3, y + 2, 0xFFE8E8FF);
            y += 12;
            index++;
        }
    }

    private String labelOf(Module m) {
        String label = m.getDisplayName();
        Category cat = m.getCategory();
        return label + (cat == null ? "" : " §7[§f" + cat.displayNameZh + "§7]");
    }

    @Override
    public int getWidth() {
        int w = 0;
        for (Module m : DeepClient.INSTANCE.moduleManager.getModules()) {
            if (m.isEnabled()) w = Math.max(w, RenderUtil.textWidth(labelOf(m)) + 8);
        }
        return Math.max(30, w);
    }

    @Override
    public int getHeight() {
        int count = 0;
        for (Module m : DeepClient.INSTANCE.moduleManager.getModules()) if (m.isEnabled()) count++;
        return Math.max(13, count * 12);
    }
}
