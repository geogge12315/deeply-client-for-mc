package com.deepclient.module.settings;

import java.util.function.Supplier;

/**
 * 所有设置项的基类。
 * name 为英文名（配置键 / 命令用），nameZh 为 GUI 中文显示名，description 为中文说明。
 */
public abstract class Setting {

    private final String name;
    private final String nameZh;
    private final String description;
    private Supplier<Boolean> visible;

    protected Setting(String name, String description) {
        this(name, null, description);
    }

    /** nameZh 为 null 时回退到英文名 */
    protected Setting(String name, String nameZh, String description) {
        this.name = name;
        this.nameZh = nameZh == null || nameZh.isEmpty() ? name : nameZh;
        this.description = description;
        this.visible = () -> true;
    }

    /** 英文名（配置键 / 命令） */
    public String getName() {
        return name;
    }

    /** 中文名（GUI 显示用） */
    public String getDisplayName() {
        return nameZh;
    }

    public String getDescription() {
        return description;
    }

    /** 仅当返回 true 时在 GUI 显示 */
    public boolean isVisible() {
        return visible.get();
    }

    public void setVisible(Supplier<Boolean> visible) {
        this.visible = visible;
    }

    /** 是否处于默认值，用于配置判定 */
    public abstract void reset();
}
