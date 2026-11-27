package com.deepclient.module.settings;

/** 布尔开关 */
public class BooleanSetting extends Setting {

    private boolean value;
    private final boolean defaultValue;

    public BooleanSetting(String name, String description, boolean defaultValue) {
        super(name, description);
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public BooleanSetting(String name, String nameZh, String description, boolean defaultValue) {
        super(name, nameZh, description);
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public BooleanSetting(String name, String description) {
        this(name, description, false);
    }

    public boolean get() {
        return value;
    }

    public void set(boolean value) {
        this.value = value;
    }

    public void toggle() {
        value = !value;
    }

    @Override
    public void reset() {
        value = defaultValue;
    }
}
