package com.deepclient.module;

import com.deepclient.DeepClient;
import com.deepclient.module.modules.combat.CrystalAuraModule;
import com.deepclient.module.modules.combat.KillAuraModule;
import com.deepclient.module.modules.combat.TriggerBotModule;
import com.deepclient.module.modules.combat.VelocityModule;
import com.deepclient.module.modules.misc.AutoClickerModule;
import com.deepclient.module.modules.misc.WaypointsModule;
import com.deepclient.module.modules.movement.AutoWalkModule;
import com.deepclient.module.modules.movement.ElytraFlyModule;
import com.deepclient.module.modules.movement.FlyModule;
import com.deepclient.module.modules.movement.NoFallModule;
import com.deepclient.module.modules.movement.SpeedModule;
import com.deepclient.module.modules.movement.SprintModule;
import com.deepclient.module.modules.player.AntiAfkModule;
import com.deepclient.module.modules.player.AutoRespawnModule;
import com.deepclient.module.modules.render.EspModule;
import com.deepclient.module.modules.render.FastSwingModule;
import com.deepclient.module.modules.render.FullbrightModule;
import com.deepclient.module.modules.render.TracersModule;
import com.deepclient.module.modules.server.XinServerAdapter;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

/** 管理全部功能模块 */
public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();

    public void registerAll() {
        register(new KillAuraModule());
        register(new TriggerBotModule());
        register(new VelocityModule());
        register(new CrystalAuraModule());

        register(new SprintModule());
        register(new SpeedModule());
        register(new NoFallModule());
        register(new FlyModule());
        register(new ElytraFlyModule());
        register(new AutoWalkModule());

        register(new FullbrightModule());
        register(new TracersModule());
        register(new EspModule());
        register(new FastSwingModule());

        register(new AutoRespawnModule());
        register(new AntiAfkModule());
        register(new AutoClickerModule());
        register(new WaypointsModule());

        register(new XinServerAdapter());
    }

    private void register(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getByCategory(Category category) {
        List<Module> list = new ArrayList<>();
        for (Module m : modules) if (m.getCategory() == category) list.add(m);
        return list;
    }

    public Module getByName(String name) {
        for (Module m : modules) if (m.getName().equalsIgnoreCase(name)) return m;
        return null;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getByClass(Class<T> type) {
        for (Module m : modules) if (type.isInstance(m)) return (T) m;
        return null;
    }

    /** 快捷访问已注册的某个模块是否启用 */
    public boolean isEnabled(Class<? extends Module> type) {
        Module m = getByClass((Class<Module>) type);
        return m != null && m.isEnabled();
    }

    /** 每 client tick：先处理按键，再 tick 启用的模块 */
    public void tickAll() {
        Minecraft mc = Minecraft.getInstance();
        long window = mc.getWindow().handle();

        for (Module m : modules) {
            // 按键绑定仅在没有界面打开时生效
            if (mc.screen == null) {
                m.handleKeybinds(window);
            }
            if (m.isEnabled()) {
                m.onTick();
            }
        }
    }

    public void onJoin(String address) {
        for (Module m : modules) m.onJoin(address);
    }

    public void onDisconnect() {
        for (Module m : modules) m.onDisconnect();
    }

    /** 静默关闭所有模块（退出服务器时） */
    public void disableAll() {
        for (Module m : modules) if (m.isEnabled()) m.setEnabled(false, false);
    }
}
