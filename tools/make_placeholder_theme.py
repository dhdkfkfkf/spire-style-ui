#!/usr/bin/env python3
"""Generate an original archive-terminal placeholder theme for spire-style.

Sizes match the vanilla StS1 textures so game layout is unchanged. The output is
deliberately geometric (no third-party art) and is gitignored.

Usage:
    python tools/make_placeholder_theme.py [--out PATH] [--icon PATH]
"""
from __future__ import annotations

import argparse
import math
import os
from PIL import Image, ImageDraw

SS = 4  # supersampling factor

BG = (7, 17, 30, 255)
PANEL = (10, 24, 42, 232)
INK = (226, 238, 250, 255)
CYAN = (86, 196, 255, 255)
CYAN_SOFT = (86, 196, 255, 120)
GRID = (86, 150, 200, 38)
FAINT = (140, 190, 230, 70)


def canvas(w: int, h: int, fill=BG) -> tuple[Image.Image, ImageDraw.ImageDraw]:
    im = Image.new("RGBA", (w * SS, h * SS), fill)
    return im, ImageDraw.Draw(im)


def save(im: Image.Image, path: str, w: int, h: int) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.resize((w, h), Image.LANCZOS).save(path)
    print("wrote", path)


def s(v: float) -> int:
    return int(round(v * SS))


def grid(d: ImageDraw.ImageDraw, w: int, h: int, step: int, color=GRID) -> None:
    for x in range(0, w + 1, step):
        d.line([(s(x), 0), (s(x), s(h))], fill=color, width=max(1, SS // 2))
    for y in range(0, h + 1, step):
        d.line([(0, s(y)), (s(w), s(y))], fill=color, width=max(1, SS // 2))


def border(d: ImageDraw.ImageDraw, w: int, h: int, margin: int, color=CYAN, width=2) -> None:
    d.rectangle(
        [s(margin), s(margin), s(w - margin), s(h - margin)],
        outline=color,
        width=s(width),
    )


def corners(d: ImageDraw.ImageDraw, w: int, h: int, margin: int, arm: int, color=INK, width=3) -> None:
    m = margin
    segs = [
        [(m, m + arm), (m, m), (m + arm, m)],
        [(w - m - arm, m), (w - m, m), (w - m, m + arm)],
        [(m, h - m - arm), (m, h - m), (m + arm, h - m)],
        [(w - m - arm, h - m), (w - m, h - m), (w - m, h - m - arm)],
    ]
    for seg in segs:
        d.line([(s(x), s(y)) for x, y in seg], fill=color, width=s(width))


def hatch(d: ImageDraw.ImageDraw, x0: int, y0: int, x1: int, y1: int, step: int, color=FAINT) -> None:
    """45-degree hatching clipped to the box, no gaps or out-of-range points."""
    for k in range(x0 - y1, x1 - y0 + 1, step):
        pts = []
        for x in (x0, x1):
            y = x - k
            if y0 <= y <= y1:
                pts.append((x, y))
        for y in (y0, y1):
            x = y + k
            if x0 <= x <= x1:
                pts.append((x, y))
        pts = list(dict.fromkeys(pts))
        if len(pts) >= 2:
            d.line(
                [(s(pts[0][0]), s(pts[0][1])), (s(pts[1][0]), s(pts[1][1]))],
                fill=color,
                width=max(1, SS // 2),
            )


def crosshair(d: ImageDraw.ImageDraw, cx: int, cy: int, r: int, color=CYAN_SOFT) -> None:
    d.ellipse([s(cx - r), s(cy - r), s(cx + r), s(cy + r)], outline=color, width=s(1))
    d.line([s(cx - r - 6), s(cy), s(cx + r + 6), s(cy)], fill=color, width=s(1))
    d.line([s(cx), s(cy - r - 6), s(cx), s(cy + r + 6)], fill=color, width=s(1))


def bar(out: str) -> None:
    w, h = 1920, 128
    im, d = canvas(w, h, (7, 17, 30, 218))
    grid(d, w, h, 32, (86, 150, 200, 22))
    hatch(d, 0, 0, w, h, 96, (86, 150, 200, 16))
    d.line([(0, s(4)), (s(w), s(4))], fill=CYAN, width=s(2))
    d.line([(0, s(h - 4)), (s(w), s(h - 4))], fill=CYAN, width=s(2))
    for x in range(0, w, 40):
        length = 18 if x % 200 == 0 else 8
        d.line([(s(x), s(h - 4)), (s(x), s(h - 4 - length))], fill=INK, width=s(1))
        d.line([(s(x), s(4)), (s(x), s(4 + length))], fill=INK, width=s(1))
    corners(d, w, h, 12, 36, INK, 3)
    for cx in (320, 960, 1600):
        crosshair(d, cx, h // 2, 30)
    d.text((s(24), s(18)), "ARK // UI", fill=CYAN)  # tiny default font, decorative only
    save(im, out, w, h)


def end_turn(out: str, glow: bool = False) -> None:
    w = h = 256
    fill = (0, 0, 0, 0) if glow else (9, 22, 38, 235)
    im, d = canvas(w, h, fill)
    c = w // 2
    r = 104
    if not glow:
        d.ellipse([s(c - r), s(c - r), s(c + r), s(c + r)], fill=(8, 20, 35, 240))
        d.ellipse([s(c - r), s(c - r), s(c + r), s(c + r)], outline=CYAN, width=s(3))
        d.ellipse([s(c - r + 14), s(c - r + 14), s(c + r - 14), s(c + r - 14)], outline=CYAN_SOFT, width=s(2))
        for i in range(0, 360, 15):
            a = math.radians(i)
            x0 = c + math.cos(a) * (r - 2)
            y0 = c + math.sin(a) * (r - 2)
            x1 = c + math.cos(a) * (r + (10 if i % 45 == 0 else 5))
            y1 = c + math.sin(a) * (r + (10 if i % 45 == 0 else 5))
            d.line([(s(x0), s(y0)), (s(x1), s(y1))], fill=INK, width=s(2))
        # hexagon
        pts = []
        for i in range(6):
            a = math.radians(60 * i - 30)
            pts.append((s(c + math.cos(a) * 56), s(c + math.sin(a) * 56)))
        d.line(pts + [pts[0]], fill=INK, width=s(3))
        d.line([(s(c - 26), s(c)), (s(c + 26), s(c))], fill=CYAN, width=s(4))
        d.line([(s(c + 10), s(c - 16)), (s(c + 26), s(c)), (s(c + 10), s(c + 16))], fill=CYAN, width=s(4))
    else:
        for k in range(10):
            rr = r - 4 + k * 3
            alpha = max(0, 90 - k * 9)
            d.ellipse([s(c - rr), s(c - rr), s(c + rr), s(c + rr)], outline=(120, 220, 255, alpha), width=s(2))
    save(im, out, w, h)


def menu_panel(out: str, frame_only: bool = False) -> None:
    w, h = 512, 800
    im, d = canvas(w, h, (0, 0, 0, 0) if frame_only else PANEL)
    if not frame_only:
        grid(d, w, h, 32, (86, 150, 200, 26))
        hatch(d, 0, 0, w, h, 110, (86, 150, 200, 14))
        d.rectangle([0, s(64), s(w), s(96)], fill=(20, 52, 84, 180))
        d.line([(0, s(96)), (s(w), s(96))], fill=CYAN, width=s(2))
    border(d, w, h, 14, CYAN, 2)
    border(d, w, h, 22, (86, 150, 200, 80), 1)
    corners(d, w, h, 14, 48, INK, 4)
    for y in (64, 96, h - 64):
        d.line([(s(22), s(y)), (s(w - 22), s(y))], fill=(86, 150, 200, 110), width=s(1))
    for x in range(40, w - 20, 48):
        d.line([(s(x), s(h - 20)), (s(x), s(h - 14))], fill=INK, width=s(1))
    d.text((s(28), s(30)), "// PANEL", fill=CYAN)
    save(im, out, w, h)


def block_icon(out: str) -> None:
    w = h = 64
    im, d = canvas(w, h, (0, 0, 0, 0))
    pts = []
    for i in range(6):
        a = math.radians(60 * i - 30)
        pts.append((s(32 + math.cos(a) * 26), s(32 + math.sin(a) * 26)))
    d.line(pts + [pts[0]], fill=CYAN, width=s(3))
    pts2 = []
    for i in range(6):
        a = math.radians(60 * i - 30)
        pts2.append((s(32 + math.cos(a) * 15), s(32 + math.sin(a) * 15)))
    d.line(pts2 + [pts2[0]], fill=INK, width=s(2))
    d.ellipse([s(29), s(29), s(35), s(35)], fill=INK)
    save(im, out, w, h)


def deck_icon(out: str) -> None:
    w = h = 64
    im, d = canvas(w, h, (0, 0, 0, 0))
    for i, off in enumerate((6, 3, 0)):
        d.rounded_rectangle([s(14 + off), s(10 + off), s(50 + off - 6), s(54 + off - 6)],
                            radius=s(3), outline=INK if i == 2 else CYAN_SOFT, width=s(2))
    d.line([(s(22), s(24)), (s(40), s(24))], fill=INK, width=s(1))
    d.line([(s(22), s(31)), (s(40), s(31))], fill=INK, width=s(1))
    save(im, out, w, h)


def coin_icon(out: str) -> None:
    w = h = 64
    im, d = canvas(w, h, (0, 0, 0, 0))
    d.ellipse([s(10), s(10), s(54), s(54)], outline=CYAN, width=s(3))
    d.ellipse([s(18), s(18), s(46), s(46)], outline=CYAN_SOFT, width=s(2))
    d.line([(s(32), s(20)), (s(32), s(44))], fill=INK, width=s(2))
    save(im, out, w, h)


def floor_icon(out: str) -> None:
    w = h = 64
    im, d = canvas(w, h, (0, 0, 0, 0))
    for i in range(3):
        y = 18 + i * 12
        d.line([(s(14), s(y)), (s(32), s(y + 10)), (s(50), s(y))], fill=CYAN, width=s(2))
    save(im, out, w, h)


def count_circle(out: str) -> None:
    w = h = 128
    im, d = canvas(w, h, (0, 0, 0, 0))
    d.ellipse([s(8), s(8), s(120), s(120)], outline=CYAN, width=s(3))
    d.ellipse([s(16), s(16), s(112), s(112)], outline=CYAN_SOFT, width=s(1))
    for i in range(0, 360, 30):
        a = math.radians(i)
        d.line([(s(64 + math.cos(a) * 52), s(64 + math.sin(a) * 52)),
                (s(64 + math.cos(a) * 58), s(64 + math.sin(a) * 58))], fill=INK, width=s(2))
    save(im, out, w, h)


def heart_icon(out: str) -> None:
    w = h = 64
    im, d = canvas(w, h, (0, 0, 0, 0))
    d.arc([s(8), s(10), s(36), s(38)], 180, 360, fill=CYAN, width=s(3))
    d.arc([s(28), s(10), s(56), s(38)], 180, 360, fill=CYAN, width=s(3))
    d.line([(s(9), s(25)), (s(32), s(56))], fill=CYAN, width=s(3))
    d.line([(s(55), s(25)), (s(32), s(56))], fill=CYAN, width=s(3))
    save(im, out, w, h)


def proceed_button(out: str) -> None:
    w = h = 512
    im, d = canvas(w, h, (0, 0, 0, 0))
    d.ellipse([s(24), s(24), s(488), s(488)], fill=(9, 22, 38, 220))
    d.ellipse([s(24), s(24), s(488), s(488)], outline=CYAN, width=s(4))
    d.ellipse([s(48), s(48), s(464), s(464)], outline=CYAN_SOFT, width=s(2))
    for i in range(0, 360, 10):
        a = math.radians(i)
        r0, r1 = 208, (228 if i % 30 == 0 else 218)
        d.line([(s(256 + math.cos(a) * r0), s(256 + math.sin(a) * r0)),
                (s(256 + math.cos(a) * r1), s(256 + math.sin(a) * r1))], fill=INK, width=s(2))
    for k in (-1, 0, 1):
        x = 256 + k * 56
        d.line([(s(x - 18), s(232)), (s(x + 18), s(256)), (s(x - 18), s(280))], fill=CYAN, width=s(6))
    save(im, out, w, h)


def mod_icon(out: str) -> None:
    w = h = 512
    im, d = canvas(w, h, BG)
    grid(d, w, h, 32, (86, 150, 200, 30))
    corners(d, w, h, 24, 72, INK, 6)
    border(d, w, h, 24, CYAN, 3)
    d.ellipse([s(96), s(96), s(416), s(416)], outline=CYAN, width=s(5))
    d.ellipse([s(128), s(128), s(384), s(384)], outline=CYAN_SOFT, width=s(2))
    crosshair(d, 256, 256, 150, (86, 196, 255, 90))
    pts = []
    for i in range(6):
        a = math.radians(60 * i - 30)
        pts.append((s(256 + math.cos(a) * 96), s(256 + math.sin(a) * 96)))
    d.line(pts + [pts[0]], fill=INK, width=s(6))
    d.line([(s(196), s(256)), (s(316), s(256))], fill=CYAN, width=s(10))
    d.line([(s(256), s(196)), (s(256), s(316))], fill=CYAN, width=s(10))
    save(im, out, w, h)


def main() -> None:
    here = os.path.dirname(os.path.abspath(__file__))
    root = os.path.abspath(os.path.join(here, ".."))
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default=os.path.join(root, "spire-style-theme"))
    ap.add_argument("--icon", default=os.path.join(root, "src", "main", "resources", "spire-style", "images", "ui", "mod_icon.png"))
    args = ap.parse_args()

    bar(os.path.join(args.out, "images/ui/topPanel/bar.png"))
    end_turn(os.path.join(args.out, "images/ui/topPanel/endTurnButton.png"))
    end_turn(os.path.join(args.out, "images/ui/topPanel/endTurnButtonGlow.png"), glow=True)
    menu_panel(os.path.join(args.out, "images/ui/mainMenu/menuPanel.png"))
    menu_panel(os.path.join(args.out, "images/ui/mainMenu/menuPanelFrame.png"), frame_only=True)
    block_icon(os.path.join(args.out, "images/ui/combat/block.png"))
    deck_icon(os.path.join(args.out, "images/ui/topPanel/deck.png"))
    coin_icon(os.path.join(args.out, "images/ui/topPanel/gold.png"))
    floor_icon(os.path.join(args.out, "images/ui/topPanel/floor.png"))
    count_circle(os.path.join(args.out, "images/ui/topPanel/countCircle.png"))
    heart_icon(os.path.join(args.out, "images/ui/topPanel/panelHeart.png"))
    proceed_button(os.path.join(args.out, "images/ui/topPanel/proceedButton.png"))

    props = os.path.join(args.out, "theme.properties")
    os.makedirs(args.out, exist_ok=True)
    with open(props, "w", encoding="utf-8") as fh:
        fh.write("id=blueprint-placeholder\n")
        fh.write("name=spire-style Blueprint Placeholder\n")
        fh.write("version=0.1.0\n")
        fh.write("author=spire-style\n")
        fh.write("gameVersion=12-18-2022\n")
    print("wrote", props)

    mod_icon(args.icon)


if __name__ == "__main__":
    main()
