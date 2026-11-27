package com.deepclient.module.settings;

/** 字符串设置 */
public class StringSetting extends Setting {

    private String value;
    private final String defaultValue;

    public StringSetting(String name, String description, String defaultValue) {
        super(name, description);
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public StringSetting(String name, String nameZh, String description, String defaultValue) {
        super(name, nameZh, description);
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String get() {
        return value;
    }

    public void set(String value) {
        this.value = value == null ? "" : value;
    }

    @Override
    public void reset() {
        value = defaultValue;
    }
}
