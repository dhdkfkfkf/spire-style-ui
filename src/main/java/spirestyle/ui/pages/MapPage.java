package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapEdge;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.rooms.MonsterRoomBoss;
import com.megacrit.cardcrawl.rooms.MonsterRoomElite;
import com.megacrit.cardcrawl.rooms.EventRoom;
import com.megacrit.cardcrawl.rooms.RestRoom;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.rooms.TreasureRoom;
import spirestyle.config.ModSupport;
import spirestyle.config.StyleConfig;
import spirestyle.config.StyleModules;
import spirestyle.ui.UiLayout;
import spirestyle.ui.UiPage;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuFonts;
import spirestyle.ui.mainmenu.UiIcons;

import java.util.ArrayList;

/**
 * Full map takeover: vanilla DungeonMapScreen.render is suppressed, nodes and
 * edges are redrawn from AbstractDungeon.map. Node hitboxes stay vanilla, so
 * clicking still selects a room through the original update loop.
 */
public final class MapPage extends UiPage {
    private static final float PAD = 40f;
    private static final Color PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color MUTED = new Color(0.73f, 0.78f, 0.83f, 1f);
    private static final Color LINE = new Color(0.63f, 0.75f, 0.84f, 0.20f);
    private static final Color CYAN = new Color(0.42f, 0.82f, 0.92f, 1f);
    private static final Color PANEL = new Color(0.03f, 0.045f, 0.065f, 0.9f);
    private static final Color SCRATCH = new Color();

    public MapPage() {
        z = 5;
    }

    public static boolean isActive() {
        // Opt-in only: solver/map-annotation mods draw over the vanilla map at the
        // same node positions, so the full takeover stays behind a flag.
        if (!new java.io.File("spire-style-map.flag").isFile()) {
            return false;
        }
        return StyleConfig.enabled() && StyleConfig.moduleEnabled(StyleModules.MAP)
                && CardCrawlGame.mode == CardCrawlGame.GameMode.GAMEPLAY
                && AbstractDungeon.screen == AbstractDungeon.CurrentScreen.MAP;
    }

    @Override
    public void render(SpriteBatch sb) {
        drawBackdrop(sb);
        drawHeader(sb);
        drawEdges(sb);
        drawNodes(sb);
        drawLegend(sb);
        UiRenderer.reset(sb);
    }

    private void drawBackdrop(SpriteBatch sb) {
        UiRenderer.worldRect(sb, 0f, 0f, Settings.WIDTH, Settings.HEIGHT, c(new Color(0.02f, 0.03f, 0.045f, 1f)));
        for (int x = 0; x < 1920; x += 60) {
            UiRenderer.rect(sb, x, 0f, 1f, 1080f, c(new Color(0.10f, 0.14f, 0.20f, 0.55f)));
        }
        for (int y = 0; y < 1080; y += 60) {
            UiRenderer.rect(sb, 0f, y, 1920f, 1f, c(new Color(0.10f, 0.14f, 0.20f, 0.55f)));
        }
    }

    private void drawHeader(SpriteBatch sb) {
        UiRenderer.image(sb, UiIcons.get("glyph_map"), PAD, 38f, 52f, 52f, 0.95f);
        UiRenderer.text(sb, MenuFonts.small(), "SPIRE ARCHIVE // THE CITY", PAD + 66f, 22f, 14f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "02", PAD + 66f, 40f, 64f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "\u5730\u56fe", PAD + 166f, 46f, 46f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), "THE CITY", PAD + 170f, 100f, 18f, c(DIM));
        UiRenderer.rect(sb, PAD, 136f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.rect(sb, PAD, 134f, 360f, 3f, c(RED));
        if (AbstractDungeon.player != null) {
            float rx = 1920f - PAD - 320f;
            UiRenderer.text(sb, MenuFonts.tiny(), "FLOOR", rx, 60f, 12f, c(DIM));
            UiRenderer.text(sb, MenuFonts.body(), String.valueOf(AbstractDungeon.floorNum), rx, 80f, 26f, c(PAPER));
            UiRenderer.text(sb, MenuFonts.tiny(), "HP", rx + 110f, 60f, 12f, c(DIM));
            UiRenderer.text(sb, MenuFonts.body(),
                    AbstractDungeon.player.currentHealth + "/" + AbstractDungeon.player.maxHealth, rx + 110f, 80f, 26f, c(PAPER));
            UiRenderer.text(sb, MenuFonts.tiny(), "GOLD", rx + 250f, 60f, 12f, c(DIM));
            UiRenderer.text(sb, MenuFonts.body(), String.valueOf(AbstractDungeon.player.gold), rx + 250f, 80f, 26f, c(PAPER));
        }
    }

    private void drawEdges(SpriteBatch sb) {
        ArrayList<ArrayList<MapRoomNode>> rows = AbstractDungeon.map;
        if (rows == null) {
            return;
        }
        for (ArrayList<MapRoomNode> row : rows) {
            if (row == null) {
                continue;
            }
            for (MapRoomNode node : row) {
                if (node == null) {
                    continue;
                }
                for (MapEdge edge : node.getEdges()) {
                    MapRoomNode dst = nodeAt(edge.dstX, edge.dstY);
                    if (dst == null || dst.hb == null) {
                        continue;
                    }
                    boolean taken = edge.taken || node.taken;
                    boolean connected = node == AbstractDungeon.currMapNode || dst == AbstractDungeon.currMapNode;
                    Color color = taken ? c(new Color(0.55f, 0.22f, 0.24f, 0.85f))
                            : (connected ? c(CYAN) : c(new Color(0.45f, 0.52f, 0.60f, 0.55f)));
                    UiRenderer.lineWorld(sb, node.hb.cX, node.hb.cY, dst.hb.cX, dst.hb.cY, 3f, color);
                }
            }
        }
    }

    private void drawNodes(SpriteBatch sb) {
        ArrayList<ArrayList<MapRoomNode>> rows = AbstractDungeon.map;
        if (rows == null) {
            return;
        }
        for (ArrayList<MapRoomNode> row : rows) {
            if (row == null) {
                continue;
            }
            for (MapRoomNode node : row) {
                if (node == null || node.hb == null || node.room == null) {
                    continue;
                }
                drawNode(sb, node);
            }
        }
    }

    private void drawNode(SpriteBatch sb, MapRoomNode node) {
        float s = UiLayout.scale();
        float dx = (node.hb.cX - UiLayout.originX()) / s;
        float dtop = 1080f - (node.hb.cY - UiLayout.originY()) / UiLayout.positionScaleY();
        float size = 46f;
        String icon = icon(node);
        if (icon == null) {
            icon = "glyph_unknown";
        }
        boolean current = node == AbstractDungeon.currMapNode;
        boolean taken = node.taken;
        boolean reachable = AbstractDungeon.currMapNode != null && node.isConnectedTo(AbstractDungeon.currMapNode);
        float alpha = taken ? 0.35f : (reachable || current ? 1f : 0.7f);
        Texture tex = UiIcons.get(icon);
        if (current || reachable) {
            UiRenderer.rect(sb, dx - size * 0.62f, dtop - size * 0.62f, size * 1.24f, size * 1.24f,
                    c(current ? new Color(0.55f, 0.05f, 0.08f, 0.55f) : new Color(0.05f, 0.18f, 0.22f, 0.55f)));
        }
        UiRenderer.image(sb, tex, dx - size * 0.5f, dtop - size * 0.5f, size, size, alpha);
        if (current) {
            UiRenderer.rect(sb, dx - 4f, dtop - size * 0.72f, 8f, 8f, c(RED));
        }
    }

    private static String icon(MapRoomNode node) {
        if (node.room instanceof MonsterRoomBoss) {
            return "glyph_fight";
        }
        if (node.room instanceof MonsterRoomElite) {
            return "glyph_fight";
        }
        if (node.room instanceof EventRoom) {
            return "glyph_unknown";
        }
        if (node.room instanceof RestRoom) {
            return "glyph_rest";
        }
        if (node.room instanceof ShopRoom) {
            return "glyph_shop";
        }
        if (node.room instanceof TreasureRoom) {
            return "glyph_treasure";
        }
        if (node.room.getClass().getSimpleName().startsWith("MonsterRoom")) {
            return "glyph_fight";
        }
        return "glyph_unknown";
    }

    private void drawLegend(SpriteBatch sb) {
        float x = 1640f;
        float top = 180f;
        float w = 240f;
        float h = 520f;
        UiRenderer.rect(sb, x, top, w, h, c(PANEL));
        UiRenderer.rect(sb, x, top, 3f, h, c(RED));
        UiRenderer.text(sb, MenuFonts.small(), "图例", x + 20f, top + 18f, 20f, c(PAPER));
        String[][] items = {
                {"glyph_unknown", "不明"},
                {"glyph_shop", "商人"},
                {"glyph_treasure", "财宝"},
                {"glyph_rest", "休息"},
                {"glyph_fight", "敌人"},
                {"glyph_fight", "精英"},
        };
        float itemTop = top + 62f;
        for (String[] item : items) {
            UiRenderer.image(sb, UiIcons.get(item[0]), x + 22f, itemTop, 30f, 30f, 0.9f);
            UiRenderer.text(sb, MenuFonts.small(), item[1], x + 66f, itemTop + 4f, 20f, c(MUTED));
            itemTop += 52f;
        }
        UiRenderer.text(sb, MenuFonts.tiny(), "FLOOR " + AbstractDungeon.floorNum, x + 20f, top + h - 40f, 12f, c(DIM));
    }

    private static MapRoomNode nodeAt(int x, int y) {
        try {
            return AbstractDungeon.map.get(y).get(x);
        } catch (Throwable ignored) {
            return null;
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
