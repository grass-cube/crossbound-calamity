# Crossbound: Calamity

把泰拉瑞亚《灾厄（Calamity Mod）》的沙漠章节移植到 Minecraft 1.20.1 的 Forge 模组，**以《汇流来世（Confluence）》为前置**。

Terraria Calamity's desert chapter, ported to Minecraft 1.20.1 (Forge). Requires Confluence.

---

## 内容概览

**Boss — 荒漠灾虫（Desert Scourge）**
16–22 节钻地蠕虫：体节按弧长沿平滑轨迹铺开；地表冲锋 / 钻地追击 / 拱形跃起倾泻沙弹三种模式切换；离开沙漠狂暴，玩家跑出 125 格强制掉头；半血钻地并召出两只**沙漠祸害**，清完才回到战场。掉落宝藏袋、可放置圣物与传颂之物。

**武器**
| 物品 | 类型 | 机制 |
| --- | --- | --- |
| 撒哈拉双刀 | 盗贼短剑 | 快速戳刺无横扫，每命中积攒 2 把飞刀（上限 10），右键掷出 |
| 沙漠之灾 | 盗贼标枪 | 蓄力投掷，钻地后从敌人脚下射出，最多命中 3 次后碎裂 |
| 巴林内德弓 | 弓 | 每箭分裂为两支鳍翼箭，向准星汇聚、无重力 |
| 风暴之颚法杖 / 海蛇尾法杖 | 召唤 | 召唤幼年风暴蚁狮 / 海蛇尾，占用汇流召唤槽 |

**生物**：风暴蚁狮（沙漠雷暴与地下生成，命中附加静电逸散）、沙漠祸害（独立实体）

**物品**：荒漠吊坠、海波项链（饰品）、宝藏袋（归属者专属）、11 件传颂之物、四种材料、16 个创造模式分页

---

## 运行要求

| 项目 | 版本 |
| --- | --- |
| Minecraft | 1.20.1 |
| Forge | 47.4+ |
| Java | **17**（Temurin 17 推荐；21 会直接崩） |
| Confluence（汇流来世） | 1.2.11+，**必需** |
| GeckoLib / Curios API / TerraBlender | 必需 |

---

## 从源码构建

### 1. 准备本地依赖

`deps.gradle` 里有 5 个 `compileOnly files("libs/*.jar")`，这些 jar **不随仓库分发**（版权属于各自作者），必须自己放进去：

```text
libs/confluence.jar              汇流来世 1.2.11+ 的 mod jar
libs/confluence_magic_lib.jar    汇流 jar 内 META-INF/jarjar/ 里的嵌套库，需解出来
libs/portlib.jar                 PortLib（同上，嵌套库）
libs/terra_curio.jar             TerraCurio（同上，嵌套库）
libs/particlestorm.jar           ParticleStorm（可选，仅用于特效参考）
```

把汇流 jar 用解压工具打开，`META-INF/jarjar/` 里的 `org.confluence.lib.*.jar`、`portlib`、`terra_curio` 解出来放进 `libs/` 即可。

### 2. 构建

```bash
# Windows：直接双击 build_mod.bat
# 或手动：
set JAVA_HOME=<你的 JDK 17 路径>
gradlew.bat build --offline      # 依赖已缓存时用 --offline，否则去掉
```

产物：`build/libs/modid-1.0.jar`。

### 3. 开发运行

```bash
gradlew.bat runClient
```

---

## 目录结构

```text
src/main/java/net/crossbound/          源码（entity / item / block / client / geckolib / init / compat …）
src/main/resources/assets/crossbound/  贴图、模型、动画、音效、语言文件
src/main/resources/data/crossbound/    战利品表、标签、biome modifier
src/main/resources/META-INF/mods.toml  模组元数据（modId = crossbound）
tools/                                 构建期用的 Node 脚本（bbmodel→geo、图标处理、批量补丁等）
项目笔记.md                             开发记录：踩过的坑、API 结论、数值口径
```

`tools/` 里的脚本不进构建流程，只在需要转换模型/贴图时手动跑。

---

## 授权

代码、贴图、模型、音效采用 **CC BY-NC-SA 4.0**：可自由修改与再分发，需署名、**禁止商用**、衍生作品沿用同一协议。详见 [LICENSE](LICENSE)。

泰拉瑞亚、灾厄、汇流来世的版权归各自作者所有；本项目是非官方同人移植，不对上述内容主张任何权利。

---

## 已知事项

- 伤害与防御沿用汇流口径（泰拉数值直接使用），Boss 血量按 Minecraft 玩家 20 点生命折算
- 汇流是硬前置：缺失时游戏无法进入世界，不是可选联动
