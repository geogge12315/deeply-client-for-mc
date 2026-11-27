package com.deepclient.module.settings;

/** 数值滑条（支持整数/小数显示） */
public class SliderSetting extends Setting {

    private final double min;
    private final double max;
    private final double step;
    private final int decimals;

    private double value;
    private final double defaultValue;

    public SliderSetting(String name, String description, double defaultValue, double min, double max, double step, int decimals) {
        super(name, description);
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.step = step;
        this.decimals = decimals;
        this.value = defaultValue;
    }

    public SliderSetting(String name, String nameZh, String description, double defaultValue, double min, double max, double step, int decimals) {
        super(name, nameZh, description);
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.step = step;
        this.decimals = decimals;
        this.value = defaultValue;
    }

    public double get() {
        return value;
    }

    public int getInt() {
        return (int) Math.round(value);
    }

    public void set(double value) {
        value = Math.max(min, Math.min(max, value));
        if (step > 0) value = Math.round(value / step) * step;
        // 修正浮点误差
        double mul = Math.pow(10, decimals);
        this.value = Math.round(value * mul) / mul;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public int getDecimals() {
        return decimals;
    }

    @Override
    public void reset() {
        value = defaultValue;
    }
}
