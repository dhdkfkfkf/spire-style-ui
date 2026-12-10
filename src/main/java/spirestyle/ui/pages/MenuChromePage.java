package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen;
import spirestyle.config.StyleConfig;
import spirestyle.config.StyleModules;
import spirestyle.ui.UiPage;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuFonts;

/** H1 header for main-menu sub-screens and result screens that are not taken over yet. */
public final class MenuChromePage extends UiPage {
    private static final float PAD = 40f;
    private static final Color PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color LINE = new Color(0.63f, 0.75f, 0.84f, 0.22f);
    private static final Color SCRATCH = new Color();

    public MenuChromePage() {
        z = 4;
    }

    public static boolean isActive() {
        if (!new java.io.File("spire-style-submenu.flag").isFile()) {
            return false;
        }
        if (!StyleConfig.enabled() || !StyleConfig.moduleEnabled(StyleModules.MENUS)) {
            return false;
        }
        try {
            if (CardCrawlGame.mode == CardCrawlGame.GameMode.CHAR_SELECT) {
                MainMenuScreen mm = CardCrawlGame.mainMenuScreen;
                return mm != null && mm.screen != null
                        && mm.screen != MainMenuScreen.CurScreen.MAIN_MENU
                        && mm.screen != MainMenuScreen.CurScreen.NONE
                        && mm.screen != MainMenuScreen.CurScreen.CHAR_SELECT;
            }
            if (CardCrawlGame.mode == CardCrawlGame.GameMode.GAMEPLAY) {
                return AbstractDungeon.screen == AbstractDungeon.CurrentScreen.DEATH
                        || AbstractDungeon.screen == AbstractDungeon.CurrentScreen.VICTORY
                        || AbstractDungeon.screen == AbstractDungeon.CurrentScreen.UNLOCK;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    @Override
    public void render(SpriteBatch sb) {
        // frame only: no dark wash over sub-screen content
        UiRenderer.rect(sb, PAD, 150f, 1f, 870f, c(LINE));
        UiRenderer.rect(sb, 1920f - PAD, 150f, 1f, 870f, c(LINE));
        UiRenderer.rect(sb, PAD, 1016f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.text(sb, MenuFonts.tiny(), "ARCHIVE TERMINAL // SUBSYSTEM", PAD, 1030f, 12f, c(DIM));
        UiRenderer.textRight(sb, MenuFonts.tiny(), "ESC 返回", 1880f, 1030f, 12f, c(DIM));
        String num = "A1";
        String zh = "\u5b50\u754c\u9762";
        String en = "SUBSCREEN";
        try {
            if (CardCrawlGame.mode == CardCrawlGame.GameMode.GAMEPLAY) {
                num = "09";
                zh = AbstractDungeon.screen == AbstractDungeon.CurrentScreen.VICTORY ? "\u80dc\u5229" : "\u7ed3\u7b97";
                en = AbstractDungeon.screen == AbstractDungeon.CurrentScreen.VICTORY ? "VICTORY" : "RESULTS";
            } else {
                MainMenuScreen mm = CardCrawlGame.mainMenuScreen;
                if (mm != null && mm.screen != null) {
                    switch (mm.screen) {
                        case CHAR_SELECT: num = "01"; zh = "\u89d2\u8272\u9009\u62e9"; en = "CHARACTER SELECT"; break;
                        case SETTINGS: num = "10"; zh = "\u8bbe\u7f6e"; en = "SETTINGS"; break;
                        case CARD_LIBRARY: num = "11"; zh = "\u56fe\u9274"; en = "ARCHIVE"; break;
                        case STATS: num = "12"; zh = "\u7edf\u8ba1"; en = "STATS"; break;
                        case RUN_HISTORY: num = "13"; zh = "\u5386\u53f2"; en = "RUN HISTORY"; break;
                        case SAVE_SLOT: num = "14"; zh = "\u5b58\u6863"; en = "SAVE SLOT"; break;
                        case RELIC_VIEW: num = "15"; zh = "\u9057\u7269\u56fe\u9274"; en = "RELICS"; break;
                        case POTION_VIEW: num = "16"; zh = "\u836f\u6c34\u56fe\u9274"; en = "POTIONS"; break;
                        case LEADERBOARD: num = "17"; zh = "\u6392\u884c\u699c"; en = "LEADERBOARD"; break;
                        case CREDITS: num = "18"; zh = "\u5236\u4f5c\u4eba\u5458"; en = "CREDITS"; break;
                        case PATCH_NOTES: num = "19"; zh = "\u8865\u4e01\u8bf4\u660e"; en = "PATCH NOTES"; break;
                        case INPUT_SETTINGS: num = "20"; zh = "\u8f93\u5165\u8bbe\u7f6e"; en = "INPUT"; break;
                        default: break;
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        UiRenderer.text(sb, MenuFonts.small(), "SPIRE ARCHIVE // " + en, PAD, 22f, 14f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), num, PAD, 40f, 56f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), zh, PAD + 96f, 46f, 42f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), en, PAD + 100f, 96f, 17f, c(DIM));
        UiRenderer.rect(sb, PAD, 132f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.rect(sb, PAD, 130f, 360f, 3f, c(RED));
        UiRenderer.reset(sb);
    }

    private static Color c(Color base) {
        SCRATCH.set(base.r, base.g, base.b, base.a);
        return SCRATCH;
    }
}
