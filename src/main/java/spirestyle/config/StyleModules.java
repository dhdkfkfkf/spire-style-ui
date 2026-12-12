package spirestyle.config;

import java.util.Locale;

/**
 * The 13 module switches of the UI layer. StS1 has no scene-tree, so a path is
 * classified into a module; turning a module off makes its textures fall back
 * to vanilla while everything else stays themed.
 */
public enum StyleModules {
    CARDS_RELICS("character", "卡牌与遗物", "CARDS & RELICS"),
    CARD_FRAMES("cardframes", "牌框", "CARD FRAMES"),
    COMBAT_HUD("hud", "战斗 HUD", "COMBAT HUD"),
    MAP("map", "地图", "MAP"),
    MENUS("menus", "主菜单", "MENUS"),
    CHAR_SELECT("charselect", "选人界面", "CHARACTER SELECT"),
    EVENTS("events", "事件", "EVENTS"),
    ROOMS("rooms", "奖励与商店", "ROOMS"),
    GAME_OVER("gameover", "结算", "RESULTS"),
    COMPENDIUM("compendium", "百科", "COMPENDIUM"),
    SETTINGS("settings", "设置与弹窗", "SETTINGS"),
    CURSOR("cursor", "鼠标指针", "CURSOR"),
    BANNERS("banners", "回合横幅", "TURN BANNERS");

    public final String key;
    public final String zh;
    public final String en;

    StyleModules(String key, String zh, String en) {
        this.key = key;
        this.zh = zh;
        this.en = en;
    }

    /**
     * @return the module a texture path belongs to, or null when the path has
     *         no dedicated switch (general UI stays themed).
     */
    public static StyleModules forPath(String path) {
        if (path == null) {
            return null;
        }
        String p = path.toLowerCase(Locale.ROOT).replace('\\', '/');
        if (p.contains("banner")) {
            return BANNERS;
        }
        if (p.startsWith("images/ui/mainmenu/")) {
            return MENUS;
        }
        if (p.startsWith("images/ui/charselect/") || p.startsWith("images/ui/profile/")) {
            return CHAR_SELECT;
        }
        if (p.startsWith("images/ui/map/")) {
            return MAP;
        }
        if (p.startsWith("images/ui/event/") || p.startsWith("images/npcs/")) {
            return EVENTS;
        }
        if (p.startsWith("images/ui/reward/")
                || p.startsWith("images/ui/shop/")
                || p.startsWith("images/ui/campfire/")) {
            return ROOMS;
        }
        if (p.startsWith("images/ui/cardlibrary/")
                || p.startsWith("images/ui/leaderboards/")
                || p.startsWith("images/ui/runhistory/")) {
            return COMPENDIUM;
        }
        if (p.startsWith("images/ui/option/") || p.startsWith("images/ui/dialog/")) {
            return SETTINGS;
        }
        if (p.startsWith("images/tinycards/")
                || p.startsWith("images/cards/")
                || p.startsWith("images/512/")) {
            return CARD_FRAMES;
        }
        if (p.startsWith("images/orbs/")
                || p.startsWith("images/relics/")
                || p.startsWith("images/potion/")) {
            return CARDS_RELICS;
        }
        if (p.startsWith("images/ui/toppanel/")) {
            if (p.contains("deck.png") || p.contains("countcircle") || p.contains("energy")) {
                return CARDS_RELICS;
            }
            return COMBAT_HUD;
        }
        if (p.startsWith("images/ui/combat/")
                || p.startsWith("images/ui/tip/")
                || p.startsWith("images/ui/discardbutton/")
                || p.startsWith("images/ui/deckbutton")) {
            return COMBAT_HUD;
        }
        return null;
    }
}
