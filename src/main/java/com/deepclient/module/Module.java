package com.deepclient.module;

import com.deepclient.DeepClient;
import com.deepclient.module.settings.KeybindSetting;
import com.deepclient.module.settings.Setting;
import com.deepclient.notification.Notification;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 功能模块基类。所有功能模块继承此类。
 * Deeply Client v1.5
 */
public abstract class Module {

    /** 模块英文名（配置键 / 命令用） */
    private final String name;
    /** 模块中文显示名（GUI / HUD / 通知用） */
    private final String nameZh;
    /** 中文描述 */
    private final String description;
    private final Category category;

    private boolean enabled;
    private final List<Setting> settings = new ArrayList<>();

    /** 内置快捷键（每个模块都可绑定；默认无绑定，GUI 设置页 / .dc bind 均可修改） */
    public final KeybindSetting keybind = new KeybindSetting("bind", "快捷键", "按下时切换本模块开关", KeybindSetting.KEY_NONE);

    public Module(String name, String description, Category category) {
        this(name, null, description, category);
    }

    public Module(String name, String nameZh, String description, Category category) {
        this.name = name;
        this.nameZh = nameZh == null || nameZh.isEmpty() ? name : nameZh;
        this.description = description;
        this.category = category;
        this.settings.add(keybind);
    }

    // ---------- 基础访问 ----------

    public String getName() {
        return name;
    }

    /** 中文名（GUI / HUD / 通知显示用） */
    public String getDisplayName() {
        return nameZh;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Minecraft mc() {
        return Minecraft.getInstance();
    }

    // ---------- 开关 ----------

    public void setEnabled(boolean enabled) {
        setEnabled(enabled, true);
    }

    public void setEnabled(boolean enabled, boolean notify) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
        if (notify) onToggleNotify();
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    /** 开关时弹通知/聊天提示 */
    protected void onToggleNotify() {
        DeepClient client = DeepClient.INSTANCE;
        if (client == null) return;
        client.notificationManager.add(new Notification(
                nameZh,
                enabled ? "已开启" : "已关闭",
                enabled ? Notification.SUCCESS : Notification.INFO,
                2000));
    }

    /** 处理本模块所有按键绑定（按下边缘触发 toggle） */
    public void handleKeybinds(long window) {
        for (Setting s : settings) {
            if (s instanceof KeybindSetting kb && kb.tickPress(window)) {
                toggle();
            }
        }
    }

    /** 恢复全部设置为默认值 */
    public void resetSettings() {
        for (Setting s : settings) s.reset();
    }

    // ---------- 生命周期钩子 ----------

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    /** 每个 client tick 调用（仅当启用时） */
    public void onTick() {
    }

    /** 离开服务器时调用（无论是否启用） */
    public void onDisconnect() {
    }

    /** 进服时调用（无论是否启用），address 为服务器地址 */
    public void onJoin(String address) {
    }

    // ---------- 设置 ----------

    protected void addSettings(Setting... settingArray) {
        for (Setting s : settingArray) settings.add(s);
    }

    public List<Setting> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    @SuppressWarnings("unchecked")
    public <T extends Setting> T getSettingByName(String settingName, Class<T> type) {
        for (Setting s : settings) {
            if (s.getName().equalsIgnoreCase(settingName) && type.isInstance(s)) return (T) s;
        }
        return null;
    }

    @Override
    public String toString() {
        return name;
    }
}
