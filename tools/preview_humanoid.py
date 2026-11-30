#!/usr/bin/env python3
"""把护甲层贴图按原版 UV 贴到人形模型上，输出正/背/侧视预览图，用来肉眼检查贴图包裹效果。"""
from __future__ import annotations

from pathlib import Path

from PIL import Image

import gen_textures as G

OUT = Path(__file__).resolve().parents[1].parent / ".research" / "preview"
LAYER_DIR = Path(__file__).resolve().parents[1] / "src" / "main" / "resources" / "assets" / "cobblestone_armor" / "textures" / "models" / "armor"

SCALE = 8


def face_rect(layer: str, u0: int, v0: int, w: int, h: int, d: int, face: str) -> tuple[int, int, int, int]:
    for name, x, y, fw, fh, _ in G.box_faces(u0, v0, w, h, d):
        if name == face:
            return (x, y, fw, fh)
    raise KeyError(face)


def crop(tex: Image.Image, rect: tuple[int, int, int, int], mirror: bool = False) -> Image.Image:
    x, y, w, h = rect
    piece = tex.crop((x, y, x + w, y + h))
    return piece.transpose(Image.FLIP_LEFT_RIGHT) if mirror else piece


def build_view(layers: dict[str, Image.Image], face: str) -> Image.Image:
    """按原版人形比例拼一张正交视图（16x32 模型像素）。"""
    canvas = Image.new("RGBA", (16, 32), (0, 0, 0, 0))
    layer1, layer2 = layers["layer_1"], layers["layer_2"]

    parts = [
        # (贴图, 盒参数, 面, 目标位置, 是否镜像)
        (layer1, (0, 0, 8, 8, 8), face, (4, 0), False),        # 头盔
        (layer1, (16, 16, 8, 12, 4), face, (4, 8), False),      # 胸甲
        (layer1, (40, 16, 4, 12, 4), face, (0, 8), False),      # 右臂
        (layer1, (40, 16, 4, 12, 4), face, (12, 8), True),      # 左臂（镜像）
        (layer2, (16, 16, 8, 12, 4), face, (4, 8), False),      # 护腿腰身
        (layer2, (0, 16, 4, 12, 4), face, (4, 20), False),      # 右腿
        (layer2, (0, 16, 4, 12, 4), face, (8, 20), True),       # 左腿（镜像）
    ]
    # 侧视只画朝外的那一面
    if face == "right":
        parts = [p for p in parts if p[3] in {(0, 8), (4, 0), (4, 8), (4, 20)}]
    for tex, box, f, (dx, dy), mirror in parts:
        rect = face_rect("", *box, f)
        piece = crop(tex, rect, mirror)
        canvas.alpha_composite(piece, (dx, dy))
    return canvas


def shade(image: Image.Image, factor: float) -> Image.Image:
    out = image.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a:
                px[x, y] = (int(r * factor), int(g * factor), int(b * factor), a)
    return out


def main() -> None:
    layers = {name: Image.open(LAYER_DIR / f"cobblestone_{name}.png").convert("RGBA") for name in ("layer_1", "layer_2")}
    views = [
        build_view(layers, "front"),
        build_view(layers, "right"),
        build_view(layers, "back"),
    ]
    sheet = Image.new("RGBA", (3 * (16 * SCALE + 16), 32 * SCALE), (24, 24, 28, 255))
    for index, view in enumerate(views):
        sheet.alpha_composite(view.resize((16 * SCALE, 32 * SCALE), Image.NEAREST), (index * (16 * SCALE + 16), 0))
    sheet.save(OUT / "worn.png")
    print("穿戴预览:", OUT / "worn.png")


if __name__ == "__main__":
    main()
