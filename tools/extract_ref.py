#!/usr/bin/env python3
"""从 Loom 缓存的 1.21.1 客户端 jar 中提取原版贴图：盔甲图标/护甲层用作轮廓参照，
圆石方块贴图则直接作为本 mod 盔甲贴图的石材来源。

只提取参考图到 .research/ref（已在 .gitignore 中），不会打进 mod。
"""
from __future__ import annotations

import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TARGET = ROOT.parent / ".research" / "ref"

WANTED = (
    "assets/minecraft/textures/item/iron_helmet.png",
    "assets/minecraft/textures/item/iron_chestplate.png",
    "assets/minecraft/textures/item/iron_leggings.png",
    "assets/minecraft/textures/item/iron_boots.png",
    "assets/minecraft/textures/models/armor/iron_layer_1.png",
    "assets/minecraft/textures/models/armor/iron_layer_2.png",
    "assets/minecraft/textures/block/cobblestone.png",
)


def find_client_jar() -> Path:
    cache = Path.home() / ".gradle" / "caches" / "fabric-loom"
    for candidate in sorted(cache.glob("1.21.1/minecraft-client.jar")):
        return candidate
    raise SystemExit(f"未找到客户端 jar，请先跑一次 ./gradlew build（查找目录 {cache}）")


def main() -> None:
    jar = find_client_jar()
    with zipfile.ZipFile(jar) as archive:
        names = set(archive.namelist())
        missing = [name for name in WANTED if name not in names]
        if missing:
            raise SystemExit(f"客户端 jar 缺少条目: {missing}")
        for name in WANTED:
            archive.extract(name, TARGET)
    print(f"已提取 {len(WANTED)} 张参考图到 {TARGET}")


if __name__ == "__main__":
    sys.exit(main())
