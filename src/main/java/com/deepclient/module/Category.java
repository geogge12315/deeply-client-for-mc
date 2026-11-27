package com.deepclient.module;

import java.util.ArrayList;
import java.util.List;

/** 功能分类（面板分组） */
public enum Category {
    COMBAT("Combat", "战斗"),
    MOVEMENT("Movement", "移动"),
    RENDER("Render", "渲染"),
    WORLD("World", "世界"),
    PLAYER("Player", "玩家"),
    MISC("Misc", "杂项"),
    SERVER("Server", "服务器");

    public final String displayName;
    public final String displayNameZh;

    Category(String displayName, String displayNameZh) {
        this.displayName = displayName;
        this.displayNameZh = displayNameZh;
    }
}
