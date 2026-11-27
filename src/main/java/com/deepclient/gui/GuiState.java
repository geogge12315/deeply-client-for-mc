package com.deepclient.gui;

import java.util.Map;

/** ClickGUI 面板布局状态（可保存/恢复） */
public class GuiState {

    public static class PanelData {
        public int x, y;
        public boolean collapsed;
    }

    private static final Map<String, PanelData> panels = new java.util.HashMap<>();

    public static PanelData get(String categoryName) {
        return panels.get(categoryName);
    }

    public static boolean has(String categoryName) {
        return panels.containsKey(categoryName);
    }

    public static void put(String categoryName, int x, int y, boolean collapsed) {
        PanelData data = panels.computeIfAbsent(categoryName, k -> new PanelData());
        data.x = x;
        data.y = y;
        data.collapsed = collapsed;
    }

    public static com.google.gson.JsonObject toJson() {
        com.google.gson.JsonObject root = new com.google.gson.JsonObject();
        for (Map.Entry<String, PanelData> e : panels.entrySet()) {
            com.google.gson.JsonObject p = new com.google.gson.JsonObject();
            p.addProperty("x", e.getValue().x);
            p.addProperty("y", e.getValue().y);
            p.addProperty("collapsed", e.getValue().collapsed);
            root.add(e.getKey(), p);
        }
        return root;
    }

    public static void fromJson(com.google.gson.JsonObject root) {
        for (Map.Entry<String, com.google.gson.JsonElement> e : root.entrySet()) {
            com.google.gson.JsonObject p = e.getValue().getAsJsonObject();
            put(e.getKey(), p.get("x").getAsInt(), p.get("y").getAsInt(), p.get("collapsed").getAsBoolean());
        }
    }
}
