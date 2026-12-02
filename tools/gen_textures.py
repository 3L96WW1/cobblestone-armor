#!/usr/bin/env python3
"""生成「圆石铠」的全部贴图。

石材直接取自原版 `minecraft:block/cobblestone`，因此盔甲看起来就是「圆石本身」：

  * 物品图标：沿用原版盔甲图标的轮廓、1px 深色描边、近黑色镂空与左上受光，
    内部用原版圆石贴图填充，再按原版图标的明暗结构做轻度明暗修正。
  * 护甲层贴图：64x32，按原版 box-unwrap 逐面平铺原版圆石贴图（每面独立偏移，避免接缝对齐），
    逐面做顶亮底暗，保证穿在身上不拉伸、光照方向正确。
  * 颜色只做整体乘算，不引入新色相，保持原版那种有限色阶的像素感。
"""
from __future__ import annotations

import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
REF = ROOT.parent / ".research" / "ref" / "assets" / "minecraft" / "textures"
ASSETS = ROOT / "src" / "main" / "resources" / "assets" / "cobblestone_armor"

DEEP = 0x19
OUTLINE = 0x2D


def load_reference(name: str) -> Image.Image:
    return Image.open(REF / name).convert("RGBA")


COBBLESTONE = load_reference("block/cobblestone.png")
STONE_SIZE = COBBLESTONE.size[0]


def stone_at(x: int, y: int) -> int:
    """取原版圆石贴图上的灰度值（平铺）。"""
    pixel = COBBLESTONE.getpixel((x % STONE_SIZE, y % STONE_SIZE))
    return (pixel[0] * 299 + pixel[1] * 587 + pixel[2] * 114) // 1000


def luma(pixel) -> int:
    return (pixel[0] * 299 + pixel[1] * 587 + pixel[2] * 114) // 1000


def tone(value: float) -> int:
    return max(0, min(255, round(value)))


# --- 物品图标 ---------------------------------------------------------------
def build_item(name: str, seed: int) -> Image.Image:
    return build_icon_from(f"item/iron_{name}.png", seed)


def build_icon_from(ref_rel: str, seed: int) -> Image.Image:
    """按原版图标轮廓生成 16x16 物品图标。"""
    ref = load_reference(ref_rel)
    rng = random.Random(seed)
    offset = (rng.randrange(STONE_SIZE), rng.randrange(STONE_SIZE))
    out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    pixels = out.load()

    def opaque(x: int, y: int) -> bool:
        return 0 <= x < 16 and 0 <= y < 16 and ref.getpixel((x, y))[3] > 0

    def border(x: int, y: int) -> bool:
        return not (opaque(x + 1, y) and opaque(x - 1, y) and opaque(x, y + 1) and opaque(x, y - 1))

    for y in range(16):
        for x in range(16):
            if not opaque(x, y):
                continue
            form = luma(ref.getpixel((x, y)))
            if form <= 0x24:
                # 原版用近黑色画面部开口、腰侧镂空，保留这层结构
                pixels[x, y] = (DEEP, DEEP, DEEP, 255)
                continue
            if border(x, y):
                pixels[x, y] = (OUTLINE, OUTLINE, OUTLINE, 255)
                continue
            # 原版图标的立体明暗直接乘在圆石上：左上更亮、右下更暗
            factor = 0.64 + 0.52 * (form / 0xC6)
            value = tone(stone_at(x + offset[0], y + offset[1]) * factor)
            pixels[x, y] = (value, value, value, 255)
    return out


# --- 护甲层 -----------------------------------------------------------------
LAYER_FACES = {
    "layer_1": [
        (0, 0, 8, 8, 8),      # 头盔
        (16, 16, 8, 12, 4),   # 胸甲
        (40, 16, 4, 12, 4),   # 右臂（左臂由模型镜像）
        (0, 16, 4, 12, 4),    # 靴子
    ],
    "layer_2": [
        (16, 16, 8, 12, 4),   # 护腿腰身
        (0, 16, 4, 12, 4),    # 右腿（左腿由模型镜像）
    ],
}


def box_faces(u0: int, v0: int, w: int, h: int, d: int):
    """原版 box-unwrap 面划分，逐面明暗：顶面最亮、底面最暗、两侧略暗。"""
    return (
        ("right", u0, v0 + d, d, h, 0.90),
        ("front", u0 + d, v0 + d, w, h, 1.0),
        ("left", u0 + d + w, v0 + d, d, h, 0.95),
        ("back", u0 + d + w + d, v0 + d, w, h, 0.97),
        ("top", u0 + d, v0, w, d, 1.08),
        ("bottom", u0 + d + w, v0, w, d, 0.80),
    )


def build_layer(name: str, seed: int) -> Image.Image:
    ref = load_reference(f"models/armor/iron_{name}.png")
    rng = random.Random(seed)
    out = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    pixels = out.load()
    for index, (u0, v0, w, h, d) in enumerate(LAYER_FACES[name]):
        for face_index, (face, x0, y0, fw, fh, shade) in enumerate(box_faces(u0, v0, w, h, d)):
            # 每面独立偏移，避免相邻面出现同一条石缝
            offset = (rng.randrange(STONE_SIZE), rng.randrange(STONE_SIZE))
            for py in range(fh):
                for px in range(fw):
                    if ref.getpixel((x0 + px, y0 + py))[3] == 0:
                        continue
                    value = tone(stone_at(px + offset[0], py + offset[1]) * shade)
                    pixels[x0 + px, y0 + py] = (value, value, value, 255)
    return out


def build_entity_texture(ref_rel: str, out_rel: str, seed: int, shade: float = 0.78) -> None:
    """动物护甲实体贴图：用原版贴图的覆盖范围裁切，内部填圆石。"""
    ref = load_reference(ref_rel)
    rng = random.Random(seed)
    offset = (rng.randrange(STONE_SIZE), rng.randrange(STONE_SIZE))
    out = Image.new("RGBA", ref.size, (0, 0, 0, 0))
    pixels = out.load()
    for y in range(ref.size[1]):
        for x in range(ref.size[0]):
            if ref.getpixel((x, y))[3] == 0:
                continue
            value = tone(stone_at(x + offset[0], y + offset[1]) * shade)
            pixels[x, y] = (value, value, value, 255)
    target = ASSETS / out_rel
    target.parent.mkdir(parents=True, exist_ok=True)
    out.save(target)


def build_icon(chestplate: Image.Image) -> Image.Image:
    """Mod 图标：沿用原版「物品图标放大」的做法，保持像素锐利。"""
    return chestplate.resize((128, 128), Image.NEAREST)


def main() -> None:
    for sub in ("textures/item", "textures/models/armor"):
        (ASSETS / sub).mkdir(parents=True, exist_ok=True)

    items = {}
    for index, name in enumerate(("helmet", "chestplate", "leggings", "boots")):
        image = build_item(name, seed=1700 + index * 131)
        image.save(ASSETS / "textures" / "item" / f"cobblestone_{name}.png")
        items[name] = image

    for index, name in enumerate(("layer_1", "layer_2")):
        build_layer(name, seed=2900 + index * 313).save(
            ASSETS / "textures" / "models" / "armor" / f"cobblestone_{name}.png"
        )

    # 马铠 / 狼铠的物品图标
    build_icon_from("item/iron_horse_armor.png", seed=6101).save(
        ASSETS / "textures" / "item" / "cobblestone_horse_armor.png"
    )
    build_icon_from("item/wolf_armor.png", seed=6203).save(
        ASSETS / "textures" / "item" / "cobblestone_wolf_armor.png"
    )

    # 动物护甲实体贴图：路径由护甲材质注册名推导
    #   马：textures/entity/horse/armor/horse_armor_<material>.png
    #   狼：textures/entity/wolf/wolf_armor.png
    build_entity_texture(
        "entity/horse/armor/horse_armor_iron.png",
        "textures/entity/horse/armor/horse_armor_cobblestone.png",
        seed=6301,
        shade=0.66,
    )
    build_entity_texture(
        "entity/wolf/wolf_armor.png",
        "textures/entity/wolf/wolf_armor.png",
        seed=6401,
        shade=0.58,
    )

    build_icon(items["chestplate"]).save(ASSETS / "icon.png")
    print("贴图已生成（石材：原版 cobblestone.png）:", ASSETS)


if __name__ == "__main__":
    main()
