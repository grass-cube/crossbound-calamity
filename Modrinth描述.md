# Crossbound: Calamity —— Modrinth 发布包

> 把这份文件里的内容逐项复制到 Modrinth 的表单里即可。英文放正文，中文可以放在英文后面（Modrinth 支持 Markdown，中英混排没问题）。

> **命名口径（三层一致）**：包名 / modId = `crossbound`，Java 根包 = `net.crossbound`，模组显示名 = `Crossbound: Calamity`，Modrinth slug = `crossbound-calamity`。

---

## 1. 表单字段（照抄）

| 字段 | 填什么 |
| --- | --- |
| Project type | **Mod** |
| Name | `Crossbound: Calamity` |
| URL slug | `crossbound-calamity`（已建，实际就是这个） |
| Summary（一句话，≤256 字符） | `Terraria Calamity comes to Minecraft: the Desert Scourge, its desert brood, storm lions and their arsenal — built on top of Confluence.` |
| Categories | `adventure`, `mobs`, `equipment`（可选再加 `worldgen`） |
| Environment | Client **and** server（两边都要装） |
| License | `CC-BY-NC-SA-4.0`（禁止商用；允许修改与再分发，需署名、衍生作品同协议） |
| Source / Issues | 有仓库就填，没有留空 |
| Icon | 上传 `D:/mod/NEW/src/main/resources/logo.png`（1024×1024） |

**Version 页的表单**

| 字段 | 填什么 |
| --- | --- |
| Version number | `1.0.0` |
| Name | `1.0.0 — Desert Scourge` |
| Channel | `Release` |
| Loaders | `Forge` |
| Game versions | `1.20.1` |
| File | `crossbound-1.0.0-forge-1.20.1.jar` |

**Dependencies（必填，缺了会被玩家投诉）**

| 项目 | 类型 |
| --- | --- |
| Confluence（汇流来世） | Required |
| GeckoLib | Required |
| Curios API | Required |
| TerraBlender | Required |

---

## 2. English description（粘贴到 Description 框）

```markdown
**Crossbound: Calamity** brings Calamity Mod's desert chapter into Minecraft 1.20.1 — not as a texture pack or a look-alike, but as fully scripted bosses, segmented worm AI, thrown weapons and summoner minions built on top of **Confluence** (汇流来世).

> **This mod requires Confluence.** Attribute scaling, rarity tiers, sell prices, loot bags and the summoning slot system all come from Confluence's own frameworks. Crossbound will not load without it.

## What's inside

### Boss — Desert Scourge (荒漠灾虫)
A 16–22 segment burrowing worm boss that actually behaves like a worm:

- Segments are placed by arc-length along a smoothed trail, so the body follows the head instead of teleporting into a straight line
- Alternates between surface charges, burrowing pursuit and arcing leaps that rain sand projectiles on you
- Enrages outside the desert and turns around if you run more than 125 blocks away
- At half health it digs away and splits the fight: two **Desert Nuisances (沙漠祸害)** surface first, and the Scourge only returns once both are dead
- Drops a treasure bag with exclusive loot, plus a placeable **relic** and a **Lore** item

### Weapons
| Item | Type | Behaviour |
| --- | --- | --- |
| Sahara Slicers (撒哈拉双刀) | Rogue shortsword | Fast stabbing, no sweep; every hit banks 2 throwing knives (max 10) that hover behind you; right-click hurls one |
| Scourge of the Desert (沙漠之灾) | Rogue javelin | Charge and throw; burrows into the ground, erupts at the nearest enemy, pierces up to 3 times, then shatters into physical debris |
| Barinade (巴林内德弓) | Bow | Splits every arrow into two fast fin arrows that converge on your crosshair and ignore gravity |
| Stormjaw Staff (风暴之颚法杖) | Summon | Summons a baby Stormlion that fights alongside you |
| Brittle Star Staff (海蛇尾法杖) | Summon | Summons a brittle star that charges enemies, shattering after 4 hits before regenerating |

### Mobs
- **Stormlion (风暴蚁狮)** — spawns in deserts during thunderstorms and underground; applies **Static Discharge** on hit; drops its mandible, the Stormjaw Staff, and (rarely) Confluence's Storm Spear / Thunder Zapper
- **Desert Nuisance (沙漠祸害)** — the Scourge's half-health enforcers, with their own model, health pool and no boss bar

### Items & collections
- **Desert Medallion (荒漠吊坠)** — summons the Desert Scourge in a desert
- **Ocean Crest (海波项链)** — Curio: refills oxygen when standing still underwater, +15% mining speed while wet, with Confluence's rainbow glint
- **Treasure Bag** — per-player loot bag, only visible and pickable by its owner
- **11 Lore items** — one per vanilla / Confluence boss, each dropped once per player on first kill and stored in the world save
- **Materials** — Pearl Shard, Seashell, Starfish, Stormlion Mandible, all with Confluence sell prices
- **16 creative tabs** — nature blocks, building blocks, furniture, devices, materials, misc, food & potions, tools, accessories, armor, warrior / ranger / mage / summoner / rogue weapons, creatures

## Requirements
- Minecraft **1.20.1**
- Forge **47.4+**
- **Confluence** (汇流来世) 1.2.11+ — hard dependency
- GeckoLib, Curios API, TerraBlender

## Notes
- Damage and defence follow Confluence's convention (Terraria values used directly), while boss health is scaled for Minecraft's 20 HP player
- Textures, models, sounds and boss music assets are original work for this project
- Calamity Mod, Terraria and Confluence belong to their respective authors; this is a fan conversion, not an official port

---

**中文简介**：把灾厄模组的沙漠章节搬进 Minecraft 1.20.1——荒漠灾虫本体、分节蠕虫 AI、投掷武器与召唤物，全部建立在《汇流来世》的框架之上。**必须安装汇流来世**，否则无法启动。
```

---

## 3. 中文 description（推荐直接粘贴这一段，不要用机翻）

> Modrinth **没有**按语言分开的描述字段，一个项目只有一份正文。所以标准做法是：英文放前面（给国际流量），中文接在英文后面（给国区玩家）。如果整篇只剩机翻中文，日本/欧美玩家会直接划走。
>
> 另外，机翻在模组语境里几乎一定会错这些词：Confluence→「汇流」不是「融合/汇合」，Desert Scourge→「荒漠灾虫」，rogue→「盗贼」，relic→「圣物」，treasure bag→「宝藏袋」，summoner→「召唤师」，rarity→「稀有度」，segment→「体节」。直接复制下面这版，是人工写的。

~~~markdown
## 中文说明

**Crossbound: Calamity（跨世之灾）** 把泰拉瑞亚《灾厄》模组的沙漠章节搬进 Minecraft 1.20.1——荒漠灾虫、分节蠕虫 AI、投掷武器与召唤物，全部建立在《汇流来世》的框架之上。

> **本模组必须安装《汇流来世》。** 稀有度、售价、战利品袋、召唤槽位全部沿用汇流的框架，未安装无法进入游戏。

### 荒漠灾虫（Boss）
16–22 节的钻地蠕虫 Boss：体节按弧长沿平滑轨迹铺开，跟随头部而不是瞬移成一条直线；在地表冲锋、钻地追击、拱形跃起倾泻沙弹之间切换；离开沙漠会狂暴，玩家跑出 125 格会强制掉头；血量过半时钻入地下，召出两只**沙漠祸害**，两只都倒下后本体重返战场。掉落宝藏袋、可放置的**圣物**与一件**传颂之物**。

### 武器
- **撒哈拉双刀**（盗贼短剑）：快速戳刺、无横扫；每次命中积攒 2 把飞刀（上限 10 把）悬浮在身后，右键掷出一把
- **沙漠之灾**（盗贼标枪）：蓄力投掷，标枪钻入地下、在敌人脚下破土而出，最多命中 3 次，之后碎裂成带物理效果的碎片
- **巴林内德弓**（弓）：每支箭分裂成两支高速鳍翼箭，向准星汇聚，不受重力影响
- **风暴之颚法杖 / 海蛇尾法杖**（召唤师）：召唤幼年风暴蚁狮与海蛇尾为你作战，占用汇流的召唤槽

### 生物与物品
- **风暴蚁狮**：沙漠雷暴与地下生成，命中附加「静电逸散」，掉落风暴之颚、风暴之颚法杖，并有小概率掉落汇流的风暴长矛 / 霹雳法杖
- **沙漠祸害**：荒漠灾虫半血时的帮手，独立模型与血量，不占 Boss 血条
- **荒漠吊坠**：在沙漠召唤荒漠灾虫
- **海波项链**（饰品）：水下静止时恢复氧气，潮湿时挖掘速度 +15%，带汇流的彩虹流光
- **宝藏袋**：一人一份，只有归属者可见、可拾取
- **11 件传颂之物**：原版与汇流每位 Boss 各一件，首次击杀掉落一次，记录存在世界存档里
- **材料**：珍珠碎片、贝壳、海星、风暴之颚，均带汇流售价
- **16 个创造模式分页**：自然方块 / 建筑方块 / 家具 / 器械 / 材料 / 杂项 / 药水食物 / 工具 / 饰品 / 盔甲 / 战士 / 射手 / 法师 / 召唤 / 盗贼 / 生物

### 前置
Minecraft 1.20.1 · Forge 47.4+ · **汇流来世 1.2.11+** · GeckoLib · Curios API · TerraBlender

### 说明
- 伤害与防御沿用汇流的口径（泰拉数值直接用），Boss 血量按 Minecraft 玩家 20 点生命折算
- 贴图、模型、音效与 Boss 音乐均为本项目自制
- 《灾厄》《泰拉瑞亚》《汇流来世》版权归各自作者所有，本模组是非官方同人移植
~~~

### 术语对照（以后写公告/更新日志照着这张表）
| 英文 | 本项目用词 | 不要写成 |
| --- | --- | --- |
| Confluence | 汇流来世 / 汇流 | 融合、汇合、合流 |
| Desert Scourge | 荒漠灾虫 | 沙漠灾难、荒漠祸害 |
| Desert Nuisance | 沙漠祸害 | 沙漠骚扰者 |
| Stormlion | 风暴蚁狮 | 风暴狮、雷狮 |
| Scourge of the Desert | 沙漠之灾 | 沙漠灾祸 |
| Sahara Slicers | 撒哈拉双刀 | 撒哈拉切割者 |
| Barinade | 巴林内德弓 | — |
| Brittle Star | 海蛇尾 | 脆星、易碎星 |
| Stormjaw Staff | 风暴之颚法杖 | 风暴颚杖 |
| rogue / ranger / summoner | 盗贼 / 射手 / 召唤师 | 流氓 / 游侠 / 召唤者 |
| relic | 圣物 | 遗物、遗迹 |
| treasure bag | 宝藏袋 | 宝物袋、战利品袋 |
| lore item | 传颂之物 | 传说物品 |
| segment | 体节 | 环节、段落 |

## 4. 上传步骤（按中文界面写，括号里是英文原名）

Modrinth 的界面语言是登录后在右上角头像 → 语言里切的，中文版和英文版的字段一一对应，只是叫法不同。下面每条都给了两种叫法，你的界面是中文就按左边找。

### 4.1 建立项目
1. 打开 `https://modrinth.com` → 右上角 **登录**（Sign in），只能用 GitHub 账号。
2. 登录后点右上角头像 → **控制面板**（Dashboard），页面里点 **创建项目**（Create a project）。
3. 选 **模组**（Mod）作为项目类型。注意别选成「整合包」（Modpack）或「资源包」（Resource Pack），选错之后类型改不了，只能删了重建。
4. 表格逐项填：

| 中文界面 | 英文原名 | 填什么 |
| --- | --- | --- |
| 名称 | Name | `Crossbound: Calamity` |
| 网址 / 链接 | URL slug | `crossbound-calamity`（已建，实际就是这个） |
| 摘要 | Summary | 那一行英文（见第 1 节表格） |
| 描述 | Description | 第 2 节英文 + 第 3 节中文 |
| 分类 | Categories | 冒险 `adventure`、生物 `mobs`、装备 `equipment` |
| 环境 | Environment | 勾 **客户端**（Client）和 **服务端**（Server） |
| 许可证 | License | **CC BY-NC-SA 4.0**（Creative Commons 分类下的「署名—非商业性使用—相同方式共享 4.0 国际」） |
| 图标 | Icon | `logo.png`（1024×1024） |
| 展示图 / 画廊 | Gallery | 两三张游戏内截图 |

### 4.2 上传文件
5. 项目建好后进 **版本**（Versions）标签 → **创建版本**（Create version）。
6. 这一页的字段：

| 中文界面 | 英文原名 | 填什么 |
| --- | --- | --- |
| 版本号 | Version number | `1.0.0` |
| 版本名称 | Name | `1.0.0 — Desert Scourge` |
| 发布频道 | Channel | 发布（Release） |
| 加载器 | Loaders | 勾 **Forge** |
| 游戏版本 | Game versions | 勾 **1.20.1** |
| 上传文件 | Upload file | `crossbound-1.0.0-forge-1.20.1.jar` |
| 依赖 | Dependencies | 见下 |

7. **依赖（Dependencies）**这一栏：搜索并加入 4 个模组，类型全部选 **必需**（Required）：
   `Confluence`（汇流来世）、`GeckoLib`、`Curios API`、`TerraBlender`。
   漏填这一栏，玩家点「下载」时不会看到任何提示，装了直接崩在加载界面。
8. 点 **提交**（Submit）。新项目进入人工审核，通常几小时到两天；期间在控制面板能看到「审核中」状态。被退回时按提示补图标/描述/依赖即可，不用重建项目。

### 4.3 顺带提醒
- 想同时上 **CurseForge**：`https://authors.curseforge.com` → 创建项目 → 上传文件 → 在 **Relations / Dependencies** 里勾 Confluence。
- jar 文件名统一成 `crossbound-<版本>-forge-1.20.1.jar`，玩家看文件名就知道适用版本。
- 描述最上面那句「必须安装汇流来世」务必保留，否则会收到大量「装了进不去」的 bug 反馈。
`