package com.deepclient.config;

import com.deepclient.DeepClient;
import com.deepclient.gui.GuiState;
import com.deepclient.hud.HudElement;
import com.deepclient.module.Module;
import com.deepclient.module.settings.BooleanSetting;
import com.deepclient.module.settings.ColorSetting;
import com.deepclient.module.settings.KeybindSetting;
import com.deepclient.module.settings.ModeSetting;
import com.deepclient.module.settings.Setting;
import com.deepclient.module.settings.SliderSetting;
import com.deepclient.module.settings.StringSetting;
import com.deepclient.waypoints.Waypoint;
import com.deepclient.waypoints.WaypointStore;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 配置读写（Gson JSON）。默认 profile "default"。
 */
public class ConfigManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final DeepClient client;
    private String currentProfile = "default";

    public ConfigManager(DeepClient client) {
        this.client = client;
    }

    private Path fileFor(String profile) {
        return FabricLoader.getInstance().getConfigDir().resolve("deepclient").resolve(profile + ".json");
    }

    // ---------------- save ----------------

    public void save() {
        save(currentProfile);
    }

    public void save(String profile) {
        currentProfile = profile;
        try {
            JsonObject root = new JsonObject();
            root.addProperty("profile", profile);
            root.addProperty("version", DeepClient.VERSION);

            // prefix
            root.addProperty("prefix", client.commandManager.getPrefix());

            // modules
            JsonObject modulesJson = new JsonObject();
            for (Module m : client.moduleManager.getModules()) {
                JsonObject mJson = new JsonObject();
                mJson.addProperty("enabled", m.isEnabled());
                JsonObject settingsJson = new JsonObject();
                for (Setting s : m.getSettings()) {
                    JsonObject sJson = new JsonObject();
                    if (s instanceof BooleanSetting b) {
                        sJson.addProperty("type", "boolean");
                        sJson.addProperty("value", b.get());
                    } else if (s instanceof SliderSetting sl) {
                        sJson.addProperty("type", "slider");
                        sJson.addProperty("value", sl.get());
                    } else if (s instanceof ModeSetting mo) {
                        sJson.addProperty("type", "mode");
                        sJson.addProperty("value", mo.getMode());
                    } else if (s instanceof ColorSetting c) {
                        sJson.addProperty("type", "color");
                        sJson.addProperty("value", Integer.toUnsignedLong(c.getStatic()));
                        sJson.addProperty("rainbow", c.isRainbow());
                    } else if (s instanceof KeybindSetting k) {
                        sJson.addProperty("type", "keybind");
                        sJson.addProperty("value", k.getKey());
                    } else if (s instanceof StringSetting st) {
                        sJson.addProperty("type", "string");
                        sJson.addProperty("value", st.get());
                    }
                    settingsJson.add(s.getName(), sJson);
                }
                mJson.add("settings", settingsJson);
                modulesJson.add(m.getName(), mJson);
            }
            root.add("modules", modulesJson);

            // hud
            JsonObject hudJson = new JsonObject();
            for (HudElement e : client.hudManager.getElements()) {
                JsonObject eJson = new JsonObject();
                eJson.addProperty("x", e.x);
                eJson.addProperty("y", e.y);
                eJson.addProperty("visible", e.visible);
                hudJson.add(e.name, eJson);
            }
            root.add("hud", hudJson);

            // gui panel state
            root.add("gui", GuiState.toJson());

            // waypoints
            JsonArray waypointsJson = new JsonArray();
            for (Waypoint wp : WaypointStore.all()) {
                JsonObject wJson = new JsonObject();
                wJson.addProperty("name", wp.name);
                wJson.addProperty("x", wp.x);
                wJson.addProperty("y", wp.y);
                wJson.addProperty("z", wp.z);
                wJson.addProperty("color", Integer.toUnsignedLong(wp.color));
                wJson.addProperty("visible", wp.visible);
                waypointsJson.add(wJson);
            }
            root.add("waypoints", waypointsJson);

            Path path = fileFor(profile);
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(root));
        } catch (Exception e) {
            DeepClient.LOGGER.error("保存配置失败: {}", profile, e);
        }
    }

    // ---------------- load ----------------

    public void load() {
        load(currentProfile);
    }

    public void load(String profile) {
        currentProfile = profile;
        Path path = fileFor(profile);
        if (!Files.exists(path)) {
            DeepClient.LOGGER.info("配置 {} 不存在，使用默认配置", profile);
            return;
        }
        try {
            JsonObject root = GSON.fromJson(Files.readString(path), JsonObject.class);

            if (root.has("prefix")) {
                client.commandManager.setPrefix(root.get("prefix").getAsString());
            }

            // modules
            if (root.has("modules")) {
                JsonObject modulesJson = root.getAsJsonObject("modules");
                for (Module m : client.moduleManager.getModules()) {
                    if (!modulesJson.has(m.getName())) continue;
                    JsonObject mJson = modulesJson.getAsJsonObject(m.getName());
                    if (mJson.has("settings")) {
                        JsonObject settingsJson = mJson.getAsJsonObject("settings");
                        for (Setting s : m.getSettings()) {
                            if (!settingsJson.has(s.getName())) continue;
                            JsonObject sJson = settingsJson.getAsJsonObject(s.getName());
                            applySetting(s, sJson);
                        }
                    }
                    if (mJson.has("enabled") && mJson.get("enabled").getAsBoolean()) {
                        m.setEnabled(true, false);
                    }
                }
            }

            // hud
            if (root.has("hud")) {
                JsonObject hudJson = root.getAsJsonObject("hud");
                for (HudElement e : client.hudManager.getElements()) {
                    if (!hudJson.has(e.name)) continue;
                    JsonObject eJson = hudJson.getAsJsonObject(e.name);
                    e.x = eJson.get("x").getAsInt();
                    e.y = eJson.get("y").getAsInt();
                    e.visible = eJson.get("visible").getAsBoolean();
                }
            }

            // gui panels
            if (root.has("gui")) {
                GuiState.fromJson(root.getAsJsonObject("gui"));
            }

            // waypoints
            if (root.has("waypoints")) {
                WaypointStore.clear();
                for (JsonElement el : root.getAsJsonArray("waypoints")) {
                    JsonObject wJson = el.getAsJsonObject();
                    Waypoint wp = new Waypoint(
                            wJson.get("name").getAsString(),
                            wJson.get("x").getAsDouble(),
                            wJson.get("y").getAsDouble(),
                            wJson.get("z").getAsDouble(),
                            (int) wJson.get("color").getAsLong());
                    wp.visible = wJson.get("visible").getAsBoolean();
                    WaypointStore.add(wp);
                }
            }

            DeepClient.LOGGER.info("配置 {} 读取完成", profile);
        } catch (Exception e) {
            DeepClient.LOGGER.error("读取配置失败: {}", profile, e);
        }
    }

    private void applySetting(Setting s, JsonObject sJson) {
        try {
            if (s instanceof BooleanSetting b && sJson.get("value").isJsonPrimitive()) {
                b.set(sJson.get("value").getAsBoolean());
            } else if (s instanceof SliderSetting sl) {
                sl.set(sJson.get("value").getAsDouble());
            } else if (s instanceof ModeSetting mo) {
                mo.set(sJson.get("value").getAsString());
            } else if (s instanceof ColorSetting c) {
                c.set((int) sJson.get("value").getAsLong());
                c.setRainbow(sJson.get("rainbow").getAsBoolean());
            } else if (s instanceof KeybindSetting k) {
                k.setKey(sJson.get("value").getAsInt());
            } else if (s instanceof StringSetting st) {
                st.set(sJson.get("value").getAsString());
            }
        } catch (Exception ignored) {
        }
    }

    public String currentProfile() {
        return currentProfile;
    }
}
