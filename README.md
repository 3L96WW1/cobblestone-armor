# 圆石铠 (Cobblestone Armor)

**圆石铠**是一个小型装备模组，为游戏添加了一套以圆石为材料的护甲。

## 简介

模组新增圆石头盔、圆石胸甲、圆石护腿、圆石靴子四个玩家护甲，以及石马铠、石狼铠两件动物护甲。四件均可由圆石在工作台直接合成，
并以圆石作为修理材料；护甲值合计 16 点，耐久略低于原版铁甲。穿戴后会按件数降低移动速度，
四个部位齐全时额外获得护甲韧性与击退抗性。

- Minecraft **1.21.1**
- **Fabric**（Loader ≥ 0.16.0，需要 Fabric API）
- mod id：`cobblestone_armor`
- 版本：`1.1.0+1.21.1`（`+` 后为适配的游戏版本，mod 列表与 jar 文件名都会带上）

![预览](./docs/preview.png)

## 内容

### 物品

| 物品 | 护甲值 | 耐久 | 附魔性 | 穿戴减速 |
| --- | --- | --- | --- | --- |
| 圆石头盔 | 3 | 143 | 11 | -3% |
| 圆石胸甲 | 6 | 208 | 11 | -3% |
| 圆石护腿 | 5 | 195 | 11 | -3% |
| 圆石靴子 | 2 | 169 | 11 | -3% |

### 动物护甲

| 物品 | 可装备对象 | 护甲值 | 耐久 |
| --- | --- | --- | --- |
| 石马铠 | 马 | 5 | 32 |
| 石狼铠 | 狼 | 5 | 32 |

两件动物护甲都会让穿戴者**移动速度 -8%**，并获得隐藏的**抗性提升 I**（受到的伤害 -20%）；
效果每秒刷新一次，脱下后 3 秒内自然结束。石狼铠在狼身上可用**圆石**修复（已纠正原版的鳞甲写死判定）。

狼铠相关还修了两处原版写死判定，详见下方「狼铠的装备与渲染」。实体贴图额外压暗（狼 0.58、马 0.66），
避免灰色石材与灰白色的狼毛糊在一起。

护甲材质基础属性：护甲韧性与击退抗性均为 0（这两项仅由全套效果提供，避免按件累加后数值过高）、
耐久倍率 13（略低于原版铁甲的 15）、附魔性 11（介于钻石 10 与铁 14 之间）。
穿戴与卸下时播放石头落位的音效，而非金属盔甲音效。

### 合成

以圆石按原版盔甲的排列方式在工作台合成，`X` 代表圆石：

| 头盔（5） | 胸甲（8） | 护腿（7） | 靴子（4） | 马铠（7） | 狼铠（6） |
| --- | --- | --- | --- | --- | --- |
| `XXX`<br>`X X` | `X X`<br>`XXX`<br>`XXX` | `XXX`<br>`X X`<br>`X X` | `X X`<br>`X X` | `X X`<br>`XXX`<br>`X X` | `X  `<br>`XXX`<br>`X X` |

马铠与狼铠的排版与原版铁马铠、狼铠一致，仅把材料换成圆石。

### 修理与纹饰

- 修理材料：圆石（可在铁砧或工作台中修复）。
- 玩家四件套加入原版 `#head_armor`、`#chest_armor`、`#leg_armor`、`#foot_armor` 物品标签，
  因此自动获得原版护甲的**附魔支持**（保护、耐久、经验修补等）与**盔甲纹饰**支持
  （`enchantable/*` 与 `trimmable_armor` 在原版里都由这几个标签派生）。
- 动物护甲通过原版的动物护甲槽装备（马用马鞍界面，狼直接右键）。

## 机制

### 重量

每穿戴一件圆石铠，移动速度降低 3%，四个部位齐全时共降低 12%。
该效果按当前穿戴件数实时结算，脱下部件后立即恢复，不会累计。

### 全套效果

四个部位全部穿戴圆石铠时，额外获得：

- 护甲韧性 +3
- 击退抗性 +15%

上述加成使用临时属性修饰符实现：不写入存档，登出、死亡或更换装备时自动失效，
不会因反复穿脱而叠加。

### 提示框

物品提示框按模组常见排版组织：

```
由圆石拼合而成，沉重而可靠        （灰色斜体风味描述）
沉重                              （红色，所有物品都有）
                                  （空行，仅玩家护甲）
套装效果                          （金色）
◆ 每件：移动速度 -3%
◆ 四件：护甲韧性 +3，击退抗性 +15%
已穿戴 2 / 4 件                   （绿色表示已满足，灰色表示未满足）
```

石狼铠的提示框为：风味描述 → 红色「沉重」→ `◆ 移动速度 -8%` → `◆ 抗性提升 I：受到的伤害 -20%`。

其中「已穿戴」一行由客户端根据当前装备实时统计，服务端不显示这一行。

### 狼铠的装备与渲染

原版有三处把狼铠写死为 `Items.WOLF_ARMOR`，`WolfEntityMixin` 逐一放宽为「原版狼铠或任何 `CANINE` 动物护甲」：

| 位置 | 原版写法 | 影响 |
| --- | --- | --- |
| `interactMob` 的手持判定 | `stack.isOf(Items.WOLF_ARMOR)` | 非原版狼铠无法右键装备 |
| `hasArmor()` | `getBodyArmor().isOf(Items.WOLF_ARMOR)` | **模型不渲染**、剪刀取不下来 |
| 修复材料 | `ArmorMaterials.ARMADILLO` 的修复材料 | 只能用犰狳鳞甲修 |

另外加了一处 `@Inject`：**主手为空副手持狼铠**时也能右键装备（原版空手右键会先切坐下，副手永远轮不到）。

## 数值定位

圆石是游戏中获取成本最低的材料之一，因此该套装被定位为**廉价耐用品**：

- 护甲值合计 16 点，略高于铁甲（15）、低于钻石（20），接近钻石档；
- 耐久倍率 13，略低于铁甲（15），但明显高于皮革（5）与金（7）；
- 附魔性仅 5（铁甲为 14），附魔收益较低；
- 代价是移动速度惩罚，穿戴齐全时 -12%，机动性明显下降——护甲值正是对这一负面效果的补偿。

总体上适合游戏前期过渡，或作为高耐久、低成本的备用护甲。

## 配置

首次启动会在 `config/cobblestone_armor.json` 生成配置，可调手感参数：

```json
{
  "playerSlowdownPerPiece": 0.03,
  "fullSetToughness": 3.0,
  "fullSetKnockback": 0.15,
  "mountSlowdown": 0.08,
  "mountResistance": true
}
```

护甲值、耐久等注册期数据不在配置内（改动需重开世界才会完全同步）。

## 成就

模组带一个独立的成就标签页（背景为圆石），共 5 个成就：

| 成就 | 条件 |
| --- | --- |
| 圆石铠 | 捡起圆石 |
| 亲手砌一套 | 制作任意一件圆石铠 |
| 会走路的石头 | 背包内同时拥有四件玩家护甲 |
| 石头狗 | 给狼穿上石狼铠 |
| 石头马 | 给马穿上石马铠 |

物品同时出现在**创造模式「战斗」栏**与模组自己的「圆石铠」物品栏中。

## 自检

整合包 / 混合加载器环境下，可执行一条命令确认安装是否健康：

```
/cobblestoneselftest
```

输出示例：

```
圆石铠自检 1.1.3+1.21.1｜物品 6/6｜配方 6/6｜狼铠修正 生效
```

它会检查模组版本、六件物品与六条配方是否加载、以及狼铠的 `hasArmor` mixin 是否真的应用
（最后一项为「未生效」时，说明 mixin 被其它模组覆盖或加载器不支持）。

## 兼容性

- 需要 Fabric Loader 0.16.0 及以上、Fabric API。
- **支持 Sinytra Connector**：已在 NeoForge 21.1.268 + Connector 2.0.0-beta.17 + FFAPI 0.116.15 实测，
  物品、配方、成就与狼铠修正均正常（狼铠装备改为方法头注入，不再依赖原版字节码指令序号）。
- 逻辑部分在服务端运行；客户端需要安装本模组才能显示物品与护甲贴图。
- 未修改任何原版物品、配方或标签（仅向 `minecraft:trimmable_armor` 追加本模组物品）。

## 安装

1. 安装对应 1.21.1 的 Fabric Loader 与 [Fabric API](https://modrinth.com/mod/fabric-api)。
2. 将 `build/libs/cobblestone-armor-1.1.0+1.21.1.jar` 放入 `.minecraft/mods/`。
3. 启动游戏。物品位于创造模式「战斗」物品栏，也可直接在工作台合成。

## 开发与构建

```bash
./gradlew build          # 产物位于 build/libs/
./gradlew runServer      # 启动开发用专用服务器（需在 run/eula.txt 中同意 EULA）
./gradlew runClient      # 启动开发客户端（需要图形环境）
```

主要代码结构：

```
src/main/java/com/karine/cobblestonearmor/
├── CobblestoneArmorMod.java        入口：注册材质、物品与被动效果，加入「战斗」物品栏
├── CobblestoneArmorEffects.java    重量减速与全套加成（临时属性修饰符，按 tick 校准）
├── item/CobblestoneArmorItem.java  带说明文字的护甲物品
└── registry/
    ├── ModArmorMaterials.java      护甲材质：数值、修理材料、音效、贴图层
    └── ModItems.java               四件套注册
```

## 贴图

石材取自原版 `minecraft:block/cobblestone`，因此护甲外观与圆石方块一致：

- **物品图标**：沿用原版盔甲图标的轮廓、1px 深色描边、近黑色镂空与左上受光，
  内部填充圆石贴图，并按原版图标的明暗结构做轻度明暗修正（不引入新色相、无抗锯齿、无渐变）。
- **护甲层贴图**：`64×32`，按原版 box-unwrap 逐面平铺圆石贴图（每面独立偏移，避免接缝对齐），
  逐面做顶亮底暗，保证穿在身上不拉伸、光照方向正确。
- **动物护甲实体贴图**：路径由护甲材质注册名推导（原版逻辑），
  马为 `textures/entity/horse/armor/horse_armor_cobblestone.png`（64×64），
  狼为 `textures/entity/wolf/wolf_armor.png`（64×32）；两者均以原版贴图的覆盖范围裁切后填充圆石。

> 贴图包含 Mojang 的圆石方块贴图，自用无碍；若需公开发布，建议替换为自绘石材——
> 将 `tools/gen_textures.py` 中的 `COBBLESTONE` 换成自绘的 16×16 圆石图，其余逻辑无需改动。

重新生成贴图：

```bash
python3 tools/extract_ref.py       # 从 Loom 缓存的 1.21.1 客户端 jar 提取原版圆石贴图与图标轮廓
python3 tools/gen_textures.py      # 生成 4 个物品图标 + 2 张护甲层 + mod 图标
python3 tools/preview_humanoid.py  # 可选：输出穿戴预览图
```

## 自动化测试

`src/main/java/.../gametest/RegistryGameTest.java` 提供 3 个 Fabric GameTest：

- 六件物品是否全部注册；
- 六条配方是否全部加载；
- 玩家护甲是否落在 `#minecraft:head_armor` 等原版标签内（附魔依赖）。

```bash
./gradlew runGametest     # 输出 All 3 required tests passed
```

GitHub Actions（`.github/workflows/build.yml`）会在每次推送时执行 `build` + `runGametest` 并上传产物。

## 已验证

在本机 1.21.1 + Fabric Loader 0.16.14 + Fabric API 0.116.18 环境实测：

- `./gradlew build` 通过，jar 内含全部类文件、资源、配方与标签。
- 专用服务器启动无异常，`Loaded 1294 recipes`（含本模组 4 条，无解析错误）。
- 物品注册正常；材质数值实测：护甲值 2/4/3/1、韧性 1.0。
- 使用合成器方块端到端合成出圆石头盔，确认配方可用；配方总数由 1294 增至 1296（含两件动物护甲）。
- 石马铠、石狼铠可正常装备到马与狼的护甲槽，护甲值实测均为 5.0。
- 属性修饰符实测：护甲韧性 `0.0 → +2.0 → 0.0`；移动速度乘算 `0.230 → 0.2024`（四件，-12%）、
  `0.230 → 0.2231`（一件，-3%），移除后复原。
- 客户端启动并进入世界，四件护甲正常穿戴与渲染，日志无贴图或模型报错。

## 已知限制

- **破损外观**：狼铠的裂纹贴图路径在原版里写死为 `minecraft:`，石狼铠破损时显示的是原版鳞甲灰裂纹
  （要改成圆石灰需 mixin 客户端渲染器，尚未实现）。
- **版本范围**：仅针对 1.21.1 开发与验证；1.21.2+ 的装备组件改动较大，需要另行适配。
- **未发布元数据**：没有 Modrinth/CurseForge 描述与截图（当前不对外发布）。
- **配置为文件式**：`config/cobblestone_armor.json` 需要改文件后重启，没有 ModMenu 图形界面。

## 语言

提供 `zh_cn`（简体中文）、`zh_tw`（繁體中文）、`en_us`（English）、`ja_jp`（日本語）四种语言，
键位与英文文件保持一致（可用下方脚本校验）：

```bash
python3 - <<'EOF'
import json, pathlib
lang = pathlib.Path('src/main/resources/assets/cobblestone_armor/lang')
base = set(json.loads((lang / 'en_us.json').read_text()))
for f in sorted(lang.glob('*.json')):
    print(f.name, len(json.loads(f.read_text())), '缺少:', base - set(json.loads(f.read_text())) or '无')
EOF
```

## 发布

面向 MCMod 词条的发布材料见 [docs/mcmod-release.md](./docs/mcmod-release.md)（填表字段 + 截图清单 + 检查清单），
可直接粘贴的正文见 [docs/mcmod-body.md](./docs/mcmod-body.md)。

## 许可

- 代码：MIT License，见 [LICENSE](./LICENSE)。
- 贴图素材来源与处理方式：见 [NOTICE.md](./NOTICE.md)。
