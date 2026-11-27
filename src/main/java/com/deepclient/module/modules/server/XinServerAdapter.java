package com.deepclient.module.modules.server;

import com.deepclient.DeepClient;
import com.deepclient.module.Category;
import com.deepclient.module.Module;
import com.deepclient.module.settings.BooleanSetting;
import com.deepclient.notification.Notification;

/**
 * XinServerAdapter：冬瓜服适配。
 * 进服检测 + 欢迎通知，为后续服务端专属功能留口。
 */
public class XinServerAdapter extends Module {

    public final BooleanSetting announce = new BooleanSetting("Announce", "进服提示", "进入冬瓜服时弹出通知", true);

    public XinServerAdapter() {
        super("XinServerAdapter", "冬瓜服适配", "冬瓜服服务器适配与提示", Category.SERVER);
    }

    @Override
    public void onJoin(String address) {
        if (address == null) return;
        String addr = address.toLowerCase();
        if (!addr.contains("2b2t.xin")) return;

        DeepClient.LOGGER.info("Deeply Client · 冬瓜服适配已就绪 ({})", address);

        if (announce.get()) {
            DeepClient dc = DeepClient.INSTANCE;
            if (dc != null) {
                dc.notificationManager.add(new Notification(
                        "冬瓜服",
                        "已接入冬瓜服，欢迎回来",
                        Notification.INFO,
                        5000));
            }
        }
    }
}
