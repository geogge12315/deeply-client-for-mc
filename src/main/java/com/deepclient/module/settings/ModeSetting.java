package com.deepclient.module.settings;

/** 多选一模式 */
public class ModeSetting extends Setting {

    private final String[] modes;
    private int index;
    private final int defaultIndex;

    public ModeSetting(String name, String description, String[] modes, String defaultMode) {
        super(name, description);
        this.modes = modes;
        int d = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equalsIgnoreCase(defaultMode)) { d = i; break; }
        }
        this.defaultIndex = d;
        this.index = d;
    }

    /** modes 直接使用中文字符串（GUI 显示与配置值合一） */
    public ModeSetting(String name, String nameZh, String description, String[] modes, String defaultMode) {
        super(name, nameZh, description);
        this.modes = modes;
        int d = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equalsIgnoreCase(defaultMode)) { d = i; break; }
        }
        this.defaultIndex = d;
        this.index = d;
    }

    public String getMode() {
        return modes[index];
    }

    public int getIndex() {
        return index;
    }

    public String[] getModes() {
        return modes;
    }

    public void set(String mode) {
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equalsIgnoreCase(mode)) { index = i; return; }
        }
    }

    public void next() {
        index = (index + 1) % modes.length;
    }

    public void prev() {
        index = (index - 1 + modes.length) % modes.length;
    }

    public void setIndex(int i) {
        index = Math.max(0, Math.min(modes.length - 1, i));
    }

    public boolean is(String mode) {
        return getMode().equalsIgnoreCase(mode);
    }

    @Override
    public void reset() {
        index = defaultIndex;
    }
}
