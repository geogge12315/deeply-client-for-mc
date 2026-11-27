package com.deepclient;

import com.deepclient.command.CommandManager;
import com.deepclient.config.ConfigManager;
import com.deepclient.gui.ClickGuiScreen;
import com.deepclient.hud.HudManager;
import com.deepclient.module.ModuleManager;
import com.deepclient.notification.NotificationManager;
import com.deepclient.render.WorldRenderHandler;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Deeply Client v1.5 主入口。
 */
public class DeepClient implements ClientModInitializer {

    public static final String MOD_ID = "deepclient";
    public static final String NAME = "Deeply Client";
    public static final String VERSION = "1.5.0";
    public static final Logger LOGGER = LoggerFactory.getLogger("DeepClient");

    public static DeepClient INSTANCE;

    public final ModuleManager moduleManager = new ModuleManager();
    public final HudManager hudManager = new HudManager();
    public final NotificationManager notificationManager = new NotificationManager();
    public final CommandManager commandManager = new CommandManager();
    public final ConfigManager configManager = new ConfigManager(this);

    private KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        INSTANCE = this;

        // 按键：RShift 打开面板
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.deepclient.opengui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category));

        moduleManager.registerAll();
        hudManager.registerAll();
        WorldRenderHandler.register();
        commandManager.register();

        configManager.load("default");

        // 每刻：按键 / 事件 / 模块 / 通知
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
            moduleManager.tickAll();
            notificationManager.update();
        });

        // HUD：功能元素 + 右上角通知
        HudRenderCallback.EVENT.register((graphics, deltaTracker) -> {
            hudManager.render(graphics, deltaTracker.getGameTimeDeltaPartialTick(false));
            notificationManager.render(graphics);
        });

        // 进服 / 退服 / 关闭
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                moduleManager.onJoin(serverAddress()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            moduleManager.onDisconnect();
            moduleManager.disableAll();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            configManager.save();
            LOGGER.info("Deeply Client 已保存配置并关闭");
        });

        LOGGER.info("Deeply Client v{} 已加载", VERSION);
    }

    /** 当前所在服：多人返回 ip，单人显示提示 */
    public String serverAddress() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getCurrentServer() != null) {
            return "服务器: " + mc.getCurrentServer().ip;
        }
        if (mc.player != null && mc.getSingleplayerServer() != null) {
            return "单人游戏";
        }
        return "未连接";
    }

    public Minecraft mc() {
        return Minecraft.getInstance();
    }
}
