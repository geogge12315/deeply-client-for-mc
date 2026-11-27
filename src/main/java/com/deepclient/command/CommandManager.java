package com.deepclient.command;

import com.deepclient.DeepClient;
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
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * 聊天前缀命令系统：默认前缀 ".dc"，可用 prefix 命令或配置修改。
 * 监听 ALLOW_CHAT，前缀命中的消息不会发往服务器。
 */
public class CommandManager {

    private String prefix = ".dc";

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        if (prefix != null && !prefix.isBlank()) this.prefix = prefix.trim();
    }

    public void register() {
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (!message.startsWith(prefix)) return true; // 不是命令，放行
            String input = message.substring(prefix.length()).trim();
            if (input.isEmpty()) {
                reply("输入 " + prefix + " help 查看命令");
                return false;
            }
            handle(input);
            return false; // 命令拦截，不发服务器
        });
    }

    // ---------------- 调度 ----------------

    private void handle(String input) {
        String[] p = input.trim().split("\\s+");
        String cmd = p[0].toLowerCase();
        DeepClient dc = DeepClient.INSTANCE;
        if (dc == null) return;

        switch (cmd) {
            case "help", "帮助" -> cmdHelp();
            case "list", "列表" -> cmdList(dc);
            case "toggle", "t" -> cmdToggle(dc, p);
            case "bind" -> cmdBind(dc, p);
            case "set" -> cmdSet(dc, p);
            case "save" -> {
                dc.configManager.save();
                reply("配置已保存（" + dc.configManager.currentProfile() + "）");
            }
            case "load" -> {
                dc.configManager.load(dc.configManager.currentProfile());
                reply("配置已读取（" + dc.configManager.currentProfile() + "）");
            }
            case "prefix", "前缀" -> cmdPrefix(dc, p);
            case "wp", "路点" -> cmdWaypoints(dc, p);
            case "hud", "界面" -> cmdHud();
            default -> reply("未知命令 §7" + cmd + "§f，输入 " + prefix + " help 查看命令");
        }
    }

    // ---------------- 各命令 ----------------

    private void cmdHelp() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        chat(mc, "§c命令列表：");
        line(mc, prefix + " help", "查看此帮助");
        line(mc, prefix + " list", "列出全部功能");
        line(mc, prefix + " toggle <功能> [开|关]", "切换功能开关");
        line(mc, prefix + " bind <功能> <键|无>", "为功能设置一键开关");
        line(mc, prefix + " set <功能> <设置> <值>", "修改设置项");
        line(mc, prefix + " save / load", "保存 / 读取配置");
        line(mc, prefix + " prefix <新前缀>", "修改命令前缀");
        line(mc, prefix + " wp add <名> [x y z]", "添加路径点（默认当前位置）");
        line(mc, prefix + " wp del <名>", "删除路径点");
        line(mc, prefix + " wp list", "列出路径点与距离");
        line(mc, prefix + " hud", "打开 HUD 编辑器（拖动调位置）");
    }

    /** 打开 HUD 编辑器 */
    private void cmdHud() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        mc.setScreen(new com.deepclient.gui.HudEditorScreen());
    }

    private void cmdList(DeepClient dc) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        chat(mc, "§c功能列表§7（共 " + dc.moduleManager.getModules().size() + " 个）：");
        for (Module m : dc.moduleManager.getModules()) {
            String state = m.isEnabled() ? "§a开启" : "§7关闭";
            mc.player.displayClientMessage(Component.literal(
                    "§7[§f" + m.getCategory().displayNameZh + "§7] §f" + m.getDisplayName()
                            + " §8(" + m.getName() + ") " + state), false);
        }
    }

    private void cmdToggle(DeepClient dc, String[] p) {
        if (p.length < 2) {
            reply("用法：§7" + prefix + " toggle <功能> [开|关]§f");
            return;
        }
        Module m = findModule(dc, p[1]);
        if (m == null) {
            reply("未找到功能：§7" + p[1]);
            return;
        }
        if (p.length >= 3) {
            String arg = p[2];
            if (arg.equals("开") || arg.equals("on") || arg.equals("1") || arg.equals("true")) m.setEnabled(true);
            else if (arg.equals("关") || arg.equals("off") || arg.equals("0") || arg.equals("false")) m.setEnabled(false);
            else m.toggle();
        } else {
            m.toggle();
        }
        reply(m.getDisplayName() + (m.isEnabled() ? " §a已开启" : " §8已关闭"));
    }

    private void cmdBind(DeepClient dc, String[] p) {
        if (p.length < 3) {
            reply("用法：§7" + prefix + " bind <功能> <键|无>§f（例：bind 杀戮光环 * / bind KillAura 无）");
            return;
        }
        Module m = findModule(dc, p[1]);
        if (m == null) {
            reply("未找到功能：§7" + p[1]);
            return;
        }
        KeybindSetting kb = null;
        for (Setting s : m.getSettings()) {
            if (s instanceof KeybindSetting k) {
                kb = k;
                break;
            }
        }
        if (kb == null) {
            reply(m.getDisplayName() + " §7还没有绑定设置项");
            return;
        }
        int key = parseKey(p[2]);
        if (key == -2) {
            reply("无法识别按键：§7" + p[2]);
            return;
        }
        kb.setKey(key);
        dc.configManager.save();
        reply(m.getDisplayName() + " §7绑定键设为 §f" + kb.getKeyName());
    }

    private void cmdSet(DeepClient dc, String[] p) {
        if (p.length < 4) {
            reply("用法：§7" + prefix + " set <功能> <设置> <值>§f");
            return;
        }
        Module m = findModule(dc, p[1]);
        if (m == null) {
            reply("未找到功能：§7" + p[1]);
            return;
        }
        Setting s = findSetting(m, p[2]);
        if (s == null) {
            reply("未找到设置：§7" + p[2]);
            return;
        }
        String value = p[3];
        try {
            if (s instanceof BooleanSetting b) {
                b.set(value.equals("开") || value.equals("on") || value.equals("1") || value.equals("true"));
            } else if (s instanceof SliderSetting sl) {
                sl.set(Double.parseDouble(value));
            } else if (s instanceof ModeSetting mo) {
                mo.set(value);
            } else if (s instanceof StringSetting st) {
                st.set(value);
            } else if (s instanceof ColorSetting c) {
                String v = value.startsWith("#") ? value.substring(1) : (value.startsWith("0x") || value.startsWith("0X") ? value.substring(2) : value);
                int rgb = (int) (Long.parseLong(v, 16) & 0xFFFFFF);
                c.set(0xFF000000 | rgb);
            } else if (s instanceof KeybindSetting k) {
                int key = parseKey(value);
                if (key == -2) throw new NumberFormatException();
                k.setKey(key);
            } else {
                reply("该设置不支持命令修改");
                return;
            }
            dc.configManager.save();
            reply(s.getDisplayName() + " §7已设为 §f" + value);
        } catch (Exception e) {
            reply("值非法：§7" + value);
        }
    }

    private void cmdPrefix(DeepClient dc, String[] p) {
        if (p.length < 2) {
            reply("当前前缀：§f" + prefix + "§7（用法：prefix <新前缀>）");
            return;
        }
        setPrefix(p[1]);
        dc.configManager.save();
        reply("命令前缀已改为 §f" + prefix);
    }

    private void cmdWaypoints(DeepClient dc, String[] p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        if (p.length < 2) {
            reply("用法：§7" + prefix + " wp add|del|list …");
            return;
        }
        switch (p[1].toLowerCase()) {
            case "add", "添加" -> {
                if (p.length < 3) {
                    reply("用法：wp add <名> [x y z]");
                    return;
                }
                String name = p[2];
                if (WaypointStore.byName(name) != null) {
                    reply("路径点已存在：§f" + name);
                    return;
                }
                if (p.length >= 6) {
                    double x = Double.parseDouble(p[3]);
                    double y = Double.parseDouble(p[4]);
                    double z = Double.parseDouble(p[5]);
                    WaypointStore.add(new Waypoint(name, x, y, z, 0xFFDD4B39));
                    reply("路径点 §f" + name + "§7 已添加 §8(§f" + fmt(x) + " " + fmt(y) + " " + fmt(z) + "§8)");
                } else {
                    Waypoint wp = new Waypoint(name,
                            mc.player.getX(), mc.player.getY(), mc.player.getZ(), 0xFFDD4B39);
                    WaypointStore.add(wp);
                    reply("路径点 §f" + name + "§7 已在此处添加");
                }
                dc.configManager.save();
            }
            case "del", "删除" -> {
                if (p.length < 3) {
                    reply("用法：wp del <名>");
                    return;
                }
                if (WaypointStore.removeByName(p[2])) {
                    dc.configManager.save();
                    reply("路径点 §f" + p[2] + "§7 已删除");
                } else {
                    reply("未找到路径点：§7" + p[2]);
                }
            }
            case "list", "列表" -> {
                if (WaypointStore.all().isEmpty()) {
                    reply("还没有路径点，用 §f" + prefix + " wp add <名>§7 添加");
                    return;
                }
                chat(mc, "§c路径点列表：");
                for (Waypoint w : WaypointStore.all()) {
                    double d = w.distanceTo(mc.player.getX(), mc.player.getY(), mc.player.getZ());
                    mc.player.displayClientMessage(Component.literal(
                            "§f" + w.name + " §7(§f" + fmt(w.x) + " " + fmt(w.y) + " " + fmt(w.z) + "§7) §8距离 §f" + Math.round(d)), false);
                }
            }
            default -> reply("未知子命令：§7" + p[1]);
        }
    }

    // ---------------- 工具 ----------------

    private Module findModule(DeepClient dc, String name) {
        for (Module m : dc.moduleManager.getModules()) {
            if (m.getName().equalsIgnoreCase(name)) return m;
            if (m.getDisplayName() != null && m.getDisplayName().equalsIgnoreCase(name)) return m;
        }
        return null;
    }

    private Setting findSetting(Module m, String name) {
        for (Setting s : m.getSettings()) {
            if (s.getName().equalsIgnoreCase(name)) return s;
            if (s.getDisplayName().equalsIgnoreCase(name)) return s;
        }
        return null;
    }

    /** 键名/字符 → GLFW 键码；-1 = 无绑定，-2 = 无法识别 */
    private int parseKey(String raw) {
        String s = raw.toLowerCase();
        if (s.equals("none") || s.equals("无")) return KeybindSetting.KEY_NONE;
        if (s.length() == 1) {
            char c = Character.toUpperCase(s.charAt(0));
            return c;
        }
        return switch (s) {
            case "space", "空格" -> GLFW.GLFW_KEY_SPACE;
            case "tab" -> GLFW.GLFW_KEY_TAB;
            case "shift" -> GLFW.GLFW_KEY_LEFT_SHIFT;
            case "rshift" -> GLFW.GLFW_KEY_RIGHT_SHIFT;
            case "ctrl" -> GLFW.GLFW_KEY_LEFT_CONTROL;
            case "alt" -> GLFW.GLFW_KEY_LEFT_ALT;
            case "backspace" -> GLFW.GLFW_KEY_BACKSPACE;
            case "esc", "escape" -> GLFW.GLFW_KEY_ESCAPE;
            case "enter" -> GLFW.GLFW_KEY_ENTER;
            case "capslock" -> GLFW.GLFW_KEY_CAPS_LOCK;
            case "up" -> GLFW.GLFW_KEY_UP;
            case "down" -> GLFW.GLFW_KEY_DOWN;
            case "left" -> GLFW.GLFW_KEY_LEFT;
            case "right" -> GLFW.GLFW_KEY_RIGHT;
            default -> -2;
        };
    }

    private void reply(String text) {
        chat(Minecraft.getInstance(), text);
    }

    private void chat(Minecraft mc, String text) {
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("§7[§cDeep§7] §f" + text), false);
        }
    }

    private void line(Minecraft mc, String cmd, String usage) {
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("§f" + cmd + " §8— §7" + usage), false);
        }
    }

    private String fmt(double v) {
        return String.format("%.1f", v);
    }
}
