package com.deepclient.module.settings;

import com.deepclient.util.RenderUtil;

/** 颜色设置（支持彩虹模式） */
public class ColorSetting extends Setting {

    public static final int[] PRESETS = {
            0xFFF44336, 0xFFE91E63, 0xFF9C27B0, 0xFF673AB7, 0xFF3F51B5,
            0xFF2196F3, 0xFF03A9F4, 0xFF00BCD4, 0xFF009688, 0xFF4CAF50,
            0xFF8BC34A, 0xFFCDDC39, 0xFFFFEB3B, 0xFFFF9800, 0xFFFF5722,
            0xFF795548, 0xFF9E9E9E, 0xFF607D8B, 0xFFFFFFFF, 0xFF000000
    };

    private int color;
    private final int defaultValue;
    private boolean rainbow;

    public ColorSetting(String name, String description, int rgba) {
        super(name, description);
        this.defaultValue = rgba;
        this.color = rgba;
        this.rainbow = false;
    }

    public ColorSetting(String name, String nameZh, String description, int rgba) {
        super(name, nameZh, description);
        this.defaultValue = rgba;
        this.color = rgba;
        this.rainbow = false;
    }

    public int get() {
        if (rainbow) return RenderUtil.rainbow(0, 1.0F, 0F, 1.0F);
        return color;
    }

    /** 不含彩虹计算的静态存储颜色（用于配置保存） */
    public int getStatic() {
        return color;
    }

    public int getRainbow(int index) {
        return RenderUtil.rainbow(index, 1.0F, 0F, 1.0F);
    }

    public void set(int rgba) {
        this.color = rgba;
    }

    public boolean isRainbow() {
        return rainbow;
    }

    public void setRainbow(boolean rainbow) {
        this.rainbow = rainbow;
    }

    /** 循环切换预设颜色 */
    public void cyclePreset() {
        int r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF, a = (color >> 24) & 0xFF;
        int best = 0, bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < PRESETS.length; i++) {
            int p = PRESETS[i];
            int dr = ((p >> 16) & 0xFF) - r, dg = ((p >> 8) & 0xFF) - g, db = (p & 0xFF) - b;
            int dist = dr * dr + dg * dg + db * db;
            if (dist == 0) {
                best = (i + 1) % PRESETS.length;
                bestDist = -1;
                break;
            }
            if (dist < bestDist) { bestDist = dist; best = i; }
        }
        if (bestDist != -1) best = (best + 1) % PRESETS.length;
        int p = PRESETS[best];
        color = (a == 0 ? 0xFF : a) << 24 | (p & 0xFFFFFF);
    }

    @Override
    public void reset() {
        color = defaultValue;
        rainbow = false;
    }
}
