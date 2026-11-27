package com.deepclient.gui;

import com.deepclient.DeepClient;
import com.deepclient.hud.HudElement;
import com.deepclient.util.RenderUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** HUD 编辑器：拖动元素位置，右键显/隐，ESC 保存退出 */
public class HudEditorScreen extends Screen {

    private HudElement dragging;
    private int dragOffsetX, dragOffsetY;

    public HudEditorScreen() {
        super(Component.literal(""));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        RenderUtil.fill(g, 0, 0, width, height, 0x66101014);

        // 网格参考线
        for (int gx = 0; gx < width; gx += Math.max(24, width / 24)) {
            RenderUtil.fill(g, gx, 0, gx + 1, height, 0x1E4040FF & 0x22FFFFFF);
        }

        int hoveredIndex = -1;
        int idx = 0;
        for (HudElement e : DeepClient.INSTANCE.hudManager.getElements()) {
            boolean hovered = e.hover(mouseX, mouseY);
            if (hovered) {
                hoveredIndex = idx;
                RenderUtil.outline(g, e.x - 2, e.y - 2, e.getWidth() + 4, e.getHeight() + 4, 0xFFDD4B39);
                g.drawString(minecraft.font, e.display, e.x, e.y + e.getHeight() + 4, 0xFF6DB3F2);
            } else {
                RenderUtil.outline(g, e.x - 1, e.y - 1, e.getWidth() + 2, e.getHeight() + 2, e.visible ? 0xFF00A0A0 : 0xFF404048);
            }
            idx++;
        }
        // 高亮的置顶重画
        if (hoveredIndex >= 0) {
            HudElement e = DeepClient.INSTANCE.hudManager.getElements().get(hoveredIndex);
            RenderUtil.outline(g, e.x - 2, e.y - 2, e.getWidth() + 4, e.getHeight() + 4, 0xFFDD4B39);
        }

        String hint = "拖动移动 · 右键 显/隐 · ESC 保存退出";
        g.drawString(minecraft.font, hint, width / 2 - minecraft.font.width(hint) / 2, height - 14, 0xFF8B8B96);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int mx = (int) event.x(), my = (int) event.y(), button = event.buttonInfo().button();
        for (HudElement e : DeepClient.INSTANCE.hudManager.getElements()) {
            if (e.hover(mx, my)) {
                if (button == 0) {
                    dragging = e;
                    dragOffsetX = mx - e.x;
                    dragOffsetY = my - e.y;
                } else if (button == 1) {
                    e.visible = !e.visible;
                }
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging != null) {
            int mx = (int) event.x(), my = (int) event.y();
            dragging.x = Math.max(0, Math.min(width - 8, mx - dragOffsetX));
            dragging.y = Math.max(0, Math.min(height - 8, my - dragOffsetY));
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        DeepClient.INSTANCE.configManager.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
