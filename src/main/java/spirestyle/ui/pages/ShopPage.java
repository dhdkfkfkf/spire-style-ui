package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.shop.StorePotion;
import com.megacrit.cardcrawl.shop.StoreRelic;
import spirestyle.config.ModSupport;
import spirestyle.config.StyleConfig;
import spirestyle.config.StyleModules;
import spirestyle.ui.UiLayout;
import spirestyle.ui.UiPage;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuFonts;
import spirestyle.ui.mainmenu.UiIcons;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Shop takeover: vanilla render/update suppressed; items are listed as H1 rows
 * and purchases call the original private methods through reflection.
 */
public final class ShopPage extends UiPage {
    private static final float PAD = 40f;
    private static final Color PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color INK = new Color(0.05f, 0.06f, 0.09f, 1f);
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color MUTED = new Color(0.73f, 0.78f, 0.83f, 1f);
    private static final Color LINE = new Color(0.63f, 0.75f, 0.84f, 0.22f);
    private static final Color PANEL = new Color(0.03f, 0.045f, 0.065f, 0.9f);
    private static final Color GOLD = new Color(0.96f, 0.77f, 0.0f, 1f);
    private static final Color SCRATCH = new Color();

    private static Field relicsField;
    private static Field potionsField;
    private static Method purchaseCard;
    private static Method purchaseRelic;
    private static Method purchasePotion;
    private static boolean reflected;

    private final List<Item> items = new ArrayList<Item>();
    private ShopScreen bound;
    private int boundVersion = -1;

    public ShopPage() {
        z = 5;
    }

    private static ShopScreen shop() {
        return AbstractDungeon.shopScreen;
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
        try {
            Object room = AbstractDungeon.getCurrRoom();
            return room instanceof ShopRoom && AbstractDungeon.screen == AbstractDungeon.CurrentScreen.NONE
                    && shop() != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    protected void onUpdate(float dt) {
        ShopScreen s = shop();
        if (s == null) {
            return;
        }
        bind(s);
        for (int i = 0; i < items.size(); i++) {
            items.get(i).update();
        }
    }

    private void bind(ShopScreen s) {
        int version = (s.coloredCards != null ? s.coloredCards.size() : 0)
                + (s.colorlessCards != null ? s.colorlessCards.size() : 0) * 31
                + listSize(relicsField, s) * 131 + listSize(potionsField, s) * 577;
        if (s == bound && version == boundVersion) {
            return;
        }
        bound = s;
        boundVersion = version;
        items.clear();
        float top = 240f;
        if (s.coloredCards != null) {
            for (AbstractCard card : s.coloredCards) {
                items.add(new Item("CARD", card.name, card.price, card));
                top += 56f;
            }
        }
        if (s.colorlessCards != null) {
            for (AbstractCard card : s.colorlessCards) {
                items.add(new Item("CARD", card.name, card.price, card));
                top += 56f;
            }
        }
        List<StoreRelic> relics = list(relicsField, s);
        for (StoreRelic relic : relics) {
            if (relic != null && !relic.isPurchased) {
                items.add(new Item("RELIC", relic.relic != null ? relic.relic.name : "?", relic.price, relic));
                top += 56f;
            }
        }
        List<StorePotion> potions = list(potionsField, s);
        for (StorePotion potion : potions) {
            if (potion != null && !potion.isPurchased) {
                items.add(new Item("POTION", potion.potion != null ? potion.potion.name : "?", potion.price, potion));
                top += 56f;
            }
        }
        float start = 260f;
        for (int i = 0; i < items.size(); i++) {
            items.get(i).place(start + i * 60f);
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        ShopScreen s = shop();
        if (s == null) {
            return;
        }
        UiRenderer.worldRect(sb, 0f, 0f, com.megacrit.cardcrawl.core.Settings.WIDTH,
                com.megacrit.cardcrawl.core.Settings.HEIGHT, c(new Color(0.02f, 0.03f, 0.045f, 0.96f)));
        drawHeader(sb);
        drawMerchantFrame(sb);
        drawItems(sb);
        drawPurge(sb, s);
        UiRenderer.reset(sb);
    }

    private void drawHeader(SpriteBatch sb) {
        UiRenderer.image(sb, UiIcons.get("glyph_shop"), PAD, 38f, 52f, 52f, 0.95f);
        UiRenderer.text(sb, MenuFonts.small(), "SPIRE ARCHIVE // MERCHANT", PAD + 66f, 22f, 14f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "03", PAD + 66f, 40f, 64f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "\u5546\u5e97", PAD + 166f, 46f, 46f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), "MERCHANT", PAD + 170f, 100f, 18f, c(DIM));
        UiRenderer.rect(sb, PAD, 136f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.rect(sb, PAD, 134f, 360f, 3f, c(RED));
        if (AbstractDungeon.player != null) {
            float rx = 1920f - PAD - 220f;
            UiRenderer.text(sb, MenuFonts.tiny(), "GOLD", rx, 60f, 12f, c(DIM));
            UiRenderer.text(sb, MenuFonts.body(), String.valueOf(AbstractDungeon.player.gold), rx, 80f, 28f, c(GOLD));
        }
    }

    private void drawMerchantFrame(SpriteBatch sb) {
        UiRenderer.rect(sb, PAD, 190f, 560f, 700f, c(PANEL));
        UiRenderer.rect(sb, PAD, 190f, 4f, 700f, c(RED));
        UiRenderer.textRight(sb, MenuFonts.tiny(), "ART LOCKED // \u539f\u753b\u4e0d\u52a8",
                PAD + 540f, 206f, 11f, c(DIM));
        UiRenderer.text(sb, MenuFonts.small(), "\u5546\u4eba", PAD + 24f, 250f, 40f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.tiny(), "PRICES FIXED // TERMINAL 03", PAD + 24f, 300f, 12f, c(DIM));
    }

    private void drawItems(SpriteBatch sb) {
        for (int i = 0; i < items.size(); i++) {
            items.get(i).render(sb);
        }
        if (items.isEmpty()) {
            UiRenderer.text(sb, MenuFonts.small(), "\u8d27\u67b6\u5df2\u7a7a", 660f, 260f, 22f, c(DIM));
        }
    }

    private void drawPurge(SpriteBatch sb, ShopScreen s) {
        float top = 940f;
        UiRenderer.rect(sb, 660f, top, 1180f, 70f, c(PANEL));
        UiRenderer.rect(sb, 660f, top, 4f, 70f, c(s.purgeAvailable ? RED : LINE));
        UiRenderer.text(sb, MenuFonts.body(), "\u5220\u9664\u4e00\u5f20\u724c", 700f, top + 16f, 24f,
                c(s.purgeAvailable ? PAPER : DIM));
        UiRenderer.textRight(sb, MenuFonts.tiny(), ShopScreen.purgeCost + " G", 1800f, top + 24f, 16f, c(GOLD));
    }

    private static int listSize(Field field, ShopScreen s) {
        return list(field, s).size();
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> list(Field field, ShopScreen s) {
        resolve();
        if (field != null) {
            try {
                Object value = field.get(s);
                if (value instanceof List) {
                    return (List<T>) value;
                }
            } catch (Throwable ignored) {
            }
        }
        return new ArrayList<T>();
    }

    private static void resolve() {
        if (reflected) {
            return;
        }
        reflected = true;
        relicsField = field("relics");
        potionsField = field("potions");
        purchaseCard = method("purchaseCard", AbstractCard.class);
        purchaseRelic = method("purchaseRelic", StoreRelic.class);
        purchasePotion = method("purchasePotion", StorePotion.class);
    }

    private static Field field(String name) {
        try {
            Field f = ShopScreen.class.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method method(String name, Class<?> arg) {
        try {
            Method m = ShopScreen.class.getDeclaredMethod(name, arg);
            m.setAccessible(true);
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private final class Item {
        private final String kind;
        private final String name;
        private final int price;
        private final Object target;
        private final Hitbox hb = new Hitbox(0f, 0f, 1f, 1f);
        private float top;
        private float lastS = -1f;

        Item(String kind, String name, int price, Object target) {
            this.kind = kind;
            this.name = name == null ? "?" : name;
            this.price = price;
            this.target = target;
        }

        void place(float value) {
            this.top = value;
        }

        void update() {
            float s = UiLayout.scale();
            float x = UiLayout.x(660f);
            float y = UiLayout.bottom(top, 52f);
            if (s != lastS) {
                hb.resize(UiLayout.w(1180f), UiLayout.w(52f));
                hb.move(x + UiLayout.w(1180f) * 0.5f, y + UiLayout.w(52f) * 0.5f);
                lastS = s;
            }
            hb.update();
            if (InputHelper.justClickedLeft && hb.hovered) {
                hb.clickStarted = true;
            }
            if (hb.clicked) {
                hb.clicked = false;
                buy();
            }
        }

        private void buy() {
            resolve();
            try {
                if ("CARD".equals(kind) && purchaseCard != null) {
                    purchaseCard.invoke(shop(), target);
                } else if ("RELIC".equals(kind) && purchaseRelic != null) {
                    purchaseRelic.invoke(shop(), target);
                } else if ("POTION".equals(kind) && purchasePotion != null) {
                    purchasePotion.invoke(shop(), target);
                }
            } catch (Throwable ignored) {
            }
            boundVersion = -1;
        }

        void render(SpriteBatch sb) {
            boolean on = hb.hovered;
            if (on) {
                UiRenderer.rect(sb, 670f, top + 8f, 1180f, 52f, c(new Color(0f, 0f, 0f, 0.5f)));
                UiRenderer.rect(sb, 660f, top, 1180f, 52f, c(PAPER));
            } else {
                UiRenderer.rect(sb, 660f, top, 1180f, 52f, c(PANEL));
            }
            UiRenderer.rect(sb, 660f, top, on ? 8f : 3f, 52f, c(RED));
            UiRenderer.text(sb, MenuFonts.tiny(), kind, 690f, top + 18f, 11f,
                    c(on ? new Color(0.35f, 0.35f, 0.34f, 1f) : DIM));
            UiRenderer.text(sb, MenuFonts.body(), name, 790f, top + 10f, 22f, c(on ? INK : PAPER));
            UiRenderer.textRight(sb, MenuFonts.tiny(), price + " G", 1800f, top + 16f, 16f, c(on ? INK : GOLD));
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
