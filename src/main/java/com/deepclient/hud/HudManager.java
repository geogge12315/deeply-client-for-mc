package com.deepclient.hud;

import com.deepclient.hud.elements.InfoHud;
import com.deepclient.hud.elements.ModuleListHud;
import com.deepclient.hud.elements.ServerInfoHud;
import com.deepclient.hud.elements.WatermarkHud;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** HUD 元素管理器 */
public class HudManager {

    private final List<HudElement> elements = new ArrayList<>();

    public void registerAll() {
        register(new WatermarkHud());
        register(new ModuleListHud());
        register(new InfoHud());
        register(new ServerInfoHud());
    }

    private void register(HudElement element) {
        elements.add(element);
    }

    public List<HudElement> getElements() {
        return elements;
    }

    public HudElement getByName(String name) {
        for (HudElement e : elements) if (e.name.equalsIgnoreCase(name)) return e;
        return null;
    }

    public void render(GuiGraphics g, float delta) {
        int screenW = g.guiWidth();
        int screenH = g.guiHeight();
        for (HudElement e : elements) {
            if (!e.visible) continue;
            e.render(g, delta, screenW, screenH);
        }
    }
}
