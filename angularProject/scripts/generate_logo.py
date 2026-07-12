"""Generate Clinique Atlas Santé brand logos (PNG / SVG / ICO)."""
from __future__ import annotations

import os
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src" / "assets" / "img"
SIZE = 512


def rounded_mask(size: int, radius: int) -> Image.Image:
    m = Image.new("L", (size, size), 0)
    d = ImageDraw.Draw(m)
    d.rounded_rectangle([0, 0, size - 1, size - 1], radius=radius, fill=255)
    return m


def gradient_bg(size: int, c1: tuple[int, int, int], c2: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    px = img.load()
    for y in range(size):
        t = y / (size - 1)
        r = int(c1[0] + (c2[0] - c1[0]) * t)
        g = int(c1[1] + (c2[1] - c1[1]) * t)
        b = int(c1[2] + (c2[2] - c1[2]) * t)
        for x in range(size):
            px[x, y] = (r, g, b, 255)
    return img


def draw_logo(
    size: int,
    bg_top: tuple[int, int, int],
    bg_bot: tuple[int, int, int],
    cross_color: tuple[int, int, int],
    mountain_color: tuple[int, int, int],
    mountain_shade: tuple[int, int, int],
) -> Image.Image:
    base = gradient_bg(size, bg_top, bg_bot)
    mask = rounded_mask(size, int(size * 0.22))
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(base, (0, 0), mask)
    draw = ImageDraw.Draw(out)

    cx = size // 2
    cy = int(size * 0.40)
    arm_w = int(size * 0.14)
    arm_h = int(size * 0.36)
    bar_w = int(size * 0.36)
    bar_h = int(size * 0.14)
    r = int(size * 0.045)

    # Medical cross
    draw.rounded_rectangle(
        [cx - arm_w // 2, cy - arm_h // 2, cx + arm_w // 2, cy + arm_h // 2],
        radius=r,
        fill=cross_color,
    )
    draw.rounded_rectangle(
        [cx - bar_w // 2, cy - bar_h // 2, cx + bar_w // 2, cy + bar_h // 2],
        radius=r,
        fill=cross_color,
    )

    # Atlas mountains
    base_y = int(size * 0.80)
    peak_y = int(size * 0.54)
    left = [
        (int(size * 0.12), base_y),
        (int(size * 0.28), int(size * 0.64)),
        (int(size * 0.44), base_y),
    ]
    center = [
        (int(size * 0.30), base_y),
        (int(size * 0.50), peak_y),
        (int(size * 0.70), base_y),
    ]
    right = [
        (int(size * 0.56), base_y),
        (int(size * 0.72), int(size * 0.62)),
        (int(size * 0.88), base_y),
    ]
    for pts in (left, right, center):
        draw.polygon(pts, fill=mountain_color)

    shade_left = [
        (int(size * 0.28), int(size * 0.64)),
        (int(size * 0.22), int(size * 0.72)),
        (int(size * 0.34), int(size * 0.72)),
    ]
    shade_c = [
        (int(size * 0.50), peak_y),
        (int(size * 0.44), int(size * 0.62)),
        (int(size * 0.56), int(size * 0.62)),
    ]
    shade_r = [
        (int(size * 0.72), int(size * 0.62)),
        (int(size * 0.66), int(size * 0.70)),
        (int(size * 0.78), int(size * 0.70)),
    ]
    for pts in (shade_left, shade_c, shade_r):
        draw.polygon(pts, fill=mountain_shade)

    final = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    final.paste(out, (0, 0), mask)
    return final


SVG = """<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" role="img" aria-label="Clinique Atlas Santé">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#0d9488"/>
      <stop offset="100%" stop-color="#0f766e"/>
    </linearGradient>
  </defs>
  <rect width="512" height="512" rx="112" fill="url(#bg)"/>
  <rect x="220" y="100" width="72" height="184" rx="22" fill="#ffffff"/>
  <rect x="164" y="156" width="184" height="72" rx="22" fill="#ffffff"/>
  <path d="M62 410 L144 328 L226 410 Z" fill="#f0fdfa"/>
  <path d="M154 410 L256 276 L358 410 Z" fill="#f0fdfa"/>
  <path d="M286 410 L368 318 L450 410 Z" fill="#f0fdfa"/>
  <path d="M144 328 L118 370 L170 370 Z" fill="#a7f3d0" opacity="0.9"/>
  <path d="M256 276 L226 328 L286 328 Z" fill="#a7f3d0" opacity="0.9"/>
  <path d="M368 318 L344 360 L392 360 Z" fill="#a7f3d0" opacity="0.9"/>
</svg>
"""


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)

    teal = (13, 148, 136)
    teal_dark = (15, 118, 110)
    teal_deep = (17, 94, 89)
    white = (255, 255, 255)
    mnt = (240, 253, 250)
    mnt_shade = (167, 243, 208)

    logo = draw_logo(SIZE, teal, teal_dark, white, mnt, mnt_shade)
    logo_path = OUT / "logo.png"
    logo.save(logo_path, "PNG", optimize=True)

    logo_dark = draw_logo(SIZE, teal_dark, teal_deep, white, mnt, mnt_shade)
    logo_dark_path = OUT / "logo-dark.png"
    logo_dark.save(logo_dark_path, "PNG", optimize=True)

    svg_path = OUT / "logo.svg"
    svg_path.write_text(SVG, encoding="utf-8")

    sizes = [16, 32, 48]
    icons = [logo.resize((s, s), Image.Resampling.LANCZOS) for s in sizes]
    ico_path = OUT / "favicon.ico"
    icons[0].save(
        ico_path,
        format="ICO",
        sizes=[(s, s) for s in sizes],
        append_images=icons[1:],
    )

    for p in (ROOT / "public" / "favicon.ico", ROOT / "src" / "favicon.ico"):
        try:
            p.parent.mkdir(parents=True, exist_ok=True)
            icons[0].save(
                p,
                format="ICO",
                sizes=[(s, s) for s in sizes],
                append_images=icons[1:],
            )
            print("saved", p)
        except OSError as e:
            print("skip", p, e)

    # Keep a session copy of AI concept if present (optional, no-op if missing)
    print("OK", logo_path, logo_path.stat().st_size)
    print("OK", logo_dark_path, logo_dark_path.stat().st_size)
    print("OK", svg_path)
    print("OK", ico_path, ico_path.stat().st_size)


if __name__ == "__main__":
    main()
