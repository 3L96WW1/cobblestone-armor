# 素材说明 / Assets Notice

本模组的**代码**以 MIT 许可发布（见 `LICENSE`）。

## 贴图来源

物品图标、玩家护甲层贴图与动物护甲贴图的**石材花纹**，取自 Minecraft（Mojang Studios）
原版方块贴图 `assets/minecraft/textures/block/cobblestone.png`，本模组只对其做了
裁切、平铺与整体明暗修正，未引入新的色相。

## 为什么这样做

- 本模组的功能就是「用圆石做护甲」，直接复用圆石方块的花纹，外观才能与游戏内的圆石一致；
- 复刻/借用原版方块材质来制作装备，在模组社区是常见做法（各类「伪装」「材质扩展」类模组均如此）；
- 本模组**不包含、也不分发** Minecraft 本体资源文件，运行本模组需要正版 Minecraft；
- 模组本身不对外发布，仅供本地游玩与测试。

## 如需替换

把 `tools/gen_textures.py` 里的 `COBBLESTONE` 换成任一张自绘的 16×16 圆石图，
再执行 `python3 tools/gen_textures.py`，全部贴图（图标、护甲层、马铠/狼铠实体贴图）会自动重绘，
其余代码无需改动。

若 Mojang 就素材使用提出异议，请以下述方式处理：删除 `assets/cobblestone_armor/textures/`
下的贴图并按上节自行替换，代码部分不受影响。

---

本说明仅用于说明素材来源与处理方式，不构成法律意见。
