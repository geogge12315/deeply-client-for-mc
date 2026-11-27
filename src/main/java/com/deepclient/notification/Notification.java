package com.deepclient.notification;

/** 单条通知：标题 + 内容 + 类型颜色 + 存续时长 */
public class Notification {

    public static final int INFO = 0xFF4FA3E3;
    public static final int SUCCESS = 0xFF4CAF50;
    public static final int WARN = 0xFFFFB648;
    public static final int ERROR = 0xFFF44336;

    private final String title;
    private final String message;
    private final int color;
    private final long durationMs;
    private final long createdAt = System.currentTimeMillis();

    public Notification(String title, String message, int color, long durationMs) {
        this.title = title;
        this.message = message;
        this.color = color;
        this.durationMs = durationMs;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public int getColor() {
        return color;
    }

    /** 是否已过期（false = 仍显示） */
    public boolean expired() {
        return System.currentTimeMillis() - createdAt > durationMs;
    }

    /** 0..1 剩余时间比例，用于淡出 */
    public float lifeRatio() {
        float left = 1.0F - (System.currentTimeMillis() - createdAt) / (float) durationMs;
        return Math.max(0.0F, Math.min(1.0F, left));
    }

    /** 0..1 出现动画进度 */
    public float slideIn() {
        long dt = System.currentTimeMillis() - createdAt;
        return Math.max(0.0F, Math.min(1.0F, dt / 250.0F));
    }
}
