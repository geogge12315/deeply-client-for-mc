package com.deepclient.module.settings;

import org.lwjgl.glfw.GLFW;

/**
 * 按键绑定。仅当 ^
 * ModuleManager.tickAll() 中按住状态检测（带边缘检测），KEY_NONE 表示未绑定。
 */
public class KeybindSetting extends Setting {

    public static final int KEY_NONE = -1;

    private int key;
    private final int defaultKey;
    private transient boolean wasDown;

    public KeybindSetting(String name, String description, int defaultKey) {
        super(name, description);
        this.defaultKey = defaultKey;
        this.key = defaultKey;
        this.wasDown = false;
    }

    public KeybindSetting(String name, String nameZh, String description, int defaultKey) {
        super(name, nameZh, description);
        this.defaultKey = defaultKey;
        this.key = defaultKey;
        this.wasDown = false;
    }

    public int getKey() {
        return key;
    }

    public void setKey(int key) {
        this.key = key;
    }

    /** 当前是否按住（支持鼠标键编码 100+button） */
    public boolean isDown(long window) {
        if (key == KEY_NONE) return false;
        if (key >= 100 && key < 108) {
            return GLFW.glfwGetMouseButton(window, key - 100) == GLFW.GLFW_PRESS;
        }
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
    }

    /** 每帧调用：返回"刚按下"边缘 */
    public boolean tickPress(long window) {
        boolean down = isDown(window);
        boolean edge = down && !wasDown;
        wasDown = down;
        return edge;
    }

    public String getKeyName() {
        if (key == KEY_NONE) return "无";
        if (key >= 0 && key < 256) {
            if (key >= 32 && key < 127) return String.valueOf((char) key);
            return switch (key) {
                case GLFW.GLFW_KEY_SPACE -> "空格";
                case GLFW.GLFW_KEY_TAB -> "Tab";
                case GLFW.GLFW_KEY_LEFT_SHIFT -> "Shift";
                case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RShift";
                case GLFW.GLFW_KEY_LEFT_CONTROL -> "Ctrl";
                case GLFW.GLFW_KEY_LEFT_ALT -> "Alt";
                case GLFW.GLFW_KEY_BACKSPACE -> "Backspace";
                case GLFW.GLFW_KEY_ESCAPE -> "Esc";
                case GLFW.GLFW_KEY_ENTER -> "Enter";
                case GLFW.GLFW_KEY_CAPS_LOCK -> "CapsLock";
                case GLFW.GLFW_KEY_UP -> "↑";
                case GLFW.GLFW_KEY_DOWN -> "↓";
                case GLFW.GLFW_KEY_LEFT -> "←";
                case GLFW.GLFW_KEY_RIGHT -> "→";
                case GLFW.GLFW_KEY_LEFT_BRACKET -> "[";
                case GLFW.GLFW_KEY_RIGHT_BRACKET -> "]";
                case GLFW.GLFW_KEY_SEMICOLON -> ";";
                case GLFW.GLFW_KEY_COMMA -> ",";
                case GLFW.GLFW_KEY_PERIOD -> ".";
                case GLFW.GLFW_KEY_SLASH -> "/";
                case GLFW.GLFW_KEY_MINUS -> "-";
                case GLFW.GLFW_KEY_EQUAL -> "=";
                case GLFW.GLFW_KEY_APOSTROPHE -> "'";
                case GLFW.GLFW_KEY_BACKSLASH -> "\\";
                case GLFW.GLFW_KEY_GRAVE_ACCENT -> "`";
                default -> "Key" + key;
            };
        }
        return switch (key) {
            case 100 -> "鼠标左键";
            case 101 -> "鼠标右键";
            case 102 -> "鼠标中键";
            case 103 -> "鼠标侧键4";
            case 104 -> "鼠标侧键5";
            default -> (key >= 100 && key < 108) ? "Mouse" + (key - 100) : "Key" + key;
        };
    }

    @Override
    public void reset() {
        key = defaultKey;
    }
}
