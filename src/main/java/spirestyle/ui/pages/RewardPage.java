package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.screens.CombatRewardScreen;
import spirestyle.config.ModSupport;
import spirestyle.config.StyleConfig;
import spirestyle.config.StyleModules;
import spirestyle.ui.UiLayout;
import spirestyle.ui.UiPage;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuFonts;
import spirestyle.ui.mainmenu.UiIcons;

import java.util.ArrayList;
import java.util.List;

/**
 * Reward screen takeover: vanilla render/update suppressed, reward rows drawn
 * with their own hitboxes and claimed through RewardItem.claimReward().
 */
public final class RewardPage extends UiPage {
    private static final float PAD = 40f;
    private static final Color PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color INK = new Color(0.05f, 0.06f, 0.09f, 1f);
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color MUTED = new Color(0.73f, 0.78f, 0.83f, 1f);
    private static final Color LINE = new Color(0.63f, 0.75f, 0.84f, 0.22f);
    private static final Color PANEL = new Color(0.03f, 0.045f, 0.065f, 0.9f);
    private static final Color GOLD = new Color(0.96f, 0.77f, 0f, 1f);
    private static final Color SCRATCH = new Color();

    private final List<Row> rows = new ArrayList<Row>();
    private final Hitbox proceedHb = new Hitbox(0f, 0f, 1f, 1f);
    private CombatRewardScreen bound;
    private int boundVersion = -1;
    private float lastS = -1f;

    public RewardPage() {
        z = 5;
    }

    private static CombatRewardScreen screen() {
        return AbstractDungeon.combatRewardScreen;
    }

    public static boolean isActive() {
        if (!new java.io.File("spire-style-takeover.flag").isFile()) {
            return false;
        }
        if (!StyleConfig.enabled() || !StyleConfig.moduleEnabled(StyleModules.ROOMS)) {
            return false;
        }
        if (CardCrawlGame.mode != CardCrawlGame.GameMode.GAMEPLAY) {
            return false;
        }
        boolean rewardScreen = AbstractDungeon.screen == AbstractDungeon.CurrentScreen.COMBAT_REWARD
                || AbstractDungeon.screen == AbstractDungeon.CurrentScreen.BOSS_REWARD;
        return rewardScreen && screen() != null && screen().rewards != null;
    }

    @Override
    protected void onUpdate(float dt) {
        CombatRewardScreen s = screen();
        if (s == null) {
            return;
        }
        bind(s);
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).update();
        }
        float scale = UiLayout.scale();
        if (scale != lastS) {
            proceedHb.resize(UiLayout.w(320f), UiLayout.w(72f));
            proceedHb.move(UiLayout.x(1500f) + UiLayout.w(320f) * 0.5f,
                    UiLayout.bottom(900f, 72f) + UiLayout.w(72f) * 0.5f);
            lastS = scale;
        }
        proceedHb.update();
        if (InputHelper.justClickedLeft && proceedHb.hovered) {
            proceedHb.clickStarted = true;
        }
        if (proceedHb.clicked) {
            proceedHb.clicked = false;
            AbstractDungeon.closeCurrentScreen();
        }
    }

    private void bind(CombatRewardScreen s) {
        if (s.rewards.size() != rows.size()) {
            rows.clear();
            for (int i = 0; i < s.rewards.size(); i++) {
                rows.add(new Row(s.rewards.get(i), i));
            }
            return;
        }
        for (int i = 0; i < s.rewards.size(); i++) {
            if (rows.get(i).item != s.rewards.get(i)) {
                rows.clear();
                for (int k = 0; k < s.rewards.size(); k++) {
                    rows.add(new Row(s.rewards.get(k), k));
                }
                return;
            }
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        CombatRewardScreen s = screen();
        if (s == null) {
            return;
        }
        UiRenderer.worldRect(sb, 0f, 0f, com.megacrit.cardcrawl.core.Settings.WIDTH,
                com.megacrit.cardcrawl.core.Settings.HEIGHT, c(new Color(0.02f, 0.03f, 0.045f, 0.96f)));
        drawHeader(sb);
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).render(sb);
        }
        if (s.hasTakenAll) {
            UiRenderer.rect(sb, 1500f, 900f, 320f, 72f, c(proceedHb.hovered ? PAPER : RED));
            UiRenderer.text(sb, MenuFonts.body(), "\u7ee7\u7eed",
                    1540f, 918f, 26f, c(proceedHb.hovered ? INK : PAPER));
        }
        UiRenderer.reset(sb);
    }

    private void drawHeader(SpriteBatch sb) {
        UiRenderer.image(sb, UiIcons.get("glyph_treasure"), PAD, 38f, 52f, 52f, 0.95f);
        UiRenderer.text(sb, MenuFonts.small(), "SPIRE ARCHIVE // REWARDS", PAD + 66f, 22f, 14f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "04", PAD + 66f, 40f, 64f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "\u5956\u52b1", PAD + 166f, 46f, 46f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), "SALVAGE RECORD", PAD + 170f, 100f, 18f, c(DIM));
        UiRenderer.rect(sb, PAD, 136f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.rect(sb, PAD, 134f, 360f, 3f, c(RED));
        if (AbstractDungeon.player != null) {
            UiRenderer.textRight(sb, MenuFonts.body(), AbstractDungeon.player.gold + " G", 1860f, 80f, 26f, c(GOLD));
        }
    }

    private final class Row {
        private final RewardItem item;
        private final String label;
        private final float top;
        private final Hitbox hb = new Hitbox(0f, 0f, 1f, 1f);
        private float rowS = -1f;

        Row(RewardItem item, int index) {
            this.item = item;
            this.label = item.text != null ? item.text : item.type.name();
            this.top = 228f + index * 92f;
        }

        void update() {
            hb.resize(UiLayout.w(1200f), UiLayout.w(80f));
            hb.move(UiLayout.x(200f) + UiLayout.w(1200f) * 0.5f,
                    UiLayout.bottom(top, 80f) + UiLayout.w(80f) * 0.5f);
            hb.update();
            if (item.isDone) {
                return;
            }
            if (InputHelper.justClickedLeft && hb.hovered) {
                hb.clickStarted = true;
            }
            if (hb.clicked) {
                hb.clicked = false;
                boolean ok = item.claimReward();
                spirestyle.util.StyleLog.info("reward claim " + item.type + " -> " + ok
                        + " (done=" + item.isDone + ")");
                boundVersion = -1;
            }
        }

        void render(SpriteBatch sb) {
            boolean on = !item.isDone && hb.hovered;
            String icon = "glyph_treasure";
            if (item.type == RewardItem.RewardType.POTION) {
                icon = "glyph_unknown";
            } else if (item.type == RewardItem.RewardType.CARD) {
                icon = "glyph_deck";
            } else if (item.type == RewardItem.RewardType.RELIC) {
                icon = "glyph_treasure";
            }
            if (item.isDone) {
                UiRenderer.rect(sb, 200f, top, 1200f, 80f, c(new Color(0.03f, 0.045f, 0.065f, 0.5f)));
                UiRenderer.text(sb, MenuFonts.body(), label, 280f, top + 24f, 24f, c(DIM));
                UiRenderer.textRight(sb, MenuFonts.tiny(), "TAKEN", 1360f, top + 30f, 13f, c(DIM));
                return;
            }
            if (on) {
                UiRenderer.rect(sb, 210f, top + 8f, 1200f, 80f, c(new Color(0f, 0f, 0f, 0.5f)));
                UiRenderer.rect(sb, 200f, top, 1200f, 80f, c(PAPER));
            } else {
                UiRenderer.rect(sb, 200f, top, 1200f, 80f, c(PANEL));
            }
            UiRenderer.rect(sb, 200f, top, on ? 8f : 3f, 80f, c(RED));
            UiRenderer.image(sb, UiIcons.get(icon), 224f, top + 20f, 40f, 40f, 0.9f);
            UiRenderer.text(sb, MenuFonts.tiny(), item.type.name(), 280f, top + 12f, 11f,
                    c(on ? new Color(0.35f, 0.35f, 0.34f, 1f) : DIM));
            UiRenderer.text(sb, MenuFonts.body(), label, 280f, top + 32f, 24f, c(on ? INK : PAPER));
            if (item.goldAmt > 0) {
                UiRenderer.textRight(sb, MenuFonts.small(), item.goldAmt + " G", 1360f, top + 30f, 18f,
                        c(on ? INK : GOLD));
            }
        }
    }

    private static Color c(Color base) {
        return c(base, 1f);
    }

    private static Color c(Color base, float alpha) {
        SCRATCH.set(base.r, base.g, base.b, base.a * alpha);
        return SCRATCH;
    }
}
