package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.AbstractEvent;
import com.megacrit.cardcrawl.events.RoomEventDialog;
import com.megacrit.cardcrawl.rooms.EventRoom;
import com.megacrit.cardcrawl.ui.buttons.LargeDialogOptionButton;
import spirestyle.config.ModSupport;
import spirestyle.config.StyleConfig;
import spirestyle.config.StyleModules;
import spirestyle.ui.UiLayout;
import spirestyle.ui.UiPage;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuFonts;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Event takeover: the vanilla dialog render is suppressed; text and option
 * cards are redrawn over the original button hitboxes, so clicks still go
 * through the vanilla dialog update (no invisible double targets).
 */
public final class EventPage extends UiPage {
    private static final float PAD = 40f;
    private static final Color PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color INK = new Color(0.05f, 0.06f, 0.09f, 1f);
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color MUTED = new Color(0.73f, 0.78f, 0.83f, 1f);
    private static final Color LINE = new Color(0.63f, 0.75f, 0.84f, 0.22f);
    private static final Color PANEL = new Color(0.03f, 0.045f, 0.065f, 0.88f);
    private static final Color SCRATCH = new Color();
    private static final GlyphLayout LAYOUT = new GlyphLayout();

    private static Field bodyField;
    private static boolean reflected;

    public EventPage() {
        z = 5;
    }

    static AbstractEvent event() {
        try {
            Object room = AbstractDungeon.getCurrRoom();
            return room instanceof EventRoom ? ((EventRoom) room).event : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean isActive() {
        if (!new java.io.File("spire-style-takeover.flag").isFile()) {
            return false;
        }
        if (!StyleConfig.enabled() || !StyleConfig.moduleEnabled(StyleModules.EVENTS)) {
            return false;
        }
        if (CardCrawlGame.mode != CardCrawlGame.GameMode.GAMEPLAY) {
            return false;
        }
        if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.NONE) {
            return false;
        }
        AbstractEvent event = event();
        return event != null && event.hasDialog && RoomEventDialog.optionList != null
                && !RoomEventDialog.optionList.isEmpty();
    }

    @Override
    public void render(SpriteBatch sb) {
        AbstractEvent event = event();
        if (event == null) {
            return;
        }
        drawHeader(sb);
        drawArtFrame(sb);
        drawText(sb, body(event));
        drawOptions(sb);
        drawBottom(sb);
        UiRenderer.reset(sb);
    }

    private void drawHeader(SpriteBatch sb) {
        UiRenderer.text(sb, MenuFonts.small(), "SPIRE ARCHIVE // EVENT", PAD, 28f, 15f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "05", PAD, 52f, 80f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "\u4e8b\u4ef6", PAD + 120f, 58f, 56f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), "EVENT RECORD", PAD + 124f, 126f, 22f, c(DIM));
        UiRenderer.rect(sb, PAD, 168f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.rect(sb, PAD, 166f, 420f, 3f, c(RED));
    }

    private void drawArtFrame(SpriteBatch sb) {
        float x = PAD;
        float top = 200f;
        float w = 620f;
        float h = 700f;
        UiRenderer.rect(sb, x, top, w, 1f, c(LINE));
        UiRenderer.rect(sb, x, top + h, w, 1f, c(LINE));
        UiRenderer.rect(sb, x, top, 1f, h, c(LINE));
        UiRenderer.rect(sb, x + w, top, 1f, h, c(LINE));
        UiRenderer.rect(sb, x, top, 4f, h, c(RED));
        UiRenderer.textRight(sb, MenuFonts.tiny(), "ART LOCKED // \u539f\u753b\u4e0d\u52a8",
                x + w - 16f, top + 16f, 11f, c(DIM));
    }

    private void drawText(SpriteBatch sb, String body) {
        float x = 700f;
        float top = 210f;
        float w = 1180f;
        float h = 600f;
        UiRenderer.rect(sb, x, top, w, h, c(PANEL));
        UiRenderer.rect(sb, x, top, 4f, h, c(RED));
        UiRenderer.text(sb, MenuFonts.tiny(), "EVENT TEXT", x + 28f, top + 22f, 12f, c(DIM));
        if (body == null || body.isEmpty()) {
            return;
        }
        BitmapFont font = MenuFonts.small();
        float lineTop = top + 56f;
        for (String line : wrap(font, body, 20f, 1080f)) {
            if (lineTop > top + h - 24f) {
                break;
            }
            UiRenderer.text(sb, font, line, x + 28f, lineTop, 20f, c(MUTED));
            lineTop += 30f;
        }
    }

    private void drawOptions(SpriteBatch sb) {
        ArrayList<LargeDialogOptionButton> options = RoomEventDialog.optionList;
        if (options == null) {
            return;
        }
        for (int i = 0; i < options.size(); i++) {
            LargeDialogOptionButton button = options.get(i);
            if (button == null || button.hb == null) {
                continue;
            }
            float s = UiLayout.scale();
            float dx = (button.hb.x - UiLayout.originX()) / s;
            float dtop = 1080f - (button.hb.y + button.hb.height - UiLayout.originY()) / UiLayout.positionScaleY();
            float dw = Math.max(420f, button.hb.width / s);
            float dh = Math.max(58f, button.hb.height / s);
            boolean hover = button.hb.hovered && !button.isDisabled;
            if (hover) {
                UiRenderer.rect(sb, dx + 10f, dtop + 10f, dw, dh, c(new Color(0f, 0f, 0f, 0.5f)));
                UiRenderer.rect(sb, dx, dtop, dw, dh, c(PAPER));
            } else {
                UiRenderer.rect(sb, dx, dtop, dw, dh, c(PANEL));
            }
            UiRenderer.rect(sb, dx, dtop, hover ? 8f : 3f, dh, c(button.isDisabled ? LINE : RED));
            UiRenderer.text(sb, MenuFonts.body(), button.msg, dx + 24f, dtop + 14f, 24f,
                    c(button.isDisabled ? DIM : (hover ? INK : PAPER)));
        }
    }

    private void drawBottom(SpriteBatch sb) {
        UiRenderer.rect(sb, PAD, 1000f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.text(sb, MenuFonts.tiny(), "EVENT LOG", PAD, 1022f, 12f, c(DIM));
        UiRenderer.text(sb, MenuFonts.tiny(), "\u9009\u62e9\u4e00\u9879\u540e\u7ed3\u7b97", PAD + 110f, 1022f, 12f, c(DIM));
    }

    private static List<String> wrap(BitmapFont font, String text, float px, float width) {
        List<String> lines = new ArrayList<String>();
        BitmapFont.BitmapFontData data = font.getData();
        float oldX = data.scaleX;
        float oldY = data.scaleY;
        float line = data.lineHeight > 0f ? data.lineHeight : 1f;
        data.setScale(UiLayout.px(px) / line);
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '\n') {
                lines.add(current.toString());
                current.setLength(0);
                continue;
            }
            current.append(ch);
            LAYOUT.setText(font, current);
            if (LAYOUT.width > width && current.length() > 1) {
                current.setLength(current.length() - 1);
                lines.add(current.toString());
                current.setLength(0);
                current.append(ch);
            }
        }
        if (current.length() > 0) {
            lines.add(current.toString());
        }
        data.setScale(oldX, oldY);
        return lines;
    }

    private static String body(AbstractEvent event) {
        resolve();
        if (bodyField != null) {
            try {
                Object value = bodyField.get(event);
                if (value instanceof String) {
                    return (String) value;
                }
            } catch (Throwable ignored) {
            }
        }
        return "";
    }

    private static synchronized void resolve() {
        if (reflected) {
            return;
        }
        reflected = true;
        try {
            bodyField = AbstractEvent.class.getDeclaredField("body");
            bodyField.setAccessible(true);
        } catch (Throwable ignored) {
            bodyField = null;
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
